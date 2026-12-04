package com.example.animelegends.entity;

import com.example.animelegends.AnimeLegendsMod;
import com.example.animelegends.item.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, AnimeLegendsMod.MOD_ID);

    public static final List<DeferredHolder<EntityType<?>, EntityType<AnimeCharacterBaseEntity>>> ALL_CHARACTER_ENTITIES = new ArrayList<>();
    public static final List<DeferredHolder<Item, DeferredSpawnEggItem>> ALL_CHARACTER_SPAWN_EGGS = new ArrayList<>();

    public record CharacterSpec(
            String id,
            String displayName,
            String anime,
            CharacterRole role,
            double maxHealth,
            double speed,
            double damage,
            int primaryEggColor,
            int secondaryEggColor
    ) {}

    public static final List<CharacterSpec> THIRTEEN_ANIME_CHARACTERS = List.of(
            new CharacterSpec("mikasa_ackerman", "Mikasa Ackerman", "Attack on Titan", CharacterRole.MELEE_SPEED, 36.0D, 0.34D, 8.0D, 0x1E1E24, 0x8B1E24),
            new CharacterSpec("rem_rezero", "Rem", "Re:Zero", CharacterRole.MELEE_BALANCED, 34.0D, 0.30D, 7.0D, 0x5EC8E5, 0x222633),
            new CharacterSpec("zero_two", "Zero Two", "Darling in the Franxx", CharacterRole.MELEE_STRENGTH, 40.0D, 0.32D, 9.0D, 0xF28CA3, 0xE63950),
            new CharacterSpec("nezuko_kamado", "Nezuko Kamado", "Demon Slayer", CharacterRole.MELEE_STRENGTH, 38.0D, 0.31D, 8.5D, 0x4A232A, 0xF49AC2),
            new CharacterSpec("hinata_hyuga", "Hinata Hyuga", "Naruto", CharacterRole.MELEE_SPEED, 30.0D, 0.32D, 6.5D, 0x2B2540, 0xC9B8E8),
            new CharacterSpec("saber_artoria", "Saber Artoria", "Fate/stay night", CharacterRole.MELEE_BALANCED, 44.0D, 0.31D, 9.5D, 0x1D3557, 0xF4D35E),
            new CharacterSpec("makima_csm", "Makima", "Chainsaw Man", CharacterRole.RANGED_PROJECTILE, 34.0D, 0.29D, 8.0D, 0xD96B43, 0x2B2A29),
            new CharacterSpec("marin_kitagawa", "Marin Kitagawa", "My Dress-Up Darling", CharacterRole.SUPPORT_HEALER, 28.0D, 0.30D, 4.5D, 0xF7A8B8, 0xF7E7A1),
            new CharacterSpec("violet_evergarden", "Violet Evergarden", "Violet Evergarden", CharacterRole.MELEE_BALANCED, 35.0D, 0.30D, 7.5D, 0x4A89AA, 0xE6C77A),
            new CharacterSpec("anya_forger", "Anya Forger", "Spy x Family", CharacterRole.SUPPORT_HEALER, 26.0D, 0.31D, 4.0D, 0xF2A2B8, 0x242424),
            new CharacterSpec("lucy_heartfilia", "Lucy Heartfilia", "Fairy Tail", CharacterRole.RANGED_PROJECTILE, 30.0D, 0.30D, 7.0D, 0xF6D55C, 0x4EA8DE),
            new CharacterSpec("asuka_langley", "Asuka Langley", "Neon Genesis Evangelion", CharacterRole.MELEE_STRENGTH, 34.0D, 0.32D, 8.0D, 0xD62828, 0xF77F00),
            new CharacterSpec("frieren_mage", "Frieren", "Frieren: Beyond Journey's End", CharacterRole.RANGED_PROJECTILE, 36.0D, 0.28D, 9.0D, 0xE9ECEF, 0x8E9AAF)
    );

    static {
        for (CharacterSpec spec : THIRTEEN_ANIME_CHARACTERS) {
            DeferredHolder<EntityType<?>, EntityType<AnimeCharacterBaseEntity>> registeredType = ENTITIES.register(
                    spec.id(),
                    () -> EntityType.Builder.<AnimeCharacterBaseEntity>of(
                            (type, level) -> new AnimeCharacterBaseEntity(type, level, spec.anime(), spec.role(), spec.id()),
                            MobCategory.CREATURE
                    )
                    .sized(0.65F, 1.95F)
                    .clientTrackingRange(10)
                    .build(spec.id())
            );
            ALL_CHARACTER_ENTITIES.add(registeredType);

            DeferredHolder<Item, DeferredSpawnEggItem> spawnEgg = ModItems.ITEMS.register(
                    spec.id() + "_spawn_egg",
                    () -> new DeferredSpawnEggItem(
                            registeredType,
                            spec.primaryEggColor(),
                            spec.secondaryEggColor(),
                            new Item.Properties()
                    )
            );
            ALL_CHARACTER_SPAWN_EGGS.add(spawnEgg);
        }
    }

    @EventBusSubscriber(modid = AnimeLegendsMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
    public static class EntityAttributeEvents {
        @SubscribeEvent
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            for (int i = 0; i < THIRTEEN_ANIME_CHARACTERS.size(); i++) {
                CharacterSpec spec = THIRTEEN_ANIME_CHARACTERS.get(i);
                var holder = ALL_CHARACTER_ENTITIES.get(i);
                event.put(
                        holder.get(),
                        AnimeCharacterBaseEntity.createBaseAttributes(spec.maxHealth(), spec.speed(), spec.damage()).build()
                );
            }
        }
    }
}
