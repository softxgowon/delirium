import type { Config } from 'tailwindcss';

export default {
  theme: {
    extend: {
      colors: {
        sage: '#ADBCB2',
        stone: '#A4A4A3',
        mauve: '#C0B7BD',
        iris: '#8996AC',
        teal: { DEFAULT: '#5B787F', light: '#79A3AB' },
        ink: '#0e1a1d',
        deep: '#142427',
        panel: '#1a2e32',
        fog: '#e8eeea',
      },
      fontFamily: {
        sans: ['Sora', 'system-ui', 'sans-serif'],
        serif: ['"Source Serif 4"', 'Georgia', 'serif'],
      },
    },
  },
} satisfies Partial<Config>;
