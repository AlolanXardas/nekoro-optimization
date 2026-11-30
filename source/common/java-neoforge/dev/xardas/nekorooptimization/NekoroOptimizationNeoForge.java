package dev.xardas.nekorooptimization;

import net.neoforged.fml.common.Mod;

/** NeoForge entry point. */
@Mod(NekoroOptimization.MOD_ID)
public final class NekoroOptimizationNeoForge {
    public NekoroOptimizationNeoForge() {
        NekoroOptimization.init();
    }
}
