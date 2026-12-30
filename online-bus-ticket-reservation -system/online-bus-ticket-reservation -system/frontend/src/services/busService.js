// ==========================================
// BUS & OPERATOR API SERVICE
// ==========================================
import * as ac from "./apiClient.js";

export async function fetchBuses(params) {
    var response = await ac.getApiClient().get("/buses", { params: params || {} });
    return response.data;
}

export async function fetchBusById(busId) {
    var response = await ac.getApiClient().get("/buses/" + busId);
    return response.data;
}

export async function createBus(payload) {
    var response = await ac.getApiClient().post("/buses", payload);
    return response.data;
}

export async function deleteBus(busId) {
    var response = await ac.getApiClient().delete("/buses/" + busId);
    return response.data;
}

export async function fetchOperators() {
    var response = await ac.getApiClient().get("/operators");
    return response.data;
}

export async function createOperator(payload) {
    var response = await ac.getApiClient().post("/operators", payload);
    return response.data;
}

export async function fetchAmenities() {
    var response = await ac.getApiClient().get("/amenities");
    return response.data;
}
