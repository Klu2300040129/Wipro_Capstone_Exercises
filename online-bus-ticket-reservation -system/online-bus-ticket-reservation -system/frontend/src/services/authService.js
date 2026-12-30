// ==========================================
// AUTHENTICATION API SERVICE
// ==========================================
import * as ac from "./apiClient.js";

// Authenticate user credentials and return JWT + profile
export async function loginUser(credentials) {
    var response = await ac.getApiClient().post("/auth/login", credentials);
    return response.data;
}

// Register a new passenger or operator account
export async function registerUser(payload) {
    var response = await ac.getApiClient().post("/auth/register", payload);
    return response.data;
}

// Fetch current authenticated user details
export async function fetchCurrentUser() {
    var response = await ac.getApiClient().get("/auth/me");
    return response.data;
}

// Fetch all users (admin only)
export async function fetchAllUsers() {
    var response = await ac.getApiClient().get("/auth/users");
    return response.data;
}
