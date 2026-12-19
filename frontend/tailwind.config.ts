import type { Config } from 'tailwindcss';

export default {
  content: ['./index.html', './src/**/*.{vue,js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        studio: {
          ivory: '#FAF8F5',
          stone: '#F3F0EA',
          border: '#E5E1D8',
          ink: '#1A1917',
          muted: '#6E6C66',
        },
      },
    },
  },
  plugins: [],
} satisfies Config;
