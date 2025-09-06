package com.almostreliable.summoningRituals.data;

import com.almostreliable.summoningRituals.SummoningRituals;
import com.almostreliable.summoningRituals.recipe.AltarRecipe;
import com.almostreliable.summoningRituals.recipe.component.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class AltarRecipeProvider extends RecipeProvider {
    public AltarRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }


    @Override
    protected void buildRecipes(@NotNull RecipeOutput p_recipeOutput, HolderLookup.@NotNull Provider holderLookup) {

//        p_recipeOutput.accept(SummoningRituals.id("test"), new AltarRecipe(
//                Ingredient.of(Items.DIAMOND.asItem()),
//                List.of(new ItemOutput(Items.NETHER_STAR.getDefaultInstance(), Optional.empty(), Optional.empty())),
//                List.of(new EntityOutput(new EntitySpawn(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(EntityType.ZOMBIE), 1, Optional.empty()), Optional.empty(), Optional.empty())),
//                List.of(new SizedIngredient(Ingredient.of(Items.COAL.asItem()), 1), new SizedIngredient(Ingredient.of(Items.GOLD_INGOT.asItem()), 1)),
//                Optional.of(new RecipeSacrifices(List.of(new RecipeSacrifices.Sacrifice(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(EntityType.PIG), 1)), new BlockPos(20, 20, 20))),
//                200,
//                Optional.of(new BlockReference(Blocks.DIAMOND_BLOCK, Optional.of(new BlockReference.StateHolder(Map.of("lit", "true"))))),
//                AltarRecipe.DAY_TIME.DAY,
//                AltarRecipe.WEATHER.CLEAR
//        ), null);
    }
}
