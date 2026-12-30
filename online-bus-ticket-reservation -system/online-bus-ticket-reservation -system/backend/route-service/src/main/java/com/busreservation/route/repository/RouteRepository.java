// ==========================================================================
// ROUTE REPOSITORY
// ==========================================================================
package com.busreservation.route.repository;

import com.busreservation.route.model.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RouteRepository extends JpaRepository<Route, Long> {
    Optional<Route> findBySourceCityIgnoreCaseAndDestinationCityIgnoreCase(String source, String destination);
    List<Route> findBySourceCityIgnoreCase(String sourceCity);
}
