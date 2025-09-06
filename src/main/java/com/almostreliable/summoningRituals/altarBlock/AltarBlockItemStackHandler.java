package com.almostreliable.summoningRituals.altarBlock;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class AltarBlockItemStackHandler implements IItemHandler {
    private final AltarBlockEntity be;

    public AltarBlockItemStackHandler(@Nullable AltarBlockEntity be) {
        this.be = Objects.requireNonNull(be);
    }

    @Override
    public int getSlots() {
        return be.getItemStackHandler().getSlots();
    }

    @Override
    public @NotNull ItemStack getStackInSlot(int slot) {
        return be.getItemStackHandler().getStackInSlot(slot);
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        ItemStack itemStack = be.getItemStackHandler().insertItem(slot, stack, simulate);
        if (!simulate) {
            Objects.requireNonNull(be.getLevel()).sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), 3);
        }
        return itemStack;
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack itemStack = be.getItemStackHandler().extractItem(slot, amount, simulate);
        if (!simulate) {
            Objects.requireNonNull(be.getLevel()).sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), 3);
        }
        return itemStack;
    }

    @Override
    public int getSlotLimit(int slot) {
        return be.getItemStackHandler().getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return be.getItemStackHandler().isItemValid(slot, stack);
    }
}
