package com.github.ztymilk.lanesideshrine.registry.item.soil_shrine;

import com.github.ztymilk.lanesideshrine.item.PollenItem;
import com.github.ztymilk.lanesideshrine.registry.ModRegistry;

import net.minecraft.world.item.Item;

// 花粉(pollen)类item注册
public final class PollenItemRegistry {
    public static final Item POLLEN = ModRegistry.registerItem(
            "pollen",
            PollenItem::new,
            new Item.Properties());

    public static void initialize() {
    }
}
