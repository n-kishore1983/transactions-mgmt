package com.learning.services;

import com.learning.domain.FlightInventory;
import com.learning.repositories.FlightInventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FlightInventoryService {

    private final FlightInventoryRepository flightInventoryRepository;

    /**
     * Get all flight inventories
     */
    public List<FlightInventory> getAllFlights() {
        log.info("Fetching all flights");
        return flightInventoryRepository.findAll();
    }

    /**
     * Get flight inventory by ID
     */
    public Optional<FlightInventory> getFlightById(Long id) {
        log.info("Fetching flight with id: {}", id);
        return flightInventoryRepository.findById(id);
    }

    /**
     * Search flights by origin and destination
     */
    public List<FlightInventory> searchFlightsByRoute(String origin, String destination) {
        log.info("Searching flights from {} to {}", origin, destination);
        return flightInventoryRepository.findByOriginAndDestination(origin, destination);
    }

    /**
     * Search flights by origin, destination and date
     */
    public List<FlightInventory> searchFlightsByRouteAndDate(String origin, String destination, LocalDate date) {
        log.info("Searching flights from {} to {} on {}", origin, destination, date);
        return flightInventoryRepository.findByOriginAndDestinationAndDate(origin, destination, date);
    }

    /**
     * Get flights by date
     */
    public List<FlightInventory> getFlightsByDate(LocalDate date) {
        log.info("Fetching flights on {}", date);
        return flightInventoryRepository.findByDate(date);
    }

    /**
     * Create a new flight inventory
     */
    @Transactional
    public FlightInventory createFlight(FlightInventory flight) {
        log.info("Creating new flight from {} to {} on {}",
                 flight.getOrigin(), flight.getDestination(), flight.getDate());
        return flightInventoryRepository.save(flight);
    }

    /**
     * Update an existing flight inventory
     */
    @Transactional
    public FlightInventory updateFlight(Long id, FlightInventory flightDetails) {
        log.info("Updating flight with id: {}", id);

        FlightInventory flight = flightInventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + id));

        flight.setOrigin(flightDetails.getOrigin());
        flight.setDestination(flightDetails.getDestination());
        flight.setDate(flightDetails.getDate());
        flight.setTotalSeats(flightDetails.getTotalSeats());
        flight.setBookedSeats(flightDetails.getBookedSeats());

        return flightInventoryRepository.save(flight);
    }

    /**
     * Book seats on a flight
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public FlightInventory bookSeats(Long flightId, int seatsToBook) {
        try {


            FlightInventory flight = flightInventoryRepository.findById(flightId)
                    .orElseThrow(() -> new RuntimeException("Flight not found with id: " + flightId));

            int availableSeats = flight.getTotalSeats() - flight.getBookedSeats();

            if (availableSeats < seatsToBook) {
                throw new RuntimeException("Not enough seats available. Available: " + availableSeats + ", Requested: " + seatsToBook);
            }
            flight.setBookedSeats(flight.getBookedSeats() + seatsToBook);

            log.info("Thread {} booked {} seats on flight id: {}. Total booked seats now: {}",
                    Thread.currentThread().getName(), seatsToBook, flightId, flight.getBookedSeats());

            return flightInventoryRepository.save(flight);
        } catch (Exception e) {
            log.error("Error booking seats on flight id: {}: {}", flightId, e.getMessage());
            throw e;
        }
    }

    /**
     * Cancel booked seats on a flight
     */
    @Transactional
    public FlightInventory cancelSeats(Long flightId, int seatsToCancel) {
        log.info("Cancelling {} seats on flight id: {}", seatsToCancel, flightId);

        FlightInventory flight = flightInventoryRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + flightId));

        if (flight.getBookedSeats() < seatsToCancel) {
            throw new RuntimeException("Cannot cancel more seats than booked. Booked: " + flight.getBookedSeats() + ", Requested: " + seatsToCancel);
        }

        flight.setBookedSeats(flight.getBookedSeats() - seatsToCancel);

        return flightInventoryRepository.save(flight);
    }

    /**
     * Get available seats for a flight
     */
    public int getAvailableSeats(Long flightId) {
        log.info("Checking available seats for flight id: {}", flightId);

        FlightInventory flight = flightInventoryRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + flightId));

        return flight.getTotalSeats() - flight.getBookedSeats();
    }

    /**
     * Delete a flight inventory
     */
    @Transactional
    public void deleteFlight(Long id) {
        log.info("Deleting flight with id: {}", id);

        if (!flightInventoryRepository.existsById(id)) {
            throw new RuntimeException("Flight not found with id: " + id);
        }

        flightInventoryRepository.deleteById(id);
    }
}
