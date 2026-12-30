// ==========================================================================
// BUS, OPERATOR & AMENITY REST CONTROLLER
// ==========================================================================
package com.busreservation.bus.controller;

import com.busreservation.bus.dto.ApiResponse;
import com.busreservation.bus.dto.BusRequest;
import com.busreservation.bus.dto.OperatorRequest;
import com.busreservation.bus.model.Amenity;
import com.busreservation.bus.model.Bus;
import com.busreservation.bus.model.Operator;
import com.busreservation.bus.service.BusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Buses & Operators", description = "Fleet Management, Operators, Amenities, and Seat Layouts")
public class BusController {

    private final BusService busService;

    public BusController(BusService busService) {
        this.busService = busService;
    }

    // Buses
    @GetMapping("/buses")
    @Operation(summary = "List buses with pagination, sorting, search, and type filter")
    public ResponseEntity<ApiResponse<Page<Bus>>> getAllBuses(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String busType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "busName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Buses fetched",
                busService.getAllBuses(search, busType, page, size, sortBy, direction)));
    }

    @GetMapping("/buses/all")
    @Operation(summary = "List all buses without pagination")
    public ResponseEntity<ApiResponse<List<Bus>>> getAllBusesList() {
        return ResponseEntity.ok(ApiResponse.ok("All buses fetched", busService.getAllBusesList()));
    }

    @GetMapping("/buses/{id}")
    @Operation(summary = "Get bus details including seats and amenities")
    public ResponseEntity<ApiResponse<Bus>> getBusById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Bus fetched", busService.getBusById(id)));
    }

    @PostMapping("/buses")
    @Operation(summary = "Create a new bus and auto-generate seats")
    public ResponseEntity<ApiResponse<Bus>> createBus(@Valid @RequestBody BusRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Bus created", busService.createBus(request)));
    }

    @PutMapping("/buses/{id}")
    @Operation(summary = "Update bus information")
    public ResponseEntity<ApiResponse<Bus>> updateBus(@PathVariable Long id, @Valid @RequestBody BusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Bus updated", busService.updateBus(id, request)));
    }

    @DeleteMapping("/buses/{id}")
    @Operation(summary = "Delete a bus")
    public ResponseEntity<ApiResponse<Void>> deleteBus(@PathVariable Long id) {
        busService.deleteBus(id);
        return ResponseEntity.ok(ApiResponse.ok("Bus deleted", null));
    }

    // Operators
    @GetMapping("/operators")
    @Operation(summary = "List all bus operators")
    public ResponseEntity<ApiResponse<List<Operator>>> getAllOperators() {
        return ResponseEntity.ok(ApiResponse.ok("Operators fetched", busService.getAllOperators()));
    }

    @PostMapping("/operators")
    @Operation(summary = "Register a new bus operator")
    public ResponseEntity<ApiResponse<Operator>> createOperator(@Valid @RequestBody OperatorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Operator created", busService.createOperator(request)));
    }

    @PutMapping("/operators/{id}")
    @Operation(summary = "Update operator details")
    public ResponseEntity<ApiResponse<Operator>> updateOperator(
            @PathVariable Long id,
            @Valid @RequestBody OperatorRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Operator updated", busService.updateOperator(id, request)));
    }

    // Amenities
    @GetMapping("/amenities")
    @Operation(summary = "List available bus amenities")
    public ResponseEntity<ApiResponse<List<Amenity>>> getAmenities() {
        return ResponseEntity.ok(ApiResponse.ok("Amenities fetched", busService.getAllAmenities()));
    }
}
