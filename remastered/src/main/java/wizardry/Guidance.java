package wizardry;

import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;

/** Per-projectile tracking. Only the entity id is retained between scans. */
final class Guidance {
    private static final int LOOK_AHEAD=15;
    private int targetId=-1;
    private int nextScan;
    final boolean disc;

    Guidance(boolean disc) { this.disc=disc; }

    private boolean eligible(LivingEntity owner, LivingEntity e, Set<Integer> previous,
                             Vec3 origin, Vec3 velocity, int margin) {
        if (!e.isPickable() || e.getType()==EntityTypes.ARMOR_STAND || previous.contains(e.getId())
                || !MageShot.canHit(owner,e)) return false;
        Vec3 offset=e.getBoundingBox().getCenter().subtract(origin);
        double forward=offset.dot(velocity);
        if (forward<=0 || forward>velocity.lengthSqr()*LOOK_AHEAD) return false;
        return e.getBoundingBox().inflate(margin).contains(origin)
            || e.getBoundingBox().inflate(margin).clip(origin,origin.add(velocity.scale(LOOK_AHEAD))).isPresent();
    }

    Vec3 steer(LivingEntity owner, Vec3 pos, Vec3 velocity, Set<Integer> previous, int margin) {
        if (!disc) velocity=velocity.scale(.99);
        if (margin==0 || velocity.lengthSqr()<1e-8) return velocity;
        var level=owner.level();
        LivingEntity target=null;
        if (targetId!=-1 && level.getEntity(targetId) instanceof LivingEntity e
                && eligible(owner,e,previous,pos,velocity,margin)) target=e;
        if (target==null && --nextScan<=0) {
            nextScan=3;
            Vec3 end=pos.add(velocity.scale(Math.min(LOOK_AHEAD,48/velocity.length())));
            var wall=Magic.clip(owner,pos,end);
            if (wall==null) return velocity;
            var box=new AABB(pos,wall.getLocation()).inflate(margin);
            double best=Double.POSITIVE_INFINITY;
            for (var e:level.getEntitiesOfClass(LivingEntity.class,box)) {
                double distance=e.distanceToSqr(pos);
                if (distance>=best || !eligible(owner,e,previous,pos,velocity,margin)) continue;
                var line=Magic.clip(owner,pos,e.getBoundingBox().getCenter());
                if (line!=null && line.getType()==HitResult.Type.MISS) {
                    target=e;
                    best=distance;
                }
            }
        } else if (target!=null) {
            var line=Magic.clip(owner,pos,target.getBoundingBox().getCenter());
            if (line==null || line.getType()!=HitResult.Type.MISS) target=null;
        }
        targetId=target==null ? -1 : target.getId();
        if (target==null) return velocity;
        Vec3 desired=target.getBoundingBox().getCenter().subtract(pos).normalize().scale(velocity.length());
        return velocity.lerp(desired,2.0/LOOK_AHEAD);
    }

    // Sweep a two-block-wide, half-block-high disk up to the first wall.
    EntityHitResult collision(LivingEntity p, Vec3 start, Vec3 end, AABB bounds, Set<Integer> previous) {
        EntityHitResult result=null;
        double nearest=Double.POSITIVE_INFINITY;
        for (var target:p.level().getEntitiesOfClass(LivingEntity.class,bounds)) {
            if (!target.isPickable() || target.getType()==EntityTypes.ARMOR_STAND
                || previous.contains(target.getId()) || (p instanceof ServerPlayer player ? !Burst.canHit(player,target) : target==p || target.isSpectator())) continue;
            var box=target.getBoundingBox().inflate(1,.25,1);
            Vec3 point=box.contains(start) ? start : box.clip(start,end).orElse(null);
            if (point==null || start.distanceToSqr(point)>=nearest) continue;
            var line=Magic.clip(p,start,target.getBoundingBox().getCenter());
            if (line==null || line.getType()!=HitResult.Type.MISS) continue;
            nearest=start.distanceToSqr(point);
            result=new EntityHitResult(target,point);
        }
        return result;
    }

    void impact(LivingEntity owner,Vec3 pos) {
        if (!(owner.level() instanceof ServerLevel level)) return;
        level.playSound(null,pos.x,pos.y,pos.z,(disc?Wizardry.DISC_HIT:Wizardry.SPARK_HIT).get(),
            SoundSource.PLAYERS,1,1.2f/(.9f+owner.getRandom().nextFloat()*.2f));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,pos.x,pos.y,pos.z,8,.25,.25,.25,.07);
    }

    void trail(LivingEntity owner,Vec3 pos,int age) {
        if (!disc || !(owner.level() instanceof ServerLevel level)) return;
        // Two rotating pairs on a horizontal disk, radius one block.
        for (int i=0;i<4;i++) {
            double angle=Math.toRadians(age*8)+i*Math.PI/2;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,pos.x+Math.cos(angle),pos.y,
                pos.z+Math.sin(angle),2,.04,.02,.04,0);
        }
    }
}
