package org.slr.TrainParcelAdvisorSL.repository;

import org.slr.TrainParcelAdvisorSL.entities.PriceConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceConfigRepository extends JpaRepository<PriceConfig, Long> {
    PriceConfig findByCode(String code);
    List<PriceConfig> findByActiveTrue();
}
