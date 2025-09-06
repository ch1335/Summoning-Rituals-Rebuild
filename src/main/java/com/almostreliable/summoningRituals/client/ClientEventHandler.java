package com.almostreliable.summoningRituals.client;

import com.almostreliable.summoningRituals.Registration;
import com.almostreliable.summoningRituals.SummoningRituals;
import com.almostreliable.summoningRituals.altarBlock.AltarBlockEntityRender;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = SummoningRituals.MODID)
public class ClientEventHandler {
    @SubscribeEvent
    public static void RegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Registration.ALTAR_BLOCK_ENTITY.value(), AltarBlockEntityRender::new);
    }
}
