package com.example.icefruit.entity;

import com.example.icefruit.ability.Combat;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class IceTridentProjectile extends IceProjectile {
    public IceTridentProjectile(EntityType<? extends IceTridentProjectile> type, Level level) { super(type, level); }

    @Override protected int lifetime() { return 40; }

    @Override
    protected void serverTick(ServerPlayer owner, Vec3 from, Vec3 to) {
        ServerLevel level = (ServerLevel) level();
        Combat.particles(level, ParticleTypes.SNOWFLAKE, from, 14, 0.3, 0.03);
        LivingEntity target = firstHit(owner, from, to, 1.0);
        if (target != null) {
            if (Combat.damage(owner, target, level.damageSources().indirectMagic(this, owner), 16F)) {
                Combat.knock(target, getDeltaMovement(), 1.2, 0.4);
                Combat.freeze(target, 30, 0);
            }
            burst(level, owner, target.getBoundingBox().getCenter(), target);
        } else if (hitsWall(from, to)) {
            burst(level, owner, from, null);
        }
    }

    private void burst(ServerLevel level, ServerPlayer owner, Vec3 at, LivingEntity direct) {
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(3.0),
                e -> e != direct && Combat.canHit(owner, e))) {
            if (Combat.damage(owner, t, level.damageSources().indirectMagic(this, owner), 8F)) {
                Combat.knock(t, t.position().subtract(at), 0.8, 0.35);
                Combat.freeze(t, 20, 0);
            }
        }
        Combat.particles(level, ParticleTypes.ITEM_SNOWBALL, at, 80, 1.2, 0.3);
        Combat.particles(level, ParticleTypes.EXPLOSION, at, 3, 0.8, 0);
        level.playSound(null, at.x, at.y, at.z, ModRegistry.S_SHATTER.get(), SoundSource.PLAYERS, 1.5F, 0.9F);
        discard();
    }
}
