package wizardry;

import net.minecraft.world.item.Item;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.*;

@Mod("ebwizardry")
public final class Wizardry {
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("ebwizardry");
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("ebwizardry");
    static final DeferredBlock<Block> TABLE = BLOCKS.registerSimpleBlock("arcane_workbench", p -> p.strength(1));
    static final DeferredItem<IdentificationScroll> IDENTIFY=ITEMS.registerItem("identification_scroll",IdentificationScroll::new);
    static final DeferredItem<Item> ASTRAL=ITEMS.registerSimpleItem("astral_diamond");
    static final DeferredItem<Item> CRYSTAL = ITEMS.registerSimpleItem("magic_crystal");
    static final DeferredItem<Wand> WAND = ITEMS.registerItem("apprentice_wand", Wand::new);

    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "ebwizardry");
    static final DeferredHolder<SoundEvent,SoundEvent> MISSILE = SOUNDS.register("spell.magic_missile", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> HEAL = SOUNDS.register("spell.heal", SoundEvent::createVariableRangeEvent);
    static final java.util.Map<String,DeferredHolder<SoundEvent,SoundEvent>> RAY_SOUNDS = new java.util.HashMap<>();

    static final DeferredHolder<SoundEvent,SoundEvent> SPARK = SOUNDS.register("spell.homing_spark", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> DISC = SOUNDS.register("spell.lightning_disc", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> SPARK_HIT = SOUNDS.register("entity.homing_spark.hit", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> DISC_HIT = SOUNDS.register("entity.lightning_disc.hit", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> AURA_SOUND = SOUNDS.register("spell.static_aura", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> RETALIATE = SOUNDS.register("spell.static_aura.retaliate", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> HAMMER_HIT = SOUNDS.register("entity.hammer.attack", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> SIGIL = SOUNDS.register("spell.lightning_sigil", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> TRIGGER = SOUNDS.register("entity.lightning_sigil.trigger", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> STORM = SOUNDS.register("entity.stormcloud.attack", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> UNDEAD=SOUNDS.register("spell.summon_zombie",SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> WIND = SOUNDS.register("entity.storm_elemental.wind", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> COMBUST = SOUNDS.register("entity.fire_sigil.trigger", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> FREEZE = SOUNDS.register("entity.frost_sigil.trigger", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> CHARGE = SOUNDS.register("spell.charge", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> STUN = SOUNDS.register("spell.paralysis", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> ARC = SOUNDS.register("spell.arc", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> FLASH = SOUNDS.register("spell.blinding_flash", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> CHAIN = SOUNDS.register("spell.chain_lightning", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> PULSE_SPARK = SOUNDS.register("spell.lightning_pulse.spark", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> PULSE = SOUNDS.register("spell.lightning_pulse.explosion", SoundEvent::createVariableRangeEvent);
    static final DeferredItem<Tome> FIRST = ITEMS.registerItem("apprentice_arcane_tome", p -> new Tome(p,1));
    static final DeferredItem<Tome> SECOND = ITEMS.registerItem("advanced_arcane_tome", p -> new Tome(p,2));
    static final DeferredItem<Tome> THIRD = ITEMS.registerItem("master_arcane_tome", p -> new Tome(p,3));
    static final DeferredItem<Wand> NOVICE = ITEMS.registerItem("magic_wand", p -> new Wand(p,0,700));
    static final DeferredItem<Wand> ADVANCED = ITEMS.registerItem("advanced_wand", p -> new Wand(p,2,1500));
    static final DeferredItem<Wand> MASTER = ITEMS.registerItem("master_wand", p -> new Wand(p,3,2500));
    static final DeferredHolder<SoundEvent,SoundEvent> BUFF = SOUNDS.register("spell.buff", SoundEvent::createVariableRangeEvent);
    static final DeferredHolder<SoundEvent,SoundEvent> LARGE = SOUNDS.register("spell.buff_large", SoundEvent::createVariableRangeEvent);
    static final java.util.Map<String, DeferredItem<SpellBook>> BOOKS = new java.util.LinkedHashMap<>();

    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB,"ebwizardry");
    static final TagKey<Item> CRYSTALS = TagKey.create(Registries.ITEM, Identifier.parse("ebwizardry:crystals"));
    static final java.util.List<DeferredItem<Wand>> SPECIALISTS = new java.util.ArrayList<>();

    private static void registerSchool(String element) {
        ITEMS.registerSimpleItem(element + "_crystal");
        String[] tiers = {"novice","apprentice","advanced","master"};
        int[] capacities = {700,1000,1500,2500};
        for (int i=0; i<tiers.length; i++) {
            int tier = i;
            SPECIALISTS.add(ITEMS.registerItem(tiers[tier]+"_"+element+"_wand",
                p -> new Wand(p,tier,capacities[tier],element)));
        }
    }

    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, "ebwizardry");
    static final DeferredHolder<MobEffect,Paralysis> PARALYSIS = EFFECTS.register("paralysis", Paralysis::new);
    static final DeferredHolder<MobEffect,StaticAura> AURA = EFFECTS.register("static_aura", StaticAura::new);
    static final DeferredHolder<MobEffect,Frost> CHILL = EFFECTS.register("frost", Frost::new);
    static final DeferredHolder<MobEffect,Protection> WARD = EFFECTS.register("ward", () -> new Protection(Protection.Kind.WARD));
    static final DeferredHolder<SoundEvent,SoundEvent> ICE = SOUNDS.register("spell.ice", SoundEvent::createVariableRangeEvent);

    static final DeferredHolder<SoundEvent,SoundEvent> WHOOSH = SOUNDS.register("spell.ice_charge", SoundEvent::createVariableRangeEvent);

    public Wizardry(IEventBus bus,net.neoforged.fml.ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SYNCED,ServerSettings.SPEC);
        EFFECTS.register("oakflesh", () -> new Protection(Protection.Kind.OAK));
        EFFECTS.register("ironflesh", () -> new Protection(Protection.Kind.IRON));
        EFFECTS.register("diamondflesh", () -> new Protection(Protection.Kind.DIAMOND));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Protection::reduceMagic);
        Travel.install();
        Battle.install();
        EFFECTS.register(bus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(StaticAura::defend);
        Paralysis.install();
        Charge.install();
        WandUpgrade.install();
        WizardArmour.install();
        Mage.install(bus);
        WildMobs.install(bus);
        Summons.install(bus);
        Terrain.install();
        Routes.install();
        Control.install();
        Gear.install();
        Cataclysm.install();
        Zone.install();
        Field.install();
        Study.TYPES.register(bus);
        ITEMS.registerSimpleItem("crystal_shard");
        var ore = BLOCKS.registerBlock("crystal_ore", props -> new net.minecraft.world.level.block.DropExperienceBlock(
            net.minecraft.util.valueproviders.UniformInt.of(1,4), props.strength(3f).requiresCorrectToolForDrops()));
        ITEMS.registerSimpleBlockItem("crystal_ore", ore);
        for (String suffix : java.util.List.of("", "_fire","_ice","_lightning","_necromancy","_earth","_sorcery","_healing")) {
            String id = "crystal_block"+suffix;
            var block = BLOCKS.registerSimpleBlock(id, props -> props.strength(5f,10f).requiresCorrectToolForDrops());
            ITEMS.registerSimpleBlockItem(id,block);
        }
        for (String school : java.util.List.of("fire","ice","lightning","necromancy","earth","sorcery","healing"))
            registerSchool(school);
        TABS.register("wizardry", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.ebwizardry"))
            .icon(() -> WAND.get().getDefaultInstance())
            .displayItems((params,out) -> ITEMS.getEntries().forEach(entry -> { if (!(entry.get() instanceof Gear)) out.accept(entry.get()); })).build());
        TABS.register(bus);
        for (String name : java.util.List.of("magic_missile", "fireball", "frost_ray", "heal", "blink",
                "agility", "darkvision", "fire_resistance", "water_breathing", "invisibility", "font_of_vitality",
                "thunderbolt", "dart", "firebolt", "ice_shard", "lightning_arrow", "ice_lance", "darkness_orb",
                "ward", "greater_ward", "oakflesh", "ironflesh", "diamondflesh",
                "firebomb","spark_bomb","poison_bomb","ice_charge","force_orb","smoke_bomb",
                "heal_ally","group_heal","greater_heal","cure_effects","replenish_hunger","satiety","leap","evade",
                "flame_ray","lightning_ray","life_drain","ray_of_purification","chain_lightning","lightning_pulse","lightning_bolt","lightning_web",
                "arc","blinding_flash","charge","paralysis","homing_spark","lightning_disc","static_aura","lightning_hammer","lightning_sigil","stormcloud","invoke_weather","thunderstorm","summon_lightning_wraith","summon_storm_elemental","fire_sigil","frost_sigil","summon_ice_wraith","summon_snow_golem","summon_blaze","summon_zombie","summon_skeleton","summon_wither_skeleton","summon_skeleton_legion","spider_swarm","silverfish_swarm","vex_swarm","summon_iron_golem","summon_ice_giant",
                "poison","wither","freeze","ignite","whirlwind","banish","mind_trick","containment","arcane_jammer","reversal","plague_of_darkness","forests_curse","shockwave","enrage","intimidate","invigorating_presence","empowering_presence","font_of_mana","fireskin","ice_shroud",
                "fire_breath","guardian_beam","iceball","force_arrow",
                "levitation","glide","flight","shield","shadow_ward",
                "pocket_workbench","pocket_furnace","phase_step",
                "curse_of_soulbinding","curse_of_enfeeblement","curse_of_undeath","mark_sacrifice","transience","remove_curse",
                "ring_of_fire","healing_aura","blizzard","radiant_totem","withering_totem","arrow_rain","hailstorm","combustion_rune","snare","forcefield","zombie_apocalypse","tornado","boulder","decay","fangs","celestial_smite","detonate",
                "light","conjure_block","spectral_pathway","cobwebs","forest_of_thorns","frost_barrier","wall_of_frost","permafrost","arcane_lock","mine","telekinesis","growth_aura","divination","vanishing_box","speed_time",
                "dragon_fireball","wither_skull","shulker_bullet","greater_fireball","earthquake","firestorm","ice_age","ice_spikes","disintegration","meteor",
                "black_hole",
                "conjure_armour","conjure_bow","conjure_sword","conjure_pickaxe","frost_axe","flaming_axe","flamecatcher","imbue_weapon","freezing_weapon","flaming_weapon",
                "summon_phoenix","summon_shadow_wraith","summon_spirit_wolf","summon_spirit_horse",
                "metamorphosis","decoy",
                "bubble","entrapment","slime","ice_statue","petrify","possession","mind_control","muffle","mirage","frost_step","slow_time","sixth_sense",
                "grapple","greater_telekinesis","transportation","clairvoyance","resurrection",
                "snowball")) {
            BOOKS.put(name, ITEMS.registerItem("spell_book_" + name, p -> new SpellBook(p,
                net.minecraft.resources.Identifier.fromNamespaceAndPath("ebwizardry", name))));
        }
        for (String name : Channel.NAMES) {
            for (String phase : java.util.List.of(".start",".end")) {
                RAY_SOUNDS.put(name+phase, SOUNDS.register("spell."+name+phase,SoundEvent::createVariableRangeEvent));
            }
        }
        SOUNDS.register(bus);
        ITEMS.registerSimpleBlockItem("arcane_workbench", TABLE);
        BLOCKS.register(bus);
        Wand.DATA.register(bus);
        bus.addListener((NewDatapackRegistryEvent e) -> e.worldRegistry(Spell.KEY, Spell.CODEC));
        Magic.install();
        if (Boolean.getBoolean("ebwizardry.tests")) Checks.install(bus);
        ITEMS.register(bus);
    }
}
