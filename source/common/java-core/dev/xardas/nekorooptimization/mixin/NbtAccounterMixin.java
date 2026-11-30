package dev.xardas.nekorooptimization.mixin;

import net.minecraft.nbt.NbtAccounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import dev.xardas.nekorooptimization.OptimizationConfig;

/** The game reads NBT from the network with a 2 MB limit; this raises it to max_nbt_mb. */
@Mixin(NbtAccounter.class)
public abstract class NbtAccounterMixin {
    @Unique private static final long NEKOROOPTIMIZATION$VANILLA_NETWORK_QUOTA = 2097152L;

    @ModifyVariable(method = "create", at = @At("HEAD"), argsOnly = true, require = 0)
    private static long nekorooptimization$raiseQuota(long quota) {
        return quota == NEKOROOPTIMIZATION$VANILLA_NETWORK_QUOTA ? Math.max(quota, OptimizationConfig.get().maxNbtBytes) : quota;
    }
}
