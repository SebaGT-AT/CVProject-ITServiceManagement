package com.sebag.itsm.application.health;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class HealthQueryServiceTest {

    private final HealthQueryService service = new HealthQueryService();

    @Test
    void shouldReturnServiceStatusInformation() {
        Map<String, Object> status = service.currentStatus();

        assertThat(status)
                .containsEntry("status", "UP")
                .containsEntry("service", "itsm-backend")
                .containsKey("timestamp");
    }
}
