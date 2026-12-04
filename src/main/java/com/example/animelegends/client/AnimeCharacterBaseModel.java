package com.example.animelegends.client;

import com.example.animelegends.AnimeLegendsMod;
import com.example.animelegends.entity.AnimeCharacterBaseEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AnimeCharacterBaseModel extends GeoModel<AnimeCharacterBaseEntity> {
    @Override
    public ResourceLocation getModelResource(AnimeCharacterBaseEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                AnimeLegendsMod.MOD_ID,
                "geo/" + animatable.getResourceKey() + ".geo.json"
        );
    }

    @Override
    public ResourceLocation getTextureResource(AnimeCharacterBaseEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                AnimeLegendsMod.MOD_ID,
                "textures/entity/" + animatable.getResourceKey() + ".png"
        );
    }

    @Override
    public ResourceLocation getAnimationResource(AnimeCharacterBaseEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                AnimeLegendsMod.MOD_ID,
                "animations/" + animatable.getResourceKey() + ".animation.json"
        );
    }
}
