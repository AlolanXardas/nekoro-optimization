package dev.xardas.nekorooptimization.mixin;

import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Listing a folder pack with an empty path finds nothing anyway, but logs "Invalid path ''" as an error.
 * CIT Resewn does this for every pack on each resource reload (hundreds of errors); this returns the same empty
 * result without the error.
 */
@Mixin(PathPackResources.class)
public abstract class PathPackResourcesMixin {
    @Inject(method = "listResources", at = @At("HEAD"), cancellable = true)
    private void nekorooptimization$emptyPath(PackType type, String namespace, String path, PackResources.ResourceOutput output,
            CallbackInfo ci) {
        if (path.isEmpty()) ci.cancel();
    }
}
