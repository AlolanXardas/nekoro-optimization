package dev.xardas.nekorooptimization;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/** Shared names and start-up; the entry points are NekoroOptimizationNeoForge and NekoroOptimizationFabric. */
public final class NekoroOptimization {
    public static final String MOD_ID = "nekorooptimization";
    public static final Logger LOGGER = LogUtils.getLogger();

    private NekoroOptimization() { }

    /** Called by both loaders when the mod is constructed. */
    public static void init() {
        OptimizationConfig.load();
        LogFilter.install();
    }
}
