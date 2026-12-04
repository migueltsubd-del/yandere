package com.example.animelegends;

import com.example.animelegends.client.AnimeCharacterBaseRenderer;
import com.example.animelegends.entity.ModEntities;
import com.example.animelegends.item.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

@Mod(AnimeLegendsMod.MOD_ID)
public class AnimeLegendsMod {
    public static final String MOD_ID = "animelegends";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AnimeLegendsMod(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::addCreativeTabContents);

        ModEntities.ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Inicializando {} con soporte para 13 personajes de anime y GeckoLib.", MOD_ID);
    }

    private void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS || event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.CHARACTER_CAPSULE.get());
            ModEntities.ALL_CHARACTER_SPAWN_EGGS.forEach(egg -> event.accept(egg.get()));
        }
    }

    @EventBusSubscriber(modid = MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            ModEntities.ALL_CHARACTER_ENTITIES.forEach(entityType ->
                event.registerEntityRenderer(entityType.get(), context ->
                    new AnimeCharacterBaseRenderer<>(context, entityType.get().getDescription().getString(), 0xFF69B4)
                )
            );
        }
    }
}
