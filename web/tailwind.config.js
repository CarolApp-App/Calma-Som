/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        night: {
          base: '#0A0F14',
          surface: '#111922',
          elevated: '#182330',
          highest: '#213041',
          outline: '#2A3B4C',
          subtle: '#1C2936'
        },
        tealcalm: {
          DEFAULT: '#5ED0C7',
          dim: '#398C87',
          container: '#133336'
        },
        lavender: {
          DEFAULT: '#9AB3E8',
          container: '#1D2940'
        },
        amberwarn: {
          DEFAULT: '#EBB562',
          container: '#332712'
        },
        coralalert: {
          DEFAULT: '#F27D72',
          container: '#3A1A1A'
        },
        safezone: '#63D0A1'
      },
      fontFamily: {
        display: ['"Plus Jakarta Sans"', 'system-ui', 'sans-serif'],
        sans: ['Inter', 'system-ui', 'sans-serif'],
        mono: ['"JetBrains Mono"', 'monospace']
      }
    }
  },
  plugins: []
};
