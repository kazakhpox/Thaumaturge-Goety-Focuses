package com.kazakhpox.goetyfocuses;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue VIS_PER_SOUL = BUILDER
            .comment("How much vis one point of Goety soul energy costs when a Goety focus is cast from a Thaumaturge caster.",
                    "The cost is spread over the primal aspects matching the spell school and reduced by the caster's cap.")
            .defineInRange("visPerSoul", 0.1, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue CHANNELLED_VIS_PER_SOUL = BUILDER
            .comment("Vis per soul for held (channelled) Goety spells such as Burrowing, breaths and beams.",
                    "Goety charges these per shot and fires them very often (Burrowing: every tick), so they",
                    "use their own, cheaper rate. Also used when a held Thaumaturge spell is paid in souls.")
            .defineInRange("channelledVisPerSoul", 0.02, 0.0, 100.0);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {}
}
