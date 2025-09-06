package com.almostreliable.summoningRituals.data;

import com.almostreliable.summoningRituals.SummoningRituals;
import net.minecraft.data.DataGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = SummoningRituals.MODID)
public class DataMain {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();

        generator.addProvider(event.includeServer(), new AltarRecipeProvider(generator.getPackOutput(), event.getLookupProvider()));
    }

}
