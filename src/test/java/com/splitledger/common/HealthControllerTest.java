package com.splitledger.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class HealthControllerTest {

    @Test
    void healthReportsUpAndUsesTheInjectedClock() {
        Instant fixedTime = Instant.parse("2026-11-05T10:00:00Z");
        Clock fixedClock = Clock.fixed(fixedTime, ZoneOffset.UTC);
        HealthController controller = new HealthController(fixedClock);

        HealthResponse response = controller.health();

        assertThat(response.status()).isEqualTo("UP");
        assertThat(response.service()).isEqualTo("splitledger");
        assertThat(response.timestamp()).isEqualTo(fixedTime);
    }
}
