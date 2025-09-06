package com.almostreliable.summoningRituals.recipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.items.ItemStackHandler;

public class AltarInput implements RecipeInput {
    public static final int SIZE = 12;
    private final ItemStackHandler itemStackHandler;
    private final ItemStack catalyst;
    private final BlockPos blockBelow;

    public AltarInput(ItemStackHandler itemStackHandler, ItemStack catalyst, BlockPos blockBelow) {
        this.itemStackHandler = itemStackHandler;
        this.catalyst = catalyst;
        this.blockBelow = blockBelow;
    }

    @Override
    public ItemStack getItem(int index) {
        return itemStackHandler.getStackInSlot(index);
    }

    @Override
    public int size() {
        return SIZE;
    }

    public ItemStack getCatalyst() {
        return catalyst;
    }

    public BlockPos getBlockBelow() {
        return blockBelow;
    }
}
