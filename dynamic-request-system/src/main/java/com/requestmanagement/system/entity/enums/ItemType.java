package com.requestmanagement.system.entity.enums;

import java.util.Map;

public enum ItemType {
    KEYBOARD,
    MOUSE,
    HEADSET,
    CABLE,
    MONITOR,
    LAPTOP,
    DESKTOP_PC,
    OTHER;
    private static final  Map<ItemType,CostCategory> COST_MAP = Map.of(
            KEYBOARD, CostCategory.LOW,
            MOUSE, CostCategory.LOW,
            HEADSET, CostCategory.LOW,
            CABLE, CostCategory.LOW,
            MONITOR, CostCategory.HIGH,
            LAPTOP, CostCategory.HIGH,
            DESKTOP_PC, CostCategory.HIGH,
            OTHER, CostCategory.LOW
    );

    public CostCategory costCategory(){
        return COST_MAP.getOrDefault(this,CostCategory.LOW);
    }
}
