package com.example.icefruit.entity;

import com.example.icefruit.ability.Combat;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class IceBirdEntity extends IceProjectile {
    private static final DustParticleOptions CYAN = new DustParticleOptions(new Vector3f(0.4F, 0.9F, 1.0F), 3.0F);

    public IceBirdEntity(EntityType<? extends IceBirdEntity> type, Level level) { super(type, level); }

    @Override protected int lifetime() { return 44; }

    @Override
    protected void serverTick(ServerPlayer owner, Vec3 from, Vec3 to) {
        ServerLevel level = (ServerLevel) level();
        Combat.particles(level, CYAN, from, 40, 2.0, 0);
        Combat.particles(level, ParticleTypes.SNOWFLAKE, from, 35, 1.8, 0.05);

        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class,
                new AABB(from, to).inflate(4.0, 2.5, 4.0), e -> Combat.canHit(owner, e))) {
            if (!hit.add(t.getId())) continue; // pierces, but hits each target once
            if (Combat.damage(owner, t, level.damageSources().indirectMagic(this, owner), 18F)) {
                Combat.knock(t, getDeltaMovement(), 1.2, 0.55);
                Combat.freeze(t, 50, 0);
            }
        }
        if (hitsWall(from, to)) {
            Combat.particles(level, ParticleTypes.ITEM_SNOWBALL, from, 160, 2.5, 0.35);
            level.playSound(null, from.x, from.y, from.z, ModRegistry.S_SHATTER.get(), SoundSource.PLAYERS, 1.5F, 0.8F);
            discard();
        }
    }
}
