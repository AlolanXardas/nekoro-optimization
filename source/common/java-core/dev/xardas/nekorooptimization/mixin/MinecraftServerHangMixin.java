package dev.xardas.nekorooptimization.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorooptimization.HangWatch;

/** hang_watch: a heartbeat per server tick (the call in the loop, so it also counts on a paused singleplayer world). */
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerHangMixin {
    @Inject(method = "runServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;tickServer(Ljava/util/function/BooleanSupplier;)V"), require = 0)
    private void nekorooptimization$beat(CallbackInfo ci) {
        HangWatch.beat("Server thread");
    }

    /** Fully stopped and saved: stop watching (a hang while saving is still caught, this runs only after it). */
    @Inject(method = "stopServer", at = @At("RETURN"), require = 0)
    private void nekorooptimization$stopped(CallbackInfo ci) {
        HangWatch.stop("Server thread");
    }
}
