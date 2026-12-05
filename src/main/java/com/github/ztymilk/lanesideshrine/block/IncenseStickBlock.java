package com.github.ztymilk.lanesideshrine.block;

import com.github.ztymilk.lanesideshrine.block.entity.IncenseStickBlockEntity;
import com.github.ztymilk.lanesideshrine.block.incense.IncenseIgnitionHelper;
import com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine.IncenseStickBlockEntityRegistry;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 香方块：可无碰撞插立于地面。
 * stage 0 为未点燃（15 格）；stage 1~10 为燃烧期（保持 15 格总高，白灰从上往下烧至 10 格）；
 * stage 11~15 为熄灭期（火星熄灭，上方白灰迅速剥落至 6 格残桩）。
 */
public class IncenseStickBlock extends Block implements EntityBlock {
    public static final MapCodec<IncenseStickBlock> CODEC = simpleCodec(IncenseStickBlock::new);
    public static final int LAST_BURN_STAGE = 10;
    public static final int MAX_STAGE = 15;
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, MAX_STAGE);

    private static final int[] HEIGHTS = {15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 13, 10, 7, 6};
    private static final VoxelShape[] SHAPES = createShapes();

    private static VoxelShape[] createShapes() {
        VoxelShape[] shapes = new VoxelShape[HEIGHTS.length];
        for (int stage = 0; stage < HEIGHTS.length; stage++) {
            shapes[stage] = Block.box(7.0, 0.0, 7.0, 9.0, HEIGHTS[stage], 9.0);
        }
        return shapes;
    }

    public IncenseStickBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0));
    }

    public static boolean isBurning(BlockState state) {
        int stage = state.getValue(STAGE);
        return stage >= 1 && stage <= LAST_BURN_STAGE;
    }

    public static int getStageHeight(int stage) {
        return HEIGHTS[Math.clamp(stage, 0, MAX_STAGE)];
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(STAGE)];
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(
                state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult) {
        if (state.getValue(STAGE) == 0 && IncenseIgnitionHelper.isIgnitionTool(stack)) {
            boolean isFlint = stack.is(Items.FLINT_AND_STEEL);
            IncenseIgnitionHelper.playIgnitionSound(level, player, pos, isFlint);
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(STAGE, 1), Block.UPDATE_ALL);
                if (level.getBlockEntity(pos) instanceof IncenseStickBlockEntity blockEntity) {
                    blockEntity.resetBurnProgress();
                }
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                            ParticleTypes.SMOKE,
                            pos.getX() + 0.5,
                            pos.getY() + 15.0 / 16.0,
                            pos.getZ() + 0.5,
                            4,
                            0.02,
                            0.02,
                            0.02,
                            0.01);
                }
                IncenseIgnitionHelper.consumeIgnitionTool(player, hand, stack);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isBurning(state)) {
            return;
        }
        int stage = state.getValue(STAGE);
        if (random.nextFloat() < 0.75F) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.06;
            double y = pos.getY() + (14.5 - stage) / 16.0;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.06;
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.015, 0.0);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IncenseStickBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (level.isClientSide() || blockEntityType != IncenseStickBlockEntityRegistry.INCENSE_STICK) {
            return null;
        }
        return (lvl, pos, st, be) -> ((IncenseStickBlockEntity) be).serverTick(lvl, pos, st);
    }
}
