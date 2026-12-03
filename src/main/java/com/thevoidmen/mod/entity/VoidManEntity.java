package com.thevoidmen.mod.entity;

import com.thevoidmen.mod.config.VoidConfig;
import com.thevoidmen.mod.network.VoidJumpscarePacket;
import com.thevoidmen.mod.network.VoidNetwork;
import com.thevoidmen.mod.network.VoidTremorPacket;
import com.thevoidmen.mod.world.dimension.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class VoidManEntity extends Monster {
    public static final int STATE_STALKING = 0;
    public static final int STATE_ENRAGED = 1;

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(VoidManEntity.class, EntityDataSerializers.INT);

    private int stareTicks = 0;
    private int enrageCooldown = 0;
    private int lightSnuffCooldown = 40;
    private int pullCooldown = 80;
    private int attackCooldown = 0;

    public VoidManEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 25;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_STALKING);
    }

    public int getVoidState() {
        return this.entityData.get(DATA_STATE);
    }

    public void setVoidState(int state) {
        this.entityData.set(DATA_STATE, state);
    }

    public boolean isEnraged() {
        return getVoidState() == STATE_ENRAGED;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new VoidManHorrorGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 36.0F));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            spawnClientVortexParticles();
            return;
        }

        if (attackCooldown > 0) {
            attackCooldown--;
        }
        if (enrageCooldown > 0) {
            enrageCooldown--;
        }

        if (VoidConfig.COMMON.voidManExtinguishesLights.get()) {
            if (--lightSnuffCooldown <= 0) {
                lightSnuffCooldown = 35;
                snuffNearbyLights();
            }
        }

        if (isEnraged() && getTarget() instanceof ServerPlayer targetPlayer) {
            if (--pullCooldown <= 0) {
                pullCooldown = 100;
                performVoidPull(targetPlayer);
            }
        }
    }

    private void spawnClientVortexParticles() {
        if (this.random.nextFloat() < (isEnraged() ? 0.85F : 0.4F)) {
            double hx = this.getX() + (this.random.nextDouble() - 0.5) * 0.6;
            double hy = this.getEyeY() + (this.random.nextDouble() - 0.5) * 0.5;
            double hz = this.getZ() + (this.random.nextDouble() - 0.5) * 0.6;
            this.level().addParticle(ParticleTypes.REVERSE_PORTAL, hx, hy, hz, 0.0, 0.01, 0.0);
        }
        if (this.random.nextFloat() < 0.25F) {
            this.level().addParticle(ParticleTypes.SQUID_INK,
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.7,
                    this.getY() + 1.2 + this.random.nextDouble(),
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.7,
                    0.0, -0.02, 0.0);
        }
    }

    private void snuffNearbyLights() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos origin = this.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -6; dx <= 6; dx++) {
            for (int dy = -3; dy <= 4; dy++) {
                for (int dz = -6; dz <= 6; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    BlockState state = serverLevel.getBlockState(cursor);
                    if (isExtinguishableLight(state.getBlock())) {
                        serverLevel.destroyBlock(cursor, false);
                        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                                cursor.getX() + 0.5, cursor.getY() + 0.5, cursor.getZ() + 0.5,
                                6, 0.15, 0.15, 0.15, 0.01);
                        serverLevel.playSound(null, cursor, SoundEvents.FIRE_EXTINGUISH,
                                SoundSource.HOSTILE, 0.6F, 0.8F);
                        return;
                    }
                }
            }
        }
    }

    private boolean isExtinguishableLight(Block block) {
        return block == Blocks.TORCH
                || block == Blocks.WALL_TORCH
                || block == Blocks.SOUL_TORCH
                || block == Blocks.SOUL_WALL_TORCH
                || block == Blocks.LANTERN
                || block == Blocks.SOUL_LANTERN
                || block == Blocks.CAMPFIRE;
    }

    private void performVoidPull(ServerPlayer target) {
        double dist = this.distanceTo(target);
        if (dist < 4.5 || dist > 22.0) {
            return;
        }
        Vec3 dir = this.position().subtract(target.position()).normalize().scale(0.55);
        target.push(dir.x, 0.12, dir.z);
        target.hurtMarked = true;

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    target.getX(), target.getY() + 1.0, target.getZ(),
                    16, 0.4, 0.6, 0.4, 0.08);
            serverLevel.playSound(null, target.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                    SoundSource.HOSTILE, 0.8F, 0.5F);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0));
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));

            // Fling player violently so near-edge fights risk throwing them into the abyss
            Vec3 away = living.position().subtract(this.position()).normalize().scale(0.95);
            living.push(away.x, 0.32, away.z);
            living.hurtMarked = true;

            if (living instanceof ServerPlayer serverPlayer) {
                VoidNetwork.sendToPlayer(new VoidJumpscarePacket(24, 1.0F), serverPlayer);
                VoidNetwork.sendToPlayer(new VoidTremorPacket(20, 1.5F), serverPlayer);
            }
            this.level().playSound(null, this.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK,
                    SoundSource.HOSTILE, 1.4F, 0.55F);
        }
        return hurt;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide()) {
            if (source.getEntity() instanceof Player player && !player.isCreative()) {
                triggerEnrage(player);
            }
        }
        return result;
    }

    public void triggerEnrage(Player player) {
        if (!isEnraged()) {
            setVoidState(STATE_ENRAGED);
            setTarget(player);
            this.level().playSound(null, this.blockPosition(), SoundEvents.WARDEN_ROAR,
                    SoundSource.HOSTILE, 1.5F, 0.55F);
            if (player instanceof ServerPlayer serverPlayer) {
                VoidNetwork.sendToPlayer(new VoidJumpscarePacket(14, 0.7F), serverPlayer);
                VoidNetwork.sendToPlayer(new VoidTremorPacket(24, 1.2F), serverPlayer);
            }
        }
    }

    public boolean isPlayerLookingAtMe(Player player) {
        Vec3 lookVec = player.getViewVector(1.0F).normalize();
        Vec3 toEntity = new Vec3(
                this.getX() - player.getX(),
                this.getEyeY() - player.getEyeY(),
                this.getZ() - player.getZ()
        );
        double dist = toEntity.length();
        if (dist > 40.0 || dist < 0.1) {
            return false;
        }
        double dot = lookVec.dot(toEntity.normalize());
        return dot > 0.955D && player.hasLineOfSight(this);
    }

    public static boolean checkVoidManSpawnRules(EntityType<VoidManEntity> type, ServerLevelAccessor level,
                                                 MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level instanceof ServerLevel serverLevel
                && serverLevel.dimension().equals(ModDimensions.THE_VOID_KEY)) {
            return Monster.checkAnyLightMonsterSpawnRules(type, level, spawnType, pos, random);
        }
        return Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_HEARTBEAT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENDERMAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.55F;
    }

    private static class VoidManHorrorGoal extends Goal {
        private final VoidManEntity voidMan;

        public VoidManHorrorGoal(VoidManEntity voidMan) {
            this.voidMan = voidMan;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Player nearest = voidMan.level().getNearestPlayer(voidMan, 42.0);
            return nearest != null && !nearest.isCreative() && !nearest.isSpectator();
        }

        @Override
        public void tick() {
            Player player = voidMan.level().getNearestPlayer(voidMan, 44.0);
            if (player == null || player.isCreative() || player.isSpectator()) {
                voidMan.setVoidState(STATE_STALKING);
                voidMan.setTarget(null);
                return;
            }

            voidMan.getLookControl().setLookAt(player, 40.0F, 40.0F);
            double dist = voidMan.distanceTo(player);
            boolean lookedAt = voidMan.isPlayerLookingAtMe(player);

            if (!voidMan.isEnraged()) {
                if (lookedAt) {
                    voidMan.getNavigation().stop();
                    if (voidMan.stareTicks == 1) {
                        voidMan.level().playSound(null, voidMan.blockPosition(),
                                SoundEvents.ENDERMAN_STARE, SoundSource.HOSTILE, 1.0F, 0.5F);
                    }
                    voidMan.stareTicks++;
                    if (voidMan.stareTicks > 34) {
                        voidMan.triggerEnrage(player);
                    }
                } else {
                    voidMan.stareTicks = Math.max(0, voidMan.stareTicks - 1);
                    if (dist > 16.0) {
                        voidMan.getNavigation().moveTo(player, 0.95D);
                    } else if (dist < 8.5) {
                        voidMan.triggerEnrage(player);
                    } else {
                        voidMan.getNavigation().stop();
                    }
                }
            } else {
                voidMan.setTarget(player);
                voidMan.getNavigation().moveTo(player, 1.55D);
                if (dist <= 2.9D && voidMan.attackCooldown <= 0 && voidMan.hasLineOfSight(player)) {
                    voidMan.attackCooldown = 18;
                    voidMan.doHurtTarget(player);
                }
                if (dist > 38.0D) {
                    voidMan.setVoidState(STATE_STALKING);
                    voidMan.stareTicks = 0;
                }
            }
        }
    }
}
