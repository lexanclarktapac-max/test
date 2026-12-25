package com.dragonmeleecycle;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;

@Mod(DragonMeleeCycleMod.MOD_ID)
public class DragonMeleeCycleMod {
    public static final String MOD_ID = "dragonmeleecycle";

    public DragonMeleeCycleMod() {
        ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON, ModConfig.SPEC);
        MinecraftForge.EVENT_BUS.register(new DragonCombatEvents());
    }
}
