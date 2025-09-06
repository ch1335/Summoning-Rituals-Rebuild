package com.almostreliable.summoningRituals.compat.kubejs;

import com.almostreliable.summoningRituals.Constants;
import com.almostreliable.summoningRituals.recipe.AltarRecipe;
import com.almostreliable.summoningRituals.recipe.component.BlockReference;
import com.almostreliable.summoningRituals.recipe.component.EntityOutput;
import com.almostreliable.summoningRituals.recipe.component.ItemOutput;
import com.almostreliable.summoningRituals.recipe.component.RecipeSacrifices;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.EnumComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.List;

public interface AltarRecipeSchema {

    RecipeKey<Ingredient> CATALYST = IngredientComponent.INGREDIENT.inputKey("catalyst");

    RecipeKey<List<ItemOutput>> ITEM_OUTPUTS = Schemas.ITEM_OUTPUTS.outputKey("itemOutputs").optional(new ArrayList<>()).allowEmpty();

    RecipeKey<List<EntityOutput>> ENTITY_OUTPUT = Schemas.ENTITY_OUTPUTS.outputKey("entityOutputs").optional(new ArrayList<>()).allowEmpty();

    RecipeKey<List<SizedIngredient>> ITEM_INPUTS = SizedIngredientComponent.FLAT.asList().inputKey("inputs").optional(new ArrayList<>()).allowEmpty();

    RecipeKey<RecipeSacrifices> SACRIFICES = Schemas.SACRIFICES.inputKey(Constants.SACRIFICES)
            .defaultOptional();

    RecipeKey<Integer> RECIPE_TIME = NumberComponent.IntRange.INT.inputKey("recipeTime").optional(200);

    RecipeKey<AltarRecipe.DAY_TIME> DAY_TIME = EnumComponent.of("day_time", AltarRecipe.DAY_TIME.class, AltarRecipe.DAY_TIME.CODEC).inputKey("dayTime").optional(AltarRecipe.DAY_TIME.ANY);

    RecipeKey<AltarRecipe.WEATHER> WEATHER = EnumComponent.of("weather", AltarRecipe.WEATHER.class, AltarRecipe.WEATHER.CODEC).inputKey("weather").optional(AltarRecipe.WEATHER.ANY);

    RecipeKey<BlockReference> BLOCK_BELOW = Schemas.BLOCK_PREDICATE.inputKey("blockBelow").defaultOptional().allowEmpty();

    RecipeSchema SCHEMA = new RecipeSchema(
            CATALYST,
            ITEM_INPUTS,
            ITEM_OUTPUTS,
            ENTITY_OUTPUT,
            SACRIFICES,
            RECIPE_TIME,
            DAY_TIME,
            WEATHER,
            BLOCK_BELOW
    ).factory(AltarRecipeJS.RECIPE_FACTORY).constructor(
            CATALYST
    );


}
