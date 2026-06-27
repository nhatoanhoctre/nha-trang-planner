package com.example.nhatrangplanner.enums;

public enum PlaceType {
    RESTAURANT("Nhà hàng"),
    LOCAL_EATERY("Quán local"),
    SPECIALTY_SHOP("Cửa hàng đặc sản"),
    ATTRACTION("Tham quan"),
    HOTEL("Khách sạn"),
    BEACH("Bãi biển"),
    ISLAND("Đảo"),
    CAFE("Cà phê"),
    TRANSPORT("Di chuyển"),
    OTHER("Khác");

    private final String displayName;

    PlaceType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
