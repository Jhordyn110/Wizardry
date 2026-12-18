package wizardry;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class Charge {
    private static final Map<ServerPlayer,Charge> active=new WeakHashMap<>();
    private final ResourceKey<Level> dimension;
    private final float damage, speed, push;
    private int remaining;

    private Charge(ServerPlayer p, Spell spell, float power) {
        dimension=p.level().dimension();
        damage=spell.damage()*power;
        speed=spell.utility().chargeSpeed();
        push=spell.utility().knockback();
        remaining=spell.utility().duration();
    }

    static boolean start(ServerPlayer p, Spell spell, float power) {
        if (p.isPassenger() || active.containsKey(p)) return false;
        active.put(p,new Charge(p,spell,power));
        p.level().sendParticles(ParticleTypes.EXPLOSION,p.getX(),p.getY()+.9,p.getZ(),1,0,0,0,0);
        return true;
    }

    static void install() {
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> {
            if (e.getEntity() instanceof ServerPlayer p) advance(p);
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> active.remove(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> active.remove(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || !active.containsKey(p)) return;
            if (e.getSource().getEntity() instanceof LivingEntity attacker && attacker!=p
                && p.getBoundingBox().inflate(1).intersects(attacker.getBoundingBox())) e.setCanceled(true);
        });
    }

    static void advance(ServerPlayer p) {
        Charge charge=active.get(p);
        if (charge==null) return;
        if (!p.isAlive() || p.isSpectator() || p.isRemoved() || p.isPassenger()
            || p.level().dimension()!=charge.dimension || p.hasEffect(Wizardry.PARALYSIS) || charge.step(p))
            active.remove(p);
    }

    private boolean step(ServerPlayer p) {
        var level=p.level();
        Vec3 look=p.getLookAngle();
        var motion=new Vec3(look.x*speed,p.getDeltaMovement().y,look.z*speed);
        var center=p.getBoundingBox().getCenter();
        var hit=Magic.clip(p,center,center.add(motion.x,0,motion.z));
        if (hit==null || hit.getType()==HitResult.Type.BLOCK) {
            p.setDeltaMovement(0,motion.y,0);
            p.syncVelocity=true;
            return true;
        }
        p.setDeltaMovement(motion);
        p.syncVelocity=true;
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,center.x,center.y,center.z,5,.3,.4,.3,.03);
        var victims=level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(1),
            t -> t.getType()!=EntityTypes.ARMOR_STAND && Burst.canHit(p,t) && p.hasLineOfSight(t));
        for (var target:victims) {
            if (target.hurtServer(level,level.damageSources().indirectMagic(p,p),damage)) {
                target.push(motion.x*push,motion.y*push+.3,motion.z*push);
                target.syncVelocity=true;
            }
        }
        if (victims.isEmpty()) return --remaining<=0;
        level.playSound(null,p.blockPosition(),SoundEvents.GENERIC_HURT,SoundSource.PLAYERS,1,1);
        return true;
    }
}
