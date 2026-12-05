package com.github.ztymilk.lanesideshrine.block.shrine;

import java.util.List;
import java.util.Optional;

import com.github.ztymilk.lanesideshrine.LanesideShrine;
import com.github.ztymilk.lanesideshrine.mixin.StructureTemplateAccessor;
import com.github.ztymilk.lanesideshrine.registry.block.soil_shrine.SoilDeityStatueRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * 基于导出的 .nbt 结构模板匹配土地庙建筑。
 * 直接读取 data/lanesideshrine/structure/ 下的 soil_shrine.nbt 与 simple_soil_shrine.nbt。
 */
public final class SoilShrineMatcher {
    public static final Identifier STANDARD_SHRINE_ID = LanesideShrine.id("soil_shrine");
    public static final Identifier SIMPLE_SHRINE_ID = LanesideShrine.id("simple_soil_shrine");

    private SoilShrineMatcher() {
    }

    public static boolean isShrineActivated(ServerLevel level, BlockPos statuePos, Direction facing) {
        return matchesTemplate(level, statuePos, facing, STANDARD_SHRINE_ID, false, false)
                || matchesTemplate(level, statuePos, facing, SIMPLE_SHRINE_ID, true, true);
    }

    private static boolean matchesTemplate(
            ServerLevel level,
            BlockPos worldStatuePos,
            Direction worldFacing,
            Identifier templateId,
            boolean allowMirror,
            boolean materialFree) {
        Optional<StructureTemplate> optionalTemplate = level.getStructureManager().get(templateId);
        if (optionalTemplate.isEmpty()) {
            return false;
        }

        List<StructureTemplate.Palette> palettes = ((StructureTemplateAccessor) optionalTemplate.get())
                .lanesideshrine$getPalettes();
        if (palettes.isEmpty()) {
            return false;
        }

        List<StructureTemplate.StructureBlockInfo> blocks = palettes.getFirst().blocks();
        StructureTemplate.StructureBlockInfo anchor = findStatueAnchor(blocks);
        if (anchor == null) {
            return false;
        }

        BlockPos anchorPos = anchor.pos();
        Direction anchorFacing = anchor.state().getValue(HorizontalDirectionalBlock.FACING);

        if (matchesWithTransform(level, worldStatuePos, worldFacing, blocks, anchorPos, anchorFacing, Mirror.NONE, materialFree)) {
            return true;
        }
        return allowMirror && matchesWithTransform(
                level, worldStatuePos, worldFacing, blocks, anchorPos, anchorFacing, Mirror.LEFT_RIGHT, materialFree);
    }

    private static boolean matchesWithTransform(
            ServerLevel level,
            BlockPos worldStatuePos,
            Direction worldFacing,
            List<StructureTemplate.StructureBlockInfo> blocks,
            BlockPos anchorPos,
            Direction anchorFacing,
            Mirror mirror,
            boolean materialFree) {
        Rotation rotation = findRotation(mirror.mirror(anchorFacing), worldFacing);
        BlockPos transformedAnchor = StructureTemplate.transform(anchorPos, mirror, rotation, BlockPos.ZERO);
        BlockPos headroomTemplatePos = anchorPos.above();

        for (StructureTemplate.StructureBlockInfo info : blocks) {
            BlockPos transformedOffset = StructureTemplate
                    .transform(info.pos(), mirror, rotation, BlockPos.ZERO)
                    .subtract(transformedAnchor);
            BlockPos worldTarget = worldStatuePos.offset(transformedOffset);
            BlockState templateState = info.state();
            BlockState worldState = level.getBlockState(worldTarget);

            if (templateState.is(SoilDeityStatueRegistry.SOIL_DEITY_STATUE)) {
                if (!worldState.is(SoilDeityStatueRegistry.SOIL_DEITY_STATUE)) {
                    return false;
                }
            } else if (templateState.is(Blocks.RED_CANDLE)) {
                if (!worldState.is(Blocks.RED_CANDLE) || !worldState.getValue(CandleBlock.LIT)) {
                    return false;
                }
            } else if (templateState.isAir()) {
                if (info.pos().equals(headroomTemplatePos)
                        && worldState.isCollisionShapeFullBlock(level, worldTarget)) {
                    return false;
                }
            } else if (!matchesStructuralBlock(level, worldTarget, worldState, templateState, materialFree)) {
                return false;
            }
        }
        return true;
    }

    private static boolean matchesStructuralBlock(
            ServerLevel level,
            BlockPos worldPos,
            BlockState worldState,
            BlockState templateState,
            boolean materialFree) {
        boolean templateFullSolid = templateState.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        if (materialFree) {
            return templateFullSolid
                    ? worldState.isCollisionShapeFullBlock(level, worldPos)
                    : hasCollision(level, worldPos, worldState);
        }

        Block templateBlock = templateState.getBlock();
        Block worldBlock = worldState.getBlock();
        if (templateBlock instanceof SlabBlock) {
            return worldBlock instanceof SlabBlock;
        }
        if (templateBlock instanceof StairBlock) {
            return worldBlock instanceof StairBlock;
        }
        if (templateBlock instanceof FenceBlock) {
            return worldBlock instanceof FenceBlock;
        }
        if (templateBlock instanceof TrapDoorBlock) {
            return worldBlock instanceof TrapDoorBlock;
        }
        if (templateFullSolid) {
            return worldState.isCollisionShapeFullBlock(level, worldPos);
        }
        return worldState.is(templateBlock);
    }

    private static boolean hasCollision(ServerLevel level, BlockPos pos, BlockState state) {
        return !state.isAir() && state.getFluidState().isEmpty() && !state.getCollisionShape(level, pos).isEmpty();
    }

    private static StructureTemplate.StructureBlockInfo findStatueAnchor(
            List<StructureTemplate.StructureBlockInfo> blocks) {
        for (StructureTemplate.StructureBlockInfo info : blocks) {
            if (info.state().is(SoilDeityStatueRegistry.SOIL_DEITY_STATUE)) {
                return info;
            }
        }
        return null;
    }

    private static Rotation findRotation(Direction from, Direction to) {
        for (Rotation rotation : Rotation.values()) {
            if (rotation.rotate(from) == to) {
                return rotation;
            }
        }
        return Rotation.NONE;
    }
}
