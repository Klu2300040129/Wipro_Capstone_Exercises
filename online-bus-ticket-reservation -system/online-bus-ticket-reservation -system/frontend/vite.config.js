// ==========================================
// VITE BUILD & DEV SERVER CONFIGURATION
// ==========================================
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Export Vite configuration with API Gateway dev proxy
export default defineConfig({
    plugins: [react()],
    server: {
        port: 5173,
        proxy: {
            "/api": {
                target: "http://localhost:8080",
                changeOrigin: true
            }
        }
    }
});
