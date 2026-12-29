package com.example.icefruit.entity;

import com.example.icefruit.ability.Combat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Server-moved projectile with a hard TTL. Never saved to disk, so no ghosts. */
public abstract class IceProjectile extends Entity {
    private UUID ownerId;
    protected final Set<Integer> hit = new HashSet<>();

    protected IceProjectile(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    protected abstract int lifetime();

    protected abstract void serverTick(ServerPlayer owner, Vec3 from, Vec3 to);

    public void launch(ServerPlayer owner, Vec3 start, Vec3 velocity) {
        ownerId = owner.getUUID();
        setPos(start);
        setDeltaMovement(velocity);
        setYRot((float) Math.toDegrees(Math.atan2(velocity.x, velocity.z)));
        setXRot((float) Math.toDegrees(Math.atan2(velocity.y, velocity.horizontalDistance())));
        yRotO = getYRot();
        xRotO = getXRot();
    }

    /** Nearest valid target along this tick's path, with the given extra hit radius. */
    protected LivingEntity firstHit(ServerPlayer owner, Vec3 from, Vec3 to, double radius) {
        return level().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(radius + 0.3),
                        e -> {
                            AABB box = e.getBoundingBox().inflate(radius);
                            return Combat.canHit(owner, e) && (box.contains(from) || box.clip(from, to).isPresent());
                        })
                .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(from))).orElse(null);
    }

    /** Large models must not vanish when only the small entity box is off screen. */
    @Override
    public AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(6.0); }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) { return distance < 128 * 128; }

    protected boolean hitsWall(Vec3 from, Vec3 to) {
        return level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this))
                .getType() != HitResult.Type.MISS;
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 from = position();
        Vec3 to = from.add(getDeltaMovement());
        if (!level().isClientSide) {
            if (!(level().getPlayerByUUID(ownerId == null ? new UUID(0, 0) : ownerId) instanceof ServerPlayer owner)
                    || tickCount > lifetime()) {
                discard();
                return;
            }
            serverTick(owner, from, to);
            if (isRemoved()) return;
        }
        setPos(to);
    }

    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }
}
