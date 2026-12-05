package com.github.ztymilk.lanesideshrine.registry.item.soil_shrine;

import com.github.ztymilk.lanesideshrine.item.IncenseAshBucketItem;
import com.github.ztymilk.lanesideshrine.registry.ModRegistry;

import net.minecraft.world.item.Item;

// 香灰桶(incense ash bucket)类item注册
public final class IncenseAshBucketItemRegistry {
    public static final Item INCENSE_ASH_BUCKET = ModRegistry.registerItem(
            "incense_ash_bucket",
            IncenseAshBucketItem::new,
            new Item.Properties().stacksTo(1));

    public static void initialize() {
    }
}
