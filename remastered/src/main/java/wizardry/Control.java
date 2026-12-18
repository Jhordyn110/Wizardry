package wizardry;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

final class Control {
    static final Map<String,DeferredHolder<MobEffect,Battle>> BOONS=new HashMap<>();
    static void install() {
        for (var key:"frost_step slow_time sixth_sense muffle mirage".split(" ")) BOONS.put(key,Battle.register(key,true,0x64c3df));
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((LivingChangeTargetEvent e)->{
            var t=e.getNewAboutToBeSetTarget();
            if (t==null) return;
            if (t.hasEffect(BOONS.get("mirage")) || t.hasEffect(BOONS.get("muffle")) && !e.getEntity().hasLineOfSight(t)) e.setCanceled(true);
            if (e.getEntity() instanceof Mob m && m.hasData(Zone.DATA) && m.getData(Zone.DATA).owner().equals(t.getUUID())) e.setCanceled(true);
        });
        bus.addListener((EntityTickEvent.Pre e)->{
            var t=e.getEntity();
            if (!(t.level() instanceof ServerLevel w)) return;
            if (t instanceof ServerPlayer p) {
                if (p.tickCount%4==0 && p.hasEffect(BOONS.get("frost_step"))) freeze(p,p.blockPosition().below(),2,90);
                if (p.tickCount%10==0 && p.hasEffect(BOONS.get("sixth_sense"))) {
                    var s=Magic.lookup(p,"sixth_sense");
                    if (s!=null) for (var enemy:w.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(Math.min(24,s.param("effect_radius"))),
                        m->m instanceof net.minecraft.world.entity.monster.Enemy && Burst.canHit(p,m)))
                        enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING,14,0,false,false));
                }
                return;
            }
            if (!(t instanceof Mob || t instanceof Projectile)) return;
            if (t instanceof Mob mob && t.hasData(Zone.DATA)) tick(mob,w,t.getData(Zone.DATA));
            if (w.getGameTime()%4==0 || t.hasData(Summons.DATA)) return;
            for (var p:w.players()) if (p.hasEffect(BOONS.get("slow_time")) && !(t instanceof Projectile q && q.getOwner()==p)) {
                var s=Magic.lookup(p,"slow_time");
                if (s!=null && t.distanceToSqr(p)<Math.pow(Math.min(s.param("effect_radius"),16),2)) {
                    e.setCanceled(true);
                    return;
                }
            }
        });
    }
    static void freeze(ServerPlayer p,BlockPos base,int r,int lifetime) {
        var w=p.level();
        for (var pos:BlockPos.betweenClosed(base.offset(-r,0,-r),base.offset(r,0,r))) {
            if (base.distSqr(pos)>r*r || !w.hasChunkAt(pos) || !w.getBlockState(pos).is(Blocks.WATER)
                || !w.getFluidState(pos).isSource() || !w.isEmptyBlock(pos.above()) || !Terrain.allowed(p,pos)) continue;
            if (w.setBlockAndUpdate(pos.immutable(),Blocks.FROSTED_ICE.defaultBlockState()))
                w.scheduleTick(pos.immutable(),Blocks.FROSTED_ICE,lifetime);
        }
    }
    static boolean cast(ServerPlayer p,Spell s,float power,String name) {
        var w=p.level();
        if (BOONS.containsKey(name)) {
            int duration=name.equals("sixth_sense") ? s.duration() : (int)s.param(name+"_duration");
            if (duration<=0 || p.hasEffect(BOONS.get(name))) return false;
            if (name.equals("mirage") || name.equals("muffle")) {
                for (var m:w.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(24),m->m.getTarget()==p))
                    if (name.equals("mirage") || !m.hasLineOfSight(p)) m.setTarget(null);
            }
            return p.addEffect(new MobEffectInstance(BOONS.get(name),duration,(int)s.param(name+"_strength")));
        }
        var from=p.getEyePosition();
        var wall=Magic.clip(p,from,from.add(p.getLookAngle().scale(s.range())));
        if (wall==null) return false;
        var hit=Lightning.firstTarget(p,from,wall.getLocation());
        if (hit==null || !(hit.getEntity() instanceof Mob mob) || mob.hasData(Summons.DATA) || mob.hasData(Zone.DATA)
            || mob instanceof net.minecraft.world.entity.boss.wither.WitherBoss || mob.isPassenger() || mob.isVehicle()
            || mob instanceof TamableAnimal animal && animal.isTame()) return false;
        int duration=switch(name) {
            case "bubble","slime" -> (int)s.param("duration");
            case "petrify" -> (int)s.param("minimum_effect_duration");
            default -> s.duration();
        };
        if (duration<=0) return false;
        if (name.equals("slime")) return MagicSlime.attach(p,mob,duration);
        if (name.equals("possession") && (p.getHealth()<=s.param("critical_health") || p.isPassenger() || !p.startRiding(mob,true,true))) return false;
        if (name.equals("ice_statue") && Burst.frostImmune(mob)) return false;
        mob.setTarget(null);
        mob.setData(Zone.DATA,new Zone(p.getUUID(),name,w.getGameTime()+duration,power,mob.position()));
        if (!name.equals("mind_control") && !name.equals("possession"))
            mob.addEffect(new MobEffectInstance(Wizardry.PARALYSIS,duration));
        return true;
    }

    static void tick(Mob m,ServerLevel w,Zone z) {
        if (!(w.getEntity(z.owner()) instanceof ServerPlayer p) || !p.isAlive() || z.start()<=w.getGameTime()
            || z.name().equals("possession") && p.getVehicle()!=m) {
            m.removeData(Zone.DATA);
            if (z.name().equals("possession")) m.ejectPassengers();
            if (z.name().equals("mind_control")) m.setTarget(null);
            return;
        }
        switch(z.name()) {
            case "mind_control" -> {
                if (m.tickCount%10!=0) return;
                var target=w.getEntitiesOfClass(Mob.class,m.getBoundingBox().inflate(14),
                    t->!t.hasData(Zone.DATA) && Summons.enemy(p,m,t) && m.hasLineOfSight(t)).stream()
                    .min(Comparator.comparingDouble(t->m.distanceToSqr(t))).orElse(null);
                m.setTarget(target);
                if (target==null && m.distanceToSqr(p)>16) m.getNavigation().moveTo(p,1);
            }
            case "possession" -> {
                m.getNavigation().stop();
                var input=p.getLastClientInput();
                var dir=p.getLookAngle().multiply(1,0,1).normalize();
                double speed=input.forward() ? .28 : input.backward() ? -.18 : 0;
                m.setYRot(p.getYRot());
                m.setDeltaMovement(dir.x*speed,input.jump() && m.onGround() ? .45:m.getDeltaMovement().y,dir.z*speed);
                if (m.tickCount%20==0) for (var target:w.getEntitiesOfClass(Mob.class,m.getBoundingBox().inflate(1.4),
                    t->t!=m && Summons.enemy(p,m,t))) { m.doHurtTarget(w,target); break; }
            }
            default -> {
                if (!m.hasEffect(Wizardry.PARALYSIS)) { m.removeData(Zone.DATA); return; }
                boolean floating=z.name().equals("bubble") || z.name().equals("entrapment");
                if (floating) m.setDeltaMovement(0,m.getY()<z.direction().y+2 ? .11:.01,0);
                if (z.name().equals("entrapment") || z.name().equals("slime")) {
                    var s=Magic.lookup(p,z.name());
                    int interval=z.name().equals("slime") || s==null ? 20 : Math.max(1,(int)s.param("damage_interval"));
                    if (m.tickCount%interval==0) m.hurtServer(w,w.damageSources().indirectMagic(p,p),z.power());
                }
                if (m.tickCount%5==0) w.sendParticles(floating ? ParticleTypes.BUBBLE_POP :
                    z.name().equals("slime") ? ParticleTypes.ITEM_SLIME:ParticleTypes.SNOWFLAKE,
                    m.getX(),m.getY()+1,m.getZ(),8,.4,.6,.4,.01);
            }
        }
    }
}
