package com.dragonmeleecycle;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ModConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue MELEE_FAIL_TIMEOUT_SECONDS;
    public static final ForgeConfigSpec.IntValue MELEE_DISABLE_DURATION_SECONDS;
    public static final ForgeConfigSpec.BooleanValue AFFECT_RIDDEN_DRAGONS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("dragon_melee_cycle");
        MELEE_FAIL_TIMEOUT_SECONDS = builder
                .comment("Seconds a dragon can go in combat without landing a melee hit before melee is disabled.")
                .defineInRange("meleeFailTimeoutSeconds", 10, 1, 600);

        MELEE_DISABLE_DURATION_SECONDS = builder
                .comment("Seconds melee remains disabled while the dragon continues using breath attacks and other AI.")
                .defineInRange("meleeDisableDurationSeconds", 10, 1, 600);

        AFFECT_RIDDEN_DRAGONS = builder
                .comment("Whether the melee lockout cycle also applies to dragons currently ridden by a player.")
                .define("affectRiddenDragons", false);
        builder.pop();

        SPEC = builder.build();
    }

    private ModConfig() {}
}
