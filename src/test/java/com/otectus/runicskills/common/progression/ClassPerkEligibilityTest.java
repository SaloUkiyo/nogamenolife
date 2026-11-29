package com.otectus.runicskills.common.progression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClassPerkEligibilityTest {
    @Test
    void builtInPerksFollowTheirSkillClassGroups() {
        assertTrue(ClassPerkEligibility.canUseSkill("strength", PlayerClass.WARRIOR));
        assertTrue(ClassPerkEligibility.canUseSkill("strength", PlayerClass.TANK));
        assertFalse(ClassPerkEligibility.canUseSkill("strength", PlayerClass.MAGE));
        assertTrue(ClassPerkEligibility.canUseSkill("magic", PlayerClass.MAGE));
        assertFalse(ClassPerkEligibility.canUseSkill("magic", PlayerClass.ARCHER));
    }

    @Test
    void classMustBeChosenForBuiltInPerksButCustomSkillsRemainCompatible() {
        assertFalse(ClassPerkEligibility.canUseSkill("dexterity", PlayerClass.UNSELECTED));
        assertTrue(ClassPerkEligibility.canUseSkill("custom_pack_skill", PlayerClass.UNSELECTED));
    }
}
