package com.otectus.runicskills.common.progression;

import com.otectus.runicskills.registry.perks.Perk;

import java.util.Set;

public final class ClassPerkEligibility {
    private static final Set<String> BUILT_IN_SKILLS = Set.of(
            "strength", "constitution", "dexterity", "endurance", "intelligence",
            "building", "wisdom", "magic", "fortune", "tinkering");
    private static final Set<String> WARRIOR_SKILLS =
            Set.of("strength", "constitution", "endurance", "building", "tinkering");
    private static final Set<String> TANK_SKILLS =
            Set.of("strength", "constitution", "endurance", "wisdom", "building");
    private static final Set<String> MAGE_SKILLS = Set.of("intelligence", "wisdom", "magic");
    private static final Set<String> ASSASSIN_SKILLS =
            Set.of("dexterity", "fortune", "building", "intelligence");
    private static final Set<String> ARCHER_SKILLS =
            Set.of("dexterity", "fortune", "tinkering", "intelligence");

    private ClassPerkEligibility() {}

    public static boolean canUse(Perk perk, PlayerClass playerClass) {
        return perk != null && canUseSkill(perk.getSkill().getName(), playerClass);
    }

    static boolean canUseSkill(String skill, PlayerClass playerClass) {
        if (!BUILT_IN_SKILLS.contains(skill)) return true;
        if (playerClass == null || playerClass == PlayerClass.UNSELECTED) return false;
        Set<String> allowedSkills = switch (playerClass) {
            case WARRIOR -> WARRIOR_SKILLS;
            case TANK -> TANK_SKILLS;
            case MAGE -> MAGE_SKILLS;
            case ASSASSIN -> ASSASSIN_SKILLS;
            case ARCHER -> ARCHER_SKILLS;
            case UNSELECTED -> Set.of();
        };
        return allowedSkills.contains(skill);
    }
}
