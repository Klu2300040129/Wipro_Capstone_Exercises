// ==========================================================================
// PASSENGER REST CONTROLLER
// Exposes CRUD, search, pagination, city filter, saved travellers & prefs
// ==========================================================================
package com.busreservation.passenger.controller;

import com.busreservation.passenger.dto.ApiResponse;
import com.busreservation.passenger.dto.PassengerRequest;
import com.busreservation.passenger.dto.SavedTravellerRequest;
import com.busreservation.passenger.model.Passenger;
import com.busreservation.passenger.model.TravelPreference;
import com.busreservation.passenger.service.PassengerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/passengers")
@Tag(name = "Passengers", description = "Passenger Profile, Address, Saved Travellers & Preferences")
public class PassengerController {

    private final PassengerService passengerService;

    public PassengerController(PassengerService passengerService) {
        this.passengerService = passengerService;
    }

    @PostMapping
    @Operation(summary = "Create a new passenger profile")
    public ResponseEntity<ApiResponse<Passenger>> create(@Valid @RequestBody PassengerRequest request) {
        Passenger created = passengerService.createPassenger(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Passenger created", created));
    }

    @GetMapping
    @Operation(summary = "List passengers with pagination, sorting, and optional search")
    public ResponseEntity<ApiResponse<Page<Passenger>>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Page<Passenger> result = passengerService.getAllPassengers(search, page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.ok("Passengers fetched", result));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get passenger by ID")
    public ResponseEntity<ApiResponse<Passenger>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Passenger fetched", passengerService.getPassengerById(id)));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current passenger profile using gateway email header")
    public ResponseEntity<ApiResponse<Passenger>> getMe(
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestParam(required = false) String fallbackEmail
    ) {
        String lookupEmail = (email != null && !email.isBlank()) ? email : fallbackEmail;
        if (lookupEmail == null || lookupEmail.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, "User email header is required"));
        }
        return ResponseEntity.ok(ApiResponse.ok("Profile fetched", passengerService.getPassengerByEmail(lookupEmail)));
    }

    @GetMapping("/city/{city}")
    @Operation(summary = "Find passengers by city (custom JPQL query)")
    public ResponseEntity<ApiResponse<List<Passenger>>> getByCity(@PathVariable String city) {
        return ResponseEntity.ok(ApiResponse.ok("Passengers fetched by city", passengerService.getPassengersByCity(city)));
    }

    @GetMapping("/preferences")
    @Operation(summary = "List all available travel preferences")
    public ResponseEntity<ApiResponse<List<TravelPreference>>> getPreferences() {
        return ResponseEntity.ok(ApiResponse.ok("Preferences fetched", passengerService.getAllPreferences()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update passenger profile, address, and preferences")
    public ResponseEntity<ApiResponse<Passenger>> update(
            @PathVariable Long id,
            @Valid @RequestBody PassengerRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Passenger updated", passengerService.updatePassenger(id, request)));
    }

    @PostMapping("/{id}/travellers")
    @Operation(summary = "Add a saved co-traveller to passenger profile")
    public ResponseEntity<ApiResponse<Passenger>> addTraveller(
            @PathVariable Long id,
            @Valid @RequestBody SavedTravellerRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Saved traveller added", passengerService.addSavedTraveller(id, request)));
    }

    @DeleteMapping("/{id}/travellers/{travellerId}")
    @Operation(summary = "Remove a saved co-traveller")
    public ResponseEntity<ApiResponse<Passenger>> removeTraveller(
            @PathVariable Long id,
            @PathVariable Long travellerId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Saved traveller removed",
                passengerService.removeSavedTraveller(id, travellerId)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete passenger profile")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        passengerService.deletePassenger(id);
        return ResponseEntity.ok(ApiResponse.ok("Passenger deleted", null));
    }
}
