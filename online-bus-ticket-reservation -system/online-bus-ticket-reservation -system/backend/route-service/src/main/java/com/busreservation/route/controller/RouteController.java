// ==========================================================================
// ROUTE & SCHEDULE REST CONTROLLER
// ==========================================================================
package com.busreservation.route.controller;

import com.busreservation.route.dto.ApiResponse;
import com.busreservation.route.dto.RouteRequest;
import com.busreservation.route.dto.ScheduleRequest;
import com.busreservation.route.model.Route;
import com.busreservation.route.model.Schedule;
import com.busreservation.route.service.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Routes & Schedules", description = "Bus Routes, Boarding/Dropping Stops, Schedules & Search")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    // Routes
    @GetMapping("/routes")
    @Operation(summary = "List all routes with boarding/dropping stops")
    public ResponseEntity<ApiResponse<List<Route>>> getAllRoutes() {
        return ResponseEntity.ok(ApiResponse.ok("Routes fetched", routeService.getAllRoutes()));
    }

    @GetMapping("/routes/cities")
    @Operation(summary = "List all distinct cities covered by active routes")
    public ResponseEntity<ApiResponse<List<String>>> getCities() {
        return ResponseEntity.ok(ApiResponse.ok("Cities fetched", routeService.getAvailableCities()));
    }

    @GetMapping("/routes/{id}")
    @Operation(summary = "Get route by ID")
    public ResponseEntity<ApiResponse<Route>> getRouteById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Route fetched", routeService.getRouteById(id)));
    }

    @PostMapping("/routes")
    @Operation(summary = "Create a new route with stops")
    public ResponseEntity<ApiResponse<Route>> createRoute(@Valid @RequestBody RouteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Route created", routeService.createRoute(request)));
    }

    @PutMapping("/routes/{id}")
    @Operation(summary = "Update a route")
    public ResponseEntity<ApiResponse<Route>> updateRoute(@PathVariable Long id, @Valid @RequestBody RouteRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Route updated", routeService.updateRoute(id, request)));
    }

    @DeleteMapping("/routes/{id}")
    @Operation(summary = "Delete a route")
    public ResponseEntity<ApiResponse<Void>> deleteRoute(@PathVariable Long id) {
        routeService.deleteRoute(id);
        return ResponseEntity.ok(ApiResponse.ok("Route deleted", null));
    }

    // Schedules
    @GetMapping("/schedules")
    @Operation(summary = "List all scheduled bus trips")
    public ResponseEntity<ApiResponse<List<Schedule>>> getAllSchedules() {
        return ResponseEntity.ok(ApiResponse.ok("Schedules fetched", routeService.getAllSchedules()));
    }

    @GetMapping("/schedules/search")
    @Operation(summary = "Search buses by source city, destination city, and travel date")
    public ResponseEntity<ApiResponse<List<Schedule>>> searchSchedules(
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        List<Schedule> results = routeService.searchSchedules(source, destination, date);
        return ResponseEntity.ok(ApiResponse.ok("Schedules found: " + results.size(), results));
    }

    @GetMapping("/schedules/{id}")
    @Operation(summary = "Get schedule details by ID")
    public ResponseEntity<ApiResponse<Schedule>> getScheduleById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Schedule fetched", routeService.getScheduleById(id)));
    }

    @PostMapping("/schedules")
    @Operation(summary = "Create a new bus schedule")
    public ResponseEntity<ApiResponse<Schedule>> createSchedule(@Valid @RequestBody ScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Schedule created", routeService.createSchedule(request)));
    }

    @PostMapping("/schedules/{id}/reserve")
    @Operation(summary = "Decrement available seat count after booking")
    public ResponseEntity<ApiResponse<Schedule>> reserveSeats(
            @PathVariable Long id,
            @RequestParam int count
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Seats reserved", routeService.reserveSeats(id, count)));
    }

    @PostMapping("/schedules/{id}/release")
    @Operation(summary = "Increment available seat count after cancellation")
    public ResponseEntity<ApiResponse<Schedule>> releaseSeats(
            @PathVariable Long id,
            @RequestParam int count
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Seats released", routeService.releaseSeats(id, count)));
    }

    @DeleteMapping("/schedules/{id}")
    @Operation(summary = "Delete a schedule")
    public ResponseEntity<ApiResponse<Void>> deleteSchedule(@PathVariable Long id) {
        routeService.deleteSchedule(id);
        return ResponseEntity.ok(ApiResponse.ok("Schedule deleted", null));
    }
}
