package wizardry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

final class MageRay {
    static final int DURATION=50;
    final String id;
    final LivingEntity target;
    final Spell spell;
    private int elapsed;

    MageRay(String id,LivingEntity target,Spell spell) {
        this.id=id;
        this.target=target;
        this.spell=spell;
    }

    static boolean clear(ServerLevel world,LivingEntity mage,LivingEntity target) {
        var from=mage.getEyePosition();
        var to=target.getBoundingBox().getCenter();
        if (!world.hasChunksAt(BlockPos.containing(from),BlockPos.containing(to))) return false;
        var wall=world.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mage));
        if (wall.getType()!=HitResult.Type.MISS) return false;
        var hit=ProjectileUtil.getEntityHitResult(world,mage,from,to,new AABB(from,to).inflate(1),
            e->e instanceof LivingEntity && e.isPickable() && !e.isSpectator(),.1f);
        return hit!=null && hit.getEntity()==target;
    }

    static boolean direct(ServerLevel world,Mage mage,LivingEntity target,String name,Spell spell) {
        if (!clear(world,mage,target)) return false;
        if (name.equals("arc")) {
            Lightning.sparks(mage,mage.getEyePosition(),target.getBoundingBox().getCenter());
            target.hurtServer(world,world.damageSources().indirectMagic(mage,mage),spell.damage());
        } else if (name.equals("chain_lightning")) {
            spell.chain().orElseThrow().chain(mage,target,spell,1,false);
        } else if (name.equals("paralysis")) {
            target.hurtServer(world,world.damageSources().indirectMagic(mage,mage),spell.damage());
            if (target.isAlive()) Paralysis.apply(target,spell);
        } else if (!Battle.apply(mage,target,spell,1,name)) return false;
        world.sendParticles(ParticleTypes.ENCHANTED_HIT,target.getX(),target.getY()+1,target.getZ(),12,.3,.5,.3,.1);
        return true;
    }

    boolean pulse(ServerLevel world,Mage mage) {
        if (mage.getTarget()!=target || !mage.hostileTo(target) || !MageSpells.usable(mage,target,id)
            || !Wand.bindings(mage.getMainHandItem()).contains(id)) return false;
        if (elapsed%2==0) {
            if (!clear(world,mage,target) || !mage.spend(spell.channelCost(elapsed))) return false;
            if (elapsed==0) mage.playSound(Wizardry.RAY_SOUNDS.get(id+".start").get(),.7f,1);
            if (id.equals("lightning_web")) {
                if (elapsed%10==0) spell.chain().orElseThrow().chain(mage,target,spell,1,true);
                return ++elapsed<DURATION;
            }
            var from=mage.getEyePosition();
            var delta=target.getBoundingBox().getCenter().subtract(from);
            var effect=switch(id) {
                case "flame_ray","fire_breath" -> ParticleTypes.FLAME;
                case "frost_ray" -> ParticleTypes.SNOWFLAKE;
                case "life_drain" -> ParticleTypes.WITCH;
                case "lightning_ray" -> ParticleTypes.ELECTRIC_SPARK;
                default -> ParticleTypes.END_ROD;
            };
            int steps=Math.clamp((int)Math.ceil(delta.length()),1,12);
            for (int i=1;i<=steps;i++) {
                double f=(double)i/steps;
                world.sendParticles(effect,from.x+delta.x*f,from.y+delta.y*f,from.z+delta.z*f,1,.03,.03,.03,0);
            }
            Channel.hit(mage,target,id,spell,1,elapsed);
        }
        return ++elapsed<DURATION;
    }

    void finish(Mage mage) {
        if (elapsed>0) mage.playSound(Wizardry.RAY_SOUNDS.get(id+".end").get(),.7f,1);
    }
}
