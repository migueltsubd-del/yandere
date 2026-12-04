package com.example.obsesionmint;

import com.example.obsesionmint.entity.ModEntities;
import com.example.obsesionmint.item.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ObsesionMintMod.MOD_ID)
public class ObsesionMintMod {
    public static final String MOD_ID = "obsesion_mint";

    /**
     * Interruptor: si es true, desde el día 2 Mint ataca a las mascotas domesticadas del jugador
     * (igual que en el addon original). Ponlo en false si no quieres eso.
     */
    public static final boolean KILL_PETS = true;

    public ObsesionMintMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        modEventBus.addListener(this::addToCreativeTab);
    }

    private void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.MINT_SPAWN_EGG.get());
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.BREAKFAST.get());
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.PLUSH.get());
        }
    }
}
