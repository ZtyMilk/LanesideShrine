package com.github.ztymilk.lanesideshrine.block;

import java.util.Map;

import com.github.ztymilk.lanesideshrine.block.entity.SoilDeityStatueBlockEntity;
import com.github.ztymilk.lanesideshrine.block.shrine.SoilDeityStatueTracker;
import com.github.ztymilk.lanesideshrine.block.shrine.SoilShrineMatcher;
import com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine.SoilDeityStatueBlockEntityRegistry;
import com.github.ztymilk.lanesideshrine.registry.particle.ModParticleRegistry;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 土地公像（Soil Deity Statue）：供奉于土地庙内的土地神像核心方块。
 * 处于有效土地庙/简易土地龛内且周边红蜡烛点燃时激活，固定周期向外扩散一圈淡雅的暖黄色粒子光环。
 */
public class SoilDeityStatueBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<SoilDeityStatueBlock> CODEC = simpleCodec(SoilDeityStatueBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public static final int FURNACE_AURA_RADIUS = 16;

    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Shapes.or(
            Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0),
            Block.box(3.0, 8.0, 4.0, 13.0, 24.0, 13.0)));

    public SoilDeityStatueBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        boolean lit = context.getLevel() instanceof ServerLevel serverLevel
                && SoilShrineMatcher.isShrineActivated(serverLevel, context.getClickedPos(), facing);
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(LIT, lit);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SoilDeityStatueBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (blockEntityType != SoilDeityStatueBlockEntityRegistry.SOIL_DEITY_STATUE) {
            return null;
        }
        return level.isClientSide()
                ? (lvl, pos, st, be) -> ((SoilDeityStatueBlockEntity) be).clientTick(lvl, pos, st)
                : (lvl, pos, st, be) -> ((SoilDeityStatueBlockEntity) be).serverTick(lvl, pos, st);
    }

    public static void spawnAuraRing(Level level, BlockPos pos) {
        double centerX = pos.getX() + 0.5;
        double centerY = pos.getY() + 0.95;
        double centerZ = pos.getZ() + 0.5;
        double radius = 0.2;
        double speed = 0.2;
        int points = 64;

        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0 * i) / points;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            level.addParticle(
                    ModParticleRegistry.SOIL_SHRINE_AURA,
                    centerX + cos * radius,
                    centerY,
                    centerZ + sin * radius,
                    cos * speed,
                    0.0,
                    sin * speed);
        }
    }

    public static boolean hasActivatedStatueNearby(Level level, BlockPos center) {
        return SoilDeityStatueTracker.hasActivatedStatueNearby(level, center, FURNACE_AURA_RADIUS);
    }
}
