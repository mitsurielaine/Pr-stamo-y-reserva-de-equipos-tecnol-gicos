import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Proxy de desarrollo: el frontend (5173) reenvia /api al backend (8080).
// Asi el navegador trabaja en el mismo origen y la cookie de sesion y la de
// CSRF viajan sin configuracion extra de CORS.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
