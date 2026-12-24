const base = process.env.NUXT_APP_BASE_URL || '/';
const dev = process.env.NODE_ENV === 'development';

export default defineNuxtConfig({
  ssr: false,
  compatibilityDate: '2024-11-01',
  devtools: { enabled: false },
  modules: ['@pinia/nuxt', '@nuxtjs/tailwindcss'],
  css: ['~/assets/css/main.css'],
  typescript: { strict: true },
  routeRules: dev ? { '/api/**': { proxy: 'http://localhost:3000/api/**' } } : {},
  app: {
    baseURL: base,
    head: {
      title: 'Delirium — 3D-атлас психиатрических препаратов',
      htmlAttrs: { lang: 'ru' },
      meta: [
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'description', content: 'Введите название препарата и посмотрите его молекулу в 3D, показания по МКБ-10 и МКБ-11, совместимость и предостережения.' },
        { name: 'theme-color', content: '#0e1a1d' },
      ],
      link: [
        { rel: 'icon', type: 'image/svg+xml', href: `${base}favicon.svg` },
        { rel: 'preconnect', href: 'https://fonts.googleapis.com' },
        { rel: 'preconnect', href: 'https://fonts.gstatic.com', crossorigin: '' },
        { rel: 'stylesheet', href: 'https://fonts.googleapis.com/css2?family=Sora:wght@300;400;600&family=Source+Serif+4:opsz,wght@8..60,400;8..60,600&display=swap' },
      ],
    },
  },
  runtimeConfig: {
    public: {
      staticMode: false,
      apiBase: '/api',
      socketUrl: '',
    },
  },
  vite: { build: { chunkSizeWarningLimit: 900 } },
});
