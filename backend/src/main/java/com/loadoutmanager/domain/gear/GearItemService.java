package com.loadoutmanager.domain.gear;

import org.springframework.stereotype.Service;
import com.loadoutmanager.api.gear.GearItemRequest;
import com.loadoutmanager.infrastructure.persistence.GearItemRepository;

@Service
public class GearItemService {

    private final GearItemRepository gearItemRepository;

    public GearItemService(GearItemRepository gearItemRepository) {
        this.gearItemRepository = gearItemRepository;
    }

    public GearItem createGearItem(GearItemRequest request) {
        GearItem item = GearItem.builder()
                .name(request.name())
                .storageOnly(request.storageOnly())
                .allowedSlotTypes(request.allowedSlotTypes())
                .build();
        return gearItemRepository.save(item);
    }
}