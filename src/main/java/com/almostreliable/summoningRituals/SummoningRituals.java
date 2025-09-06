package com.almostreliable.summoningRituals;

import com.almostreliable.summoningRituals.altarBlock.AltarBlockEntity;
import com.almostreliable.summoningRituals.altarBlock.AltarBlockItemStackHandler;
import com.almostreliable.summoningRituals.network.AltarProcessPack;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(SummoningRituals.MODID)
@EventBusSubscriber(modid = SummoningRituals.MODID)
public class SummoningRituals {
    public static final String MODID = "summoning_rituals";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_MODE_TABS.register("summoning_rituals_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("label.summoning_rituals.itemGroup"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> Registration.ALTAR_BLOCK_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(Registration.ALTAR_BLOCK_ITEM.get());
                output.accept(Registration.INDESTRUCTIBLE_ALTAR_BLOCK_ITEM.get());
            }).build());


    public SummoningRituals(IEventBus modEventBus, ModContainer modContainer) {
        Registration.BLOCKS.register(modEventBus);
        Registration.ITEMS.register(modEventBus);
        Registration.BLOCK_ENTITY_TYPES.register(modEventBus);
        Registration.RECIPE_SERIALIZERS.register(modEventBus);
        Registration.RECIPE_TYPES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }


    public static ResourceLocation id(String string) {
        return ResourceLocation.fromNamespaceAndPath(MODID, string);
    }

    @SubscribeEvent
    public static void RegisterCapabilitiesEvent(RegisterCapabilitiesEvent event) {
        event.registerBlock(
                Capabilities.ItemHandler.BLOCK,
                (level, pos, state, be, side) -> new AltarBlockItemStackHandler((AltarBlockEntity) be),
                Registration.ALTAR_BLOCK.value(),
                Registration.INDESTRUCTIBLE_ALTAR_BLOCK.value()
        );
    }

    @SubscribeEvent
    public static void RegisterPayloadHandlersEvent(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1.0");
        registrar.playToClient(AltarProcessPack.TYPE, AltarProcessPack.STREAM_CODEC, AltarProcessPack::handler);
    }
}
