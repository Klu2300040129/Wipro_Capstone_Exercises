// ==========================================
// CURRENCY FORMATTING UTILITY
// ==========================================

// Formats a numeric fare into Indian Rupee display string
export function formatCurrency(amount) {
    var value = Number(amount || 0);
    return "\u20B9" + value.toLocaleString("en-IN", {
        minimumFractionDigits: 0,
        maximumFractionDigits: 2
    });
}
