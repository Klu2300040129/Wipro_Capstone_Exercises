-- ==========================================================================
-- ONLINE BUS TICKET RESERVATION SYSTEM - COMPLETE MYSQL DATABASE SCRIPT
-- Creates separate databases per microservice + initial seed data
-- Default Case Study Route: Vijayawada -> Hyderabad
-- ==========================================================================

CREATE DATABASE IF NOT EXISTS bus_auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bus_passenger_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bus_fleet_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bus_route_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bus_booking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bus_payment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bus_notification_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- ==========================================================================
-- 1. AUTH SERVICE TABLES (bus_auth_db)
-- ==========================================================================
USE bus_auth_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ==========================================================================
-- 2. PASSENGER SERVICE TABLES (bus_passenger_db)
-- Demonstrates One-to-One (address), One-to-Many (saved_travellers),
-- and Many-to-Many (passenger_preferences)
-- ==========================================================================
USE bus_passenger_db;

CREATE TABLE IF NOT EXISTS addresses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    street VARCHAR(200) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS passengers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    auth_user_id BIGINT UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    gender VARCHAR(20),
    date_of_birth DATE,
    address_id BIGINT UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_passenger_address FOREIGN KEY (address_id) REFERENCES addresses(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS saved_travellers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    passenger_id BIGINT NOT NULL,
    traveller_name VARCHAR(120) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(20) NOT NULL,
    seat_preference VARCHAR(30),
    CONSTRAINT fk_traveller_passenger FOREIGN KEY (passenger_id) REFERENCES passengers(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS travel_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    label VARCHAR(80) NOT NULL
);

CREATE TABLE IF NOT EXISTS passenger_preferences (
    passenger_id BIGINT NOT NULL,
    preference_id BIGINT NOT NULL,
    PRIMARY KEY (passenger_id, preference_id),
    CONSTRAINT fk_pp_passenger FOREIGN KEY (passenger_id) REFERENCES passengers(id) ON DELETE CASCADE,
    CONSTRAINT fk_pp_preference FOREIGN KEY (preference_id) REFERENCES travel_preferences(id) ON DELETE CASCADE
);

INSERT IGNORE INTO travel_preferences (code, label) VALUES
    ('WINDOW_SEAT', 'Window Seat'),
    ('LOWER_BERTH', 'Lower Berth'),
    ('AC_COACH', 'AC Coach Only'),
    ('OVERNIGHT', 'Overnight Journey'),
    ('CHARGING_PORT', 'USB Charging Port');

-- ==========================================================================
-- 3. BUS SERVICE TABLES (bus_fleet_db)
-- Demonstrates One-to-Many (operator -> buses, bus -> seats)
-- and Many-to-Many (bus <-> amenities)
-- ==========================================================================
USE bus_fleet_db;

CREATE TABLE IF NOT EXISTS operators (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    contact_email VARCHAR(160) NOT NULL,
    contact_phone VARCHAR(20) NOT NULL,
    rating DECIMAL(3,2) DEFAULT 4.20,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS amenities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(60) NOT NULL UNIQUE,
    description VARCHAR(180)
);

CREATE TABLE IF NOT EXISTS buses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bus_number VARCHAR(40) NOT NULL UNIQUE,
    bus_name VARCHAR(120) NOT NULL,
    bus_type VARCHAR(40) NOT NULL,
    total_seats INT NOT NULL,
    operator_id BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bus_operator FOREIGN KEY (operator_id) REFERENCES operators(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS bus_amenities (
    bus_id BIGINT NOT NULL,
    amenity_id BIGINT NOT NULL,
    PRIMARY KEY (bus_id, amenity_id),
    CONSTRAINT fk_ba_bus FOREIGN KEY (bus_id) REFERENCES buses(id) ON DELETE CASCADE,
    CONSTRAINT fk_ba_amenity FOREIGN KEY (amenity_id) REFERENCES amenities(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS seats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bus_id BIGINT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    seat_type VARCHAR(20) NOT NULL,
    deck VARCHAR(15) NOT NULL,
    price_multiplier DECIMAL(4,2) DEFAULT 1.00,
    CONSTRAINT uq_bus_seat UNIQUE (bus_id, seat_number),
    CONSTRAINT fk_seat_bus FOREIGN KEY (bus_id) REFERENCES buses(id) ON DELETE CASCADE
);

-- ==========================================================================
-- 4. ROUTE SERVICE TABLES (bus_route_db)
-- ==========================================================================
USE bus_route_db;

CREATE TABLE IF NOT EXISTS routes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_city VARCHAR(100) NOT NULL,
    destination_city VARCHAR(100) NOT NULL,
    distance_km INT NOT NULL,
    estimated_duration_minutes INT NOT NULL,
    base_fare DECIMAL(10,2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_route_cities UNIQUE (source_city, destination_city)
);

CREATE TABLE IF NOT EXISTS route_stops (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_id BIGINT NOT NULL,
    stop_name VARCHAR(120) NOT NULL,
    stop_type VARCHAR(20) NOT NULL,
    sequence_order INT NOT NULL,
    offset_minutes INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_stop_route FOREIGN KEY (route_id) REFERENCES routes(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_id BIGINT NOT NULL,
    bus_id BIGINT NOT NULL,
    bus_name VARCHAR(120),
    bus_number VARCHAR(40),
    bus_type VARCHAR(40),
    operator_name VARCHAR(120),
    travel_date DATE NOT NULL,
    departure_time TIME NOT NULL,
    arrival_time TIME NOT NULL,
    fare DECIMAL(10,2) NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    status VARCHAR(25) NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT fk_schedule_route FOREIGN KEY (route_id) REFERENCES routes(id) ON DELETE CASCADE
);

-- ==========================================================================
-- 5. BOOKING SERVICE TABLES (bus_booking_db)
-- ==========================================================================
USE bus_booking_db;

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pnr_number VARCHAR(20) NOT NULL UNIQUE,
    passenger_id BIGINT,
    passenger_name VARCHAR(120) NOT NULL,
    passenger_email VARCHAR(160) NOT NULL,
    passenger_phone VARCHAR(20) NOT NULL,
    schedule_id BIGINT NOT NULL,
    bus_id BIGINT NOT NULL,
    bus_name VARCHAR(120),
    bus_number VARCHAR(40),
    operator_name VARCHAR(120),
    source_city VARCHAR(100) NOT NULL,
    destination_city VARCHAR(100) NOT NULL,
    travel_date DATE NOT NULL,
    departure_time VARCHAR(16),
    arrival_time VARCHAR(16),
    boarding_point VARCHAR(140),
    dropping_point VARCHAR(140),
    total_amount DECIMAL(10,2) NOT NULL,
    refund_amount DECIMAL(10,2) DEFAULT 0.00,
    payment_reference VARCHAR(60),
    payment_status VARCHAR(30) DEFAULT 'PENDING',
    booking_status VARCHAR(30) NOT NULL DEFAULT 'PENDING_PAYMENT',
    cancellation_reason VARCHAR(255),
    booked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    cancelled_at TIMESTAMP NULL
);

CREATE TABLE IF NOT EXISTS booking_seats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    passenger_name VARCHAR(120) NOT NULL,
    passenger_age INT NOT NULL,
    passenger_gender VARCHAR(20) NOT NULL,
    seat_fare DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_bs_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

-- ==========================================================================
-- 6. PAYMENT SERVICE TABLES (bus_payment_db)
-- ==========================================================================
USE bus_payment_db;

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_ref VARCHAR(60) NOT NULL UNIQUE,
    booking_id BIGINT NOT NULL,
    pnr_number VARCHAR(20) NOT NULL,
    passenger_email VARCHAR(160) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    refund_amount DECIMAL(10,2) DEFAULT 0.00,
    refund_ref VARCHAR(60),
    refund_reason VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    refunded_at TIMESTAMP NULL
);

-- ==========================================================================
-- 7. NOTIFICATION SERVICE TABLES (bus_notification_db)
-- ==========================================================================
USE bus_notification_db;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_email VARCHAR(160) NOT NULL,
    event_type VARCHAR(60) NOT NULL,
    topic VARCHAR(80) NOT NULL,
    subject VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    reference_id VARCHAR(60),
    status VARCHAR(30) NOT NULL DEFAULT 'DELIVERED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
