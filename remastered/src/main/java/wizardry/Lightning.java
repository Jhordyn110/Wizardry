package wizardry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.*;

record Lightning(int secondaryDamage, int tertiaryDamage, int secondaryRange, int tertiaryRange,
                 int secondaryLimit, int tertiaryLimit) {
    static final Codec<Lightning> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.intRange(0,100).fieldOf("secondary_damage").forGetter(Lightning::secondaryDamage),
        Codec.intRange(0,100).fieldOf("tertiary_damage").forGetter(Lightning::tertiaryDamage),
        Codec.intRange(1,12).fieldOf("secondary_range").forGetter(Lightning::secondaryRange),
        Codec.intRange(1,12).fieldOf("tertiary_range").forGetter(Lightning::tertiaryRange),
        Codec.intRange(0,12).fieldOf("secondary_max_targets").forGetter(Lightning::secondaryLimit),
        Codec.intRange(0,4).fieldOf("tertiary_max_targets").forGetter(Lightning::tertiaryLimit)
    ).apply(i,Lightning::new));

    static List<LivingEntity> nearby(LivingEntity p, Vec3 center, int radius, int limit, Set<Integer> used) {
        if (limit==0) return List.of();
        var candidates=p.level().getEntitiesOfClass(LivingEntity.class,new AABB(center,center).inflate(radius),
            e -> e.getType()!=EntityTypes.ARMOR_STAND && !e.isPermanentlyInvulnerable() && !used.contains(e.getId()) && MageShot.canHit(p,e) && e.distanceToSqr(center)<=radius*radius
                && (p instanceof ServerPlayer || MageShot.visible(p,center,e)));
        if (candidates.size()<=limit) return candidates;
        candidates.sort(Comparator.comparingDouble((LivingEntity e) -> e.distanceToSqr(center))
            .thenComparingInt(LivingEntity::getId));
        return candidates.subList(0,limit);
    }

    private static Vec3 middle(LivingEntity e) {
        return e.position().add(0,e.getBbHeight()*.5,0);
    }

    private static void arc(LivingEntity p, Vec3 from, LivingEntity target, float damage, boolean web) {
        if (!(p.level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        var end=middle(target);
        var motion=target.getDeltaMovement();
        target.hurtServer(level,level.damageSources().indirectMagic(p,p),damage);
        if (web) target.setDeltaMovement(motion);
        sparks(p,from,end);
    }

    static void sparks(LivingEntity p, Vec3 from, Vec3 end) {
        var level=(net.minecraft.server.level.ServerLevel)p.level();
        int count=Math.clamp((int)Math.ceil(from.distanceTo(end)*1.5),2,10);
        for (int i=1;i<=count;i++) {
            Vec3 pos=from.lerp(end,(double)i/count);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,pos.x,pos.y,pos.z,2,.06,.06,.06,.01);
        }
    }

    static EntityHitResult firstTarget(ServerPlayer p, Vec3 start, Vec3 end) {
        return ProjectileUtil.getEntityHitResult(p.level(),p,start,end,new AABB(start,end).inflate(1),
            e -> e instanceof LivingEntity t && t.getType()!=EntityTypes.ARMOR_STAND
                && t.isPickable() && Burst.canHit(p,t),.6f);
    }

    static boolean paralyze(ServerPlayer p, Spell spell, float power) {
        var start=p.getEyePosition();
        var wall=Magic.clip(p,start,start.add(p.getLookAngle().scale(spell.range())));
        if (wall==null) return false;
        var end=wall.getLocation();
        var hit=ProjectileUtil.getEntityHitResult(p.level(),p,start,end,new AABB(start,end).inflate(1),
            e -> e instanceof LivingEntity t && t.getType()!=EntityTypes.ARMOR_STAND
                && t.isPickable() && Burst.canHit(p,t),0f);
        if (hit==null) sparks(p,start,end);
        else {
            var target=(LivingEntity)hit.getEntity();
            arc(p,start,target,spell.damage()*power,false);
            if (target.isAlive()) Paralysis.apply(target,spell);
        }
        return true;
    }

    static boolean single(ServerPlayer p, Spell spell, float power) {
        var start=p.getEyePosition();
        var wall=Magic.clip(p,start,start.add(p.getLookAngle().scale(spell.range())));
        if (wall==null) return false;
        var hit=firstTarget(p,start,wall.getLocation());
        if (hit==null) return false;
        var target=(LivingEntity)hit.getEntity();
        arc(p,start,target,spell.damage()*power,false);
        var pos=middle(target);
        p.level().sendParticles(ParticleTypes.ELECTRIC_SPARK,pos.x,pos.y,pos.z,8,.2,.3,.2,.08);
        return true;
    }

    static boolean flash(ServerPlayer p, Spell spell) {
        int radius=spell.utility().radius();
        for (var target : nearby(p,p.position(),radius,64,Set.of())) {
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,spell.duration(),0),p);
        }
        double y=p.getY()+p.getBbHeight()+1;
        var light=ColorParticleOption.create(ParticleTypes.FLASH,.8f,.92f,1f);
        p.level().sendParticles(light,p.getX(),y,p.getZ(),1,0,0,0,0);
        p.level().sendParticles(ParticleTypes.END_ROD,p.getX(),y,p.getZ(),24,.1,.1,.1,radius*.08);
        return true;
    }

    boolean cast(ServerPlayer p, Spell spell, float power, boolean web) {
        Vec3 start=p.getEyePosition();
        var wall=Magic.clip(p,start,start.add(p.getLookAngle().scale(spell.range())));
        if (wall==null) return false;
        Vec3 end=wall.getLocation();
        var hit=firstTarget(p,start,end);
        if (hit==null) {
            if (web) sparks(p,start,start.lerp(end,.8));
            return web;
        }
        var first=(LivingEntity)hit.getEntity();
        chain(p,first,spell,power,web);
        return true;
    }

    void chain(LivingEntity p,LivingEntity first,Spell spell,float power,boolean web) {
        var start=p.getEyePosition();
        var used=new HashSet<Integer>();
        used.add(first.getId());
        Vec3 center=middle(first);
        arc(p,start,first,spell.damage()*power,web);
        branch(p,center,power,web,used);
    }

    void branch(LivingEntity p, Vec3 center,float power,boolean web,Set<Integer> used) {
        var branches=nearby(p,center,secondaryRange,secondaryLimit,used);
        // Reserve every secondary before branching so an earlier branch cannot steal one.
        for (var branch : branches) used.add(branch.getId());
        for (var branch : branches) {
            Vec3 origin=middle(branch);
            arc(p,center,branch,secondaryDamage*power,web);
            for (var target : nearby(p,origin,tertiaryRange,tertiaryLimit,used)) {
                used.add(target.getId());
                arc(p,origin,target,tertiaryDamage*power,web);
            }
        }
    }

    static boolean strike(ServerPlayer p, Spell spell, float power) {
        var level=p.level();
        var start=p.getEyePosition();
        var hit=Magic.clip(p,start,start.add(p.getLookAngle().scale(spell.range())));
        if (hit==null || hit.getType()!=HitResult.Type.BLOCK || !level.dimensionType().hasSkyLight()) return false;
        var pos=hit.getBlockPos();
        var sky=pos.above();
        if (!level.isInWorldBounds(sky) || !level.getWorldBorder().isWithinBounds(pos)) return false;
        // Use the loaded column's sky sources, which reflect roof changes before lighting propagates.
        var sources=level.getChunk(pos).getSkyLightSources();
        if (sources.getLowestSourceY(pos.getX() & 15,pos.getZ() & 15)>sky.getY()) return false;
        var at=Vec3.atBottomCenterOf(sky);
        impact(p,at,spell.damage()*power);
        return true;
    }

    static void impact(ServerPlayer p,Vec3 at,float damage) {
        var level=p.level();
        var bolt=visualBolt(p,at);
        var bounds=new AABB(at.x-3,at.y-3,at.z-3,at.x+3,at.y+9,at.z+3);
        for (var target : level.getEntitiesOfClass(LivingEntity.class,bounds,e -> Burst.canHit(p,e))) {
            var motion=target.getDeltaMovement();
            target.hurtServer(level,level.damageSources().indirectMagic(bolt,p),damage);
            target.setDeltaMovement(motion);
        }
    }

    static LightningBolt visualBolt(ServerPlayer p,Vec3 at) {
        var level=p.level();
        var pos=net.minecraft.core.BlockPos.containing(at);
        var bolt=new LightningBolt(EntityTypes.LIGHTNING_BOLT,level);
        bolt.setPos(at);
        bolt.setCause(p);
        bolt.setVisualOnly(true);
        // Even visual-only lightning ticks can alter copper and rods. Spawn only on tracking clients.
        var packet=new ClientboundAddEntityPacket(bolt.getId(),bolt.getUUID(),at.x,at.y,at.z,
            0,0,bolt.getType(),0,Vec3.ZERO,0);
        for (var viewer : level.players()) {
            if (viewer.distanceToSqr(at)<=128*128 && viewer.getChunkTrackingView().contains(pos.getX()>>4,pos.getZ()>>4))
                viewer.connection.send(packet);
        }
        return bolt;
    }

    static boolean pulse(ServerPlayer p, Spell spell, float power) {
        if (!p.onGround()) return false;
        int radius=spell.utility().radius();
        var center=p.position();
        var level=p.level();
        for (var victim : nearby(p,center,radius,64,Set.of())) {
            Vec3 delta=victim.position().subtract(center);
            victim.hurtServer(level,level.damageSources().indirectMagic(p,p),spell.damage()*power);
            // A target directly above the caster has no horizontal direction.
            Vec3 push=new Vec3(delta.x,0,delta.z).normalize().scale(spell.utility().repulsion());
            victim.setDeltaMovement(push);
            victim.needsSync=true;
        }
        for (int k=0;k<20;k++) {
            double angle=k*Math.PI/10;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,center.x+radius*Math.cos(angle),
                center.y+.12,center.z+radius*Math.sin(angle),2,.08,.08,.08,.03);
        }
        level.playSound(null,p.blockPosition(),Wizardry.PULSE_SPARK.get(),SoundSource.PLAYERS,2,1);
        return true;
    }
}
