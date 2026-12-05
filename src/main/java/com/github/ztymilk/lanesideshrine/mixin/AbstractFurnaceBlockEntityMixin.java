package com.github.ztymilk.lanesideshrine.mixin;

import java.util.Set;

import com.github.ztymilk.lanesideshrine.LanesideShrine;
import com.github.ztymilk.lanesideshrine.block.SoilDeityStatueBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 限制原版熔炉仅在附近存在已激活的土地公像时，才能执行受土地祝福的烧制配方（木板→木粉、花朵→花粉）。
 */
@Mixin(AbstractFurnaceBlockEntity.class)
public class AbstractFurnaceBlockEntityMixin {
    @Unique
    private static final Set<Identifier> BLESSED_SMELTING_RECIPES = Set.of(
            LanesideShrine.id("wood_powder_from_planks"),
            LanesideShrine.id("pollen_from_flowers"));

    @ModifyVariable(
            method = "serverTick",
            at = @At(value = "STORE", ordinal = 0),
            ordinal = 0)
    private static RecipeHolder<?> lanesideshrine$gateBlessedSmelting(
            RecipeHolder<?> recipeHolder,
            ServerLevel level,
            BlockPos pos,
            BlockState state,
            AbstractFurnaceBlockEntity blockEntity) {
        if (recipeHolder != null && BLESSED_SMELTING_RECIPES.contains(recipeHolder.id().identifier())) {
            if (!(blockEntity instanceof FurnaceBlockEntity)
                    || !SoilDeityStatueBlock.hasActivatedStatueNearby(level, pos)) {
                return null;
            }
        }
        return recipeHolder;
    }
}
