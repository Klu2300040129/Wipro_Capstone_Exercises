// ==========================================
// LOADING SPINNER COMPONENT
// ==========================================
import React from "react";

// Displays an accessible loading indicator with optional label
export function LoadingSpinner(props) {
    var message = props.message || "Loading...";
    return (
        <div className="spinner-wrap" role="status">
            <div className="spinner" />
            <span>{message}</span>
        </div>
    );
}
