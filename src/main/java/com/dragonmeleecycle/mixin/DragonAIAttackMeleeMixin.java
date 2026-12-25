package com.dragonmeleecycle.mixin;

import com.dragonmeleecycle.IMeleeCycleDragon;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.ai.DragonAIAttackMelee;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DragonAIAttackMelee.class)
public abstract class DragonAIAttackMeleeMixin {

    @Shadow(remap = false)
    @Final
    private EntityDragonBase dragon;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void dmc$blockMeleeGoalStart(CallbackInfoReturnable<Boolean> cir) {
        if (((IMeleeCycleDragon) this.dragon).dmc$isMeleeDisabled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true)
    private void dmc$blockMeleeGoalContinue(CallbackInfoReturnable<Boolean> cir) {
        if (((IMeleeCycleDragon) this.dragon).dmc$isMeleeDisabled()) {
            cir.setReturnValue(false);
        }
    }
}
