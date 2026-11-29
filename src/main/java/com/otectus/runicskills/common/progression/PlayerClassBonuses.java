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
    // Imanity (Humanos - Astucia y Suerte)
    private static final UUID IMANITY_LUCK = id("ad8d7b16-112c-4a80-9ba9-16e339fa0001");
    private static final UUID IMANITY_LEVEL_LUCK = id("ad8d7b16-112c-4a80-9ba9-16e339fa0002");
    private static final UUID IMANITY_ATTACK_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0003");

    // Dwarf (Enanos - Tanques pesados)
    private static final UUID DWARF_HEALTH = id("ad8d7b16-112c-4a80-9ba9-16e339fa0011");
    private static final UUID DWARF_ARMOR = id("ad8d7b16-112c-4a80-9ba9-16e339fa0012");
    private static final UUID DWARF_LEVEL_ARMOR = id("ad8d7b16-112c-4a80-9ba9-16e339fa0013");
    private static final UUID DWARF_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0014");

    // Flügel (Poder destructivo)
    private static final UUID FLUGEL_HEALTH = id("ad8d7b16-112c-4a80-9ba9-16e339fa0021");
    private static final UUID FLUGEL_DAMAGE = id("ad8d7b16-112c-4a80-9ba9-16e339fa0022");
    private static final UUID FLUGEL_LEVEL_DAMAGE = id("ad8d7b16-112c-4a80-9ba9-16e339fa0023");

    // Warbeast (Velocidad Blood Break y Críticos)
    private static final UUID WARBEAST_HEALTH = id("ad8d7b16-112c-4a80-9ba9-16e339fa0031");
    private static final UUID WARBEAST_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0032");
    private static final UUID WARBEAST_ATTACK_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0033");
    private static final UUID WARBEAST_CRIT = id("ad8d7b16-112c-4a80-9ba9-16e339fa0034");

    // Elf (Agilidad mágica, frágiles)
    private static final UUID ELF_HEALTH = id("ad8d7b16-112c-4a80-9ba9-16e339fa0041");
    private static final UUID ELF_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0042");
    private static final UUID ELF_LEVEL_SPEED = id("ad8d7b16-112c-4a80-9ba9-16e339fa0043");

    private PlayerClassBonuses() {}

    public static void update(ServerPlayer player, PlayerClass playerClass, int characterLevel) {
        removeAll(player);
        int level = Math.max(0, Math.min(100, characterLevel));
        switch (playerClass) {
            case IMANITY -> {
                apply(player, Attributes.LUCK, IMANITY_LUCK, 2.0, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.LUCK, IMANITY_LEVEL_LUCK, level * 0.03, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.ATTACK_SPEED, IMANITY_ATTACK_SPEED, 0.10, AttributeModifier.Operation.MULTIPLY_BASE);
            }
            case DWARF -> {
                apply(player, Attributes.MAX_HEALTH, DWARF_HEALTH, 8.0, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.ARMOR, DWARF_ARMOR, 4.0, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.ARMOR, DWARF_LEVEL_ARMOR, level * 0.05, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.MOVEMENT_SPEED, DWARF_SPEED, -0.10, AttributeModifier.Operation.MULTIPLY_BASE);
            }
            case FLUGEL -> {
                apply(player, Attributes.MAX_HEALTH, FLUGEL_HEALTH, 4.0, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.ATTACK_DAMAGE, FLUGEL_DAMAGE, 0.20, AttributeModifier.Operation.MULTIPLY_BASE);
                apply(player, Attributes.ATTACK_DAMAGE, FLUGEL_LEVEL_DAMAGE, level * 0.002, AttributeModifier.Operation.MULTIPLY_BASE);
            }
            case WARBEAST -> {
                apply(player, Attributes.MAX_HEALTH, WARBEAST_HEALTH, -2.0, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.MOVEMENT_SPEED, WARBEAST_SPEED, 0.20, AttributeModifier.Operation.MULTIPLY_BASE);
                apply(player, Attributes.ATTACK_SPEED, WARBEAST_ATTACK_SPEED, 0.15 + (level * 0.001), AttributeModifier.Operation.MULTIPLY_BASE);
                apply(player, criticalChance(), WARBEAST_CRIT, 0.05 + (level * 0.0005), AttributeModifier.Operation.ADDITION);
            }
            case ELF -> {
                apply(player, Attributes.MAX_HEALTH, ELF_HEALTH, -4.0, AttributeModifier.Operation.ADDITION);
                apply(player, Attributes.MOVEMENT_SPEED, ELF_SPEED, 0.15, AttributeModifier.Operation.MULTIPLY_BASE);
                apply(player, Attributes.MOVEMENT_SPEED, ELF_LEVEL_SPEED, level * 0.0005, AttributeModifier.Operation.MULTIPLY_BASE);
            }
            case UNSELECTED -> { }
        }
        player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
    }

    private static void removeAll(ServerPlayer player) {
        remove(player, Attributes.LUCK, IMANITY_LUCK);
        remove(player, Attributes.LUCK, IMANITY_LEVEL_LUCK);
        remove(player, Attributes.ATTACK_SPEED, IMANITY_ATTACK_SPEED);
        remove(player, Attributes.MAX_HEALTH, DWARF_HEALTH);
        remove(player, Attributes.ARMOR, DWARF_ARMOR);
        remove(player, Attributes.ARMOR, DWARF_LEVEL_ARMOR);
        remove(player, Attributes.MOVEMENT_SPEED, DWARF_SPEED);
        remove(player, Attributes.MAX_HEALTH, FLUGEL_HEALTH);
        remove(player, Attributes.ATTACK_DAMAGE, FLUGEL_DAMAGE);
        remove(player, Attributes.ATTACK_DAMAGE, FLUGEL_LEVEL_DAMAGE);
        remove(player, Attributes.MAX_HEALTH, WARBEAST_HEALTH);
        remove(player, Attributes.MOVEMENT_SPEED, WARBEAST_SPEED);
        remove(player, Attributes.ATTACK_SPEED, WARBEAST_ATTACK_SPEED);
        remove(player, criticalChance(), WARBEAST_CRIT);
        remove(player, Attributes.MAX_HEALTH, ELF_HEALTH);
        remove(player, Attributes.MOVEMENT_SPEED, ELF_SPEED);
        remove(player, Attributes.MOVEMENT_SPEED, ELF_LEVEL_SPEED);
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
