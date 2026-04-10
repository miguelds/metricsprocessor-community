-- Fix schema alignment: column and table names must match JPA entity mappings

-- Rename sensor_readings.value to reading_value (matches @Column(name = "reading_value"))
ALTER TABLE sensor_readings RENAME COLUMN value TO reading_value;

-- Create sensor_catalog table (matches @Table(name = "sensor_catalog"))
CREATE TABLE sensor_catalog (
    type VARCHAR(32) PRIMARY KEY,
    min_value DOUBLE PRECISION,
    max_value DOUBLE PRECISION,
    unit VARCHAR(32),
    precision INTEGER
);
