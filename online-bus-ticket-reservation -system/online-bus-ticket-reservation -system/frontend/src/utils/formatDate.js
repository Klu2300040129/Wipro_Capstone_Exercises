// ==========================================
// DATE & DURATION FORMATTING UTILITIES
// ==========================================

// Returns today's ISO date string (YYYY-MM-DD) for default search inputs
export function getTodayIsoDate() {
    var now = new Date();
    var year = now.getFullYear();
    var month = String(now.getMonth() + 1).padStart(2, "0");
    var day = String(now.getDate()).padStart(2, "0");
    return year + "-" + month + "-" + day;
}

// Formats a duration in minutes as readable hours and minutes
export function formatDuration(minutes) {
    var total = Number(minutes || 0);
    var hours = Math.floor(total / 60);
    var mins = total % 60;
    return hours + "h " + mins + "m";
}
