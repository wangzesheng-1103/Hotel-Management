package com.hotel.enums;

public enum RoomStatus {
    AVAILABLE("空闲"),
    RESERVED("已预订"),
    OCCUPIED("已入住"),
    CLEANING("打扫中"),
    MAINTENANCE("维修中");
    
    private final String description;
    
    RoomStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}

