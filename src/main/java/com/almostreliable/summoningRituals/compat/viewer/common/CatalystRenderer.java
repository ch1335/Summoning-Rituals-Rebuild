package com.almostreliable.summoningRituals.compat.viewer.common;

import com.almostreliable.summoningRituals.utils.TextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;


public class CatalystRenderer extends SizedItemRenderer {

    public CatalystRenderer(int size) {
        super(size);
    }

    @Override
    public List<Component> innerGetTooltip(ItemStack stack, TooltipFlag tooltipFlag) {
        try {
            var tooltip = stack.getTooltipLines(Item.TooltipContext.EMPTY, mc.player, tooltipFlag);
            tooltip.set(
                    0,
                    TextUtils.translate("tooltip", "catalyst", ChatFormatting.GOLD)
                            .append(": ")
                            .append(TextUtils.colorize(tooltip.getFirst().getString(), ChatFormatting.WHITE))
            );
            tooltip.add(TextUtils.translate("tooltip", TextUtils.f("{}_desc", "catalyst"), ChatFormatting.GRAY));
            return tooltip;
        } catch (RuntimeException | LinkageError e) {
            return List.of(Component.literal("Error rendering tooltip!").append(e.getMessage())
                    .withStyle(ChatFormatting.DARK_RED));
        }
    }
}
