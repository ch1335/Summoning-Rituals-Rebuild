package com.almostreliable.summoningRituals.compat.viewer.jei.ingredient.mob;

import com.almostreliable.summoningRituals.compat.viewer.common.EntityIngredient;
import com.almostreliable.summoningRituals.compat.viewer.common.MobRenderer;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class JEIMobRenderer extends MobRenderer implements IIngredientRenderer<EntityIngredient> {


    @Override
    public void render(@NotNull GuiGraphics guiGraphics, @Nullable EntityIngredient mob) {
        innerRender(guiGraphics, mob);
    }

    @Override
    public @NotNull List<Component> getTooltip(@NotNull EntityIngredient ingredient, @NotNull TooltipFlag tooltipFlag) {
        return innerGetTooltip(ingredient, tooltipFlag);
    }

    public JEIMobRenderer(int size) {
        super(size);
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
