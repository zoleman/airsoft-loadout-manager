package com.loadoutmanager.domain.loadout;

public enum SlotType {
    HEAD(SlotCategory.UNIQUE),
    EYES(SlotCategory.UNIQUE),
    FACE(SlotCategory.UNIQUE),
    FACE_PROTECTION(SlotCategory.UNIQUE),
    CHEST(SlotCategory.UNIQUE),
    BACK(SlotCategory.UNIQUE),
    LEGS(SlotCategory.UNIQUE),
    FEET(SlotCategory.UNIQUE),
    HANDS(SlotCategory.UNIQUE),
    ARMS(SlotCategory.UNIQUE),
    WRIST(SlotCategory.UNIQUE),
    BELT(SlotCategory.UNIQUE),
    GRENADE(SlotCategory.MULTIPLE),
    PRIMARY_WEAPON(SlotCategory.UNIQUE),
    SECONDARY_WEAPON(SlotCategory.UNIQUE),
    SIDEARM(SlotCategory.UNIQUE),
    AMMO(SlotCategory.MULTIPLE),
    AMMO_MISC(SlotCategory.MULTIPLE),
    BACKPACK(SlotCategory.UNIQUE),
    TRUNK(SlotCategory.MULTIPLE),
    MISC(SlotCategory.MULTIPLE),
    OPTIC(SlotCategory.MULTIPLE),
    WEAPON_LIGHT(SlotCategory.MULTIPLE),
    FOREGRIP(SlotCategory.MULTIPLE),
    WEAPON_BODY_MISC(SlotCategory.MULTIPLE),
    MAG_POUCH_RIFLE(SlotCategory.MULTIPLE),
    MAG_POUCH_PISTOL(SlotCategory.MULTIPLE),
    GRENADE_POUCH(SlotCategory.MULTIPLE),
    POUCH_MISC(SlotCategory.MULTIPLE);

    private final SlotCategory category;

    SlotType(SlotCategory category) {
        this.category = category;
    }

    public SlotCategory getCategory() {
        return category;
    }
}
