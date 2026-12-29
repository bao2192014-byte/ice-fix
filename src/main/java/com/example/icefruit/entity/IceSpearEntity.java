package com.example.icefruit.entity;

import com.example.icefruit.ability.Combat;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class IceSpearEntity extends IceProjectile {
    public IceSpearEntity(EntityType<? extends IceSpearEntity> type, Level level) { super(type, level); }

    @Override protected int lifetime() { return 40; }

    @Override
    protected void serverTick(ServerPlayer owner, Vec3 from, Vec3 to) {
        ServerLevel level = (ServerLevel) level();
        LivingEntity target = firstHit(owner, from, to, 0.9);
        Combat.particles(level, ParticleTypes.SNOWFLAKE, from, 10, 0.2, 0.02);

        if (target != null) {
            if (Combat.damage(owner, target, level.damageSources().indirectMagic(this, owner), 6F)) {
                Combat.knock(target, getDeltaMovement(), 0.4, 0.15);
                Combat.freeze(target, 10, 0); // hit-stun
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
            shatter(level, target.getBoundingBox().getCenter());
        } else if (hitsWall(from, to)) {
            shatter(level, from);
        }
    }

    private void shatter(ServerLevel level, Vec3 at) {
        Combat.particles(level, ParticleTypes.ITEM_SNOWBALL, at, 45, 0.5, 0.2);
        level.playSound(null, at.x, at.y, at.z, ModRegistry.S_SHATTER.get(), SoundSource.PLAYERS, 0.8F, 1.5F);
        discard();
    }
}
