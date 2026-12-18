package wizardry;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.*;

// Projectiles belong to the mob. No player identity is fabricated or retained.
final class MageShot {
    private final Spell spell;
    private final Flight flight;
    private final Set<Integer> previous;
    private final Guidance guidance;
    private Vec3 position,velocity;
    private int remaining;

    MageShot(Mob mage,LivingEntity target,Spell spell) {
        this(spell,mage.getEyePosition());
        var delta=target.getBoundingBox().getCenter().subtract(position);
        double speed=flight.speed(spell.range(),mage.getEyeHeight());
        if (flight.gravity()) {
            double ticks=delta.length()/speed;
            delta=delta.add(0,.5*flight.acceleration()*ticks*Math.max(0,ticks-1),0);
        }
        velocity=delta.normalize().scale(speed);
    }
    private MageShot(Spell spell,Vec3 origin) {
        this.spell=spell;
        position=origin;
        flight=spell.projectile().orElseThrow();
        remaining=flight.lifetime();
        previous=flight.maxHits()>1 ? new HashSet<>() : Set.of();
        guidance=flight.disc() || flight.seeking()>0 ? new Guidance(flight.disc()) : null;
    }
    static boolean canHit(LivingEntity caster,LivingEntity victim) {
        if (caster instanceof ServerPlayer player) return Burst.canHit(player,victim);
        return caster instanceof Mage wizard ? wizard.hostileTo(victim)
            : caster instanceof Mob mob && WildMobs.hostile(mob,victim);
    }
    static boolean visible(LivingEntity caster,Vec3 from,LivingEntity victim) {
        var line=Magic.clip(caster,from,victim.getBoundingBox().getCenter());
        return line!=null && line.getType()==HitResult.Type.MISS;
    }
    private void detonate(Mob caster,Vec3 point,LivingEntity direct) {
        var burst=flight.burst().orElseThrow();
        burst.detonate(caster,spell,1,point,direct);
        if (!(caster instanceof Mage mage) || burst.kind()!=Burst.Kind.ICE || burst.shards()==0) return;
        var shard=mage.spell("ice_shard");
        if (shard==null || shard.projectile().isEmpty() || shard.projectile().get().burst().isPresent()) return;
        var rng=mage.getRandom();
        for (int i=0;i<burst.shards() && mage.roomForShot();i++) {
            var child=new MageShot(shard,point);
            child.velocity=new Vec3(rng.nextDouble()-.5,rng.nextDouble()-.5,rng.nextDouble()-.5).scale(1.5);
            mage.launch(child);
        }
    }

    boolean advance(ServerLevel world,Mob mage) {
        if (mage.level()!=world || !mage.isAlive() || mage.isRemoved()) return true;
        var wall=Magic.clip(mage,position,position.add(velocity));
        if (wall==null) return true;
        Vec3 end=wall.getLocation();
        boolean stop=wall.getType()!=HitResult.Type.MISS;
        var bounds=new AABB(position,end).inflate(1);
        while (true) {
            var hit=flight.disc() ? guidance.collision(mage,position,end,bounds,previous)
                : ProjectileUtil.getEntityHitResult(world,mage,position,end,bounds,
                    t->t instanceof LivingEntity && t.isPickable() && !t.isSpectator() && !previous.contains(t.getId()),.15f);
            if (hit==null) break;
            var t=(LivingEntity)hit.getEntity();
            // Friendly bodies intercept even penetrating and explosive spells.
            if (!canHit(mage,t)) return true;
            if (guidance!=null) guidance.impact(mage,hit.getLocation());
            if (flight.burst().isPresent()) {
                detonate(mage,hit.getLocation(),t);
                return true;
            }
            if (spell.element().equals("ice") && Burst.frostImmune(t)) return true;
            if (t.hurtServer(world,world.damageSources().indirectMagic(mage,mage),spell.damage())) {
                if (flight.push()>0) t.push(velocity.x*flight.push(),velocity.y*flight.push(),velocity.z*flight.push());
                if (spell.burn()>0) t.igniteForSeconds(spell.burn());
                flight.impact().ifPresent(effect->t.addEffect(new MobEffectInstance(effect,spell.duration(),flight.strength())));
            }
            if (previous.size()+1>=flight.maxHits()) {
                end=hit.getLocation();
                stop=true;
                break;
            }
            previous.add(t.getId());
        }
        var fx=switch(spell.element()) {
            case "fire" -> ParticleTypes.FLAME;
            case "ice" -> ParticleTypes.SNOWFLAKE;
            case "lightning" -> ParticleTypes.ELECTRIC_SPARK;
            case "necromancy" -> ParticleTypes.WITCH;
            default -> ParticleTypes.END_ROD;
        };
        world.sendParticles(fx,end.x,end.y,end.z,3,.04,.04,.04,.01);
        if (stop) {
            if (flight.burst().isPresent()) detonate(mage,end.subtract(velocity.normalize().scale(.01)),null);
            if (guidance!=null && wall.getType()==HitResult.Type.BLOCK) guidance.impact(mage,end);
            return true;
        }
        position=end;
        if (guidance!=null) {
            guidance.trail(mage,position,flight.lifetime()-remaining);
            velocity=guidance.steer(mage,position,velocity,previous,flight.seeking());
        }
        if (flight.gravity()) velocity=velocity.add(0,-flight.acceleration(),0);
        return --remaining<=0;
    }
}
