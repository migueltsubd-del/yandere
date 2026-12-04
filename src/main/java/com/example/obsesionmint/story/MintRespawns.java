package com.example.obsesionmint.story;

import com.example.obsesionmint.ObsesionMintMod;
import com.example.obsesionmint.entity.MintEntity;
import com.example.obsesionmint.entity.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/** Si matas a Mint... vuelve riendo, con su historia intacta (a los 10 segundos). */
@Mod.EventBusSubscriber(modid = ObsesionMintMod.MOD_ID)
public class MintRespawns {
    private record Pending(UUID owner, CompoundTag story, int[] ticksLeft) {}

    private static final List<Pending> QUEUE = new ArrayList<>();

    public static void queue(UUID owner, CompoundTag story) {
        QUEUE.add(new Pending(owner, story, new int[]{200}));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || QUEUE.isEmpty()) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        Iterator<Pending> it = QUEUE.iterator();
        while (it.hasNext()) {
            Pending p = it.next();
            if (p.ticksLeft[0] > 0) { p.ticksLeft[0]--; continue; }
            ServerPlayer player = server.getPlayerList().getPlayer(p.owner);
            if (player == null) continue; // espera a que el jugador esté conectado
            ServerLevel level = player.serverLevel();
            MintEntity mint = ModEntities.MINT.get().create(level);
            if (mint != null) {
                mint.loadStory(p.story);
                mint.moveTo(player.getX() + 2, player.getY(), player.getZ() + 2, 0F, 0F);
                level.addFreshEntity(mint);
                mint.say(player, Story.RESPAWN);
            }
            it.remove();
        }
    }
}
