CREATE TABLE stations (
                          station_id VARCHAR(64) PRIMARY KEY,
                          uptime_score DOUBLE PRECISION,
                          data_completeness_score DOUBLE PRECISION,
                          anomaly_score DOUBLE PRECISION,
                          latency_score DOUBLE PRECISION
);

CREATE TABLE station_sensors (
                                 station_id VARCHAR(64) NOT NULL,
                                 sensor_type VARCHAR(32) NOT NULL,
                                 last_reading_timestamp TIMESTAMP WITH TIME ZONE,
                                 PRIMARY KEY (station_id, sensor_type),
                                 CONSTRAINT fk_station_sensors_station
                                     FOREIGN KEY (station_id) REFERENCES stations (station_id)
);
