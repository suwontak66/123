package com.example.demonmod.entity;

import com.example.demonmod.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class LuciferEntity extends Monster {

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.literal("루시퍼"),
            BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.PROGRESS
    );

    private int fireballCooldown = 80;
    private int lightningCooldown = 140;
    private boolean summonedPhase1 = false;
    private boolean summonedPhase2 = false;

    private static class PendingStrike {
        final Vec3 pos;
        int fuse = 30;
        PendingStrike(Vec3 pos) { this.pos = pos; }
    }
    private final List<PendingStrike> pendingStrikes = new ArrayList<>();

    public LuciferEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 250;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.setSecondsOnFire(4);
            Vec3 knock = living.position().subtract(this.position()).normalize().scale(1.2);
            living.push(knock.x, 0.45, knock.z);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.FLAME,
                        living.getX(), living.getY() + 1.0, living.getZ(),
                        15, 0.4, 0.4, 0.4, 0.05);
            }
        }
        return hit;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        tickPendingStrikes(serverLevel);

        if (!summonedPhase1 && this.getHealth() <= 250.0F) {
            summonedPhase1 = true;
            summonMinions(serverLevel, false);
        }
        if (!summonedPhase2 && this.getHealth() <= 120.0F) {
            summonedPhase2 = true;
            this.bossEvent.setColor(BossEvent.BossBarColor.RED);
            if (this.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
                this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.36D);
            }
            serverLevel.playSound(null, this.blockPosition(),
                    SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2.0F, 0.7F);
            summonMinions(serverLevel, true);
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) return;

        double distSq = this.distanceToSqr(target);

        if (--fireballCooldown <= 0 && distSq > 25.0D && distSq < 900.0D) {
            castSulfurBarrage(serverLevel, target);
            fireballCooldown = summonedPhase2 ? 70 : 100;
        }

        if (--lightningCooldown <= 0 && distSq < 900.0D) {
            pendingStrikes.add(new PendingStrike(target.position()));
            serverLevel.playSound(null, target.blockPosition(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.2F, 0.5F);
            lightningCooldown = summonedPhase2 ? 100 : 150;
        }
    }

    private void castSulfurBarrage(ServerLevel level, LivingEntity target) {
        Vec3 dir = target.getEyePosition().subtract(this.getEyePosition()).normalize();
        for (int i = -1; i <= 1; i++) {
            double spread = i * 0.12;
            SmallFireball orb = new SmallFireball(level, this,
                    dir.x + spread, dir.y, dir.z - spread) {
                @Override
                protected void onHitEntity(EntityHitResult result) {
                    if (!this.level().isClientSide) {
                        Entity hit = result.getEntity();
                        hit.hurt(this.damageSources().fireball(this, LuciferEntity.this), 7.0F);
                        if (hit instanceof LivingEntity living) {
                            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                        }
                    }
                }
                @Override
                protected void onHit(HitResult result) {
                    if (result.getType() == HitResult.Type.ENTITY) {
                        this.onHitEntity((EntityHitResult) result);
                    }
                    this.discard();
                }
            };
            orb.setPos(this.getX(), this.getEyeY() - 0.3, this.getZ());
            level.addFreshEntity(orb);
        }
        level.playSound(null, this.blockPosition(),
                SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5F, 0.7F);
    }

    private void tickPendingStrikes(ServerLevel level) {
        Iterator<PendingStrike> it = pendingStrikes.iterator();
        while (it.hasNext()) {
            PendingStrike strike = it.next();
            for (int i = 0; i < 12; i++) {
                double angle = (Math.PI * 2.0 / 12.0) * i;
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        strike.pos.x + Math.cos(angle) * 2.0,
                        strike.pos.y + 0.1,
                        strike.pos.z + Math.sin(angle) * 2.0,
                        1, 0, 0.05, 0, 0.01);
            }
            if (--strike.fuse <= 0) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(strike.pos);
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                AABB box = new AABB(strike.pos, strike.pos).inflate(2.5);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box)) {
                    if (e != this) {
                        e.hurt(this.damageSources().lightningBolt(), 10.0F);
                        e.setSecondsOnFire(3);
                    }
                }
                it.remove();
            }
        }
    }

    private void summonMinions(ServerLevel level, boolean midTier) {
        for (int i = 0; i < 2; i++) {
            double ox = (this.random.nextDouble() - 0.5) * 5.0;
            double oz = (this.random.nextDouble() - 0.5) * 5.0;
            Monster minion = midTier
                    ? ModEntities.MID_DEMON.get().create(level)
                    : ModEntities.LESSER_DEMON.get().create(level);
            if (minion != null) {
                minion.moveTo(this.getX() + ox, this.getY(), this.getZ() + oz, this.getYRot(), 0);
                level.addFreshEntity(minion);
                level.sendParticles(ParticleTypes.SMOKE,
                        minion.getX(), minion.getY() + 1.0, minion.getZ(),
                        20, 0.4, 0.6, 0.4, 0.05);
            }
        }
    }
}
