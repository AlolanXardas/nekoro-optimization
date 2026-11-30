package dev.xardas.nekorooptimization;

import java.util.Optional;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;

/** Added to furnaces by AbstractFurnaceBlockEntityMixin: the last input and the recipe found for it. */
public interface FurnaceRecipeCache {
    ItemStack nekorooptimization$lastInput();

    Optional<?> nekorooptimization$lastRecipe();

    RecipeManager nekorooptimization$lastManager();

    void nekorooptimization$remember(ItemStack input, Optional<?> recipe, RecipeManager manager);
}
