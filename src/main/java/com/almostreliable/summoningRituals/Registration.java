package com.almostreliable.summoningRituals;

import com.almostreliable.summoningRituals.altarBlock.AltarBlock;
import com.almostreliable.summoningRituals.altarBlock.AltarBlockEntity;
import com.almostreliable.summoningRituals.recipe.AltarRecipe;
import com.almostreliable.summoningRituals.recipe.AltarRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class Registration {


    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SummoningRituals.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SummoningRituals.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SummoningRituals.MODID);

    public static final DeferredBlock<AltarBlock> ALTAR_BLOCK = BLOCKS.registerBlock(
            "altar",
            AltarBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .sound(SoundType.WOOD)
                    .strength(2.5f)
                    .sound(SoundType.STONE)
                    .noOcclusion()
    );

    public static final DeferredBlock<AltarBlock> INDESTRUCTIBLE_ALTAR_BLOCK = BLOCKS.registerBlock(
            "indestructible_altar",
            AltarBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .sound(SoundType.WOOD)
                    .strength(-1)
                    .sound(SoundType.STONE)
                    .noOcclusion()
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AltarBlockEntity>> ALTAR_BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register("altar_block_entity", () -> BlockEntityType.Builder.of(AltarBlockEntity::new, ALTAR_BLOCK.value(), INDESTRUCTIBLE_ALTAR_BLOCK.value()).build(null));
    public static final DeferredItem<BlockItem> ALTAR_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("altar", ALTAR_BLOCK);

    public static final DeferredItem<BlockItem> INDESTRUCTIBLE_ALTAR_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("indestructible_altar", INDESTRUCTIBLE_ALTAR_BLOCK);


    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, SummoningRituals.MODID);
    public static final DeferredHolder<RecipeType<?>, RecipeType<AltarRecipe>> ALTAR_RECIPE_TYPE = RECIPE_TYPES.register(
            "altar",
            () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "altar";
                }
            }
    );

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, SummoningRituals.MODID);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AltarRecipe>> ALTAR_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register(
            "altar",
            AltarRecipeSerializer::new
    );

}
