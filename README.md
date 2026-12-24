# Delirium

3D-атлас психиатрических препаратов: вводите название, получаете молекулу в 3D и справку по препарату.

стек: Nuxt 3 (Vue, Pinia, Vite, TypeScript), three.js, Tailwind, Scala 3, PostgreSQL, socket.io, Docker, nginx.

## структура

- `apps/client` — Nuxt-приложение, 3D на three.js (instanced mesh, raycasting для подсказок по атомам)
- `apps/server` — Scala: JDK HttpServer (REST), netty-socketio (socket.io), JDBC + HikariCP, PostgreSQL
- `data/drugs.json` — датасет: справочные тексты и 3D-координаты атомов
- `scripts/build_dataset.py` — генерация датасета (RDKit считает 3D-конформеры по SMILES)
- `infra/nginx` — конфиг nginx
- `apps/client/public` — статика: логотип и знак в SVG (`logo.svg`, `mark.svg`)

## запуск в Docker

```
docker compose up --build
```

откройте http://localhost:8080. Бэкенд при первом старте создаёт таблицы и заливает датасет в PostgreSQL. Заливка идёт только в пустую базу: чтобы применить обновлённый датасет к уже существующей, очистите таблицы (`docker compose exec db psql -U delirium -d delirium -c "TRUNCATE bonds, atoms, drugs, elements CASCADE;"`) и пересоздайте бэкенд (`docker compose up -d --force-recreate backend`).

## локальная разработка

```
docker compose up db
cd apps/server && sbt run
cd apps/client && npm install && NUXT_PUBLIC_SOCKET_URL=http://localhost:9092 npm run dev
```

бэкенд слушает HTTP на 3000 и socket.io на 9092. В dev-режиме Nuxt проксирует `/api` на порт 3000.

## API

- `GET /api/drugs?q=` — поиск по названию, латинскому и торговым названиям
- `GET /api/drugs/:slug` — карточка препарата с молекулой (атомы `[элемент, x, y, z]`, связи `[a, b, порядок]`)
- `GET /api/elements` — справочник элементов
- socket.io: события `drugs:search` и `drugs:get` с ответом через ack

## хранение связей

таблицы `atoms (drug_id, idx, element, x, y, z)` и `bonds (drug_id, a, b, ord)` с составными ключами и внешними ключами на атомы, индекс по второму атому связи. Порядок связи 1, 2, 3 для одинарной, двойной и тройной.

## тесты

```
cd apps/client && npm test
cd apps/server && sbt test
```

## как добавить препарат

запись в `DRUGS` в `scripts/build_dataset.py` (SMILES и тексты) + выполните `python scripts/build_dataset.py`. для новых элементов добавьте описание в `ELEMENTS`, цвет и радиус в `apps/client/utils/chem.ts`. SMILES и формулы удобно брать из открытой базы [PubChem](https://pubchem.ncbi.nlm.nih.gov/) (REST API отдаёт их по названию вещества).

после изменения датасета нужно перезалить данные в базу (сервер заливает их только в пустую) — команда в разделе «запуск» выше. для статического сайта (GitHub Pages) новый датасет подхватится при следующей сборке.

## Важно

справочная информация не заменяет консультацию врача. тексты и коды МКБ подготовлены как учебный пример и требуют сверки с официальными инструкциями и классификаторами.
