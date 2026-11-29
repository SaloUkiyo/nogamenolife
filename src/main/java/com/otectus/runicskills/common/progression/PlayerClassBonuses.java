package com.otectus.runicskills.common.progression;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

public final class PlayerClassBonuses {
    private static final UUID WARRIOR_HEALTH = id("ad8d7b16-112c-4a80-9ba9-16e339fa0001");
    private static final UUID WARRIOR_DAMAGE = id("ad8d7b16-112c-4a80-9ba9-16e339fa0002");
    private static final UUID WARRIOR_LEVEL_DAMAGE = id("ad8d7b16-112c-4a80-9ba9-16e339fa0003");
    private static final UUID WARRIOR_ATTACK_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0004");
    private static final UUID TANK_HEALTH = id("ad8d7b16-112c-4a80-9ba9-16e339fa0011");
    private static final UUID TANK_ARMOR = id("ad8d7b16-112c-4a80-9ba9-16e339fa0012");
    private static final UUID TANK_LEVEL_ARMOR = id("ad8d7b16-112c-4a80-9ba9-16e339fa0013");
    private static final UUID TANK_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0014");
    private static final UUID TANK_ATTACK_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0015");
    private static final UUID ASSASSIN_HEALTH = id("ad8d7b16-112c-4a80-9ba9-16e339fa0021");
    private static final UUID ASSASSIN_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0022");
    private static final UUID ASSASSIN_ATTACK_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0023");
    private static final UUID ASSASSIN_CRITICAL_CHANCE = id("ad8d7b16-112c-4a80-9ba9-16e339fa0024");
    private static final UUID ARCHER_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0031");
    private static final UUID ARCHER_LEVEL_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0032");
    private static final UUID MAGE_HEALTH = id("ad8d7b16-112c-4a80-9ba9-16e339fa0041");

    private PlayerClassBonuses() {}

    public static void update(ServerPlayer player, PlayerClass playerClass, int characterLevel) {
        removeAll(player);
        int level = Math.max(0, Math.min(100, characterLevel));
        switch (playerClass) {
            case WARRIOR -> {
                apply(player, Attributes.MAX_HEALTH, WARRIOR_HEALTH, 2.0, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.ATTACK_DAMAGE, WARRIOR_DAMAGE, 0.15, AttributeModifier.Operation.MULTIPLY_BASE);
                apply(player, Attributes.ATTACK_DAMAGE, WARRIOR_LEVEL_DAMAGE, level * 0.0015, AttributeModifier.Operation.MULTIPLY_BASE);
                apply(player, Attributes.ATTACK_SPEED, WARRIOR_ATTACK_SPEED, -0.10, AttributeModifier.Operation.MULTIPLY_BASE);
            }
            case TANK -> {
                apply(player, Attributes.MAX_HEALTH, TANK_HEALTH, 8.0, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.ARMOR, TANK_ARMOR, 4.0, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.ARMOR, TANK_LEVEL_ARMOR, level * 0.05, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.MOVEMENT_SPEED, TANK_SPEED, -0.10, AttributeModifier.Operation.MULTIPLY_BASE);
                apply(player, Attributes.ATTACK_SPEED, TANK_ATTACK_SPEED, -0.20, AttributeModifier.Operation.MULTIPLY_BASE);
            }
            case ASSASSIN -> {
                apply(player, Attributes.MAX_HEALTH, ASSASSIN_HEALTH, -2.0, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.MOVEMENT_SPEED, ASSASSIN_SPEED, 0.15, AttributeModifier.Operation.MULTIPLY_BASE);
                apply(player, Attributes.ATTACK_SPEED, ASSASSIN_ATTACK_SPEED, level * 0.001, AttributeModifier.Operation.MULTIPLY_BASE);
                apply(player, criticalChance(), ASSASSIN_CRITICAL_CHANCE, level * 0.0005, AttributeModifier.Operation.ADDITION);
            }
            case ARCHER -> {
                apply(player, Attributes.MOVEMENT_SPEED, ARCHER_SPEED, 0.15, AttributeModifier.Operation.MULTIPLY_BASE);
                apply(player, Attributes.MOVEMENT_SPEED, ARCHER_LEVEL_SPEED, level * 0.0005, AttributeModifier.Operation.MULTIPLY_BASE);
            }
            case MAGE -> apply(player, Attributes.MAX_HEALTH, MAGE_HEALTH, -4.0, AttributeModifier.Operation.ADDITION);
            case UNSELECTED -> { }
        }
        player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
    }

    private static void removeAll(ServerPlayer player) {
        remove(player, Attributes.MAX_HEALTH, WARRIOR_HEALTH);
        remove(player, Attributes.ATTACK_DAMAGE, WARRIOR_DAMAGE);
        remove(player, Attributes.ATTACK_DAMAGE, WARRIOR_LEVEL_DAMAGE);
        remove(player, Attributes.ATTACK_SPEED, WARRIOR_ATTACK_SPEED);
        remove(player, Attributes.MAX_HEALTH, TANK_HEALTH);
        remove(player, Attributes.ARMOR, TANK_ARMOR);
        remove(player, Attributes.ARMOR, TANK_LEVEL_ARMOR);
        remove(player, Attributes.MOVEMENT_SPEED, TANK_SPEED);
        remove(player, Attributes.ATTACK_SPEED, TANK_ATTACK_SPEED);
        remove(player, Attributes.MAX_HEALTH, ASSASSIN_HEALTH);
        remove(player, Attributes.MOVEMENT_SPEED, ASSASSIN_SPEED);
        remove(player, Attributes.ATTACK_SPEED, ASSASSIN_ATTACK_SPEED);
        remove(player, criticalChance(), ASSASSIN_CRITICAL_CHANCE);
        remove(player, Attributes.MOVEMENT_SPEED, ARCHER_SPEED);
        remove(player, Attributes.MOVEMENT_SPEED, ARCHER_LEVEL_SPEED);
        remove(player, Attributes.MAX_HEALTH, MAGE_HEALTH);
    }

    private static Attribute criticalChance() {
        return ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("attributeslib", "crit_chance"));
    }

    private static void apply(ServerPlayer player, Attribute attribute, UUID id, double value,
                              AttributeModifier.Operation operation) {
        if (attribute == null || value == 0.0) return;
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) {
            instance.addTransientModifier(new AttributeModifier(id, "Runic Skills class bonus", value, operation));
        }
    }

    private static void remove(ServerPlayer player, Attribute attribute, UUID id) {
        if (attribute == null) return;
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) instance.removeModifier(id);
    }

    private static UUID id(String value) {
        return UUID.fromString(value);
    }
}
