package com.example.obsesionmint.entity;

import com.example.obsesionmint.ObsesionMintMod;
import com.example.obsesionmint.item.ModItems;
import com.example.obsesionmint.story.HouseBuilder;
import com.example.obsesionmint.story.Mission;
import com.example.obsesionmint.story.MintRespawns;
import com.example.obsesionmint.story.Story;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

import org.jetbrains.annotations.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * Mint: una compañera que te quiere demasiado.
 *
 * Qué hace (todo está comentado abajo):
 *  - Primer clic derecho: te adopta como su "persona", construye una casa y se queda cerca de ella.
 *  - Cada día pide una misión (ver Story.java). Se la entregas con clic derecho sosteniendo los objetos.
 *  - Reacciona a lo que llevas en la mano, a que te alejes, a que vuelvas, a que duermas,
 *    a tus mascotas y a otros jugadores (celos).
 *  - Si no cumples la misión a tiempo, se enfada. Si la matas, vuelve riéndose.
 */
public class MintEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> OUTFIT =
            SynchedEntityData.defineId(MintEntity.class, EntityDataSerializers.INT);

    // ---- Estado de la historia (se guarda en el mundo) ----
    @Nullable private UUID owner;
    @Nullable private BlockPos home;
    @Nullable private BlockPos barrel;
    private int day = 1;
    private int delivered = 0;             // cuántos objetos de la misión ya entregaste
    private long missionStart = 0;         // cuándo empezó la misión (para el límite de tiempo)
    private boolean announced = false;     // ¿ya te dijo la misión de hoy?
    private boolean finished = false;      // ¿terminó la historia?

    // ---- Temporizadores (no se guardan) ----
    private long lastTalk = -1000;
    private long lastFarMsg = -10000;
    private long lastJealous = -10000;
    private long lastPets = -10000;
    private boolean wasFar = false;
    private boolean sleepWatched = false;
    private boolean petKillSaid = false;

    public MintEntity(EntityType<? extends MintEntity> type, Level level) {
        super(type, level);
        this.setCustomName(Component.literal("Mint"));
        this.setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OUTFIT, 0);
    }

    public int getOutfit() {
        return this.entityData.get(OUTFIT);
    }

    // ================================================================ IA

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(2, new ChopTreeGoal(this));
        this.goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 1.0));   // vuelve a casa
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        // Desde el día 2 ataca a las mascotas domesticadas de su persona (interruptor en ObsesionMintMod).
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, TamableAnimal.class, 10, true, false,
                e -> ObsesionMintMod.KILL_PETS && day >= 2 && owner != null
                        && e instanceof TamableAnimal pet && pet.isTame() && owner.equals(pet.getOwnerUUID())));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!petKillSaid && target instanceof TamableAnimal && getOwnerPlayer() != null) {
            petKillSaid = true;
            say(getOwnerPlayer(), Story.KILLED_PET);
        }
        return super.doHurtTarget(target);
    }

    /** ¿Debe estar cortando árboles ahora? (solo cuando la misión pide troncos). */
    public boolean isChoppingTime() {
        Mission m = Story.missionFor(day);
        return m != null && m.isLogMission() && delivered < m.count() && !level().isClientSide;
    }

    // ================================================================ Comportamiento cada tick

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || owner == null || this.tickCount % 10 != 0) return;  // 2 veces por segundo

        Player player = getOwnerPlayer();
        if (player == null) return;
        long now = level().getGameTime();
        double distHome = home == null ? 0 : Math.sqrt(home.distSqr(player.blockPosition()));

        // 1) Anunciar la misión del día cuando estás cerca
        if (!announced && !finished && distanceTo(player) < 12) {
            Mission m = Story.missionFor(day);
            if (m != null) {
                say(player, "[Día " + day + "] " + m.text());
                announced = true;
                missionStart = now;
            }
        }

        // 2) Lejos de casa / volver a casa
        if (home != null) {
            if (distHome > 64 && now - lastFarMsg > 1200) {
                say(player, Story.FAR_AWAY);
                lastFarMsg = now;
                wasFar = true;
            } else if (wasFar && distHome < 12) {
                say(player, Story.BACK_HOME);
                wasFar = false;
            }
        }

        // 3) Mirarte dormir
        if (player.isSleeping() && distanceTo(player) < 24) {
            this.getNavigation().moveTo(player, 0.9);
            this.getLookControl().setLookAt(player, 30F, 30F);
            if (!sleepWatched) {
                sleepWatched = true;
                say(player, Story.WATCHING_SLEEP);
            }
            // Misión final: dormir en su casa
            Mission m = Story.missionFor(day);
            if (m != null && m.isSleepMission() && home != null && distHome < 20) {
                finishMission(player);
            }
        } else {
            sleepWatched = false;
        }

        // 4) Reacción a lo que llevas en la mano (solo si estás cerca)
        if (distanceTo(player) < 6) {
            String line = Story.reactionTo(player.getMainHandItem());
            if (line != null) trySay(player, line, 400);
        }

        // 5) Celos: otros jugadores cerca (multijugador)
        if (now - lastJealous > 600) {
            for (Player other : level().players()) {
                if (!other.getUUID().equals(owner) && !other.isSpectator() && other.distanceTo(this) < 8) {
                    say(other, Story.STRANGER);
                    say(player, Story.JEALOUS);
                    lastJealous = now;
                    break;
                }
            }
        }

        // 6) Tus mascotas
        if (now - lastPets > 2400) {
            List<TamableAnimal> pets = level().getEntitiesOfClass(TamableAnimal.class,
                    getBoundingBox().inflate(10), p -> p.isTame() && owner.equals(p.getOwnerUUID()));
            if (!pets.isEmpty()) {
                say(player, Story.PETS);
                lastPets = now;
            }
        }

        // 7) Misión atrasada (más de 2 días de juego) -> se enfada
        Mission m = Story.missionFor(day);
        if (announced && m != null && !m.isSleepMission() && now - missionStart > 48000) {
            say(player, Story.OVERDUE);
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 120));
            missionStart = now;
        }
    }

    // ================================================================ Interacción (clic derecho)

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (level().isClientSide) return InteractionResult.SUCCESS;
        ServerLevel level = (ServerLevel) level();
        ItemStack held = player.getItemInHand(hand);

        // Primera vez: te adopta y construye la casa
        if (owner == null) {
            adopt(player, level);
            return InteractionResult.CONSUME;
        }
        // Otra persona
        if (!player.getUUID().equals(owner)) {
            say(player, Story.STRANGER);
            return InteractionResult.CONSUME;
        }

        Mission m = Story.missionFor(day);

        // Entregar objetos de la misión
        if (!held.isEmpty() && m != null && m.accepts(held)) {
            int n = Math.min(held.getCount(), m.count() - delivered);
            if (!player.getAbilities().instabuild) held.shrink(n);
            delivered += n;
            if (delivered >= m.count()) {
                finishMission(player);
            } else {
                say(player, "Gracias... Aún faltan " + (m.count() - delivered) + ".");
            }
            return InteractionResult.CONSUME;
        }

        // Cambiar atuendo (desde el día 4): Shift + clic con la mano vacía
        if (held.isEmpty() && player.isShiftKeyDown() && day >= 4) {
            this.entityData.set(OUTFIT, (getOutfit() + 1) % 2);
            say(player, "¿Te gusta así?");
            return InteractionResult.CONSUME;
        }

        // Si no, charla
        say(player, Story.CHAT[this.random.nextInt(Story.CHAT.length)]);
        return InteractionResult.CONSUME;
    }

    private void adopt(Player player, ServerLevel level) {
        this.owner = player.getUUID();
        // La casa se construye 7 bloques frente a ti
        Direction dir = player.getDirection();
        BlockPos center = player.blockPosition().relative(dir, 8);
        BlockPos corner = center.offset(-3, 0, -3);
        this.barrel = HouseBuilder.build(level, corner);
        this.home = corner.offset(3, 0, 3);
        this.restrictTo(home, 14);
        this.moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0F, 0F);
        this.getNavigation().stop();
        this.missionStart = level.getGameTime();
        say(player, Story.HELLO);
    }

    /** Misión cumplida: pasa al siguiente día, da regalos y desbloquea cosas. */
    private void finishMission(Player player) {
        day++;
        delivered = 0;
        announced = false;
        missionStart = level().getGameTime();
        petKillSaid = false;

        if (day > Story.FINAL_DAY) {
            finished = true;
            say(player, Story.ENDING);
            return;
        }
        say(player, "Gracias, mi amor. Mañana será un día aún mejor... Te dejé el desayuno.");
        spawnAtLocation(new ItemStack(ModItems.BREAKFAST.get(), 2));
        if (day == 4) {
            spawnAtLocation(new ItemStack(ModItems.PLUSH.get()));   // regalo: peluche lobo-gato
            say(player, Story.OUTFIT_UNLOCKED);
        }
    }

    // ================================================================ Utilidades

    @Nullable
    public Player getOwnerPlayer() {
        return owner == null ? null : level().getPlayerByUUID(owner);
    }

    /** Mint habla en el chat. */
    public void say(@Nullable Player player, String text) {
        if (player == null) return;
        player.sendSystemMessage(Component.literal("<Mint> ").withStyle(ChatFormatting.AQUA)
                .append(Component.literal(text).withStyle(ChatFormatting.WHITE)));
        lastTalk = level().getGameTime();
    }

    private void trySay(Player player, String text, int cooldownTicks) {
        if (level().getGameTime() - lastTalk > cooldownTicks) say(player, text);
    }

    /** Guarda un objeto en su barril (si el barril no existe, lo suelta al suelo). */
    public void stash(ItemStack stack) {
        ItemStack rest = stack;
        if (barrel != null && level().getBlockEntity(barrel) instanceof BarrelBlockEntity container) {
            rest = HopperBlockEntity.addItem(null, container, stack, null);
        }
        if (!rest.isEmpty()) spawnAtLocation(rest);
    }

    // ================================================================ Muerte: vuelve riendo

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide && owner != null) {
            CompoundTag story = new CompoundTag();
            saveStory(story);
            MintRespawns.queue(owner, story);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;   // nunca desaparece sola
    }

    // ================================================================ Guardar / cargar

    public void saveStory(CompoundTag tag) {
        if (owner != null) tag.putUUID("Owner", owner);
        if (home != null) tag.putLong("Home", home.asLong());
        if (barrel != null) tag.putLong("Barrel", barrel.asLong());
        tag.putInt("Day", day);
        tag.putInt("Delivered", delivered);
        tag.putLong("MissionStart", missionStart);
        tag.putBoolean("Announced", announced);
        tag.putBoolean("Finished", finished);
        tag.putInt("Outfit", getOutfit());
    }

    public void loadStory(CompoundTag tag) {
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        home = tag.contains("Home") ? BlockPos.of(tag.getLong("Home")) : null;
        barrel = tag.contains("Barrel") ? BlockPos.of(tag.getLong("Barrel")) : null;
        day = Math.max(1, tag.getInt("Day"));
        delivered = tag.getInt("Delivered");
        missionStart = tag.getLong("MissionStart");
        announced = tag.getBoolean("Announced");
        finished = tag.getBoolean("Finished");
        this.entityData.set(OUTFIT, tag.getInt("Outfit"));
        if (home != null) this.restrictTo(home, 14);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        saveStory(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        loadStory(tag);
    }

    // ================================================================ Sonidos

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }
}
