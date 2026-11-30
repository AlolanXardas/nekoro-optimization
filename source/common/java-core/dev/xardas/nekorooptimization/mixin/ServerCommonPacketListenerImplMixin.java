package dev.xardas.nekorooptimization.mixin;

import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import dev.xardas.nekorooptimization.OptimizationConfig;

/** A player is kicked for "Timed out" after keep_alive_timeout_seconds without an answer (vanilla 15). */
@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerImplMixin {
    @ModifyConstant(method = "checkIfClosed", constant = @Constant(longValue = 15000L), require = 0)
    private long nekorooptimization$keepAliveTimeout(long vanilla) {
        return Math.max(vanilla, OptimizationConfig.get().keepAliveTimeoutMs);
    }
}
