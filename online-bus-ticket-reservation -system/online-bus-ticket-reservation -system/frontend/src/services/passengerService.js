// ==========================================
// PASSENGER & NOTIFICATION API SERVICE
// ==========================================
import * as ac from "./apiClient.js";

export async function fetchMyProfile(fallbackEmail) {
    var response = await ac.getApiClient().get("/passengers/me", {
        params: { fallbackEmail: fallbackEmail }
    });
    return response.data;
}

export async function updatePassengerProfile(passengerId, payload) {
    var response = await ac.getApiClient().put("/passengers/" + passengerId, payload);
    return response.data;
}

export async function createPassengerProfile(payload) {
    var response = await ac.getApiClient().post("/passengers", payload);
    return response.data;
}

export async function addSavedTraveller(passengerId, payload) {
    var response = await ac.getApiClient().post("/passengers/" + passengerId + "/travellers", payload);
    return response.data;
}

export async function removeSavedTraveller(passengerId, travellerId) {
    var response = await ac.getApiClient().delete("/passengers/" + passengerId + "/travellers/" + travellerId);
    return response.data;
}

export async function fetchMyNotifications(fallbackEmail) {
    var response = await ac.getApiClient().get("/notifications/my", {
        params: { fallbackEmail: fallbackEmail }
    });
    return response.data;
}

export async function fetchAllNotifications() {
    var response = await ac.getApiClient().get("/notifications");
    return response.data;
}
