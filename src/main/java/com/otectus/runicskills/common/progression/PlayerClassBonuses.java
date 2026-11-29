package com.otectus.runicskills.common.progression;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class PlayerClassBonuses {

    // UUIDs únicos para los modificadores de atributos permanentes de cada raza
    private static final UUID HEALTH_MODIFIER_ID = UUID.fromString("a1b2c3d4-1111-2222-3333-444455556666");
    private static final UUID DAMAGE_MODIFIER_ID = UUID.fromString("b2c3d4e5-1111-2222-3333-444455556666");
    private static final UUID SPEED_MODIFIER_ID = UUID.fromString("c3d4e5f6-1111-2222-3333-444455556666");
    private static final UUID ARMOR_MODIFIER_ID = UUID.fromString("d4e5f6a7-1111-2222-3333-444455556666");

    /**
     * Aplica las bonificaciones pasivas y atributos base según la raza de los Exceed.
     */
    public static void applyRaceBonuses(Player player, PlayerClass playerClass) {
        if (player == null || playerClass == null) return;

        // Limpiar modificadores previos antes de aplicar los de la nueva raza
        clearModifiers(player);

        switch (playerClass) {
            case IMANITY -> {
                // Rango 16: Sin afinidad mágica, pero gran suerte y adaptabilidad (Sora & Shiro)
                addModifier(player, Attributes.LUCK, DAMAGE_MODIFIER_ID, "Imanity Strategy Luck", 3.0, AttributeModifier.Operation.ADDITION);
                addModifier(player, Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_ID, "Imanity Agility", 0.015, AttributeModifier.Operation.ADDITION);
            }
            case DWARF -> {
                // Rango 8: Maestros de la forja, resistencia física y minería
                addModifier(player, Attributes.MAX_HEALTH, HEALTH_MODIFIER_ID, "Dwarf Stamina", 6.0, AttributeModifier.Operation.ADDITION);
                addModifier(player, Attributes.ARMOR, ARMOR_MODIFIER_ID, "Dwarf Iron Skin", 4.0, AttributeModifier.Operation.ADDITION);
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 400, 0, true, false));
            }
            case FLUGEL -> {
                // Rango 6: Ángeles de guerra con poder mágico masivo, ligereza y regeneración (Jibril)
                addModifier(player, Attributes.MAX_HEALTH, HEALTH_MODIFIER_ID, "Flugel Divine Vitality", 8.0, AttributeModifier.Operation.ADDITION);
                addModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_MODIFIER_ID, "Flugel Magic Strike", 3.0, AttributeModifier.Operation.ADDITION);
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, 0, true, false));
            }
            case WARBEAST -> {
                // Rango 14: Sentidos sobrehumanos, velocidad extrema y fuerza física (Izuna - Blood Break)
                addModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_MODIFIER_ID, "Warbeast Feral Strength", 4.0, AttributeModifier.Operation.ADDITION);
                addModifier(player, Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_ID, "Warbeast Reflexes", 0.035, AttributeModifier.Operation.ADDITION);
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 400, 1, true, false));
            }
            case ELF -> {
                // Rango 7: Maestros de la magia arcana y agilidad en la naturaleza (Fiel)
                addModifier(player, Attributes.MAX_HEALTH, HEALTH_MODIFIER_ID, "Elf Longevity", 4.0, AttributeModifier.Operation.ADDITION);
                addModifier(player, Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_ID, "Elf Grace", 0.025, AttributeModifier.Operation.ADDITION);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 0, true, false));
            }
            case SEIREN -> {
                // Rango 15: Dominio total bajo el agua
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 400, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 400, 0, true, false));
            }
            case DHAMPIR -> {
                // Rango 12: Depredadores nocturnos
                addModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_MODIFIER_ID, "Dhampir Bite", 2.5, AttributeModifier.Operation.ADDITION);
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false));
            }
            case EX_MACHINA -> {
                // Rango 10: Cuerpo mecánico de alta resistencia y análisis (Schwi)
                addModifier(player, Attributes.ARMOR, ARMOR_MODIFIER_ID, "Ex-Machina Plating", 6.0, AttributeModifier.Operation.ADDITION);
                addModifier(player, Attributes.KNOCKBACK_RESISTANCE, HEALTH_MODIFIER_ID, "Ex-Machina Stability", 0.5, AttributeModifier.Operation.ADDITION);
            }
            case GIGANT -> {
                // Rango 5: Vitalidad colosal
                addModifier(player, Attributes.MAX_HEALTH, HEALTH_MODIFIER_ID, "Gigant Colossus", 16.0, AttributeModifier.Operation.ADDITION);
                addModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_MODIFIER_ID, "Gigant Slam", 5.0, AttributeModifier.Operation.ADDITION);
            }
            case DRAGONIA -> {
                // Rango 4: Poder dracónico e inmunidad al fuego
                addModifier(player, Attributes.MAX_HEALTH, HEALTH_MODIFIER_ID, "Dragonia Scales", 12.0, AttributeModifier.Operation.ADDITION);
                addModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_MODIFIER_ID, "Dragonia Fury", 5.0, AttributeModifier.Operation.ADDITION);
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0, true, false));
            }
            case OLD_DEUS -> {
                // Rango 1: Dios Único / Dioses Antiguos (Tet)
                addModifier(player, Attributes.MAX_HEALTH, HEALTH_MODIFIER_ID, "Old Deus Divinity", 20.0, AttributeModifier.Operation.ADDITION);
                addModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_MODIFIER_ID, "Old Deus Authority", 6.0, AttributeModifier.Operation.ADDITION);
                addModifier(player, Attributes.LUCK, ARMOR_MODIFIER_ID, "Tet Game Master", 10.0, AttributeModifier.Operation.ADDITION);
            }
            default -> {
                // UNSELECTED u otras razas sin modificadores extra
            }
        }
    }

    private static void addModifier(Player player, net.minecraft.world.entity.ai.attributes.Attribute attribute, UUID id, String name, double amount, AttributeModifier.Operation operation) {
        var instance = player.getAttribute(attribute);
        if (instance != null && instance.getModifier(id) == null) {
            instance.addPermanentModifier(new AttributeModifier(id, name, amount, operation));
        }
    }

    public static void clearModifiers(Player player) {
        removeModifier(player, Attributes.MAX_HEALTH, HEALTH_MODIFIER_ID);
        removeModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_MODIFIER_ID);
        removeModifier(player, Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_ID);
        removeModifier(player, Attributes.ARMOR, ARMOR_MODIFIER_ID);
        removeModifier(player, Attributes.LUCK, DAMAGE_MODIFIER_ID);
        removeModifier(player, Attributes.LUCK, ARMOR_MODIFIER_ID);
        removeModifier(player, Attributes.KNOCKBACK_RESISTANCE, HEALTH_MODIFIER_ID);
    }

    private static void removeModifier(Player player, net.minecraft.world.entity.ai.attributes.Attribute attribute, UUID id) {
        var instance = player.getAttribute(attribute);
        if (instance != null && instance.getModifier(id) != null) {
            instance.removeModifier(id);
        }
    }
}
