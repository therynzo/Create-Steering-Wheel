package com.dashdrive;

/** Positions of the H-pattern gate (N sits above R). Higher gears send a stronger redstone signal. */
public enum Gear {
    NEUTRAL("N", 0, 1.5f, 1), FIRST("1", 3, -1.5f, 1), SECOND("2", 5, -1.5f, -1), THIRD("3", 7, -0.5f, 1),
    FOURTH("4", 10, -0.5f, -1), FIFTH("5", 12, 0.5f, 1), SIXTH("6", 15, 0.5f, -1), REVERSE("R", 3, 1.5f, -1);

    public final String label;
    public final int power;
    /** Gate position from the driver's view: column left (-1.5) to right (1.5), row forward (1) or back (-1). */
    public final float column, row;

    Gear(String label, int power, float column, int row) {
        this.label = label;
        this.power = power;
        this.column = column;
        this.row = row;
    }

    public static Gear byId(int id) {
        return id >= 0 && id < values().length ? values()[id] : NEUTRAL;
    }
}
