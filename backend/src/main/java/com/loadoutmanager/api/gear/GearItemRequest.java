package com.loadoutmanager.api.gear;

import com.loadoutmanager.domain.loadout.SlotType;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public record GearItemRequest(
        @NotBlank String name,
        boolean storageOnly,
        Set<SlotType> allowedSlotTypes
) {}