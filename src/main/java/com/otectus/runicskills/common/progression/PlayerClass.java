package com.otectus.runicskills.common.progression;

import java.util.Locale;

public enum PlayerClass {
    UNSELECTED("unselected"),
    IMANITY("imanity"),       // Reemplaza a Warrior (Equilibrado / Suerte)
    DWARF("dwarf"),           // Reemplaza a Tank (Tanque / Herrería)
    FLUGEL("flugel"),         // Reemplaza a Mage (Magia / Poder destructivo)
    WARBEAST("warbeast"),     // Reemplaza a Assassin (Velocidad / Críticos)
    ELF("elf");               // Reemplaza a Archer (Agilidad / Distancia)

    private final String id;

    PlayerClass(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return "class.runicskills." + id;
    }

    public static PlayerClass fromId(String id) {
        if (id == null) return UNSELECTED;
        String normalized = id.toLowerCase(Locale.ROOT);
        normalized = switch (normalized) {
            case "humano", "imanity", "warrior", "guerrero" -> "imanity";
            case "enano", "dwarf", "tank", "tanque" -> "dwarf";
            case "angel", "flugel", "flügel", "mage", "mago" -> "flugel";
            case "bestia", "warbeast", "werebeast", "assassin", "asesino" -> "warbeast";
            case "elfo", "elf", "archer", "arquero" -> "elf";
            case "sin_elegir" -> "unselected";
            default -> normalized;
        };
        for (PlayerClass playerClass : values()) {
            if (playerClass.id.equals(normalized)) return playerClass;
        }
        return UNSELECTED;
    }
}
