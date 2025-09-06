package com.almostreliable.summoningRituals.common;

import com.almostreliable.summoningRituals.altarBlock.AltarBlockEntity;
import com.almostreliable.summoningRituals.common.events.AltarAboutToFinishEvent;
import com.almostreliable.summoningRituals.common.events.AltarPaperToStartEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

public class EventHooks {
    public static boolean onAltarPaperToStart(AltarBlockEntity altarBlockEntity, ServerPlayer serverPlayer) {
        return NeoForge.EVENT_BUS.post(new AltarPaperToStartEvent(altarBlockEntity.getLevel(),altarBlockEntity,serverPlayer)).isCanceled();
    }

    public static boolean onAltarAboutToFinish(AltarBlockEntity altarBlockEntity, List<Entity> entities, List<ItemEntity> itemEntities) {
        return NeoForge.EVENT_BUS.post(new AltarAboutToFinishEvent(altarBlockEntity.getLevel(),altarBlockEntity,entities,itemEntities)).isCanceled();
    }
}
