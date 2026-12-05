package com.github.ztymilk.lanesideshrine.mixin;

import java.util.List;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 暴露原版 StructureTemplate 的 palettes 列表，供土地庙结构匹配直接读取导出后的 .nbt 模板。
 */
@Mixin(StructureTemplate.class)
public interface StructureTemplateAccessor {
    @Accessor("palettes")
    List<StructureTemplate.Palette> lanesideshrine$getPalettes();
}
