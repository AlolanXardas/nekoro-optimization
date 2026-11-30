package dev.xardas.nekorooptimization.mixin;

import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import dev.xardas.nekorooptimization.OptimizationConfig;

/** Raises the 2 MB limit of one chunk's data to max_chunk_packet_mb (chunks full of modded blocks can exceed it). */
@Mixin(ClientboundLevelChunkPacketData.class)
public abstract class ClientboundLevelChunkPacketDataMixin {
    @ModifyConstant(method = "<init>(Lnet/minecraft/network/RegistryFriendlyByteBuf;II)V", constant = @Constant(intValue = 2097152), require = 0)
    private int nekorooptimization$maxChunk(int vanilla) {
        return Math.max(vanilla, OptimizationConfig.get().maxChunkPacketBytes);
    }
}
