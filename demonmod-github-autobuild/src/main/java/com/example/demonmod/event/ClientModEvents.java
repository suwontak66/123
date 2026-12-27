package com.example.demonmod.event;

import com.example.demonmod.DemonMod;
import com.example.demonmod.entity.LesserDemonEntity;
import com.example.demonmod.entity.LuciferEntity;
import com.example.demonmod.entity.MidDemonEntity;
import com.example.demonmod.init.ModEntities;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DemonMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LESSER_DEMON.get(), ctx ->
                new HumanoidMobRenderer<LesserDemonEntity, HumanoidModel<LesserDemonEntity>>(
                        ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5F) {
                    @Override
                    public ResourceLocation getTextureLocation(LesserDemonEntity entity) {
                        return new ResourceLocation(DemonMod.MODID, "textures/entity/lesser_demon.png");
                    }
                });

        event.registerEntityRenderer(ModEntities.MID_DEMON.get(), ctx ->
                new HumanoidMobRenderer<MidDemonEntity, HumanoidModel<MidDemonEntity>>(
                        ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.6F) {
                    @Override
                    protected void scale(MidDemonEntity entity, PoseStack poseStack, float partialTick) {
                        poseStack.scale(1.15F, 1.15F, 1.15F);
                    }
                    @Override
                    public ResourceLocation getTextureLocation(MidDemonEntity entity) {
                        return new ResourceLocation(DemonMod.MODID, "textures/entity/mid_demon.png");
                    }
                });

        event.registerEntityRenderer(ModEntities.LUCIFER.get(), ctx ->
                new HumanoidMobRenderer<LuciferEntity, HumanoidModel<LuciferEntity>>(
                        ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 1.0F) {
                    @Override
                    protected void scale(LuciferEntity entity, PoseStack poseStack, float partialTick) {
                        poseStack.scale(1.8F, 1.8F, 1.8F);
                    }
                    @Override
                    public ResourceLocation getTextureLocation(LuciferEntity entity) {
                        return new ResourceLocation(DemonMod.MODID, "textures/entity/lucifer.png");
                    }
                });
    }
}
