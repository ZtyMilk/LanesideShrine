package com.github.ztymilk.lanesideshrine;

import com.github.ztymilk.lanesideshrine.block.cauldron.IncenseAshCauldronInteractions;
import com.github.ztymilk.lanesideshrine.block.shrine.IncenseSourceTracker;
import com.github.ztymilk.lanesideshrine.block.shrine.SoilDeityStatueTracker;
import com.github.ztymilk.lanesideshrine.registry.ModCreativeTabRegistry;
import com.github.ztymilk.lanesideshrine.registry.block.ModBlockRegistry;
import com.github.ztymilk.lanesideshrine.registry.block_entity.ModBlockEntityRegistry;
import com.github.ztymilk.lanesideshrine.registry.item.ModItemRegistry;
import com.github.ztymilk.lanesideshrine.registry.particle.ModParticleRegistry;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LanesideShrine implements ModInitializer {
    public static final String MOD_ID = "lanesideshrine";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModBlockRegistry.initialize();
        ModBlockEntityRegistry.initialize();
        ModItemRegistry.initialize();
        ModParticleRegistry.initialize();
        ModCreativeTabRegistry.initialize();
        SoilDeityStatueTracker.initialize();
        IncenseSourceTracker.initialize();
        IncenseAshCauldronInteractions.initialize();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
