package org.slrparcelwebbe.repository;

import org.slrparcelwebbe.entities.ParcelType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParcelTypeRepository extends JpaRepository<ParcelType, Long> {
    List<ParcelType> findByActiveTrue();
    ParcelType findByCode(String code);
} 