package dev.xardas.nekorooptimization.mixin.client;

import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.xardas.nekorooptimization.HangWatch;

/**
 * hang_watch: opening a single player world loads every data pack on the game window's thread (Cobblemon's spawn
 * data alone took over 10 s in pack 37, 2026-12-06), which is not a hang. The watch resumes with the next frame.
 */
@Mixin(WorldOpenFlows.class)
public abstract class WorldOpenFlowsHangMixin {
    @Inject(method = "loadWorldDataBlocking", at = @At("HEAD"), require = 0)
    private void nekorooptimization$pauseWatch(CallbackInfoReturnable<?> cir) {
        HangWatch.stop("Render thread");
    }
}
