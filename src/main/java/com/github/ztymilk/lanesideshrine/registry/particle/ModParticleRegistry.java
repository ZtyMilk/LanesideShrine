package com.github.ztymilk.lanesideshrine.registry.particle;

import com.github.ztymilk.lanesideshrine.LanesideShrine;
import com.github.ztymilk.lanesideshrine.registry.ModRegistry;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

// 粒子效果注册总入口
public final class ModParticleRegistry {
    public static final SimpleParticleType SOIL_SHRINE_AURA = ModRegistry.registerParticle(
            "soil_shrine_aura",
            FabricParticleTypes.simple());

    public static void initialize() {
        LanesideShrine.LOGGER.info(
                "Registered particles for {}",
                LanesideShrine.MOD_ID);
    }
}
