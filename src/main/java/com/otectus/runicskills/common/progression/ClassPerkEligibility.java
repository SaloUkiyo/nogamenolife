package com.otectus.runicskills.common.progression;

import java.util.Set;

public class ClassPerkEligibility {

    /**
     * Verifica si una raza de los Exceed tiene afinidad para desbloquear una habilidad/perk específica.
     */
    public static boolean isEligible(PlayerClass playerClass, String perkId) {
        if (playerClass == null || playerClass == PlayerClass.UNSELECTED) {
            return false;
        }
        if (perkId == null || perkId.isEmpty()) {
            return false;
        }

        Set<String> allowedPerks = getEligiblePerks(playerClass);
        // Si la raza tiene acceso universal (como Old Deus) o contiene el perk específico
        return allowedPerks.contains("ALL_EXCEED_PERKS") || allowedPerks.contains(perkId.toLowerCase());
    }

    /**
     * Devuelve el conjunto de habilidades/perks desbloqueables por cada raza de Disboard.
     * Ajusta los IDs de los strings si tus perks tienen nombres internos específicos.
     */
    public static Set<String> getEligiblePerks(PlayerClass playerClass) {
        if (playerClass == null) {
            return Set.of();
        }

        return switch (playerClass) {
            case UNSELECTED -> Set.of();

            // Rango 16 - Imanity: Sin afinidad mágica, pero maestros de la estrategia, suerte y comercio
            case IMANITY -> Set.of(
                    "blank_gambit",       // Estrategia de Los Blanco (Sora & Shiro)
                    "fortune_mastery",    // Bonificación de suerte y botín
                    "tactician_mind",     // Experiencia extra y negociación
                    "survival_instinct"
            );

            // Rango 15 - Seiren: Dominio acuático y canto encantador
            case SEIREN -> Set.of(
                    "aquatic_affinity",
                    "siren_song",
                    "ocean_grace"
            );

            // Rango 14 - Warbeast: Sentidos agudos, combate físico y Blood Break
            case WARBEAST -> Set.of(
                    "blood_break",        // Liberación física extrema (Izuna)
                    "predator_senses",    // Detección y visión nocturna
                    "feral_agility",      // Velocidad y salto mejorado
                    "combat_mastery"
            );

            // Rango 13 - Lunamana: Afinidad lunar y mística
            case LUNAMANA -> Set.of(
                    "lunar_blessing",
                    "astral_sight"
            );

            // Rango 12 - Dhampir: Magia de ilusión y robo vital
            case DHAMPIR -> Set.of(
                    "shadow_illusion",
                    "life_drain",
                    "night_hunter"
            );

            // Rango 11 - Demonia: Fuerza oscura y resistencia al fuego
            case DEMONIA -> Set.of(
                    "demonic_strength",
                    "hellfire_aura",
                    "dark_magic"
            );

            // Rango 10 - Ex-Machina: Análisis de combate, sincronización y defensa mecánica
            case EX_MACHINA -> Set.of(
                    "task_analysis",      // Copiar y analizar patrones (Schwi)
                    "cluster_link",       // Resistencia y armadura reforzada
                    "tinkering_mastery"   // Maestría en crafteo e ingeniería
            );

            // Rango 9 - Fairy: Magia espiritual ligera
            case FAIRY -> Set.of(
                    "spirit_spark",
                    "feather_step"
            );

            // Rango 8 - Dwarf: Maestros de la herrería, minería y tecnología espiritual (E-Bomb)
            case DWARF -> Set.of(
                    "master_smith",       // Reparación y mejora de equipo
                    "deep_miner",         // Velocidad y fortuna al minar
                    "spirit_forging",     // Creación de artefactos
                    "tinkering_mastery"
            );

            // Rango 7 - Elf: Maestros de la magia arcana y arquería (Fiel)
            case ELF -> Set.of(
                    "arcane_mastery",     // Magia elemental avanzada
                    "forest_stride",      // Agilidad en naturaleza
                    "elven_precision",    // Daño crítico a distancia
                    "mana_flow"
            );

            // Rango 6 - Flügel: Ángeles de guerra con magia destructiva y conocimiento ancestral (Jibril)
            case FLUGEL -> Set.of(
                    "heavenly_strike",    // Ataque mágico devastador (Airstrike)
                    "akashic_knowledge",  // Ganancia masiva de XP y encantamientos
                    "angelic_flight",     // Caída lenta / impulso aéreo
                    "arcane_mastery"
            );

            // Rango 5 - Gigant: Fuerza titánica y resistencia inamovible
            case GIGANT -> Set.of(
                    "titan_strength",
                    "earth_shatter",
                    "colossus_skin"
            );

            // Rango 4 - Dragonia: Fuego dracónico y poder ancestral
            case DRAGONIA -> Set.of(
                    "dragon_breath",
                    "ancient_scales",
                    "inferno_immunity"
            );

            // Rango 3 - Elemental: Control puro de los elementos
            case ELEMENTAL -> Set.of(
                    "pure_essence",
                    "elemental_storm",
                    "mana_flow"
            );

            // Rango 2 - Phantasma: Alteración de la realidad y etereidad
            case PHANTASMA -> Set.of(
                    "reality_warp",
                    "ethereal_form",
                    "arcane_mastery"
            );

            // Rango 1 - Old Deus: Dios Único / Dioses Antiguos (Tet)
            case OLD_DEUS -> Set.of(
                    "ALL_EXCEED_PERKS",   // Acceso total a cualquier habilidad
                    "ten_pledges_authority"
            );
        };
    }
}
