package dev.xardas.nekorooptimization.mixin;

import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import dev.xardas.nekorooptimization.OptimizationConfig;

/** Logging in may take login_timeout_seconds (vanilla 30), which big packs sometimes need. */
@Mixin(ServerLoginPacketListenerImpl.class)
public abstract class ServerLoginPacketListenerImplMixin {
    @ModifyConstant(method = "tick", constant = @Constant(intValue = 600), require = 0)
    private int nekorooptimization$loginTimeout(int vanilla) {
        return Math.max(vanilla, OptimizationConfig.get().loginTimeoutTicks);
    }
}
