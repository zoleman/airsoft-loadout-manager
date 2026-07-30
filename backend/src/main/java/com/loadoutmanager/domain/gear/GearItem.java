package com.loadoutmanager.domain.gear;

import com.loadoutmanager.domain.loadout.SlotType;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GearItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;

    @Builder.Default
    private boolean storageOnly=false;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    @CollectionTable(
            name = "gear_item_allowed_slot_types",
            joinColumns = @JoinColumn(name = "gear_item_id")
    )
    @Column(name = "slot_type")
    @Builder.Default
    private Set<SlotType> allowedSlotTypes = new HashSet<>();



}
