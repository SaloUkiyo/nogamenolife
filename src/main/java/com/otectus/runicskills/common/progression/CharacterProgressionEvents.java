package com.otectus.runicskills.common.progression;

import com.otectus.runicskills.common.capability.SkillCapability;
import com.otectus.runicskills.handler.HandlerCommonConfig;
import com.otectus.runicskills.network.packet.client.SyncSkillCapabilityCP;
import com.otectus.runicskills.registry.RegistryAttributes;
import com.otectus.runicskills.registry.RegistryPerks;
import com.otectus.runicskills.registry.RegistrySounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.util.FakePlayer;
import com.otectus.runicskills.RunicSkills;

@Mod.EventBusSubscriber(modid = RunicSkills.MOD_ID)
public final class CharacterProgressionEvents {
    private CharacterProgressionEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMobExperienceDrop(LivingExperienceDropEvent event) {
        if (!(event.getAttackingPlayer() instanceof ServerPlayer player)
                || player instanceof FakePlayer
                || event.getDroppedExperience() <= 0) {
            return;
        }

        SkillCapability capability = SkillCapability.get(player);
        if (capability == null) return;

        int baseExperience = event.getDroppedExperience();
        HandlerCommonConfig config = HandlerCommonConfig.HANDLER.instance();
        double bonus = 0.0D;
        if (RegistryPerks.ENLIGHTENMENT != null && RegistryPerks.ENLIGHTENMENT.get().isEnabled(player)) {
            bonus += config.enlightenmentPercent / 100.0D;
        }
        if (RegistryPerks.QUICK_LEARNER != null && RegistryPerks.QUICK_LEARNER.get().isEnabled(player)) {
            bonus += config.quickLearnerPercent / 100.0D;
        }
        if (bonus > 0.0D && RegistryPerks.GRAND_SAGE != null
                && RegistryPerks.GRAND_SAGE.get().isEnabled(player)) {
            bonus *= 1.0D + config.grandSagePercent / 100.0D;
        }
        int characterExperience = (int) Math.min(Integer.MAX_VALUE,
                Math.round(baseExperience * (1.0D + bonus)));
        int levelsGained = capability.addCharacterExperience(characterExperience);
        if (levelsGained > 0) {
            RegistryAttributes.modifierAttributes(player);
            player.sendSystemMessage(Component.translatable(
                    "message.runicskills.character_level_up",
                    capability.getCharacterLevel(),
                    levelsGained * 2));
            player.playNotifySound(RegistrySounds.GAIN_TITLE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        SyncSkillCapabilityCP.send(player);
    }
}
