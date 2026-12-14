package com.dashdrive;

import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import com.simibubi.create.infrastructure.config.AllConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class TransmissionBlockEntity extends SplitShaftBlockEntity {
    /** Position of the linked Throttle Box relative to this block, so it survives vehicle assembly. */
    private BlockPos shifter;
    private Gear gear = Gear.NEUTRAL;
    private boolean reattach;
    /** Mirrors the Throttle Box, for the goggle readout. */
    private boolean broken;

    public TransmissionBlockEntity(BlockPos pos, BlockState state) {
        super(DashDrive.TRANSMISSION_BE.get(), pos, state);
    }

    public void bind(BlockPos offset) {
        shifter = offset;
        setChanged();
        sendData();
    }

    public boolean isLinked() {
        return shifter != null;
    }

    public Gear getGear() {
        return gear;
    }

    /** The linked Throttle Box, or null if there is none loaded. */
    public GearboxBlockEntity shifterBox() {
        if (shifter == null || level == null)
            return null;
        BlockPos at = worldPosition.offset(shifter);
        return level.isLoaded(at) && level.getBlockEntity(at) instanceof GearboxBlockEntity box ? box : null;
    }

    /** Output speed divided by input speed for a gear. */
    public static float baseRatio(Gear gear) {
        return switch (gear) {
            case NEUTRAL -> 0f;
            case FIRST -> 0.5f;
            case SECOND -> 0.75f;
            case THIRD -> 1f;
            case FOURTH -> 1.25f;
            case FIFTH -> 1.5f;
            case SIXTH -> 2f;
            case REVERSE -> -0.5f;
        };
    }

    /** The gear's ratio, held back so the output never passes Create's top speed. Unlinked boxes pass power straight through. */
    public float ratio() {
        if (shifter == null)
            return 1f;
        float ratio = baseRatio(gear);
        float input = Math.abs(getTheoreticalSpeed());
        if (input == 0)
            return ratio;
        float limit = AllConfigs.server().kinetics.maxRotationSpeed.get() / input;
        return Math.copySign(Math.min(Math.abs(ratio), limit), ratio);
    }

    /** Shown when looking at the box through Engineer's Goggles. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean stats = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("block.dashdrive.gear_box")));
        tooltip.add(Component.literal("    ").append(shifter == null
                ? Component.translatable("hologram.dashdrive.unlinked")
                : broken ? Component.translatable("message.dashdrive.broken")
                : Component.translatable("hologram.dashdrive.gear_box", gear.label,
                Math.round(Math.abs(getSpeed() * ratio())))).withStyle(broken ? ChatFormatting.RED : ChatFormatting.GOLD));
        return true;
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        return hasSource() && face != getSourceFacing() ? ratio() : 1f;
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide)
            return;
        if (reattach) {
            reattach = false;
            attachKinetics();
        }
        if (shifter == null)
            return;
        BlockPos at = worldPosition.offset(shifter);
        if (!level.isLoaded(at))
            return;
        GearboxBlockEntity box = shifterBox();
        boolean nowBroken = box != null && box.isBroken();
        if (nowBroken != broken) {
            broken = nowBroken;
            setChanged();
            sendData();
        }
        if (broken && level.getGameTime() % 10 == 0 && level instanceof ServerLevel server)
            server.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                    worldPosition.getZ() + 0.5, 2, 0.2, 0.05, 0.2, 0.01);
        Gear next = box != null ? box.getGear() : Gear.NEUTRAL;
        if (next == gear)
            return;
        // Take the shaft apart, change the ratio, and join it again on the next tick.
        detachKinetics();
        removeSource();
        gear = next;
        reattach = true;
        level.playSound(null, worldPosition, (next == Gear.NEUTRAL ? DashDrive.GEAR_NEUTRAL_SOUND
                : next == Gear.REVERSE ? DashDrive.GEAR_REVERSE_SOUND : DashDrive.GEAR_SHIFT_SOUND).get(),
                SoundSource.BLOCKS, 0.7f, 0.85f);
        setChanged();
        sendData();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Gear", gear.ordinal());
        tag.putBoolean("Broken", broken);
        if (shifter != null)
            tag.putIntArray("Shifter", new int[]{shifter.getX(), shifter.getY(), shifter.getZ()});
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        gear = Gear.byId(tag.getInt("Gear"));
        broken = tag.getBoolean("Broken");
        int[] at = tag.getIntArray("Shifter");
        shifter = at.length == 3 ? new BlockPos(at[0], at[1], at[2]) : null;
    }
}
