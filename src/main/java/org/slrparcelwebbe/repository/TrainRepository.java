package org.slrparcelwebbe.repository;

import org.slrparcelwebbe.entities.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainRepository extends JpaRepository<Train, Long> {
    long countByActive(boolean active);
    List<Train> findByActiveTrue();
    Train findByTrainNumber(String trainNumber);
} 