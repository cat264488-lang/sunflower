package com.example.examplemod.entity;

import java.util.List;

import com.example.examplemod.registry.ModEffects;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

/** Отруйна зона пшениці: ~пів блока завширшки, існує 2 секунди; контакт = "шкода з часом" на 5 секунд. */
public class PoisonZone extends Entity {
    public static final int LIFETIME = 40;
    public static final double RADIUS = 0.5D;

    public PoisonZone(EntityType<? extends PoisonZone> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            for (int i = 0; i < 2; i++) {
                level().addParticle(new DustParticleOptions(new Vector3f(0.35F, 0.85F, 0.2F), 1.2F),
                        getX() + (random.nextDouble() - 0.5D) * RADIUS * 2.0D, getY() + 0.1D + random.nextDouble() * 0.6D,
                        getZ() + (random.nextDouble() - 0.5D) * RADIUS * 2.0D, 0.0D, 0.02D, 0.0D);
            }
            if (tickCount % 4 == 0) {
                level().addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 0.3D, getZ(), 0.0D, 0.02D, 0.0D);
            }
            return;
        }
        if (tickCount >= LIFETIME) {
            discard();
            return;
        }
        AABB box = new AABB(getX() - RADIUS, getY() - 0.1D, getZ() - RADIUS, getX() + RADIUS, getY() + 1.2D, getZ() + RADIUS);
        List<Player> players = level().getEntitiesOfClass(Player.class, box);
        for (LivingEntity e : players) {
            e.addEffect(new MobEffectInstance(ModEffects.WHEAT_BLIGHT.get(), 100, 0));
        }
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
