package com.almostreliable.summoningRituals.compat.viewer.jei.ingredient.block;


import com.almostreliable.summoningRituals.compat.viewer.common.BlockReferenceRenderer;
import com.almostreliable.summoningRituals.recipe.component.BlockReference;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class JEIBlockReferenceRenderer extends BlockReferenceRenderer implements IIngredientRenderer<BlockReference> {

    public JEIBlockReferenceRenderer(int size) {
        super(size);
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, @NotNull BlockReference ingredient) {
        innerRender(guiGraphics, ingredient);
    }

    @Override
    public @NotNull List<Component> getTooltip(@NotNull BlockReference ingredient, @NotNull TooltipFlag tooltipFlag) {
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
