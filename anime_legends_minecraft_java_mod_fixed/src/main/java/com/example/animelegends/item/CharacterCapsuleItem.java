package com.example.animelegends.item;

import com.example.animelegends.entity.AnimeCharacterBaseEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public class CharacterCapsuleItem extends Item {
    private static final String STORED_ENTITY_KEY = "StoredAnimeCharacter";
    private static final String STORED_NAME_KEY = "StoredCharacterName";

    public CharacterCapsuleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof AnimeCharacterBaseEntity companion)) {
            return InteractionResult.PASS;
        }
        if (!companion.isTamed() || !companion.isOwner(player)) {
            if (!player.level().isClientSide) {
                player.displayClientMessage(Component.literal("§cSolo puedes capturar a tus personajes domesticados."), true);
            }
            return InteractionResult.FAIL;
        }

        if (hasStoredCharacter(stack)) {
            if (!player.level().isClientSide) {
                player.displayClientMessage(Component.literal("§eEsta cápsula ya contiene un personaje."), true);
            }
            return InteractionResult.FAIL;
        }

        if (!player.level().isClientSide) {
            CompoundTag entityTag = new CompoundTag();
            entityTag.putString("id", EntityType.getKey(companion.getType()).toString());
            companion.saveWithoutId(entityTag);

            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                tag.put(STORED_ENTITY_KEY, entityTag);
                tag.putString(STORED_NAME_KEY, companion.getName().getString());
            });

            companion.discard();
            player.setItemInHand(hand, stack);
            player.displayClientMessage(Component.literal("§aGuardaste a §f" + companion.getName().getString() + " §aen la cápsula."), true);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();

        if (!hasStoredCharacter(stack)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
            CompoundTag rootTag = customData.copyTag();
            CompoundTag storedEntityTag = rootTag.getCompound(STORED_ENTITY_KEY);

            Optional<Entity> recreated = EntityType.create(storedEntityTag, level);
            if (recreated.isPresent() && recreated.get() instanceof AnimeCharacterBaseEntity companion) {
                BlockPos spawnPos = context.getClickedPos().relative(context.getClickedFace());
                companion.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, context.getRotation(), 0.0F);
                if (player != null) {
                    companion.tameBy(player);
                }
                level.addFreshEntity(companion);

                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                    tag.remove(STORED_ENTITY_KEY);
                    tag.remove(STORED_NAME_KEY);
                });

                if (player != null) {
                    player.displayClientMessage(Component.literal("§d¡" + companion.getName().getString() + " ha regresado al campo!"), true);
                }
            }
        }

        return InteractionResult.SUCCESS;
    }

    public static boolean hasStoredCharacter(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.copyTag().contains(STORED_ENTITY_KEY);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        if (tag.contains(STORED_NAME_KEY)) {
            tooltipComponents.add(Component.literal("§bPersonaje guardado: §f" + tag.getString(STORED_NAME_KEY)));
            tooltipComponents.add(Component.literal("§7Clic derecho en un bloque para invocar."));
        } else {
            tooltipComponents.add(Component.literal("§7Clic derecho en un aliado domesticado para guardarlo."));
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
