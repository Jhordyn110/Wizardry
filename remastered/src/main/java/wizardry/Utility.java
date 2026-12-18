package wizardry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

record Utility(int hunger, float saturation, float horizontal, float vertical, float evade, int radius, float repulsion,
               float chargeSpeed, int duration, float knockback, int critical, float playerDuration,
               int interval, int targets, int splash, int secondaryRange) {
    static final Utility EMPTY=new Utility(0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0);
    static final Codec<Utility> CODEC=RecordCodecBuilder.create(i -> i.group(
        Codec.intRange(0,20).optionalFieldOf("hunger_points",0).forGetter(Utility::hunger),
        Codec.floatRange(0,1).optionalFieldOf("saturation_modifier",0f).forGetter(Utility::saturation),
        Codec.floatRange(0,2).optionalFieldOf("horizontal_speed",0f).forGetter(Utility::horizontal),
        Codec.floatRange(0,2).optionalFieldOf("vertical_speed",0f).forGetter(Utility::vertical),
        Codec.floatRange(0,2).optionalFieldOf("evade_velocity",0f).forGetter(Utility::evade),
        Codec.intRange(0,16).optionalFieldOf("effect_radius",0).forGetter(Utility::radius),
        Codec.floatRange(0,3).optionalFieldOf("repulsion_velocity",0f).forGetter(Utility::repulsion),
        Codec.floatRange(0,3).optionalFieldOf("charge_speed",0f).forGetter(Utility::chargeSpeed),
        Codec.intRange(0,60).optionalFieldOf("duration",0).forGetter(Utility::duration),
        Codec.floatRange(0,2).optionalFieldOf("knockback_strength",0f).forGetter(Utility::knockback),
        Codec.intRange(0,100).optionalFieldOf("critical_health",0).forGetter(Utility::critical),
        Codec.floatRange(0,1).optionalFieldOf("player_effect_duration_multiplier",1f).forGetter(Utility::playerDuration),
        Codec.intRange(0,1200).optionalFieldOf("attack_interval",0).forGetter(Utility::interval),
        Codec.intRange(0,32).optionalFieldOf("secondary_max_targets",0).forGetter(Utility::targets),
        Codec.intRange(0,100).optionalFieldOf("splash_damage",0).forGetter(Utility::splash),
        Codec.intRange(0,16).optionalFieldOf("secondary_range",0).forGetter(Utility::secondaryRange)
    ).apply(i,Utility::new));

    boolean eat(ServerPlayer player,float potency) {
        var food=player.getFoodData();
        if (!food.needsFood() || hunger==0) return false;
        food.eat((int)(hunger*potency),saturation);
        return true;
    }

    boolean move(ServerPlayer player,float potency,boolean dodge) {
        if (!player.onGround()) return false;
        Vec3 motion=player.getDeltaMovement();
        if (dodge) {
            var input=player.getLastClientInput();
            boolean left=input.left()==input.right() ? player.getRandom().nextBoolean() : input.left();
            double yaw=Math.toRadians(player.getYRot());
            double speed=(left ? evade : -evade)*potency;
            player.setDeltaMovement(motion.add(Math.cos(yaw)*speed,.25,Math.sin(yaw)*speed));
        } else {
            var look=player.getLookAngle();
            player.setDeltaMovement(motion.x+look.x*horizontal,vertical*potency,motion.z+look.z*horizontal);
        }
        player.needsSync=true;
        player.level().sendParticles(ParticleTypes.CLOUD,player.getX(),player.getY(),player.getZ(),10,.3,.05,.3,.01);
        return true;
    }

    static boolean heal(ServerPlayer p,LivingEntity target,float amount) {
        if (!target.isAlive() || target.getHealth()>=target.getMaxHealth() || amount<=0) return false;
        target.heal(amount);
        p.level().sendParticles(ParticleTypes.HEART,target.getX(),target.getEyeY(),target.getZ(),5,.4,.3,.4,.01);
        return true;
    }

    static boolean ally(ServerPlayer p,int range,float amount) {
        var start=p.getEyePosition();
        var wall=Magic.clip(p,start,start.add(p.getLookAngle().scale(range)));
        if (wall==null) return false;
        var end=wall.getLocation();
        var hit=ProjectileUtil.getEntityHitResult(p.level(),p,start,end,new AABB(start,end).inflate(1),
            e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && e.isPickable(),.15f);
        if (hit==null) return false;
        // The legacy spell succeeds on contact even if the target is already healthy.
        heal(p,(LivingEntity)hit.getEntity(),amount);
        return true;
    }

    boolean group(ServerPlayer p,float amount) {
        boolean healed=heal(p,p,amount);
        for (var entity : p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius),
            t -> t!=p && !t.isSpectator() && p.isAlliedTo(t) && t.distanceToSqr(p)<=radius*radius)) {
            healed |= heal(p,entity,amount);
        }
        return healed;
    }
}
