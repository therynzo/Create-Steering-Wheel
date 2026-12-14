package com.dashdrive;

/**
 * The gear stick while the mouse holds it. It can only travel along the H-shaped gate: sideways on the
 * neutral rail, and up or down inside a column. Columns run from -1.5 (left) to 1.5, rows from -1 to 1.
 */
public final class GateStick {
    private static final float STEP = 0.05f;
    /** How far the mouse must pull up or down before the stick leaves the rail. */
    private static final float PULL = 0.35f;

    private float column, row;

    public GateStick(Gear from) {
        column = from.column;
        row = from.row;
    }

    public float column() {
        return column;
    }

    public float row() {
        return row;
    }

    /** Moves as far along the gate towards the mouse as the gate allows. */
    public void follow(float mouseColumn, float mouseRow) {
        float tx = clamp(mouseColumn, 1.5f), ty = clamp(mouseRow, 1f);
        float slot = slot(tx);
        for (int i = 0; i < 200; i++) {
            float oldColumn = column, oldRow = row;
            if (row == 0) {
                boolean pulling = Math.abs(ty) > PULL && !(slot == 1.5f && ty > 0);
                if (pulling && column == slot)
                    row = approach(row, ty);
                else
                    column = approach(column, pulling ? slot : tx);
            } else if (slot(column) != slot) {
                row = approach(row, 0);
            } else {
                // Never jump straight from a forward gear to the one behind it without passing the rail.
                row = approach(row, row * ty < 0 ? 0 : ty);
            }
            if (column == oldColumn && row == oldRow)
                return;
        }
    }

    /** The gear the stick is in: a column pushed most of the way home, otherwise neutral. */
    public Gear gear() {
        return gearAt(0.75f);
    }

    /** The gear it drops into when let go: halfway is enough. */
    public Gear release() {
        return gearAt(0.5f);
    }

    private Gear gearAt(float depth) {
        if (Math.abs(row) >= depth)
            for (Gear gear : Gear.values())
                if (gear != Gear.NEUTRAL && gear.column == column && gear.row * row > 0)
                    return gear;
        return Gear.NEUTRAL;
    }

    private static float slot(float column) {
        return clamp(Math.round(column + 0.5f) - 0.5f, 1.5f);
    }

    private static float approach(float from, float to) {
        if (Math.abs(to - from) <= STEP)
            return to;
        float next = from + Math.copySign(STEP, to - from);
        // Stop exactly on the rail instead of stepping over it.
        return from * next < 0 && Math.abs(from) <= STEP ? 0 : next;
    }

    private static float clamp(float value, float limit) {
        return Math.max(-limit, Math.min(limit, value));
    }
}
