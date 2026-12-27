/** Palette: harbor teal on pale mint-grey, with a saffron accent used only for primary calls to action. */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        ink: '#10231F',
        harbor: { DEFAULT: '#0E6B5C', dark: '#0A4F44', soft: '#DCEDE9' },
        saffron: { DEFAULT: '#D9822B', dark: '#B96A1B' },
        mist: '#F2F5F4',
        line: '#D5DEDB',
        danger: '#B3261E',
      },
      fontFamily: { sans: ['ui-sans-serif', 'system-ui', 'Segoe UI', 'Roboto', 'sans-serif'] },
    },
  },
  plugins: [],
}
