CREATE TABLE sensor_readings (
                                 id BIGSERIAL PRIMARY KEY,
                                 station_id VARCHAR(64) NOT NULL,
                                 sensor_type VARCHAR(32) NOT NULL,
                                 value DOUBLE PRECISION NOT NULL,
                                 timestamp TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_sensor_readings_station_time
    ON sensor_readings (station_id, timestamp);
