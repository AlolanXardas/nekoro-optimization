package dev.xardas.nekorooptimization.mixin;

import java.util.Optional;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import dev.xardas.nekorooptimization.FurnaceRecipeCache;
import dev.xardas.nekorooptimization.OptimizationConfig;

/** Furnaces keep the recipe found for the current input until the input or the recipes change. */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin implements FurnaceRecipeCache {
    @Unique private ItemStack nekorooptimization$input = ItemStack.EMPTY;
    @Unique private Optional<?> nekorooptimization$recipe = Optional.empty();
    @Unique private RecipeManager nekorooptimization$manager;

    @Override
    public ItemStack nekorooptimization$lastInput() {
        return this.nekorooptimization$input;
    }

    @Override
    public Optional<?> nekorooptimization$lastRecipe() {
        return this.nekorooptimization$recipe;
    }

    @Override
    public RecipeManager nekorooptimization$lastManager() {
        return this.nekorooptimization$manager;
    }

    @Override
    public void nekorooptimization$remember(ItemStack input, Optional<?> recipe, RecipeManager manager) {
        this.nekorooptimization$input = input;
        this.nekorooptimization$recipe = recipe;
        this.nekorooptimization$manager = manager;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"))
    private static Optional nekorooptimization$cachedRecipe(RecipeManager.CachedCheck check, RecipeInput input, Level level,
            Operation<Optional> original, @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace) {
        if (!OptimizationConfig.get().furnaceRecipeCache) return original.call(check, input, level);
        FurnaceRecipeCache cache = (FurnaceRecipeCache) furnace;
        ItemStack stack = input.getItem(0);
        RecipeManager manager = level.getRecipeManager();
        if (cache.nekorooptimization$lastManager() == manager && ItemStack.isSameItemSameComponents(stack, cache.nekorooptimization$lastInput())) {
            return cache.nekorooptimization$lastRecipe();
        }
        Optional recipe = original.call(check, input, level);
        cache.nekorooptimization$remember(stack.copyWithCount(1), recipe, manager);
        return recipe;
    }
}
