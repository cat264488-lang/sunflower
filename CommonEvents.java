package com.example.examplemod.event;

import java.util.List;

import com.example.examplemod.entity.HayBale;
import com.example.examplemod.fermebos;
import com.example.examplemod.registry.ModItems;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.TickEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;

/** Постійні ефекти броні, нічне бачення капелюха та відбиття снарядів боса матигою. */
@Mod.EventBusSubscriber(modid = fermebos.MODID)
public class CommonEvents {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }
        Player player = event.player;

        deflectBales(player);

        if (player.tickCount % 10 != 0) {
            return;
        }
        // Нагрудник - опір I, штани - швидкість I, чоботи - стрибучість I
        if (player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.WHEATITE_CHESTPLATE.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 0, true, false, true));
        }
        if (player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.WHEATITE_LEGGINGS.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, true, false, true));
        }
        if (player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.WHEATITE_BOOTS.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, 0, true, false, true));
        }
        // Капелюх боса - постійне нічне бачення (тривалість >200 тіків, щоб не мигало)
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.FIELD_GUARDIAN_HAT.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 320, 0, true, false, false));
        }
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() != EquipmentSlot.HEAD) {
            return;
        }
        boolean wasHat = event.getFrom().is(ModItems.FIELD_GUARDIAN_HAT.get());
        boolean isHat = event.getTo().is(ModItems.FIELD_GUARDIAN_HAT.get());
        if (wasHat && !isHat) {
            LivingEntity entity = event.getEntity();
            MobEffectInstance nv = entity.getEffect(MobEffects.NIGHT_VISION);
            // знімаємо лише ефект, який видав капелюх (він ambient і без часток)
            if (nv != null && nv.isAmbient() && !nv.isVisible()) {
                entity.removeEffect(MobEffects.NIGHT_VISION);
            }
        }
    }

    /** Пшенична матига: поки лежить у руці, відбиває снопи боса, що летять; відбитий снаряд зникає. */
    private static void deflectBales(Player player) {
        InteractionHand hand;
        if (player.getMainHandItem().is(ModItems.WHEAT_HOE.get())) {
            hand = InteractionHand.MAIN_HAND;
        } else if (player.getOffhandItem().is(ModItems.WHEAT_HOE.get())) {
            hand = InteractionHand.OFF_HAND;
        } else {
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        List<HayBale> bales = level.getEntitiesOfClass(HayBale.class, player.getBoundingBox().inflate(2.5D),
                b -> b.isAlive() && b.getMode() == HayBale.MODE_FLY);
        if (bales.isEmpty()) {
            return;
        }
        ItemStack hoe = player.getItemInHand(hand);
        for (HayBale bale : bales) {
            level.sendParticles(ParticleTypes.CRIT, bale.getX(), bale.getY(), bale.getZ(), 10, 0.2D, 0.2D, 0.2D, 0.2D);
            level.playSound(null, bale.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0F, 1.2F);
            bale.discard();
            hoe.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        player.swing(hand, true);
    }
}
