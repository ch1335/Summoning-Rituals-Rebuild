package com.almostreliable.summoningRituals.compat.viewer.jei;


import com.almostreliable.summoningRituals.Constants;
import com.almostreliable.summoningRituals.Registration;
import com.almostreliable.summoningRituals.SummoningRituals;
import com.almostreliable.summoningRituals.compat.viewer.common.EntityIngredient;
import com.almostreliable.summoningRituals.compat.viewer.jei.ingredient.block.BlockReferenceHelper;
import com.almostreliable.summoningRituals.compat.viewer.jei.ingredient.block.JEIBlockReferenceRenderer;
import com.almostreliable.summoningRituals.compat.viewer.jei.ingredient.mob.JEIMobRenderer;
import com.almostreliable.summoningRituals.compat.viewer.jei.ingredient.mob.MobHelper;
import com.almostreliable.summoningRituals.recipe.component.BlockReference;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;


@JeiPlugin
public class AlmostJEI implements IModPlugin {

    public static final IIngredientType<EntityIngredient> MOB = () -> EntityIngredient.class;
    public static final IIngredientType<BlockReference> BLOCK_REFERENCE = () -> BlockReference.class;

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return SummoningRituals.id(Constants.RECIPE_VIEWER);
    }

    @Override
    public void registerIngredients(IModIngredientRegistration r) {
        r.register(MOB, List.of(), new MobHelper(), new JEIMobRenderer(16), EntityIngredient.CODEC);
        r.register(BLOCK_REFERENCE, List.of(), new BlockReferenceHelper(), new JEIBlockReferenceRenderer(16), BlockReference.CODEC);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration r) {
        var guiHelper = r.getJeiHelpers().getGuiHelper();
        r.addRecipeCategories(new AltarCategoryJEI(guiHelper));
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration r) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        r.addRecipes(
                AltarCategoryJEI.TYPE,
                level.getRecipeManager().getAllRecipesFor(Registration.ALTAR_RECIPE_TYPE.value()).stream().map(RecipeHolder::value).toList()
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration r) {
        r.addRecipeCatalyst(new ItemStack(Registration.ALTAR_BLOCK_ITEM.get()), AltarCategoryJEI.TYPE);
        r.addRecipeCatalyst(new ItemStack(Registration.INDESTRUCTIBLE_ALTAR_BLOCK_ITEM.get()), AltarCategoryJEI.TYPE);
    }
}
