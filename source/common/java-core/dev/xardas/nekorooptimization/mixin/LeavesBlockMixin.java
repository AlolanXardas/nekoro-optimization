package dev.xardas.nekorooptimization.mixin;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorooptimization.OptimizationConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * fast_leaf_decay (user, 2026-12-05, instead of mods like FastLeafDecay or Leaves Be Gone): vanilla leaves check their
 * distance to a log in a scheduled tick when a neighbor changes. When that tick leaves them cut off, they are checked
 * once more a few ticks later and then fall at once, which again makes their neighbors check. Without it they wait
 * for random ticks, which takes minutes. Dynamic Trees leaves (their classes extend LeavesBlock) are skipped.
 * Leaves placed by players are persistent and never decay. To collect leaves for building, a player within 24 blocks
 * holding shears or a Silk Touch tool keeps them the vanilla way (they decay slowly as before).
 */
@Mixin(LeavesBlock.class)
public abstract class LeavesBlockMixin {
    private static final Map<Class<?>, Boolean> DYNAMIC = new ConcurrentHashMap<>();

    @Inject(method = "tick", require = 0, at = @At("TAIL"))
    private void nekorooptimization$fastDecay(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!OptimizationConfig.get().fastLeafDecay) return;
        BlockState now = level.getBlockState(pos);
        Block block = now.getBlock();
        if (block != (Object) this || !cutOff(now) || DYNAMIC.computeIfAbsent(block.getClass(), LeavesBlockMixin::dynamic)
                || collector(level, pos)) return;
        if (cutOff(state)) {
            // the second check: still without a log nearby
            Block.dropResources(now, level, pos);
            level.removeBlock(pos, false);
        } else {
            level.scheduleTick(pos, block, 2 + random.nextInt(10));
        }
    }

    /** A player nearby who can take leaves as blocks: shears or a Silk Touch tool in a hand. */
    private static boolean collector(ServerLevel level, BlockPos pos) {
        Holder<Enchantment> silk = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.SILK_TOUCH).orElse(null);
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 24 * 24) continue;
            for (ItemStack stack : new ItemStack[] {player.getMainHandItem(), player.getOffhandItem()}) {
                if (stack.getItem() instanceof ShearsItem) return true;
                if (silk != null && EnchantmentHelper.getItemEnchantmentLevel(silk, stack) > 0) return true;
            }
        }
        return false;
    }

    private static boolean cutOff(BlockState state) {
        return state.hasProperty(LeavesBlock.PERSISTENT) && state.hasProperty(LeavesBlock.DISTANCE)
                && !state.getValue(LeavesBlock.PERSISTENT) && state.getValue(LeavesBlock.DISTANCE) >= LeavesBlock.DECAY_DISTANCE;
    }

    private static boolean dynamic(Class<?> type) {
        for (Class<?> c = type; c != null && c != LeavesBlock.class; c = c.getSuperclass()) {
            if (c.getName().contains("dynamictrees") || c.getSimpleName().contains("Dynamic")) return true;
        }
        return false;
    }
}
