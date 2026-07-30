package com.loadoutmanager.api.loadout;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record LoadoutTemplateRequest(
        @NotBlank String name,
        Set<Integer> gearItemIds
) {}