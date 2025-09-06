package com.almostreliable.summoningRituals.compat.viewer.jei.ingredient.item;


import com.almostreliable.summoningRituals.compat.viewer.common.CatalystRenderer;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class JEICatalystRenderer extends CatalystRenderer implements IIngredientRenderer<ItemStack> {

    public JEICatalystRenderer(int size) {
        super(size);
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, @NotNull ItemStack ingredient) {
        innerRender(guiGraphics, ingredient);
    }

    @Override
    public @NotNull List<Component> getTooltip(@NotNull ItemStack ingredient, @NotNull TooltipFlag tooltipFlag) {
        return innerGetTooltip(ingredient, tooltipFlag);
    }

    @Override
    public int getWidth() {
        return size;
    }

    @Override
    public int getHeight() {
        return size;
    }
}
