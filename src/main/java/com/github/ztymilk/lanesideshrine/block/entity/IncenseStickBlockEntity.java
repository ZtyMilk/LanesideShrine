package com.github.ztymilk.lanesideshrine.block.entity;

import com.github.ztymilk.lanesideshrine.block.IncenseStickBlock;
import com.github.ztymilk.lanesideshrine.block.shrine.IncenseSourceTracker;
import com.github.ztymilk.lanesideshrine.registry.block_entity.soil_shrine.IncenseStickBlockEntityRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 香方块实体：
 * 1) 燃烧期（stage 1~10）：总计 1 分钟（每阶段 120 ticks / 6 秒），保持 15 格全高不变，白色灰柱向下延伸；
 * 2) 熄灭落灰期（stage 11~15）：燃尽熄灭后上方白灰每隔 15 ticks（0.75 秒）剥落一截，最终留下 6 格残桩。
 */
public class IncenseStickBlockEntity extends BlockEntity {
    public static final int TOTAL_BURN_TICKS = 1200; // 1 分钟 = 60s * 20 tick
    public static final int TICKS_PER_BURN_STAGE = TOTAL_BURN_TICKS / IncenseStickBlock.LAST_BURN_STAGE; // 120 ticks
    public static final int TICKS_PER_CRUMBLE_STAGE = 15; // 0.75 秒剥落一段白灰

    private static final String STAGE_TICKS_KEY = "StageTicks";

    private int stageTicks = 0;

    public IncenseStickBlockEntity(BlockPos pos, BlockState state) {
        super(IncenseStickBlockEntityRegistry.INCENSE_STICK, pos, state);
    }

    public void resetBurnProgress() {
        this.stageTicks = 0;
        IncenseSourceTracker.setActive(
                this.level, this.worldPosition, IncenseSourceTracker.DEFAULT_REPEL_RADIUS);
        this.setChanged();
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        IncenseSourceTracker.setActive(
                this.level,
                this.worldPosition,
                IncenseStickBlock.isBurning(this.getBlockState()) ? IncenseSourceTracker.DEFAULT_REPEL_RADIUS : 0);
    }

    @Override
    public void setRemoved() {
        IncenseSourceTracker.setActive(this.level, this.worldPosition, 0);
        super.setRemoved();
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int stage = state.getValue(IncenseStickBlock.STAGE);
        boolean burning = IncenseStickBlock.isBurning(state);
        IncenseSourceTracker.setActive(
                serverLevel, pos, burning ? IncenseSourceTracker.DEFAULT_REPEL_RADIUS : 0);

        if (stage <= 0 || stage >= IncenseStickBlock.MAX_STAGE) {
            this.stageTicks = 0;
            return;
        }

        int interval = burning ? TICKS_PER_BURN_STAGE : TICKS_PER_CRUMBLE_STAGE;
        if (++this.stageTicks < interval) {
            return;
        }
        this.stageTicks = 0;

        int nextStage = stage + 1;
        boolean nextBurning = nextStage <= IncenseStickBlock.LAST_BURN_STAGE;
        IncenseSourceTracker.setActive(
                serverLevel, pos, nextBurning ? IncenseSourceTracker.DEFAULT_REPEL_RADIUS : 0);
        serverLevel.setBlock(pos, state.setValue(IncenseStickBlock.STAGE, nextStage), Block.UPDATE_ALL);
        this.setChanged();

        if (burning && !nextBurning) {
            // 刚熄灭瞬间：火星消失并伴随轻微熄灭烟尘与音效
            serverLevel.sendParticles(
                    ParticleTypes.SMOKE,
                    pos.getX() + 0.5,
                    pos.getY() + 5.0 / 16.0,
                    pos.getZ() + 0.5,
                    4,
                    0.03,
                    0.04,
                    0.03,
                    0.01);
            serverLevel.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 0.25F, 1.1F);
        } else if (!burning) {
            // 上方白灰剥落：飘出少量白色灰屑
            double crumbleY = pos.getY() + IncenseStickBlock.getStageHeight(stage) / 16.0;
            serverLevel.sendParticles(
                    ParticleTypes.WHITE_ASH,
                    pos.getX() + 0.5,
                    crumbleY,
                    pos.getZ() + 0.5,
                    4,
                    0.06,
                    0.04,
                    0.06,
                    0.0);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.stageTicks = Math.max(0, input.getIntOr(STAGE_TICKS_KEY, 0));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt(STAGE_TICKS_KEY, this.stageTicks);
    }
}
