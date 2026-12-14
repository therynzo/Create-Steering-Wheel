package com.dashdrive;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class GearboxBlockEntity extends LinkedBlockEntity {
    private Gear gear = Gear.NEUTRAL;
    /** The last forward gear used, for the one-step-at-a-time rule. */
    private int lastDrive;
    private long neutralSince;
    private boolean broken;

    // client only: the lever eases towards its gate position
    private float column = Gear.NEUTRAL.column, row = Gear.NEUTRAL.row, lastColumn = column, lastRow = row;

    public GearboxBlockEntity(BlockPos pos, BlockState state) {
        super(DashDrive.GEARBOX_BE.get(), pos, state);
    }

    public Gear getGear() {
        return gear;
    }

    public boolean isBroken() {
        return broken;
    }

    /** 0 once the box has rested in neutral long enough to start again from first or reverse. */
    public int lastDrive() {
        if (gear == Gear.NEUTRAL && level != null && level.getGameTime() - neutralSince >= ShiftRule.REST_TICKS)
            return 0;
        return lastDrive;
    }

    public void setGear(int id, ServerPlayer driver) {
        Gear next = Gear.byId(id);
        if (broken) {
            driver.displayClientMessage(Component.translatable("message.dashdrive.broken")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (next == gear)
            return;
        if (!ShiftRule.allowed(lastDrive(), next)) {
            breakGears(driver);
            return;
        }
        if (next == Gear.NEUTRAL)
            neutralSince = level.getGameTime();
        else
            lastDrive = ShiftRule.level(next);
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

    /** A skipped gear strips the teeth: no power until it is repaired. */
    private void breakGears(ServerPlayer driver) {
        broken = true;
        gear = Gear.NEUTRAL;
        lastDrive = 0;
        level.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.7f, 0.6f);
        level.playSound(null, worldPosition, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 1f, 0.6f);
        smoke(20);
        driver.displayClientMessage(Component.translatable("message.dashdrive.broke")
                .withStyle(ChatFormatting.RED), true);
        setChanged();
        sync();
    }

    private void smoke(int amount) {
        if (level instanceof ServerLevel server)
            server.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 0.6,
                    worldPosition.getZ() + 0.5, amount, 0.15, 0.15, 0.15, 0.01);
    }

    public static boolean isRepairItem(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem())
                .equals(ResourceLocation.fromNamespaceAndPath("create", "andesite_alloy"));
    }

    /** Uses one Andesite Alloy on a broken box. */
    public void repair(Player player, ItemStack stack) {
        if (!broken)
            return;
        broken = false;
        lastDrive = 0;
        stack.consume(1, player);
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6f, 1.2f);
        player.displayClientMessage(Component.translatable("message.dashdrive.repaired"), true);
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
        if (broken && level.getGameTime() % 10 == 0)
            smoke(2);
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
        tag.putInt("LastDrive", lastDrive);
        tag.putLong("NeutralSince", neutralSince);
        tag.putBoolean("Broken", broken);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        gear = Gear.byId(tag.getInt("Gear"));
        lastDrive = tag.getInt("LastDrive");
        neutralSince = tag.getLong("NeutralSince");
        broken = tag.getBoolean("Broken");
    }
}
