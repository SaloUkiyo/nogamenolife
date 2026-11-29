package com.otectus.runicskills.registry;

import com.otectus.runicskills.RunicSkills; // Ajusta si tu clase principal tiene otro nombre
import com.otectus.runicskills.common.skill.Skill; // Ajusta al paquete donde esté tu clase Skill
import com.otectus.runicskills.client.HandlerResources; // Ajusta al paquete de HandlerResources
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class RegistrySkills {

    public static final DeferredRegister<Skill> SKILLS =
            DeferredRegister.create(ResourceLocation.fromNamespaceAndPath(RunicSkills.MODID, "skills"), RunicSkills.MODID);

    // Habilidades adaptadas a la temática de Disboard y los Exceed
    // Nota: Se mantienen los IDs internos ("fortune", "tinkering", etc.) para no romper partidas guardadas

    public static final RegistryObject<Skill> MINING = SKILLS.register("mining", () ->
            register(0, "mining", HandlerResources.MINING_LOCKED_ICON,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/stone.png")));

    public static final RegistryObject<Skill> WOODCUTTING = SKILLS.register("woodcutting", () ->
            register(1, "woodcutting", HandlerResources.WOODCUTTING_LOCKED_ICON,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/oak_log.png")));

    public static final RegistryObject<Skill> FARMING = SKILLS.register("farming", () ->
            register(2, "farming", HandlerResources.FARMING_LOCKED_ICON,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/hay_block_side.png")));

    public static final RegistryObject<Skill> COMBAT = SKILLS.register("combat", () ->
            register(3, "combat", HandlerResources.COMBAT_LOCKED_ICON,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/crimson_planks.png")));

    public static final RegistryObject<Skill> ARCHERY = SKILLS.register("archery", () ->
            register(4, "archery", HandlerResources.ARCHERY_LOCKED_ICON,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/fletching_table_side.png")));

    public static final RegistryObject<Skill> DEFENSE = SKILLS.register("defense", () ->
            register(5, "defense", HandlerResources.DEFENSE_LOCKED_ICON,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/iron_block.png")));

    public static final RegistryObject<Skill> AGILITY = SKILLS.register("agility", () ->
            register(6, "agility", HandlerResources.AGILITY_LOCKED_ICON,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/light_blue_terracotta.png")));

    public static final RegistryObject<Skill> MAGIC = SKILLS.register("magic", () ->
            register(7, "magic", HandlerResources.MAGIC_LOCKED_ICON,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/purple_terracotta.png")));

    // Línea 42 original: Gambito de Los Blanco (Suerte / Fortune)
    public static final RegistryObject<Skill> FORTUNE = SKILLS.register("fortune", () ->
            register(8, "fortune", HandlerResources.FORTUNE_LOCKED_ICON,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/lime_terracotta.png")));

    // Línea 43 original: Forja Espiritual de Harden Fell (Ingeniería / Tinkering)
    public static final RegistryObject<Skill> TINKERING = SKILLS.register("tinkering", () ->
            register(9, "tinkering", HandlerResources.TINKERING_LOCKED_ICON,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/gray_terracotta.png")));

    /**
     * Método auxiliar de registro (mantiene la firma original de tu clase).
     */
    private static Skill register(int index, String name, ResourceLocation lockedIcon, ResourceLocation backgroundTexture) {
        return new Skill(index, name, lockedIcon, backgroundTexture);
    }

    public static void register(IEventBus eventBus) {
        SKILLS.register(eventBus);
    }
}
