// ==========================================================================
// PASSENGER REPOSITORY
// Demonstrates derived query methods, pagination/sorting, and custom JPQL
// ==========================================================================
package com.busreservation.passenger.repository;

import com.busreservation.passenger.model.Passenger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PassengerRepository extends JpaRepository<Passenger, Long> {

    Optional<Passenger> findByEmail(String email);

    Optional<Passenger> findByAuthUserId(Long authUserId);

    boolean existsByEmail(String email);

    Page<Passenger> findByFullNameContainingIgnoreCase(String name, Pageable pageable);

    // Custom JPQL query to locate passengers residing in a given city
    @Query("SELECT p FROM Passenger p WHERE LOWER(p.address.city) = LOWER(:city)")
    List<Passenger> findPassengersByCity(@Param("city") String city);
}
