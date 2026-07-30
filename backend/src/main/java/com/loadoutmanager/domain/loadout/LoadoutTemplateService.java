package com.loadoutmanager.domain.loadout;

import com.loadoutmanager.api.loadout.LoadoutTemplateRequest;
import com.loadoutmanager.domain.gear.GearItem;
import com.loadoutmanager.infrastructure.persistence.GearItemRepository;
import com.loadoutmanager.infrastructure.persistence.LoadoutTemplateRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LoadoutTemplateService {

    private final LoadoutTemplateRepository loadoutTemplateRepository;
    private final GearItemRepository gearItemRepository;

    public LoadoutTemplateService(LoadoutTemplateRepository loadoutTemplateRepository,
                                  GearItemRepository gearItemRepository) {
        this.loadoutTemplateRepository = loadoutTemplateRepository;
        this.gearItemRepository = gearItemRepository;
    }

    public LoadoutTemplate createTemplate(LoadoutTemplateRequest request) {
        Set<GearItem> items = request.gearItemIds().stream()
                .map(gearItemRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());

        LoadoutTemplate template = LoadoutTemplate.builder()
                .name(request.name())
                .gearItems(items)
                .build();

        return loadoutTemplateRepository.save(template);
    }
}