package com.github.ztymilk.lanesideshrine.registry.item.soil_shrine;

import com.github.ztymilk.lanesideshrine.item.SoilIncenseAshItem;
import com.github.ztymilk.lanesideshrine.registry.ModRegistry;

import net.minecraft.world.item.Item;

// 香灰(incense ash)类item注册
public final class IncenseAshItemRegistry {
    public static final Item INCENSE_ASH = ModRegistry.registerItem(
            "incense_ash",
            SoilIncenseAshItem::new,
            new Item.Properties());

    public static void initialize() {
    }
}
