-- Insert sample flight inventory records

-- JFK to LAX flights
INSERT INTO flight_inventory (origin, destination, date, total_seats, booked_seats)
VALUES ('JFK', 'LAX', '2026-02-15', 10, 0);

INSERT INTO flight_inventory (origin, destination, date, total_seats, booked_seats)
VALUES ('JFK', 'LAX', '2026-02-16', 10, 6);

INSERT INTO flight_inventory (origin, destination, date, total_seats, booked_seats)
VALUES ('JFK', 'LAX', '2026-02-17', 10, 6);

-- LAX to JFK flights
INSERT INTO flight_inventory (origin, destination, date, total_seats, booked_seats)
VALUES ('LAX', 'JFK', '2026-02-15', 10, 6);

INSERT INTO flight_inventory (origin, destination, date, total_seats, booked_seats)VALUES ('LAX', 'JFK', '2026-02-16', 10, 6);

-- ORD to MIA flights
INSERT INTO flight_inventory (origin, destination, date, total_seats, booked_seats)
VALUES ('ORD', 'MIA', '2026-02-15', 10, 6);

INSERT INTO flight_inventory (origin, destination, date, total_seats, booked_seats)
VALUES ('ORD', 'MIA', '2026-02-18', 10, 6);

-- MIA to ORD flights
INSERT INTO flight_inventory (origin, destination, date, total_seats, booked_seats)
VALUES ('MIA', 'ORD', '2026-02-15', 10, 6);

INSERT INTO flight_inventory (origin, destination, date, total_seats, booked_seats)
VALUES ('MIA', 'ORD', '2026-02-19', 10, 6);

