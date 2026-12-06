package dev.xardas.nekorooptimization.mixin.client;

import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorooptimization.HangWatch;

/**
 * hang_watch: the Create World screen loads every data pack on the game window's thread before it opens (pack 37
 * wrote a false hang report there on 2026-12-06). The watch resumes with the next frame.
 */
@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldScreenHangMixin {
    @Inject(method = "openFresh", at = @At("HEAD"), require = 0)
    private static void nekorooptimization$pauseWatch(CallbackInfo ci) {
        HangWatch.stop("Render thread");
    }
}
