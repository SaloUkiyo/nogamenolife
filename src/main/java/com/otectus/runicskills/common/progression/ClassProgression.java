package com.otectus.runicskills.common.progression;

import com.otectus.runicskills.common.capability.SkillCapability;
import com.otectus.runicskills.network.packet.client.SyncSkillCapabilityCP;
import com.otectus.runicskills.registry.RegistryTitles;
import com.otectus.runicskills.registry.title.Title;
import net.minecraft.server.level.ServerPlayer;

public final class ClassProgression {
    private static final int[] RANK_LEVELS = {1, 17, 34, 51, 67, 84};
    private static final String[] RANK_IDS = {"e", "d", "c", "b", "a", "s"};
    private static final int[] LEVEL_TITLE_LEVELS = {10, 25, 50, 75, 100};
    private static final String[] LEVEL_TITLE_IDS = {"level_10", "level_25", "level_50", "level_75", "level_100"};

    private ClassProgression() {}

    public static void updateTitles(ServerPlayer player) {
        SkillCapability capability = SkillCapability.get(player);
        if (capability == null) return;
        int level = capability.getCharacterLevel();
        for (int i = 0; i < LEVEL_TITLE_LEVELS.length; i++) {
            if (level >= LEVEL_TITLE_LEVELS[i]) unlock(player, LEVEL_TITLE_IDS[i]);
        }

        PlayerClass playerClass = capability.getPlayerClass();
        if (playerClass == PlayerClass.UNSELECTED) return;
        int rankIndex = 0;
        for (int i = 0; i < RANK_LEVELS.length; i++) {
            if (level >= RANK_LEVELS[i]) {
                unlock(player, classTitleId(playerClass, RANK_IDS[i]));
                rankIndex = i;
            }
        }

        String currentTitle = capability.playerTitle;
        if (currentTitle == null || currentTitle.equals("titleless") || currentTitle.startsWith("class_")) {
            String titleId = classTitleId(playerClass, RANK_IDS[rankIndex]);
            Title title = RegistryTitles.getTitle(titleId);
            if (title != null && capability.getLockTitle(title)) {
                capability.playerTitle = title.getName();
                SyncSkillCapabilityCP.send(player);
            }
        }
    }

    public static String classTitleId(PlayerClass playerClass, String rank) {
        return "class_" + playerClass.id() + "_" + rank;
    }

    private static void unlock(ServerPlayer player, String id) {
        Title title = RegistryTitles.getTitle(id);
        if (title != null) title.setRequirement(player, true);
    }
}
