package com.github.ztymilk.lanesideshrine.entity.ai;

import java.util.EnumSet;

import com.github.ztymilk.lanesideshrine.LanesideShrine;
import com.github.ztymilk.lanesideshrine.block.shrine.IncenseSourceTracker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/**
 * 镇宅辟邪 AI：敌对怪物在靠近燃烧中的香（半径 8 格内）时会主动远离逃避；未点燃或燃尽后失效。
 */
public class FleeIncenseGoal extends Goal {
    public static final TagKey<EntityType<?>> INCENSE_REPEL_EXEMPT =
            TagKey.create(Registries.ENTITY_TYPE, LanesideShrine.id("incense_repel_exempt"));

    private static final int FLEE_CONTINUE_MARGIN = 4;
    private static final double FLEE_SPEED_MODIFIER = 1.25;

    private final PathfinderMob mob;
    private final PathNavigation pathNav;
    private Path fleePath;
    private BlockPos repelOrigin;

    public FleeIncenseGoal(PathfinderMob mob) {
        this.mob = mob;
        this.pathNav = mob.getNavigation();
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        BlockPos incensePos = IncenseSourceTracker.findRepellingSource(
                this.mob.level(), this.mob.blockPosition(), 0);
        if (incensePos == null) {
            return false;
        }
        Vec3 incenseCenter = Vec3.atBottomCenterOf(incensePos);
        Vec3 awayPos = DefaultRandomPos.getPosAway(this.mob, 12, 7, incenseCenter);
        if (awayPos == null || awayPos.distanceToSqr(incenseCenter) <= this.mob.distanceToSqr(incenseCenter)) {
            return false;
        }
        this.fleePath = this.pathNav.createPath(awayPos.x, awayPos.y, awayPos.z, 0);
        if (this.fleePath == null) {
            return false;
        }
        this.repelOrigin = incensePos;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.pathNav.isDone() || this.repelOrigin == null) {
            return false;
        }
        return IncenseSourceTracker.findRepellingSource(
                this.mob.level(), this.mob.blockPosition(), FLEE_CONTINUE_MARGIN) != null;
    }

    @Override
    public void start() {
        this.mob.setTarget(null);
        this.pathNav.moveTo(this.fleePath, FLEE_SPEED_MODIFIER);
    }

    @Override
    public void tick() {
        if (this.mob.getTarget() != null) {
            this.mob.setTarget(null);
        }
        this.pathNav.setSpeedModifier(FLEE_SPEED_MODIFIER);
    }

    @Override
    public void stop() {
        this.fleePath = null;
        this.repelOrigin = null;
    }
}
