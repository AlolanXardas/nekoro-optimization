package dev.xardas.nekorooptimization.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorooptimization.FarTicking;
import dev.xardas.nekorooptimization.OptimizationConfig;

/** Far mobs skip their tick; far fluids flow more slowly. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void nekorooptimization$skipFarMob(Entity entity, CallbackInfo ci) {
        if (FarTicking.skipTick((ServerLevel) (Object) this, entity)) ci.cancel();
    }

    @Inject(method = "tickFluid", at = @At("HEAD"), cancellable = true)
    private void nekorooptimization$delayFarFluid(BlockPos pos, Fluid fluid, CallbackInfo ci) {
        OptimizationConfig config = OptimizationConfig.get();
        if (!config.farFluids) return;
        ServerLevel level = (ServerLevel) (Object) this;
        if (level.random.nextDouble() >= config.fluidDelayChance) return;
        if (FarTicking.nearPlayer(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                config.fluidHorizontal, config.fluidVertical)) return;
        if (FarTicking.forceLoaded(level, pos)) return;
        level.scheduleTick(pos, fluid, fluid.getTickDelay(level));
        ci.cancel();
    }
}
