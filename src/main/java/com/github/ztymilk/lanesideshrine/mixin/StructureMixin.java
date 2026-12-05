package com.github.ztymilk.lanesideshrine.mixin;

import java.util.function.Predicate;

import com.github.ztymilk.lanesideshrine.worldgen.VillageShrineInjector;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 拦截原版村庄结构生成结果，确保每座村庄都必定生成刚好一座土地庙。
 */
@Mixin(Structure.class)
public class StructureMixin {
    @ModifyVariable(
            method = "generate",
            at = @At(value = "STORE", ordinal = 0),
            ordinal = 0)
    private StructurePiecesBuilder lanesideshrine$appendVillageShrine(
            StructurePiecesBuilder builder,
            Holder<Structure> structure,
            ResourceKey<Level> dimension,
            RegistryAccess registryAccess,
            ChunkGenerator chunkGenerator,
            BiomeSource biomeSource,
            RandomState randomState,
            StructureTemplateManager structureTemplateManager,
            long seed,
            ChunkPos chunkPos,
            int references,
            LevelHeightAccessor heightAccessor,
            Predicate<Holder<Biome>> validBiome) {
        VillageShrineInjector.tryAddVillageShrine(
                structure,
                builder,
                chunkGenerator,
                randomState,
                structureTemplateManager,
                seed,
                chunkPos,
                heightAccessor);
        return builder;
    }
}
