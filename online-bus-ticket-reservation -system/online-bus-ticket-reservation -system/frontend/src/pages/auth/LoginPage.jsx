// ==========================================
// LOGIN PAGE WITH JWT AUTHENTICATION
// ==========================================
import React, { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import * as as from "../../services/authService.js";
import * as ac from "../../services/apiClient.js";
import * as ctx from "../../context/authContext.jsx";
import * as ve from "../../utils/validateEmail.js";
import * as eb from "../../components/common/ErrorBanner.jsx";

// Authenticates passenger, operator, or admin credentials against AuthService
export function LoginPage() {
    var auth = ctx.useAuth();
    var navigate = useNavigate();
    var location = useLocation();

    var emailState = useState("");
    var email = emailState[0];
    var setEmail = emailState[1];

    var pwdState = useState("");
    var password = pwdState[0];
    var setPassword = pwdState[1];

    var errState = useState("");
    var errorMsg = errState[0];
    var setErrorMsg = errState[1];

    var loadState = useState(false);
    var loading = loadState[0];
    var setLoading = loadState[1];

    function handleEmailChange(event) {
        setEmail(event.target.value);
    }

    function handlePasswordChange(event) {
        setPassword(event.target.value);
    }

    function fillDemoAccount(demoEmail, demoPwd) {
        setEmail(demoEmail);
        setPassword(demoPwd);
        setErrorMsg("");
    }

    async function handleSubmit(event) {
        event.preventDefault();
        if (!ve.isValidEmail(email)) {
            setErrorMsg("Please enter a valid email address.");
            return;
        }
        if (!password || password.length < 6) {
            setErrorMsg("Password must be at least 6 characters.");
            return;
        }
        setLoading(true);
        setErrorMsg("");
        try {
            var res = await as.loginUser({ email: email.trim(), password: password });
            var data = res.data;
            auth.saveSession(data.token, data.user);
            var target = location.state && location.state.from ? location.state.from : "/";
            navigate(target, { replace: true });
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Login failed. Verify credentials and try again."));
        } finally {
            setLoading(false);
        }
    }

    function handleFillPassenger() {
        fillDemoAccount("passenger@busreserve.com", "Passenger@123");
    }

    function handleFillOperator() {
        fillDemoAccount("operator@busreserve.com", "Operator@123");
    }

    function handleFillAdmin() {
        fillDemoAccount("admin@busreserve.com", "Admin@123");
    }

    function handleDismissError() {
        setErrorMsg("");
    }

    return (
        <div className="auth-wrapper">
            <div className="card auth-card">
                <h1 className="page-title" style={{ marginBottom: "6px" }}>Welcome Back</h1>
                <p className="page-subtitle" style={{ marginBottom: "20px" }}>
                    Sign in to book seats, manage tickets, or access dashboards.
                </p>

                <eb.ErrorBanner message={errorMsg} onDismiss={handleDismissError} />

                <form onSubmit={handleSubmit} style={{ display: "flex", flexDirection: "column", gap: "14px" }}>
                    <div className="field-group">
                        <label htmlFor="login-email">Email Address</label>
                        <input
                            id="login-email"
                            type="email"
                            className="field-input"
                            placeholder="you@example.com"
                            value={email}
                            onChange={handleEmailChange}
                            required
                        />
                    </div>
                    <div className="field-group">
                        <label htmlFor="login-password">Password</label>
                        <input
                            id="login-password"
                            type="password"
                            className="field-input"
                            placeholder="Enter password"
                            value={password}
                            onChange={handlePasswordChange}
                            required
                        />
                    </div>
                    <button type="submit" className="btn btn-primary" disabled={loading} style={{ width: "100%" }}>
                        {loading ? "Signing In..." : "Sign In"}
                    </button>
                </form>

                <div className="demo-creds">
                    <div style={{ fontWeight: 700, marginBottom: "8px" }}>Quick-Fill Demo Accounts:</div>
                    <div style={{ display: "flex", flexWrap: "wrap", gap: "6px" }}>
                        <button type="button" className="btn btn-secondary btn-sm" onClick={handleFillPassenger}>
                            Passenger
                        </button>
                        <button type="button" className="btn btn-secondary btn-sm" onClick={handleFillOperator}>
                            Operator
                        </button>
                        <button type="button" className="btn btn-secondary btn-sm" onClick={handleFillAdmin}>
                            Admin
                        </button>
                    </div>
                </div>

                <p style={{ marginTop: "18px", textAlign: "center", fontSize: "0.88rem", color: "var(--text-secondary)" }}>
                    New to BusReserve?{" "}
                    <Link to="/register" style={{ color: "var(--brand-primary)", fontWeight: 700 }}>
                        Create Account
                    </Link>
                </p>
            </div>
        </div>
    );
}
