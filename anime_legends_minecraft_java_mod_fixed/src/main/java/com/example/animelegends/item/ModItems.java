package com.example.animelegends.item;

import com.example.animelegends.AnimeLegendsMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(BuiltInRegistries.ITEM, AnimeLegendsMod.MOD_ID);

    public static final DeferredHolder<Item, CharacterCapsuleItem> CHARACTER_CAPSULE = ITEMS.register(
            "character_capsule",
            () -> new CharacterCapsuleItem(new Item.Properties().stacksTo(1))
    );
}
