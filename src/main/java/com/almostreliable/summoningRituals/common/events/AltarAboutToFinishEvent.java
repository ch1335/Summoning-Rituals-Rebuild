package com.almostreliable.summoningRituals.common.events;

import com.almostreliable.summoningRituals.altarBlock.AltarBlockEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.List;

public class AltarAboutToFinishEvent extends LevelEvent implements ICancellableEvent {
    private final AltarBlockEntity altarBlockEntity;
    private final List<Entity> entities;
    private final List<ItemEntity> itemEntities;

    public AltarAboutToFinishEvent(LevelAccessor level, AltarBlockEntity altarBlockEntity, List<Entity> entities, List<ItemEntity> itemEntities) {
        super(level);
        this.altarBlockEntity = altarBlockEntity;
        this.entities = entities;
        this.itemEntities = itemEntities;
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public AltarBlockEntity getAltarBlockEntity() {
        return altarBlockEntity;
    }

    public List<ItemEntity> getItemEntities() {
        return itemEntities;
    }
}
