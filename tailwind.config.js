/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        cosmic: {
          bg: '#0B0816',
          surface: '#120D26',
          surfaceVar: '#1B1438',
          pink: '#FF4A8M',
          gold: '#FFD700',
          lavender: '#E29FFF'
        }
      }
    },
  },
  plugins: [],
}
