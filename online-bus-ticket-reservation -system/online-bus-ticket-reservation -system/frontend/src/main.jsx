// ==========================================
// REACT APPLICATION ENTRY POINT
// ==========================================
import React from "react";
import { createRoot } from "react-dom/client";
import * as ap from "./App.jsx";
import "./styles/base/variables.css";
import "./styles/base/reset.css";
import "./styles/layout/chrome.css";
import "./styles/features/homeAndSearch.css";
import "./styles/features/bookingAndDashboard.css";

// Mount React application onto the #root container
function bootstrapApplication() {
    var rootElement = document.getElementById("root");
    if (!rootElement) {
        console.error("[BOOTSTRAP] Missing #root mount element.");
        return;
    }
    var root = createRoot(rootElement);
    root.render(
        <React.StrictMode>
            <ap.App />
        </React.StrictMode>
    );
}

bootstrapApplication();
