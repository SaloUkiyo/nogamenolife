package com.otectus.runicskills.common.progression;

import java.util.Arrays;
import java.util.Locale;

public enum PlayerClass {
    // Estado inicial antes de jurar por los Diez Juramentos
    UNSELECTED("unselected", 0, 0xAAAAAA),

    // Las razas de los Exceed (No Game No Life)
    IMANITY("imanity", 16, 0xFFFFFF),       // Humanos (Rango 16 - Sin afinidad mágica, pura estrategia)
    SEIREN("seiren", 15, 0x33CCFF),         // Sirenas (Rango 15 - Magia acuática y encanto)
    WERBEAST("warbeast", 14, 0xFF5555),     // Hombres Bestia (Rango 14 - Sentidos agudos y Blood Break)
    LUNAMANA("lunamana", 13, 0xFFFF55),     // Habitantes de la Luna (Rango 13)
    DHAMPIR("dhampir", 12, 0xAA00AA),       // Vampiros (Rango 12 - Magia de ilusión y vuelo nocturno)
    DEMONIA("demonia", 11, 0x550000),       // Demonios (Rango 11 - Fuerza bruta y magia oscura)
    EX_MACHINA("ex_machina", 10, 0x888888), // Máquinas vivientes (Rango 10 - Análisis y replicación)
    FAIRY("fairy", 9, 0xFF99CC),            // Hadas (Rango 9 - Magia espiritual pequeña)
    DWARF("dwarf", 8, 0xFFAA00),            // Enanos (Rango 8 - Maestros de la forja y tecnología espiritual)
    ELF("elf", 7, 0x55FF55),                // Elfos (Rango 7 - Maestros de la magia arcana)
    FLUGEL("flugel", 6, 0xFF55FF),          // Ángeles de guerra (Rango 6 - Poder mágico masivo y vuelo)
    GIGANT("gigant", 5, 0xAA5500),          // Gigantes (Rango 5 - Resistencia colosal)
    DRAGONIA("dragonia", 4, 0xFF0000),      // Dragones (Rango 4 - Fuego y poder ancestral)
    ELEMENTAL("elemental", 3, 0x00FFFF),    // Elementales (Rango 3 - Esencia mágica pura)
    PHANTASMA("phantasma", 2, 0x9933FF),    // Fantasmas (Rango 2 - Alteración de la realidad)
    OLD_DEUS("old_deus", 1, 0xFFD700);      // Dioses Antiguos (Rango 1 - Creadores de conceptos)

    private final String id;
    private final int exceedRank;
    private final int colorHex;

    PlayerClass(String id, int exceedRank, int colorHex) {
        this.id = id;
        this.exceedRank = exceedRank;
        this.colorHex = colorHex;
    }

    /**
     * Identificador usado en comandos y guardado NBT
     */
    public String id() {
        return this.id;
    }

    /**
     * Clave de traducción para los archivos de idioma (en_us.json / es_es.json)
     */
    public String translationKey() {
        return "class.runicskills." + this.id;
    }

    /**
     * Rango oficial dentro de los 16 Exceed de Disboard (1 = más alto, 16 = Imanity)
     */
    public int getExceedRank() {
        return this.exceedRank;
    }

    /**
     * Color temático de la raza para mensajes y GUI
     */
    public int getColor() {
        return this.colorHex;
    }

    /**
     * Busca una raza a partir de su ID en texto
     */
    public static PlayerClass fromId(String id) {
        if (id == null || id.isEmpty()) {
            return UNSELECTED;
        }
        String normalized = id.toLowerCase(Locale.ROOT).trim();
        return Arrays.stream(values())
                .filter(race -> race.id.equals(normalized))
                .findFirst()
                .orElse(UNSELECTED);
    }
}
