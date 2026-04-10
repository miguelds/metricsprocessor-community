package net.migueldiez.sensestack.metricsprocessor.stations.domain.model;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StationTest {

    @Test
    void shouldInitializeWithDefaultValues() {
        Station station = new Station("st-1");

        assertThat(station.getStationId()).isEqualTo("st-1");
        assertThat(station.getStatus()).isEqualTo(StationStatus.ACTIVE);
        assertThat(station.getCreatedAt()).isBeforeOrEqualTo(Instant.now());
        assertThat(station.healthScore()).isNotNull();
    }

    @Test
    void shouldCreateWithFullDetails() {
        Station station = new Station("st-1", "Name", "Location", "Owner", StationStatus.MAINTENANCE);

        assertThat(station.getStationId()).isEqualTo("st-1");
        assertThat(station.getName()).isEqualTo("Name");
        assertThat(station.getLocation()).isEqualTo("Location");
        assertThat(station.getOwner()).isEqualTo("Owner");
        assertThat(station.getStatus()).isEqualTo(StationStatus.MAINTENANCE);
    }

    @Test
    void shouldAllowValidTransitions() {
        Station station = new Station("st-1");
        station.updateStatus(StationStatus.MAINTENANCE);
        assertThat(station.getStatus()).isEqualTo(StationStatus.MAINTENANCE);

        station.updateStatus(StationStatus.DECOMMISSIONED);
        assertThat(station.getStatus()).isEqualTo(StationStatus.DECOMMISSIONED);
    }

    @Test
    void shouldNotAllowTransitionFromDecommissionedToActive() {
        Station station = new Station("st-1", "Name", "Loc", "Owner", StationStatus.DECOMMISSIONED);

        assertThatThrownBy(() -> station.updateStatus(StationStatus.ACTIVE))
                .isInstanceOf(net.migueldiez.sensestack.metricsprocessor.shared.domain.exception.BusinessException.class)
                .hasMessage("Cannot transition from DECOMMISSIONED to ACTIVE");
    }
}
