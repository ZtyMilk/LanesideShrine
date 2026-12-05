package com.github.ztymilk.lanesideshrine.registry.item.soil_shrine;

import com.github.ztymilk.lanesideshrine.item.WoodPowderItem;
import com.github.ztymilk.lanesideshrine.registry.ModRegistry;

import net.minecraft.world.item.Item;

// 木粉(wood powder)类item注册
public final class WoodPowderItemRegistry {
    public static final Item WOOD_POWDER = ModRegistry.registerItem(
            "wood_powder",
            WoodPowderItem::new,
            new Item.Properties());

    public static void initialize() {
    }
}
