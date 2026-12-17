package com.example.examplemod.entity;

import com.example.examplemod.registry.ModEntities;
import com.example.examplemod.registry.ModItems;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Сніп сіна - снаряд боса.
 *  FLY       - летить по прямій у гравця;
 *  LANDED    - (лише 2 фаза) промахнувся й упав на землю; гравець може його зламати;
 *  RETURNING - (лише 2 фаза) якщо сніп не зламали - він летить до боса і лікує його.
 */
public class HayBale extends ThrowableItemProjectile {
    public static final int MODE_FLY = 0;
    public static final int MODE_LANDED = 1;
    public static final int MODE_RETURNING = 2;

    private static final EntityDataAccessor<Integer> DATA_MODE = SynchedEntityData.defineId(HayBale.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_POISON = SynchedEntityData.defineId(HayBale.class, EntityDataSerializers.BOOLEAN);

    /** Скільки здоров'я повертає один незламаний сніп. */
    public static final float HEAL_AMOUNT = 8.0F;
    private static final int LANDED_TIME = 50; // 2,5 с на те, щоб зламати сніп

    private float damage = 2.0F;
    private int landedTicks = 0;

    public HayBale(EntityType<? extends HayBale> type, Level level) {
        super(type, level);
    }

    public HayBale(Level level, LivingEntity owner, boolean phase2) {
        super(ModEntities.HAY_BALE.get(), owner, level);
        this.damage = phase2 ? 3.0F : 2.0F; // у 2 фазі всі атаки +1 шкоди
        this.entityData.set(DATA_POISON, phase2);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_MODE, MODE_FLY);
        this.entityData.define(DATA_POISON, false);
    }

    public int getMode() {
        return this.entityData.get(DATA_MODE);
    }

    public boolean isPoison() {
        return this.entityData.get(DATA_POISON);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.HAY_SHEAF.get();
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(isPoison() ? ModItems.POISON_HAY_SHEAF.get() : ModItems.HAY_SHEAF.get());
    }

    @Override
    protected float getGravity() {
        return 0.0F; // летить прямо
    }

    @Override
    public boolean isPickable() {
        return true; // по снопу можна бити
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity instanceof Player && super.canHitEntity(entity);
    }

    // ------------------------------------------------------------------ тік
    @Override
    public void tick() {
        int mode = getMode();
        if (mode == MODE_FLY) {
            super.tick();
            if (!level().isClientSide && tickCount > 100) {
                onMissed(position());
            }
            return;
        }
        baseTick();
        setDeltaMovement(Vec3.ZERO);
        if (mode == MODE_LANDED) {
            landedTicks++;
            if (level().isClientSide) {
                level().addParticle(ParticleTypes.HAPPY_VILLAGER, getX() + (random.nextDouble() - 0.5D) * 0.6D,
                        getY() + 0.3D, getZ() + (random.nextDouble() - 0.5D) * 0.6D, 0.0D, 0.02D, 0.0D);
            } else if (landedTicks >= LANDED_TIME) {
                this.entityData.set(DATA_MODE, MODE_RETURNING);
            }
            return;
        }
        // RETURNING
        Entity owner = getOwner();
        if (!(owner instanceof FieldGuardian boss) || !boss.isAlive()) {
            if (!level().isClientSide) {
                discard();
            }
            return;
        }
        Vec3 target = boss.position().add(0.0D, boss.getBbHeight() * 0.5D, 0.0D);
        Vec3 delta = target.subtract(position());
        if (delta.length() < 1.6D) {
            if (!level().isClientSide) {
                boss.healFromBale(HEAL_AMOUNT);
                discard();
            }
            return;
        }
        Vec3 step = delta.normalize().scale(0.55D);
        setPos(getX() + step.x, getY() + step.y, getZ() + step.z);
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.3D, getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    private void onMissed(Vec3 where) {
        if (isPoison()) {
            // 2 фаза: сніп падає на землю - можна зламати, інакше повернеться до боса й вилікує його
            setPos(where.x, where.y, where.z);
            setDeltaMovement(Vec3.ZERO);
            this.entityData.set(DATA_MODE, MODE_LANDED);
            landedTicks = 0;
        } else {
            burst();
            discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (!level().isClientSide && getMode() == MODE_FLY) {
            Vec3 loc = result.getLocation();
            onMissed(new Vec3(loc.x, Math.max(loc.y, result.getBlockPos().getY() + 1.0D), loc.z));
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (level().isClientSide || getMode() != MODE_FLY) {
            return;
        }
        Entity target = result.getEntity();
        if (target.hurt(damageSources().thrown(this, getOwner()), damage)) {
            if (isPoison() && target instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 20, 0)); // отруєння 1 с
            }
        }
        burst();
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        if (!level().isClientSide) {
            burst();
            discard();
        }
        return true;
    }

    /** Знищення снопа: частки й звук. */
    public void burst() {
        if (level() instanceof ServerLevel server) {
            server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, getItem()),
                    getX(), getY() + 0.3D, getZ(), 14, 0.3D, 0.3D, 0.3D, 0.05D);
            server.playSound(null, blockPosition(), SoundEvents.GRASS_BREAK, SoundSource.HOSTILE, 1.0F, 1.0F);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }
}
