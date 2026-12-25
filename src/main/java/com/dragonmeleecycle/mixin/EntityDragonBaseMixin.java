package com.dragonmeleecycle.mixin;

import com.dragonmeleecycle.IMeleeCycleDragon;
import com.dragonmeleecycle.ModConfig;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.util.IafDragonAttacks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityDragonBase.class)
public abstract class EntityDragonBaseMixin implements IMeleeCycleDragon {

    @Unique
    private static final String DMC_ATTEMPT_TAG = "DmcMeleeAttemptTicks";

    @Unique
    private static final String DMC_DISABLED_TAG = "DmcMeleeDisabledTicks";

    @Unique
    private int dmc$meleeAttemptTicks = 0;

    @Unique
    private int dmc$meleeDisabledTicks = 0;

    @Shadow(remap = false)
    public boolean usingGroundAttack;

    @Shadow(remap = false)
    public IafDragonAttacks.Ground groundAttack;

    @Shadow(remap = false)
    public IafDragonAttacks.Air airAttack;

    @Shadow(remap = false)
    public abstract void randomizeAttacks();

    @Override
    public boolean dmc$isMeleeDisabled() {
        return this.dmc$meleeDisabledTicks > 0;
    }

    @Override
    public void dmc$onMeleeHitLanded() {
        if (this.dmc$meleeDisabledTicks == 0) {
            this.dmc$meleeAttemptTicks = 0;
        }
    }

    @Unique
    private void dmc$forceRangedBreathState() {
        this.usingGroundAttack = false;
        this.groundAttack = IafDragonAttacks.Ground.FIRE;
        if (this.airAttack == IafDragonAttacks.Air.TACKLE) {
            this.airAttack = IafDragonAttacks.Air.SCORCH_STREAM;
        }
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void dmc$tickMeleeCycle(CallbackInfo ci) {
        EntityDragonBase self = (EntityDragonBase) (Object) this;
        if (self.level().isClientSide() || !self.isAlive()) {
            return;
        }

        if (!ModConfig.AFFECT_RIDDEN_DRAGONS.get() && self.getControllingPassenger() != null) {
            this.dmc$meleeAttemptTicks = 0;
            this.dmc$meleeDisabledTicks = 0;
            return;
        }

        if (this.dmc$meleeDisabledTicks > 0) {
            this.dmc$meleeDisabledTicks--;
            this.dmc$forceRangedBreathState();

            if (this.dmc$meleeDisabledTicks == 0) {
                this.dmc$meleeAttemptTicks = 0;
                this.randomizeAttacks();
            }
            return;
        }

        LivingEntity target = self.getTarget();
        if (target == null || !target.isAlive() || self.isSleeping()) {
            this.dmc$meleeAttemptTicks = 0;
            return;
        }

        this.dmc$meleeAttemptTicks++;
        int failTimeoutTicks = ModConfig.MELEE_FAIL_TIMEOUT_SECONDS.get() * 20;

        if (this.dmc$meleeAttemptTicks >= failTimeoutTicks) {
            this.dmc$meleeAttemptTicks = 0;
            this.dmc$meleeDisabledTicks = ModConfig.MELEE_DISABLE_DURATION_SECONDS.get() * 20;
            this.dmc$forceRangedBreathState();
        }
    }

    @Inject(method = "randomizeAttacks", at = @At("TAIL"), remap = false)
    private void dmc$keepRangedDuringDisable(CallbackInfo ci) {
        if (this.dmc$meleeDisabledTicks > 0) {
            this.dmc$forceRangedBreathState();
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void dmc$saveCycleData(CompoundTag tag, CallbackInfo ci) {
        tag.putInt(DMC_ATTEMPT_TAG, this.dmc$meleeAttemptTicks);
        tag.putInt(DMC_DISABLED_TAG, this.dmc$meleeDisabledTicks);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void dmc$loadCycleData(CompoundTag tag, CallbackInfo ci) {
        this.dmc$meleeAttemptTicks = tag.getInt(DMC_ATTEMPT_TAG);
        this.dmc$meleeDisabledTicks = tag.getInt(DMC_DISABLED_TAG);
    }
}
