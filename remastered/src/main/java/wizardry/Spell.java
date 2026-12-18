package wizardry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

record Spell(int cost, int cooldown, int range, int damage, int burn, int duration, int health, int tier, int charge, String element, java.util.List<Boon> effects, java.util.Optional<Flight> projectile, Utility utility, float healFactor, float undeadMultiplier, Special special) {
    java.util.Optional<Lightning> chain() { return special.chain(); }
    record Special(java.util.Optional<Lightning> chain,float chance,int bolts,int lifetime,int count,int radius,int strength,boolean npc,java.util.Map<String,Float> parameters) {
        static final com.mojang.serialization.MapCodec<Special> CODEC=RecordCodecBuilder.mapCodec(i -> i.group(
            Lightning.CODEC.optionalFieldOf("chain").forGetter(Special::chain),
            Codec.floatRange(0,1).optionalFieldOf("thunderstorm_chance",.2f).forGetter(Special::chance),
            Codec.intRange(0,10).optionalFieldOf("lightning_bolts",0).forGetter(Special::bolts),
            Codec.intRange(0,12000).optionalFieldOf("minion_lifetime",0).forGetter(Special::lifetime),
            Codec.intRange(0,20).optionalFieldOf("minion_count",0).forGetter(Special::count),
            Codec.intRange(0,6).optionalFieldOf("summon_radius",0).forGetter(Special::radius),
            Codec.intRange(0,4).optionalFieldOf("effect_strength",0).forGetter(Special::strength),
            Codec.BOOL.optionalFieldOf("npc",true).forGetter(Special::npc),
            Codec.unboundedMap(Codec.string(1,64),Codec.floatRange(0,24000)).optionalFieldOf("parameters",java.util.Map.of()).forGetter(Special::parameters)
        ).apply(i,Special::new));
    }
    static final ResourceKey<Registry<Spell>> KEY = ResourceKey.createRegistryKey(Identifier.parse("ebwizardry:spell"));
    static final Codec<Spell> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.intRange(0,1000).fieldOf("cost").forGetter(Spell::cost),
        Codec.intRange(0,12000).fieldOf("cooldown").forGetter(Spell::cooldown),
        Codec.intRange(1,48).optionalFieldOf("range",1).forGetter(Spell::range),
        Codec.intRange(0,100).optionalFieldOf("damage",0).forGetter(Spell::damage),
        Codec.intRange(0,60).optionalFieldOf("burn_duration",0).forGetter(Spell::burn),
        Codec.intRange(0,12000).optionalFieldOf("effect_duration",0).forGetter(Spell::duration),
        Codec.intRange(0,100).optionalFieldOf("health",0).forGetter(Spell::health),
        Codec.intRange(0,3).fieldOf("tier").forGetter(Spell::tier),
        Codec.intRange(0,200).optionalFieldOf("chargeup",0).forGetter(Spell::charge),
        Codec.string(1,64).optionalFieldOf("element","magic").forGetter(Spell::element),
        Boon.CODEC.listOf(0,4).optionalFieldOf("effects",java.util.List.of()).forGetter(Spell::effects),
        Flight.CODEC.optionalFieldOf("projectile").forGetter(Spell::projectile),
        Utility.CODEC.optionalFieldOf("utility",Utility.EMPTY).forGetter(Spell::utility),
        Codec.floatRange(0,1).optionalFieldOf("heal_factor",0f).forGetter(Spell::healFactor),
        Codec.floatRange(1,10).optionalFieldOf("undead_damage_multiplier",1f).forGetter(Spell::undeadMultiplier),
        Special.CODEC.forGetter(Spell::special)
    ).apply(i, Spell::new));

    float param(String name) { return special.parameters().getOrDefault(name,0f); }
    boolean supported(String name) {
        if (Routes.CHANNELS.contains(name)) return projectile.isEmpty() && effects.isEmpty();
        if (Terrain.CHANNELS.contains(name)) return projectile.isEmpty() && effects.isEmpty();
        if (Travel.CHANNELS.contains(name)) return projectile.isEmpty() && effects.isEmpty();
        if (Channel.NAMES.contains(name)) return projectile.isEmpty() && damage>0 && effects.isEmpty()
            && (!name.equals("lightning_web") || chain().isPresent());
        return switch (name) {
            case "curse_of_soulbinding","curse_of_enfeeblement","curse_of_undeath","mark_sacrifice","transience","remove_curse","poison","wither","freeze","ignite","whirlwind","banish","mind_trick","containment","arcane_jammer","reversal","plague_of_darkness","forests_curse","shockwave","enrage","intimidate","invigorating_presence","empowering_presence","font_of_mana","fireskin","ice_shroud" -> projectile.isEmpty() && effects.isEmpty();
            case "ring_of_fire","healing_aura","blizzard","radiant_totem","withering_totem","arrow_rain","hailstorm","combustion_rune","snare","forcefield","zombie_apocalypse","tornado","boulder","decay","fangs","celestial_smite","detonate" -> projectile.isEmpty() && effects.isEmpty();
            case "light","conjure_block","spectral_pathway","cobwebs","forest_of_thorns","frost_barrier","wall_of_frost","permafrost","arcane_lock","mine","telekinesis","growth_aura","divination","vanishing_box","speed_time" -> projectile.isEmpty() && effects.isEmpty();
            case "dragon_fireball","wither_skull","shulker_bullet","greater_fireball","earthquake","firestorm","ice_age","ice_spikes","disintegration","meteor" -> projectile.isEmpty() && effects.isEmpty();
            case "black_hole" -> projectile.isEmpty() && effects.isEmpty();
            case "conjure_armour","conjure_bow","conjure_sword","conjure_pickaxe","frost_axe","flaming_axe","flamecatcher","imbue_weapon","freezing_weapon","flaming_weapon" -> projectile.isEmpty() && effects.isEmpty();
            case "summon_phoenix","summon_shadow_wraith","summon_spirit_wolf","summon_spirit_horse" -> projectile.isEmpty() && effects.isEmpty();
            case "metamorphosis","decoy" -> projectile.isEmpty() && effects.isEmpty();
            case "bubble","entrapment","slime","ice_statue","petrify","possession","mind_control","muffle","mirage","frost_step","slow_time","sixth_sense" -> projectile.isEmpty() && effects.isEmpty();
            case "grapple","greater_telekinesis","transportation","clairvoyance","resurrection" -> projectile.isEmpty() && effects.isEmpty();
            case "pocket_workbench","pocket_furnace","phase_step","snowball" -> projectile.isEmpty() && effects.isEmpty();
            case "summon_snow_golem" -> special.radius()>0 && projectile.isEmpty() && effects.isEmpty();
            case "summon_zombie","summon_skeleton","summon_wither_skeleton","summon_skeleton_legion","spider_swarm","silverfish_swarm","vex_swarm","summon_iron_golem","summon_ice_giant",
                "summon_blaze","summon_ice_wraith","summon_lightning_wraith","summon_storm_elemental" -> special.count()>0 && special.radius()>0
                && special.lifetime()>0 && projectile.isEmpty() && effects.isEmpty();
            case "invoke_weather" -> projectile.isEmpty() && effects.isEmpty();
            case "thunderstorm" -> special.bolts()>0 && utility.radius()>0 && chain().isPresent();
            case "fire_sigil","frost_sigil" -> utility.radius()>0 && damage>0 && projectile.isEmpty()
                && effects.isEmpty() && (name.equals("fire_sigil") ? burn>0 : duration>0);
            case "lightning_sigil","stormcloud" -> utility.radius()>0 && damage>0 && projectile.isEmpty()
                && effects.isEmpty() && (name.equals("stormcloud") ? duration>0 : utility.secondaryRange()>0);
            case "lightning_hammer" -> utility.interval()>0 && utility.targets()>0 && utility.radius()>0
                && duration>0 && projectile.isEmpty() && effects.isEmpty();
            case "charge" -> utility.chargeSpeed()>0 && utility.duration()>0 && projectile.isEmpty() && effects.isEmpty();
            case "paralysis" -> duration>0 && projectile.isEmpty() && effects.isEmpty();
            case "blinding_flash" -> utility.radius()>0 && duration>0 && projectile.isEmpty() && effects.isEmpty();
            case "arc","lightning_bolt" -> damage>0 && projectile.isEmpty() && effects.isEmpty();
            case "chain_lightning" -> chain().isPresent() && projectile.isEmpty() && damage>0;
            case "lightning_pulse" -> utility.radius()>0 && projectile.isEmpty() && damage>0;
            case "heal","blink" -> charge == 0 && projectile.isEmpty();
            case "greater_heal","group_heal","heal_ally" -> health > 0;
            case "leap" -> utility.vertical()>0;
            case "evade" -> utility.evade()>0;
            case "replenish_hunger","satiety" -> utility.hunger()>0;
            case "cure_effects" -> true;
            case "magic_missile","fireball" -> projectile.isPresent();
            default -> projectile.isPresent() ? effects.isEmpty() : !effects.isEmpty();
        };
    }

    int channelCost(int tick) {
        return channelCost(cost,tick);
    }
    static int channelCost(int cost,int tick) {
        if (tick % 20 == 0) return (cost + 1) / 2;
        return tick % 10 == 0 ? cost / 2 : 0;
    }
}
