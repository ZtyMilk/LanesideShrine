package com.github.ztymilk.lanesideshrine.client;

import com.github.ztymilk.lanesideshrine.client.particle.SoilShrineAuraParticle;
import com.github.ztymilk.lanesideshrine.registry.particle.ModParticleRegistry;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;

/**
 * 客户端初始化入口：仅注册纯客户端粒子工厂，与公共服务端逻辑隔离。
 */
public class LanesideShrineClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ParticleFactoryRegistry.getInstance().register(
                ModParticleRegistry.SOIL_SHRINE_AURA,
                SoilShrineAuraParticle.Provider::new);
    }
}
