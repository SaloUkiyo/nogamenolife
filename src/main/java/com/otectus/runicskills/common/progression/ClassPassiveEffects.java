package com.otectus.runicskills.common.progression;

import com.otectus.runicskills.RunicSkills;
import com.otectus.runicskills.common.capability.SkillCapability;
import com.otectus.runicskills.registry.RegistryPassives;
import com.otectus.runicskills.registry.RunicAttributeModifiers;
import com.otectus.runicskills.registry.passive.Passive;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = RunicSkills.MOD_ID)
public final class ClassPassiveEffects {
    private static final UUID GHOST_STEP_DODGE = RunicAttributeModifiers.CLASS_GHOST_STEP_DODGE;
    private static final String LAST_ARCHER_CRIT_HEAL = "runicskills:archer_crit_heal_at";
    private static final ResourceLocation CRITICAL_CHANCE_ID = new ResourceLocation("attributeslib", "crit_chance");
    private static final ResourceLocation DODGE_CHANCE_ID = new ResourceLocation("attributeslib", "dodge_chance");

    private ClassPassiveEffects() {}

    @SubscribeEvent
    public static void onArrowHit(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || !(event.getSource().getDirectEntity() instanceof AbstractArrow arrow)
                || arrow.getOwner() != player) return;

        SkillCapability capability = SkillCapability.get(player);
        if (capability == null || capability.getPlayerClass() != PlayerClass.ARCHER) return;

        Passive hawkEye = RegistryPassives.PROJECTILE_DAMAGE.get();
        int hawkEyeLevel = unlockedPassiveLevel(capability, hawkEye);
        if (hawkEyeLevel >= 0) {
            double distance = player.distanceTo(event.getEntity());
            double damageCap = Math.min(0.25, 0.05 + Math.max(0, hawkEyeLevel) * 0.01);
            double distanceBonus = Math.min(damageCap, Math.max(0.0, distance) * 0.005);
            event.setAmount((float) (event.getAmount() * (1.0 + distanceBonus)));
        }

        Passive surgicalAim = RegistryPassives.FORTUNE.get();
        int level = unlockedPassiveLevel(capability, surgicalAim);
        if (level <= 0 || player.getRandom().nextFloat() >= Math.min(1.0F, criticalChance(player) + level * 0.005F)) return;

        event.setAmount(event.getAmount() * 1.5F);
        long now = player.level().getGameTime();
        if (player.getPersistentData().getLong(LAST_ARCHER_CRIT_HEAL) <= now) {
            player.heal(1.0F);
            player.getPersistentData().putLong(LAST_ARCHER_CRIT_HEAL, now + 60L);
        }
    }

    @SubscribeEvent
    public static void onArrowLoose(ArrowLooseEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        SkillCapability capability = SkillCapability.get(player);
        if (capability == null || capability.getPlayerClass() != PlayerClass.ARCHER) return;

        int level = unlockedPassiveLevel(capability, RegistryPassives.ENTITY_REACH.get());
        if (level <= 0) return;
        event.setCharge((int) Math.ceil(event.getCharge() * (1.0 + Math.min(20, level) * 0.01)));
        if (event.hasAmmo() && !player.getAbilities().instabuild
                && player.getRandom().nextFloat() < Math.min(0.20F, level * 0.01F)) {
            net.minecraft.world.item.ItemStack refund = player.getProjectile(event.getBow()).copyWithCount(1);
            if (!player.getInventory().add(refund)) player.drop(refund, false);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        Attribute dodgeChance = ForgeRegistries.ATTRIBUTES.getValue(DODGE_CHANCE_ID);
        if (dodgeChance == null) return;
        AttributeInstance attribute = player.getAttribute(dodgeChance);
        if (attribute == null) return;

        SkillCapability capability = SkillCapability.get(player);
        int level = capability != null && capability.getPlayerClass() == PlayerClass.ASSASSIN
                ? unlockedPassiveLevel(capability, RegistryPassives.MOVEMENT_SPEED.get()) : 0;
        double bonus = Math.min(0.15, Math.max(0, level) * 0.0075);
        AttributeModifier current = attribute.getModifier(GHOST_STEP_DODGE);
        if (bonus <= 0.0) {
            if (current != null) attribute.removeModifier(GHOST_STEP_DODGE);
        } else if (current == null || Double.compare(current.getAmount(), bonus) != 0) {
            if (current != null) attribute.removeModifier(GHOST_STEP_DODGE);
            attribute.addTransientModifier(new AttributeModifier(
                    GHOST_STEP_DODGE, "Runic Skills Ghost Step", bonus, AttributeModifier.Operation.ADDITION));
        }
    }

    private static int unlockedPassiveLevel(SkillCapability capability, Passive passive) {
        return ClassPassive.canUse(passive, capability.getPlayerClass(), capability.getCharacterLevel())
                ? capability.getPassiveLevel(passive) : -1;
    }

    private static float criticalChance(ServerPlayer player) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(CRITICAL_CHANCE_ID);
        if (attribute == null) return 0.0F;
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return 0.0F;
        double chance = instance.getValue();
        if (chance > 1.0) chance /= 100.0;
        return (float) Math.max(0.0, Math.min(1.0, chance));
    }
}
