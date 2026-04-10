-- Feature 13: Deduplicación
-- Add optional reading_id and unique indexes for deduplication rules

ALTER TABLE sensor_readings
    ADD COLUMN IF NOT EXISTS reading_id VARCHAR(64);

-- Unique by reading_id when present
CREATE UNIQUE INDEX IF NOT EXISTS ux_sensor_readings_reading_id
    ON sensor_readings (reading_id)
    WHERE reading_id IS NOT NULL;

-- Unique by (station_id, sensor_type, timestamp) only when reading_id is null
CREATE UNIQUE INDEX IF NOT EXISTS ux_sensor_readings_composite_when_no_id
    ON sensor_readings (station_id, sensor_type, timestamp)
    WHERE reading_id IS NULL;