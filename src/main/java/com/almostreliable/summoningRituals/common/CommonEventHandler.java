package com.almostreliable.summoningRituals.common;

import com.almostreliable.summoningRituals.SummoningRituals;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

@EventBusSubscriber(modid = SummoningRituals.MODID)
public class CommonEventHandler {
    @SubscribeEvent
    public static void LivingDropsEvent(LivingDropsEvent event) {
        if (event.getEntity().getTags().contains("summoning_rituals_sacrificed")) {
            event.setCanceled(true);
        }
    }
}
