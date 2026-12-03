package dev.xardas.nekorooptimization;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.level.ChunkPos;

/** Distance checks for far mobs, spawning and fluids. */
public final class FarTicking {
    private static final Map<EntityType<?>, Boolean> ALWAYS_TICK = new ConcurrentHashMap<>();

    private FarTicking() { }

    static void clearCache() {
        ALWAYS_TICK.clear();
    }

    /** True when some player is within the given horizontal (square) and vertical distance of the point. */
    public static boolean nearPlayer(ServerLevel level, double x, double y, double z, int horizontal, int vertical) {
        for (ServerPlayer player : level.players()) {
            if (Math.abs(player.getX() - x) <= horizontal && Math.abs(player.getZ() - z) <= horizontal
                    && Math.abs(player.getY() - y) <= vertical) {
                return true;
            }
        }
        return false;
    }

    public static boolean forceLoaded(ServerLevel level, BlockPos pos) {
        return level.getForcedChunks().contains(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
    }

    /** Whether this entity should skip its tick because no player is near. */
    public static boolean skipTick(ServerLevel level, Entity entity) {
        OptimizationConfig config = OptimizationConfig.get();
        if (!config.farMobs || !(entity instanceof Mob mob)) return false;
        if (mob.isPassenger() || mob.isVehicle() || mob.isLeashed() || mob.hurtTime > 0 || mob.isDeadOrDying()) return false;
        if (mob instanceof OwnableEntity owned && owned.getOwnerUUID() != null) return false;
        // falling mobs land first (mob farm drops, Pokemon sent out from high up), then they may wait
        if (mob.fallDistance > 0 || mob.getDeltaMovement().y < -0.1) return false;
        if (nearPlayer(level, mob.getX(), mob.getY(), mob.getZ(), config.farMobsHorizontal, config.farMobsVertical)) return false;
        if (config.tickInForcedChunks && forceLoaded(level, mob.blockPosition())) return false;
        return !ALWAYS_TICK.computeIfAbsent(mob.getType(), type -> listed(type, config));
    }

    private static boolean listed(EntityType<?> type, OptimizationConfig config) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        for (String entry : config.alwaysTick) {
            if (entry.endsWith(":*") ? id.getNamespace().equals(entry.substring(0, entry.length() - 2))
                    : id.toString().equals(entry)) {
                return true;
            }
        }
        return false;
    }
}
