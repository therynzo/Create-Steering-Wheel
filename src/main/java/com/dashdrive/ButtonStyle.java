package com.dashdrive;

import net.minecraft.world.item.Item;

/** The kinds of switch that fit a button slot. PUSH springs back; the others stay where they are put. */
public enum ButtonStyle {
    SQUARE, PUSH, TOGGLE, STOP;

    public Item item() {
        return switch (this) {
            case SQUARE -> DashDrive.BUTTON.get();
            case PUSH -> DashDrive.PUSH_BUTTON.get();
            case TOGGLE -> DashDrive.TOGGLE_SWITCH.get();
            case STOP -> DashDrive.STOP_BUTTON.get();
        };
    }

    /** The style an item mounts as, or null if it is not a button. */
    public static ButtonStyle of(Item item) {
        for (ButtonStyle style : values())
            if (style.item() == item)
                return style;
        return null;
    }
}
