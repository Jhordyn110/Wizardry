package wizardry;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

final class Phoenix extends PathfinderMob {
    private int cooldown=60;
    private int channel;
    Phoenix(EntityType<? extends Phoenix> type,Level level) {
        super(type,level);
        setNoGravity(true);
    }

    @Override public boolean causeFallDamage(double distance,float scale,DamageSource source) { return false; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.BLAZE_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.BLAZE_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.BLAZE_DEATH; }

    @Override public void aiStep() {
        super.aiStep();
        if (level().isClientSide()) {
            for (int i=0;i<2;i++) level().addParticle(ParticleTypes.FLAME,getRandomX(.5),
                getY(.5+random.nextDouble()*.5),getRandomZ(.5),0,-.1,0);
        } else if (tickCount%22==0) playSound(SoundEvents.ENDER_DRAGON_FLAP,1,1);
    }

    private void hover(LivingEntity focus,double stop) {
        int height=1;
        while (height<=4 && level().isEmptyBlock(blockPosition().below(height))) height++;
        double rise=height<3 ? .1 : height>4 ? -.1 : 0;
        var toward=focus.position().subtract(position()).multiply(1,0,1);
        var horizontal=toward.lengthSqr()>stop*stop ? toward.normalize().scale(.15) : Vec3.ZERO;
        setDeltaMovement(horizontal.x,rise,horizontal.z);
    }

    @Override protected void customServerAiStep(ServerLevel world) {
        super.customServerAiStep(world);
        if (!hasData(Summons.DATA)) { hover(this,0); return; }
        if (!(world.getEntity(getData(Summons.DATA).owner()) instanceof ServerPlayer owner)) {
            discard();
            return;
        }
        var target=getTarget();
        if (target!=null && !Summons.enemy(owner,this,target)) {
            setTarget(null);
            target=null;
            channel=0;
            cooldown=60;
        }
        if (target==null && (tickCount+getId())%10==0) {
            double nearest=225;
            for (var t:world.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(15),
                l->Summons.enemy(owner,this,l))) {
                double distance=distanceToSqr(t);
                if (distance<nearest && hasLineOfSight(t)) { target=t; nearest=distance; }
            }
            setTarget(target);
        }
        if (target==null) { hover(owner,5); return; }
        getLookControl().setLookAt(target,30,30);
        var spell=Magic.lookup(owner,"flame_ray");
        if (spell==null) return;
        hover(target,Math.min(6,spell.range()*.7));
        if (cooldown>0) { cooldown--; return; }
        if (channel==0) channel=140;
        if (--channel==0) cooldown=60+spell.cooldown();
        if (channel%2!=0 || !hasLineOfSight(target)) return;
        var start=getEyePosition();
        var delta=target.getBoundingBox().getCenter().subtract(start);
        if (delta.lengthSqr()>spell.range()*spell.range()) return;
        int steps=Math.clamp((int)(delta.length()*2),1,20);
        for (int i=0;i<steps;i++) {
            var pt=start.add(delta.scale((double)i/steps));
            world.sendParticles(ParticleTypes.FLAME,pt.x,pt.y,pt.z,1,.04,.04,.04,.005);
        }
        if (channel%10==0 && !target.fireImmune()) {
            float strength=(float)getAttributeValue(Attributes.ATTACK_DAMAGE)/6;
            target.hurtServer(world,world.damageSources().indirectMagic(this,owner),spell.damage()*strength);
            target.igniteForSeconds(spell.burn());
        }
    }
}
