package dev.xardas.nekorooptimization.mixin.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.xardas.nekorooptimization.WorldBottom;

/** World bottom culling for the vanilla renderer (Sodium has its own, see SodiumOcclusionMixin). */
@Mixin(Block.class)
public abstract class BlockMixin {
    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private static void nekorooptimization$hideWorldBottom(BlockState state, BlockGetter level, BlockPos pos, Direction side,
            BlockPos neighbor, CallbackInfoReturnable<Boolean> cir) {
        if (WorldBottom.hideFace(pos, side)) cir.setReturnValue(false);
    }
}
