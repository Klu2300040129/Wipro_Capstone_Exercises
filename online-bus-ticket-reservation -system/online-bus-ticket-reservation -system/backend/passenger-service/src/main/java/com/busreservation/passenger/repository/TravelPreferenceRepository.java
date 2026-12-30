// ==========================================================================
// TRAVEL PREFERENCE REPOSITORY
// ==========================================================================
package com.busreservation.passenger.repository;

import com.busreservation.passenger.model.TravelPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TravelPreferenceRepository extends JpaRepository<TravelPreference, Long> {
    Optional<TravelPreference> findByCode(String code);
    List<TravelPreference> findByCodeIn(Collection<String> codes);
}
