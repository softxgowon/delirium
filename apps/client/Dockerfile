FROM node:24-alpine AS build
WORKDIR /app
COPY apps/client/package*.json ./
RUN npm ci
COPY apps/client/ ./
COPY data /data
RUN npm run generate

FROM nginx:1.27-alpine
COPY infra/nginx/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/.output/public /usr/share/nginx/html
EXPOSE 80
