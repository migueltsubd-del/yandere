package com.example.obsesionmint.item;

import com.example.obsesionmint.ObsesionMintMod;
import com.example.obsesionmint.entity.ModEntities;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ObsesionMintMod.MOD_ID);

    /** Huevo para invocar a Mint. */
    public static final RegistryObject<Item> MINT_SPAWN_EGG = ITEMS.register("mint_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MINT, 0x35D6C8, 0xFFFFFF, new Item.Properties()));

    /** El desayuno que Mint te prepara cada vez que avanzas un día. */
    public static final RegistryObject<Item> BREAKFAST = ITEMS.register("breakfast",
            () -> new Item(new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(8).saturationMod(0.9F).build())));

    /** Peluche lobo-gato: regalo de Mint (solo decorativo). */
    public static final RegistryObject<Item> PLUSH = ITEMS.register("plush",
            () -> new Item(new Item.Properties().stacksTo(1)));
}
