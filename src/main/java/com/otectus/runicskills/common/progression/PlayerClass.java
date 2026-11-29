package com.otectus.runicskills.common.progression;

public enum PlayerClass {
    NONE("none"),
    WARRIOR("warrior"),
    TANK("tank"),
    ASSASSIN("assassin"),
    ARCHER("archer"),
    MAGE("mage");

    private final String id;

    PlayerClass(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public static PlayerClass fromId(String id) {
        if (id == null) {
            return NONE;
        }
        for (PlayerClass playerClass : values()) {
            if (playerClass.id.equalsIgnoreCase(id)) {
                return playerClass;
            }
        }
        return NONE;
    }
}

