package com.otectus.runicskills.common.progression;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ClassProgression {

    // Niveles de habilidad total necesarios para ascender de rango en Disboard
    public static final int RANK_1_LEVEL = 10;   // Iniciado de Disboard
    public static final int RANK_2_LEVEL = 25;   // Jugador Veterano
    public static final int RANK_3_LEVEL = 50;   // Maestro de los Diez Juramentos
    public static final int RANK_4_LEVEL = 80;   // Representante Plenipotenciario
    public static final int RANK_5_LEVEL = 120;  // Soberano / Pieza de Ajedrez (Race Piece)

    /**
     * Evalúa el nivel total del jugador y actualiza su rango y título racial de No Game No Life.
     */
    public static void updateProgression(ServerPlayer player, PlayerClass playerClass, int totalSkillLevel) {
        if (player == null || playerClass == null || playerClass == PlayerClass.UNSELECTED) {
            return;
        }

        int newRank = calculateRank(totalSkillLevel);
        String rankTitleKey = getRankTitleKey(playerClass, newRank);

        // Reaplicar bonificaciones pasivas escaladas si corresponde
        PlayerClassBonuses.applyRaceBonuses(player, playerClass);
    }

    /**
     * Calcula el rango (1 a 5) según el nivel acumulado de habilidades.
     */
    public static int calculateRank(int totalSkillLevel) {
        if (totalSkillLevel >= RANK_5_LEVEL) return 5;
        if (totalSkillLevel >= RANK_4_LEVEL) return 4;
        if (totalSkillLevel >= RANK_3_LEVEL) return 3;
        if (totalSkillLevel >= RANK_2_LEVEL) return 2;
        if (totalSkillLevel >= RANK_1_LEVEL) return 1;
        return 0;
    }

    /**
     * Devuelve la clave de traducción exacta para el título de rango (ej: "class_imanity_5").
     * Coincide con la línea 47 de tu log: return "class_" + playerClass.id() + "_" + rank;
     */
    public static String getRankTitleKey(PlayerClass playerClass, int rank) {
        if (playerClass == null || playerClass == PlayerClass.UNSELECTED) {
            return "class_unselected_0";
        }
        return "class_" + playerClass.id() + "_" + rank;
    }

    /**
     * Devuelve el título narrativo por defecto en español/inglés temático de No Game No Life
     * por si aún no está definido en el archivo .json de idiomas.
     */
    public static Component getFormattedRankTitle(PlayerClass playerClass, int rank) {
        if (playerClass == null || playerClass == PlayerClass.UNSELECTED || rank <= 0) {
            return Component.literal("Viajero sin Juramento").withStyle(ChatFormatting.GRAY);
        }

        String title = switch (playerClass) {
            case IMANITY -> switch (rank) {
                case 1 -> "Ciudadano de Elkia";
                case 2 -> "Estratega de la Corte";
                case 3 -> "Maestro de Juegos";
                case 4 -> "Monarca de Elkia";
                case 5 -> "「Los Blanco」 (Pieza de Imanity)";
                default -> "Imanity";
            };
            case FLUGEL -> switch (rank) {
                case 1 -> "Exploradora de Avant Heim";
                case 2 -> "Coleccionista de Sabiduría";
                case 3 -> "Ángel de la Gran Guerra";
                case 4 -> "Espada del Consejo de 18 Alas";
                case 5 -> "「Airstrike」 (Pieza de Flügel)";
                default -> "Flügel";
            };
            case WARBEAST -> switch (rank) {
                case 1 -> "Cazador de la Federación Oriental";
                case 2 -> "Guerrero de Sentidos Agudos";
                case 3 -> "Portador del Blood Break";
                case 4 -> "Emisario de la Sacerdotisa";
                case 5 -> "「Bestia Suprema」 (Pieza de Warbeast)";
                default -> "Warbeast";
            };
            case ELF -> switch (rank) {
                case 1 -> "Aprendiz de Elven Gard";
                case 2 -> "Tejedor de Círculos Mágicos";
                case 3 -> "Archimago del Bosque";
                case 4 -> "Senador de Elven Gard";
                case 5 -> "「Soberano Arcano」 (Pieza de Elf)";
                default -> "Elf";
            };
            case DWARF -> switch (rank) {
                case 1 -> "Aprendiz de Harden Fell";
                case 2 -> "Artífice de Runas";
                case 3 -> "Maestro Forjador Espiritual";
                case 4 -> "Ingeniero de E-Bombs";
                case 5 -> "「Gran Forjador」 (Pieza de Dwarf)";
                default -> "Dwarf";
            };
            case EX_MACHINA -> switch (rank) {
                case 1 -> "Unidad Prüfer";
                case 2 -> "Unidad Beobachter";
                case 3 -> "Unidad Kämpfer";
                case 4 -> "Enlace del Clúster";
                case 5 -> "「Corazón de la Máquina」 (Pieza de Ex-Machina)";
                default -> "Ex-Machina";
            };
            case OLD_DEUS -> switch (rank) {
                case 1 -> "Esencia Divina";
                case 2 -> "Concepto Viviente";
                case 3 -> "Portador del Suniaster";
                case 4 -> "Árbitro de los Diez Juramentos";
                case 5 -> "「Dios Único - Tet」";
                default -> "Old Deus";
            };
            default -> "Rango " + rank + " de " + playerClass.id().toUpperCase();
        };

        ChatFormatting color = switch (rank) {
            case 5 -> ChatFormatting.GOLD;
            case 4 -> ChatFormatting.LIGHT_PURPLE;
            case 3 -> ChatFormatting.AQUA;
            case 2 -> ChatFormatting.GREEN;
            default -> ChatFormatting.WHITE;
        };

        return Component.literal(title).withStyle(color, ChatFormatting.BOLD);
    }

    /**
     * Notifica al jugador cuando asciende de rango en Disboard.
     */
    public static void notifyRankUp(ServerPlayer player, PlayerClass playerClass, int newRank) {
        if (player == null || newRank <= 0) return;
        player.sendSystemMessage(
                Component.literal("¡Has ascendido en los registros de Disboard! Nuevo título: ")
                        .withStyle(ChatFormatting.YELLOW)
                        .append(getFormattedRankTitle(playerClass, newRank))
        );
    }
}
