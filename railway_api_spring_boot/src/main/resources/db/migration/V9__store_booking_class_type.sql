ALTER TABLE passenger_bookings
    ADD COLUMN class_type VARCHAR(10) NOT NULL DEFAULT 'SL';

UPDATE passenger_bookings pb
SET class_type = c.class_type
FROM seats s
JOIN coaches c ON c.id = s.coach_id
WHERE pb.seat_id = s.id;