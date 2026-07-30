package com.loadoutmanager.infrastructure.persistence;

import com.loadoutmanager.domain.gear.GearItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GearItemRepository extends JpaRepository<GearItem, Integer> {
}