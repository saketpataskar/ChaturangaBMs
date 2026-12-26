import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path' // You might need to add this import

export default defineConfig({
    plugins: [react()],
    resolve: {
        alias: {
            // This forces react-hexgrid to use YOUR project's React
            react: path.resolve(__dirname, './node_modules/react'),
            'react-dom': path.resolve(__dirname, './node_modules/react-dom'),
        },
    },
})