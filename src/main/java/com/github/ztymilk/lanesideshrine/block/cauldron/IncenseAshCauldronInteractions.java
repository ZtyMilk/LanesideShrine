package com.github.ztymilk.lanesideshrine.block.cauldron;

import com.github.ztymilk.lanesideshrine.block.IncenseAshCauldronBlock;
import com.github.ztymilk.lanesideshrine.block.entity.IncenseAshCauldronBlockEntity;
import com.github.ztymilk.lanesideshrine.block.incense.IncenseIgnitionHelper;
import com.github.ztymilk.lanesideshrine.registry.block.soil_shrine.IncenseAshCauldronRegistry;
import com.github.ztymilk.lanesideshrine.registry.item.soil_shrine.IncenseAshBucketItemRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * 香灰炼药锅的桶装倒灰与点火交互表，与方块本体解耦注册到原版 CauldronInteraction。
 */
public final class IncenseAshCauldronInteractions {
    public static final CauldronInteraction.InteractionMap INCENSE_ASH =
            CauldronInteraction.newInteractionMap("lanesideshrine_incense_ash");

    private IncenseAshCauldronInteractions() {
    }

    public static void initialize() {
        CauldronInteraction.EMPTY.map().put(
                IncenseAshBucketItemRegistry.INCENSE_ASH_BUCKET,
                IncenseAshCauldronInteractions::fillEmptyCauldron);

        var ashMap = INCENSE_ASH.map();
        ashMap.put(
                IncenseAshBucketItemRegistry.INCENSE_ASH_BUCKET,
                IncenseAshCauldronInteractions::addAshLayer);
        ashMap.put(Items.FLINT_AND_STEEL, IncenseAshCauldronInteractions::igniteCauldron);
        ashMap.put(Items.FIRE_CHARGE, IncenseAshCauldronInteractions::igniteCauldron);
    }

    private static InteractionResult fillEmptyCauldron(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            ItemStack stack) {
        return CauldronInteraction.emptyBucket(
                level,
                pos,
                player,
                hand,
                stack,
                IncenseAshCauldronRegistry.INCENSE_ASH_CAULDRON.defaultBlockState(),
                SoundEvents.SAND_PLACE);
    }

    private static InteractionResult addAshLayer(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            ItemStack stack) {
        int currentLevel = state.getValue(IncenseAshCauldronBlock.LEVEL);
        if (currentLevel >= IncenseAshCauldronBlock.MAX_LEVEL) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            player.setItemInHand(
                    hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            // 保留原有燃烧态（LIT）与当前层已燃烧剩余时间，仅提升香灰层数
            level.setBlock(
                    pos,
                    state.setValue(IncenseAshCauldronBlock.LEVEL, currentLevel + 1),
                    Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
        }
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult igniteCauldron(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            ItemStack stack) {
        if (IncenseAshCauldronBlock.isLit(state) || !IncenseIgnitionHelper.isIgnitionTool(stack)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        boolean isFlint = stack.is(Items.FLINT_AND_STEEL);
        IncenseIgnitionHelper.playIgnitionSound(level, player, pos, isFlint);
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(IncenseAshCauldronBlock.LIT, true), Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof IncenseAshCauldronBlockEntity blockEntity) {
                blockEntity.onIgnited();
            }
            if (level instanceof ServerLevel serverLevel) {
                double ashTopY = pos.getY() + IncenseAshCauldronBlock.getAshSurfaceHeight(state);
                serverLevel.sendParticles(
                        ParticleTypes.SMOKE,
                        pos.getX() + 0.5,
                        ashTopY,
                        pos.getZ() + 0.5,
                        6,
                        0.15,
                        0.03,
                        0.15,
                        0.01);
            }
            IncenseIgnitionHelper.consumeIgnitionTool(player, hand, stack);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return InteractionResult.SUCCESS;
    }
}
