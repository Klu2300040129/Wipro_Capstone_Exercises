// ==========================================
// AXIOS API CLIENT WITH JWT INTERCEPTOR
// Routes all frontend calls through Spring Cloud API Gateway
// ==========================================
import axios from "axios";

var STORAGE_TOKEN_KEY = "busreserve_jwt_token";
var BASE_URL = import.meta.env.VITE_API_BASE_URL || "/api";

var apiClient = axios.create({
    baseURL: BASE_URL,
    headers: {
        "Content-Type": "application/json"
    },
    timeout: 15000
});

// Attach stored JWT Bearer token on every outgoing request
function attachAuthToken(config) {
    try {
        var token = window.localStorage.getItem(STORAGE_TOKEN_KEY);
        if (token) {
            config.headers = config.headers || {};
            config.headers.Authorization = "Bearer " + token;
        }
    } catch (err) {
        console.warn("[API] Unable to read auth token from storage:", err);
    }
    return config;
}

// Pass through request interceptor errors cleanly
function handleRequestError(error) {
    return Promise.reject(error);
}

apiClient.interceptors.request.use(attachAuthToken, handleRequestError);

// Extract readable error message from Axios error envelope
export function extractApiError(error, fallbackMessage) {
    if (error && error.response && error.response.data) {
        if (error.response.data.message) {
            return error.response.data.message;
        }
    }
    if (error && error.message) {
        return error.message;
    }
    return fallbackMessage || "Request failed. Please try again.";
}

export function getApiClient() {
    return apiClient;
}
