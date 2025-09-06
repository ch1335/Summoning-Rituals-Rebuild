package com.almostreliable.summoningRituals.compat.viewer.common;

import com.almostreliable.summoningRituals.Registration;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class AltarRenderer extends SizedItemRenderer {

    private final ItemStack altar;

    public AltarRenderer(int size) {
        super(size);
        altar = new ItemStack(Registration.ALTAR_BLOCK_ITEM.get());
    }

    @Override
    public void innerRender(GuiGraphics guiGraphics, @Nullable ItemStack item) {
        super.innerRender(guiGraphics, altar);
    }
}
