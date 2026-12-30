// ==========================================================================
// BUS DATA INITIALIZER
// Seeds operators, amenities, and buses serving Vijayawada <-> Hyderabad
// ==========================================================================
package com.busreservation.bus.config;

import com.busreservation.bus.dto.BusRequest;
import com.busreservation.bus.model.Amenity;
import com.busreservation.bus.model.Operator;
import com.busreservation.bus.repository.AmenityRepository;
import com.busreservation.bus.repository.BusRepository;
import com.busreservation.bus.repository.OperatorRepository;
import com.busreservation.bus.service.BusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);

    private final OperatorRepository operatorRepository;
    private final AmenityRepository amenityRepository;
    private final BusRepository busRepository;
    private final BusService busService;

    public DataInitializer(
            OperatorRepository operatorRepository,
            AmenityRepository amenityRepository,
            BusRepository busRepository,
            BusService busService
    ) {
        this.operatorRepository = operatorRepository;
        this.amenityRepository = amenityRepository;
        this.busRepository = busRepository;
        this.busService = busService;
    }

    @Override
    public void run(String... args) {
        ensureAmenity("WiFi", "High-speed onboard WiFi");
        ensureAmenity("Charging Point", "USB & AC power socket at every seat");
        ensureAmenity("Water Bottle", "Complimentary mineral water bottle");
        ensureAmenity("Blanket", "Fresh sanitized blanket & pillow");
        ensureAmenity("GPS Tracking", "Live bus tracking link");
        ensureAmenity("CCTV", "24x7 coach safety surveillance");
        ensureAmenity("Reading Light", "Individual LED reading lamp");

        Operator orange = ensureOperator("Orange Tours & Travels", "support@orangetours.in", "040-22221111", 4.65);
        Operator morningStar = ensureOperator("Morning Star Travels", "care@morningstartravels.in", "0866-2477888", 4.50);
        Operator apsrtc = ensureOperator("APSRTC Garuda Plus", "helpdesk@apsrtc.ap.gov.in", "0866-2570005", 4.40);
        Operator kaveri = ensureOperator("Kaveri Travels", "support@kaveritravels.in", "040-66669999", 4.35);
        Operator tsrtc = ensureOperator("TSRTC Rajadhani", "support@tsrtc.telangana.gov.in", "040-69440000", 4.25);

        ensureBus("AP16TX1001", "Orange Volvo 9600", "AC SLEEPER", 30, orange.getId(),
                List.of("WiFi", "Charging Point", "Water Bottle", "Blanket", "GPS Tracking", "Reading Light"));
        ensureBus("AP16TX2002", "Morning Star Express", "AC SLEEPER", 30, morningStar.getId(),
                List.of("Charging Point", "Water Bottle", "Blanket", "GPS Tracking", "CCTV"));
        ensureBus("AP16Z3003", "Garuda Plus Multi-Axle", "AC SEMI-SLEEPER", 40, apsrtc.getId(),
                List.of("Charging Point", "Water Bottle", "GPS Tracking", "CCTV"));
        ensureBus("TS09UB4004", "Kaveri Scania Gold", "AC SLEEPER", 28, kaveri.getId(),
                List.of("WiFi", "Charging Point", "Blanket", "GPS Tracking", "Reading Light"));
        ensureBus("TS09Z5005", "Rajadhani Super Luxury", "AC SEATER", 40, tsrtc.getId(),
                List.of("Charging Point", "Water Bottle", "CCTV"));
    }

    private void ensureAmenity(String name, String description) {
        if (amenityRepository.findByNameIgnoreCase(name).isEmpty()) {
            amenityRepository.save(new Amenity(name, description));
        }
    }

    private Operator ensureOperator(String name, String email, String phone, double rating) {
        return operatorRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            Operator op = new Operator();
            op.setName(name);
            op.setContactEmail(email);
            op.setContactPhone(phone);
            op.setRating(BigDecimal.valueOf(rating));
            op.setActive(true);
            return operatorRepository.save(op);
        });
    }

    private void ensureBus(String number, String name, String type, int seats, Long opId, List<String> amenities) {
        if (busRepository.existsByBusNumberIgnoreCase(number)) {
            return;
        }
        BusRequest req = new BusRequest();
        req.setBusNumber(number);
        req.setBusName(name);
        req.setBusType(type);
        req.setTotalSeats(seats);
        req.setOperatorId(opId);
        req.setAmenityNames(amenities);
        busService.createBus(req);
        LOG.info("[BUS-SEED] Added bus {} ({})", name, number);
    }
}
