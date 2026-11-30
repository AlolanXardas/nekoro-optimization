package dev.xardas.nekorooptimization.fabric;

import net.fabricmc.api.ModInitializer;

import dev.xardas.nekorooptimization.NekoroOptimization;

/** Fabric entry point. */
public final class NekoroOptimizationFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        NekoroOptimization.init();
    }
}
