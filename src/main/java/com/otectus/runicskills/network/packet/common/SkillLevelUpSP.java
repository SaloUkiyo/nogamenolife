package com.otectus.runicskills.network.packet.common;

import com.otectus.runicskills.common.util.PacketBounds;
import com.otectus.runicskills.common.util.ExperienceMath;
import io.netty.handler.codec.DecoderException;
import com.otectus.runicskills.RunicSkills;
import com.otectus.runicskills.common.capability.SkillCapability;
import com.otectus.runicskills.event.SkillLevelUpEvent;
import com.otectus.runicskills.handler.HandlerCommonConfig;
import com.otectus.runicskills.integration.quests.RunicQuestBridge;
import com.otectus.runicskills.network.PacketRateLimiter;
import com.otectus.runicskills.network.ServerNetworking;
import com.otectus.runicskills.network.packet.client.SyncSkillCapabilityCP;
import com.otectus.runicskills.registry.RegistrySkills;
import com.otectus.runicskills.registry.skill.Skill;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SkillLevelUpSP {
    private final String skill;

    public SkillLevelUpSP(Skill skill) {
        this.skill = skill.getName();
    }

    public SkillLevelUpSP(FriendlyByteBuf buffer) {
        this.skill = buffer.readUtf(PacketBounds.MAX_CONTENT_ID_CHARS);
        if (!PacketBounds.isContentIdValid(this.skill)) {
            throw new DecoderException("SkillLevelUpSP: malformed skill id");
        }
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.skill, PacketBounds.MAX_CONTENT_ID_CHARS);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        // Admission control runs on the network thread, BEFORE enqueueWork. Rate limiting used
        // to happen inside the scheduled task, so a flooding client still allocated a lambda and
        // queued a main-thread task for every packet — the limiter discarded the work only after
        // the server had already paid to schedule it (RS-150).
        ServerPlayer sender = context.getSender();
        if (sender == null || !PacketRateLimiter.allow(sender, "skill_level_up", 2)) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) applyPurchase(player, RegistrySkills.getSkill(this.skill));
        });
        context.setPacketHandled(true);
    }


    /**
     * The whole of one skill purchase: validation, affordability, the mutation and the charge.
     *
     * <p>Extracted from the packet handler so a test can drive the real purchase path rather than a
     * reimplementation of it (RS-205). Admission control — the rate limiter — deliberately stays in
     * {@link #handle}, because it is about the packet, not about the purchase; every other check
     * below is a rule of the game and belongs with the purchase wherever it is invoked from.
     */
    public static void applyPurchase(ServerPlayer player, Skill skillPlayer) {
        SkillCapability capability = SkillCapability.get(player);
        if (capability == null) return;

        if (skillPlayer == null) return;

        int skillLevel = capability.getSkillLevel(skillPlayer);

        // At skillMaxLevel the storage clamp makes addSkillLevel a no-op, but without
        // this check the packet still consumed SP, fired SkillLevelUpEvent, and notified
        // the quest bridge for a level-up that never happened. Same cap the admin
        // command path enforces via its argument range.
        if (!com.otectus.runicskills.common.util.SkillLevelUpMath.canLevelUp(
                skillLevel, HandlerCommonConfig.HANDLER.instance().skillMaxLevel)) {
            SyncSkillCapabilityCP.send(player);
            return;
        }

        // The global level cap was enforced ONLY in the client GUI, so a patched or
        // modified client could keep sending this packet and walk straight past a limit
        // operators explicitly tune with /globallimit. Because the perk budget scales from
        // earned global level, exceeding it also granted extra perk slots — the cap is a
        // balance rule, and a rule only the client enforces is not a rule (RS-008).
        int globalCap = HandlerCommonConfig.HANDLER.instance().playersMaxGlobalLevel;
        if (globalCap > 0 && capability.getGlobalLevel() >= globalCap) {
            SyncSkillCapabilityCP.send(player);
            return;
        }

        int requiredPoints = requiredPoints(player, skillPlayer, skillLevel);
        boolean canLevelUpSkill = player.isCreative() || capability.getSkillPoints() >= requiredPoints;

        if (!canLevelUpSkill) {
            RunicSkills.getLOGGER().info("Received skill level-up packet without enough skill points, skipping packet...");
            // Resync so a tampered/stale client can't stay in a misleading state.
            SyncSkillCapabilityCP.send(player);
            return;
        }

        if (!player.isCreative() && !capability.spendSkillPoints(requiredPoints)) {
            SyncSkillCapabilityCP.send(player);
            return;
        }

        // One mutation path for the purchase and for every command form (RS10-013).
        // ProgressionService clamps against the live configuration, fires the public
        // SkillLevelUpEvent — which a subscriber may still cancel — and reconciles
        // attributes, titles and quests once before syncing.
        com.otectus.runicskills.common.progression.ProgressionService.Outcome outcome =
                com.otectus.runicskills.common.progression.ProgressionService.addSkillLevels(
                        player, skillPlayer, 1,
                        com.otectus.runicskills.common.progression.ProgressionService.Cause.PURCHASE);
        if (!outcome.changed()) {
            if (!player.isCreative()) capability.addSkillPoints(requiredPoints);
            // Cancelled, capped, or otherwise refused: charge nothing, and resync so the
            // client stops displaying the level it optimistically drew (RS-156).
            SyncSkillCapabilityCP.send(player);
            return;
        }
    }

    /** Vanilla XP balance helper used by perks that still spend vanilla XP (for example Mana Shield). */
    public static int getPlayerXP(Player player) {
        return ExperienceMath.spendableXp(player.experienceLevel, player.experienceProgress);
    }

    /** Adds or spends vanilla XP points without allowing a negative balance. */
    public static void addPlayerXP(Player player, int amount) {
        int experience = Math.max(0, getPlayerXP(player) + amount);
        player.totalExperience = experience;
        player.experienceLevel = ExperienceMath.getLevelForExperience(experience);
        player.experienceProgress = ExperienceMath.progressForTotal(experience, player.experienceLevel);
    }

    /** Every skill level costs one SP, matching the addon aptitude-point economy. */
    public static int requiredPoints(int skillLevel) {
        return 1;
    }

    /** Skill level costs remain fixed at one SP regardless of the skill or player. */
    public static int requiredPoints(Player player, Skill skill, int skillLevel) {
        return 1;
    }

    public static void send(Skill skill) {
        ServerNetworking.sendToServer(new SkillLevelUpSP(skill));
    }
}


