package dev.xardas.nekorooptimization.mixin.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.xardas.nekorooptimization.WorldBottom;

/** World bottom culling when Sodium draws the chunks. Skipped when Sodium is not installed. */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache")
public abstract class SodiumOcclusionMixin {
    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void nekorooptimization$hideWorldBottom(BlockState state, BlockGetter level, BlockPos pos, Direction side,
            CallbackInfoReturnable<Boolean> cir) {
        if (WorldBottom.hideFace(pos, side)) cir.setReturnValue(false);
    }
}
