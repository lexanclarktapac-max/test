package com.dragonmeleecycle;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class DragonCombatEvents {

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }

        DamageSource source = event.getSource();
        if (!(source.getDirectEntity() instanceof EntityDragonBase dragon)) {
            return;
        }

        if (!source.is(DamageTypes.MOB_ATTACK)) {
            return;
        }

        IMeleeCycleDragon cycleDragon = (IMeleeCycleDragon) dragon;
        if (cycleDragon.dmc$isMeleeDisabled()) {
            event.setCanceled(true);
        } else {
            cycleDragon.dmc$onMeleeHitLanded();
        }
    }
}
