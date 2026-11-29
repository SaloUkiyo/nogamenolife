package com.otectus.runicskills.common.progression;

public final class CharacterProgressionMath {
    public static final int MAX_CHARACTER_LEVEL = 100;
    private static final int MAX_SKILL_POINTS = 1_000_000;
    private static final int BASE_XP = 100;
    private static final int LINEAR_GROWTH = 25;
    private static final double QUADRATIC_GROWTH = 1.5D;

    private CharacterProgressionMath() {}

    public static int xpForNextLevel(int currentLevel) {
        double required = BASE_XP + currentLevel * LINEAR_GROWTH
                + currentLevel * (double) currentLevel * QUADRATIC_GROWTH;
        return (int) Math.min(Integer.MAX_VALUE, Math.floor(required));
    }

    public static int clampExperience(int experience, int currentLevel) {
        if (currentLevel >= MAX_CHARACTER_LEVEL) return 0;
        return Math.max(0, Math.min(experience, xpForNextLevel(currentLevel) - 1));
    }

    public static Progress addExperience(int level, int experience, int skillPoints,
                                         int amount, int configuredMaxLevel) {
        int currentLevel = Math.max(1, Math.min(MAX_CHARACTER_LEVEL, level));
        int currentExperience = clampExperience(experience, currentLevel);
        int currentPoints = Math.max(0, Math.min(MAX_SKILL_POINTS, skillPoints));
        int maxLevel = Math.max(1, Math.min(MAX_CHARACTER_LEVEL, configuredMaxLevel));
        if (amount <= 0 || currentLevel >= maxLevel) {
            return new Progress(currentLevel, currentExperience, currentPoints, 0);
        }

        long remaining = (long) currentExperience + amount;
        int levelsGained = 0;
        while (currentLevel < maxLevel) {
            int needed = xpForNextLevel(currentLevel);
            if (remaining < needed) break;
            remaining -= needed;
            currentLevel++;
            levelsGained++;
        }
        int nextPoints = (int) Math.min(MAX_SKILL_POINTS,
                (long) currentPoints + (long) levelsGained * 2);
        int nextExperience = currentLevel >= maxLevel
                ? 0 : (int) Math.min(Integer.MAX_VALUE, remaining);
        return new Progress(currentLevel, nextExperience, nextPoints, levelsGained);
    }

    public record Progress(int level, int experience, int skillPoints, int levelsGained) {}
}
