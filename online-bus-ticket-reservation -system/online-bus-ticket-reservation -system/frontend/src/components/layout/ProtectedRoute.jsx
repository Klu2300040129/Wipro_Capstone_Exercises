// ==========================================
// PROTECTED ROUTE GUARD (RBAC)
// ==========================================
import React from "react";
import { Navigate, useLocation } from "react-router-dom";
import * as ac from "../../context/authContext.jsx";

// Restricts access to authenticated users and optional allowed roles
export function ProtectedRoute(props) {
    var auth = ac.useAuth();
    var location = useLocation();

    if (!auth.isAuthenticated) {
        return <Navigate to="/login" state={{ from: location.pathname }} replace />;
    }

    if (props.allowedRoles && props.allowedRoles.indexOf(auth.role) === -1) {
        return (
            <div className="container page-section">
                <div className="card" style={{ padding: "32px", textAlign: "center" }}>
                    <h2 className="page-title">Access Denied</h2>
                    <p className="page-subtitle" style={{ marginTop: "8px" }}>
                        Your role ({auth.role}) does not have permission to view this dashboard.
                    </p>
                </div>
            </div>
        );
    }

    return props.children;
}
