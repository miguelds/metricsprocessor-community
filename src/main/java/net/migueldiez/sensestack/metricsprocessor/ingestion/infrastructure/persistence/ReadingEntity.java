package net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "sensor_readings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReadingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String stationId;

    private String sensorType;

    @Column(name = "reading_value")
    private double readingValue;

    private Instant timestamp;

    private String originalUnit;

    private String canonicalUnit;

    @Column(name = "reading_id")
    private String readingId;
}
