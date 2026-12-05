package com.github.ztymilk.lanesideshrine.mixin;

import java.util.List;

import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 暴露 StructurePiecesBuilder 内部构件列表，供村庄生成时追加且校验不重叠的土地庙结构。
 */
@Mixin(StructurePiecesBuilder.class)
public interface StructurePiecesBuilderAccessor {
    @Accessor("pieces")
    List<StructurePiece> lanesideshrine$getPieces();
}
