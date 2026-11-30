package dev.xardas.nekorooptimization.mixin;

import java.util.List;
import java.util.stream.Collectors;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.xardas.nekorooptimization.NekoroOptimization;
import dev.xardas.nekorooptimization.OptimizationConfig;

/** A tag with missing entries loads without them, instead of being dropped completely. */
@Mixin(TagLoader.class)
public abstract class TagLoaderMixin {
    @WrapOperation(method = "build(Lnet/minecraft/tags/TagEntry$Lookup;Ljava/util/List;)Lcom/mojang/datafixers/util/Either;",
            at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z"))
    private boolean nekorooptimization$ignoreMissing(List<?> missing, Operation<Boolean> original) {
        if (original.call(missing)) return true;
        if (!OptimizationConfig.get().skipMissingTagEntries) return false;
        NekoroOptimization.LOGGER.warn("Skipped missing tag entries: {}",
                missing.stream().map(Object::toString).collect(Collectors.joining(", ")));
        return true;
    }
}
