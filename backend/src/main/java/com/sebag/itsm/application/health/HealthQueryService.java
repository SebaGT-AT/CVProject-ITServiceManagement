package com.sebag.itsm.application.health;

import java.time.OffsetDateTime;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class HealthQueryService {

    public Map<String, Object> currentStatus() {
        return Map.of(
                "status", "UP",
                "service", "itsm-backend",
                "timestamp", OffsetDateTime.now().toString()
        );
    }
}
