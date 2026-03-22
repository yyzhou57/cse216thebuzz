import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/posts': {
        target: 'https://team-skibidihawks.dokku.cse.lehigh.edu',
        changeOrigin: true,
        secure: true,
      },
      '/login': {
        target: 'https://team-skibidihawks.dokku.cse.lehigh.edu',
        changeOrigin: true,
        secure: true,
      },
      '/oauth': {
        target: 'https://team-skibidihawks.dokku.cse.lehigh.edu',
        changeOrigin: true,
        secure: true,
      },
      '/comments': {
        target: 'https://team-skibidihawks.dokku.cse.lehigh.edu',
        changeOrigin: true,
        secure: true,
      },
      '/profile': {
        target: 'https://team-skibidihawks.dokku.cse.lehigh.edu',
        changeOrigin: true,
        secure: true,
      },
      '/user': {
        target: 'https://team-skibidihawks.dokku.cse.lehigh.edu',
        changeOrigin: true,
        secure: true,
      }
    }
  }
})
