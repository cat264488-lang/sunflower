package com.example.examplemod.entity;

import com.example.examplemod.block.WheatStatueBlock;
import com.example.examplemod.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Невидимий керівник анімації виклику боса.
 *  t 0-25   : 4 частини статуї відлітають одна від одної
 *  t 25-40  : зависають
 *  t 40-70  : злітаються в одну точку
 *  t 60-110 : з'являється туман із пшениці
 *  t 110    : з туману формується бос (див. FieldGuardian, стан SPAWN)
 * Самі частини малює клієнтський SummonRitualRenderer за формулою fragmentOffset().
 */
public class SummonRitual extends Entity {
    public static final int FRAGMENTS_END = 70;
    public static final int TOTAL = 110;
    /** Висота точки зустрічі над основою статуї. */
    public static final double MEET_HEIGHT = 2.0D;
    /** Висоти центрів частин (base, torso, arms, head) у блоках - вже з урахуванням масштабу 0.8. */
    private static final double[] CENTER_Y = {0.30D, 0.85D, 0.85D, 1.35D};
    private static final double[][] OUT_DIRS = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
    private static final double[] RISE = {0.4D, 1.0D, 0.7D, 1.6D};

    private BlockPos statuePos = BlockPos.ZERO;

    public SummonRitual(EntityType<? extends SummonRitual> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setStatuePos(BlockPos pos) {
        this.statuePos = pos;
    }

    /** Зміщення (у блоках) частини i від її початкового місця на момент t (у тіках, з дробовою частиною). */
    public static Vec3 fragmentOffset(int i, float t) {
        double ox = OUT_DIRS[i][0] * 0.7071D * 3.2D;
        double oz = OUT_DIRS[i][1] * 0.7071D * 3.2D;
        if (t <= 25.0F) {
            double e = easeOut(t / 25.0F);
            return new Vec3(ox * e, RISE[i] * e, oz * e);
        }
        Vec3 hold = new Vec3(ox, RISE[i] + Math.sin((t - 25.0F) * 0.5D) * 0.08D, oz);
        if (t <= 40.0F) {
            return hold;
        }
        double e = easeIn(Math.min(1.0F, (t - 40.0F) / 30.0F));
        Vec3 meet = new Vec3(0.0D, MEET_HEIGHT - CENTER_Y[i], 0.0D);
        return hold.add(meet.subtract(hold).scale(e));
    }

    /** Масштаб частини: під час злиття вона трохи зменшується. */
    public static float fragmentScale(float t) {
        if (t <= 40.0F) {
            return 1.0F;
        }
        return 1.0F - 0.55F * (float) easeIn(Math.min(1.0F, (t - 40.0F) / 30.0F));
    }

    /** Кут обертання частини навколо вертикальної осі (градуси). */
    public static float fragmentSpin(int i, float t) {
        float speed = t < 40.0F ? 6.0F : 6.0F + (t - 40.0F) * 1.2F;
        return t * speed * (i % 2 == 0 ? 1.0F : -1.0F);
    }

    private static double easeOut(double x) {
        return 1.0D - Math.pow(1.0D - x, 3.0D);
    }

    private static double easeIn(double x) {
        return x * x * x;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            clientEffects();
            return;
        }
        if (tickCount == 1) {
            level().playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 2.0F, 0.5F);
        } else if (tickCount == 40) {
            level().playSound(null, blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.7F);
        } else if (tickCount == FRAGMENTS_END) {
            level().playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.8F, 1.4F);
        }
        if (tickCount >= TOTAL && level() instanceof ServerLevel server) {
            FieldGuardian boss = ModEntities.FIELD_GUARDIAN.get().create(server);
            if (boss != null) {
                boss.moveTo(getX(), getY(), getZ(), getYRot(), 0.0F);
                boss.setStatuePos(statuePos);
                boss.beginSpawnAnimation();
                server.addFreshEntity(boss);
            } else {
                WheatStatueBlock.setStatueState(server, statuePos, 0);
            }
            discard();
        }
    }

    private void clientEffects() {
        Level lvl = level();
        double cx = getX();
        double cz = getZ();
        float t = tickCount;
        // іскри під час розльоту/зльоту частин
        if (t < FRAGMENTS_END) {
            for (int i = 0; i < 4; i++) {
                Vec3 o = fragmentOffset(i, t);
                lvl.addParticle(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.WHEAT)),
                        cx + o.x, getY() + CENTER_Y[i] + o.y, cz + o.z,
                        (random.nextDouble() - 0.5D) * 0.1D, 0.02D, (random.nextDouble() - 0.5D) * 0.1D);
            }
        }
        // туман із пшениці: спіралі жовтого пилу, що стискаються до центру
        if (t >= 60.0F) {
            float k = Mth.clamp((t - 60.0F) / (TOTAL - 60.0F), 0.0F, 1.0F);
            int count = 3 + (int) (k * 10.0F);
            for (int n = 0; n < count; n++) {
                double ang = random.nextDouble() * Math.PI * 2.0D + t * 0.2D;
                double r = (1.0D - k * 0.6D) * (0.4D + random.nextDouble() * 2.6D);
                double y = getY() + 0.1D + random.nextDouble() * 3.0D;
                Vector3f col = random.nextBoolean() ? new Vector3f(0.95F, 0.78F, 0.2F) : new Vector3f(0.98F, 0.9F, 0.5F);
                lvl.addParticle(new DustParticleOptions(col, 2.0F + random.nextFloat()),
                        cx + Math.cos(ang) * r, y, cz + Math.sin(ang) * r,
                        -Math.cos(ang) * 0.02D, 0.0D, -Math.sin(ang) * 0.02D);
            }
            if (t % 3 == 0) {
                lvl.addParticle(ParticleTypes.CLOUD, cx + (random.nextDouble() - 0.5D) * 2.0D, getY() + 1.0D + random.nextDouble() * 2.0D,
                        cz + (random.nextDouble() - 0.5D) * 2.0D, 0.0D, 0.01D, 0.0D);
            }
        }
        if (tickCount == FRAGMENTS_END) {
            for (int n = 0; n < 40; n++) {
                lvl.addParticle(ParticleTypes.FLASH, cx, getY() + MEET_HEIGHT, cz, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    // ------------------------------------------------------------------ дані
    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        statuePos = new BlockPos(tag.getInt("StatueX"), tag.getInt("StatueY"), tag.getInt("StatueZ"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("StatueX", statuePos.getX());
        tag.putInt("StatueY", statuePos.getY());
        tag.putInt("StatueZ", statuePos.getZ());
    }
}
