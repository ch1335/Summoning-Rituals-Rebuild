package com.almostreliable.summoningRituals.common.events;

import com.almostreliable.summoningRituals.altarBlock.AltarBlockEntity;
import com.almostreliable.summoningRituals.recipe.AltarRecipe;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.jetbrains.annotations.Nullable;

public class AltarPaperToStartEvent extends LevelEvent implements ICancellableEvent {
    private final AltarBlockEntity altarBlockEntity;
    @Nullable
    private final ServerPlayer serverPlayer;

    public AltarPaperToStartEvent(LevelAccessor level, AltarBlockEntity altarBlockEntity, @Nullable ServerPlayer serverPlayer) {

        super(level);
        this.altarBlockEntity = altarBlockEntity;
        this.serverPlayer = serverPlayer;
    }

    public AltarBlockEntity getAltarBlockEntity() {
        return altarBlockEntity;
    }

    public RecipeHolder<AltarRecipe> getRecipe() {
        return altarBlockEntity.getCurrentRecipe();
    }

    public @Nullable ServerPlayer getPlayer() {
        return serverPlayer;
    }
}
