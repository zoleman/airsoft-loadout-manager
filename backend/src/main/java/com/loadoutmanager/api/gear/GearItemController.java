package com.loadoutmanager.api.gear;

import com.loadoutmanager.domain.gear.GearItem;
import com.loadoutmanager.domain.gear.GearItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gear-items")
public class GearItemController {

    private final GearItemService gearItemService;

    public GearItemController(GearItemService gearItemService) {
        this.gearItemService = gearItemService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GearItem createGearItem(@Valid @RequestBody GearItemRequest request) {
        return gearItemService.createGearItem(request);
    }
}