// ==========================================
// REGISTRATION PAGE WITH CONTROLLED VALIDATION
// ==========================================
import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import * as as from "../../services/authService.js";
import * as ps from "../../services/passengerService.js";
import * as ac from "../../services/apiClient.js";
import * as ctx from "../../context/authContext.jsx";
import * as ve from "../../utils/validateEmail.js";
import * as eb from "../../components/common/ErrorBanner.jsx";

// Registers a new passenger or operator account and initializes profile
export function RegisterPage() {
    var auth = ctx.useAuth();
    var navigate = useNavigate();

    var formState = useState({
        fullName: "",
        email: "",
        phone: "",
        password: "",
        role: "PASSENGER"
    });
    var form = formState[0];
    var setForm = formState[1];

    var errState = useState("");
    var errorMsg = errState[0];
    var setErrorMsg = errState[1];

    var loadState = useState(false);
    var loading = loadState[0];
    var setLoading = loadState[1];

    function handleFieldChange(event) {
        var name = event.target.name;
        var value = event.target.value;
        var updated = Object.assign({}, form);
        updated[name] = value;
        setForm(updated);
    }

    async function handleSubmit(event) {
        event.preventDefault();
        if (form.fullName.trim().length < 2) {
            setErrorMsg("Full name must be at least 2 characters.");
            return;
        }
        if (!ve.isValidEmail(form.email)) {
            setErrorMsg("Please enter a valid email address.");
            return;
        }
        if (form.password.length < 6) {
            setErrorMsg("Password must be at least 6 characters.");
            return;
        }
        setLoading(true);
        setErrorMsg("");
        try {
            var res = await as.registerUser(form);
            var data = res.data;
            auth.saveSession(data.token, data.user);

            // Best-effort profile sync when Kafka broker is not active
            if (data.user.role === "PASSENGER") {
                try {
                    await ps.createPassengerProfile({
                        authUserId: data.user.id,
                        fullName: data.user.fullName,
                        email: data.user.email,
                        phone: data.user.phone || "9000000000"
                    });
                } catch (syncErr) {
                    console.info("[REGISTER] Profile sync already handled or deferred:", syncErr);
                }
            }
            navigate("/");
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Registration failed. Please try again."));
        } finally {
            setLoading(false);
        }
    }

    function handleDismissError() {
        setErrorMsg("");
    }

    return (
        <div className="auth-wrapper">
            <div className="card auth-card">
                <h1 className="page-title" style={{ marginBottom: "6px" }}>Create Account</h1>
                <p className="page-subtitle" style={{ marginBottom: "20px" }}>
                    Join BusReserve to book tickets and track journeys effortlessly.
                </p>

                <eb.ErrorBanner message={errorMsg} onDismiss={handleDismissError} />

                <form onSubmit={handleSubmit} style={{ display: "flex", flexDirection: "column", gap: "14px" }}>
                    <div className="field-group">
                        <label htmlFor="reg-name">Full Name</label>
                        <input
                            id="reg-name"
                            name="fullName"
                            className="field-input"
                            placeholder="e.g. Ravi Kumar"
                            value={form.fullName}
                            onChange={handleFieldChange}
                            required
                        />
                    </div>
                    <div className="field-group">
                        <label htmlFor="reg-email">Email Address</label>
                        <input
                            id="reg-email"
                            name="email"
                            type="email"
                            className="field-input"
                            placeholder="you@example.com"
                            value={form.email}
                            onChange={handleFieldChange}
                            required
                        />
                    </div>
                    <div className="field-group">
                        <label htmlFor="reg-phone">Phone Number</label>
                        <input
                            id="reg-phone"
                            name="phone"
                            className="field-input"
                            placeholder="9876543210"
                            value={form.phone}
                            onChange={handleFieldChange}
                            required
                        />
                    </div>
                    <div className="field-group">
                        <label htmlFor="reg-role">Account Role</label>
                        <select
                            id="reg-role"
                            name="role"
                            className="field-input"
                            value={form.role}
                            onChange={handleFieldChange}
                        >
                            <option value="PASSENGER">Passenger</option>
                            <option value="OPERATOR">Bus Operator</option>
                        </select>
                    </div>
                    <div className="field-group">
                        <label htmlFor="reg-password">Password</label>
                        <input
                            id="reg-password"
                            name="password"
                            type="password"
                            className="field-input"
                            placeholder="Minimum 6 characters"
                            value={form.password}
                            onChange={handleFieldChange}
                            required
                        />
                    </div>
                    <button type="submit" className="btn btn-primary" disabled={loading} style={{ width: "100%" }}>
                        {loading ? "Creating Account..." : "Register"}
                    </button>
                </form>

                <p style={{ marginTop: "18px", textAlign: "center", fontSize: "0.88rem", color: "var(--text-secondary)" }}>
                    Already have an account?{" "}
                    <Link to="/login" style={{ color: "var(--brand-primary)", fontWeight: 700 }}>
                        Sign In
                    </Link>
                </p>
            </div>
        </div>
    );
}
