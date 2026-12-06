package dev.xardas.nekorooptimization.mixin.client;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorooptimization.HangWatch;

/** hang_watch: a heartbeat per frame of the game window. */
@Mixin(Minecraft.class)
public abstract class MinecraftHangMixin {
    @Inject(method = "runTick", at = @At("HEAD"), require = 0)
    private void nekorooptimization$beat(CallbackInfo ci) {
        // the loading screen (game start, resource pack reload) does long work on this thread: not a hang
        if (((Minecraft) (Object) this).getOverlay() != null) HangWatch.stop("Render thread");
        else HangWatch.beat("Render thread");
    }
}
