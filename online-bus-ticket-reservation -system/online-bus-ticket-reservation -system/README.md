# Online Bus Ticket Reservation System (Capstone Project #14)

Full-stack end-to-end **Online Bus Ticket Reservation System** built with **React JS (Vite)** and **Spring Boot 3.3.5 microservices** on **Java 21** (`Eureka`, `API Gateway`, `JWT`, `RBAC`, `MySQL`, `Spring Data JPA`, `OpenFeign`, `Resilience4J`, `Apache Kafka`, `Swagger/OpenAPI`, `JUnit 5 + Mockito`).

---

## Folder Structure

```text
online-bus-ticket-reservation -system/
├── frontend/                   # React JS + Vite (strict modular ES2022 JS)
├── backend/                    # Spring Boot 3.3.5 / Java 21 Maven Multi-Module Project
│   ├── eureka-server/          # Port 8761 - Service Discovery Registry
│   ├── api-gateway/            # Port 8080 - Spring Cloud Gateway + JWT Filter + CORS
│   ├── auth-service/           # Port 8081 - Auth, JWT, BCrypt, RBAC, Kafka Producer
│   ├── passenger-service/      # Port 8082 - Profile (1:1 Address, 1:N Travellers, M:N Prefs)
│   ├── bus-service/            # Port 8083 - Operators, Buses, Amenities, Seat Layouts
│   ├── route-service/          # Port 8084 - Routes, Stops, Schedules, Search, Feign+CB
│   ├── booking-service/        # Port 8085 - Seat Booking, PNR, E-Ticket, Refunds, Kafka
│   ├── payment-service/        # Port 8086 - Payment Processing, Refunds, Kafka Producer
│   └── notification-service/   # Port 8087 - Kafka Consumer & Notification Log API
├── database/
│   └── schema.sql              # Complete MySQL schema for all 7 service databases
├── documentation/
│   ├── ARCHITECTURE.md         # System architecture diagram & data flow
│   └── BusReserve.postman_collection.json
├── docker-compose.yml          # Optional Kafka + MySQL stack
└── README.md
```

---

## Demo Accounts (Pre-seeded on Startup)

| Role | Email | Password |
|---|---|---|
| **Passenger** | `passenger@busreserve.com` | `Passenger@123` |
| **Operator** | `operator@busreserve.com` | `Operator@123` |
| **Admin** | `admin@busreserve.com` | `Admin@123` |

---

## Quick Start Guide

### 1. Database Setup
Ensure MySQL 8 is running on `localhost:3306` (default credentials configured for local MySQL, override with `DB_USER` / `DB_PASSWORD`).
Each microservice auto-creates its own database (`createDatabaseIfNotExist=true`), or you can execute:
```sql
SOURCE database/schema.sql;
```

### 2. Optional: Start Kafka (Event Messaging)
```powershell
docker compose up -d kafka
```
Then set `$env:KAFKA_ENABLED = "true"` before starting `passenger-service` and `notification-service`.
> **Note:** Services gracefully fall back to direct REST notification dispatch when Kafka is offline so the entire app works seamlessly even without Docker!

### 3. Build & Test Backend
Install JDK 21 and Maven 3.9+ before building.
```powershell
cd backend
mvn test
```

### 4. Run Backend Microservices (Recommended Order)
Open separate terminals (or run via your IDE) starting with Eureka Server:
1. `mvn -f backend/eureka-server/pom.xml spring-boot:run`
2. `mvn -f backend/api-gateway/pom.xml spring-boot:run`
3. `mvn -f backend/auth-service/pom.xml spring-boot:run`
4. `mvn -f backend/passenger-service/pom.xml spring-boot:run`
5. `mvn -f backend/bus-service/pom.xml spring-boot:run`
6. `mvn -f backend/route-service/pom.xml spring-boot:run`
7. `mvn -f backend/payment-service/pom.xml spring-boot:run`
8. `mvn -f backend/notification-service/pom.xml spring-boot:run`
9. `mvn -f backend/booking-service/pom.xml spring-boot:run`

### 5. Run React Frontend
```powershell
cd frontend
npm install
npm run dev
```
Open **http://localhost:5173** and try the Case Study scenario: **Vijayawada → Hyderabad → Select Seat → Pay → Download E-Ticket!**

---

## Key URLs

- **Frontend App:** `http://localhost:5173`
- **API Gateway:** `http://localhost:8080`
- **Eureka Dashboard:** `http://localhost:8761`
- **Swagger UIs:** `http://localhost:<8081..8087>/swagger-ui.html`
