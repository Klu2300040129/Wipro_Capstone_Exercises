# System Architecture — Online Bus Ticket Reservation System

```mermaid
flowchart TB
    Client["React JS + Vite Frontend (5173)"] --> GW["Spring Cloud API Gateway (8080)<br/>CORS + JWT Validation Filter"]
    GW --> Eureka["Eureka Discovery Server (8761)"]

    GW --> Auth["AuthService (8081)<br/>bus_auth_db"]
    GW --> Passenger["PassengerService (8082)<br/>bus_passenger_db"]
    GW --> Bus["BusService (8083)<br/>bus_fleet_db"]
    GW --> Route["RouteService (8084)<br/>bus_route_db"]
    GW --> Booking["BookingService (8085)<br/>bus_booking_db"]
    GW --> Payment["PaymentService (8086)<br/>bus_payment_db"]
    GW --> Notif["NotificationService (8087)<br/>bus_notification_db"]

    Route -- "OpenFeign + Resilience4J CB" --> Bus
    Booking -- "OpenFeign + Resilience4J CB" --> Route
    Booking -- "OpenFeign + Resilience4J CB" --> Payment
    Booking -- "Fallback Dispatch" --> Notif

    Auth -. "passenger-events" .-> Kafka[("Apache Kafka<br/>Event Broker")]
    Booking -. "booking-events" .-> Kafka
    Payment -. "payment-events" .-> Kafka
    Kafka -.-> Passenger
    Kafka -.-> Notif
```

## Case Study Scenario: Vijayawada → Hyderabad E-Ticket Flow

1. Passenger searches `Vijayawada → Hyderabad` on `HomePage` → calls `GET /api/schedules/search` via API Gateway → `RouteService`.
2. Passenger clicks **Select Seats** → `SeatSelectionPage` fetches live seat layout from `BusService` and already-booked seats from `BookingService`.
3. Passenger selects seats, picks boarding point (`Benz Circle`) & dropping point (`Ameerpet`), enters traveller details, and submits payment.
4. `BookingService` verifies no seat conflicts, generates unique `PNR`, decrements seats via OpenFeign call to `RouteService`, processes payment via OpenFeign call to `PaymentService`, emits `booking-events` to Kafka, and notifies `NotificationService`.
5. Passenger lands on `TicketPage` (`/ticket/:pnr`) to **Print** or **Download** the official e-ticket.
6. Cancellation in `MyBookingsPage` applies the tiered refund policy (`90%` ≥ 2 days, `75%` 1 day, `50%` same day), releases seats in `RouteService`, refunds in `PaymentService`, and sends a cancellation alert.
