package com.github.ztymilk.lanesideshrine.mixin;

import com.github.ztymilk.lanesideshrine.entity.ai.FleeIncenseGoal;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为非豁免的敌对怪物注入「远离点燃的香」避邪 AI（镇宅辟邪）。
 */
@Mixin(Mob.class)
public abstract class MobMixin {
    @Shadow
    @Final
    protected GoalSelector goalSelector;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void lanesideshrine$addIncenseRepelGoal(
            EntityType<? extends Mob> entityType,
            Level level,
            CallbackInfo ci) {
        if (level != null && !level.isClientSide()
                && (Object) this instanceof PathfinderMob pathfinderMob
                && (Object) this instanceof Enemy
                && !entityType.is(FleeIncenseGoal.INCENSE_REPEL_EXEMPT)) {
            this.goalSelector.addGoal(1, new FleeIncenseGoal(pathfinderMob));
        }
    }
}
