// ==========================================================================
// PASSENGER BUSINESS SERVICE
// Handles CRUD, pagination/sorting, address, saved travellers, preferences
// ==========================================================================
package com.busreservation.passenger.service;

import com.busreservation.passenger.dto.PassengerRequest;
import com.busreservation.passenger.dto.SavedTravellerRequest;
import com.busreservation.passenger.exception.PassengerNotFoundException;
import com.busreservation.passenger.model.Address;
import com.busreservation.passenger.model.Passenger;
import com.busreservation.passenger.model.SavedTraveller;
import com.busreservation.passenger.model.TravelPreference;
import com.busreservation.passenger.repository.PassengerRepository;
import com.busreservation.passenger.repository.TravelPreferenceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
public class PassengerService {

    private final PassengerRepository passengerRepository;
    private final TravelPreferenceRepository preferenceRepository;

    public PassengerService(
            PassengerRepository passengerRepository,
            TravelPreferenceRepository preferenceRepository
    ) {
        this.passengerRepository = passengerRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @Transactional
    public Passenger createPassenger(PassengerRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (passengerRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Passenger already exists with email: " + normalizedEmail);
        }
        Passenger passenger = new Passenger();
        applyRequest(passenger, request);
        return passengerRepository.save(passenger);
    }

    public Page<Passenger> getAllPassengers(String search, int page, int size, String sortBy, String direction) {
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        if (search != null && !search.isBlank()) {
            return passengerRepository.findByFullNameContainingIgnoreCase(search.trim(), pageable);
        }
        return passengerRepository.findAll(pageable);
    }

    public Passenger getPassengerById(Long id) {
        return passengerRepository.findById(id)
                .orElseThrow(() -> new PassengerNotFoundException("Passenger not found with id: " + id));
    }

    public Passenger getPassengerByEmail(String email) {
        return passengerRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new PassengerNotFoundException("Passenger not found with email: " + email));
    }

    public List<Passenger> getPassengersByCity(String city) {
        return passengerRepository.findPassengersByCity(city);
    }

    @Transactional
    public Passenger updatePassenger(Long id, PassengerRequest request) {
        Passenger passenger = getPassengerById(id);
        applyRequest(passenger, request);
        return passengerRepository.save(passenger);
    }

    @Transactional
    public Passenger addSavedTraveller(Long passengerId, SavedTravellerRequest request) {
        Passenger passenger = getPassengerById(passengerId);
        SavedTraveller traveller = new SavedTraveller();
        traveller.setPassenger(passenger);
        traveller.setTravellerName(request.getTravellerName().trim());
        traveller.setAge(request.getAge());
        traveller.setGender(request.getGender());
        traveller.setSeatPreference(request.getSeatPreference());
        passenger.getSavedTravellers().add(traveller);
        return passengerRepository.save(passenger);
    }

    @Transactional
    public Passenger removeSavedTraveller(Long passengerId, Long travellerId) {
        Passenger passenger = getPassengerById(passengerId);
        passenger.getSavedTravellers().removeIf(t -> travellerId.equals(t.getId()));
        return passengerRepository.save(passenger);
    }

    @Transactional
    public void deletePassenger(Long id) {
        Passenger passenger = getPassengerById(id);
        passengerRepository.delete(passenger);
    }

    public List<TravelPreference> getAllPreferences() {
        return preferenceRepository.findAll();
    }

    // Create passenger record idempotently when Kafka USER_REGISTERED arrives
    @Transactional
    public Passenger upsertFromRegistrationEvent(Long authUserId, String fullName, String email, String phone) {
        String normalizedEmail = email.trim().toLowerCase();
        return passengerRepository.findByEmail(normalizedEmail).orElseGet(() -> {
            Passenger passenger = new Passenger();
            passenger.setAuthUserId(authUserId);
            passenger.setFullName(fullName);
            passenger.setEmail(normalizedEmail);
            passenger.setPhone(phone != null && !phone.isBlank() ? phone : "0000000000");
            return passengerRepository.save(passenger);
        });
    }

    private void applyRequest(Passenger passenger, PassengerRequest request) {
        passenger.setAuthUserId(request.getAuthUserId());
        passenger.setFullName(request.getFullName().trim());
        passenger.setEmail(request.getEmail().trim().toLowerCase());
        passenger.setPhone(request.getPhone().trim());
        passenger.setGender(request.getGender());
        passenger.setDateOfBirth(request.getDateOfBirth());

        if (request.getCity() != null && !request.getCity().isBlank()) {
            Address address = passenger.getAddress() != null ? passenger.getAddress() : new Address();
            address.setStreet(request.getStreet() != null ? request.getStreet() : "");
            address.setCity(request.getCity());
            address.setState(request.getState() != null ? request.getState() : "");
            address.setPostalCode(request.getPostalCode() != null ? request.getPostalCode() : "");
            passenger.setAddress(address);
        }

        if (request.getPreferenceCodes() != null) {
            List<TravelPreference> matched = preferenceRepository.findByCodeIn(request.getPreferenceCodes());
            passenger.setPreferences(new HashSet<>(matched));
        }
    }
}
