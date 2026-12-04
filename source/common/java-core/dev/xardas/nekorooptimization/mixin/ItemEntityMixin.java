package dev.xardas.nekorooptimization.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.xardas.nekorooptimization.OptimizationConfig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;

/**
 * merge_items (user, 2026-12-03, instead of Get It Together): dropped items join stacks of the same item from much
 * further away than vanilla's half block (default 16 blocks every way), so mining does not litter the ground. With
 * move_to_newest the joined stack goes where the newer item fell (next to the player who keeps mining). Fewer item
 * entities, less to tick and send. WrapOperation and require = 0, so other item merge mods next to it do not crash.
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @WrapOperation(method = "mergeWithNeighbours", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"))
    private AABB nekorooptimization$mergeArea(AABB box, double x, double y, double z, Operation<AABB> original) {
        OptimizationConfig config = OptimizationConfig.get();
        if (!config.mergeItems) return original.call(box, x, y, z);
        return original.call(box, Math.max(x, config.mergeHorizontal), Math.max(y, config.mergeVertical),
                Math.max(z, config.mergeHorizontal));
    }

    @Inject(method = "tryToMerge", require = 0, at = @At("TAIL"))
    private void nekorooptimization$moveToNewest(ItemEntity other, CallbackInfo ci) {
        OptimizationConfig config = OptimizationConfig.get();
        if (!config.mergeItems || !config.mergeMoveToNewest) return;
        ItemEntity self = (ItemEntity) (Object) this;
        // only when one of them was used up: the one left takes the place of the younger one
        ItemEntity kept = self.isRemoved() ? other : other.isRemoved() ? self : null;
        ItemEntity gone = kept == self ? other : self;
        if (kept == null || kept.isRemoved() || gone.tickCount >= kept.tickCount) return;
        kept.setPos(gone.getX(), gone.getY(), gone.getZ());
        kept.setDeltaMovement(gone.getDeltaMovement());
    }
}
