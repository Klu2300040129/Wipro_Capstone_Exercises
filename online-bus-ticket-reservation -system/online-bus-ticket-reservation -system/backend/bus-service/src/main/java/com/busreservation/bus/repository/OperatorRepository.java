// ==========================================================================
// OPERATOR REPOSITORY
// ==========================================================================
package com.busreservation.bus.repository;

import com.busreservation.bus.model.Operator;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OperatorRepository extends JpaRepository<Operator, Long> {
    Optional<Operator> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
