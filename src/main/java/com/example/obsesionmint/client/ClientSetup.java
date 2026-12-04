package com.example.obsesionmint.client;

import com.example.obsesionmint.ObsesionMintMod;
import com.example.obsesionmint.entity.MintEntity;
import com.example.obsesionmint.entity.ModEntities;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ObsesionMintMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MINT.get(), MintRenderer::new);
    }

    /** Modelo de jugador (con capas de pelo/ropa) + una textura por cada atuendo. */
    public static class MintRenderer extends HumanoidMobRenderer<MintEntity, HumanoidModel<MintEntity>> {
        private static final ResourceLocation[] OUTFITS = {
                new ResourceLocation(ObsesionMintMod.MOD_ID, "textures/entity/mint.png"),
                new ResourceLocation(ObsesionMintMod.MOD_ID, "textures/entity/mint_outfit2.png")
        };

        public MintRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(MintEntity mint) {
            return OUTFITS[Math.floorMod(mint.getOutfit(), OUTFITS.length)];
        }
    }
}
