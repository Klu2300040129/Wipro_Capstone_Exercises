// ==========================================================================
// ROUTE DATA INITIALIZER
// Seeds Vijayawada <-> Hyderabad and popular AP/Telangana routes & schedules
// ==========================================================================
package com.busreservation.route.config;

import com.busreservation.route.model.Route;
import com.busreservation.route.model.RouteStop;
import com.busreservation.route.model.Schedule;
import com.busreservation.route.repository.RouteRepository;
import com.busreservation.route.repository.ScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);

    private final RouteRepository routeRepository;
    private final ScheduleRepository scheduleRepository;

    public DataInitializer(RouteRepository routeRepository, ScheduleRepository scheduleRepository) {
        this.routeRepository = routeRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Override
    public void run(String... args) {
        Route vjaToHyd = ensureRoute("Vijayawada", "Hyderabad", 275, 330, 699,
                List.of("PNBS Bus Station", "Benz Circle", "RTC Cross Roads", "Gollapudi", "Ibrahimpatnam"),
                List.of("LB Nagar", "Dilsukhnagar", "Ameerpet", "KPHB Colony", "Miyapur"));

        Route hydToVja = ensureRoute("Hyderabad", "Vijayawada", 275, 330, 699,
                List.of("Miyapur", "KPHB Colony", "Ameerpet", "LB Nagar"),
                List.of("Ibrahimpatnam", "Gollapudi", "Benz Circle", "PNBS Bus Station"));

        Route vjaToVizag = ensureRoute("Vijayawada", "Visakhapatnam", 350, 420, 799,
                List.of("PNBS Bus Station", "Benz Circle", "Gannavaram"),
                List.of("Gajuwaka", "NAD Junction", "RTC Complex Vizag"));

        Route hydToBlr = ensureRoute("Hyderabad", "Bengaluru", 570, 540, 1199,
                List.of("KPHB Colony", "Ameerpet", "Shamshabad"),
                List.of("Hebbal", "Majestic", "Electronic City"));

        Route vjaToTpt = ensureRoute("Vijayawada", "Tirupati", 410, 480, 899,
                List.of("PNBS Bus Station", "Guntur Bypass"),
                List.of("Renigunta", "Alipiri", "APS RTC Central Tirupati"));

        if (scheduleRepository.count() > 0) {
            return;
        }

        // Seed schedules for today + next 6 days so search always has rich results
        LocalDate today = LocalDate.now();
        for (int day = 0; day < 7; day++) {
            LocalDate date = today.plusDays(day);

            // Case study corridor: Vijayawada -> Hyderabad (5 departures daily)
            addSchedule(vjaToHyd, 1L, "Orange Volvo 9600", "AP16TX1001", "AC SLEEPER",
                    "Orange Tours & Travels", date, "21:30", "03:00", 1150, 30);
            addSchedule(vjaToHyd, 2L, "Morning Star Express", "AP16TX2002", "AC SLEEPER",
                    "Morning Star Travels", date, "22:15", "03:45", 990, 30);
            addSchedule(vjaToHyd, 3L, "Garuda Plus Multi-Axle", "AP16Z3003", "AC SEMI-SLEEPER",
                    "APSRTC Garuda Plus", date, "06:30", "12:00", 720, 40);
            addSchedule(vjaToHyd, 4L, "Kaveri Scania Gold", "TS09UB4004", "AC SLEEPER",
                    "Kaveri Travels", date, "23:00", "04:30", 1080, 28);
            addSchedule(vjaToHyd, 5L, "Rajadhani Super Luxury", "TS09Z5005", "AC SEATER",
                    "TSRTC Rajadhani", date, "14:00", "19:30", 650, 40);

            // Return corridor: Hyderabad -> Vijayawada
            addSchedule(hydToVja, 1L, "Orange Volvo 9600", "AP16TX1001", "AC SLEEPER",
                    "Orange Tours & Travels", date, "22:00", "03:30", 1120, 30);
            addSchedule(hydToVja, 3L, "Garuda Plus Multi-Axle", "AP16Z3003", "AC SEMI-SLEEPER",
                    "APSRTC Garuda Plus", date, "07:00", "12:30", 720, 40);

            // Other popular corridors
            addSchedule(vjaToVizag, 2L, "Morning Star Express", "AP16TX2002", "AC SLEEPER",
                    "Morning Star Travels", date, "21:00", "04:00", 950, 30);
            addSchedule(hydToBlr, 4L, "Kaveri Scania Gold", "TS09UB4004", "AC SLEEPER",
                    "Kaveri Travels", date, "20:30", "05:30", 1390, 28);
            addSchedule(vjaToTpt, 3L, "Garuda Plus Multi-Axle", "AP16Z3003", "AC SEMI-SLEEPER",
                    "APSRTC Garuda Plus", date, "20:00", "04:00", 880, 40);
        }
        LOG.info("[ROUTE-SEED] Seeded {} routes and {} schedules", routeRepository.count(), scheduleRepository.count());
    }

    private Route ensureRoute(
            String source, String destination, int distanceKm, int durationMin, double baseFare,
            List<String> boarding, List<String> dropping
    ) {
        return routeRepository.findBySourceCityIgnoreCaseAndDestinationCityIgnoreCase(source, destination)
                .orElseGet(() -> {
                    Route route = new Route();
                    route.setSourceCity(source);
                    route.setDestinationCity(destination);
                    route.setDistanceKm(distanceKm);
                    route.setEstimatedDurationMinutes(durationMin);
                    route.setBaseFare(BigDecimal.valueOf(baseFare));
                    route.setActive(true);
                    int seq = 1;
                    for (String b : boarding) {
                        route.getStops().add(new RouteStop(route, b, "BOARDING", seq++, (seq - 2) * 15));
                    }
                    for (String d : dropping) {
                        route.getStops().add(new RouteStop(route, d, "DROPPING", seq++, durationMin));
                    }
                    return routeRepository.save(route);
                });
    }

    private void addSchedule(
            Route route, Long busId, String busName, String busNumber, String busType,
            String operatorName, LocalDate date, String dep, String arr, double fare, int seats
    ) {
        Schedule schedule = new Schedule();
        schedule.setRoute(route);
        schedule.setBusId(busId);
        schedule.setBusName(busName);
        schedule.setBusNumber(busNumber);
        schedule.setBusType(busType);
        schedule.setOperatorName(operatorName);
        schedule.setTravelDate(date);
        schedule.setDepartureTime(LocalTime.parse(dep));
        schedule.setArrivalTime(LocalTime.parse(arr));
        schedule.setFare(BigDecimal.valueOf(fare));
        schedule.setTotalSeats(seats);
        schedule.setAvailableSeats(seats);
        schedule.setStatus("SCHEDULED");
        scheduleRepository.save(schedule);
    }
}
