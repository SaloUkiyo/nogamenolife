package com.otectus.runicskills.common.progression;

import java.util.Locale;

public enum PlayerClass {
    UNSELECTED("unselected"),
    WARRIOR("warrior"),
    TANK("tank"),
    MAGE("mage"),
    ASSASSIN("assassin"),
    ARCHER("archer");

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
            case "guerrero" -> "warrior";
            case "tanque" -> "tank";
            case "mago" -> "mage";
            case "asesino" -> "assassin";
            case "arquero" -> "archer";
            case "sin_elegir" -> "unselected";
            default -> normalized;
        };
        for (PlayerClass playerClass : values()) {
            if (playerClass.id.equals(normalized)) return playerClass;
        }
        return UNSELECTED;
    }
}
