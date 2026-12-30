// ==========================================
// HOME PAGE WITH HERO SEARCH & POPULAR ROUTES
// ==========================================
import React from "react";
import { useNavigate } from "react-router-dom";
import { ShieldCheck, Zap, Ticket, Headphones } from "lucide-react";
import * as sw from "../../components/bus/SearchWidget.jsx";
import * as fd from "../../utils/formatDate.js";
import * as wl from "../../hoc/withLogger.jsx";

var POPULAR_CORRIDORS = [
    { source: "Vijayawada", destination: "Hyderabad", duration: "5h 30m", fare: "From \u20B9650", badge: "Case Study Route" },
    { source: "Hyderabad", destination: "Vijayawada", duration: "5h 30m", fare: "From \u20B9720", badge: "High Frequency" },
    { source: "Vijayawada", destination: "Visakhapatnam", duration: "7h 00m", fare: "From \u20B9950", badge: "Coastal Express" },
    { source: "Hyderabad", destination: "Bengaluru", duration: "9h 00m", fare: "From \u20B91,390", badge: "Overnight Sleeper" }
];

var FEATURES = [
    { title: "Instant Seat Selection", desc: "Interactive Lower/Upper deck sleeper & seater layouts synced live.", icon: "ticket" },
    { title: "JWT & RBAC Security", desc: "Protected passenger, operator, and admin workflows via API Gateway.", icon: "shield" },
    { title: "Instant Refund Policy", desc: "Cancel anytime with transparent 90%, 75%, or 50% automatic refunds.", icon: "zap" },
    { title: "Kafka Live Alerts", desc: "Real-time booking confirmation, payment receipt & cancellation notifications.", icon: "headphones" }
];

function renderFeatureIcon(iconKey) {
    if (iconKey === "ticket") {
        return <Ticket size={22} />;
    }
    if (iconKey === "shield") {
        return <ShieldCheck size={22} />;
    }
    if (iconKey === "zap") {
        return <Zap size={22} />;
    }
    return <Headphones size={22} />;
}

// Landing page featuring Vijayawada -> Hyderabad quick search
function HomePageBase() {
    var navigate = useNavigate();

    function handleSearch(source, destination, date) {
        var params = new URLSearchParams({
            source: source,
            destination: destination,
            date: date
        });
        navigate("/search?" + params.toString());
    }

    function renderCorridorCard(corridor) {
        function handleQuickSelect() {
            handleSearch(corridor.source, corridor.destination, fd.getTodayIsoDate());
        }

        return (
            <button
                key={corridor.source + "-" + corridor.destination}
                type="button"
                className="route-pill-card"
                onClick={handleQuickSelect}
            >
                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "8px" }}>
                    <span className="status-badge badge-info">{corridor.badge}</span>
                    <strong style={{ color: "var(--brand-primary)" }}>{corridor.fare}</strong>
                </div>
                <div style={{ fontSize: "1.08rem", fontWeight: 700, color: "var(--text-primary)" }}>
                    {corridor.source} &rarr; {corridor.destination}
                </div>
                <div style={{ fontSize: "0.82rem", color: "var(--text-muted)", marginTop: "4px" }}>
                    Est. {corridor.duration} &bull; Daily AC Sleeper &amp; Seater
                </div>
            </button>
        );
    }

    function renderFeatureCard(feature) {
        return (
            <div key={feature.title} className="card feature-card">
                <div className="feature-icon">{renderFeatureIcon(feature.icon)}</div>
                <h3 style={{ fontSize: "1rem", fontWeight: 700, marginBottom: "6px" }}>{feature.title}</h3>
                <p style={{ fontSize: "0.88rem", color: "var(--text-secondary)" }}>{feature.desc}</p>
            </div>
        );
    }

    return (
        <div>
            <section className="hero-section">
                <div className="container">
                    <span className="hero-badge">Online Bus Ticket Reservation System</span>
                    <h1 className="hero-title">Book Verified Bus Tickets Across Andhra &amp; Telangana</h1>
                    <p className="hero-desc">
                        Search live schedules, pick your preferred sleeper or seater berth, pay securely,
                        and download your PNR e-ticket instantly.
                    </p>
                    <sw.SearchWidget
                        initialSource="Vijayawada"
                        initialDestination="Hyderabad"
                        initialDate={fd.getTodayIsoDate()}
                        onSearch={handleSearch}
                    />
                </div>
            </section>

            <section className="container page-section">
                <h2 className="page-title" style={{ marginBottom: "6px" }}>Popular Routes</h2>
                <p className="page-subtitle">One-click search for daily high-frequency corridors</p>
                <div className="popular-routes">{POPULAR_CORRIDORS.map(renderCorridorCard)}</div>

                <h2 className="page-title" style={{ marginTop: "44px", marginBottom: "6px" }}>Why Book With BusReserve</h2>
                <p className="page-subtitle">Powered by Spring Boot Microservices, Eureka, Resilience4J &amp; Kafka</p>
                <div className="features-grid">{FEATURES.map(renderFeatureCard)}</div>
            </section>
        </div>
    );
}

export var HomePage = wl.withLogger(HomePageBase, "HomePage");
