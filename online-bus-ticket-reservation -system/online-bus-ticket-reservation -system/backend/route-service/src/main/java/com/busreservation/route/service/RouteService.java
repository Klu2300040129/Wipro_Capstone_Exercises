// ==========================================================================
// ROUTE & SCHEDULE BUSINESS SERVICE
// Enriches schedules with BUS-SERVICE via OpenFeign + Resilience4J fallback
// ==========================================================================
package com.busreservation.route.service;

import com.busreservation.route.client.BusServiceClient;
import com.busreservation.route.dto.RouteRequest;
import com.busreservation.route.dto.ScheduleRequest;
import com.busreservation.route.exception.ResourceNotFoundException;
import com.busreservation.route.model.Route;
import com.busreservation.route.model.RouteStop;
import com.busreservation.route.model.Schedule;
import com.busreservation.route.repository.RouteRepository;
import com.busreservation.route.repository.ScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class RouteService {

    private static final Logger LOG = LoggerFactory.getLogger(RouteService.class);

    private final RouteRepository routeRepository;
    private final ScheduleRepository scheduleRepository;
    private final BusServiceClient busServiceClient;

    public RouteService(
            RouteRepository routeRepository,
            ScheduleRepository scheduleRepository,
            BusServiceClient busServiceClient
    ) {
        this.routeRepository = routeRepository;
        this.scheduleRepository = scheduleRepository;
        this.busServiceClient = busServiceClient;
    }

    // Routes CRUD
    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }

    public Route getRouteById(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found with id: " + id));
    }

    public List<String> getAvailableCities() {
        Set<String> cities = new LinkedHashSet<>();
        for (Route route : routeRepository.findAll()) {
            cities.add(route.getSourceCity());
            cities.add(route.getDestinationCity());
        }
        return new ArrayList<>(cities);
    }

    @Transactional
    public Route createRoute(RouteRequest request) {
        routeRepository.findBySourceCityIgnoreCaseAndDestinationCityIgnoreCase(
                request.getSourceCity().trim(),
                request.getDestinationCity().trim()
        ).ifPresent(existing -> {
            throw new IllegalArgumentException("Route already exists between these cities");
        });

        Route route = new Route();
        route.setSourceCity(request.getSourceCity().trim());
        route.setDestinationCity(request.getDestinationCity().trim());
        route.setDistanceKm(request.getDistanceKm());
        route.setEstimatedDurationMinutes(request.getEstimatedDurationMinutes());
        route.setBaseFare(request.getBaseFare());
        route.setActive(true);

        List<RouteStop> stops = new ArrayList<>();
        int seq = 1;
        if (request.getBoardingPoints() != null) {
            for (String point : request.getBoardingPoints()) {
                stops.add(new RouteStop(route, point.trim(), "BOARDING", seq++, (seq - 2) * 15));
            }
        }
        if (request.getDroppingPoints() != null) {
            for (String point : request.getDroppingPoints()) {
                stops.add(new RouteStop(route, point.trim(), "DROPPING", seq++, route.getEstimatedDurationMinutes()));
            }
        }
        route.setStops(stops);
        return routeRepository.save(route);
    }

    @Transactional
    public Route updateRoute(Long id, RouteRequest request) {
        Route route = getRouteById(id);
        route.setSourceCity(request.getSourceCity().trim());
        route.setDestinationCity(request.getDestinationCity().trim());
        route.setDistanceKm(request.getDistanceKm());
        route.setEstimatedDurationMinutes(request.getEstimatedDurationMinutes());
        route.setBaseFare(request.getBaseFare());
        return routeRepository.save(route);
    }

    @Transactional
    public void deleteRoute(Long id) {
        routeRepository.delete(getRouteById(id));
    }

    // Schedules CRUD & Search
    public List<Schedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    public Schedule getScheduleById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found with id: " + id));
    }

    public List<Schedule> searchSchedules(String source, String destination, LocalDate travelDate) {
        if (source == null || source.isBlank() || destination == null || destination.isBlank()) {
            return scheduleRepository.findAll();
        }
        if (travelDate != null) {
            List<Schedule> exact = scheduleRepository.searchSchedules(source.trim(), destination.trim(), travelDate);
            if (!exact.isEmpty()) {
                return exact;
            }
        }
        return scheduleRepository.searchSchedulesByCities(source.trim(), destination.trim());
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public Schedule createSchedule(ScheduleRequest request) {
        Route route = getRouteById(request.getRouteId());
        Schedule schedule = new Schedule();
        schedule.setRoute(route);
        schedule.setBusId(request.getBusId());
        schedule.setBusName(request.getBusName());
        schedule.setBusNumber(request.getBusNumber());
        schedule.setBusType(request.getBusType());
        schedule.setOperatorName(request.getOperatorName());
        schedule.setTotalSeats(request.getTotalSeats() != null ? request.getTotalSeats() : 30);

        // Enrich metadata from BUS-SERVICE via OpenFeign when missing
        if (schedule.getBusName() == null || schedule.getBusName().isBlank()) {
            try {
                Map<String, Object> response = busServiceClient.getBusById(request.getBusId());
                if (response != null && response.get("data") instanceof Map<?, ?> busData) {
                    schedule.setBusName(String.valueOf(busData.get("busName")));
                    schedule.setBusNumber(String.valueOf(busData.get("busNumber")));
                    schedule.setBusType(String.valueOf(busData.get("busType")));
                    if (busData.get("totalSeats") instanceof Number num) {
                        schedule.setTotalSeats(num.intValue());
                    }
                    if (busData.get("operator") instanceof Map<?, ?> opData) {
                        schedule.setOperatorName(String.valueOf(opData.get("name")));
                    }
                }
            } catch (Exception ex) {
                LOG.warn("[ROUTE] Could not enrich bus metadata via Feign: {}", ex.getMessage());
            }
        }

        schedule.setTravelDate(request.getTravelDate());
        schedule.setDepartureTime(request.getDepartureTime());
        schedule.setArrivalTime(request.getArrivalTime());
        schedule.setFare(request.getFare());
        schedule.setAvailableSeats(schedule.getTotalSeats());
        schedule.setStatus("SCHEDULED");
        return scheduleRepository.save(schedule);
    }

    // Reserve seats when a booking is created
    @Transactional
    public Schedule reserveSeats(Long scheduleId, int seatCount) {
        Schedule schedule = getScheduleById(scheduleId);
        if (seatCount <= 0) {
            throw new IllegalArgumentException("Seat count must be positive");
        }
        if (schedule.getAvailableSeats() < seatCount) {
            throw new IllegalStateException("Not enough seats available on schedule " + scheduleId);
        }
        schedule.setAvailableSeats(schedule.getAvailableSeats() - seatCount);
        return scheduleRepository.save(schedule);
    }

    // Release seats when a booking is cancelled
    @Transactional
    public Schedule releaseSeats(Long scheduleId, int seatCount) {
        Schedule schedule = getScheduleById(scheduleId);
        int updated = Math.min(schedule.getTotalSeats(), schedule.getAvailableSeats() + Math.max(seatCount, 0));
        schedule.setAvailableSeats(updated);
        return scheduleRepository.save(schedule);
    }

    @Transactional
    public void deleteSchedule(Long id) {
        scheduleRepository.delete(getScheduleById(id));
    }
}
