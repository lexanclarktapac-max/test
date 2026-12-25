package com.dragonmeleecycle.mixin;

import com.dragonmeleecycle.IMeleeCycleDragon;
import com.github.alexthe666.iceandfire.entity.EntityFireDragon;
import com.github.alexthe666.iceandfire.entity.EntityIceDragon;
import com.github.alexthe666.iceandfire.entity.EntityLightningDragon;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EntityFireDragon.class, EntityIceDragon.class, EntityLightningDragon.class})
public abstract class DragonMeleeAttackMixin {

    @Inject(method = "doHurtTarget", at = @At("HEAD"), cancellable = true)
    private void dmc$blockMeleeAttack(Entity entityIn, CallbackInfoReturnable<Boolean> cir) {
        if (((IMeleeCycleDragon) this).dmc$isMeleeDisabled()) {
            cir.setReturnValue(false);
        }
    }
}
