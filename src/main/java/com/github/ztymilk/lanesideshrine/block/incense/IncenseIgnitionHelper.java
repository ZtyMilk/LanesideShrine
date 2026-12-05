package com.github.ztymilk.lanesideshrine.block.incense;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * 香火类方块的通用点火工具辅助：统一处理打火石/火焰弹的音效播放与消耗逻辑。
 */
public final class IncenseIgnitionHelper {
    private IncenseIgnitionHelper() {
    }

    public static boolean isIgnitionTool(ItemStack stack) {
        return stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE);
    }

    public static void playIgnitionSound(Level level, Player player, BlockPos pos, boolean isFlint) {
        level.playSound(
                player,
                pos,
                isFlint ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRECHARGE_USE,
                SoundSource.BLOCKS,
                1.0F,
                level.getRandom().nextFloat() * 0.4F + 0.8F);
    }

    public static void consumeIgnitionTool(Player player, InteractionHand hand, ItemStack stack) {
        if (stack.is(Items.FLINT_AND_STEEL)) {
            stack.hurtAndBreak(1, player, hand);
        } else if (stack.is(Items.FIRE_CHARGE)) {
            stack.consume(1, player);
        }
    }
}
