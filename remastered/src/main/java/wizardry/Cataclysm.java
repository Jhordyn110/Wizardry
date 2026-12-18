package wizardry;

import java.util.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.minecraft.world.entity.projectile.hurtingprojectile.*;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

final class Cataclysm {
    static void install() {
        NeoForge.EVENT_BUS.addListener((EntityTickEvent.Post e)->{
            if (e.getEntity() instanceof Projectile q && q.level() instanceof ServerLevel w && q.hasData(Zone.DATA)) {
                var z=q.getData(Zone.DATA);
                if (w.getGameTime()-z.start()>200 || !(w.getEntity(z.owner()) instanceof ServerPlayer owner)
                    || !owner.isAlive() || z.name().equals("greater_fireball") && q.distanceToSqr(z.direction())>400) q.discard();
            }
        });
        NeoForge.EVENT_BUS.addListener((ProjectileImpactEvent e)->{
            var q=e.getProjectile();
            if (!(q.level() instanceof ServerLevel world) || !q.hasData(Zone.DATA)) return;
            var z=q.getData(Zone.DATA);
            if (!(world.getEntity(z.owner()) instanceof ServerPlayer p)) { e.setCanceled(true); q.discard(); return; }
            if (e.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity l && !Burst.canHit(p,l)) {
                e.setCanceled(true);
                q.discard();
                return;
            }
            if (!(q instanceof LargeFireball || q instanceof WitherSkull)) return;
            e.setCanceled(true);
            q.discard();
            var s=WandUpgrade.resolve(q,p,z.name());
            if (s==null) return;
            var point=e.getRayTraceResult().getLocation();
            boolean skull=q instanceof WitherSkull;
            double r=skull ? 2:Math.clamp(2*s.param(z.name().equals("meteor") ? "blast_strength":"explosion_power"),1,10);
            for (var t:world.getEntitiesOfClass(LivingEntity.class,new AABB(point,point).inflate(r),l->Burst.canHit(p,l))) {
                double d=t.getBoundingBox().getCenter().distanceTo(point);
                if (d>r) continue;
                float damage=skull ? 8 : s.damage()>0 ? s.damage() : (float)(6*(r-d));
                t.hurtServer(world,world.damageSources().indirectMagic(q,p),damage*z.power());
                if (skull) t.addEffect(new MobEffectInstance(MobEffects.WITHER,200,1));
                else t.igniteForSeconds(4);
            }
            world.sendParticles(ParticleTypes.EXPLOSION,point.x,point.y,point.z,6,.4,.4,.4,0);
        });
    }

    static boolean cast(ServerPlayer p,Spell s,float power,String name) {
        var w=p.level();
        var from=p.getEyePosition();
        var dir=p.getLookAngle();
        var hit=Magic.clip(p,from,from.add(dir.scale(s.range())));
        if (hit==null) return false;
        var target=Lightning.firstTarget(p,from,hit.getLocation());
        var at=p.position();
        switch(name) {
            case "dragon_fireball","greater_fireball","wither_skull","meteor","shulker_bullet" -> {
                Projectile q;
                if (name.equals("shulker_bullet")) {
                    if (target==null) return false;
                    q=new ShulkerBullet(w,p,target.getEntity(),p.getDirection().getAxis());
                } else {
                    var start=from.add(dir.scale(.7));
                    if (name.equals("meteor") && hit.getType()==HitResult.Type.BLOCK) {
                        start=hit.getLocation().add(0,Math.min(50,w.getMaxY()-hit.getLocation().y),0);
                        dir=new Vec3(0,-1,0);
                    }
                    if (!w.hasChunkAt(BlockPos.containing(start))) return false;
                    var fire=switch(name) {
                        case "dragon_fireball" -> new DragonFireball(w,p,dir);
                        case "wither_skull" -> new WitherSkull(w,p,dir);
                        default -> new LargeFireball(w,p,dir,0);
                    };
                    if (s.param("acceleration")>0) fire.accelerationPower=Math.min(s.param("acceleration"),1);
                    fire.setPos(start);
                    q=fire;
                }
                WandUpgrade.capture(q,p);
                q.setData(Zone.DATA,new Zone(p.getUUID(),name,w.getGameTime(),power,from));
                return w.addFreshEntity(q);
            }
            case "disintegration" -> {
                if (target==null) return false;
                var t=(LivingEntity)target.getEntity();
                t.igniteForSeconds(s.burn());
                t.hurtServer(w,w.damageSources().indirectMagic(p,p),s.damage()*power);
                if (!t.isAlive()) {
                    w.sendParticles(ParticleTypes.LAVA,t.getX(),t.getY()+1,t.getZ(),Math.min(48,(int)s.param("ember_count")),.4,.6,.4,.2);
                    for (var other:w.getEntitiesOfClass(LivingEntity.class,t.getBoundingBox().inflate(2),l->Burst.canHit(p,l)))
                        other.igniteForSeconds(s.burn());
                }
                return true;
            }
            case "ice_spikes" -> {
                if (target==null && hit.getType()!=HitResult.Type.BLOCK) return false;
                at=target==null ? hit.getLocation():target.getEntity().position();
            }
        }
        double r=Math.clamp(s.param("effect_radius"),1,12);
        if (name.equals("ice_age")) Control.freeze(p,p.blockPosition().below(),(int)r,(int)s.param("freeze_duration"));
        for (var t:w.getEntitiesOfClass(LivingEntity.class,new AABB(at,at).inflate(r),l->Burst.canHit(p,l))) {
            if (t.distanceToSqr(at)>r*r) continue;
            switch(name) {
                case "firestorm" -> t.igniteForSeconds(s.burn());
                case "earthquake" -> {
                    t.hurtServer(w,w.damageSources().indirectMagic(p,p),10*power);
                    t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,400,1));
                    t.push(0,.8,0);
                    t.needsSync=true;
                }
                case "ice_age","ice_spikes" -> {
                    if (Burst.frostImmune(t)) continue;
                    if (s.damage()>0) t.hurtServer(w,w.damageSources().indirectMagic(p,p),s.damage()*power);
                    t.addEffect(new MobEffectInstance(Wizardry.CHILL,s.duration(),s.special().strength()));
                    t.setTicksFrozen(t.getTicksRequiredToFreeze());
                }
            }
        }
        w.sendParticles(name.equals("firestorm") ? ParticleTypes.FLAME : name.equals("earthquake") ? ParticleTypes.CLOUD : ParticleTypes.SNOWFLAKE,
            at.x,at.y+.5,at.z,64,r*.45,.5,r*.45,.08);
        return true;
    }
}
