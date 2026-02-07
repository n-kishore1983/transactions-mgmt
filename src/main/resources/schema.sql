DROP TABLE IF EXISTS flight_inventory CASCADE;

CREATE TABLE flight_inventory (
    id BIGSERIAL PRIMARY KEY,
    origin VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    date DATE NOT NULL,
    total_seats INTEGER NOT NULL,
    booked_seats INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT check_booked_seats CHECK (booked_seats >= 0 AND booked_seats <= total_seats)
);

CREATE INDEX idx_flight_route ON flight_inventory(origin, destination, date);
CREATE INDEX idx_flight_date ON flight_inventory(date);


