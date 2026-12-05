package com.github.ztymilk.lanesideshrine.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import com.github.ztymilk.lanesideshrine.LanesideShrine;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

//统一的注册方法（各包含一个底层注册/一个快捷注册，都可以用的）
public final class ModRegistry {
    // block 注册方法
    public static <T extends Block> T registerBlock(ResourceKey<Block> key, T block) {
        registerBlockOnly(key, block);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
        registerItem(itemKey, new BlockItem(block, new Item.Properties().setId(itemKey)));
        return block;
    }

    public static <T extends Block> T registerBlock(
            String name,
            Function<BlockBehaviour.Properties, T> factory,
            BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, LanesideShrine.id(name));
        return registerBlock(key, factory.apply(properties.setId(key)));
    }

    public static <T extends Block> T registerBlockWithoutItem(
            String name,
            Function<BlockBehaviour.Properties, T> factory,
            BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, LanesideShrine.id(name));
        return registerBlockOnly(key, factory.apply(properties.setId(key)));
    }

    private static <T extends Block> T registerBlockOnly(ResourceKey<Block> key, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }

    // block entity 注册方法
    public static <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(
            String name,
            FabricBlockEntityTypeBuilder.Factory<T> factory,
            Block... blocks) {
        return Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                LanesideShrine.id(name),
                FabricBlockEntityTypeBuilder.create(factory, blocks).build());
    }

    // particle 注册方法
    public static <T extends ParticleType<?>> T registerParticle(String name, T particleType) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, LanesideShrine.id(name), particleType);
    }

    // item 注册方法
    private static final List<ItemLike> MOD_TAB_ITEMS = new ArrayList<>();

    public static List<ItemLike> getModTabItems() {
        return Collections.unmodifiableList(MOD_TAB_ITEMS);
    }

    public static <T extends Item> T registerItem(ResourceKey<Item> key, T item) {
        T registered = Registry.register(BuiltInRegistries.ITEM, key, item);
        MOD_TAB_ITEMS.add(registered);
        return registered;
    }

    public static <T extends Item> T registerItem(
            String name,
            Function<Item.Properties, T> factory,
            Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, LanesideShrine.id(name));
        return registerItem(key, factory.apply(properties.setId(key)));
    }
}
