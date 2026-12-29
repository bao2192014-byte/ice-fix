package com.example.icefruit.event;

import com.example.icefruit.Config;
import com.example.icefruit.IceFruitMod;
import com.example.icefruit.ability.Combat;
import com.example.icefruit.capability.IceCapability;
import com.example.icefruit.capability.IceData;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Powered-up M1: bare hand or Ice Trident, fully charged swings only. */
@Mod.EventBusSubscriber(modid = IceFruitMod.MODID)
public class MeleeEvents {
    private static boolean iceWeapon(Player p) {
        ItemStack held = p.getMainHandItem();
        return held.isEmpty() || held.is(ModRegistry.ICE_TRIDENT.get());
    }

    /** The swing charge is already reset when damage is dealt, so read it here. */
    @SubscribeEvent
    public static void swing(AttackEntityEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer player)) return;
        player.getCapability(IceCapability.ICE).ifPresent(d -> d.m1Charge = player.getAttackStrengthScale(0.5F));
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (!e.getSource().is(DamageTypes.PLAYER_ATTACK)
                || !(e.getSource().getDirectEntity() instanceof ServerPlayer player) || !iceWeapon(player)) return;
        player.getCapability(IceCapability.ICE).ifPresent(d -> {
            if (!d.hasIceFruit || d.m1Charge < 0.9F) return;
            float bonus = player.getMainHandItem().isEmpty() ? 6F : 4F;
            e.setAmount(e.getAmount() + (float) (bonus * (1 + d.mastery / 600.0) * Config.DAMAGE_MULT.get()));
            d.addMasteryXp(1);
            d.m1Target = e.getEntity().getId();
            d.m1Charge = 0;
        });
    }

    /** Runs after vanilla knockback, so the launch and the area hit are not overwritten. */
    @SubscribeEvent
    public static void followThrough(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer player)) return;
        player.getCapability(IceCapability.ICE).ifPresent(d -> {
            if (d.m1Target < 0) return;
            Entity found = player.level().getEntity(d.m1Target);
            d.m1Target = -1;
            if (found instanceof LivingEntity target) areaHit(player, d, target);
        });
    }

    private static void areaHit(ServerPlayer player, IceData d, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();
        Combat.knock(target, look, 1.0, 0.35);
        Combat.freeze(target, 8, 0);

        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class,
                target.getBoundingBox().inflate(2.5, 1.0, 2.5),
                o -> o != target && Combat.canHit(player, o) && o.distanceToSqr(player) <= 36)) {
            if (Combat.damage(player, t, level.damageSources().indirectMagic(player, player), 6F)) {
                Combat.knock(t, look, 0.8, 0.3);
            }
        }

        Vec3 at = target.getBoundingBox().getCenter();
        Combat.particles(level, ParticleTypes.SWEEP_ATTACK, at, 6, 1.2, 0);
        Combat.particles(level, ParticleTypes.SNOWFLAKE, at, 40, 0.8, 0.15);
        level.playSound(null, at.x, at.y, at.z, ModRegistry.S_SHATTER.get(), SoundSource.PLAYERS, 0.8F, 1.3F);
    }
}
