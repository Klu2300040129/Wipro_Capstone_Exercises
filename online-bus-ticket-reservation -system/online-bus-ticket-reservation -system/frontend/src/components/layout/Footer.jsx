// ==========================================
// FOOTER COMPONENT
// ==========================================
import React from "react";

// Site footer summarizing capstone routes and microservices architecture
export function Footer() {
    return (
        <footer className="site-footer">
            <div className="container">
                <div className="footer-grid">
                    <div>
                        <h4 className="footer-heading">BusReserve Platform</h4>
                        <p style={{ fontSize: "0.86rem", lineHeight: 1.6 }}>
                            Online Bus Ticket Reservation System built with React JS, Spring Boot
                            Microservices, Eureka Discovery, API Gateway, JWT Security, MySQL, and Apache Kafka.
                        </p>
                    </div>
                    <div>
                        <h4 className="footer-heading">Popular Corridors</h4>
                        <ul className="footer-list">
                            <li>Vijayawada &rarr; Hyderabad</li>
                            <li>Hyderabad &rarr; Vijayawada</li>
                            <li>Vijayawada &rarr; Visakhapatnam</li>
                            <li>Hyderabad &rarr; Bengaluru</li>
                            <li>Vijayawada &rarr; Tirupati</li>
                        </ul>
                    </div>
                    <div>
                        <h4 className="footer-heading">Microservices</h4>
                        <ul className="footer-list">
                            <li>AuthService (8081) &amp; PassengerService (8082)</li>
                            <li>BusService (8083) &amp; RouteService (8084)</li>
                            <li>BookingService (8085) &amp; PaymentService (8086)</li>
                            <li>NotificationService (8087)</li>
                            <li>Eureka (8761) &amp; Gateway (8080)</li>
                        </ul>
                    </div>
                </div>
                <div className="footer-bottom">
                    <span>&copy; 2026 BusReserve Capstone Project</span>
                    <span>Case Study #14 &mdash; Online Bus Ticket Reservation System</span>
                </div>
            </div>
        </footer>
    );
}
