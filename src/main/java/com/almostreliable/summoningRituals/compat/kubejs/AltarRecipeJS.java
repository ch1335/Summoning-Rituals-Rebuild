package com.almostreliable.summoningRituals.compat.kubejs;

import com.almostreliable.summoningRituals.SummoningRituals;
import com.almostreliable.summoningRituals.recipe.AltarRecipe;
import com.almostreliable.summoningRituals.recipe.component.BlockReference;
import com.almostreliable.summoningRituals.recipe.component.EntityOutput;
import com.almostreliable.summoningRituals.recipe.component.ItemOutput;
import com.almostreliable.summoningRituals.recipe.component.RecipeSacrifices;
import com.google.common.base.Preconditions;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AltarRecipeJS extends KubeRecipe {
    public static final KubeRecipeFactory RECIPE_FACTORY = new KubeRecipeFactory(SummoningRituals.id("altar"), AltarRecipeJS.class, AltarRecipeJS::new);

    public AltarRecipeJS itemOutput(ItemOutput itemOutput) {
        getValueOrDefault(AltarRecipeSchema.ITEM_OUTPUTS, new ArrayList<>()).add(itemOutput);
        return this;
    }

    public AltarRecipeJS mobOutput(EntityOutput entityOutput) {
        getValueOrDefault(AltarRecipeSchema.ENTITY_OUTPUT, new ArrayList<>()).add(entityOutput);
        return this;
    }

    public AltarRecipeJS input(SizedIngredient... ingredients) {
        List<SizedIngredient> inputs = getValueOrDefault(AltarRecipeSchema.ITEM_INPUTS, new ArrayList<>());
        inputs.addAll(List.of(ingredients));
        setValue(AltarRecipeSchema.ITEM_INPUTS, inputs);
        return this;
    }

    public AltarRecipeJS sacrifice(EntityType<?> entityType, int count) {
        Preconditions.checkNotNull(entityType);
        getValueOrDefault(AltarRecipeSchema.SACRIFICES, RecipeSacrifices.empty()).add(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(entityType), count);
        return this;
    }


    public AltarRecipeJS sacrifice(EntityType<?> entityType) {
        Preconditions.checkNotNull(entityType);
        return sacrifice(entityType, 1);
    }

    public AltarRecipeJS sacrificeRegion(int width, int height) {
        RecipeSacrifices recipeSacrifices = getValueOrDefault(AltarRecipeSchema.SACRIFICES, RecipeSacrifices.empty());
        setValue(AltarRecipeSchema.SACRIFICES, new RecipeSacrifices(recipeSacrifices.sacrifices(), new BlockPos(width, height, width)));
        return this;
    }

    public AltarRecipeJS blockBelow(Block block, JsonObject blockState) {
        Preconditions.checkNotNull(block);

        BlockReference.StateHolder stateHolder = null;
        if (blockState != null) {
            stateHolder = new BlockReference.StateHolder(BlockReference.StateHolder.MAP_CODEC.decode(JsonOps.INSTANCE, blockState).getOrThrow().getFirst());
        }
        setValue(AltarRecipeSchema.BLOCK_BELOW, new BlockReference(block, Optional.ofNullable(stateHolder)));
        return this;
    }

    public AltarRecipeJS blockBelow(Block block) {
        return blockBelow(block, null);
    }

    public AltarRecipeJS dayTime(AltarRecipe.DAY_TIME dayTime) {
        setValue(AltarRecipeSchema.DAY_TIME, dayTime);
        return this;
    }

    public AltarRecipeJS recipeTime(int ticks) {
        setValue(AltarRecipeSchema.RECIPE_TIME, ticks);
        return this;
    }

    public AltarRecipeJS weather(AltarRecipe.WEATHER weather) {
        setValue(AltarRecipeSchema.WEATHER, weather);
        return this;
    }

    private <T> T getValueOrDefault(RecipeKey<T> key, T defaultValue) {
        if (getValue(key) == null) {
            setValue(key, defaultValue);
        }

        return getValue(key);
    }


    @Override
    public void initValues(boolean save) {
        super.initValues(save);
        setValue(AltarRecipeSchema.ITEM_OUTPUTS, new ArrayList<>());
        setValue(AltarRecipeSchema.ITEM_INPUTS, new ArrayList<>());
        setValue(AltarRecipeSchema.ENTITY_OUTPUT, new ArrayList<>());
    }
}
