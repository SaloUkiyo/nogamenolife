package com.otectus.runicskills.common.progression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CharacterProgressionMathTest {
    @Test
    void xpThresholdMatchesAddonProgressionCurve() {
        assertEquals(126, CharacterProgressionMath.xpForNextLevel(1));
        assertEquals(156, CharacterProgressionMath.xpForNextLevel(2));
    }

    @Test
    void storedExperienceCannotAlreadyContainANextLevel() {
        assertEquals(125, CharacterProgressionMath.clampExperience(500, 1));
        assertEquals(0, CharacterProgressionMath.clampExperience(-10, 1));
        assertEquals(0, CharacterProgressionMath.clampExperience(500, 100));
    }

    @Test
    void awardsTwoSkillPointsForEveryCharacterLevelAndCarriesRemainder() {
        CharacterProgressionMath.Progress progress =
                CharacterProgressionMath.addExperience(1, 125, 3, 157, 100);

        assertEquals(3, progress.level());
        assertEquals(0, progress.experience());
        assertEquals(7, progress.skillPoints());
        assertEquals(2, progress.levelsGained());
    }

    @Test
    void maximumCharacterLevelStopsProgressAndResetsRemainder() {
        CharacterProgressionMath.Progress progress =
                CharacterProgressionMath.addExperience(1, 0, 0, 1_000_000, 2);

        assertEquals(2, progress.level());
        assertEquals(0, progress.experience());
        assertEquals(2, progress.skillPoints());
        assertEquals(1, progress.levelsGained());
    }
}
