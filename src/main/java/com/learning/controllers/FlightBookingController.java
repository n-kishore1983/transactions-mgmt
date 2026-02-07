package com.learning.controllers;

import com.learning.domain.FlightInventory;
import com.learning.services.FlightInventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
@Slf4j
public class FlightBookingController {

    private final FlightInventoryService flightInventoryService;

    /**
     * GET /api/flights - Get all flights
     */
    @GetMapping
    public ResponseEntity<List<FlightInventory>> getAllFlights() {
        log.info("REST request to get all flights");
        List<FlightInventory> flights = flightInventoryService.getAllFlights();
        return ResponseEntity.ok(flights);
    }

    /**
     * GET /api/flights/{id} - Get flight by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<FlightInventory> getFlightById(@PathVariable Long id) {
        log.info("REST request to get flight by id: {}", id);
        return flightInventoryService.getFlightById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/flights/search?origin=JFK&destination=LAX - Search flights by route
     */
    @GetMapping("/search")
    public ResponseEntity<List<FlightInventory>> searchFlightsByRoute(
            @RequestParam String origin,
            @RequestParam String destination) {
        log.info("REST request to search flights from {} to {}", origin, destination);
        List<FlightInventory> flights = flightInventoryService.searchFlightsByRoute(origin, destination);
        return ResponseEntity.ok(flights);
    }

    /**
     * GET /api/flights/search/by-route-and-date?origin=JFK&destination=LAX&date=2026-02-15
     */
    @GetMapping("/search/by-route-and-date")
    public ResponseEntity<List<FlightInventory>> searchFlightsByRouteAndDate(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("REST request to search flights from {} to {} on {}", origin, destination, date);
        List<FlightInventory> flights = flightInventoryService.searchFlightsByRouteAndDate(origin, destination, date);
        return ResponseEntity.ok(flights);
    }

    /**
     * GET /api/flights/search/by-date?date=2026-02-15 - Get flights by date
     */
    @GetMapping("/search/by-date")
    public ResponseEntity<List<FlightInventory>> getFlightsByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("REST request to get flights on {}", date);
        List<FlightInventory> flights = flightInventoryService.getFlightsByDate(date);
        return ResponseEntity.ok(flights);
    }

    /**
     * GET /api/flights/{id}/available-seats - Get available seats for a flight
     */
    @GetMapping("/{id}/available-seats")
    public ResponseEntity<Map<String, Integer>> getAvailableSeats(@PathVariable Long id) {
        log.info("REST request to get available seats for flight id: {}", id);
        try {
            int availableSeats = flightInventoryService.getAvailableSeats(id);
            return ResponseEntity.ok(Map.of(
                    "flightId", id.intValue(),
                    "availableSeats", availableSeats
            ));
        } catch (RuntimeException e) {
            log.error("Error getting available seats: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * POST /api/flights - Create a new flight
     */
    @PostMapping
    public ResponseEntity<FlightInventory> createFlight(@RequestBody FlightInventory flight) {
        log.info("REST request to create new flight");
        FlightInventory createdFlight = flightInventoryService.createFlight(flight);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdFlight);
    }

    /**
     * PUT /api/flights/{id} - Update an existing flight
     */
    @PutMapping("/{id}")
    public ResponseEntity<FlightInventory> updateFlight(
            @PathVariable Long id,
            @RequestBody FlightInventory flightDetails) {
        log.info("REST request to update flight with id: {}", id);
        try {
            FlightInventory updatedFlight = flightInventoryService.updateFlight(id, flightDetails);
            return ResponseEntity.ok(updatedFlight);
        } catch (RuntimeException e) {
            log.error("Error updating flight: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * POST /api/flights/{id}/book - Book seats on a flight
     * Request body: { "seats": 5 }
     */
    @PostMapping("/{id}/book")
    public ResponseEntity<?> bookSeats(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request) {
//        log.info("REST request to book seats on flight id: {}", id);
        try {
            Integer seatsToBook = request.get("seats");
            if (seatsToBook == null || seatsToBook <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid number of seats"));
            }

            FlightInventory updatedFlight = flightInventoryService.bookSeats(id, seatsToBook);
//            log.info("Booked {} seats on flight id: {}", seatsToBook, id);
            return ResponseEntity.ok(updatedFlight);
        } catch (RuntimeException e) {
            log.error("Error booking seats: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * POST /api/flights/{id}/cancel - Cancel booked seats on a flight
     * Request body: { "seats": 3 }
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancelSeats(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request) {
        log.info("REST request to cancel seats on flight id: {}", id);
        try {
            Integer seatsToCancel = request.get("seats");
            if (seatsToCancel == null || seatsToCancel <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid number of seats"));
            }

            FlightInventory updatedFlight = flightInventoryService.cancelSeats(id, seatsToCancel);
            return ResponseEntity.ok(updatedFlight);
        } catch (RuntimeException e) {
            log.error("Error cancelling seats: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * DELETE /api/flights/{id} - Delete a flight
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlight(@PathVariable Long id) {
        log.info("REST request to delete flight with id: {}", id);
        try {
            flightInventoryService.deleteFlight(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Error deleting flight: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}
