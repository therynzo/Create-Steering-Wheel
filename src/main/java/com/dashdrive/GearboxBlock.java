package com.dashdrive;

import com.dashdrive.net.Network;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;

/** A slab-thin gear shifter that mounts on floors, walls and ceilings, like a lever. */
public class GearboxBlock extends Block implements EntityBlock {
    public static final EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public GearboxBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACE, AttachFace.FLOOR).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACE, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        Direction towardPlayer = context.getHorizontalDirection().getOpposite();
        if (clicked.getAxis() == Direction.Axis.Y)
            return defaultBlockState()
                    .setValue(FACE, clicked == Direction.UP ? AttachFace.FLOOR : AttachFace.CEILING)
                    .setValue(FACING, towardPlayer);
        return defaultBlockState().setValue(FACE, AttachFace.WALL).setValue(FACING, clicked);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    /** Degrees about X then Y that turn the floor model (front north) into this state. Matches the blockstate file. */
    public static int xRotation(BlockState state) {
        return switch (state.getValue(FACE)) {
            case FLOOR -> 0;
            case WALL -> 90;
            case CEILING -> 180;
        };
    }

    public static int yRotation(BlockState state) {
        int y = ((int) state.getValue(FACING).toYRot() + 180) % 360;
        return state.getValue(FACE) == AttachFace.CEILING ? (y + 180) % 360 : y;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int x = xRotation(state), y = yRotation(state);
        return Shapes.or(turned(x, y, 0, 0, 0, 16, 6, 16), turned(x, y, 4, 6, 4, 12, 12, 12));
    }

    private static VoxelShape turned(int xRot, int yRot, double x0, double y0, double z0,
                                     double x1, double y1, double z1) {
        double[] a = turn(xRot, yRot, x0, y0, z0), b = turn(xRot, yRot, x1, y1, z1);
        return box(Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.min(a[2], b[2]),
                Math.max(a[0], b[0]), Math.max(a[1], b[1]), Math.max(a[2], b[2]));
    }

    private static double[] turn(int xRot, int yRot, double x, double y, double z) {
        x -= 8;
        y -= 8;
        z -= 8;
        double a = Math.toRadians(-xRot), b = Math.toRadians(-yRot);
        double ca = Math.round(Math.cos(a)), sa = Math.round(Math.sin(a));
        double cb = Math.round(Math.cos(b)), sb = Math.round(Math.sin(b));
        double y2 = y * ca - z * sa, z2 = y * sa + z * ca;
        return new double[]{x * cb + z2 * sb + 8, y2 + 8, -x * sb + z2 * cb + 8};
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** Andesite Alloy mends a box that was broken by skipping a gear. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (GearboxBlockEntity.isRepairItem(stack) && level.getBlockEntity(pos) instanceof GearboxBlockEntity box
                && box.isBroken()) {
            if (!level.isClientSide)
                box.repair(player, stack);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)
                || !(level.getBlockEntity(pos) instanceof GearboxBlockEntity box))
            return InteractionResult.PASS;
        if (player.isShiftKeyDown())
            box.openLinkMenu(serverPlayer);
        else
            PacketDistributor.sendToPlayer(serverPlayer, new Network.OpenGears(pos));
        return InteractionResult.CONSUME;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GearboxBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != DashDrive.GEARBOX_BE.get())
            return null;
        BlockEntityTicker<GearboxBlockEntity> ticker = level.isClientSide
                ? (l, p, s, be) -> be.clientTick()
                : (l, p, s, be) -> be.serverTick();
        return (BlockEntityTicker<T>) ticker;
    }
}
