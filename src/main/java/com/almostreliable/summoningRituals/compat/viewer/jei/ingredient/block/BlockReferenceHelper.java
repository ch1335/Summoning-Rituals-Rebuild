package com.almostreliable.summoningRituals.compat.viewer.jei.ingredient.block;


import com.almostreliable.summoningRituals.compat.viewer.jei.AlmostJEI;
import com.almostreliable.summoningRituals.recipe.component.BlockReference;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class BlockReferenceHelper implements IIngredientHelper<BlockReference> {

    @Override
    public @NotNull IIngredientType<BlockReference> getIngredientType() {
        return AlmostJEI.BLOCK_REFERENCE;
    }

    @Override
    public @NotNull String getDisplayName(BlockReference blockReference) {
        var displayName = blockReference.getDisplayState().getBlock().getName();
        return displayName.getString();
    }

    @SuppressWarnings("removal")
    @Override
    public @NotNull String getUniqueId(@NotNull BlockReference ingredient, @NotNull UidContext context) {
        return this.getUid(ingredient, context);
    }

    @Override
    public @NotNull String getUid(BlockReference blockReference, @NotNull UidContext context) {
        return BuiltInRegistries.BLOCK.getKey(blockReference.getDisplayState().getBlock()).toString();
    }

    @Override
    public @NotNull ResourceLocation getResourceLocation(BlockReference blockReference) {
        return BuiltInRegistries.BLOCK.getKey(blockReference.getDisplayState().getBlock());
    }

    @Override
    public @NotNull BlockReference copyIngredient(@NotNull BlockReference blockReference) {
        return blockReference;
    }

    @Override
    public @NotNull String getErrorInfo(@Nullable BlockReference blockReference) {
        if (blockReference == null) {
            return "Null block reference";
        }
        return "Block: " + blockReference.getDisplayState().getBlock().getName() +
                "\nState: " + blockReference.getDisplayState();
    }
}
