package com.example.obsesionmint.story;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** Una misión diaria: "tráeme N cosas". Si no tiene objeto ni etiqueta, es la misión de dormir. */
public record Mission(String text, @Nullable TagKey<Item> tag, @Nullable Item item, int count) {

    public boolean accepts(ItemStack stack) {
        return (tag != null && stack.is(tag)) || (item != null && stack.is(item));
    }

    public boolean isSleepMission() {
        return tag == null && item == null;
    }

    public boolean isLogMission() {
        return tag == net.minecraft.tags.ItemTags.LOGS;
    }
}
