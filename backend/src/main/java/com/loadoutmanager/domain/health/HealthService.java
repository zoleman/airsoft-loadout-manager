package com.loadoutmanager.domain.health;

import com.loadoutmanager.api.health.HealthResponse;
import org.springframework.stereotype.Service;

@Service
public class HealthService {
    public HealthResponse getHealth() {
        return new HealthResponse(
                "UP",
                "airsoft-loadout-manager"
        );
    }
}
