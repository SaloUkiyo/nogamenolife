package com.otectus.runicskills.common.progression;

import com.otectus.runicskills.registry.passive.Passive;

import java.util.List;

public enum ClassPassive {
    WARRIOR_WEAPON_MASTERY(PlayerClass.WARRIOR, "attack_damage", "weapon_mastery", 20),
    WARRIOR_STEADY_POSTURE(PlayerClass.WARRIOR, "attack_knockback", "steady_posture", 30),
    WARRIOR_SURVIVAL(PlayerClass.WARRIOR, "max_health", "survival_instinct", 45),
    TANK_HARD_AS_STONE(PlayerClass.TANK, "armor_toughness", "hard_as_stone", 25),
    TANK_IMMUNITY(PlayerClass.TANK, "armor", "immunity", 35),
    TANK_THORNS(PlayerClass.TANK, "knockback_resistance", "thorns_bastion", 40),
    ASSASSIN_GHOST_STEP(PlayerClass.ASSASSIN, "movement_speed", "ghost_step", 25),
    ASSASSIN_POISONED_EDGE(PlayerClass.ASSASSIN, "critical_damage", "poisoned_edge", 35),
    ASSASSIN_KILLER_INSTINCT(PlayerClass.ASSASSIN, "attack_speed", "killer_instinct", 45),
    ARCHER_HAWK_EYE(PlayerClass.ARCHER, "projectile_damage", "hawk_eye", 20),
    ARCHER_SURGICAL_AIM(PlayerClass.ARCHER, "fortune", "surgical_aim", 40),
    ARCHER_LIGHT_QUIVER(PlayerClass.ARCHER, "entity_reach", "light_quiver", 35),
    MAGE_ARCANE_FLOW(PlayerClass.MAGE, "magic_resist", "arcane_flow", 30),
    MAGE_MANA_SHIELD(PlayerClass.MAGE, "beneficial_effect", "mana_shield", 45),
    MAGE_ELEMENTAL_MASTERY(PlayerClass.MAGE, "block_reach", "elemental_mastery", 35);

    private final PlayerClass playerClass;
    private final String passiveId;
    private final String key;
    private final int requiredCharacterLevel;

    ClassPassive(PlayerClass playerClass, String passiveId, String key, int requiredCharacterLevel) {
        this.playerClass = playerClass;
        this.passiveId = passiveId;
        this.key = key;
        this.requiredCharacterLevel = requiredCharacterLevel;
    }

    public PlayerClass playerClass() {
        return playerClass;
    }

    public String passiveId() {
        return passiveId;
    }

    public String translationKey() {
        return "passive.runicskills.class_" + key;
    }

    public int requiredCharacterLevel() {
        return requiredCharacterLevel;
    }

    public static ClassPassive forPassive(Passive passive) {
        if (passive == null) return null;
        for (ClassPassive classPassive : values()) {
            if (classPassive.passiveId.equals(passive.getName())) return classPassive;
        }
        return null;
    }

    public static boolean canUse(Passive passive, PlayerClass playerClass, int characterLevel) {
        ClassPassive classPassive = forPassive(passive);
        return classPassive == null || (classPassive.playerClass == playerClass
                && characterLevel >= classPassive.requiredCharacterLevel);
    }

    public static boolean isVisible(Passive passive, PlayerClass playerClass) {
        ClassPassive classPassive = forPassive(passive);
        return classPassive == null || classPassive.playerClass == playerClass;
    }

    public static List<ClassPassive> forClass(PlayerClass playerClass) {
        return java.util.Arrays.stream(values())
                .filter(classPassive -> classPassive.playerClass == playerClass)
                .toList();
    }
}
