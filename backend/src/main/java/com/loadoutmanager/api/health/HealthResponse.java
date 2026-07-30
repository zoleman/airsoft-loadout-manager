package com.loadoutmanager.api.health;

public record HealthResponse(
        String status,
        String service
    ) { }
