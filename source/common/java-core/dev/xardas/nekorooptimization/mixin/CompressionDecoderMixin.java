package dev.xardas.nekorooptimization.mixin;

import net.minecraft.network.CompressionDecoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import dev.xardas.nekorooptimization.OptimizationConfig;

/** Raises the 8 MB limit of a received packet to max_packet_mb. */
@Mixin(CompressionDecoder.class)
public abstract class CompressionDecoderMixin {
    @ModifyConstant(method = "decode", constant = @Constant(intValue = 8388608), require = 0)
    private int nekorooptimization$maxPacket(int vanilla) {
        return Math.max(vanilla, OptimizationConfig.get().maxPacketBytes);
    }
}
