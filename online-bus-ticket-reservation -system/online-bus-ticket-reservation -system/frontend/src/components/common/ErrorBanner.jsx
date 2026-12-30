// ==========================================
// ERROR BANNER COMPONENT
// ==========================================
import React from "react";

// Displays a dismissible error message banner
export function ErrorBanner(props) {
    if (!props.message) {
        return null;
    }

    function handleDismiss() {
        if (props.onDismiss) {
            props.onDismiss();
        }
    }

    return (
        <div className="banner-error" role="alert">
            <span>{props.message}</span>
            {props.onDismiss ? (
                <button type="button" className="btn btn-secondary btn-sm" onClick={handleDismiss}>
                    Dismiss
                </button>
            ) : null}
        </div>
    );
}
