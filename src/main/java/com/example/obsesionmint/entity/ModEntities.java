package com.example.obsesionmint.entity;

import com.example.obsesionmint.ObsesionMintMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ObsesionMintMod.MOD_ID);

    public static final RegistryObject<EntityType<MintEntity>> MINT = ENTITIES.register("mint",
            () -> EntityType.Builder.of(MintEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .build("mint"));

    @Mod.EventBusSubscriber(modid = ObsesionMintMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class Attributes {
        @SubscribeEvent
        public static void register(EntityAttributeCreationEvent event) {
            event.put(MINT.get(), MintEntity.createAttributes().build());
        }
    }
}
