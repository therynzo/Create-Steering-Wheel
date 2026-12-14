package com.dashdrive;

/**
 * Gears have to be taken one at a time. "last" is the forward gear the box was in most recently,
 * or 0 when it is standing still.
 */
public final class ShiftRule {
    /** Ticks in neutral after which the box counts as standing still again. */
    public static final int REST_TICKS = 100;

    /** 1 to 6 for the forward gears, 0 for neutral and reverse. */
    public static int level(Gear gear) {
        return gear == Gear.NEUTRAL || gear == Gear.REVERSE ? 0 : gear.ordinal();
    }

    public static boolean allowed(int last, Gear next) {
        if (next == Gear.NEUTRAL)
            return true;
        if (next == Gear.REVERSE)
            return last <= 1;
        return Math.abs(level(next) - last) <= 1;
    }

    /** One step up the sequence R, N, 1 ... 6. */
    public static Gear up(Gear from, int last) {
        return switch (from) {
            case REVERSE -> Gear.NEUTRAL;
            case NEUTRAL -> Gear.byId(Math.min(6, last + 1));
            default -> Gear.byId(Math.min(6, level(from) + 1));
        };
    }

    /** One step down the sequence. */
    public static Gear down(Gear from, int last) {
        return switch (from) {
            case REVERSE -> Gear.REVERSE;
            case NEUTRAL -> last <= 1 ? Gear.REVERSE : Gear.byId(last - 1);
            case FIRST -> Gear.NEUTRAL;
            default -> Gear.byId(level(from) - 1);
        };
    }
}
