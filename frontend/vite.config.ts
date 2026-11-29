import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    // The backend listens on :8080. Proxying keeps the browser on one origin, so no CORS is needed.
    // /oauth2 and /login/oauth2 are the sign-in redirects; the providers call back to
    // http://localhost:5173/login/oauth2/code/{github|google} in development.
    proxy: {
      '/api': 'http://localhost:8080',
      '/oauth2': 'http://localhost:8080',
      '/login/oauth2': 'http://localhost:8080',
    },
  },
})
