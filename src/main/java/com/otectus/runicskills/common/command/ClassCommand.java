package com.otectus.runicskills.common.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.otectus.runicskills.common.capability.SkillCapability;
import com.otectus.runicskills.common.progression.PlayerClass;
import com.otectus.runicskills.network.packet.client.SyncSkillCapabilityCP;
import com.otectus.runicskills.registry.RegistryAttributes;
import com.otectus.runicskills.registry.RegistryTitles;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;

public final class ClassCommand {
    private ClassCommand() {}

    // Sugerencias automáticas al presionar Tab (imanity, dwarf, flugel, warbeast, elf)
    private static final SuggestionProvider<CommandSourceStack> RACE_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggest(
                    Arrays.stream(PlayerClass.values())
                            .filter(c -> c != PlayerClass.UNSELECTED)
                            .map(PlayerClass::id),
                    builder
            );

    public static LiteralCommandNode<CommandSourceStack> register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> classNode = dispatcher.register(buildCommand("class"));
        // Registra también /race y /raza apuntando al mismo comando
        dispatcher.register(buildCommand("race"));
        dispatcher.register(buildCommand("raza"));
        return classNode;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildCommand(String literal) {
        return Commands.literal(literal)
                .then(Commands.literal("choose")
                        .then(Commands.argument("race", StringArgumentType.word())
                                .suggests(RACE_SUGGESTIONS)
                                .executes(context -> choose(context.getSource(), StringArgumentType.getString(context, "race")))))
                .then(Commands.literal("get")
                        .executes(context -> show(context.getSource(), context.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(source -> source.hasPermission(2))
                                .executes(context -> show(context.getSource(), EntityArgument.getPlayer(context, "player")))))
                .then(Commands.literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("race", StringArgumentType.word())
                                        .suggests(RACE_SUGGESTIONS)
                                        .executes(context -> set(context.getSource(), EntityArgument.getPlayer(context, "player"),
                                                StringArgumentType.getString(context, "race"), true)))));
    }

    public static void notifyIfUnselected(ServerPlayer player) {
        SkillCapability capability = SkillCapability.get(player);
        if (capability != null && capability.getPlayerClass() == PlayerClass.UNSELECTED) {
            player.sendSystemMessage(Component.translatable("message.runicskills.class.choose"));
        }
    }

    private static int choose(CommandSourceStack source, String classId) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return set(source, source.getPlayerOrException(), classId, false);
    }

    private static int set(CommandSourceStack source, ServerPlayer player, String classId, boolean administrative) {
        PlayerClass playerClass = PlayerClass.fromId(classId);
        if (playerClass == PlayerClass.UNSELECTED
                && !classId.equalsIgnoreCase("unselected")
                && !classId.equalsIgnoreCase("sin_elegir")) {
            source.sendFailure(Component.translatable("commands.runicskills.class.invalid"));
            return 0;
        }
        if (playerClass == PlayerClass.UNSELECTED && !administrative) {
            source.sendFailure(Component.translatable("commands.runicskills.class.invalid"));
            return 0;
        }

        SkillCapability capability = SkillCapability.get(player);
        if (capability == null) {
            source.sendFailure(Component.translatable("commands.message.capability.not_found"));
            return 0;
        }
        if (!administrative && capability.getPlayerClass() != PlayerClass.UNSELECTED) {
            source.sendFailure(Component.translatable("commands.runicskills.class.already_chosen"));
            return 0;
        }

        capability.setPlayerClass(playerClass);
        if (playerClass == PlayerClass.UNSELECTED && capability.playerTitle != null
                && capability.playerTitle.startsWith("class_")) {
            capability.playerTitle = RegistryTitles.TITLELESS.get().getName();
        }
        RegistryAttributes.modifierAttributes(player);
        RegistryTitles.syncTitles(player);
        SyncSkillCapabilityCP.send(player);
        player.sendSystemMessage(Component.translatable("commands.runicskills.class.set",
                Component.translatable(playerClass.translationKey()).withStyle(ChatFormatting.BOLD)));
        if (source.getEntity() != player) {
            source.sendSuccess(() -> Component.translatable("commands.runicskills.class.set_for",
                    player.getDisplayName(), Component.translatable(playerClass.translationKey()).withStyle(ChatFormatting.BOLD)), true);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int show(CommandSourceStack source, ServerPlayer player) {
        SkillCapability capability = SkillCapability.get(player);
        if (capability == null) {
            source.sendFailure(Component.translatable("commands.message.capability.not_found"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("commands.runicskills.class.current",
                player.getDisplayName(),
                Component.translatable(capability.getPlayerClass().translationKey()).withStyle(ChatFormatting.BOLD)), false);
        return Command.SINGLE_SUCCESS;
    }
}
