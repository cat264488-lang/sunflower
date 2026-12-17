package com.example.examplemod.entity;

import java.util.List;

import javax.annotation.Nullable;

import com.example.examplemod.block.WheatStatueBlock;
import com.example.examplemod.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Бос "Охоронець поля".
 *
 * Фаза 1 (200 -> 100 HP): удар косою (ширина 3, вперед 5, 4 шкоди) і кидок снопа сіна (2 шкоди).
 * Фаза 2 (100 -> 0 HP)  : усе +1 шкода; отруйна коса (отруєння 2 с), до 3 снопів, помічники (макс. 5),
 *                         отруйна зона після промаху косою, лікування від незламаних снопів (не вище 50% HP).
 * Після кожної атаки бос стоїть 5 секунд (RECOVER) - час для контратаки.
 */
public class FieldGuardian extends Monster {
    // --- стани (синхронізуються на клієнт для анімації)
    public static final int ST_CHASE = 0;
    public static final int ST_SCYTHE = 1;
    public static final int ST_THROW = 2;
    public static final int ST_SUMMON = 3;
    public static final int ST_RECOVER = 4;
    public static final int ST_TRANSITION = 5;
    public static final int ST_SPAWN = 6;

    // --- тривалості (тіки)
    public static final int SPAWN_TICKS = 40;
    public static final int SCYTHE_HIT_TICK = 18;
    public static final int SCYTHE_TOTAL = 30;
    public static final int THROW_RELEASE_TICK = 16;
    public static final int THROW_TOTAL = 28;
    public static final int SUMMON_SPAWN_TICK = 24;
    public static final int SUMMON_TOTAL = 44;
    public static final int RECOVER_TICKS = 100; // 5 секунд для контратаки
    public static final int TRANSITION_TICKS = 90;
    public static final int TRANSITION_SWITCH_TICK = 45; // у цей момент з'являються візерунки

    public static final float MAX_HP = 200.0F;
    public static final float PHASE2_HP = 100.0F; // 50%
    public static final int MAX_MINIONS = 5;

    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(FieldGuardian.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(FieldGuardian.class, EntityDataSerializers.INT);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.fermebos.field_guardian"),
            BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);

    /** Тіки у поточному стані (рахується і на сервері, і на клієнті). */
    public int stateTicks = 0;
    /** Попередній стан (для плавного повернення коси/рук в анімації). */
    public int prevState = ST_CHASE;
    private int lastSeenState = ST_CHASE;
    private boolean bypassClamp = false;
    private boolean pendingTransition = false;
    private boolean scytheHitSomeone = false;
    private int chaseTicks = 0;
    @Nullable
    private BlockPos statuePos = null;

    public FieldGuardian(EntityType<? extends FieldGuardian> type, Level level) {
        super(type, level);
        this.xpReward = 250;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HP)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 0.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, ST_CHASE);
        this.entityData.define(DATA_PHASE, 1);
    }

    @Override
    protected void registerGoals() {
        // Рух і атаки керуються власною машиною станів (customServerAiStep), тут - лише вибір цілі.
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    // ------------------------------------------------------------------ доступ
    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    public int getPhase() {
        return this.entityData.get(DATA_PHASE);
    }

    private void setState(int state) {
        this.prevState = getState();
        this.lastSeenState = state;
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_STATE.equals(key)) {
            this.prevState = this.lastSeenState;
            this.lastSeenState = getState();
            this.stateTicks = 0;
        }
    }

    public void setStatuePos(BlockPos pos) {
        this.statuePos = pos;
    }

    /** Викликається ритуалом: бос формується з туману. */
    public void beginSpawnAnimation() {
        setState(ST_SPAWN);
    }

    // ------------------------------------------------------------------ здоров'я
    /** Перехід у 2 фазу: здоров'я не опускається нижче 50%, поки не відіграє анімація переходу. */
    @Override
    public void setHealth(float health) {
        float h = health;
        if (!bypassClamp && getPhase() == 1 && h <= PHASE2_HP && !level().isClientSide) {
            h = PHASE2_HP;
            pendingTransition = true;
        }
        super.setHealth(h);
        if (pendingTransition) {
            pendingTransition = false;
            if (getState() != ST_TRANSITION) {
                setState(ST_TRANSITION);
                getNavigation().stop();
                level().playSound(null, blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.0F, 0.7F);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        bypassClamp = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        try {
            return super.hurt(source, amount);
        } finally {
            bypassClamp = false;
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        int st = getState();
        if ((st == ST_SPAWN || st == ST_TRANSITION) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    /** Лікування від незламаного снопа. Не може підняти здоров'я вище 50% максимуму. */
    public void healFromBale(float amount) {
        if (getPhase() != 2 || !isAlive()) {
            return;
        }
        float cap = getMaxHealth() * 0.5F;
        if (getHealth() < cap) {
            setHealth(Math.min(cap, getHealth() + amount));
            if (level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.HEART, getX(), getY() + 2.5D, getZ(), 5, 0.5D, 0.5D, 0.5D, 0.0D);
                server.playSound(null, blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.HOSTILE, 0.8F, 0.5F);
            }
        }
    }

    // ------------------------------------------------------------------ тік
    @Override
    public void aiStep() {
        super.aiStep();
        this.stateTicks++;
        if (level().isClientSide) {
            clientEffects();
        }
    }

    private void clientEffects() {
        int st = getState();
        if (st == ST_SPAWN) {
            // бос формується з туману
            for (int i = 0; i < 6; i++) {
                double ang = random.nextDouble() * Math.PI * 2.0D;
                double r = 0.4D + random.nextDouble() * 1.6D;
                level().addParticle(new DustParticleOptions(new Vector3f(0.95F, 0.8F, 0.25F), 2.2F),
                        getX() + Math.cos(ang) * r, getY() + random.nextDouble() * 3.2D, getZ() + Math.sin(ang) * r, 0.0D, 0.0D, 0.0D);
            }
        }
        if (getPhase() == 2 && tickCount % 2 == 0) {
            level().addParticle(new DustParticleOptions(new Vector3f(0.4F, 0.9F, 0.2F), 1.1F),
                    getX() + (random.nextDouble() - 0.5D) * 1.4D, getY() + random.nextDouble() * 3.2D,
                    getZ() + (random.nextDouble() - 0.5D) * 1.4D, 0.0D, 0.03D, 0.0D);
        }
        if (st == ST_TRANSITION) {
            for (int i = 0; i < 3; i++) {
                level().addParticle(ParticleTypes.ENCHANTED_HIT, getX() + (random.nextDouble() - 0.5D) * 2.0D,
                        getY() + 1.0D + random.nextDouble() * 2.5D, getZ() + (random.nextDouble() - 0.5D) * 2.0D, 0.0D, 0.1D, 0.0D);
            }
        }
        if (st == ST_RECOVER && tickCount % 6 == 0) {
            // "виснаження" - можна контратакувати
            level().addParticle(ParticleTypes.SWEEP_ATTACK, getX(), getY() + 3.0D, getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

        int st = getState();
        LivingEntity target = getTarget();

        switch (st) {
            case ST_SPAWN:
                getNavigation().stop();
                if (stateTicks >= SPAWN_TICKS) {
                    setState(ST_CHASE);
                    chaseTicks = 0;
                    level().playSound(null, blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 2.0F, 1.0F);
                }
                return;
            case ST_TRANSITION:
                tickTransition();
                return;
            case ST_RECOVER:
                getNavigation().stop();
                if (target != null) {
                    getLookControl().setLookAt(target, 10.0F, 10.0F);
                }
                if (stateTicks >= RECOVER_TICKS) {
                    setState(ST_CHASE);
                    chaseTicks = 0;
                }
                return;
            default:
                break;
        }

        if (target == null || !target.isAlive()) {
            if (st != ST_CHASE) {
                setState(ST_CHASE);
            }
            getNavigation().stop();
            return;
        }

        switch (st) {
            case ST_CHASE:
                tickChase(target);
                break;
            case ST_SCYTHE:
                tickScythe(target);
                break;
            case ST_THROW:
                tickThrow(target);
                break;
            case ST_SUMMON:
                tickSummon();
                break;
            default:
                break;
        }
    }

    private void faceTarget(LivingEntity target) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        getLookControl().setLookAt(target, 60.0F, 60.0F);
    }

    private void tickChase(LivingEntity target) {
        chaseTicks++;
        getLookControl().setLookAt(target, 30.0F, 30.0F);
        double dist = Math.sqrt(distanceToSqr(target.getX(), getY(), target.getZ()));
        if (tickCount % 5 == 0) {
            getNavigation().moveTo(target, 1.0D);
        }
        boolean sees = hasLineOfSight(target);
        int phase = getPhase();

        if (dist <= 4.2D && chaseTicks > 8) {
            beginAttack(ST_SCYTHE);
            return;
        }
        if (dist > 5.5D && sees && chaseTicks > 25) {
            if (phase == 2) {
                int roll = random.nextInt(100);
                if (roll < 30 && countMinions() < MAX_MINIONS) {
                    beginAttack(ST_SUMMON);
                } else {
                    beginAttack(ST_THROW);
                }
            } else {
                beginAttack(ST_THROW);
            }
            return;
        }
        // 2 фаза: інколи кличе помічників навіть зблизька
        if (phase == 2 && chaseTicks > 60 && countMinions() < MAX_MINIONS && random.nextInt(60) == 0) {
            beginAttack(ST_SUMMON);
        }
    }

    private void beginAttack(int attackState) {
        getNavigation().stop();
        setState(attackState);
        scytheHitSomeone = false;
        SoundEvent s = attackState == ST_SUMMON ? SoundEvents.EVOKER_PREPARE_SUMMON : SoundEvents.RAVAGER_ATTACK;
        level().playSound(null, blockPosition(), s, SoundSource.HOSTILE, 1.5F, 0.7F);
    }

    private void endAttack() {
        setState(ST_RECOVER);
    }

    // -------------------------------------------------------------- удар косою
    private void tickScythe(LivingEntity target) {
        if (stateTicks < SCYTHE_HIT_TICK) {
            faceTarget(target); // прицілюється під час замаху
        } else if (stateTicks == SCYTHE_HIT_TICK) {
            doScytheStrike();
        } else if (stateTicks >= SCYTHE_TOTAL) {
            endAttack();
        }
    }

    private Vec3 forwardVector() {
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
    }

    private void doScytheStrike() {
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        int phase = getPhase();
        float damage = 4.0F + (phase == 2 ? 1.0F : 0.0F);
        Vec3 forward = forwardVector();
        Vec3 side = new Vec3(-forward.z, 0.0D, forward.x);

        List<Player> players = server.getEntitiesOfClass(Player.class, getBoundingBox().inflate(7.0D, 2.5D, 7.0D),
                p -> p.isAlive() && !p.isSpectator());
        boolean hit = false;
        for (Player p : players) {
            Vec3 rel = p.position().subtract(position());
            double f = rel.dot(forward);
            double s = rel.dot(side);
            double half = p.getBbWidth() / 2.0D;
            // ширина атаки 3 блоки (±1.5), дальність уперед 5 блоків
            if (f >= 0.0D && f <= 5.0D + half && Math.abs(s) <= 1.5D + half && rel.y > -2.0D && rel.y < 3.2D) {
                if (p.hurt(damageSources().mobAttack(this), damage)) {
                    hit = true;
                    if (phase == 2) {
                        p.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0), this); // отруєння 2 с
                    }
                    p.knockback(0.6D, -forward.x, -forward.z);
                }
            }
        }
        scytheHitSomeone = hit;

        // візуальний ефект дуги
        for (int i = -2; i <= 2; i++) {
            for (double d = 1.5D; d <= 4.5D; d += 1.5D) {
                Vec3 pos = position().add(forward.scale(d)).add(side.scale(i * 0.7D)).add(0.0D, 1.2D, 0.0D);
                server.sendParticles(ParticleTypes.SWEEP_ATTACK, pos.x, pos.y, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                if (phase == 2) {
                    server.sendParticles(new DustParticleOptions(new Vector3f(0.4F, 0.9F, 0.2F), 1.3F),
                            pos.x, pos.y, pos.z, 4, 0.25D, 0.25D, 0.25D, 0.0D);
                }
            }
        }
        server.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.6F, 0.6F);

        // 2 фаза: промах - на землі лишається отруйна зона пшениці
        if (phase == 2 && !hit) {
            PoisonZone zone = ModEntities.POISON_ZONE.get().create(server);
            if (zone != null) {
                Vec3 at = position().add(forward.scale(4.0D));
                zone.moveTo(at.x, getY(), at.z, 0.0F, 0.0F);
                server.addFreshEntity(zone);
            }
        }
    }

    // ------------------------------------------------------------ кидок снопа
    private void tickThrow(LivingEntity target) {
        if (stateTicks < THROW_RELEASE_TICK) {
            faceTarget(target);
        } else if (stateTicks == THROW_RELEASE_TICK) {
            throwBales(target);
        } else if (stateTicks >= THROW_TOTAL) {
            endAttack();
        }
    }

    private void throwBales(LivingEntity target) {
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        boolean phase2 = getPhase() == 2;
        int count = phase2 ? 1 + random.nextInt(3) : 1; // у 2 фазі - до 3 снопів
        Vec3 start = position().add(0.0D, 2.4D, 0.0D).add(forwardVector().scale(0.8D));
        Vec3 aim = target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D).subtract(start).normalize();
        for (int i = 0; i < count; i++) {
            double angle = (i - (count - 1) / 2.0D) * 0.22D; // віяло
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            Vec3 dir = new Vec3(aim.x * cos - aim.z * sin, aim.y, aim.x * sin + aim.z * cos);
            HayBale bale = new HayBale(server, this, phase2);
            bale.setPos(start.x, start.y, start.z);
            bale.shoot(dir.x, dir.y, dir.z, 0.9F, 0.0F);
            server.addFreshEntity(bale);
        }
        server.playSound(null, blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.HOSTILE, 1.5F, 0.5F);
    }

    // ------------------------------------------------------------- помічники
    private int countMinions() {
        return level().getEntitiesOfClass(HayMinion.class, getBoundingBox().inflate(64.0D), Entity::isAlive).size();
    }

    private void tickSummon() {
        if (stateTicks == SUMMON_SPAWN_TICK) {
            summonMinions();
        } else if (stateTicks >= SUMMON_TOTAL) {
            endAttack();
        }
    }

    private void summonMinions() {
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        int free = MAX_MINIONS - countMinions();
        int toSpawn = Math.min(free, 2 + random.nextInt(2));
        int attempts = 0;
        while (toSpawn > 0 && attempts++ < 24) {
            double ang = random.nextDouble() * Math.PI * 2.0D;
            double r = 2.2D + random.nextDouble() * 1.8D;
            HayMinion minion = ModEntities.HAY_MINION.get().create(server);
            if (minion == null) {
                return;
            }
            minion.moveTo(getX() + Math.cos(ang) * r, getY(), getZ() + Math.sin(ang) * r, random.nextFloat() * 360.0F, 0.0F);
            if (server.noCollision(minion)) {
                server.addFreshEntity(minion);
                minion.setPersistenceRequired();
                if (getTarget() != null) {
                    minion.setTarget(getTarget());
                }
                server.sendParticles(ParticleTypes.POOF, minion.getX(), minion.getY() + 0.5D, minion.getZ(), 8, 0.2D, 0.3D, 0.2D, 0.02D);
                toSpawn--;
            }
        }
    }

    // --------------------------------------------------------------- перехід
    private void tickTransition() {
        getNavigation().stop();
        if (stateTicks == TRANSITION_SWITCH_TICK) {
            this.entityData.set(DATA_PHASE, 2); // візерунки, отруйні ефекти, нова текстура
            level().playSound(null, blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.6F, 1.3F);
        }
        if (stateTicks >= TRANSITION_TICKS) {
            setState(ST_RECOVER);
        }
    }

    // ------------------------------------------------- життєвий цикл / статуя
    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide) {
            if (statuePos != null) {
                WheatStatueBlock.setStatueState(level(), statuePos, 2);
            }
            discardMinions();
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (!level().isClientSide && reason == Entity.RemovalReason.DISCARDED && !isDeadOrDying()) {
            // бос зник не вмираючи (наприклад, команда /kill для "discard") - статую можна використати знову
            if (statuePos != null) {
                WheatStatueBlock.setStatueState(level(), statuePos, 0);
            }
            discardMinions();
        }
        this.bossEvent.removeAllPlayers();
        super.remove(reason);
    }

    private void discardMinions() {
        for (HayMinion m : level().getEntitiesOfClass(HayMinion.class, getBoundingBox().inflate(64.0D))) {
            m.discard();
        }
    }

    // ----------------------------------------------------------------- звуки
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GRASS_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        this.playSound(SoundEvents.RAVAGER_STEP, 0.5F, 0.8F);
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    // --------------------------------------------------------------- збереження
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Phase", getPhase());
        if (statuePos != null) {
            tag.putInt("StatueX", statuePos.getX());
            tag.putInt("StatueY", statuePos.getY());
            tag.putInt("StatueZ", statuePos.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        // фазу читаємо ДО super: super відновлює здоров'я, а наш setHealth залежить від фази
        if (tag.contains("Phase")) {
            this.entityData.set(DATA_PHASE, tag.getInt("Phase"));
        }
        if (tag.contains("StatueX")) {
            statuePos = new BlockPos(tag.getInt("StatueX"), tag.getInt("StatueY"), tag.getInt("StatueZ"));
        }
        super.readAdditionalSaveData(tag);
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }
}
