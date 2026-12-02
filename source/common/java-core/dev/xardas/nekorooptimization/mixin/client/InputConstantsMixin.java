package dev.xardas.nekorooptimization.mixin.client;

import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.xardas.nekorooptimization.OptimizationConfig;

/**
 * A key binding with no key has the key code -1. Some mods pass it straight to InputConstants.isKeyDown (Create's
 * shift modifier, from item tooltips); GLFW reports an invalid key, and when that happens off the render thread
 * (the creative search builds tooltips in the background) the game crashes. Such a key is simply not pressed.
 */
@Mixin(InputConstants.class)
public abstract class InputConstantsMixin {
    @Inject(method = "isKeyDown(JI)Z", at = @At("HEAD"), cancellable = true)
    private static void nekorooptimization$unboundKey(long window, int key, CallbackInfoReturnable<Boolean> cir) {
        if (key < 0 && OptimizationConfig.get().safeKeyChecks) cir.setReturnValue(false);
    }
}
