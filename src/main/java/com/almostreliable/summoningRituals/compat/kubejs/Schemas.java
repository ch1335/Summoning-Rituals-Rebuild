package com.almostreliable.summoningRituals.compat.kubejs;

import com.almostreliable.summoningRituals.recipe.component.BlockReference;
import com.almostreliable.summoningRituals.recipe.component.EntityOutput;
import com.almostreliable.summoningRituals.recipe.component.ItemOutput;
import com.almostreliable.summoningRituals.recipe.component.RecipeSacrifices;
import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.rhino.type.TypeInfo;

import java.util.List;

public class Schemas {
    public static final RecipeComponent<RecipeSacrifices> SACRIFICES = new RecipeComponent<RecipeSacrifices>() {
        @Override
        public Codec<RecipeSacrifices> codec() {
            return RecipeSacrifices.CODEC;
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.of(RecipeSacrifices.class);
        }

    };

    public static final RecipeComponent<List<ItemOutput>> ITEM_OUTPUTS = new RecipeComponent<List<ItemOutput>>() {
        @Override
        public Codec<List<ItemOutput>> codec() {
            return ItemOutput.CODEC.listOf();
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.RAW_LIST.withParams(TypeInfo.of(ItemOutput.class));
        }

    };

    public static final RecipeComponent<List<EntityOutput>> ENTITY_OUTPUTS = new RecipeComponent<List<EntityOutput>>() {
        @Override
        public Codec<List<EntityOutput>> codec() {
            return EntityOutput.CODEC.listOf();
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.RAW_LIST.withParams(TypeInfo.of(EntityOutput.class));
        }

    };

    public static final RecipeComponent<BlockReference> BLOCK_PREDICATE = new RecipeComponent<BlockReference>() {
        @Override
        public Codec<BlockReference> codec() {
            return BlockReference.CODEC;
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.of(BlockReference.class);
        }

    };

}
