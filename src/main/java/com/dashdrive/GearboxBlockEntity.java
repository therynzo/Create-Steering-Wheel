package com.dashdrive;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

public class GearboxBlockEntity extends LinkedBlockEntity {
    private Gear gear = Gear.NEUTRAL;

    // client only: the lever eases towards its gate position
    private float column = Gear.NEUTRAL.column, row = Gear.NEUTRAL.row, lastColumn = column, lastRow = row;

    public GearboxBlockEntity(BlockPos pos, BlockState state) {
        super(DashDrive.GEARBOX_BE.get(), pos, state);
    }

    public Gear getGear() {
        return gear;
    }

    public void setGear(int id) {
        Gear next = Gear.byId(id);
        if (next == gear)
            return;
        gear = next;
        SoundEvent sound = switch (gear) {
            case NEUTRAL -> DashDrive.GEAR_NEUTRAL_SOUND.get();
            case REVERSE -> DashDrive.GEAR_REVERSE_SOUND.get();
            default -> DashDrive.GEAR_SHIFT_SOUND.get();
        };
        // Higher gears sound a little brighter.
        float pitch = gear == Gear.REVERSE || gear == Gear.NEUTRAL ? 1f : 0.9f + gear.power / 75f;
        level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.8f, pitch);
        setChanged();
        sync();
    }

    @Override
    public boolean isActive(Channel channel) {
        return channel == Channel.SPEED || channel == Channel.REVERSE;
    }

    @Override
    protected int strength(Channel channel) {
        return switch (channel) {
            case SPEED -> gear.power;
            case REVERSE -> gear == Gear.REVERSE ? 15 : 0;
            default -> 0;
        };
    }

    public void serverTick() {
        updateLinks();
        pruneTargets();
    }

    public void clientTick() {
        lastColumn = column;
        lastRow = row;
        // Leave a gate by going through the middle row first, like a real H pattern.
        if (Math.abs(gear.column - column) > 0.05f && Math.abs(row) > 0.05f) {
            row += -row * 0.7f;
        } else {
            column += (gear.column - column) * 0.6f;
            if (Math.abs(gear.column - column) <= 0.05f)
                row += (gear.row - row) * 0.6f;
        }
    }

    public float getColumn(float partialTick) {
        return lastColumn + (column - lastColumn) * partialTick;
    }

    public float getRow(float partialTick) {
        return lastRow + (row - lastRow) * partialTick;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Gear", gear.ordinal());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        gear = Gear.byId(tag.getInt("Gear"));
    }
}
