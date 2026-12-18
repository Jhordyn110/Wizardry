package wizardry;

import net.neoforged.neoforge.common.ModConfigSpec;

final class ServerSettings {
    private static final ModConfigSpec.Builder BUILDER=new ModConfigSpec.Builder();
    static final ModConfigSpec.BooleanValue WEATHER=BUILDER
        .comment("Allow wand users to change global weather in the Overworld.")
        .define("allowWeatherChanges",true);
    static final ModConfigSpec.IntValue LIMIT=BUILDER
        .comment("Maximum living summons per owner within 32 blocks along each axis. Zero disables summoning.")
        .defineInRange("nearbySummonLimit",8,0,64);
    static final ModConfigSpec.BooleanValue DROP_BOOKS=BUILDER.define("evilWizardsDropSpellBooks",true);
    static final ModConfigSpec.BooleanValue MAGE_MANA=BUILDER.define("magesUseMana",false);
    static final ModConfigSpec.IntValue MAGE_REGEN=BUILDER.defineInRange("mageManaPerSecond",5,0,2500);
    static final ModConfigSpec.BooleanValue WILD=BUILDER.define("naturalEnemySpawns",true);
    static final ModConfigSpec.BooleanValue BREAK=BUILDER.define("mageBreakObstacles",false);
    static final ModConfigSpec SPEC=BUILDER.build();
}
