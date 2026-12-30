// ==========================================
// HEADER NAVIGATION BAR COMPONENT
// Role-based links driven by AuthContext
// ==========================================
import React from "react";
import { NavLink, useNavigate } from "react-router-dom";
import { Bus, Bell, Ticket, User, ShieldCheck, LogOut, Wrench } from "lucide-react";
import * as ac from "../../context/authContext.jsx";

// Top sticky navigation bar with RBAC links and auth controls
export function Header() {
    var auth = ac.useAuth();
    var navigate = useNavigate();

    function handleLogout() {
        auth.clearSession();
        navigate("/login");
    }

    function getNavClass(navState) {
        return navState.isActive ? "nav-item active" : "nav-item";
    }

    return (
        <header className="site-header">
            <div className="container navbar">
                <NavLink to="/" className="brand-link">
                    <span className="brand-icon">
                        <Bus size={20} />
                    </span>
                    <span>BusReserve</span>
                </NavLink>

                <nav className="nav-links" aria-label="Primary">
                    <NavLink to="/" className={getNavClass} end>
                        Search Buses
                    </NavLink>
                    {auth.isAuthenticated ? (
                        <NavLink to="/my-bookings" className={getNavClass}>
                            <Ticket size={15} />
                            My Bookings
                        </NavLink>
                    ) : null}
                    {auth.isAuthenticated ? (
                        <NavLink to="/notifications" className={getNavClass}>
                            <Bell size={15} />
                            Alerts
                        </NavLink>
                    ) : null}
                    {auth.isAuthenticated ? (
                        <NavLink to="/profile" className={getNavClass}>
                            <User size={15} />
                            Profile
                        </NavLink>
                    ) : null}
                    {auth.role === "OPERATOR" || auth.role === "ADMIN" ? (
                        <NavLink to="/operator" className={getNavClass}>
                            <Wrench size={15} />
                            Operator
                        </NavLink>
                    ) : null}
                    {auth.role === "ADMIN" ? (
                        <NavLink to="/admin" className={getNavClass}>
                            <ShieldCheck size={15} />
                            Admin
                        </NavLink>
                    ) : null}
                </nav>

                <div className="nav-actions">
                    {auth.isAuthenticated ? (
                        <>
                            <span className="user-pill">
                                <span>{auth.user.fullName}</span>
                                <span className="role-chip">{auth.role}</span>
                            </span>
                            <button type="button" className="btn btn-secondary btn-sm" onClick={handleLogout}>
                                <LogOut size={14} />
                                Logout
                            </button>
                        </>
                    ) : (
                        <>
                            <NavLink to="/login" className="btn btn-secondary btn-sm">
                                Login
                            </NavLink>
                            <NavLink to="/register" className="btn btn-primary btn-sm">
                                Sign Up
                            </NavLink>
                        </>
                    )}
                </div>
            </div>
        </header>
    );
}
