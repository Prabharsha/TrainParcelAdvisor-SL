package org.slrparcelwebbe.repository;

import org.slrparcelwebbe.entities.PriceConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceConfigRepository extends JpaRepository<PriceConfig, Long> {
    List<PriceConfig> findByActiveTrue();
    PriceConfig findByCode(String code);
} 