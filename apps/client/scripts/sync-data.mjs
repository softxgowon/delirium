import { cpSync, existsSync, mkdirSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const here = dirname(fileURLToPath(import.meta.url));
const source = resolve(here, '../../../data/drugs.json');
const target = resolve(here, '../public/data/drugs.json');

if (!existsSync(source)) {
  console.error(`не найден датасет: ${source}`);
  process.exit(1);
}
mkdirSync(dirname(target), { recursive: true });
cpSync(source, target);
console.log('датасет скопирован в public/data');
