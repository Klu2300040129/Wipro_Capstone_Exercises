// ==========================================
// AUTHENTICATION CONTEXT PROVIDER (React Context API)
// ==========================================
import React, { createContext, useContext, useState } from "react";

var TOKEN_KEY = "busreserve_jwt_token";
var USER_KEY = "busreserve_user";

var AuthContext = createContext(null);

// Read persisted user object safely from localStorage
function loadInitialUser() {
    try {
        var raw = window.localStorage.getItem(USER_KEY);
        return raw ? JSON.parse(raw) : null;
    } catch (err) {
        console.warn("[AUTH-CTX] Failed to parse cached user:", err);
        return null;
    }
}

// Read persisted token safely from localStorage
function loadInitialToken() {
    try {
        return window.localStorage.getItem(TOKEN_KEY) || "";
    } catch (err) {
        console.warn("[AUTH-CTX] Failed to read cached token:", err);
        return "";
    }
}

// Provides login, logout, user, and role helpers across the entire app
export function AuthProvider(props) {
    var tokenState = useState(loadInitialToken);
    var token = tokenState[0];
    var setToken = tokenState[1];

    var userState = useState(loadInitialUser);
    var user = userState[0];
    var setUser = userState[1];

    function saveSession(nextToken, nextUser) {
        setToken(nextToken || "");
        setUser(nextUser || null);
        try {
            if (nextToken) {
                window.localStorage.setItem(TOKEN_KEY, nextToken);
            } else {
                window.localStorage.removeItem(TOKEN_KEY);
            }
            if (nextUser) {
                window.localStorage.setItem(USER_KEY, JSON.stringify(nextUser));
            } else {
                window.localStorage.removeItem(USER_KEY);
            }
        } catch (err) {
            console.warn("[AUTH-CTX] Storage write failed:", err);
        }
    }

    function clearSession() {
        saveSession("", null);
    }

    var contextValue = {
        token: token,
        user: user,
        isAuthenticated: Boolean(token && user),
        role: user ? user.role : "",
        saveSession: saveSession,
        clearSession: clearSession
    };

    return (
        <AuthContext.Provider value={contextValue}>
            {props.children}
        </AuthContext.Provider>
    );
}

// Hook to access current authentication state inside components
export function useAuth() {
    return useContext(AuthContext);
}
