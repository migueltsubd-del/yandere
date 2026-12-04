package com.example.animelegends.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Optional;
import java.util.UUID;

public class AnimeCharacterBaseEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(AnimeCharacterBaseEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> FOLLOW_MODE_ID =
            SynchedEntityData.defineId(AnimeCharacterBaseEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> IS_SITTING =
            SynchedEntityData.defineId(AnimeCharacterBaseEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_ATTACKING =
            SynchedEntityData.defineId(AnimeCharacterBaseEntity.class, EntityDataSerializers.BOOLEAN);

    private static final ResourceLocation BONUS_HEALTH_ID =
            ResourceLocation.fromNamespaceAndPath("animelegends", "companion_bonus_health");
    private static final ResourceLocation BONUS_DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath("animelegends", "companion_bonus_damage");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final String animeSource;
    private final CharacterRole role;
    private final String resourceKey;
    private final SimpleContainer companionInventory = new SimpleContainer(6);
    private int supportCooldown = 0;

    public AnimeCharacterBaseEntity(
            EntityType<? extends PathfinderMob> entityType,
            Level level,
            String animeSource,
            CharacterRole role,
            String resourceKey
    ) {
        super(entityType, level);
        this.animeSource = animeSource;
        this.role = role;
        this.resourceKey = resourceKey;
        this.setCustomName(Component.literal(this.getType().getDescription().getString()));
        this.setCustomNameVisible(false);
    }

    public static AttributeSupplier.Builder createBaseAttributes(double maxHealth, double moveSpeed, double attackDamage) {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.MOVEMENT_SPEED, moveSpeed)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER_UUID, Optional.empty());
        builder.define(FOLLOW_MODE_ID, FollowMode.FOLLOW.getId());
        builder.define(IS_SITTING, false);
        builder.define(IS_ATTACKING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25D, true) {
            @Override
            public boolean canUse() {
                return !isSitting() && super.canUse();
            }

            @Override
            public void start() {
                super.start();
                setAttackingAnim(true);
            }

            @Override
            public void stop() {
                super.stop();
                setAttackingAnim(false);
            }
        });
        this.goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.15D, 4.0F, 14.0F));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D) {
            @Override
            public boolean canUse() {
                return !isSitting() && getFollowMode() != FollowMode.STAY && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            protected boolean canAttack(@Nullable LivingEntity potentialTarget, net.minecraft.world.entity.ai.targeting.TargetingConditions targetPredicate) {
                if (potentialTarget != null && potentialTarget.getUUID().equals(getOwnerUuid().orElse(null))) {
                    return false;
                }
                return super.canAttack(potentialTarget, targetPredicate);
            }
        });
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                target -> target instanceof Enemy && isTamed() && getFollowMode() != FollowMode.STAY));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.role == CharacterRole.SUPPORT_HEALER && isTamed()) {
                supportCooldown++;
                if (supportCooldown >= 200) { // Cada 10 segundos
                    supportCooldown = 0;
                    applySupportAura();
                }
            }
        }
    }

    private void applySupportAura() {
        getOwnerPlayer().ifPresent(owner -> {
            if (owner.distanceTo(this) <= 12.0D) {
                owner.heal(2.0F);
                owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HEART, owner.getX(), owner.getY() + 1.8, owner.getZ(), 5, 0.4, 0.3, 0.4, 0.02);
                }
            }
        });
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);

        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        // Domesticación según clase
        if (!isTamed() && isTamingItem(heldItem)) {
            if (!player.getAbilities().instabuild) {
                heldItem.shrink(1);
            }
            if (this.random.nextFloat() < 0.45F) {
                tameBy(player);
                spawnHeartParticles(8);
                this.level().broadcastEntityEvent(this, (byte) 7);
                player.displayClientMessage(Component.literal("§d[" + getName().getString() + "] §f¡Se ha unido a tu equipo! (" + role.getDisplayName() + ")"), true);
            } else {
                spawnHeartParticles(2);
                player.displayClientMessage(Component.literal("§7[" + getName().getString() + "] Aún duda en confiar..."), true);
            }
            return InteractionResult.CONSUME;
        }

        // Equipar armadura o mejoras al inventario interno
        if (isTamed() && isOwner(player) && (heldItem.getItem() instanceof ArmorItem || heldItem.is(Items.TOTEM_OF_UNDYING))) {
            if (addItemToInventory(heldItem.copyWithCount(1))) {
                if (!player.getAbilities().instabuild) {
                    heldItem.shrink(1);
                }
                applyInventoryBonuses();
                player.displayClientMessage(Component.literal("§a[" + getName().getString() + "] Equipó " + heldItem.getHoverName().getString()), true);
                return InteractionResult.CONSUME;
            }
        }

        // Alternar modo de seguimiento / esperar / patrullar
        if (isTamed() && isOwner(player)) {
            FollowMode nextMode = getFollowMode().next();
            setFollowMode(nextMode);
            setSitting(nextMode == FollowMode.STAY);
            this.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7F, 1.2F);
            player.displayClientMessage(Component.literal("§b[" + getName().getString() + "] §fModo: §e" + nextMode.getLabel()), true);
            return InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    private boolean isTamingItem(ItemStack stack) {
        return switch (this.role) {
            case MELEE_BALANCED, MELEE_STRENGTH, MELEE_SPEED -> stack.getItem() instanceof SwordItem || stack.is(Items.IRON_INGOT);
            case RANGED_PROJECTILE -> stack.is(Items.ARROW) || stack.is(Items.BOW);
            case SUPPORT_HEALER -> stack.is(Items.GOLDEN_APPLE) || stack.is(Items.COOKIE);
        };
    }

    private boolean addItemToInventory(ItemStack stack) {
        for (int i = 0; i < companionInventory.getContainerSize(); i++) {
            if (companionInventory.getItem(i).isEmpty()) {
                companionInventory.setItem(i, stack);
                return true;
            }
        }
        return false;
    }

    private void applyInventoryBonuses() {
        double bonusHealth = 0.0D;
        double bonusDamage = 0.0D;
        for (int i = 0; i < companionInventory.getContainerSize(); i++) {
            ItemStack item = companionInventory.getItem(i);
            if (item.getItem() instanceof ArmorItem) {
                bonusHealth += 4.0D;
            } else if (item.is(Items.TOTEM_OF_UNDYING)) {
                bonusDamage += 3.0D;
            }
        }
        // Modificadores permanentes: suman a las estadisticas propias de cada personaje
        // (antes se sobrescribia la vida/dano base con 20/4 y se perdian sus stats).
        var healthAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.addOrReplacePermanentModifier(
                    new AttributeModifier(BONUS_HEALTH_ID, bonusHealth, AttributeModifier.Operation.ADD_VALUE));
            this.heal(4.0F);
        }
        var damageAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damageAttr != null) {
            damageAttr.addOrReplacePermanentModifier(
                    new AttributeModifier(BONUS_DAMAGE_ID, bonusDamage, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    public void tameBy(Player player) {
        setOwnerUuid(player.getUUID());
        setFollowMode(FollowMode.FOLLOW);
        setSitting(false);
        this.setTarget(null);
    }

    public boolean isTamed() {
        return getOwnerUuid().isPresent();
    }

    public boolean isOwner(Player player) {
        return getOwnerUuid().map(uuid -> uuid.equals(player.getUUID())).orElse(false);
    }

    public Optional<UUID> getOwnerUuid() {
        return this.entityData.get(OWNER_UUID);
    }

    public void setOwnerUuid(@Nullable UUID uuid) {
        this.entityData.set(OWNER_UUID, Optional.ofNullable(uuid));
    }

    public Optional<Player> getOwnerPlayer() {
        return getOwnerUuid().map(uuid -> this.level().getPlayerByUUID(uuid));
    }

    public FollowMode getFollowMode() {
        return FollowMode.byId(this.entityData.get(FOLLOW_MODE_ID));
    }

    public void setFollowMode(FollowMode mode) {
        this.entityData.set(FOLLOW_MODE_ID, mode.getId());
    }

    public boolean isSitting() {
        return this.entityData.get(IS_SITTING);
    }

    public void setSitting(boolean sitting) {
        this.entityData.set(IS_SITTING, sitting);
        if (sitting) {
            this.getNavigation().stop();
        }
    }

    public boolean isAttackingAnim() {
        return this.entityData.get(IS_ATTACKING);
    }

    public void setAttackingAnim(boolean attacking) {
        this.entityData.set(IS_ATTACKING, attacking);
    }

    public String getAnimeSource() {
        return animeSource;
    }

    public CharacterRole getRole() {
        return role;
    }

    public String getResourceKey() {
        return resourceKey;
    }

    public SimpleContainer getCompanionInventory() {
        return companionInventory;
    }

    private void spawnHeartParticles(int count) {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.9, this.getZ(), count, 0.35, 0.35, 0.35, 0.02);
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.getEntity() instanceof Player player && isOwner(player)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        getOwnerUuid().ifPresent(uuid -> tag.putUUID("OwnerUUID", uuid));
        tag.putInt("FollowMode", getFollowMode().getId());
        tag.putBoolean("IsSitting", isSitting());
        tag.put("CompanionInventory", companionInventory.createTag(this.registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("OwnerUUID")) {
            setOwnerUuid(tag.getUUID("OwnerUUID"));
        }
        if (tag.contains("FollowMode")) {
            setFollowMode(FollowMode.byId(tag.getInt("FollowMode")));
        }
        setSitting(tag.getBoolean("IsSitting"));
        if (tag.contains("CompanionInventory")) {
            companionInventory.fromTag(tag.getList("CompanionInventory", 10), this.registryAccess());
            applyInventoryBonuses();
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main_controller", 5, state -> {
            if (isSitting()) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation." + resourceKey + ".sit"));
            }
            if (isAttackingAnim()) {
                return state.setAndContinue(RawAnimation.begin().thenPlay("animation." + resourceKey + ".attack"));
            }
            if (state.isMoving()) {
                String moveAnim = this.getDeltaMovement().horizontalDistanceSqr() > 0.04D ? "run" : "walk";
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation." + resourceKey + "." + moveAnim));
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation." + resourceKey + ".idle"));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }

    private static class FollowOwnerGoal extends Goal {
        private final AnimeCharacterBaseEntity companion;
        private final double speedModifier;
        private final float stopDistance;
        private final float teleportDistance;
        private LivingEntity owner;

        public FollowOwnerGoal(AnimeCharacterBaseEntity companion, double speedModifier, float stopDistance, float teleportDistance) {
            this.companion = companion;
            this.speedModifier = speedModifier;
            this.stopDistance = stopDistance;
            this.teleportDistance = teleportDistance;
        }

        @Override
        public boolean canUse() {
            if (!companion.isTamed() || companion.isSitting() || companion.getFollowMode() != FollowMode.FOLLOW) {
                return false;
            }
            LivingEntity potentialOwner = companion.getOwnerPlayer().orElse(null);
            if (potentialOwner == null) {
                return false;
            }
            if (companion.distanceToSqr(potentialOwner) < stopDistance * stopDistance) {
                return false;
            }
            this.owner = potentialOwner;
            return true;
        }

        @Override
        public void start() {
            companion.getNavigation().moveTo(owner, speedModifier);
        }

        @Override
        public void tick() {
            companion.getLookControl().setLookAt(owner, 10.0F, (float) companion.getMaxHeadXRot());
            double distSqr = companion.distanceToSqr(owner);
            if (distSqr >= teleportDistance * teleportDistance) {
                companion.moveTo(owner.getX(), owner.getY(), owner.getZ(), companion.getYRot(), companion.getXRot());
                companion.getNavigation().stop();
            } else if (distSqr > stopDistance * stopDistance) {
                companion.getNavigation().moveTo(owner, speedModifier);
            } else {
                companion.getNavigation().stop();
            }
        }
    }
}
