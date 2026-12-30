// ==========================================
// ROUTE & SCHEDULE API SERVICE
// ==========================================
import * as ac from "./apiClient.js";

export async function fetchRoutes() {
    var response = await ac.getApiClient().get("/routes");
    return response.data;
}

export async function fetchCities() {
    var response = await ac.getApiClient().get("/routes/cities");
    return response.data;
}

export async function createRoute(payload) {
    var response = await ac.getApiClient().post("/routes", payload);
    return response.data;
}

export async function searchSchedules(source, destination, date) {
    var response = await ac.getApiClient().get("/schedules/search", {
        params: {
            source: source,
            destination: destination,
            date: date
        }
    });
    return response.data;
}

export async function fetchAllSchedules() {
    var response = await ac.getApiClient().get("/schedules");
    return response.data;
}

export async function fetchScheduleById(scheduleId) {
    var response = await ac.getApiClient().get("/schedules/" + scheduleId);
    return response.data;
}

export async function createSchedule(payload) {
    var response = await ac.getApiClient().post("/schedules", payload);
    return response.data;
}
