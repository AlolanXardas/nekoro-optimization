package dev.xardas.nekorooptimization.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorooptimization.OptimizationConfig;

/** Mobs that picked up an item can still despawn, and drop that item when they do. */
@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity {
    @Shadow protected abstract float getEquipmentDropChance(EquipmentSlot slot);

    protected MobMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @WrapOperation(method = "setItemSlotAndDropWhenKilled",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/Mob;persistenceRequired:Z", opcode = Opcodes.PUTFIELD))
    private void nekorooptimization$keepDespawning(Mob mob, boolean value, Operation<Void> original) {
        if (!OptimizationConfig.get().despawnWithItems) original.call(mob, value);
    }

    @Inject(method = "checkDespawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;discard()V"))
    private void nekorooptimization$dropPickedUpItems(CallbackInfo ci) {
        if (!OptimizationConfig.get().despawnWithItems) return;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = this.getItemBySlot(slot);
            // a drop chance above 1 marks items the mob picked up (vanilla setGuaranteedDrop)
            if (stack.isEmpty() || this.getEquipmentDropChance(slot) <= 1.0F) continue;
            if (EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) continue;
            this.spawnAtLocation(stack);
            this.setItemSlot(slot, ItemStack.EMPTY);
        }
    }
}
