package com.loadoutmanager.domain.loadout;


import com.loadoutmanager.domain.gear.GearItem;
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
public class LoadoutTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;

    @ManyToMany
    @JoinTable(
            name = "loadout_template_gear_items",
            joinColumns = @JoinColumn(name = "template_id"),
            inverseJoinColumns = @JoinColumn(name = "gear_item_id")
    )
    @Builder.Default
    private Set<GearItem> gearItems = new HashSet<>();
}
