package wizardry;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

final class WildMobs {
    static void install(IEventBus bus) {
        for (var entry:java.util.List.of(Summons.ICE,Summons.WRAITH,Summons.SHADOW,Summons.ELEMENTAL,
            Summons.PHOENIX,Summons.GIANT,Minions.SPIRIT_HORSE,Minions.SPIRIT_WOLF,Minions.SPECTRAL_GOLEM)) {
            Wizardry.ITEMS.registerItem(entry.getId().getPath()+"_spawn_egg",p->new SpawnEggItem(p.spawnEgg(entry.get())));
        }
        bus.addListener((RegisterSpawnPlacementsEvent e)->{
            register(e,Mage.EVIL.get());
            register(e,Summons.ICE.get());
            register(e,Summons.WRAITH.get());
        });
    }
    private static <T extends Mob> void register(RegisterSpawnPlacementsEvent e,EntityType<T> type) {
        e.register(type,SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            WildMobs::spawn,RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
    private static boolean spawn(EntityType<? extends Mob> type,ServerLevelAccessor world,EntitySpawnReason reason,
                                 BlockPos pos,RandomSource rng) {
        if (reason==EntitySpawnReason.NATURAL && (!ServerSettings.WILD.get() ||
            world.getLevel().dimension()!=Level.OVERWORLD || world.getBiome(pos).is(Biomes.MUSHROOM_FIELDS) ||
            (type==Summons.WRAITH.get() && !world.getLevel().isThundering()))) return false;
        return world.getDifficulty()!=Difficulty.PEACEFUL && Monster.checkMonsterSpawnRules(type,world,reason,pos,rng);
    }
    static boolean hostile(Mob mob,LivingEntity victim) {
        return victim!=mob && victim.isAlive() && !victim.isSpectator() && !victim.isInvisible() && !mob.isAlliedTo(victim)
            && !victim.isPermanentlyInvulnerable() && (victim instanceof Player p ? !p.isCreative() :
                victim==mob.getLastHurtByMob() || victim instanceof Mage && !(victim instanceof Mage.Evil));
    }
    private int delay=30;
    private MageShot shot;

    void tick(Mob mob,ServerLevel world) {
        if (world.getDifficulty()==Difficulty.PEACEFUL) { mob.discard(); return; }
        if (shot!=null && shot.advance(world,mob)) shot=null;
        if (delay>0) delay--;
        var target=mob.getTarget();
        if (target!=null && (!hostile(mob,target) || mob.distanceToSqr(target)>256 || !mob.hasLineOfSight(target))) {
            mob.setTarget(null);
            mob.getNavigation().stop();
            target=null;
        }
        if (target==null && (mob.tickCount+mob.getId())%10==0) {
            double best=256;
            for (var e:world.getEntitiesOfClass(LivingEntity.class,mob.getBoundingBox().inflate(16),v->hostile(mob,v))) {
                double d=mob.distanceToSqr(e);
                if (d<best && mob.hasLineOfSight(e)) { target=e; best=d; }
            }
            mob.setTarget(target);
            target=mob.getTarget();
        }
        if (target==null) return;
        mob.getLookControl().setLookAt(target,30,30);
        var id=mob.getType()==Summons.WRAITH.get() ? "arc" : mob.getType()==Summons.ICE.get() ? "ice_shard" :
            mob instanceof ShadowWraith ? "darkness_orb" : "lightning_disc";
        var spell=world.registryAccess().lookupOrThrow(Spell.KEY).getValue(Magic.id(id));
        if (spell==null) return;
        if (mob.distanceToSqr(target)>spell.range()*spell.range()) {
            if (mob.tickCount%10==0) mob.getNavigation().moveTo(target,1);
            return;
        }
        mob.getNavigation().stop();
        if (delay>0 || shot!=null) return;
        if (mob.distanceToSqr(target)<4) {
            mob.doHurtTarget(world,target);
            delay=20;
        } else if (id.equals("arc")) {
            if (!MageRay.clear(world,mob,target)) { delay=10; return; }
            Lightning.sparks(mob,mob.getEyePosition(),target.getBoundingBox().getCenter());
            target.hurtServer(world,world.damageSources().indirectMagic(mob,mob),spell.damage());
            mob.playSound(Wizardry.STORM.get(),1,1.4f);
            delay=30;
        } else if (spell.projectile().isPresent()) {
            shot=new MageShot(mob,target,spell);
            delay=30+spell.cooldown();
        }
    }
}
