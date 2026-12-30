// ==========================================
// EMAIL VALIDATION UTILITY
// ==========================================

// Checks whether a string resembles a valid email address
export function isValidEmail(email) {
    if (!email || typeof email !== "string") {
        return false;
    }
    var trimmed = email.trim();
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(trimmed);
}
