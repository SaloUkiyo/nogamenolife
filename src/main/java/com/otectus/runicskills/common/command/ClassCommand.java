package com.otectus.runicskills.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.otectus.runicskills.common.capability.PlayerSkillsCapability;
import com.otectus.runicskills.common.progression.PlayerClass;
import com.otectus.runicskills.common.progression.PlayerClassBonuses;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;

public class ClassCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(buildCommand("race"));
        dispatcher.register(buildCommand("class"));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildCommand(String rootLiteral) {
        return Commands.literal(rootLiteral)
                .then(Commands.literal("select")
                        .then(Commands.argument("race", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(PlayerClass.values())
                                                .filter(c -> c != PlayerClass.UNSELECTED)
                                                .map(PlayerClass::id),
                                        builder))
                                .executes(ctx -> selectRace(
                                        ctx,
                                        ctx.getSource().getPlayerOrException(),
                                        StringArgumentType.getString(ctx, "race"),
                                        false))))
                .then(Commands.literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("target", EntityArgument.player())
                                .then(Commands.argument("race", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                Arrays.stream(PlayerClass.values())
                                                        .map(PlayerClass::id),
                                                builder))
                                        .executes(ctx -> selectRace(
                                                ctx,
                                                EntityArgument.getPlayer(ctx, "target"),
                                                StringArgumentType.getString(ctx, "race"),
                                                true)))))
                .then(Commands.literal("info")
                        .executes(ctx -> showCurrentRace(ctx, ctx.getSource().getPlayerOrException(), true))
                        .then(Commands.argument("target", EntityArgument.player())
                                .requires(source -> source.hasPermission(2))
                                .executes(ctx -> showCurrentRace(ctx, EntityArgument.getPlayer(ctx, "target"), false))));
    }

    private static int selectRace(CommandContext<CommandSourceStack> ctx, ServerPlayer player, String raceId, boolean administrative) throws CommandSyntaxException {
        PlayerClass playerClass = PlayerClass.fromId(raceId);
        PlayerSkillsCapability capability = PlayerSkillsCapability.get(player);

        if (capability == null) {
            ctx.getSource().sendFailure(Component.literal("No se pudo acceder a los registros de Disboard para este jugador."));
            return 0;
        }

        // Validar que el ID ingresado exista realmente (evita que un typo administrativo reinicie a UNSELECTED por accidente)
        if (playerClass == PlayerClass.UNSELECTED && !raceId.equalsIgnoreCase(PlayerClass.UNSELECTED.id())) {
            ctx.getSource().sendFailure(Component.literal("Raza de los Exceed desconocida: '" + raceId + "'. Usa el autocompletado."));
            return 0;
        }

        if (playerClass == PlayerClass.UNSELECTED && !administrative) {
            ctx.getSource().sendFailure(Component.literal("Debes jurar ante los Diez Juramentos y elegir una raza de los Exceed válida."));
            return 0;
        }

        if (!administrative && capability.getPlayerClass() != PlayerClass.UNSELECTED) {
            ctx.getSource().sendFailure(Component.literal("¡Los Diez Juramentos son absolutos! Ya perteneces a una raza de los Exceed y no puedes cambiarla sin intervención divina."));
            return 0;
        }

        // Limpiar modificadores anteriores antes de aplicar los nuevos
        PlayerClassBonuses.clearModifiers(player);
        capability.setPlayerClass(playerClass);

        if (playerClass == PlayerClass.UNSELECTED) {
            if (capability.playerTitle != null) {
                capability.playerTitle = "";
            }
        } else {
            PlayerClassBonuses.applyRaceBonuses(player, playerClass);
        }

        // TODO: Si tu mod usa paquetes de red para actualizar HUD/GUI en el cliente, llama aquí a tu método de sincronización:
        // capability.sync(player);

        // Mensajes inmersivos estilo No Game No Life
        if (playerClass != PlayerClass.UNSELECTED) {
            player.sendSystemMessage(Component.literal("¡Aschente! ")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                    .append(Component.literal("Has jurado ante Tet y renacido en Disboard como ")
                            .withStyle(ChatFormatting.WHITE))
                    .append(Component.translatable(playerClass.translationKey())
                            .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
                    .append(Component.literal(" (Rango Exceed #" + playerClass.getExceedRank() + ").")
                            .withStyle(ChatFormatting.GRAY)));
        } else {
            player.sendSystemMessage(Component.literal("Tu vínculo con las razas de los Exceed ha sido reiniciado.")
                    .withStyle(ChatFormatting.YELLOW));
        }

        if (administrative) {
            ctx.getSource().sendSuccess(() -> Component.literal("Decreto de Tet: La raza de ")
                    .append(player.getDisplayName())
                    .append(Component.literal(" ha sido establecida a "))
                    .append(Component.translatable(playerClass.translationKey()).withStyle(ChatFormatting.BOLD)), true);
        }

        return 1;
    }

    private static int showCurrentRace(CommandContext<CommandSourceStack> ctx, ServerPlayer target, boolean isSelf) {
        PlayerSkillsCapability capability = PlayerSkillsCapability.get(target);

        if (capability == null || capability.getPlayerClass() == PlayerClass.UNSELECTED) {
            if (isSelf) {
                ctx.getSource().sendFailure(Component.literal("Aún no has elegido una raza de los Exceed. Usa /race select <raza> para jurar por los Diez Juramentos."));
            } else {
                ctx.getSource().sendFailure(Component.literal(target.getName().getString() + " aún no pertenece a ninguna raza de los Exceed."));
            }
            return 0;
        }

        PlayerClass current = capability.getPlayerClass();
        Component message = Component.literal(isSelf ? "Tu raza en Disboard es: " : "La raza de " + target.getName().getString() + " en Disboard es: ")
                .withStyle(ChatFormatting.WHITE)
                .append(Component.translatable(current.translationKey()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                .append(Component.literal(" [Exceed #" + current.getExceedRank() + "]")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));

        ctx.getSource().sendSuccess(() -> message, false);
        return 1;
    }
}
