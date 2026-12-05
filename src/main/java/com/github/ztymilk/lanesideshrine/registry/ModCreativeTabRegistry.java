package com.github.ztymilk.lanesideshrine.registry;

import com.github.ztymilk.lanesideshrine.LanesideShrine;
import com.github.ztymilk.lanesideshrine.registry.item.soil_shrine.IncenseAshItemRegistry;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModCreativeTabRegistry {
    public static final CreativeModeTab LANESIDE_SHRINE_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            LanesideShrine.id("lanesideshrine"),
            FabricItemGroup
                    .builder()
                    .title(Component.translatable("itemGroup." + LanesideShrine.MOD_ID + ".lanesideshrine"))
                    .icon(() -> new ItemStack(IncenseAshItemRegistry.INCENSE_ASH))
                    .displayItems((parameters, output) -> ModRegistry.getModTabItems().forEach(output::accept))
                    .build());

    public static void initialize() {
    }
}
