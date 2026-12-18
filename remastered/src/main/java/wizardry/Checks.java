package wizardry;

import java.util.function.Consumer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

final class Checks {
    static void install(IEventBus bus) {
        DeferredRegister<Consumer<GameTestHelper>> functions = DeferredRegister.create(Registries.TEST_FUNCTION, "ebwizardry");
        var check = functions.register("casting", () -> Checks::casting);
        var construct=functions.register("hammer", () -> Checks::hammer);
        var fields=functions.register("fields", () -> Checks::fields);
        var weather=functions.register("weather", () -> Checks::weather);
        var summons=functions.register("summons", () -> Checks::summons);
        var sigils=functions.register("sigils", () -> Checks::sigils);
        var icepet=functions.register("icepet", () -> Checks::icepet);
        var familiars=functions.register("familiars", () -> Checks::familiars);
        var snowshot=functions.register("snowshot", () -> Checks::snowshot);
        var bounds=functions.register("bounds", () -> Checks::bounds);
        var army=functions.register("army", () -> Checks::army);
        var battle=functions.register("battle", () -> Checks::battle);
        var travel=functions.register("travel", () -> Checks::travel);
        var zones=functions.register("zones", () -> Checks::zones);
        var terrain=functions.register("terrain", () -> Checks::terrain);
        var cataclysm=functions.register("cataclysm", () -> Checks::cataclysm);
        var gear=functions.register("gear", () -> Checks::gear);
        var spirits=functions.register("spirits", () -> Checks::spirits);
        var control=functions.register("control", () -> Checks::control);
        var routes=functions.register("routes", () -> Checks::routes);
        var revival=functions.register("revival", () -> Checks::revival);
        var legend=functions.register("legend", () -> Checks::legend);
        var shadow=functions.register("shadow", () -> Checks::shadow);
        var mages=functions.register("mages", () -> Checks::mages);
        var magestate=functions.register("magestate", () -> Checks::magestate);
        var mageloot=functions.register("mageloot", () -> Checks::mageloot);
        var magemana=functions.register("magemana", () -> Checks::magemana);
        var variants=functions.register("variants", () -> Checks::variants);
        var slimerider=functions.register("slimerider", () -> Checks::slimerider);
        var remnant=functions.register("remnant", () -> Checks::remnant);
        var wild=functions.register("wild", () -> Checks::wild);
        var obstacle=functions.register("obstacle", () -> Checks::obstacle);
        var biomes=functions.register("biomes", () -> Checks::biomes);
        var customers=functions.register("customers", () -> Checks::customers);
        var outfit=functions.register("outfit", () -> Checks::outfit);
        var identify=functions.register("identify", () -> Checks::identify);
        var upgrade=functions.register("upgrade", () -> Checks::upgrade);
        var enchanted=functions.register("enchanted", () -> Checks::enchanted);
        var magearea=functions.register("magearea", () -> Checks::magearea);
        var magepierce=functions.register("magepierce", () -> Checks::magepierce);
        var magecrowd=functions.register("magecrowd", () -> Checks::magecrowd);
        var magechain=functions.register("magechain", () -> Checks::magechain);
        var mageguide=functions.register("mageguide", () -> Checks::mageguide);
        var mageretry=functions.register("mageretry", () -> Checks::mageretry);
        var shop=functions.register("shop", () -> Checks::shop);
        var repertoire=functions.register("repertoire", () -> Checks::repertoire);
        var magebeam=functions.register("magebeam", () -> Checks::magebeam);
        var interrupt=functions.register("interrupt", () -> Checks::interrupt);
        var mageeffects=functions.register("mageeffects", () -> Checks::mageeffects);
        functions.register(bus);
        bus.addListener((RegisterGameTestsEvent event) -> {
            var environment = event.registerEnvironment(Identifier.parse("ebwizardry:default"));
            event.registerTest(weather.getId(),data -> new FunctionGameTestInstance(weather.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:weather")),Identifier.parse("ebwizardry:weather_range"),700,0,true));
            event.registerTest(summons.getId(),data -> new FunctionGameTestInstance(summons.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:summons")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(sigils.getId(),data -> new FunctionGameTestInstance(sigils.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:sigils")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(icepet.getId(),data -> new FunctionGameTestInstance(icepet.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:icepet")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(familiars.getId(),data -> new FunctionGameTestInstance(familiars.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:familiars")),Identifier.parse("ebwizardry:test_range"),740,0,true));
            event.registerTest(snowshot.getId(),data -> new FunctionGameTestInstance(snowshot.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:snowshot")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(bounds.getId(),data -> new FunctionGameTestInstance(bounds.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:bounds")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(army.getId(),data -> new FunctionGameTestInstance(army.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:army")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(battle.getId(),data -> new FunctionGameTestInstance(battle.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:battle")),Identifier.parse("ebwizardry:weather_range"),700,0,true));
            event.registerTest(travel.getId(),data -> new FunctionGameTestInstance(travel.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:travel")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(zones.getId(),data -> new FunctionGameTestInstance(zones.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:zones")),Identifier.parse("ebwizardry:weather_range"),700,0,true));
            event.registerTest(terrain.getId(),data -> new FunctionGameTestInstance(terrain.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:terrain")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(cataclysm.getId(),data -> new FunctionGameTestInstance(cataclysm.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:cataclysm")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(gear.getId(),data -> new FunctionGameTestInstance(gear.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:gear")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(spirits.getId(),data -> new FunctionGameTestInstance(spirits.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:spirits")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(control.getId(),data -> new FunctionGameTestInstance(control.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:control")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(routes.getId(),data -> new FunctionGameTestInstance(routes.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:routes")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(revival.getId(),data -> new FunctionGameTestInstance(revival.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:revival")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(legend.getId(),data -> new FunctionGameTestInstance(legend.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:legend")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(shadow.getId(),data -> new FunctionGameTestInstance(shadow.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:shadow")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(mages.getId(),data -> new FunctionGameTestInstance(mages.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:mages")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(magestate.getId(),data -> new FunctionGameTestInstance(magestate.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:magestate")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(mageloot.getId(),data -> new FunctionGameTestInstance(mageloot.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:mageloot")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(magemana.getId(),data -> new FunctionGameTestInstance(magemana.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:magemana")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(variants.getId(),data -> new FunctionGameTestInstance(variants.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:variants")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(slimerider.getId(),data -> new FunctionGameTestInstance(slimerider.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:slimerider")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(remnant.getId(),data -> new FunctionGameTestInstance(remnant.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:remnant")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(wild.getId(),data -> new FunctionGameTestInstance(wild.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:wild")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(obstacle.getId(),data -> new FunctionGameTestInstance(obstacle.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:obstacle")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(biomes.getId(),data -> new FunctionGameTestInstance(biomes.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:biomes")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(customers.getId(),data -> new FunctionGameTestInstance(customers.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:customers")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(outfit.getId(),data -> new FunctionGameTestInstance(outfit.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:outfit")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(identify.getId(),data -> new FunctionGameTestInstance(identify.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:identify")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(upgrade.getId(),data -> new FunctionGameTestInstance(upgrade.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:upgrade")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(enchanted.getId(),data -> new FunctionGameTestInstance(enchanted.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:enchanted")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(magearea.getId(),data -> new FunctionGameTestInstance(magearea.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:magearea")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(magepierce.getId(),data -> new FunctionGameTestInstance(magepierce.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:magepierce")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(magecrowd.getId(),data -> new FunctionGameTestInstance(magecrowd.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:magecrowd")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(magechain.getId(),data -> new FunctionGameTestInstance(magechain.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:magechain")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(mageguide.getId(),data -> new FunctionGameTestInstance(mageguide.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:mageguide")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(mageretry.getId(),data -> new FunctionGameTestInstance(mageretry.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:mageretry")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(shop.getId(),data -> new FunctionGameTestInstance(shop.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:shop")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(repertoire.getId(),data -> new FunctionGameTestInstance(repertoire.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:repertoire")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(magebeam.getId(),data -> new FunctionGameTestInstance(magebeam.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:magebeam")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(interrupt.getId(),data -> new FunctionGameTestInstance(interrupt.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:interrupt")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(mageeffects.getId(),data -> new FunctionGameTestInstance(mageeffects.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:mageeffects")),Identifier.parse("ebwizardry:test_range"),700,0,true));
            event.registerTest(fields.getId(),data -> new FunctionGameTestInstance(fields.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:fields")),Identifier.parse("ebwizardry:test_range"),630,0,true));
            event.registerTest(construct.getId(), data -> new FunctionGameTestInstance(construct.getKey(),data),
                new TestData<>(event.registerEnvironment(Identifier.parse("ebwizardry:storm")),net.minecraft.world.level.Level.OVERWORLD,Identifier.parse("ebwizardry:test_range"),
                    630,0,true,net.minecraft.world.level.block.Rotation.NONE,false,1,1,true,12));
            event.registerTest(check.getId(), data -> new FunctionGameTestInstance(check.getKey(), data),
                new TestData<>(environment, Identifier.parse("ebwizardry:test_range"), 250, 0, true));
        });
    }

    static void weather(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var level=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(11,1,11)));
        p.teleportTo(at.x,at.y,at.z);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("invoke_weather","thunderstorm","none","none","none"));
        var server=level.getServer();
        var data=server.getWeatherData();
        server.setWeatherParameters(6000,0,false,false);
        h.assertTrue(!Magic.cast(p,wand,14) && Magic.cast(p,wand,15),"rain charge");
        h.assertTrue(data.isRaining() && data.getRainTime()>=6000 && data.getRainTime()<18000 && Wand.mana(wand)==2470,"rain");
        expireCooldown(h,p,wand,100);
        h.assertTrue(Magic.cast(p,wand,15) && !data.isRaining() && !data.isThundering(),"clear");
        expireCooldown(h,p,wand,100);
        wand.set(Wand.SLOT.get(),1);
        h.setBlock(11,4,11,Blocks.STONE);
        h.assertTrue(!Magic.cast(p,wand,20) && Wand.mana(wand)==2440,"storm roof");
        h.setBlock(11,4,11,Blocks.AIR);
        var victim=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,12,1,11);
        var spell=Magic.lookup(p,"thunderstorm");
        spell.chain().orElseThrow().branch(p,at,1,false,new java.util.HashSet<>());
        h.assertTrue(victim.getHealth()==90,"storm arc");
        h.assertTrue(Magic.cast(p,wand,20) && Wand.mana(wand)==2340,"storm cast");
        expireCooldown(h,p,wand,250);
        h.succeed();
    }

    static void summons(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var level=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(5,1,3)));
        p.teleportTo(at.x,at.y,at.z);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("summon_lightning_wraith","summon_storm_elemental","none","none","none"));
        h.assertTrue(!Magic.cast(p,wand,9) && Magic.cast(p,wand,10) && Wand.mana(wand)==2460,"wraith cast");
        var w=reloadMob(h,level.getEntitiesOfClass(Summons.BlazeMinion.class,p.getBoundingBox().inflate(3)).getFirst());
        h.assertTrue(!Burst.canHit(p,w) && w.getHealth()==20 && w.shouldBeSaved(),"wraith bond");
        w.teleportTo(at.x,at.y,at.z+1);
        var enemy=h.spawnWithNoFreeWill(EntityTypes.HUSK,5,1,9);
        var ally=h.spawnWithNoFreeWill(EntityTypes.HUSK,6,1,6);
        var board=level.getScoreboard();
        var team=board.addPlayerTeam("pets"+p.getId());
        board.addPlayerToTeam(ally.getScoreboardName(),team);
        board.addPlayerToTeam(p.getScoreboardName(),team);
        h.runAfterDelay(50,()->h.assertTrue(enemy.getHealth()==20 && w.getTarget()==enemy,"wraith windup "+w.getTarget()));
        h.runAfterDelay(65,()->{
            h.assertTrue(enemy.getHealth()==17,"arc "+enemy.getHealth());
            enemy.discard();
            w.setNoAi(true);
            expireCooldown(h,p,wand,200);
            wand.set(Wand.SLOT.get(),1);
            h.assertTrue(!Magic.cast(p,wand,19) && Magic.cast(p,wand,20) && Wand.mana(wand)==2360,"elemental cast");
            var elemental=reloadMob(h,level.getEntitiesOfClass(Summons.Elemental.class,p.getBoundingBox().inflate(3)).getFirst());
            h.assertTrue(!Burst.canHit(p,elemental) && elemental.getHealth()==30,"elemental bond");
            elemental.teleportTo(at.x,at.y,at.z+1);
            var target=h.spawnWithNoFreeWill(EntityTypes.HUSK,5,1,9);
            h.runAfterDelay(22,()->{
                h.assertTrue(target.getHealth()==8,"disc "+target.getHealth()+" "+elemental.getTarget());
                target.discard();
                // Leave the wraith immobilised to verify expiry even without AI ticks.
            });
            h.runAfterDelay(605,()->{
                h.assertTrue(w.isRemoved() && elemental.isRemoved() && ally.getHealth()==20,"summon expiry or friendly fire");
                board.removePlayerTeam(team);
                h.succeed();
            });
        });
        h.runAfterDelay(590,()->h.assertTrue(!w.isRemoved(),"early despawn"));
    }

    static void sigils(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(5,1,1)));
        p.teleportTo(at.x,at.y,at.z);
        p.setYRot(0);
        p.setXRot((float)Math.toDegrees(Math.atan2(p.getEyeHeight(),5)));
        var wand=new ItemStack(Wizardry.WAND.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("fire_sigil","frost_sigil","none","none","none"));
        h.assertTrue(Magic.cast(p,wand,0) && Wand.mana(wand)==990,"fire placement");
        var fire=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,6);
        h.runAfterDelay(4,()->{
            h.assertTrue(fire.getHealth()==94 && fire.getRemainingFireTicks()>=195,"fire "+fire.getHealth()+" "+fire.getRemainingFireTicks());
            fire.discard();
            expireCooldown(h,p,wand,20);
            wand.set(Wand.SLOT.get(),1);
            h.assertTrue(Magic.cast(p,wand,0) && Wand.mana(wand)==980,"frost placement");
            var ice=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,6);
            h.runAfterDelay(4,()->{
                var effect=ice.getEffect(Wizardry.CHILL);
                h.assertTrue(ice.getHealth()==92 && effect!=null && effect.getDuration()>=195
                    && effect.getAmplifier()==1,"frost "+ice.getHealth());
                h.succeed();
            });
        });
    }

    static void icepet(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var level=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(5,1,3)));
        p.teleportTo(at.x,at.y,at.z);
        var wand=new ItemStack(Wizardry.ADVANCED.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("summon_ice_wraith","none","none","none","none"));
        h.assertTrue(!Magic.cast(p,wand,9) && Magic.cast(p,wand,10) && Wand.mana(wand)==1460,"ice wraith cast");
        var w=reloadMob(h,level.getEntitiesOfClass(Summons.BlazeMinion.class,p.getBoundingBox().inflate(3)).getFirst());
        h.assertTrue(Burst.frostImmune(w) && !Burst.canHit(p,w),"ice bond");
        w.teleportTo(at.x,at.y,at.z+1);
        var enemy=h.spawnWithNoFreeWill(EntityTypes.HUSK,5,1,9);
        h.runAfterDelay(55,()->h.assertTrue(enemy.getHealth()==20,"early frost"));
        h.runAfterDelay(70,()->{
            h.assertTrue(enemy.getHealth()==14 && enemy.hasEffect(Wizardry.CHILL),"ice shard "+enemy.getHealth());
            enemy.discard();
        });
        h.runAfterDelay(605,()->{
            h.assertTrue(w.isRemoved(),"ice expiry");
            h.succeed();
        });
    }

    static net.minecraft.world.entity.Mob reloadMob(GameTestHelper h,net.minecraft.world.entity.Mob mob) {
        var level=h.getLevel();
        var reporter=net.minecraft.util.ProblemReporter.DISCARDING;
        var output=net.minecraft.world.level.storage.TagValueOutput.createWithContext(reporter,level.registryAccess());
        var bond=mob.getData(Summons.DATA);
        h.assertTrue(mob.save(output),"entity save");
        var input=net.minecraft.world.level.storage.TagValueInput.create(reporter,level.registryAccess(),output.buildResult());
        var copy=(net.minecraft.world.entity.Mob)net.minecraft.world.entity.EntityType.create(
            mob.getType(),input,level,net.minecraft.world.entity.EntitySpawnReason.LOAD).orElseThrow();
        h.assertTrue(copy.getUUID().equals(mob.getUUID()) && copy.hasData(Summons.DATA)
            && bond.equals(copy.getData(Summons.DATA)),"restored bond "+mob.getType());
        mob.discard();
        h.assertTrue(level.addFreshEntity(copy),"entity reinsertion");
        return copy;
    }

    static void familiars(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var level=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(5,1,2)));
        p.teleportTo(at.x,at.y,at.z);
        var wand=new ItemStack(Wizardry.ADVANCED.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("summon_blaze","summon_snow_golem","none","none","none"));
        h.assertTrue(!Magic.cast(p,wand,9) && Magic.cast(p,wand,10) && Wand.mana(wand)==1460,"blaze charge");
        var original=level.getEntitiesOfClass(Summons.BlazeMinion.class,p.getBoundingBox().inflate(3)).getFirst();
        var blaze=reloadMob(h,original);
        blaze.teleportTo(at.x,at.y,at.z+1);
        h.assertTrue(blaze.fireImmune() && blaze.isSensitiveToWater() && !Burst.canHit(p,blaze),"blaze traits");
        var victim=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,5,1,9);
        var ally=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,5,1,6);
        var board=level.getScoreboard();
        var team=board.addPlayerTeam("fire"+p.getId());
        board.addPlayerToTeam(ally.getScoreboardName(),team);
        board.addPlayerToTeam(p.getScoreboardName(),team);
        h.runAfterDelay(50,()->h.assertTrue(victim.getHealth()==24 && blaze.getTarget()==victim,"blaze windup"));
        h.runAfterDelay(90,()->{
            h.assertTrue(victim.getHealth()<=19 && victim.isOnFire(),"fireball "+victim.getHealth());
            h.assertTrue(ally.getHealth()==24 && !ally.isOnFire(),"ally caught fire");
            victim.discard();
            ally.discard();
            board.removePlayerTeam(team);
            expireCooldown(h,p,wand,200);
            wand.set(Wand.SLOT.get(),1);
            h.assertTrue(Magic.cast(p,wand,0) && Wand.mana(wand)==1445,"snow charge");
            var snow=reloadMob(h,level.getEntitiesOfClass(net.minecraft.world.entity.animal.golem.SnowGolem.class,
                p.getBoundingBox().inflate(4)).getFirst());
            h.assertTrue(snow.getType()==EntityTypes.SNOW_GOLEM && !Burst.canHit(p,snow),"vanilla golem");
            snow.setTarget(blaze);
            h.assertTrue(snow.getTarget()==null,"friendly targeting");
            snow.setPermanentlyInvulnerable(true);
            h.runAfterDelay(605,()->{
                h.assertTrue(blaze.isRemoved() && snow.isAlive(),"expiry");
                h.succeed();
            });
        });
    }

    static void snowshot(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(5,1,2)));
        p.teleportTo(at.x,at.y,at.z);
        p.setYRot(0);
        p.setXRot(5);
        var wand=new ItemStack(Wizardry.NOVICE.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("snowball","none","none","none","none"));
        wand.set(Wand.MANA.get(),1);
        var victim=h.spawnWithNoFreeWill(EntityTypes.BLAZE,5,1,7);
        h.assertTrue(Magic.cast(p,wand,0) && Wand.mana(wand)==0,"snowball payment");
        expireCooldown(h,p,wand,1);
        h.assertTrue(!Magic.cast(p,wand,0),"zero mana");
        h.runAfterDelay(10,()->{
            h.assertTrue(victim.getHealth()==17,"snowball "+victim.getHealth());
            h.succeed();
        });
    }

    static void bounds(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,5)));
        p.teleportTo(at.x,at.y,at.z);
        var wand=new ItemStack(Wizardry.WAND.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("summon_snow_golem","none","none","none","none"));
        for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) if (x*x+z*z>0 && x*x+z*z<=4)
            for (int y=1;y<=3;y++) h.setBlock(6+x,y,5+z,Blocks.STONE);
        h.assertTrue(!Magic.cast(p,wand,0) && Wand.mana(wand)==1000 && !p.getCooldowns().isOnCooldown(wand),
            "blocked summon charged");
        for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) if (x*x+z*z>0 && x*x+z*z<=4)
            for (int y=1;y<=3;y++) h.setBlock(6+x,y,5+z,Blocks.AIR);
        int limit=ServerSettings.LIMIT.get();
        for (int i=0;i<limit;i++) {
            h.assertTrue(Magic.cast(p,wand,0),"summon below cap "+i);
            expireCooldown(h,p,wand,20);
            var golem=p.level().getEntitiesOfClass(net.minecraft.world.entity.animal.golem.SnowGolem.class,
                p.getBoundingBox().inflate(3)).getFirst();
            golem.teleportTo(at.x+4,at.y,at.z+3);
        }
        int mana=Wand.mana(wand);
        h.assertTrue(!Magic.cast(p,wand,0) && Wand.mana(wand)==mana,"limit charged");
        var golems=p.level().getEntitiesOfClass(net.minecraft.world.entity.animal.golem.SnowGolem.class,
            p.getBoundingBox().inflate(7),g->g.hasData(Summons.DATA) && g.getData(Summons.DATA).owner().equals(p.getUUID()));
        h.assertTrue(golems.size()==limit,"count mismatch");
        if (limit>0) {
            golems.getFirst().discard();
            h.assertTrue(Magic.cast(p,wand,0),"slot not released");
        }
        h.succeed();
    }

    static void army(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var level=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,5)));
        p.teleportTo(at.x,at.y,at.z);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        for (var entry:Army.TYPES.entrySet()) {
            var name=entry.getKey();
            if (name.startsWith("summon_spirit_") || name.equals("decoy")) continue;
            var spell=Magic.lookup(p,name);
            wand.set(Wand.MANA.get(),spell.cost()-1);
            wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
            h.assertTrue(!Magic.cast(p,wand,spell.charge()),"low mana "+name);
            wand.set(Wand.MANA.get(),spell.cost());
            h.assertTrue(Magic.cast(p,wand,spell.charge()) && Wand.mana(wand)==0,"cast "+name);
            var list=level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(6),
                m->m.hasData(Summons.DATA) && !m.isRemoved());
            h.assertTrue(list.size()==Math.min(ServerSettings.LIMIT.get(),spell.special().count()),"count "+name+" "+list.size());
            int bows=0;
            for (var mob:list) {
                var bond=mob.getData(Summons.DATA);
                h.assertTrue(mob.getType()==entry.getValue() && bond.owner().equals(p.getUUID())
                    && bond.expires()==level.getGameTime()+spell.special().lifetime() && !Burst.canHit(p,mob),"bond "+name);
                if (mob.getMainHandItem().is(net.minecraft.world.item.Items.BOW)) bows++;
                if (name.endsWith("legion")) h.assertTrue(mob.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST)
                    .is(net.minecraft.world.item.Items.CHAINMAIL_CHESTPLATE),"legion chest");
                mob.discard();
            }
            if (name.endsWith("legion")) h.assertTrue(bows==3,"archers");
            expireCooldown(h,p,wand,spell.cooldown());
        }
        h.succeed();
    }

    static void battle(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        var pos=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(11,1,9)));
        p.teleportTo(pos.x,pos.y,pos.z);
        p.setXRot(0);
        p.setYRot(0);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        for (var name:"poison wither freeze ignite whirlwind banish mind_trick containment arcane_jammer reversal plague_of_darkness forests_curse shockwave enrage intimidate invigorating_presence empowering_presence font_of_mana fireskin ice_shroud".split(" ")) {
            var target=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,11,1,12);
            var s=Magic.lookup(p,name);
            var old=target.position();
            p.removeAllEffects();
            if (name.equals("reversal")) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,200));
            wand.set(Wand.MANA.get(),s.cost());
            wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
            h.assertTrue(Magic.cast(p,wand,s.charge()) && Wand.mana(wand)==0,"cast "+name);
            boolean ok=switch(name) {
                case "freeze" -> target.hasEffect(Wizardry.CHILL);
                case "ignite" -> target.isOnFire();
                case "poison","forests_curse" -> target.hasEffect(net.minecraft.world.effect.MobEffects.POISON);
                case "wither","plague_of_darkness" -> target.hasEffect(net.minecraft.world.effect.MobEffects.WITHER);
                case "banish" -> target.position().distanceTo(old)>=7.99;
                case "whirlwind","shockwave" -> target.getDeltaMovement().y>0;
                case "enrage" -> target.getLastHurtByMob()==p;
                case "mind_trick" -> target.hasEffect(Battle.TRICK);
                case "containment" -> target.hasEffect(Battle.CAGE);
                case "arcane_jammer" -> target.hasEffect(Battle.JAM);
                case "intimidate" -> target.hasEffect(Battle.FEAR);
                case "reversal" -> target.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS) && p.getActiveEffects().isEmpty();
                case "invigorating_presence" -> p.hasEffect(net.minecraft.world.effect.MobEffects.STRENGTH);
                case "font_of_mana" -> Battle.cost(p,10)==5;
                case "empowering_presence" -> Math.abs(Battle.power(p)-1.15)<.001;
                case "fireskin" -> p.hasEffect(Battle.FIRE);
                case "ice_shroud" -> p.hasEffect(Battle.ICE);
                default -> false;
            };
            h.assertTrue(ok,"effect "+name);
            target.discard();
            expireCooldown(h,p,wand,s.cooldown());
        }
        p.removeAllEffects();
        var target=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,11,1,14);
        wand.set(Wand.MANA.get(),200);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("force_arrow","iceball","none","none","none"));
        h.assertTrue(Magic.cast(p,wand,Magic.lookup(p,"force_arrow").charge()),"arrow");
        h.runAfterDelay(15,()->{
            h.assertTrue(target.getHealth()==93 && Wand.mana(wand)==185,"force impact");
            expireCooldown(h,p,wand,20);
            wand.set(Wand.SLOT.get(),1);
            var ice=Magic.lookup(p,"iceball");
            h.assertTrue(Magic.cast(p,wand,ice.charge()) && Wand.mana(wand)==185-ice.cost(),"iceball");
            h.runAfterDelay(12,()->{
                h.assertTrue(target.getHealth()==88 && target.hasEffect(Wizardry.CHILL),"ice impact");
                h.succeed();
            });
        });
    }

    static void travel(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        var pos=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(5,1,1)));
        p.teleportTo(pos.x,pos.y,pos.z);
        p.setXRot(0);
        p.setYRot(0);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        var t=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,5);
        for (var name:"levitation glide flight shield shadow_ward curse_of_soulbinding curse_of_enfeeblement curse_of_undeath mark_sacrifice remove_curse pocket_furnace pocket_workbench phase_step transience".split(" ")) {
            p.removeAllEffects();
            p.setDeltaMovement(0,-.5,0);
            if (name.equals("remove_curse")) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(Battle.WEAK,-1));
            if (name.equals("pocket_furnace")) p.getInventory().setItem(2,new ItemStack(net.minecraft.world.item.Items.RAW_IRON,7));
            if (name.equals("phase_step")) {
                t.discard();
                h.setBlock(5,1,3,Blocks.STONE);
                h.setBlock(5,2,3,Blocks.STONE);
            }
            var s=Magic.lookup(p,name);
            wand.set(Wand.MANA.get(),200);
            wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
            boolean continuous=Travel.CHANNELS.contains(name);
            if (continuous) p.startUsingItem(InteractionHand.MAIN_HAND);
            boolean success=continuous ? Channel.pulse(p,wand,name,s.charge()) : Magic.cast(p,wand,s.charge());
            h.assertTrue(success && Wand.mana(wand)==200-(continuous ? s.channelCost(0):s.cost()),"payment "+name);
            boolean ok=switch(name) {
                case "levitation" -> p.getDeltaMovement().y>-.5;
                case "glide" -> Math.abs(p.getDeltaMovement().y+.1)<.001;
                case "flight" -> p.getDeltaMovement().z>0;
                case "shield" -> p.hasEffect(net.minecraft.world.effect.MobEffects.RESISTANCE);
                case "shadow_ward" -> Channel.using(p,name);
                case "curse_of_soulbinding" -> t.hasEffect(Battle.SOUL) && p.getData(Battle.LINKS).contains(t.getUUID());
                case "curse_of_enfeeblement" -> t.getMaxHealth()==80;
                case "curse_of_undeath" -> t.hasEffect(Battle.UNDEAD);
                case "mark_sacrifice" -> t.hasEffect(Battle.MARK);
                case "remove_curse" -> !p.hasEffect(Battle.WEAK);
                case "pocket_workbench" -> p.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu;
                case "pocket_furnace" -> p.getInventory().getItem(2).getCount()==2 &&
                    p.getInventory().countItem(net.minecraft.world.item.Items.IRON_INGOT)==5;
                case "phase_step" -> p.getZ()>pos.z+2;
                case "transience" -> p.hasEffect(Battle.GHOST) && p.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY);
                default -> false;
            };
            h.assertTrue(ok,"travel "+name);
            if (name.equals("pocket_workbench")) p.closeContainer();
            if (continuous) p.stopUsingItem();
            expireCooldown(h,p,wand,s.cooldown());
        }
        h.succeed();
    }

    static void zones(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var world=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(11,1,6)));
        p.teleportTo(at.x,at.y,at.z);
        p.setYRot(0);
        p.setXRot((float)Math.toDegrees(Math.atan2(p.getEyeHeight(),5)));
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        for (var name:"ring_of_fire healing_aura blizzard radiant_totem withering_totem arrow_rain hailstorm combustion_rune snare forcefield zombie_apocalypse tornado boulder decay fangs celestial_smite detonate".split(" ")) {
            var s=Magic.lookup(p,name);
            wand.set(Wand.MANA.get(),s.cost());
            wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
            var target=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,11,1,11);
            h.assertTrue(Magic.cast(p,wand,s.charge()) && Wand.mana(wand)==0,"zone "+name);
            if (name.equals("celestial_smite") || name.equals("detonate")) h.assertTrue(target.getHealth()<100,"blast "+name);
            else if (name.equals("fangs")) {
                var fangs=world.getEntitiesOfClass(net.minecraft.world.entity.projectile.EvokerFangs.class,p.getBoundingBox().inflate(18));
                h.assertTrue(fangs.size()==10,"fang count");
                fangs.forEach(f->f.discard());
            } else {
                var zones=world.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,p.getBoundingBox().inflate(12),
                    d->d.hasData(Zone.DATA) && d.getData(Zone.DATA).name().equals(name));
                h.assertTrue(!zones.isEmpty(),"zone entity "+name);
                for (var d:zones) {
                    h.assertTrue(d.getData(Zone.DATA).owner().equals(p.getUUID()),"caster "+name);
                    if (!name.equals("snare") && !name.equals("zombie_apocalypse")) d.discard();
                }
            }
            target.discard();
            expireCooldown(h,p,wand,s.cooldown());
        }
        var victim=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,11,1,11);
        h.runAfterDelay(16,()->{
            h.assertTrue(victim.getHealth()==94 && victim.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS),"snare trigger");
            h.assertTrue(!world.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(12),
                t->t.getType()==Minions.ZOMBIE_MINION.get() && t.hasData(Summons.DATA)).isEmpty(),"apocalypse");
            h.succeed();
        });
    }

    static void terrain(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var w=p.level();
        var at=h.absolutePos(new BlockPos(6,1,2));
        var dest=at.south(3);
        p.teleportTo(at.getX()+.5,at.getY(),at.getZ()+.5);
        p.setYRot(0);
        p.setXRot((float)Math.toDegrees(Math.atan2(p.getEyeHeight(),3)));
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        for (var name:"light conjure_block wall_of_frost permafrost cobwebs arcane_lock mine telekinesis growth_aura divination vanishing_box frost_barrier forest_of_thorns spectral_pathway speed_time".split(" ")) {
            var s=Magic.lookup(p,name);
            wand.set(Wand.MANA.get(),s.cost());
            wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
            for (var b:BlockPos.betweenClosed(dest.offset(-1,0,-1),dest.offset(1,1,1))) w.removeBlock(b,false);
            switch (name) {
                case "arcane_lock" -> w.setBlockAndUpdate(dest,Blocks.BARREL.defaultBlockState());
                case "mine" -> w.setBlockAndUpdate(dest,Blocks.DIRT.defaultBlockState());
                case "telekinesis" -> w.setBlockAndUpdate(dest,Blocks.LEVER.defaultBlockState());
                case "growth_aura" -> {
                    w.setBlockAndUpdate(at.east().below(),Blocks.FARMLAND.defaultBlockState());
                    w.setBlockAndUpdate(at.east(),Blocks.WHEAT.defaultBlockState());
                }
                case "spectral_pathway" -> p.teleportTo(p.getX(),at.getY()+3,p.getZ());
            }
            boolean ok=Magic.cast(p,wand,s.charge());
            if (name.equals("speed_time") && !w.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.ADVANCE_TIME)) {
                h.assertTrue(!ok && Wand.mana(wand)==s.cost(),"clock permission");
                continue;
            }
            h.assertTrue(ok,"terrain "+name);
            var state=w.getBlockState(dest);
            switch (name) {
                case "light" -> h.assertTrue(state.is(Terrain.LIGHT.get()),name);
                case "conjure_block" -> h.assertTrue(state.is(Terrain.BRIDGE.get()),name);
                case "wall_of_frost" -> h.assertTrue(state.is(Terrain.ICE.get()),name);
                case "permafrost" -> h.assertTrue(state.is(Terrain.FROST.get()),name);
                case "cobwebs" -> h.assertTrue(state.is(Terrain.WEB.get()),name);
                case "arcane_lock" -> h.assertTrue(w.getBlockEntity(dest).getPersistentData().contains("ebwizardry_lock"),name);
                case "mine" -> h.assertTrue(state.isAir(),name);
                case "vanishing_box" -> { h.assertTrue(p.containerMenu!=p.inventoryMenu,name); p.closeContainer(); }
            }
            expireCooldown(h,p,wand,s.cooldown());
        }
        h.succeed();
    }
    static void cataclysm(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var w=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,2)));
        p.teleportTo(at.x,at.y,at.z);
        p.setYRot(0);
        p.setXRot(0);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        for (var name:"dragon_fireball wither_skull shulker_bullet greater_fireball meteor earthquake firestorm ice_age ice_spikes disintegration black_hole".split(" ")) {
            var s=Magic.lookup(p,name);
            wand.set(Wand.MANA.get(),s.cost());
            wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
            var t=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,6,1,6);
            if (name.equals("black_hole")) p.setXRot(23);
            h.assertTrue(Magic.cast(p,wand,s.charge()) && Wand.mana(wand)==0,"cast "+name);
            switch(name) {
                case "earthquake","ice_spikes","disintegration" -> h.assertTrue(t.getHealth()<100,name);
                case "ice_age" -> h.assertTrue(t.hasEffect(Wizardry.CHILL),name);
                case "firestorm" -> h.assertTrue(t.isOnFire(),name);
                default -> {
                    var found=w.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,p.getBoundingBox().inflate(10,55,10),e->e.hasData(Zone.DATA));
                    h.assertTrue(found.size()==1 && found.getFirst().getData(Zone.DATA).name().equals(name),name);
                    found.forEach(e->e.discard());
                }
            }
            t.discard();
            expireCooldown(h,p,wand,s.cooldown());
        }
        h.succeed();
    }
    static void gear(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        for (var name:"conjure_armour conjure_sword conjure_pickaxe conjure_bow frost_axe flaming_axe flamecatcher flaming_weapon freezing_weapon imbue_weapon".split(" ")) {
            var s=Magic.lookup(p,name);
            wand.set(Wand.MANA.get(),s.cost());
            wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
            var sword=new ItemStack(net.minecraft.world.item.Items.IRON_SWORD);
            p.setItemInHand(InteractionHand.OFF_HAND,sword);
            h.assertTrue(Magic.cast(p,wand,s.charge()) && Wand.mana(wand)==0,name);
            if (name.endsWith("_weapon")) {
                h.assertTrue(sword.getOrDefault(Gear.BUFF.get(),"").equals(name),name);
            } else if (name.equals("conjure_armour")) {
                for (var slot:Gear.SUIT.keySet()) h.assertTrue(p.getItemBySlot(slot).getItem() instanceof Gear,name);
            } else {
                var stack=p.getInventory().getItem(1);
                h.assertTrue(stack.getItem() instanceof Gear && stack.getOrDefault(Gear.END.get(),0L)==p.level().getGameTime()+s.param("item_lifetime"),name);
                if (name.equals("flamecatcher") || name.equals("conjure_bow")) {
                    p.setItemInHand(InteractionHand.OFF_HAND,stack.copy());
                    h.assertTrue(stack.getItem().use(p.level(),p,InteractionHand.OFF_HAND).consumesAction(),"fire "+name);
                }
                stack.set(Gear.END.get(),p.level().getGameTime());
                stack.getItem().inventoryTick(stack,p.level(),p,null);
                h.assertTrue(stack.isEmpty(),"expiry "+name);
            }
            expireCooldown(h,p,wand,s.cooldown());
        }
        h.succeed();
    }
    static void spirits(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var w=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,4)));
        p.teleportTo(at.x,at.y,at.z);
        p.setYRot(0);
        p.setXRot(8);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        for (var name:"summon_phoenix summon_shadow_wraith summon_spirit_horse summon_spirit_wolf decoy metamorphosis".split(" ")) {
            var s=Magic.lookup(p,name);
            wand.set(Wand.MANA.get(),s.cost());
            wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
            if (name.equals("metamorphosis")) h.spawnWithNoFreeWill(EntityTypes.COW,6,1,8);
            h.assertTrue(Magic.cast(p,wand,s.charge()) && Wand.mana(wand)==0,name);
            var mobs=w.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(7));
            h.assertTrue(mobs.size()==1,name+" count");
            var m=mobs.getFirst();
            if (name.equals("metamorphosis")) h.assertTrue(m.getType()==EntityTypes.MOOSHROOM,name);
            else h.assertTrue(Summons.friendly(p,m) && !Burst.canHit(p,m),name+" ally");
            if (m instanceof net.minecraft.world.entity.animal.equine.AbstractHorse horse) {
                h.assertTrue(horse.isTamed() && horse.isSaddled() && horse.getMaxHealth()==24,name);
                h.assertTrue(p.startRiding(horse,false,true) && p.getVehicle()==horse,"ride");
                p.stopRiding();
                p.teleportTo(at.x,at.y,at.z);
            }
            m.discard();
            expireCooldown(h,p,wand,s.cooldown());
        }
        h.succeed();
    }
    static void control(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var w=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,4)));
        p.setYRot(0);
        p.setXRot(0);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        for (var name:"bubble entrapment slime ice_statue petrify mind_control possession muffle mirage frost_step slow_time sixth_sense".split(" ")) {
            var s=Magic.lookup(p,name);
            p.teleportTo(at.x,at.y,at.z);
            wand.set(Wand.MANA.get(),s.cost());
            wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
            var m=h.spawnWithNoFreeWill(EntityTypes.ZOMBIE,6,1,8);
            h.assertTrue(Magic.cast(p,wand,s.charge()) && Wand.mana(wand)==0,name);
            if (name.equals("slime")) {
                h.assertTrue(m.getFirstPassenger() instanceof MagicSlime && !m.hasEffect(Wizardry.PARALYSIS),"slime rider");
                m.getFirstPassenger().discard();
            } else if (Control.BOONS.containsKey(name)) {
                h.assertTrue(p.hasEffect(Control.BOONS.get(name)),name);
                p.removeEffect(Control.BOONS.get(name));
            } else {
                var z=m.getData(Zone.DATA);
                h.assertTrue(z.name().equals(name) && z.owner().equals(p.getUUID()),name);
                if (name.equals("possession")) { h.assertTrue(p.getVehicle()==m,name); p.stopRiding(); }
                else if (!name.equals("mind_control")) h.assertTrue(m.hasEffect(Wizardry.PARALYSIS),name);
                Control.tick(m,w,new Zone(p.getUUID(),name,w.getGameTime(),1,at));
                h.assertTrue(!m.hasData(Zone.DATA),"release "+name);
            }
            m.discard();
            expireCooldown(h,p,wand,s.cooldown());
        }
        h.succeed();
    }
    static void routes(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var w=p.level();
        var at=h.absolutePos(new BlockPos(6,1,2));
        var pos=at.south(6);
        p.teleportTo(at.getX()+.5,at.getY(),at.getZ()+.5);
        p.setYRot(0);
        p.setXRot(0);
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        var block=at.south(4).above();
        w.setBlockAndUpdate(block,Blocks.DIRT.defaultBlockState());
        for (var name:"grapple greater_telekinesis clairvoyance transportation resurrection".split(" ")) {
            var s=Magic.lookup(p,name);
            wand.set(Wand.MANA.get(),s.cost());
            wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
            if (name.equals("resurrection")) {
                h.assertTrue(!Magic.cast(p,wand,s.charge()) && Wand.mana(wand)==s.cost(),"living ally");
                continue;
            }
            if (name.equals("clairvoyance")) {
                p.setShiftKeyDown(true);
                h.assertTrue(Routes.mark(p,pos.below(),net.minecraft.core.Direction.UP),"mark");
                p.setShiftKeyDown(false);
            }
            if (name.equals("transportation")) {
                h.assertTrue(!Magic.cast(p,wand,s.charge()) && Wand.mana(wand)==s.cost(),"missing circle");
                for (var b:BlockPos.betweenClosed(pos.offset(-1,0,-1),pos.offset(1,0,1)))
                    if (!b.equals(pos)) w.setBlockAndUpdate(b.immutable(),Routes.STONE.get().defaultBlockState());
                h.assertTrue(Routes.mark(p,pos.east(),net.minecraft.core.Direction.UP),"ring");
            }
            h.assertTrue(Magic.cast(p,wand,s.charge()),name);
            switch(name) {
                case "grapple" -> { h.assertTrue(p.getDeltaMovement().z>.5,name); p.setDeltaMovement(Vec3.ZERO); }
                case "greater_telekinesis" -> {
                    h.assertTrue(w.isEmptyBlock(block) && Routes.HELD.containsKey(p),name);
                    Routes.release(p);
                    h.assertTrue(!Routes.HELD.containsKey(p),"release");
                }
                case "clairvoyance" -> h.assertTrue(Routes.GUIDES.get(p).target().equals(pos),name);
                case "transportation" -> {
                    var j=Routes.TRIPS.get(p);
                    h.assertTrue(j.end()==w.getGameTime()+75 && !p.blockPosition().equals(pos),name);
                    Routes.TRIPS.put(p,new Routes.Journey(pos,w.getGameTime(),j.dimension()));
                    Routes.tick(p);
                    h.assertTrue(p.blockPosition().equals(pos),"arrival");
                }
            }
            expireCooldown(h,p,wand,s.cooldown());
        }
        h.succeed();
    }
    static void revival(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var ally=h.makeMockServerPlayerInLevel();
        var w=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,4)));
        p.teleportTo(at.x,at.y,at.z);
        ally.teleportTo(at.x+2,at.y,at.z);
        var scoreboard=w.getScoreboard();
        var team=scoreboard.addPlayerTeam("revival_test");
        scoreboard.addPlayerToTeam(p.getScoreboardName(),team);
        scoreboard.addPlayerToTeam(ally.getScoreboardName(),team);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        var s=Magic.lookup(p,"resurrection");
        wand.set(Wand.MANA.get(),s.cost());
        wand.set(Wand.BINDINGS.get(),java.util.List.of("resurrection","none","none","none","none"));
        ally.connection.markClientLoaded();
        ally.setHealth(0);
        ally.die(w.damageSources().genericKill());
        h.assertTrue(ally.isDeadOrDying() && Routes.DEATHS.containsKey(ally),"death registered");
        h.assertTrue(!Magic.cast(p,wand,s.charge()) && Wand.mana(wand)==s.cost(),"too early");
        h.runAfterDelay(205,()->{
            h.assertTrue(Magic.cast(p,wand,s.charge()) && Wand.mana(wand)==0,"revive after wait");
            var revived=ally.connection.player;
            h.assertTrue(revived!=ally && revived.isAlive() && revived.getHealth()==revived.getMaxHealth()/2,"respawn health");
            h.assertTrue(revived.level()==w && revived.distanceToSqr(at)<16,"revive position");
            scoreboard.removePlayerTeam(team);
            h.succeed();
        });
    }
    static void legend(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var level=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,3)));
        p.teleportTo(at.x,at.y,at.z);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("summon_phoenix","summon_ice_giant","none","none","none"));
        h.assertTrue(Magic.cast(p,wand,20) && Wand.mana(wand)==2350,"phoenix cost");
        var bird=(Phoenix)reloadMob(h,level.getEntitiesOfClass(Phoenix.class,p.getBoundingBox().inflate(4)).getFirst());
        bird.teleportTo(at.x,at.y,at.z+1);
        h.assertTrue(bird.getHealth()==30 && bird.fireImmune() && !Burst.canHit(p,bird),"phoenix attributes");
        var enemy=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,9);
        var ally=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,5,1,6);
        var board=level.getScoreboard();
        var team=board.addPlayerTeam("legend"+p.getId());
        board.addPlayerToTeam(p.getScoreboardName(),team);
        board.addPlayerToTeam(ally.getScoreboardName(),team);
        h.runAfterDelay(50,()->{
            h.assertTrue(enemy.getHealth()==24 && bird.getTarget()==enemy,"phoenix delay and selection");
            h.assertTrue(bird.getY()>at.y+1 && bird.getY()<at.y+4,"hover "+(bird.getY()-at.y));
        });
        h.runAfterDelay(90,()->{
            h.assertTrue(enemy.getHealth()<24 && enemy.isOnFire(),"flame ray");
            h.assertTrue(ally.getHealth()==24 && !ally.isOnFire(),"ally");
            ally.discard();
            enemy.discard();
            board.removePlayerTeam(team);
            expireCooldown(h,p,wand,400);
            wand.set(Wand.SLOT.get(),1);
            h.assertTrue(Magic.cast(p,wand,20) && Wand.mana(wand)==2250,"giant cost");
            var giant=(IceGiant)reloadMob(h,level.getEntitiesOfClass(IceGiant.class,p.getBoundingBox().inflate(4)).getFirst());
            giant.teleportTo(at.x,at.y,at.z+3);
            h.assertTrue(giant.getBbHeight()==2.9f && Burst.frostImmune(giant) && !Burst.canHit(p,giant),"giant attributes");
            var victim=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,7);
            h.assertTrue(giant.doHurtTarget(level,victim) && victim.hasEffect(Wizardry.CHILL)
                && victim.getEffect(Wizardry.CHILL).getDuration()==300,"giant frost");
            victim.discard();
            h.runAfterDelay(520,()->{
                h.assertTrue(bird.isRemoved() && giant.isAlive(),"independent lifetime");
                h.succeed();
            });
        });
    }
    static void shadow(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var level=p.level();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,2)));
        p.teleportTo(at.x,at.y,at.z);
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("summon_shadow_wraith","none","none","none","none"));
        h.assertTrue(Magic.cast(p,wand,20) && Wand.mana(wand)==2400,"wraith cost");
        var ghost=(ShadowWraith)reloadMob(h,level.getEntitiesOfClass(ShadowWraith.class,p.getBoundingBox().inflate(4)).getFirst());
        ghost.teleportTo(at.x,at.y,at.z+1);
        h.assertTrue(ghost.getHealth()==30 && !ghost.addEffect(new net.minecraft.world.effect.MobEffectInstance(
            net.minecraft.world.effect.MobEffects.WITHER,100)),"wither immunity");
        var target=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,10);
        h.runAfterDelay(25,()->h.assertTrue(ghost.getTarget()==target && target.getHealth()==24,"shadow windup"));
        h.runAfterDelay(65,()->{
            h.assertTrue(target.getHealth()<=16 && target.hasEffect(net.minecraft.world.effect.MobEffects.WITHER),
                "darkness orb "+target.getHealth());
            h.succeed();
        });
    }
    static void mages(GameTestHelper h) {
        var world=h.getLevel();
        var reason=net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE;
        var good=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,2),reason);
        var bad=h.spawn(Mage.EVIL.get(),new BlockPos(6,1,9),reason);
        h.assertTrue(good.getMainHandItem().getItem() instanceof Wand && bad.getMainHandItem().getItem() instanceof Wand,"spawn equipment");
        good.equip(Mage.School.FIRE,5,java.util.List.of("firebolt"));
        good.setHealth(25);
        bad.equip(Mage.School.HEALING,3,java.util.List.of("magic_missile"));
        bad.setHealth(19);
        h.assertTrue(good.hostileTo(bad) && bad.hostileTo(good),"opposing factions");
        var shield=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,6,1,5);
        var board=world.getScoreboard();
        var team=board.addPlayerTeam("mage"+good.getId());
        board.addPlayerToTeam(good.getScoreboardName(),team);
        board.addPlayerToTeam(shield.getScoreboardName(),team);
        h.runAfterDelay(23,()->{
            h.assertTrue(good.getTarget()==bad && bad.getTarget()==good,"duel acquisition");
            h.assertTrue(good.getHealth()==25 && bad.getHealth()==19,"windup");
        });
        h.runAfterDelay(54,()->{
            h.assertTrue(good.getHealth()==29 && bad.getHealth()==27,"blocked shots and greater heal "+good.getHealth()+"/"+bad.getHealth());
            h.assertTrue(shield.getHealth()==100 && !shield.isOnFire(),"ally protected");
            shield.discard();
            board.removePlayerTeam(team);
        });
        h.runAfterDelay(98,()->{
            h.assertTrue(good.getHealth()==26,"evil missile "+good.getHealth());
            h.assertTrue(bad.isOnFire() && bad.getHealth()<27,"fire specialist");
            h.succeed();
        });
    }
    static void magestate(GameTestHelper h) {
        var level=h.getLevel();
        var p=h.makeMockServerPlayerInLevel();
        var good=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,2));
        var bad=h.spawn(Mage.EVIL.get(),new BlockPos(6,1,9));
        good.equip(Mage.School.ICE,2,java.util.List.of("magic_missile","ice_shard"));
        bad.equip(Mage.School.NECROMANCY,4);
        var bear=h.spawnWithNoFreeWill(EntityTypes.POLAR_BEAR,3,1,4);
        h.assertTrue(good.choose(bear).equals("magic_missile"),"frost immunity fallback");
        bear.discard();
        bad.setInvisible(true);
        h.assertTrue(!good.hostileTo(bad) && !bad.hostileTo(p),"invisible or creative");
        bad.setInvisible(false);
        var board=level.getScoreboard();
        var team=board.addPlayerTeam("allies"+good.getId());
        board.addPlayerToTeam(good.getScoreboardName(),team);
        board.addPlayerToTeam(bad.getScoreboardName(),team);
        h.assertTrue(!good.hostileTo(bad) && !bad.hostileTo(good),"scoreboard truce");
        board.removePlayerTeam(team);
        good.setHealth(15);
        good.addEffect(new net.minecraft.world.effect.MobEffectInstance(Battle.JAM,90));
        for (int x=0;x<14;x++) for (int y=1;y<=4;y++) h.setBlock(x,y,6,Blocks.STONE);
        h.runAfterDelay(60,()->{
            h.assertTrue(bad.getTarget()==null && good.getHealth()==15,"wall and jammer");
            good.removeEffect(Battle.JAM);
        });
        h.runAfterDelay(65,()->{
            h.assertTrue(good.getHealth()==19,"normal heal");
            for (var m:java.util.List.of(good,bad)) {
                var report=net.minecraft.util.ProblemReporter.DISCARDING;
                var out=net.minecraft.world.level.storage.TagValueOutput.createWithContext(report,level.registryAccess());
                h.assertTrue(m.save(out),"mage save");
                var in=net.minecraft.world.level.storage.TagValueInput.create(report,level.registryAccess(),out.buildResult());
                var copy=(Mage)net.minecraft.world.entity.EntityType.create(m.getType(),in,level,net.minecraft.world.entity.EntitySpawnReason.LOAD).orElseThrow();
                h.assertTrue(copy.getUUID().equals(m.getUUID()) && Wand.bindings(copy.getMainHandItem()).equals(Wand.bindings(m.getMainHandItem())) && copy.skin()==m.skin() && copy.school()==m.school()
                    && copy.getMainHandItem().is(m.getMainHandItem().getItem()) && copy.getHealth()==m.getHealth(),"mage round trip");
                m.discard();
                h.assertTrue(level.addFreshEntity(copy),"reload");
            }
            h.succeed();
        });
    }
    static void mageloot(GameTestHelper h) {
        var m=h.spawn(Mage.EVIL.get(),new BlockPos(5,1,5));
        m.equip(Mage.School.ICE,0,java.util.List.of("magic_missile"));
        h.assertTrue(WizardLoot.book(m,m.getRandom()).isEmpty(),"no missile drop");
        m.equip(Mage.School.ICE,0,java.util.List.of("magic_missile","iceball"));
        h.assertTrue(WizardLoot.book(m,m.getRandom()).is(Wizardry.BOOKS.get("iceball").get()),"bound book");
        var level=h.getLevel();
        m.hurtServer(level,level.damageSources().magic(),100);
        var drops=level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,m.getBoundingBox().inflate(3));
        h.assertTrue(drops.size()==1,"only crystals on environmental death "+drops);
        var stack=drops.getFirst().getItem();
        h.assertTrue(stack.is(Wizardry.CRYSTAL.get()) && stack.getCount()>=3 && stack.getCount()<=5,"crystal bounds");
        h.succeed();
    }
    static void magemana(GameTestHelper h) {
        var m=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,2));
        var t=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,8);
        m.equip(Mage.School.ICE,0,java.util.List.of("frost_ray"));
        var wand=m.getMainHandItem();
        var spell=m.spell("frost_ray");
        m.setTarget(t);
        var enabled=ServerSettings.MAGE_MANA.get();
        try {
            ServerSettings.MAGE_MANA.set(false);
            wand.set(Wand.MANA.get(),0);
            h.assertTrue(m.spend(100) && Wand.mana(wand)==0,"classic mode");
            ServerSettings.MAGE_MANA.set(true);
            h.assertTrue(m.choose(t)==null && !m.spend(1),"insufficient mana");
            wand.set(Wand.MANA.get(),spell.channelCost(0));
            h.assertTrue("frost_ray".equals(m.choose(t)),"affordable ray");
            var ray=new MageRay("frost_ray",t,spell);
            for (int i=0;i<10;i++) h.assertTrue(ray.pulse(h.getLevel(),m),"pulse "+i);
            h.assertTrue(Wand.mana(wand)==0 && !ray.pulse(h.getLevel(),m),"stop on unpaid pulse");
            m.regenerateMana();
            h.assertTrue(Wand.mana(wand)==Math.min(Wand.capacity(wand),ServerSettings.MAGE_REGEN.get()),"regen");
            wand.set(Wand.MANA.get(),Wand.capacity(wand));
            m.regenerateMana();
            h.assertTrue(Wand.mana(wand)==Wand.capacity(wand),"cap");
        } finally {
            ServerSettings.MAGE_MANA.set(enabled);
        }
        h.succeed();
    }
    static void variants(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Minions.CHARM.get()));
        for (var name:java.util.List.of("summon_zombie","summon_skeleton","summon_skeleton_legion")) {
            var m=Army.create(name,p,0);
            h.assertTrue(m.getType()==(name.equals("summon_zombie") ? Minions.HUSK_MINION.get():Minions.STRAY_MINION.get())
                && m.is(net.minecraft.tags.EntityTypeTags.UNDEAD),"transformation "+name);
            m.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,6))));
            m.setData(Summons.DATA,new Summons.Bond(p.getUUID(),p.level().getGameTime()+100));
            h.assertTrue(p.level().addFreshEntity(m),"spawn "+name);
            var loaded=reloadMob(h,m);
            h.assertTrue(loaded.getType()==m.getType() && Summons.friendly(p,loaded),"reload "+name);
            loaded.discard();
        }
        p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
        h.assertTrue(Army.create("summon_zombie",p,0).getType()==Minions.ZOMBIE_MINION.get(),"remove charm");
        h.succeed();
    }
    static void slimerider(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var target=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,7);
        h.assertTrue(MagicSlime.attach(p,target,24) && !MagicSlime.attach(p,target,24),"single rider");
        var rider=(MagicSlime)target.getFirstPassenger();
        h.assertTrue(rider.getSize()==2 && !rider.hurtServer(p.level(),p.damageSources().inWall(),3),"size and wall immunity");
        h.runAfterDelay(6,()->h.assertTrue(target.getHealth()==23 &&
            target.getEffect(net.minecraft.world.effect.MobEffects.SLOWNESS).getAmplifier()==2,"first slime pulse"));
        h.runAfterDelay(21,()->h.assertTrue(target.getHealth()==22,"second slime pulse"));
        h.runAfterDelay(28,()->{
            h.assertTrue(rider.isRemoved() && !target.isVehicle(),"expiry");
            h.succeed();
        });
    }
    static void remnant(GameTestHelper h) {
        var world=h.getLevel();
        var m=h.spawn(Remnant.TYPE.get(),new BlockPos(6,2,6));
        h.assertTrue(m.getMaxHealth()==16 && m.getAttributeValue(Attributes.ATTACK_DAMAGE)==4 &&
            m.getMainHandItem().isEmpty() && m.element()>=0 && m.element()<7,"remnant attributes");
        m.setBoundOrigin(m.blockPosition());
        h.assertTrue(m.hurtServer(world,world.damageSources().magic(),8) && m.getHealth()==14,"magic resistance");
        var report=net.minecraft.util.ProblemReporter.DISCARDING;
        var out=net.minecraft.world.level.storage.TagValueOutput.createWithContext(report,world.registryAccess());
        h.assertTrue(m.save(out),"save remnant");
        var tag=out.buildResult();
        for (int i=1;i<=7;i++) {
            tag.putInt("Element",i);
            var in=net.minecraft.world.level.storage.TagValueInput.create(report,world.registryAccess(),tag);
            var copy=(Remnant)net.minecraft.world.entity.EntityType.create(m.getType(),in,world,
                net.minecraft.world.entity.EntitySpawnReason.LOAD).orElseThrow();
            h.assertTrue(copy.element()==i-1 && m.getBoundOrigin().equals(copy.getBoundOrigin())
                && copy.getHealth()==14 && Remnant.DUST.get(i-1).get()!=null,"restore "+i);
        }
        h.succeed();
    }
    static void wild(GameTestHelper h) {
        var m=h.spawn(Summons.WRAITH.get(),new BlockPos(6,1,3));
        var target=h.spawnWithNoFreeWill(Mage.WIZARD.get(),6,1,8);
        var ice=h.spawn(Summons.ICE.get(),new BlockPos(2,1,2));
        var phoenix=h.spawn(Summons.PHOENIX.get(),new BlockPos(10,2,2));
        h.runAfterDelay(19,()->h.assertTrue(m.isAlive() && !m.hasData(Summons.DATA) && m.getTarget()==target &&
            ice.isAlive() && phoenix.isAlive(),"unbound entities survive"));
        h.runAfterDelay(48,()->{
            h.assertTrue(target.getHealth()<30,"wild attack");
            h.succeed();
        });
    }
    static void obstacle(GameTestHelper h) {
        var m=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,3));
        var level=h.getLevel();
        var at=h.absolutePos(new BlockPos(6,1,4));
        var path=new MageObstacle();
        var previous=ServerSettings.BREAK.get();
        try {
            ServerSettings.BREAK.set(true);
            for (int x=3;x<=9;x++) for (int z=4;z<=10;z++)
                for (int y=1;y<=4;y++) h.setBlock(x,y,z,Blocks.STONE);
            var destination=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,7)));
            path.remember(destination);
            for (int i=0;i<99;i++) path.tick(level,m);
            h.assertTrue(level.getBlockState(at).is(Blocks.STONE),"no early break");
            path.tick(level,m);
            h.assertTrue(level.isEmptyBlock(at),"60 stuck + 40 mining");
            h.setBlock(6,1,4,Blocks.BEDROCK);
            path.remember(destination);
            for (int i=0;i<101;i++) path.tick(level,m);
            h.assertTrue(level.getBlockState(at).is(Blocks.BEDROCK),"unbreakable");
            ServerSettings.BREAK.set(false);
            h.setBlock(6,1,4,Blocks.STONE);
            path.remember(destination);
            h.assertTrue(!path.tick(level,m) && level.getBlockState(at).is(Blocks.STONE),"disabled");
        } finally {
            ServerSettings.BREAK.set(previous);
        }
        h.succeed();
    }
    static void biomes(GameTestHelper h) {
        var registry=h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        for (var key:java.util.List.of(net.minecraft.world.level.biome.Biomes.PLAINS,
                net.minecraft.world.level.biome.Biomes.SNOWY_PLAINS,net.minecraft.world.level.biome.Biomes.SNOWY_TAIGA)) {
            var biome=registry.getValue(key);
            var mobs=biome.getModifiedEnvironmentAttributes().applyModifier(
                net.minecraft.world.attribute.EnvironmentAttributes.NATURAL_MOB_SPAWNS,
                net.minecraft.world.level.biome.MobSpawnSettings.EMPTY);
            var entries=mobs.getMobsToSpawn(net.minecraft.world.entity.MobCategory.MONSTER).unwrap();
            h.assertTrue(entries.stream().anyMatch(e->e.value().type()==Mage.EVIL.get() && e.weight()==3),"evil wizard "+key);
            h.assertTrue(entries.stream().anyMatch(e->e.value().type()==Summons.WRAITH.get() && e.weight()==1),"storm "+key);
            h.assertTrue(entries.stream().anyMatch(e->e.value().type()==Summons.ICE.get() && e.weight()==3)
                ==(key==net.minecraft.world.level.biome.Biomes.SNOWY_PLAINS),"ice "+key);
        }
        h.succeed();
    }
    static void customers(GameTestHelper h) {
        var a=h.makeMockServerPlayerInLevel();
        var b=h.makeMockServerPlayerInLevel();
        var pos=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,3)));
        a.teleportTo(pos.x,pos.y,pos.z);
        b.teleportTo(pos.x+1,pos.y,pos.z);
        var mage=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,5));
        var shop=mage.shop;
        var book=new ItemStack(Wizardry.BOOKS.get("blink").get());
        var other=new ItemStack(Wizardry.BOOKS.get("heal").get());
        a.setItemInHand(InteractionHand.MAIN_HAND,book);
        b.setItemInHand(InteractionHand.MAIN_HAND,other);
        h.assertTrue(shop.open(a,book) && !shop.open(b,other) && shop.getTradingPlayer()==a &&
            shop.getOffers().getFirst().getCostA().is(book.getItem()),"exclusive customer");
        a.closeContainer();
        h.assertTrue(shop.open(b,other) && shop.stillValid(b) && !shop.stillValid(a) &&
            shop.getOffers().getFirst().getCostA().is(other.getItem()),"second customer");
        b.closeContainer();
        h.assertTrue(shop.getTradingPlayer()==null,"release second customer");
        h.succeed();
    }
    static void outfit(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        p.getAbilities().instabuild=false;
        var attrs=net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS;
        int[] caps={165,240,225,195};
        var fireball=Magic.lookup(p,"fireball");
        for (var school:Mage.School.values()) for (int i=0;i<4;i++) {
            var piece=WizardArmour.piece(school,i);
            var stack=new ItemStack(piece);
            var slot=piece.slot.getSlot();
            h.assertTrue(stack.getMaxDamage()==caps[i] && stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE).slot()==slot,
                "silk capacity "+school+" "+i);
            var protection=stack.get(attrs);
            h.assertTrue(!protection.modifiers().isEmpty(),"defence");
            stack.hurtAndBreak(caps[i],p.level(),(net.minecraft.server.level.ServerPlayer)null,x->{throw new AssertionError("armour broke");});
            h.assertTrue(!stack.isEmpty() && stack.getDamageValue()==caps[i] && stack.get(attrs).modifiers().isEmpty(),"depleted");
            if (school==Mage.School.FIRE) {
                p.setItemSlot(slot,new ItemStack(piece));
                h.assertTrue(WizardArmour.cost(p,fireball,false,0)==9-i,"linear discount");
            }
        }
        var ray=Magic.lookup(p,"flame_ray");
        h.assertTrue(WizardArmour.cost(p,ray,true,0)==2 && WizardArmour.cost(p,ray,true,10)==1 &&
            WizardArmour.cost(p,ray,true,4)==0,"discount before splitting");
        var other=Magic.lookup(p,"iceball");
        h.assertTrue(WizardArmour.cost(p,other,false,0)==other.cost(),"off-school");
        var wand=new ItemStack(Wizardry.WAND.get());
        wand.set(Wand.BINDINGS.get(),java.util.List.of("fireball","none","none","none","none"));
        wand.set(Wand.MANA.get(),6);
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        var pos=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,2)));
        p.teleportTo(pos.x,pos.y,pos.z);
        h.assertTrue(Magic.cast(p,wand,fireball.charge()) && Wand.mana(wand)==0,"discounted cast");
        var piece=WizardArmour.piece(Mage.School.FIRE,0);
        var hat=new ItemStack(piece);
        hat.hurtAndBreak(165,p.level(),(net.minecraft.server.level.ServerPlayer)null,x->{});
        p.setItemInHand(InteractionHand.MAIN_HAND,hat);
        var crystals=new ItemStack(Wizardry.CRYSTAL.get(),3);
        p.setItemInHand(InteractionHand.OFF_HAND,crystals);
        var at=new BlockPos(6,1,3);
        h.setBlock(at,Wizardry.TABLE.get());
        var target=h.absolutePos(at);
        var ctx=new net.minecraft.world.item.context.UseOnContext(p,InteractionHand.MAIN_HAND,
            new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(target),net.minecraft.core.Direction.UP,target,false));
        piece.useOn(ctx);
        h.assertTrue(hat.getDamageValue()==65 && !hat.get(attrs).modifiers().isEmpty(),"restore armour");
        piece.useOn(ctx);
        piece.useOn(ctx);
        h.assertTrue(hat.getDamageValue()==0 && crystals.getCount()==1,"no overcharge");
        h.succeed();
    }
    static void identify(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        p.getAbilities().instabuild=false;
        var scroll=Wizardry.IDENTIFY.get();
        var held=new ItemStack(scroll,3);
        p.setItemInHand(InteractionHand.MAIN_HAND,held);
        var blink=new ItemStack(Wizardry.BOOKS.get("blink").get());
        p.setItemInHand(InteractionHand.OFF_HAND,blink);
        p.getInventory().setItem(3,new ItemStack(Wizardry.BOOKS.get("heal").get()));
        p.getInventory().setItem(12,new ItemStack(Wizardry.BOOKS.get("fireball").get()));
        var old=p.getData(Study.DATA);
        scroll.use(p.level(),p,InteractionHand.MAIN_HAND);
        h.assertTrue(p.getData(Study.DATA).known().getLast().equals("blink") && held.getCount()==2 && !blink.isEmpty(),"off hand first");
        scroll.use(p.level(),p,InteractionHand.MAIN_HAND);
        scroll.use(p.level(),p,InteractionHand.MAIN_HAND);
        var known=p.getData(Study.DATA);
        h.assertTrue(known.known().getLast().equals("heal") && !known.known().contains("fireball") && held.getCount()==1
            && known.recent().equals(old.recent()) && known.highest()==old.highest(),"hotbar only and no duplicate charge");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Wizardry.BOOKS.get("fireball").get()));
        p.setItemInHand(InteractionHand.OFF_HAND,held);
        p.getAbilities().instabuild=true;
        scroll.use(p.level(),p,InteractionHand.OFF_HAND);
        h.assertTrue(p.getData(Study.DATA).known().contains("fireball") && held.getCount()==1,"creative offhand scroll");
        var mage=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,5));
        mage.equip(Mage.School.FIRE,0);
        for (int i=8;i<12;i++) h.assertTrue(i<10 ? mage.shop.select(1,i) instanceof WizardArmour :
            mage.shop.select(1,i)==scroll,"apprentice offer "+i);
        h.succeed();
    }
    static void upgrade(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var at=new BlockPos(6,1,3);
        h.setBlock(at,Wizardry.TABLE.get());
        var target=h.absolutePos(at);
        var wand=new ItemStack(Wizardry.NOVICE.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        var ctx=new net.minecraft.world.item.context.UseOnContext(p,InteractionHand.MAIN_HAND,
            new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(target),net.minecraft.core.Direction.UP,target,false));
        for (var kind:java.util.List.of(WandUpgrade.Kind.STORAGE,WandUpgrade.Kind.ATTUNEMENT)) {
            var stack=new ItemStack(WandUpgrade.ITEMS.get(kind.ordinal()).get(),4);
            p.setItemInHand(InteractionHand.OFF_HAND,stack);
            for (int i=0;i<3;i++) h.assertTrue(wand.getItem().useOn(ctx).consumesAction(),"apply "+kind);
            h.assertTrue(!wand.getItem().useOn(ctx).consumesAction() && kind.level(wand)==3 && stack.getCount()==1,"limit "+kind);
        }
        h.assertTrue(Wand.capacity(wand)==1015 && Wand.mana(wand)==700 && Wand.bindings(wand).size()==8,"no free mana");
        var extra=new ItemStack(WandUpgrade.ITEMS.get(1).get());
        h.assertTrue(!((WandUpgrade)extra.getItem()).apply(wand,extra) && !extra.isEmpty(),"novice cap");
        wand.set(Wand.SLOT.get(),7);
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Wizardry.BOOKS.get("heal").get()));
        wand.getItem().useOn(ctx);
        h.assertTrue(Wand.selected(wand).equals("heal"),"bind eighth slot");
        wand.set(Wand.XP.get(),1500);
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Wizardry.FIRST.get()));
        wand.getItem().useOn(ctx);
        var upgraded=p.getMainHandItem();
        var ops=p.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        var saved=ItemStack.CODEC.encodeStart(ops,upgraded).getOrThrow();
        var restored=ItemStack.CODEC.parse(ops,saved).getOrThrow();
        h.assertTrue(restored.is(Wizardry.WAND.get()) && Wand.capacity(restored)==1450 && Wand.mana(restored)==700 &&
            Wand.slot(restored)==7 && Wand.selected(restored).equals("heal"),"tome and persistence");
        var specialist=new ItemStack(Wizardry.SPECIALISTS.getFirst().get());
        for (int i=0;i<4;i++) {
            var item=WandUpgrade.ITEMS.get(i).get();
            h.assertTrue(item.apply(specialist,new ItemStack(item))==(i<3),"specialist cap");
        }
        var mage=h.spawn(Mage.WIZARD.get(),new BlockPos(4,1,6));
        for (int roll=8;roll<12;roll++) h.assertTrue(mage.shop.select(2,roll) instanceof WandUpgrade,"advanced stock");
        h.succeed();
    }
    static void enchanted(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var spot=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,3)));
        p.teleportTo(spot.x,spot.y,spot.z);
        var wand=new ItemStack(Wizardry.MASTER.get());
        for (var entry:WandUpgrade.ITEMS) {
            var item=entry.get();
            h.assertTrue(item.apply(wand,new ItemStack(item)) && item.kind.level(wand)==1,"upgrade "+item.kind);
        }
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        var force=Magic.lookup(p,"force_orb");
        var modified=WandUpgrade.modify(wand,force);
        h.assertTrue(modified.range()==13 && modified.cooldown()==17 && modified.projectile().get().burst().get().radius()==5 &&
            force.range()==10 && force.cooldown()==20 && force.projectile().get().burst().get().radius()==4,"immutable modifiers");
        h.assertTrue(WandUpgrade.modify(wand,Magic.lookup(p,"poison")).duration()==250,"duration");
        var victim=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,7);
        wand.set(Wand.MANA.get(),100);
        wand.getItem().hurtEnemy(wand,victim,p);
        h.assertTrue(Wand.mana(wand)==96,"melee drain");
        var backup=wand.copy();
        p.setItemInHand(InteractionHand.OFF_HAND,backup);
        victim.hurtServer(p.level(),p.damageSources().playerAttack(p),100);
        int after=Wand.mana(wand);
        var area=new net.minecraft.world.entity.Display.ItemDisplay(EntityTypes.ITEM_DISPLAY,p.level());
        WandUpgrade.capture(area,p);
        var snapshot=WandUpgrade.resolve(area,p,"healing_aura");
        h.assertTrue(snapshot.param("duration")==750 && snapshot.param("effect_radius")==3.125f,"area snapshot");
        h.assertTrue(after>=101 && after<=105 && Wand.mana(backup)==96,"one siphon per kill "+after);
        h.runAfterDelay(50,()->{
            h.assertTrue(Wand.mana(wand)==after+1 && Wand.mana(backup)==97,"condenser "+after+" -> "+Wand.mana(wand)+"/"+Wand.mana(backup)+" ticks "+p.tickCount);
            h.succeed();
        });
    }
    static void magearea(GameTestHelper h) {
        var world=h.getLevel();
        var m=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,2));
        var friend=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,4,1,8);
        for (var id:java.util.List.of("firebomb","poison_bomb","spark_bomb","ice_charge","force_orb","smoke_bomb")) {
            var direct=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,8);
            var nearby=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,8,1,8);
            var spell=m.spell(id);
            m.equip(Mage.School.MAGIC,0,java.util.List.of(id));
            h.assertTrue(id.equals(m.choose(direct)),"select "+id);
            m.launch(new MageShot(m,direct,spell));
            for (int i=0;i<100 && m.activeShots()==1;i++) m.advanceShots(world);
            h.assertTrue(direct.getHealth()==24-spell.damage() &&
                nearby.getHealth()==24-spell.projectile().orElseThrow().burst().orElseThrow().splash(),"area damage "+id);
            h.assertTrue(switch(id) {
                case "firebomb" -> direct.isOnFire() && nearby.isOnFire();
                case "poison_bomb" -> nearby.hasEffect(net.minecraft.world.effect.MobEffects.POISON);
                case "ice_charge" -> nearby.hasEffect(Wizardry.CHILL) && m.activeShots()==10;
                case "force_orb" -> nearby.getDeltaMovement().x>0;
                case "smoke_bomb" -> nearby.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS);
                default -> true;
            },"secondary "+id);
            h.assertTrue(friend.getHealth()==100 && !friend.isOnFire() && friend.getActiveEffects().isEmpty(),"protected "+id);
            direct.discard();
            nearby.discard();
            for (int i=0;i<201 && m.activeShots()>0;i++) m.advanceShots(world);
            h.assertTrue(m.activeShots()==0,"expiry "+id);
        }
        h.succeed();
    }
    static void magepierce(GameTestHelper h) {
        var m=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,2));
        for (var id:java.util.List.of("ice_lance","lightning_disc")) {
            var first=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,5);
            var second=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,8);
            var last=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,12);
            var shield=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,6,1,10);
            var spell=m.spell(id);
            var shot=new MageShot(m,second,spell);
            for (int i=0;i<200 && !shot.advance(h.getLevel(),m);i++) {}
            h.assertTrue(first.getHealth()==24-spell.damage() && second.getHealth()==24-spell.damage(),"pierce "+id);
            h.assertTrue(shield.getHealth()==100 && last.getHealth()==24,"stop at ally "+id);
            first.discard();
            second.discard();
            last.discard();
            shield.discard();
        }
        h.succeed();
    }
    static void magecrowd(GameTestHelper h) {
        var m=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,3));
        var friend=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,4,1,3);
        var far=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,13);
        var hidden=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,1);
        for(int y=1;y<=3;y++) h.setBlock(new BlockPos(6,y,2),Blocks.STONE);
        for(var id:MageSpells.AREAS) {
            var first=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,6);
            var second=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,9,1,3);
            m.equip(Mage.School.MAGIC,0,java.util.List.of(id));
            h.assertTrue(id.equals(m.choose(first)) && MageSpells.area(m,id,m.spell(id)),id);
            for(var t:java.util.List.of(first,second)) h.assertTrue(switch(id) {
                case "blinding_flash" -> t.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS);
                case "forests_curse" -> t.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS);
                case "plague_of_darkness" -> t.hasEffect(net.minecraft.world.effect.MobEffects.WITHER);
                case "intimidate" -> t.hasEffect(Battle.FEAR);
                case "shockwave" -> t.getHealth()<24 && t.getDeltaMovement().y>0;
                default -> false;
            },"area hit "+id);
            for(var t:java.util.List.of(friend,far,hidden))
                h.assertTrue(t.getHealth()==t.getMaxHealth() && t.getActiveEffects().isEmpty(),"protected "+id);
            first.discard();
            second.discard();
        }
        h.succeed();
    }
    static void magechain(GameTestHelper h) {
        var m=h.spawn(Mage.WIZARD.get(),new BlockPos(2,1,2));
        var friend=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,4,1,7);
        for(boolean wall:new boolean[]{false,true}) {
            if(wall) for(int y=1;y<=3;y++) h.setBlock(new BlockPos(8,y,6),Blocks.STONE);
            for(var id:java.util.List.of("chain_lightning","lightning_web")) {
                var first=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,2,1,6);
                var second=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,6);
                var third=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,10,1,6);
                m.equip(Mage.School.MAGIC,0,java.util.List.of(id));
                m.setTarget(first);
                int scale=id.equals("lightning_web") ? 1 : 2;
                h.assertTrue(scale==1 ? new MageRay(id,first,m.spell(id)).pulse(h.getLevel(),m)
                    : MageRay.direct(h.getLevel(),m,first,id,m.spell(id)),id);
                h.assertTrue(first.getHealth()==24-5*scale && second.getHealth()==24-4*scale
                    && third.getHealth()==24-(wall ? 0 : 3*scale) && friend.getHealth()==100,"branches "+id+" wall="+wall);
                first.discard();
                second.discard();
                third.discard();
            }
        }
        h.succeed();
    }
    static void mageguide(GameTestHelper h) {
        var m=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,2));
        var t=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,9);
        var s=m.spell("homing_spark");
        m.launch(new MageShot(m,t,s));
        t.setPos(t.position().add(2,0,0));
        for(int i=0;i<100 && m.activeShots()>0;i++) m.advanceShots(h.getLevel());
        h.assertTrue(t.getHealth()==24-s.damage() && m.activeShots()==0,"homing spark");
        h.succeed();
    }
    static void mageretry(GameTestHelper h) {
        var m=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,2));
        var ally=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,6,1,4);
        var target=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,6);
        m.setTarget(target);
        boolean enabled=ServerSettings.MAGE_MANA.get();
        try {
            ServerSettings.MAGE_MANA.set(true);
            for(boolean area:new boolean[]{false,true}) {
                var spells=area ? java.util.List.of("arc","frost_ray","blinding_flash") : java.util.List.of("arc","frost_ray");
                m.equip(Mage.School.MAGIC,0,spells);
                var wand=m.getMainHandItem();
                wand.set(Wand.MANA.get(),100);
                h.assertTrue(m.tryAttacks(h.getLevel(),target,"frost_ray")==area,"retry result");
                h.assertTrue(!m.channeling() && Wand.mana(wand)==(area ? 80 : 100),"single payment");
                h.assertTrue(target.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)==area &&
                    target.getHealth()==24 && ally.getHealth()==100 && ally.getActiveEffects().isEmpty(),"safe fallback");
            }
        } finally {
            ServerSettings.MAGE_MANA.set(enabled);
        }
        h.succeed();
    }
    static void shop(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var level=h.getLevel();
        var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6,1,3)));
        p.teleportTo(at.x,at.y,at.z);
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        var mage=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,5));
        mage.equip(Mage.School.EARTH,4);
        var book=new ItemStack(Wizardry.BOOKS.get("blink").get());
        p.setItemInHand(InteractionHand.MAIN_HAND,book);
        h.assertTrue(mage.mobInteract(p,InteractionHand.MAIN_HAND).consumesAction(),"open wizard trade");
        var menu=(net.minecraft.world.inventory.MerchantMenu)p.containerMenu;
        var shop=mage.shop;
        h.assertTrue(shop.getOffers().size()==4 && shop.stillValid(p) && !shop.open(p,book),"four offers and exclusive");
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        menu.getSlot(0).set(book);
        menu.updateSellItem();
        var output=menu.getSlot(2);
        h.assertTrue(output.mayPickup(p) && output.getItem().is(Wizardry.CRYSTAL.get()) && output.getItem().getCount()==5,"book redemption");
        output.onTake(p,output.remove(5));
        h.assertTrue(menu.getSlot(0).getItem().isEmpty() && !output.mayPickup(p),"single redemption");
        var generated=new java.util.HashSet<net.minecraft.world.item.Item>();
        for (var entry:shop.getOffers()) h.assertTrue(generated.add(entry.getResult().getItem()),"unique sales");
        shop.getOffers().set(1,WizardShop.sale(Wizardry.BOOKS.get("blink").get(),1,true,mage.getRandom()));
        var offer=shop.getOffers().get(1);
        menu.setSelectionHint(1);
        menu.getSlot(0).set(offer.getCostA().copy());
        menu.updateSellItem();
        h.assertTrue(!output.mayPickup(p),"missing second payment");
        menu.getSlot(1).set(offer.getCostB().copy());
        menu.updateSellItem();
        h.assertTrue(output.mayPickup(p) && output.getItem().getItem() instanceof SpellBook,"book sale");
        var bought=output.remove(1);
        output.onTake(p,bought);
        h.assertTrue(p.getData(Study.DATA).known().contains(((SpellBook)bought.getItem()).spell)
            && offer.getUses()==1 && menu.getSlot(0).getItem().isEmpty() && menu.getSlot(1).getItem().isEmpty(),"paid and discovered");
        p.closeContainer();
        h.assertTrue(shop.getTradingPlayer()==null,"shop released");
        var report=net.minecraft.util.ProblemReporter.DISCARDING;
        var out=net.minecraft.world.level.storage.TagValueOutput.createWithContext(report,level.registryAccess());
        h.assertTrue(mage.save(out),"save shop");
        var in=net.minecraft.world.level.storage.TagValueInput.create(report,level.registryAccess(),out.buildResult());
        var copy=(Mage)net.minecraft.world.entity.EntityType.create(mage.getType(),in,level,net.minecraft.world.entity.EntitySpawnReason.LOAD).orElseThrow();
        h.assertTrue(copy.shop.getOffers().size()==4 && copy.shop.getOffers().get(1).getUses()==1
            && copy.shop.getOffers().get(1).getResult().is(bought.getItem()),"restore offers");
        var stock=copy.shop.getOffers();
        while (!stock.getFirst().isOutOfStock()) stock.getFirst().increaseUses();
        copy.shop.restock();
        h.assertTrue(stock.getFirst().getUses()==7 && stock.getFirst().getMaxUses()>=9 &&
            stock.getFirst().getMaxUses()<=19 && stock.get(1).getUses()==1 &&
            copy.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION),"restock only exhausted");
        for (int i=0;i<10;i++) copy.shop.restock();
        h.assertTrue(stock.size()==12,"offer cap");
        for (int tier=0;tier<4;tier++) {
            var wand=shop.select(tier,5);
            h.assertTrue(wand instanceof Wand w && w.tier==tier,"wand tier");
            if (tier>0) h.assertTrue(shop.select(tier,6) instanceof Tome,"tome");
            var trade=WizardShop.sale(wand,tier,false,mage.getRandom());
            h.assertTrue(trade.getCostA().is(net.minecraft.world.item.Items.EMERALD) &&
                trade.getCostB().is(tier==3 ? Wizardry.ASTRAL.get():Wizardry.CRYSTAL.get()),"currency");
        }
        mage.equip(Mage.School.MAGIC,0);
        h.assertTrue(shop.select(3,0)==Wizardry.MASTER.get(),"neutral master restriction");
        var evil=h.spawn(Mage.EVIL.get(),new BlockPos(7,1,4));
        h.assertTrue(!evil.shop.open(p,book),"evil wizard rejects trade");
        var survivor=h.makeMockServerPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        h.assertTrue(evil.hostileTo(survivor) && !mage.hostileTo(survivor),"survival faction rules");
        h.succeed();
    }
    static void repertoire(GameTestHelper h) {
        var normal=h.spawn(Mage.WIZARD.get(),new BlockPos(5,1,3));
        var evil=h.spawn(Mage.EVIL.get(),new BlockPos(5,1,9));
        var tiers=new int[4];
        for (int roll=0;roll<20;roll++) {
            tiers[MageSpells.tier(roll,false)]++;
            h.assertTrue((MageSpells.tier(roll,true)==3)==(roll==19),"master roll");
        }
        h.assertTrue(java.util.Arrays.equals(tiers,new int[]{10,6,4,0}),"tier distribution");
        for (var mage:java.util.List.of(normal,evil)) {
            for (var school:Mage.School.values()) for (int i=0;i<12;i++) {
                mage.equip(school,i%6);
                var stack=mage.getMainHandItem();
                var ids=Wand.bindings(stack);
                h.assertTrue(ids.getFirst().equals("magic_missile") && ids.getLast().equals("none")
                    && new java.util.HashSet<>(ids).size()==5,"four unique spells "+ids);
                int max=0;
                for (var id:ids.subList(0,4)) {
                    h.assertTrue(MageSpells.enabled(mage,id),"valid "+id);
                    max=Math.max(max,mage.spell(id).tier());
                }
                var wand=(Wand)stack.getItem();
                h.assertTrue(mage instanceof Mage.Evil ? wand.tier>=max : wand.tier==max,"wand tier");
                h.assertTrue(school==Mage.School.MAGIC ? wand.element.isEmpty() : school.name().equalsIgnoreCase(wand.element),"wand school");
            }
        }
        var level=h.getLevel();
        var ops=level.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        var json=Spell.CODEC.encodeStart(ops,normal.spell("fireball")).getOrThrow().getAsJsonObject();
        json.addProperty("npc",false);
        var disabled=Spell.CODEC.parse(ops,json).getOrThrow();
        h.assertTrue(!disabled.special().npc() && disabled.supported("fireball"),"NPC flag independent of player");
        h.succeed();
    }
    static void magebeam(GameTestHelper h) {
        var m=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,2));
        m.equip(Mage.School.LIGHTNING,1,java.util.List.of("lightning_ray"));
        var target=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,9);
        h.runAfterDelay(25,()->h.assertTrue(!m.channeling() && target.getHealth()==24,"windup"));
        h.runAfterDelay(45,()->h.assertTrue(m.channeling() && m.casting() && target.getHealth()<24,"active beam"));
        h.runAfterDelay(92,()->{
            h.assertTrue(!m.channeling() && target.getHealth()==9,"five pulses "+target.getHealth());
            h.succeed();
        });
    }
    static void interrupt(GameTestHelper h) {
        var m=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,2));
        m.equip(Mage.School.ICE,1,java.util.List.of("frost_ray"));
        var target=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,9);
        h.runAfterDelay(45,()->{
            h.assertTrue(m.channeling() && target.hasEffect(Wizardry.CHILL),"chill");
            var shield=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,6,1,5);
            float before=target.getHealth();
            h.runAfterDelay(5,()->{
                h.assertTrue(!m.channeling() && !m.casting() && target.getHealth()==before && shield.getHealth()==100,"blocked");
                shield.discard();
            });
        });
        h.runAfterDelay(85,()->{
            h.assertTrue(m.channeling(),"restarted after cooldown");
            m.addEffect(new net.minecraft.world.effect.MobEffectInstance(Battle.JAM,40));
            float hp=target.getHealth();
            h.runAfterDelay(14,()->{
                h.assertTrue(!m.channeling() && !m.casting() && target.getHealth()==hp,"jammed");
                h.succeed();
            });
        });
    }
    static void mageeffects(GameTestHelper h) {
        var m=h.spawn(Mage.WIZARD.get(),new BlockPos(6,1,2));
        var level=h.getLevel();
        for (var id:MageSpells.DIRECT) {
            var t=h.spawnWithNoFreeWill(Mage.EVIL.get(),6,1,8);
            m.equip(Mage.School.MAGIC,0,java.util.List.of(id));
            h.assertTrue(id.equals(m.choose(t)) && MageRay.direct(level,m,t,id,m.spell(id)),id);
            h.assertTrue(switch(id) {
                case "arc","chain_lightning" -> t.getHealth()==30-m.spell(id).damage();
                case "paralysis" -> t.hasEffect(Wizardry.PARALYSIS);
                case "arcane_jammer" -> t.hasEffect(Battle.JAM);
                case "containment" -> t.hasEffect(Battle.CAGE);
                case "mind_trick" -> t.hasEffect(Battle.TRICK);
                case "freeze" -> t.hasEffect(Wizardry.CHILL);
                case "ignite" -> t.isOnFire();
                case "whirlwind" -> t.getDeltaMovement().z>0;
                case "poison" -> t.hasEffect(net.minecraft.world.effect.MobEffects.POISON);
                case "wither" -> t.hasEffect(net.minecraft.world.effect.MobEffects.WITHER);
                default -> false;
            },id+" effect");
            t.discard();
        }
        for (var id:MageSpells.RAYS) {
            var t=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,8);
            m.equip(Mage.School.MAGIC,0,java.util.List.of(id));
            m.setTarget(t);
            var ray=new MageRay(id,t,m.spell(id));
            h.assertTrue(ray.pulse(level,m) && t.getHealth()<24,id+" pulse");
            ray.finish(m);
            t.discard();
        }
        for (var id:MageSpells.PROJECTILES) {
            var t=h.spawnWithNoFreeWill(EntityTypes.PILLAGER,6,1,8);
            m.equip(Mage.School.MAGIC,0,java.util.List.of(id));
            var shot=new MageShot(m,t,m.spell(id));
            for (int i=0;i<200 && !shot.advance(level,m);i++) {}
            h.assertTrue(id.equals("smoke_bomb") ? t.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS) : t.getHealth()<24,id+" impact");
            t.discard();
        }
        h.succeed();
    }
    static void fields(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var level=p.level();
        var pos=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(5,1,1)));
        p.teleportTo(pos.x,pos.y,pos.z);
        p.setNoGravity(true);
        p.setYRot(0);
        p.setXRot((float)Math.toDegrees(Math.atan2(p.getEyeHeight(),5)));
        var wand=new ItemStack(Wizardry.ADVANCED.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("lightning_sigil","stormcloud","none","none","none"));
        wand.set(Wand.MANA.get(),9);
        h.assertTrue(!Magic.cast(p,wand,0),"sigil low mana");
        wand.set(Wand.MANA.get(),100);
        h.assertTrue(Magic.cast(p,wand,0),"sigil placement");
        expireCooldown(h,p,wand,20);
        h.assertTrue(!Magic.cast(p,wand,0) && Wand.mana(wand)==90,"sigil overlap");
        wand.set(Wand.SLOT.get(),1);
        h.assertTrue(!Magic.cast(p,wand,9) && Magic.cast(p,wand,10),"cloud charge");
        h.assertTrue(Wand.mana(wand)==30,"cloud payment");
        expireCooldown(h,p,wand,150);
        wand.set(Wand.MANA.get(),100);
        h.assertTrue(!Magic.cast(p,wand,10) && Wand.mana(wand)==100,"cloud overlap");
        var displays=level.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,
            p.getBoundingBox().inflate(10),d->d.hasData(Field.DATA));
        h.assertTrue(displays.size()==2,"field count");
        for (var d:displays) {
            var data=d.getData(Field.DATA);
            var ops=com.mojang.serialization.JsonOps.INSTANCE;
            var encoded=Field.CODEC.encodeStart(ops,data).getOrThrow();
            h.assertTrue(d.shouldBeSaved() && Field.CODEC.parse(ops,encoded).getOrThrow().equals(data),"field data");
        }
        var immune=h.spawnWithNoFreeWill(EntityTypes.PIG,5,1,6);
        immune.setPermanentlyInvulnerable(true);
        var ally=h.spawnWithNoFreeWill(EntityTypes.PIG,5,1,6);
        var board=level.getScoreboard();
        var team=board.addPlayerTeam("field"+p.getId());
        board.addPlayerToTeam(ally.getScoreboardName(),team);
        board.addPlayerToTeam(p.getScoreboardName(),team);
        var golem=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,7,1,6);
        h.runAfterDelay(4,()->{
            h.assertTrue(displays.stream().noneMatch(d->d.isRemoved()),"protected target triggered sigil "+ally.getHealth()+" "+immune.getHealth());
            immune.discard();
            var first=h.spawnWithNoFreeWill(EntityTypes.PIG,5,1,6);
            var second=h.spawnWithNoFreeWill(EntityTypes.PIG,5,1,7);
            first.teleportTo(pos.x,pos.y,pos.z+5.7);
            second.teleportTo(pos.x,pos.y,pos.z+6.45);
            h.runAfterDelay(3,()->{
                h.assertTrue(first.getHealth()==4 && second.getHealth()==6,"sigil damage "+first.getHealth()+" "+second.getHealth());
                h.assertTrue(displays.stream().filter(d->d.isRemoved()).count()==1,"spent sigil");
                first.discard();
                second.discard();
            });
        });
        h.runAfterDelay(140,()->h.assertTrue(golem.getHealth()==100,"early storm"));
        h.runAfterDelay(160,()->h.assertTrue(golem.getHealth()==92,"storm "+golem.getHealth()));
        h.runAfterDelay(310,()->h.assertTrue(golem.getHealth()==84,"second storm"));
        h.runAfterDelay(605,()->{
            h.assertTrue(ally.getHealth()==10 && displays.stream().allMatch(d->d.isRemoved()),"ally and expiry");
            p.setXRot((float)Math.toDegrees(Math.atan2(p.getEyeHeight(),3)));
            wand.set(Wand.SLOT.get(),0);
            h.assertTrue(Magic.cast(p,wand,0) && Field.dispel(p) && !Field.dispel(p),"dispel once");
            board.removePlayerTeam(team);
            h.succeed();
        });
    }

    static void hammer(GameTestHelper h) {
        var p=h.makeMockServerPlayerInLevel();
        var level=p.level();
        var pos=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3,1,1)));
        p.teleportTo(pos.x,pos.y,pos.z);
        p.setNoGravity(true);
        p.setYRot(0);
        p.setXRot((float)Math.toDegrees(Math.atan2(p.getEyeHeight(),5)));
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("lightning_hammer","none","none","none","none"));
        h.setBlock(3,4,6,Blocks.STONE);
        h.assertTrue(!Magic.cast(p,wand,25) && Wand.mana(wand)==2500,"hammer roof");
        h.setBlock(3,4,6,Blocks.AIR);
        wand.set(Wand.MANA.get(),99);
        h.assertTrue(!Magic.cast(p,wand,25),"hammer low mana");
        wand.set(Wand.MANA.get(),200);
        h.assertTrue(!Magic.cast(p,wand,24) && Magic.cast(p,wand,25),"hammer charge");
        h.assertTrue(Wand.mana(wand)==100 && !Magic.cast(p,wand,25),"hammer payment");
        var list=level.getEntitiesOfClass(Hammer.class,p.getBoundingBox().inflate(64));
        h.assertTrue(list.size()==1,"one hammer");
        var hammer=list.getFirst();
        h.assertTrue(!hammer.shouldBeSaved() && Math.abs(hammer.getY()-pos.y-50.5)<.01
            && Magic.id("lightning_hammer").equals(hammer.getSlot(0).get().get(net.minecraft.core.component.DataComponents.ITEM_MODEL)),
            "hammer model and height");
        var direct=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,3,1,6);
        var ally=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,3,1,8);
        var board=level.getScoreboard();
        var team=board.addPlayerTeam("hammer"+p.getId());
        board.addPlayerToTeam(ally.getScoreboardName(),team);
        board.addPlayerToTeam(p.getScoreboardName(),team);
        var group=new java.util.ArrayList<net.minecraft.world.entity.LivingEntity>();
        for (int x:new int[]{1,5,7,9}) for (int z:new int[]{3,8})
            group.add(h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,x,1,z));
        var far=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,12,1,1);
        h.runAfterDelay(32,() -> {
            h.assertTrue(direct.getHealth()==90 && Math.abs(hammer.getY()-pos.y-.5)<.01,
                "hammer landing "+direct.getHealth()+" "+hammer.position());
            h.assertTrue(group.stream().allMatch(e->e.getHealth()==100),"no premature pulse");
        });
        h.runAfterDelay(70,() -> {
            h.assertTrue(direct.getHealth()==84 && group.stream().filter(e->e.getHealth()==94).count()==7,
                "eight hammer targets ally="+ally.getHealth()+" direct="+direct.getHealth()+" "+group.stream().map(e->e.getHealth()).toList());
            h.assertTrue(ally.getHealth()==100 && far.getHealth()==100 && p.getHealth()==20,"hammer exclusions ally="+ally.getHealth()+" far="+far.getHealth()+" owner="+p.getHealth());
            board.removePlayerTeam(team);
            ally.discard();

            group.forEach(net.minecraft.world.entity.Entity::discard);
        });
        h.runAfterDelay(110,() -> {
            h.assertTrue(direct.getHealth()==78 && far.getHealth()==100,"second pulse "+direct.getHealth()+" far="+far.getHealth());
            far.discard();
            direct.discard();
        });
        h.runAfterDelay(598,() -> h.assertTrue(!hammer.isRemoved(),"premature hammer cleanup"));
        h.runAfterDelay(603,() -> {
            h.assertTrue(hammer.isRemoved(),"hammer expiry");
            h.succeed();
        });
    }

    static void aura(GameTestHelper h) {
        var level=h.getLevel();
        for (int mode=0;mode<3;mode++) {
            var defender=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,1,1,1);
            var attacker=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,mode==1?11:3,1,1);
            for (var mob:java.util.List.of(defender,attacker))
                mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(Wizardry.AURA,600));
            var source=mode==2 ? new net.minecraft.world.damagesource.DamageSource(
                level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(net.minecraft.world.damagesource.DamageTypes.ARROW),attacker)
                : level.damageSources().mobAttack(attacker);
            defender.hurtServer(level,source,2);
            h.assertTrue(defender.getHealth()==98 && attacker.getHealth()==(mode==0?96:100),
                "aura mode "+mode+" health "+defender.getHealth()+" "+attacker.getHealth());
            defender.discard();
            attacker.discard();
        }
    }

    // Embedded players may not receive normal client movement ticks in GameTest.
    static void expireCooldown(GameTestHelper helper, net.minecraft.server.level.ServerPlayer player, ItemStack wand, int duration) {
        var cooldowns = player.getCooldowns();
        for (int t=0; t<duration && cooldowns.isOnCooldown(wand); t++) cooldowns.tick();
        helper.assertTrue(!cooldowns.isOnCooldown(wand), "cooldown expiry");
        helper.assertTrue(player.getMainHandItem()==wand, "hand changed");
    }

    static void defenses(GameTestHelper helper, net.minecraft.server.level.ServerPlayer player, String name,
                         net.minecraft.world.effect.MobEffectInstance effect) {
        switch (name) {
            case "static_aura" -> aura(helper);
            case "oakflesh" -> helper.assertTrue(player.getMaxHealth()==24 && player.getArmorValue()==3,"oak armor and health");
            case "ironflesh" -> helper.assertTrue(player.getArmorValue()==4
                && Math.abs(player.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)-.3)<.001,"iron resistance");
            case "diamondflesh" -> helper.assertTrue(player.getArmorValue()==4
                && player.getAttributeValue(Attributes.ARMOR_TOUGHNESS)==3,"diamond toughness");
            case "ward","greater_ward" -> {
                var level = player.level();
                for (int mode=0; mode<3; mode++) {
                    var golem = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,3);
                    golem.addEffect(new net.minecraft.world.effect.MobEffectInstance(effect));
                    var source = switch (mode) {
                        case 0 -> level.damageSources().magic();
                        case 1 -> level.damageSources().indirectMagic(player,player);
                        default -> level.damageSources().generic();
                    };
                    golem.hurtServer(level,source,10);
                    float expected = mode==2 ? 90 : name.equals("ward") ? 92 : 94;
                    helper.assertTrue(golem.getHealth()==expected, name+" damage mode "+mode+" hp "+golem.getHealth());
                    golem.discard();
                }
            }
        }
    }

    static void books(GameTestHelper helper, net.minecraft.server.level.ServerPlayer player, BlockPos table) {
        var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(table), net.minecraft.core.Direction.UP, table, false);
        var ops = player.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        for (var entry : Wizardry.BOOKS.entrySet()) {
            String id = entry.getKey();
            var spell = Magic.lookup(player, id);
            var book = new ItemStack(entry.getValue().get());
            player.setItemInHand(InteractionHand.OFF_HAND, book);
            for (Wand item : java.util.List.of(Wizardry.NOVICE.get(), Wizardry.WAND.get(), Wizardry.ADVANCED.get(), Wizardry.MASTER.get())) {
                var wand = new ItemStack(item);
                player.setItemInHand(InteractionHand.MAIN_HAND, wand);
                wand.set(Wand.SLOT.get(), 4);
                var context = new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit);
                item.useOn(context);
                helper.assertTrue(book.getCount()==1, "reusable book");
                if (item.tier < spell.tier()) {
                    helper.assertTrue(!wand.has(Wand.BINDINGS.get()), "tier rejection " + id);
                    continue;
                }
                helper.assertTrue(Wand.selected(wand).equals(id), "binding " + id);
                if (spell.effects().isEmpty() || item.tier != spell.tier()) continue;
                if (spell.charge()>0) {
                    helper.assertTrue(!Magic.cast(player,wand,0), "early release " + id);
                    for (int i=0; i<spell.charge(); i++) {
                        helper.assertTrue(Wand.mana(wand)==item.capacity, "premature charge " + id);
                        item.onUseTick(player.level(), player, wand, 72000-i);
                    }
                } else helper.assertTrue(Magic.cast(player,wand,0), "instant " + id);
                for (var effect : spell.effects()) {
                    var instance = player.getEffect(effect.effect());
                    helper.assertTrue(instance != null && instance.getDuration()==effect.ticks()
                        && instance.getAmplifier()==effect.amplifier(), "effect " + id);
                    defenses(helper,player,id,instance);
                    player.removeEffect(effect.effect());
                }
                if (id.equals("agility")) helper.assertTrue(wand.getOrDefault(Wand.XP.get(),0)==100,"first discovery gain");
                var saved = ItemStack.CODEC.encodeStart(ops, wand).getOrThrow();
                var restored = ItemStack.CODEC.parse(ops,saved).getOrThrow();
                helper.assertTrue(Wand.mana(restored)==item.capacity-spell.cost()
                    && Wand.selected(restored).equals(id), "saved wand " + id);
                helper.assertTrue(player.getCooldowns().isOnCooldown(wand), "cooldown " + id);
                expireCooldown(helper,player,wand,spell.cooldown());
            }
        }
    }

    static void progression(GameTestHelper helper, net.minecraft.server.level.ServerPlayer p) {
        var known = p.getData(Study.DATA);
        helper.assertTrue(known.known().contains("agility") && known.known().contains("magic_missile"),"discovery");
        helper.assertTrue(known.recent().size()==5,"history bound");
        var json = com.mojang.serialization.JsonOps.INSTANCE;
        var saved = Study.CODEC.encodeStart(json,known).getOrThrow();
        helper.assertTrue(Study.CODEC.parse(json,saved).getOrThrow().equals(known),"study persistence");
        for (var source : java.util.List.of(Wizardry.NOVICE.get(), Wizardry.SPECIALISTS.getFirst().get())) {
            var current = new ItemStack(source);
            p.setItemInHand(InteractionHand.MAIN_HAND,current);
            current.set(Wand.MANA.get(),345);
            var bindings = Wand.bindings(current);
            for (var holder : java.util.List.of(Wizardry.FIRST,Wizardry.SECOND,Wizardry.THIRD)) {
                var tome = holder.get();
                var stack = new ItemStack(tome);
                p.setItemInHand(InteractionHand.OFF_HAND,stack);
                tome.upgrade(p,current,stack);
                helper.assertTrue(stack.getCount()==1 && current==p.getMainHandItem(),"reject missing xp");
                current.set(Wand.XP.get(),Tome.REQUIRED[tome.rank-1]+7);
                tome.upgrade(p,current,stack);
                current=p.getMainHandItem();
                Wand next=(Wand)current.getItem();
                helper.assertTrue(next.tier==tome.rank && next.element.equals(source.element) && stack.isEmpty(),"upgrade");
                helper.assertTrue(Wand.mana(current)==345 && Wand.bindings(current).equals(bindings)
                    && current.getOrDefault(Wand.XP.get(),0)==7,"upgrade carry");
            }
        }
    }

    static void guided(GameTestHelper h,net.minecraft.server.level.ServerPlayer p) {
        var wand=new ItemStack(Wizardry.ADVANCED.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("homing_spark","lightning_disc","none","none","none"));
        var ally=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,3);
        var board=p.level().getScoreboard();
        var team=board.addPlayerTeam("guide"+p.getId());
        board.addPlayerToTeam(ally.getScoreboardName(),team);
        board.addPlayerToTeam(p.getScoreboardName(),team);
        // Shorten only the test range so both full flight lifetimes fit inside the fixture.
        var ops=p.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        for (String name:java.util.List.of("homing_spark","lightning_disc")) {
            var json=Spell.CODEC.encodeStart(ops,Magic.lookup(p,name)).getOrThrow().getAsJsonObject();
            json.addProperty("range",2);
            var flight=new Magic.Bolt(p,Spell.CODEC.parse(ops,json).getOrThrow(),1);
            int duration=name.equals("homing_spark") ? 50 : 30;
            double initial=flight.velocity.length();
            for (int step=1;step<=duration;step++) {
                h.assertTrue(flight.advance(p.level())==(step==duration),name+" expiry "+step);
            }
            double expected=initial*(name.equals("homing_spark") ? Math.pow(.99,duration) : 1);
            h.assertTrue(Math.abs(flight.velocity.length()-expected)<.00001,name+" drag");
        }
        // The first target's near edge is 0.3 blocks off the initial ray, beyond the .15 hit margin.
        var offAxis=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,6,1,6);
        var behind=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,6,1,9);
        wand.set(Wand.MANA.get(),9);
        h.assertTrue(!Magic.cast(p,wand,0),"spark low mana");
        wand.set(Wand.MANA.get(),35);
        h.assertTrue(Magic.cast(p,wand,0) && Wand.mana(wand)==25 && !Magic.cast(p,wand,0),"spark payment");
        h.runAfterDelay(16, () -> {
            h.assertTrue(offAxis.getHealth()==94 && behind.getHealth()==100 && ally.getHealth()==100,
                "spark guidance "+offAxis.getHealth()+" "+behind.getHealth()+" "+ally.getHealth());
            expireCooldown(h,p,wand,20);
            offAxis.discard();
            behind.discard();
            var primary=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,4);
            var lateral=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,6,1,5);
            var blocked=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,8);
            wand.set(Wand.SLOT.get(),1);
            h.assertTrue(!Magic.cast(p,wand,4),"disc early release");
            for (int i=0;i<5;i++) Wizardry.ADVANCED.get().onUseTick(p.level(),p,wand,72000-i);
            h.assertTrue(Wand.mana(wand)==0 && p.getCooldowns().isOnCooldown(wand),"disc cost");
            h.runAfterDelay(12, () -> {
                h.assertTrue(primary.getHealth()==88 && lateral.getHealth()==88 && blocked.getHealth()==100
                    && ally.getHealth()==100,"disc penetration "+primary.getHealth()+" "+lateral.getHealth()+" "+blocked.getHealth());
                expireCooldown(h,p,wand,60);
                board.removePlayerTeam(team);
                for (var mob:java.util.List.of(primary,lateral,blocked,ally)) mob.discard();
                h.runAfterDelay(2, () -> checkFlight(h,p,0));
            });
        });
    }

    private static final String[] PROJECTILES = {
        "thunderbolt","firebolt","lightning_arrow","dart","darkness_orb","ice_shard","ice_lance"
    };

    private static void checkFlight(GameTestHelper helper, net.minecraft.server.level.ServerPlayer player, int index) {
        if (index == PROJECTILES.length) {
            utility(helper,player);
            area(helper,player,0);
            return;
        }
        String name = PROJECTILES[index];
        Spell spell = Magic.lookup(player,name);
        var wand = new ItemStack(Wizardry.MASTER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"heal","blink","none","none"));
        var target = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,3);
        double speed = target.getAttributeValue(Attributes.MOVEMENT_SPEED);
        target.setNoGravity(true);
        double initialZ = target.getZ();
        var second = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,5);
        second.setNoGravity(true);
        boolean piercing = name.equals("ice_lance");
        wand.set(Wand.MANA.get(),spell.cost()-1);
        helper.assertTrue(!Magic.cast(player,wand,spell.charge()), name+" insufficient mana");
        wand.set(Wand.MANA.get(),spell.cost());
        if (piercing) {
            helper.assertTrue(!Magic.cast(player,wand,0),"no early lance");
            for (int i=0; i<5; i++) Wizardry.MASTER.get().onUseTick(player.level(),player,wand,72000-i);
        } else helper.assertTrue(Magic.cast(player,wand,0),name+" launch");
        helper.assertTrue(Wand.mana(wand)==0 && player.getCooldowns().isOnCooldown(wand),name+" cost and cooldown");
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(target.getHealth()==100-spell.damage(),name+" direct damage "+target.getHealth());
            helper.assertTrue(second.getHealth()==(piercing ? 90 : 100),name+" penetration "+second.getHealth());
            if (name.equals("firebolt")) helper.assertTrue(target.isOnFire(),"firebolt burn");
            if (name.equals("thunderbolt")) helper.assertTrue(target.getZ()>initialZ || target.getDeltaMovement().z>0,"thunderbolt push "+target.position()+" "+target.getDeltaMovement());
            var flight = spell.projectile().orElseThrow();
            flight.impact().ifPresent(effect -> {
                var applied = target.getEffect(effect);
                helper.assertTrue(applied!=null && applied.getAmplifier()==flight.strength()
                    && applied.getDuration()>=spell.duration()-6, name+" status");
            });
            if (name.equals("ice_shard")) {
                helper.assertTrue(Math.abs(target.getAttributeValue(Attributes.MOVEMENT_SPEED)-speed*.5)<.001, "frost slow");
                target.igniteForSeconds(3);
                helper.runAfterDelay(2, () -> {
                    helper.assertTrue(!target.isOnFire() && !target.hasEffect(Wizardry.CHILL),"frost extinguish");
                    target.discard();
                });
            } else target.discard();
            expireCooldown(helper,player,wand,spell.cooldown());
            second.discard();
            helper.runAfterDelay(3, () -> checkFlight(helper,player,index+1));
        });
    }

    private static final String[] AREAS = {
        "firebomb", "spark_bomb", "poison_bomb", "smoke_bomb", "force_orb", "ice_charge"
    };

    static void area(GameTestHelper h, net.minecraft.server.level.ServerPlayer p, int index) {
        if (index==AREAS.length) {
            h.succeed();
            return;
        }
        String name=AREAS[index];
        Spell spell=Magic.lookup(p,name);
        Burst burst=spell.projectile().orElseThrow().burst().orElseThrow();
        var wand=new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
        var primary=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,3);
        var secondary=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,7,1,3);
        var outside=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5+burst.radius(),1,3+burst.radius());
        var mobs=new java.util.ArrayList<net.minecraft.world.entity.LivingEntity>();
        mobs.add(primary);
        mobs.add(secondary);
        mobs.add(outside);
        if (name.equals("spark_bomb")) {
            for (int[] pos : new int[][]{{-1,3},{1,5},{3,5},{-1,5}}) {
                mobs.add(h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,4+pos[0],1,pos[1]));
            }
        }
        for (var mob : mobs) mob.setNoGravity(true);
        double initialX=secondary.getX();
        float health=p.getHealth();
        h.assertTrue(Magic.cast(p,wand,0),name+" launch");
        h.assertTrue(Wand.mana(wand)==2500-spell.cost() && !Magic.cast(p,wand,0),name+" cost/cooldown");
        // Inspect ice immediately after detonation, before the queued shards advance.
        h.runAfterDelay(burst.kind()==Burst.Kind.ICE ? 1 : 3, () -> {
            h.assertTrue(primary.getHealth()==100-spell.damage(),name+" primary hp "+primary.getHealth());
            h.assertTrue(secondary.getHealth()==100-burst.splash(),name+" secondary hp "+secondary.getHealth());
            h.assertTrue(outside.getHealth()==100 && outside.getActiveEffects().isEmpty() && !outside.isOnFire(),name+" outside");
            h.assertTrue(p.getHealth()==health && !p.isOnFire() && p.getActiveEffects().isEmpty(),name+" caster");
            switch (burst.kind()) {
                case FIRE -> h.assertTrue(primary.isOnFire() && secondary.isOnFire(),"fire area");
                case POISON -> {
                    var first=primary.getEffect(net.minecraft.world.effect.MobEffects.POISON);
                    var next=secondary.getEffect(net.minecraft.world.effect.MobEffects.POISON);
                    h.assertTrue(first!=null && next!=null && first.getDuration()>next.getDuration(),"poison duration");
                }
                case SMOKE -> h.assertTrue(primary.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)
                    && secondary.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS),"smoke");
                case FORCE -> h.assertTrue(secondary.getX()>initialX || secondary.getDeltaMovement().x>0,"repulsion");
                case SPARK -> h.assertTrue(mobs.stream().filter(m -> m.getHealth()==95).count()==4,"four sparks");
                case ICE -> h.assertTrue(primary.hasEffect(Wizardry.CHILL) && secondary.hasEffect(Wizardry.CHILL)
                    && primary.getEffect(Wizardry.CHILL).getAmplifier()==1,"ice blast");
            }
            expireCooldown(h,p,wand,spell.cooldown());
            if (burst.kind()==Burst.Kind.ICE) {
                h.runAfterDelay(3, () -> {
                    var frost=secondary.getEffect(Wizardry.CHILL);
                    int shard=Magic.lookup(p,"ice_shard").damage();
                    boolean hit=secondary.getHealth()==100-shard && frost!=null && frost.getDuration()>burst.duration();
                    h.assertTrue(hit || secondary.getHealth()==100,"ice shard damage "+secondary.getHealth());
                    mobs.forEach(net.minecraft.world.entity.Entity::discard);
                    area(h,p,index+1);
                });
                return;
            }
            mobs.forEach(net.minecraft.world.entity.Entity::discard);
            h.runAfterDelay(2, () -> area(h,p,index+1));
        });
    }

    static void utility(GameTestHelper h, net.minecraft.server.level.ServerPlayer p) {
        for (String id : java.util.List.of("greater_heal","group_heal","heal_ally","cure_effects",
                                          "replenish_hunger","satiety","leap","evade")) {
            var spell=Magic.lookup(p,id);
            var wand=new ItemStack(Wizardry.MASTER.get());
            wand.set(Wand.BINDINGS.get(),java.util.List.of(id,"none","none","none","none"));
            p.setItemInHand(InteractionHand.MAIN_HAND,wand);
            p.setHealth(p.getMaxHealth());
            p.getFoodData().setFoodLevel(20);
            p.setOnGround(false);
            p.setDeltaMovement(Vec3.ZERO);
            p.removeAllEffects();
            var target=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,3);
            target.setHealth(85);
            if (id.equals("heal_ally")) h.setBlock(5,2,2,Blocks.STONE);
            h.assertTrue(!Magic.cast(p,wand,spell.charge()) && Wand.mana(wand)==2500
                && !p.getCooldowns().isOnCooldown(wand),id+" reject invalid use");
            switch (id) {
                case "greater_heal","group_heal" -> p.setHealth(10);
                case "heal_ally" -> h.setBlock(5,2,2,Blocks.AIR);
                case "leap","evade" -> p.setOnGround(true);
                case "cure_effects" -> p.addEffect(new net.minecraft.world.effect.MobEffectInstance(Wizardry.CHILL,120));
                default -> {
                    p.getFoodData().setFoodLevel(2);
                    p.getFoodData().setSaturation(0);
                }
            }
            h.assertTrue(Magic.cast(p,wand,spell.charge()),id+" cast");
            h.assertTrue(Wand.mana(wand)==2500-spell.cost() && p.getCooldowns().isOnCooldown(wand),id+" charge once");
            var velocity=p.getDeltaMovement();
            boolean valid=switch (id) {
                case "greater_heal" -> p.getHealth()==18;
                case "group_heal" -> p.getHealth()==16 && target.getHealth()==85;
                case "heal_ally" -> target.getHealth()==90;
                case "leap" -> Math.abs(velocity.y-.65)<.001 && Math.abs(velocity.z-.3)<.001;
                case "evade" -> Math.abs(Math.abs(velocity.x)-1)<.001 && velocity.y==.25;
                case "cure_effects" -> !p.hasEffect(Wizardry.CHILL);
                case "satiety" -> p.getFoodData().getFoodLevel()==18 && Math.abs(p.getFoodData().getSaturationLevel()-3.2)<.001;
                default -> p.getFoodData().getFoodLevel()==8 && Math.abs(p.getFoodData().getSaturationLevel()-1.2)<.001;
            };
            h.assertTrue(valid,id+" outcome");
            expireCooldown(h,p,wand,spell.cooldown());
            target.discard();
        }
        p.setDeltaMovement(Vec3.ZERO);
    }

    static void motion(GameTestHelper h,net.minecraft.server.level.ServerPlayer p) {
        var wand=new ItemStack(Wizardry.ADVANCED.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("charge","paralysis","none","none","none"));
        wand.set(Wand.MANA.get(),19);
        h.assertTrue(!Magic.cast(p,wand,0),"charge low mana");
        wand.set(Wand.MANA.get(),100);
        var contact=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,2);
        h.assertTrue(Magic.cast(p,wand,0) && Wand.mana(wand)==80 && !Magic.cast(p,wand,0),"charge paid");
        Charge.advance(p);
        h.assertTrue(contact.getHealth()==92 && contact.getDeltaMovement().z>1.9,"charge hit "+contact.getDeltaMovement());
        p.setDeltaMovement(Vec3.ZERO);
        Charge.advance(p);
        h.assertTrue(p.getDeltaMovement().lengthSqr()==0,"charge ends on hit");
        contact.discard();
        expireCooldown(h,p,wand,50);
        h.assertTrue(Magic.cast(p,wand,0),"charge open ground");
        for (int i=0;i<10;i++) {
            Charge.advance(p);
            h.assertTrue(Math.abs(p.getDeltaMovement().z-2)<.001,"charge speed "+i);
            p.setDeltaMovement(Vec3.ZERO);
        }
        Charge.advance(p);
        h.assertTrue(p.getDeltaMovement().lengthSqr()==0,"charge maximum duration");
        expireCooldown(h,p,wand,50);
        h.setBlock(5,1,2,Blocks.STONE);
        h.assertTrue(Magic.cast(p,wand,0),"charge at wall");
        Charge.advance(p);
        h.assertTrue(p.getDeltaMovement().lengthSqr()==0,"wall stops charge");
        h.setBlock(5,1,2,Blocks.AIR);
        expireCooldown(h,p,wand,50);

        wand.set(Wand.SLOT.get(),1);
        var victim=h.spawn(EntityTypes.IRON_GOLEM,new BlockPos(5,1,4));
        victim.setNoAi(false);
        h.setBlock(5,2,2,Blocks.STONE);
        h.assertTrue(!Magic.cast(p,wand,9) && Magic.cast(p,wand,10) && Wand.mana(wand)==20
            && victim.getHealth()==100 && !victim.isNoAi(),"paralysis blocked but paid");
        expireCooldown(h,p,wand,60);
        h.setBlock(5,2,2,Blocks.AIR);
        h.assertTrue(Magic.cast(p,wand,10) && Wand.mana(wand)==0 && p.getCooldowns().isOnCooldown(wand),"paralysis paid");
        h.assertTrue(victim.getHealth()==96 && victim.isNoAi() && victim.getEffect(Wizardry.PARALYSIS).getDuration()==100
            && victim.getAttributeValue(Attributes.MOVEMENT_SPEED)==0,"paralysis hit");
        expireCooldown(h,p,wand,60);
        var spell=Magic.lookup(p,"paralysis");
        Paralysis.apply(p,spell);
        h.assertTrue(p.getEffect(Wizardry.PARALYSIS).getDuration()==50 && p.getAttributeValue(Attributes.JUMP_STRENGTH)==0,"player paralysis");
        p.removeEffect(Wizardry.PARALYSIS);
        victim.removeEffect(Wizardry.PARALYSIS);
        var inert=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,8,1,4);
        inert.setNoAi(true);
        Paralysis.apply(inert,spell);
        inert.removeEffect(Wizardry.PARALYSIS);
        var expires=h.spawn(EntityTypes.IRON_GOLEM,new BlockPos(9,1,5));
        expires.setNoAi(false);
        expires.addEffect(new net.minecraft.world.effect.MobEffectInstance(Wizardry.PARALYSIS,2));
        h.assertTrue(expires.isNoAi(),"temporary paralysis");
        var critical=h.spawn(EntityTypes.IRON_GOLEM,new BlockPos(10,1,8));
        critical.setNoAi(false);
        critical.setHealth(6);
        Paralysis.apply(critical,spell);
        critical.hurtServer(p.level(),p.damageSources().magic(),2);
        h.assertTrue(!critical.hasEffect(Wizardry.PARALYSIS),"critical release");
        h.runAfterDelay(4, () -> {
            h.assertTrue(!victim.isNoAi() && !critical.isNoAi() && !expires.isNoAi()
                && inert.isNoAi() && !expires.hasEffect(Wizardry.PARALYSIS),"AI restoration "+victim.isNoAi()
                +" "+critical.isNoAi()+" "+expires.isNoAi()+" "+inert.isNoAi());
            for (var mob:java.util.List.of(victim,critical,expires,inert)) mob.discard();
            electricity(h,p);
            storm(h,p);
        });
    }

    static void arcAndFlash(GameTestHelper h, net.minecraft.server.level.ServerPlayer p) {
        var wand=new ItemStack(Wizardry.NOVICE.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("arc","none","none","none","none"));
        var ally=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,3);
        var stand=h.spawn(EntityTypes.ARMOR_STAND,new BlockPos(5,1,2));
        var board=p.level().getScoreboard();
        var team=board.addPlayerTeam("flash"+p.getId());
        board.addPlayerToTeam(ally.getScoreboardName(),team);
        board.addPlayerToTeam(p.getScoreboardName(),team);
        try {
            var distant=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,11);
            h.assertTrue(!Magic.cast(p,wand,0) && Wand.mana(wand)==700,"arc out of range");
            var second=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,6);
            var first=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,4);
            h.setBlock(5,2,3,Blocks.STONE);
            h.assertTrue(!Magic.cast(p,wand,0) && Wand.mana(wand)==700
                && !p.getCooldowns().isOnCooldown(wand),"arc behind wall");
            h.setBlock(5,2,3,Blocks.AIR);
            wand.set(Wand.MANA.get(),4);
            h.assertTrue(!Magic.cast(p,wand,0),"arc low mana");
            wand.set(Wand.MANA.get(),10);
            h.assertTrue(Magic.cast(p,wand,0) && !Magic.cast(p,wand,0) && Wand.mana(wand)==5,"arc cost");
            h.assertTrue(first.getHealth()==97 && second.getHealth()==100 && distant.getHealth()==100
                && ally.getHealth()==100,"arc single hit");
            expireCooldown(h,p,wand,15);
            first.discard();
            second.discard();
            distant.discard();

            var flash=new ItemStack(Wizardry.WAND.get());
            p.setItemInHand(InteractionHand.MAIN_HAND,flash);
            flash.set(Wand.BINDINGS.get(),java.util.List.of("blinding_flash","none","none","none","none"));
            flash.set(Wand.MANA.get(),19);
            h.assertTrue(!Magic.cast(p,flash,0),"flash low mana");
            flash.set(Wand.MANA.get(),40);
            h.assertTrue(Magic.cast(p,flash,0) && Wand.mana(flash)==20,"flash empty area");
            expireCooldown(h,p,flash,60);
            var edge=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,8,1,5);
            var corner=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,9,1,5);
            var hidden=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,5);
            h.setBlock(5,2,4,Blocks.STONE);
            h.assertTrue(Magic.cast(p,flash,0) && Wand.mana(flash)==0 && p.getCooldowns().isOnCooldown(flash),"flash cost");
            var blind=net.minecraft.world.effect.MobEffects.BLINDNESS;
            for (var target:java.util.List.of(edge,hidden)) {
                var effect=target.getEffect(blind);
                h.assertTrue(target.getHealth()==100 && effect!=null && effect.getAmplifier()==0
                    && effect.getDuration()==300,"flash duration at "+target.position());
            }
            h.assertTrue(!corner.hasEffect(blind) && !ally.hasEffect(blind) && !stand.hasEffect(blind)
                && !p.hasEffect(blind),"flash exclusions");
            expireCooldown(h,p,flash,60);
            edge.discard();
            hidden.discard();
            corner.discard();
        } finally {
            h.setBlock(5,2,4,Blocks.AIR);
            board.removePlayerTeam(team);
            ally.discard();
            stand.discard();
        }
    }

    static void storm(GameTestHelper h, net.minecraft.server.level.ServerPlayer p) {
        var item=Wizardry.MASTER.get();
        var wand=new ItemStack(item);
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("lightning_bolt","lightning_web","none","none","none"));
        var before=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,2);
        var target=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,6,1,7);
        var far=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,10,1,7);
        var ally=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,4,1,7);
        var board=p.level().getScoreboard();
        var team=board.addPlayerTeam("storm"+p.getId());
        board.addPlayerToTeam(ally.getScoreboardName(),team);
        board.addPlayerToTeam(p.getScoreboardName(),team);
        try {
            wand.set(Wand.MANA.get(),39);
            h.assertTrue(!Magic.cast(p,wand,10),"bolt mana");
            wand.set(Wand.MANA.get(),55);
            h.setBlock(5,4,7,Blocks.STONE);
            h.assertTrue(!Magic.cast(p,wand,10) && Wand.mana(wand)==55 && target.getHealth()==100,"roof blocks bolt");
            h.setBlock(5,4,7,Blocks.AIR);
            h.assertTrue(!Magic.cast(p,wand,9),"bolt early");
            h.assertTrue(Magic.cast(p,wand,10),"exposed block");
            h.assertTrue(Wand.mana(wand)==15 && !Magic.cast(p,wand,10),"bolt payment and cooldown");
            h.assertTrue(target.getHealth()==95 && !target.isOnFire() && target.getDeltaMovement().lengthSqr()==0,
                "single bolt strike hp="+target.getHealth());
            h.assertTrue(ally.getHealth()==100 && far.getHealth()==100 && before.getHealth()==100,"bolt exclusions");
            h.assertTrue(p.level().getBlockState(h.absolutePos(new BlockPos(5,3,7))).isAir(),"bolt fire");
            expireCooldown(h,p,wand,80);
            for (var mob:java.util.List.of(before,target,far,ally)) mob.discard();
        } finally {
            board.removePlayerTeam(team);
        }

        wand.set(Wand.SLOT.get(),1);
        var primary=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,4);
        var secondary=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,8,1,4);
        var tertiary=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,11,1,4);
        item.use(p.level(),p,InteractionHand.MAIN_HAND);
        h.assertTrue(p.isUsingItem(),"start web");
        for (int tick=0;tick<15;tick++) item.onUseTick(p.level(),p,wand,72000-tick);
        h.assertTrue(Wand.mana(wand)==15 && primary.getHealth()==100,"web charge");
        item.onUseTick(p.level(),p,wand,71985);
        h.assertTrue(Wand.mana(wand)==7 && primary.getHealth()==95 && secondary.getHealth()==96
            && tertiary.getHealth()==97,"web damage and first payment");
        h.assertTrue(primary.getDeltaMovement().lengthSqr()==0 && !p.getCooldowns().isOnCooldown(wand),"web no push");
        for (int tick=16;tick<25;tick++) item.onUseTick(p.level(),p,wand,72000-tick);
        h.assertTrue(Wand.mana(wand)==7,"no intermediate payment");
        h.setBlock(5,2,2,Blocks.STONE);
        item.onUseTick(p.level(),p,wand,71975);
        h.assertTrue(Wand.mana(wand)==0 && p.isUsingItem(),"web miss payment");
        h.setBlock(5,2,2,Blocks.AIR);
        item.onUseTick(p.level(),p,wand,71965);
        h.assertTrue(!p.isUsingItem() && p.getCooldowns().isOnCooldown(wand),"web exhausted");
        expireCooldown(h,p,wand,70);
        for (var mob:java.util.List.of(primary,secondary,tertiary)) mob.discard();
        h.runAfterDelay(2, () -> rays(h,p,0));
    }

    static void electricity(GameTestHelper h, net.minecraft.server.level.ServerPlayer p) {
        var item=Wizardry.ADVANCED.get();
        var wand=new ItemStack(item);
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("chain_lightning","lightning_pulse","none","none","none"));
        var board=p.level().getScoreboard();
        var team=board.addPlayerTeam("wizardry"+p.getId());
        var ally=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,6,1,2);
        board.addPlayerToTeam(ally.getScoreboardName(),team);
        board.addPlayerToTeam(p.getScoreboardName(),team);
        var health=p.getHealth();
        try {
            h.assertTrue(!Magic.cast(p,wand,5),"chain miss");
            var first=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,4);
            var branch=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,8,1,4);
            var near=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,11,1,4);
            var next=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,11,1,5);
            var excluded=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,12,1,4);
            var outside=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,13,1,10);
            h.setBlock(5,2,2,Blocks.STONE);
            h.assertTrue(!Magic.cast(p,wand,5) && Wand.mana(wand)==1500,"chain wall");
            h.setBlock(5,2,2,Blocks.AIR);
            wand.set(Wand.MANA.get(),24);
            h.assertTrue(!Magic.cast(p,wand,5),"chain low mana");
            wand.set(Wand.MANA.get(),100);
            for (int tick=0;tick<4;tick++) item.onUseTick(p.level(),p,wand,72000-tick);
            h.assertTrue(first.getHealth()==100 && Wand.mana(wand)==100,"chain charge");
            item.onUseTick(p.level(),p,wand,71996);
            h.assertTrue(first.getHealth()==90 && branch.getHealth()==92,"chain first two tiers");
            h.assertTrue(near.getHealth()==94 && next.getHealth()==94 && excluded.getHealth()==100,"two tertiary targets");
            h.assertTrue(outside.getHealth()==100 && ally.getHealth()==100 && p.getHealth()==health,"chain exclusions");
            h.assertTrue(Wand.mana(wand)==75 && !Magic.cast(p,wand,5),"chain single charge");
            expireCooldown(h,p,wand,50);
            for (var e : java.util.List.of(first,branch,near,next,excluded,outside)) e.discard();

            var center=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,4);
            var group=new java.util.ArrayList<net.minecraft.world.entity.LivingEntity>();
            for (int x : new int[]{2,8}) for (int z : new int[]{2,4,6})
                group.add(h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,x,1,z));
            h.assertTrue(Magic.cast(p,wand,5) && group.stream().filter(e->e.getHealth()==92).count()==5,
                "five secondary targets");
            h.assertTrue(group.stream().filter(e->e.getHealth()==94).count()==1,"remaining tertiary target");
            expireCooldown(h,p,wand,50);
            center.discard();
            group.forEach(net.minecraft.world.entity.Entity::discard);

            wand.set(Wand.SLOT.get(),1);
            var edge=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,8,1,1);
            var corner=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,8,1,3);
            var vertical=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,2,1);
            p.setOnGround(false);
            h.assertTrue(!Magic.cast(p,wand,0) && Wand.mana(wand)==50,"airborne pulse");
            p.setOnGround(true);
            h.assertTrue(Magic.cast(p,wand,0) && !Magic.cast(p,wand,0) && Wand.mana(wand)==25,"pulse cooldown");
            h.assertTrue(edge.getHealth()==92 && Math.abs(edge.getDeltaMovement().x-.8)<.0001
                && edge.getDeltaMovement().y==0,"pulse edge "+edge.getHealth()+" "+edge.getDeltaMovement());
            h.assertTrue(vertical.getHealth()==92 && vertical.getDeltaMovement().lengthSqr()==0,"vertical pulse");
            h.assertTrue(corner.getHealth()==100 && ally.getHealth()==100 && p.getHealth()==health,"pulse exclusions");
            expireCooldown(h,p,wand,75);
            edge.discard();
            corner.discard();
            vertical.discard();
        } finally {
            board.removePlayerTeam(team);
            ally.discard();
        }
    }

    // Let the victim tick normally between pulses, including the vanilla invulnerability window.
    static void consecutive(GameTestHelper h, net.minecraft.server.level.ServerPlayer p) {
        var wand = new ItemStack(Wizardry.MASTER.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of("lightning_ray","none","none","none","none"));
        var target = h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,3);
        target.setNoGravity(true);
        h.assertTrue(Magic.cast(p,wand,0) && target.getHealth()==97,"initial shock");
        h.runAfterDelay(8, () -> h.assertTrue(Magic.cast(p,wand,8) && target.getHealth()==97
            && Wand.mana(wand)==2497,"no intermediate damage"));
        h.runAfterDelay(10, () -> {
            h.assertTrue(Magic.cast(p,wand,10) && target.getHealth()==94 && Wand.mana(wand)==2495,
                "second shock hp="+target.getHealth());
            target.discard();
            h.runAfterDelay(2, () -> guided(h,p));
        });
    }

    private static final String[] RAYS = {"fire_breath","guardian_beam","flame_ray","lightning_ray","life_drain","ray_of_purification","frost_ray"};

    static void rays(GameTestHelper h, net.minecraft.server.level.ServerPlayer p, int index) {
        if (index==RAYS.length) {
            consecutive(h,p);
            return;
        }
        String name=RAYS[index];
        var spell=Magic.lookup(p,name);
        var item=Wizardry.MASTER.get();
        var wand=new ItemStack(item);
        p.setItemInHand(InteractionHand.MAIN_HAND,wand);
        wand.set(Wand.BINDINGS.get(),java.util.List.of(name,"none","none","none","none"));
        wand.set(Wand.MANA.get(),spell.cost());
        p.setHealth(10);
        var target=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,3);
        var behind=h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,5);
        item.use(p.level(),p,InteractionHand.MAIN_HAND);
        h.assertTrue(p.isUsingItem(),name+" start");
        for (int t=0; t<spell.charge(); t++) {
            item.onUseTick(p.level(),p,wand,72000-t);
            h.assertTrue(Wand.mana(wand)==spell.cost() && target.getHealth()==100,name+" warmup");
        }
        item.onUseTick(p.level(),p,wand,72000-spell.charge());
        h.assertTrue(target.getHealth()==100-spell.damage() && behind.getHealth()==100,name+" first hit "+target.getHealth());
        h.assertTrue(Wand.mana(wand)==spell.cost()/2 && !p.getCooldowns().isOnCooldown(wand),name+" partial charge");
        switch (name) {
            case "fire_breath","flame_ray" -> h.assertTrue(target.isOnFire(),"burn");
            case "life_drain" -> h.assertTrue(Math.abs(p.getHealth()-10.7f)<.001,"drain");
            case "frost_ray" -> h.assertTrue(target.hasEffect(Wizardry.CHILL),"chill");
            case "ray_of_purification" -> h.assertTrue(target.getEffect(net.minecraft.world.effect.MobEffects.BLINDNESS).getDuration()==60,"blindness");
        }
        target.discard();
        h.setBlock(5,2,2,Blocks.STONE);
        for (int t=1;t<=10;t++) item.onUseTick(p.level(),p,wand,72000-spell.charge()-t);
        h.assertTrue(behind.getHealth()==100 && Wand.mana(wand)==0 && p.isUsingItem(),name+" wall and second payment");
        h.setBlock(5,2,2,Blocks.AIR);
        if (spell.cooldown()>0) {
            p.stopUsingItem();
            h.assertTrue(p.getCooldowns().isOnCooldown(wand),"cooldown on release");
            expireCooldown(h,p,wand,spell.cooldown());
            behind.discard();
            if (name.equals("ray_of_purification")) {
            var undead=h.spawnWithNoFreeWill(EntityTypes.ZOMBIE,5,1,3);
            wand.set(Wand.MANA.get(),5);
            h.assertTrue(Magic.cast(p,wand,10) && undead.getHealth()==16,"purification undead hp="+undead.getHealth());
            undead.discard();
            }
        } else {
            item.onUseTick(p.level(),p,wand,72000-20);
            h.assertTrue(!p.isUsingItem() && behind.getHealth()==100,name+" depleted");
            behind.discard();
        }
        p.setHealth(p.getMaxHealth());
        h.runAfterDelay(2, () -> rays(h,p,index+1));
    }

    static void casting(GameTestHelper helper) {
        ItemStack wand = new ItemStack(Wizardry.WAND.get());
        helper.assertTrue(Wand.mana(wand) == 1000, "initial mana");
        wand.set(Wand.MANA.get(), 950);
        helper.assertTrue(Wand.mana(wand.copy()) == 950, "copy mana");
        var player = helper.makeMockServerPlayerInLevel();
        player.getAbilities().instabuild = false;
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        var origin = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(5,1,1)));
        player.teleportTo(origin.x,origin.y,origin.z);
        player.setYRot(0);
        player.setNoGravity(true);
        var bench = new BlockPos(6,1,1);
        helper.setBlock(bench, Wizardry.TABLE.get());
        var crystals = new ItemStack(Wizardry.CRYSTAL.get(), 2);
        player.setItemInHand(InteractionHand.OFF_HAND, crystals);
        var targetPos = helper.absolutePos(bench);
        var ctx = new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(targetPos), net.minecraft.core.Direction.UP, targetPos, false));
        Wizardry.WAND.get().useOn(ctx);
        Wizardry.WAND.get().useOn(ctx);
        helper.assertTrue(Wand.mana(wand)==1000 && crystals.getCount()==1, "recharge capped and paid once");
        helper.assertTrue(Wizardry.SPECIALISTS.size()==28,"specialist count");
        for (var entry : Wizardry.SPECIALISTS) {
            var specialist = entry.get();
            helper.assertTrue(specialist.potency("magic")==1f, "neutral potency");
            helper.assertTrue(Math.abs(specialist.potency(specialist.element)-(1+.15*(specialist.tier+1)))<.0001,
                "matching potency");
        }
        books(helper, player, targetPos);
        progression(helper,player);
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        player.setXRot(0);
        helper.setBlock(5,0,1,Blocks.STONE);
        helper.setBlock(5,2,5,Blocks.STONE);
        helper.assertTrue(Magic.request(player) && !Magic.request(player), "same tick limit");
        for (int i=0; i<5; i++) {
            var spell = Magic.lookup(player, Wand.SLOTS[i]);
            wand.set(Wand.SLOT.get(),i);
            wand.set(Wand.MANA.get(),0);
            helper.assertTrue(!Magic.cast(player,wand,0), "empty wand " + i);
            wand.set(Wand.MANA.get(),1000);
            if (i==3) {
                player.setHealth(20);
                helper.assertTrue(!Magic.cast(player,wand,0), "full health");
                player.setHealth(10);
            }
            helper.assertTrue(Magic.cast(player,wand,0), "cast " + i);
            int cost = i==2 ? 3 : spell.cost();
            helper.assertTrue(Wand.mana(wand)==1000-cost, "cost " + i);
            if (i==2) {
                helper.assertTrue(Magic.cast(player,wand,10) && Wand.mana(wand)==995, "ray cost");
            } else {
                helper.assertTrue(player.getCooldowns().isOnCooldown(wand) && !Magic.cast(player,wand,0), "cooldown " + i);
                player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(wand));
            }
            if (i==3) helper.assertTrue(player.getHealth()==14, "heal");
            if (i==4) helper.assertTrue(player.getZ()>origin.z+2, "blink");
        }
        helper.runAfterDelay(18, () -> {
            player.teleportTo(origin.x, origin.y, origin.z);
            var target = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, 5,1,3);
            target.setNoGravity(true);
            wand.set(Wand.SLOT.get(),0);
            helper.assertTrue(Magic.cast(player,wand,0), "launch missile");
            helper.runAfterDelay(12, () -> {
                helper.assertTrue(target.getHealth()==97, "missile damage");
                // Separate targets keep damage resistance frames independent of player/chunk ticking.
                target.discard();
                var fireTarget = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, 5,1,3);
                fireTarget.setNoGravity(true);
                expireCooldown(helper, player, wand, 5);
                wand.set(Wand.SLOT.get(),1);
                helper.assertTrue(Magic.cast(player,wand,0), "launch fireball");
                helper.runAfterDelay(5, () -> {
                    helper.assertTrue(fireTarget.getHealth()==95 && fireTarget.isOnFire(),
                        "fireball hp="+fireTarget.getHealth()+" fire="+fireTarget.isOnFire());
                    fireTarget.discard();
                    helper.runAfterDelay(12, () -> {
                        expireCooldown(helper, player, wand, 15);
                        var rayTarget = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM,5,1,3);
                        rayTarget.setNoGravity(true);
                        wand.set(Wand.SLOT.get(),2);
                        helper.assertTrue(Magic.cast(player,wand,0), "launch ray");
                        helper.assertTrue(rayTarget.getHealth()==97 && rayTarget.hasEffect(Wizardry.CHILL), "ray damage and effect");
                        rayTarget.discard();
                        helper.setBlock(5,2,5,Blocks.AIR);
                        arcAndFlash(helper,player);
                        helper.setBlock(5,2,7,Blocks.STONE);
                        motion(helper,player);
                    });
                });
            });
        });
    }
}
