package com.example.demonmod.event;

import com.example.demonmod.DemonMod;
import com.example.demonmod.entity.LuciferEntity;
import com.example.demonmod.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = DemonMod.MODID)
public class LuciferRitualManager {

    private static class Ritual {
        final ResourceKey<Level> dimension;
        final Vec3 center;
        int ticksLeft = 40;

        Ritual(ResourceKey<Level> dimension, Vec3 center) {
            this.dimension = dimension;
            this.center = center;
        }
    }

    private static final List<Ritual> ACTIVE_RITUALS = new ArrayList<>();

    public static void startRitual(ServerLevel level, Vec3 pos) {
        ACTIVE_RITUALS.add(new Ritual(level.dimension(), pos));
        level.playSound(null, pos.x, pos.y, pos.z,
                SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 1.5F, 0.6F);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ACTIVE_RITUALS.isEmpty()) return;

        MinecraftServer server = event.getServer();
        Iterator<Ritual> iterator = ACTIVE_RITUALS.iterator();

        while (iterator.hasNext()) {
            Ritual ritual = iterator.next();
            ServerLevel level = server.getLevel(ritual.dimension);
            if (level == null) {
                iterator.remove();
                continue;
            }

            double progress = (40 - ritual.ticksLeft) / 40.0;
            double radius = 3.2 * (1.0 - progress) + 0.3;
            double height = progress * 3.5;

            for (int arm = 0; arm < 3; arm++) {
                double angle = progress * Math.PI * 6.0 + (arm * (Math.PI * 2.0 / 3.0));
                double px = ritual.center.x + Math.cos(angle) * radius;
                double pz = ritual.center.z + Math.sin(angle) * radius;
                double py = ritual.center.y + 0.2 + height;

                level.sendParticles(ParticleTypes.FLAME, px, py, pz, 2, 0.05, 0.05, 0.05, 0.01);
                level.sendParticles(ParticleTypes.DRAGON_BREATH, px, py, pz, 1, 0.05, 0.05, 0.05, 0.01);
            }

            ritual.ticksLeft--;

            if (ritual.ticksLeft <= 0) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(ritual.center);
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }

                LuciferEntity lucifer = ModEntities.LUCIFER.get().create(level);
                if (lucifer != null) {
                    lucifer.moveTo(ritual.center.x, ritual.center.y, ritual.center.z, 0, 0);
                    level.addFreshEntity(lucifer);
                }

                level.playSound(null, ritual.center.x, ritual.center.y, ritual.center.z,
                        SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 2.0F, 0.8F);

                iterator.remove();
            }
        }
    }
}
