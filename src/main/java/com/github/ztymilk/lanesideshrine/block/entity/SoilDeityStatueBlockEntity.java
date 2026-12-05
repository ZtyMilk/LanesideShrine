package com.github.ztymilk.lanesideshrine.block.entity;

import com.github.ztymilk.lanesideshrine.block.SoilDeityStatueBlock;
import com.github.ztymilk.lanesideshrine.block.shrine.SoilDeityStatueTracker;
import com.github.ztymilk.lanesideshrine.block.shrine.SoilShrineMatcher;
import com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine.SoilDeityStatueBlockEntityRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 土地公像方块实体：服务端定时校验 .nbt 庙宇结构与红蜡烛状态并同步登记激活坐标，客户端固定周期扩散光环粒子。
 */
public class SoilDeityStatueBlockEntity extends BlockEntity {
    private static final int CHECK_INTERVAL_TICKS = 10;
    private static final int AURA_INTERVAL_TICKS = 160; // 固定 8 秒（20 tick/s * 8）

    private int serverTickCounter = CHECK_INTERVAL_TICKS - 1;
    private int clientTickCounter = AURA_INTERVAL_TICKS - 5;

    public SoilDeityStatueBlockEntity(BlockPos pos, BlockState state) {
        super(SoilDeityStatueBlockEntityRegistry.SOIL_DEITY_STATUE, pos, state);
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        SoilDeityStatueTracker.setActivated(
                this.level, this.worldPosition, this.getBlockState().getValue(SoilDeityStatueBlock.LIT));
    }

    @Override
    public void setRemoved() {
        SoilDeityStatueTracker.setActivated(this.level, this.worldPosition, false);
        super.setRemoved();
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel serverLevel) || ++this.serverTickCounter < CHECK_INTERVAL_TICKS) {
            return;
        }
        this.serverTickCounter = 0;

        Direction facing = state.getValue(SoilDeityStatueBlock.FACING);
        boolean shouldActivate = SoilShrineMatcher.isShrineActivated(serverLevel, pos, facing);
        SoilDeityStatueTracker.setActivated(serverLevel, pos, shouldActivate);
        if (state.getValue(SoilDeityStatueBlock.LIT) != shouldActivate) {
            serverLevel.setBlock(pos, state.setValue(SoilDeityStatueBlock.LIT, shouldActivate), Block.UPDATE_ALL);
        }
    }

    public void clientTick(Level level, BlockPos pos, BlockState state) {
        if (!state.getValue(SoilDeityStatueBlock.LIT)) {
            this.clientTickCounter = AURA_INTERVAL_TICKS - 5;
            return;
        }
        if (++this.clientTickCounter < AURA_INTERVAL_TICKS) {
            return;
        }
        this.clientTickCounter = 0;
        SoilDeityStatueBlock.spawnAuraRing(level, pos);
    }
}
