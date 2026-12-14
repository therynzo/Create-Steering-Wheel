package com.dashdrive;

import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * The Gear Box: a shaft goes in one end and comes out the other, sped up or slowed down by the gear
 * chosen on the linked Throttle Box.
 */
public class TransmissionBlock extends RotatedPillarKineticBlock implements IBE<TransmissionBlockEntity> {
    public static final BooleanProperty LINKED = BooleanProperty.create("linked");
    private static final int MAX_LINK_DISTANCE = 32;

    public TransmissionBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LINKED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LINKED);
        super.createBlockStateDefinition(builder);
    }

    /** The box starts out linked when the item in hand carries a Throttle Box that is close enough. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        BlockPos shifter = usableShifter(context.getLevel(), context.getClickedPos(), context.getItemInHand());
        return state.setValue(LINKED, shifter != null);
    }

    private static BlockPos usableShifter(Level level, BlockPos pos, ItemStack stack) {
        BlockPos shifter = TransmissionItem.boundShifter(stack);
        if (shifter == null || shifter.distSqr(pos) > MAX_LINK_DISTANCE * MAX_LINK_DISTANCE)
            return null;
        // The client only needs the distance check; the server confirms the Throttle Box is still there.
        return level.isClientSide || level.getBlockEntity(shifter) instanceof GearboxBlockEntity ? shifter : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide || TransmissionItem.boundShifter(stack) == null)
            return;
        BlockPos shifter = usableShifter(level, pos, stack);
        if (shifter != null && level.getBlockEntity(pos) instanceof TransmissionBlockEntity box)
            box.bind(shifter.subtract(pos));
        else if (placer instanceof Player player)
            player.displayClientMessage(Component.translatable("message.dashdrive.too_far"), true);
    }

    /** Andesite Alloy on the Gear Box mends the linked Throttle Box's broken gears. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (GearboxBlockEntity.isRepairItem(stack)
                && level.getBlockEntity(pos) instanceof TransmissionBlockEntity box
                && box.shifterBox() != null && box.shifterBox().isBroken()) {
            if (!level.isClientSide)
                box.shifterBox().repair(player, stack);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public Class<TransmissionBlockEntity> getBlockEntityClass() {
        return TransmissionBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TransmissionBlockEntity> getBlockEntityType() {
        return DashDrive.TRANSMISSION_BE.get();
    }
}
