package com.loadoutmanager.infrastructure.persistence;

import com.loadoutmanager.domain.loadout.LoadoutTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoadoutTemplateRepository extends JpaRepository<LoadoutTemplate, Integer> {
}