package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user;

public enum Badge {
    NOVICE("Novice"),
    BEGINNER("Débutant"),
    EXPLORER("Explorateur"),
    CHAMPION("Champion"),
    LEGEND("Légende");

    private final String displayName;

    Badge(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
