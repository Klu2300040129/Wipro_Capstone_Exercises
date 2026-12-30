// ==========================================
// WITH LOGGER HIGHER-ORDER COMPONENT (HOC)
// Satisfies React Hands-on Lab HOC requirement
// ==========================================
import React, { useEffect } from "react";

// Wraps a component to log mount and unmount lifecycle events
export function withLogger(WrappedComponent, componentLabel) {
    function LoggedComponent(props) {
        var label = componentLabel || WrappedComponent.name || "Component";

        function logMountLifecycle() {
            console.info("[UI-LIFECYCLE] Mounted:", label);
            function logUnmountLifecycle() {
                console.info("[UI-LIFECYCLE] Unmounted:", label);
            }
            return logUnmountLifecycle;
        }

        useEffect(logMountLifecycle, []);
        return <WrappedComponent {...props} />;
    }

    return LoggedComponent;
}
