package dev.xardas.nekorooptimization.mixin;

import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * A packet can claim a list or map of any size; without a cap the game reserves memory for all of it before reading.
 * NeoForge already caps lists; this caps both on every loader.
 */
@Mixin(FriendlyByteBuf.class)
public abstract class FriendlyByteBufMixin {
    @Unique private static final int NEKOROOPTIMIZATION$MAX_INITIAL_SIZE = 65536;

    @ModifyArg(method = {"readCollection", "readMap(Ljava/util/function/IntFunction;Lnet/minecraft/network/codec/StreamDecoder;Lnet/minecraft/network/codec/StreamDecoder;)Ljava/util/Map;"},
            at = @At(value = "INVOKE", target = "Ljava/util/function/IntFunction;apply(I)Ljava/lang/Object;"), require = 0)
    private int nekorooptimization$capInitialSize(int size) {
        return Math.min(size, NEKOROOPTIMIZATION$MAX_INITIAL_SIZE);
    }
}
