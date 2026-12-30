// ==========================================================================
// PASSENGER DATA INITIALIZER
// Seeds travel preferences and demo passenger profile for Ravi Kumar
// ==========================================================================
package com.busreservation.passenger.config;

import com.busreservation.passenger.model.Address;
import com.busreservation.passenger.model.Passenger;
import com.busreservation.passenger.model.SavedTraveller;
import com.busreservation.passenger.model.TravelPreference;
import com.busreservation.passenger.repository.PassengerRepository;
import com.busreservation.passenger.repository.TravelPreferenceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TravelPreferenceRepository preferenceRepository;
    private final PassengerRepository passengerRepository;

    public DataInitializer(
            TravelPreferenceRepository preferenceRepository,
            PassengerRepository passengerRepository
    ) {
        this.preferenceRepository = preferenceRepository;
        this.passengerRepository = passengerRepository;
    }

    @Override
    public void run(String... args) {
        TravelPreference window = ensurePreference("WINDOW_SEAT", "Window Seat");
        TravelPreference lower = ensurePreference("LOWER_BERTH", "Lower Berth");
        ensurePreference("AC_COACH", "AC Coach Only");
        ensurePreference("OVERNIGHT", "Overnight Journey");
        ensurePreference("CHARGING_PORT", "USB Charging Port");

        if (!passengerRepository.existsByEmail("passenger@busreserve.com")) {
            Passenger ravi = new Passenger();
            ravi.setAuthUserId(3L);
            ravi.setFullName("Ravi Kumar");
            ravi.setEmail("passenger@busreserve.com");
            ravi.setPhone("9876543212");
            ravi.setGender("MALE");
            ravi.setDateOfBirth(LocalDate.of(1996, 5, 14));

            Address address = new Address();
            address.setStreet("MG Road, Benz Circle");
            address.setCity("Vijayawada");
            address.setState("Andhra Pradesh");
            address.setPostalCode("520010");
            ravi.setAddress(address);

            SavedTraveller coTraveller = new SavedTraveller();
            coTraveller.setPassenger(ravi);
            coTraveller.setTravellerName("Lakshmi Devi");
            coTraveller.setAge(52);
            coTraveller.setGender("FEMALE");
            coTraveller.setSeatPreference("LOWER_BERTH");
            ravi.setSavedTravellers(List.of(coTraveller));

            ravi.setPreferences(Set.of(window, lower));
            passengerRepository.save(ravi);
        }
    }

    private TravelPreference ensurePreference(String code, String label) {
        return preferenceRepository.findByCode(code)
                .orElseGet(() -> preferenceRepository.save(new TravelPreference(code, label)));
    }
}
