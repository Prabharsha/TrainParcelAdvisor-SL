package org.slr.TrainParcelAdvisorSL.repository;

import org.slr.TrainParcelAdvisorSL.entities.ParcelType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParcelTypeRepository extends JpaRepository<ParcelType, Long> {
    ParcelType findByCode(String code);
    List<ParcelType> findByActiveTrue();
}
