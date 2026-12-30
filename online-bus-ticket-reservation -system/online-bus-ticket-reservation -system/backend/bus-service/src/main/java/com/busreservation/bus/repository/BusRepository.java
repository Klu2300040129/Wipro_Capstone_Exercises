// ==========================================================================
// BUS REPOSITORY
// Supports derived queries, pagination, and custom JPQL search
// ==========================================================================
package com.busreservation.bus.repository;

import com.busreservation.bus.model.Bus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BusRepository extends JpaRepository<Bus, Long> {

    boolean existsByBusNumberIgnoreCase(String busNumber);

    List<Bus> findByOperatorId(Long operatorId);

    Page<Bus> findByBusTypeContainingIgnoreCase(String busType, Pageable pageable);

    @Query("SELECT b FROM Bus b WHERE LOWER(b.busName) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(b.busNumber) LIKE LOWER(CONCAT('%', :q, '%')) "
         + "OR LOWER(b.operator.name) LIKE LOWER(CONCAT('%', :q, '%'))")
    Page<Bus> searchBuses(@Param("q") String query, Pageable pageable);
}
