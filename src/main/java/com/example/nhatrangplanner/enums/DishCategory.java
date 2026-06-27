package com.example.nhatrangplanner.enums;

public enum DishCategory {
    SAVORY_CAKE("Món bánh"),
    SEAFOOD_SPECIALTY("Đặc sản biển"),
    LOCAL_SNACK("Ăn vặt địa phương"),
    GIFT("Mua làm quà"),
    OTHER("Khác");

    private final String displayName;

    DishCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
