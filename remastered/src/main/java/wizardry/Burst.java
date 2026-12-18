package wizardry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

record Burst(Kind kind, int radius, int splash, int limit, int duration, int strength, int shards) {
    enum Kind { FIRE, SPARK, POISON, ICE, SMOKE, FORCE }
    static final Codec<Burst> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.STRING.xmap(s -> Kind.valueOf(s.toUpperCase(Locale.ROOT)), k -> k.name().toLowerCase(Locale.ROOT))
            .fieldOf("kind").forGetter(Burst::kind),
        Codec.intRange(1,12).fieldOf("radius").forGetter(Burst::radius),
        Codec.intRange(0,100).optionalFieldOf("damage",0).forGetter(Burst::splash),
        Codec.intRange(1,64).optionalFieldOf("max_targets",64).forGetter(Burst::limit),
        Codec.intRange(0,12000).optionalFieldOf("duration",0).forGetter(Burst::duration),
        Codec.intRange(0,4).optionalFieldOf("strength",0).forGetter(Burst::strength),
        Codec.intRange(0,16).optionalFieldOf("shards",0).forGetter(Burst::shards)
    ).apply(i,Burst::new));

    static boolean canHit(ServerPlayer caster, LivingEntity target) {
        return target != caster && !Summons.friendly(caster,target) && target.isAlive() && !target.isSpectator() && !caster.isAlliedTo(target)
            && (!(target instanceof Player player) || (!player.isCreative() && caster.canHarmPlayer(player)));
    }

    static boolean frostImmune(LivingEntity target) {
        return target instanceof IceGiant || target.getType()==Summons.ICE.get() || target.getType()==EntityTypes.SNOW_GOLEM || target.getType()==EntityTypes.POLAR_BEAR;
    }

    boolean immune(LivingEntity target) {
        return switch (kind) {
            case FIRE -> target.fireImmune() || target.hasEffect(MobEffects.FIRE_RESISTANCE);
            case POISON -> target.is(EntityTypeTags.UNDEAD) || target.getType()==EntityTypes.SPIDER
                || target.getType()==EntityTypes.CAVE_SPIDER;
            case ICE -> frostImmune(target);
            default -> false;
        };
    }

    void detonate(LivingEntity caster, Spell spell, float potency, Vec3 center, LivingEntity direct) {
        if (!(caster.level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        if (direct!=null && !immune(direct)) apply(caster,spell,potency,center,direct,true);
        var targets = level.getEntitiesOfClass(LivingEntity.class,new AABB(center,center).inflate(radius),
            t -> t!=direct && MageShot.canHit(caster,t) && t.distanceToSqr(center)<=radius*radius && !immune(t)
                && (caster instanceof ServerPlayer || MageShot.visible(caster,center,t)));
        if (targets.size()>limit) targets.sort(Comparator.comparingDouble(t -> t.distanceToSqr(center)));
        for (int n=0; n<Math.min(targets.size(),limit); n++) {
            var target=targets.get(n);
            apply(caster,spell,potency,center,target,false);
            if (kind==Kind.SPARK) {
                for (int i=1; i<7; i++) {
                    Vec3 point=center.lerp(target.getEyePosition(),i/7d);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK,point.x,point.y,point.z,1,.06,.06,.06,0);
                }
            }
        }
        var particle = switch (kind) {
            case FIRE -> ParticleTypes.FLAME;
            case SPARK -> ParticleTypes.ELECTRIC_SPARK;
            case POISON -> ParticleTypes.SNEEZE;
            case ICE -> ParticleTypes.SNOWFLAKE;
            case SMOKE -> ParticleTypes.LARGE_SMOKE;
            case FORCE -> ParticleTypes.CLOUD;
        };
        level.sendParticles(particle,center.x,center.y,center.z,32,radius*.24,.45,radius*.24,.12);
        if (kind==Kind.ICE && shards>0 && caster instanceof ServerPlayer player) Magic.scatter(player,center,potency,shards);
    }

    private void apply(LivingEntity caster, Spell spell, float potency, Vec3 center, LivingEntity target, boolean direct) {
        float damage = potency*(direct ? spell.damage() : splash);
        double vy=target.getDeltaMovement().y;
        if (damage>0 && !target.hurtServer((net.minecraft.server.level.ServerLevel)caster.level(),caster.damageSources().indirectMagic(caster,caster),damage)) return;
        int time=direct ? spell.duration() : duration;
        int amp=direct ? spell.projectile().orElseThrow().strength() : strength;
        switch (kind) {
            case FIRE -> target.igniteForSeconds(spell.burn());
            case SMOKE -> target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,time));
            case POISON -> target.addEffect(new MobEffectInstance(MobEffects.POISON,time,amp));
            case ICE -> target.addEffect(new MobEffectInstance(Wizardry.CHILL,time,amp));
            case FORCE -> {
                Vec3 diff=target.position().subtract(center);
                target.setDeltaMovement(diff.x/8+(diff.x<0?-.5:.5),vy+.4,diff.z/8+(diff.z<0?-.5:.5));
                target.needsSync=true;
            }
            case SPARK -> { /* Damage was applied above. */ }
        }
    }
}
