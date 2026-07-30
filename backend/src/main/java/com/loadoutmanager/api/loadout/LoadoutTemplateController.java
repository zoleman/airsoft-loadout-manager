package com.loadoutmanager.api.loadout;

import com.loadoutmanager.domain.loadout.LoadoutTemplate;
import com.loadoutmanager.domain.loadout.LoadoutTemplateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loadout-templates")
public class LoadoutTemplateController {

    private final LoadoutTemplateService loadoutTemplateService;

    public LoadoutTemplateController(LoadoutTemplateService loadoutTemplateService) {
        this.loadoutTemplateService = loadoutTemplateService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoadoutTemplate createTemplate(@Valid @RequestBody LoadoutTemplateRequest request) {
        return loadoutTemplateService.createTemplate(request);
    }
}