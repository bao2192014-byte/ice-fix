package com.example.icefruit.item;

import com.example.icefruit.capability.IceCapability;
import com.example.icefruit.entity.IceTridentProjectile;
import com.example.icefruit.registry.ModRegistry;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/** Bound to the fruit: melee with M1, hold and release M2 to throw. It never leaves the hand. */
public class IceTridentItem extends Item {
    private static final UUID REACH_ID = UUID.fromString("b8d3f1a2-6c4e-4f0a-9a57-1e2d3c4b5a69");

    public IceTridentItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot != EquipmentSlot.MAINHAND) return super.getDefaultAttributeModifiers(slot);
        return ImmutableMultimap.<Attribute, AttributeModifier>builder()
                .put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID,
                        "Weapon modifier", 9.0, AttributeModifier.Operation.ADDITION))
                .put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID,
                        "Weapon modifier", -2.4, AttributeModifier.Operation.ADDITION))
                .put(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(REACH_ID,
                        "Trident reach", 1.5, AttributeModifier.Operation.ADDITION))
                .build();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.SPEAR; }

    @Override
    public int getUseDuration(ItemStack stack) { return 72000; }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
        if (!(user instanceof ServerPlayer player) || getUseDuration(stack) - timeLeft < 8) return;
        if (!player.getCapability(IceCapability.ICE).map(d -> d.hasIceFruit).orElse(false)) return;
        Vec3 dir = player.getLookAngle();
        IceTridentProjectile trident = new IceTridentProjectile(ModRegistry.TRIDENT_THROW.get(), level);
        trident.launch(player, player.getEyePosition().add(dir), dir.scale(2.6));
        level.addFreshEntity(trident);
        level.playSound(null, player.blockPosition(), ModRegistry.S_SPEAR.get(), SoundSource.PLAYERS, 1.5F, 0.7F);
        player.getCooldowns().addCooldown(this, 60);
    }

    /** Blocks the drop key. */
    @Override
    public boolean onDroppedByPlayer(ItemStack item, Player player) { return false; }

    /** Disappears from anyone who has no fruit, for example after taking it from a chest. */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && entity instanceof ServerPlayer player
                && !player.getCapability(IceCapability.ICE).map(d -> d.hasIceFruit).orElse(false)) {
            stack.setCount(0);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.icefruit.trident"));
    }
}
