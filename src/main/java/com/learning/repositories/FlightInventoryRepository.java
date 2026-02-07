package com.learning.repositories;

import com.learning.domain.FlightInventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlightInventoryRepository extends JpaRepository<FlightInventory, Long> {

    List<FlightInventory> findByOriginAndDestination(String origin, String destination);

    List<FlightInventory> findByOriginAndDestinationAndDate(String origin, String destination, LocalDate date);

    List<FlightInventory> findByDate(LocalDate date);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<FlightInventory> findById(Long id);
}
