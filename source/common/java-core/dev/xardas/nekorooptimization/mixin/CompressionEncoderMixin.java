package dev.xardas.nekorooptimization.mixin;

import net.minecraft.network.CompressionEncoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import dev.xardas.nekorooptimization.OptimizationConfig;

/** Raises the 8 MB limit of a sent packet to max_packet_mb. */
@Mixin(CompressionEncoder.class)
public abstract class CompressionEncoderMixin {
    @ModifyConstant(method = "encode(Lio/netty/channel/ChannelHandlerContext;Lio/netty/buffer/ByteBuf;Lio/netty/buffer/ByteBuf;)V",
            constant = @Constant(intValue = 8388608), require = 0)
    private int nekorooptimization$maxPacket(int vanilla) {
        return Math.max(vanilla, OptimizationConfig.get().maxPacketBytes);
    }
}
