package com.github.ztymilk.lanesideshrine.worldgen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.github.ztymilk.lanesideshrine.LanesideShrine;
import com.github.ztymilk.lanesideshrine.block.shrine.SoilShrineMatcher;
import com.github.ztymilk.lanesideshrine.mixin.StructurePiecesBuilderAccessor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * 为每一个生成中的村庄保证附加刚好一座路边土地庙（优先贴近村庄道路外侧并朝向道路）。
 */
public final class VillageShrineInjector {
    private static final int SHRINE_SIZE = 6;
    private static final ResourceKey<Structure> WILD_SOIL_SHRINE_KEY =
            ResourceKey.create(Registries.STRUCTURE, LanesideShrine.id("soil_shrine"));

    private VillageShrineInjector() {
    }

    public static void tryAddVillageShrine(
            Holder<Structure> structure,
            StructurePiecesBuilder builder,
            ChunkGenerator chunkGenerator,
            RandomState randomState,
            StructureTemplateManager templateManager,
            long seed,
            ChunkPos chunkPos,
            LevelHeightAccessor heightAccessor) {
        if (builder.isEmpty()) {
            return;
        }
        if (structure.is(WILD_SOIL_SHRINE_KEY)) {
            validateWildShrineTerrain(builder, chunkGenerator, randomState, heightAccessor);
            return;
        }
        if (!structure.is(StructureTags.VILLAGE)) {
            return;
        }

        List<StructurePiece> pieces = ((StructurePiecesBuilderAccessor) builder).lanesideshrine$getPieces();
        if (containsSoilShrine(pieces)) {
            return;
        }

        StructurePoolElement element = StructurePoolElement
                .single(SoilShrineMatcher.STANDARD_SHRINE_ID.toString())
                .apply(StructureTemplatePool.Projection.RIGID);

        RandomSource random = RandomSource.create(seed ^ (chunkPos.toLong() * 341873128712L));
        PlacementCandidate candidate = findBestRoadsideCandidate(
                pieces, builder, element, chunkGenerator, randomState, templateManager, heightAccessor, random);
        if (candidate == null) {
            candidate = findPerimeterCandidate(
                    pieces.getFirst().getBoundingBox(),
                    builder,
                    element,
                    chunkGenerator,
                    randomState,
                    templateManager,
                    heightAccessor,
                    random);
        }
        if (candidate == null) {
            return;
        }

        BoundingBox finalBox = element.getBoundingBox(templateManager, candidate.placePos(), candidate.rotation());
        builder.addPiece(new PoolElementStructurePiece(
                templateManager,
                element,
                candidate.placePos(),
                0,
                candidate.rotation(),
                finalBox,
                LiquidSettings.IGNORE_WATERLOGGING));
    }

    private static void validateWildShrineTerrain(
            StructurePiecesBuilder builder,
            ChunkGenerator chunkGenerator,
            RandomState randomState,
            LevelHeightAccessor heightAccessor) {
        BoundingBox box = builder.getBoundingBox();
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int x : new int[]{box.minX() + 1, box.maxX() - 1}) {
            for (int z : new int[]{box.minZ() + 1, box.maxZ() - 1}) {
                int y = chunkGenerator.getFirstFreeHeight(
                        x, z, Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, randomState);
                minY = Math.min(minY, y);
                maxY = Math.max(maxY, y);
            }
        }
        if (minY <= chunkGenerator.getSeaLevel() || (maxY - minY) > 3) {
            builder.clear();
        }
    }

    private static boolean containsSoilShrine(List<StructurePiece> pieces) {
        for (StructurePiece piece : pieces) {
            if (piece instanceof PoolElementStructurePiece poolPiece
                    && poolPiece.getElement() instanceof SinglePoolElement single
                    && SoilShrineMatcher.STANDARD_SHRINE_ID.equals(single.getTemplateLocation())) {
                return true;
            }
        }
        return false;
    }

    private static PlacementCandidate findBestRoadsideCandidate(
            List<StructurePiece> pieces,
            StructurePiecesBuilder builder,
            StructurePoolElement element,
            ChunkGenerator chunkGenerator,
            RandomState randomState,
            StructureTemplateManager templateManager,
            LevelHeightAccessor heightAccessor,
            RandomSource random) {
        List<StructurePiece> streets = new ArrayList<>();
        for (StructurePiece piece : pieces) {
            if (piece instanceof PoolElementStructurePiece poolPiece
                    && poolPiece.getElement().toString().contains("streets")) {
                streets.add(piece);
            }
        }
        if (streets.isEmpty()) {
            return null;
        }
        Collections.shuffle(streets, new java.util.Random(random.nextLong()));

        Direction[] sides = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        for (StructurePiece street : streets) {
            BoundingBox streetBox = street.getBoundingBox();
            int midX = (streetBox.minX() + streetBox.maxX()) / 2 - SHRINE_SIZE / 2;
            int midZ = (streetBox.minZ() + streetBox.maxZ()) / 2 - SHRINE_SIZE / 2;
            for (Direction side : sides) {
                int minX = switch (side) {
                    case WEST -> streetBox.minX() - SHRINE_SIZE - 1;
                    case EAST -> streetBox.maxX() + 2;
                    default -> midX;
                };
                int minZ = switch (side) {
                    case NORTH -> streetBox.minZ() - SHRINE_SIZE - 1;
                    case SOUTH -> streetBox.maxZ() + 2;
                    default -> midZ;
                };
                // 庙门朝向所紧邻的道路方向
                Rotation rotation = rotationForEntrance(side.getOpposite());
                PlacementCandidate candidate = tryEvaluateCandidate(
                        minX, minZ, rotation, 2, true,
                        builder, element, chunkGenerator, randomState, templateManager, heightAccessor);
                if (candidate != null) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static PlacementCandidate findPerimeterCandidate(
            BoundingBox centerBox,
            StructurePiecesBuilder builder,
            StructurePoolElement element,
            ChunkGenerator chunkGenerator,
            RandomState randomState,
            StructureTemplateManager templateManager,
            LevelHeightAccessor heightAccessor,
            RandomSource random) {
        int centerX = (centerBox.minX() + centerBox.maxX()) / 2;
        int centerZ = (centerBox.minZ() + centerBox.maxZ()) / 2;
        double baseAngle = random.nextDouble() * Math.PI * 2.0;

        // 先找平整干燥陆地
        for (int radius = 12; radius <= 48; radius += 4) {
            for (int step = 0; step < 16; step++) {
                double angle = baseAngle + (Math.PI * 2.0 * step) / 16.0;
                int minX = centerX + (int) Math.round(Math.cos(angle) * radius) - SHRINE_SIZE / 2;
                int minZ = centerZ + (int) Math.round(Math.sin(angle) * radius) - SHRINE_SIZE / 2;
                Direction towardCenter = approximateDirection(centerX - (minX + 3), centerZ - (minZ + 3));
                Rotation rotation = rotationForEntrance(towardCenter);
                PlacementCandidate candidate = tryEvaluateCandidate(
                        minX, minZ, rotation, 3, true,
                        builder, element, chunkGenerator, randomState, templateManager, heightAccessor);
                if (candidate != null) {
                    return candidate;
                }
            }
        }

        // 兜底：地形崎岖时放宽坡度限制但仍保证不重叠、可借助村庄 beard_thin 托底
        for (int radius = 12; radius <= 52; radius += 4) {
            for (int step = 0; step < 16; step++) {
                double angle = baseAngle + (Math.PI * 2.0 * step) / 16.0;
                int minX = centerX + (int) Math.round(Math.cos(angle) * radius) - SHRINE_SIZE / 2;
                int minZ = centerZ + (int) Math.round(Math.sin(angle) * radius) - SHRINE_SIZE / 2;
                Direction towardCenter = approximateDirection(centerX - (minX + 3), centerZ - (minZ + 3));
                Rotation rotation = rotationForEntrance(towardCenter);
                PlacementCandidate candidate = tryEvaluateCandidate(
                        minX, minZ, rotation, 99, false,
                        builder, element, chunkGenerator, randomState, templateManager, heightAccessor);
                if (candidate != null) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static PlacementCandidate tryEvaluateCandidate(
            int minX,
            int minZ,
            Rotation rotation,
            int maxSlope,
            boolean requireAboveSeaLevel,
            StructurePiecesBuilder builder,
            StructurePoolElement element,
            ChunkGenerator chunkGenerator,
            RandomState randomState,
            StructureTemplateManager templateManager,
            LevelHeightAccessor heightAccessor) {
        int[][] sampleOffsets = {{1, 1}, {4, 1}, {1, 4}, {4, 4}, {2, 2}};
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int[] offset : sampleOffsets) {
            int y = chunkGenerator.getFirstFreeHeight(
                    minX + offset[0],
                    minZ + offset[1],
                    Heightmap.Types.WORLD_SURFACE_WG,
                    heightAccessor,
                    randomState);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
        }
        if (maxY - minY > maxSlope) {
            return null;
        }
        if (requireAboveSeaLevel && minY <= chunkGenerator.getSeaLevel()) {
            return null;
        }

        int groundY = (minY + maxY + 1) / 2;
        BoundingBox rawBox = element.getBoundingBox(templateManager, BlockPos.ZERO, rotation);
        BlockPos placePos = new BlockPos(minX - rawBox.minX(), groundY, minZ - rawBox.minZ());
        BoundingBox actualBox = element.getBoundingBox(templateManager, placePos, rotation);
        BoundingBox paddedBox = new BoundingBox(
                actualBox.minX() - 1, actualBox.minY() - 1, actualBox.minZ() - 1,
                actualBox.maxX() + 1, actualBox.maxY() + 1, actualBox.maxZ() + 1);
        if (builder.findCollisionPiece(paddedBox) != null) {
            return null;
        }
        return new PlacementCandidate(placePos, rotation);
    }

    private static Rotation rotationForEntrance(Direction targetEntrance) {
        // soil_shrine.nbt 在 Rotation.NONE 下神龛口朝向 NORTH (-Z)
        return switch (targetEntrance) {
            case EAST -> Rotation.CLOCKWISE_90;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    private static Direction approximateDirection(int dx, int dz) {
        if (Math.abs(dx) >= Math.abs(dz)) {
            return dx >= 0 ? Direction.EAST : Direction.WEST;
        }
        return dz >= 0 ? Direction.SOUTH : Direction.NORTH;
    }

    private record PlacementCandidate(BlockPos placePos, Rotation rotation) {
    }
}
