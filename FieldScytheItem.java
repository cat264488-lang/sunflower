package com.example.examplemod.item;

import java.util.List;

import javax.annotation.Nullable;

import com.example.examplemod.Config;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Особлива коса.
 *  Звичайна форма: 5 од. шкоди. Отруйна форма: 7 од. шкоди + отруєння 3 с.
 *  Перемикання форм: Shift+R (клієнт відправляє команду /fermebos toggle_scythe).
 *  Особлива атака: утримувати ПКМ 2 секунди й відпустити - широкий удар (вперед 3, завширшки 5 блоків).
 */
public class FieldScytheItem extends Item {
    public static final String TAG_POISON = "Poison";
    public static final int CHARGE_TICKS = 40; // 2 секунди

    public FieldScytheItem(Properties properties) {
        super(properties.durability(2031).rarity(Rarity.EPIC));
    }

    public static boolean isPoison(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(TAG_POISON);
    }

    public static void setPoison(ItemStack stack, boolean poison) {
        stack.getOrCreateTag().putBoolean(TAG_POISON, poison);
    }

    // ------------------------------------------------------------ характеристики
    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) {
            return ImmutableMultimap.of();
        }
        // Базова шкода гравця = 1, тому +4 -> 5 одиниць, +6 -> 7 одиниць.
        double bonus = isPoison(stack) ? 6.0D : 4.0D;
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.put(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", bonus, AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED,
                new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.6D, AttributeModifier.Operation.ADDITION));
        return builder.build();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (isPoison(stack)) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), attacker);
        }
        stack.hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return enchantment.category == EnchantmentCategory.WEAPON || enchantment.category == EnchantmentCategory.BREAKABLE;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(isPoison(stack) ? "tooltip.fermebos.scythe.poison" : "tooltip.fermebos.scythe.normal"));
        tooltip.add(Component.translatable("tooltip.fermebos.scythe.toggle"));
        tooltip.add(Component.translatable("tooltip.fermebos.scythe.special"));
    }

    // ------------------------------------------------------------ особлива атака
    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        int used = getUseDuration(stack) - remaining;
        if (level instanceof ServerLevel server) {
            if (used < CHARGE_TICKS && used % 4 == 0) {
                Vector3f color = isPoison(stack) ? new Vector3f(0.45F, 0.9F, 0.25F) : new Vector3f(0.95F, 0.8F, 0.2F);
                server.sendParticles(new DustParticleOptions(color, 1.0F),
                        entity.getX(), entity.getY() + 1.0D, entity.getZ(), 4, 0.5D, 0.5D, 0.5D, 0.0D);
            } else if (used == CHARGE_TICKS) {
                server.playSound(null, entity.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 0.6F);
            }
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        int used = getUseDuration(stack) - remaining;
        if (used < CHARGE_TICKS || !(entity instanceof Player player) || !(level instanceof ServerLevel server)) {
            return;
        }
        sweep(server, player, stack);
        player.getCooldowns().addCooldown(this, Config.SPECIAL_COOLDOWN_SECONDS.get() * 20);
        player.swing(player.getUsedItemHand(), true);
        stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
    }

    private void sweep(ServerLevel level, Player player, ItemStack stack) {
        boolean poison = isPoison(stack);
        float damage = (float) (Config.SPECIAL_DAMAGE.get() + (poison ? 2.0D : 0.0D));

        Vec3 look = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (look.lengthSqr() < 1.0E-4D) {
            look = new Vec3(0.0D, 0.0D, 1.0D);
        }
        look = look.normalize();
        Vec3 side = new Vec3(-look.z, 0.0D, look.x);

        AABB box = player.getBoundingBox().inflate(6.0D, 2.5D, 6.0D);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive() && !e.isAlliedTo(player));
        for (LivingEntity target : targets) {
            Vec3 rel = target.position().subtract(player.position());
            double forward = rel.dot(look);
            double lateral = rel.dot(side);
            double half = target.getBbWidth() / 2.0D;
            // вперед - 3 блоки, ширина - 5 блоків (±2.5)
            if (forward >= -0.5D && forward <= 3.0D + half && Math.abs(lateral) <= 2.5D + half && Math.abs(rel.y) < 2.5D) {
                if (target.hurt(level.damageSources().playerAttack(player), damage)) {
                    target.knockback(0.6D, -look.x, -look.z);
                    if (poison) {
                        target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), player);
                    }
                }
            }
        }

        // візуальний ефект широкого удару
        Vec3 base = player.position().add(0.0D, 1.0D, 0.0D);
        for (int i = -2; i <= 2; i++) {
            Vec3 p = base.add(look.scale(2.0D - Math.abs(i) * 0.25D)).add(side.scale(i * 1.0D));
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            if (poison) {
                level.sendParticles(new DustParticleOptions(new Vector3f(0.4F, 0.9F, 0.2F), 1.2F),
                        p.x, p.y, p.z, 6, 0.3D, 0.3D, 0.3D, 0.0D);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2F, 0.8F);
    }
}
