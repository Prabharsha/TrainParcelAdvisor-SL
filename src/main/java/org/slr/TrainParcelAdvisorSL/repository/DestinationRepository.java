package org.slr.TrainParcelAdvisorSL.repository;

import org.slr.TrainParcelAdvisorSL.entities.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DestinationRepository extends JpaRepository<Destination, Long> {
    long countByActive(boolean active);
    List<Destination> findByActiveTrue();
    Destination findByCode(String code);
}
