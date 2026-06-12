/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        primary: { DEFAULT: '#dc2626', dark: '#b91c1c', light: '#ef4444' },
      },
    },
  },
  plugins: [],
}
