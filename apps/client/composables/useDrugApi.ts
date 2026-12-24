import { io, type Socket } from 'socket.io-client';
import type { Dataset, DrugDetail, DrugSummary, ElementInfo } from '~/types/drug';
import { searchDrugs } from '~/utils/chem';

export type DataSource = 'api' | 'static';

let datasetPromise: Promise<Dataset> | null = null;
let socket: Socket | null = null;

export function useDrugApi() {
  const config = useRuntimeConfig();
  const { staticMode, apiBase, socketUrl } = config.public;
  const baseURL = config.app.baseURL;

  function loadDataset(): Promise<Dataset> {
    datasetPromise ??= fetch(`${baseURL}data/drugs.json`).then((r) => {
      if (!r.ok) throw new Error('не удалось загрузить локальный датасет');
      return r.json() as Promise<Dataset>;
    });
    return datasetPromise;
  }

  async function ensureSocket(): Promise<Socket | null> {
    if (staticMode) return null;
    socket ??= io(socketUrl || undefined, { path: '/socket.io', transports: ['websocket'], reconnectionAttempts: 2, timeout: 2500 });
    if (socket.connected) return socket;
    return new Promise((resolve) => {
      const done = (value: Socket | null) => {
        socket?.off('connect', onConnect);
        resolve(value);
      };
      const onConnect = () => done(socket);
      socket!.once('connect', onConnect);
      setTimeout(() => done(socket?.connected ? socket : null), 2500);
    });
  }

  async function getJson<T>(path: string): Promise<T> {
    const res = await fetch(`${apiBase}${path}`);
    if (!res.ok) throw new Error(`api ${res.status}`);
    return res.json() as Promise<T>;
  }

  async function search(query: string): Promise<{ items: DrugSummary[]; source: DataSource }> {
    if (!staticMode) {
      try {
        const sock = await ensureSocket();
        if (sock) return { items: (await sock.timeout(2500).emitWithAck('drugs:search', query)) as DrugSummary[], source: 'api' };
        return { items: await getJson<DrugSummary[]>(`/drugs?q=${encodeURIComponent(query)}`), source: 'api' };
      } catch {
        return { items: searchDrugs((await loadDataset()).drugs, query), source: 'static' };
      }
    }
    return { items: searchDrugs((await loadDataset()).drugs, query), source: 'static' };
  }

  async function getDrug(slug: string): Promise<{ drug: DrugDetail; source: DataSource }> {
    if (!staticMode) {
      try {
        return { drug: await getJson<DrugDetail>(`/drugs/${encodeURIComponent(slug)}`), source: 'api' };
      } catch {
      }
    }
    const drug = (await loadDataset()).drugs.find((d) => d.slug === slug);
    if (!drug) throw new Error('препарат не найден');
    return { drug, source: 'static' };
  }

  async function getElements(): Promise<Record<string, ElementInfo>> {
    if (!staticMode) {
      try {
        return await getJson<Record<string, ElementInfo>>('/elements');
      } catch {
      }
    }
    return (await loadDataset()).elements;
  }

  return { search, getDrug, getElements };
}
