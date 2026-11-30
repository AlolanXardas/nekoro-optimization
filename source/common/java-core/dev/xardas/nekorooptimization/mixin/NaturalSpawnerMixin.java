package dev.xardas.nekorooptimization.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorooptimization.FarTicking;
import dev.xardas.nekorooptimization.OptimizationConfig;

/** Natural spawning only near players. */
@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
    @Inject(method = "spawnCategoryForPosition(Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/NaturalSpawner$SpawnPredicate;Lnet/minecraft/world/level/NaturalSpawner$AfterSpawnCallback;)V",
            at = @At("HEAD"), cancellable = true)
    private static void nekorooptimization$onlyNearPlayers(MobCategory category, ServerLevel level, ChunkAccess chunk, BlockPos pos,
            NaturalSpawner.SpawnPredicate predicate, NaturalSpawner.AfterSpawnCallback callback, CallbackInfo ci) {
        OptimizationConfig config = OptimizationConfig.get();
        if (!config.nearSpawning) return;
        if (!FarTicking.nearPlayer(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, config.spawnHorizontal, config.spawnVertical)) {
            ci.cancel();
        }
    }
}
