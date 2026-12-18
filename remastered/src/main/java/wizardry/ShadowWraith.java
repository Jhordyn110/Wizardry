package wizardry;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;

final class ShadowWraith extends PathfinderMob {
    private final Summons.Combat combat=new Summons.Combat();

    ShadowWraith(EntityType<? extends ShadowWraith> type,Level level) {
        super(type,level);
    }

    @Override public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(MobEffects.WITHER) && super.canBeAffected(effect);
    }

    @Override protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        combat.tick(this,level);
    }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.BLAZE_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.BLAZE_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.BLAZE_DEATH; }
    @Override public boolean causeFallDamage(double distance,float scale,DamageSource source) { return false; }

    @Override public void tick() {
        if (level() instanceof ServerLevel world && hasData(Summons.DATA) && world.getGameTime()>=getData(Summons.DATA).expires()) {
            discard();
            return;
        }
        super.tick();
    }
    @Override public void aiStep() {
        super.aiStep();
        if (!onGround() && getDeltaMovement().y<0) setDeltaMovement(getDeltaMovement().multiply(1,.6,1));
        if (level().isClientSide()) {
            for (int i=0;i<2;i++) {
                level().addParticle(ParticleTypes.PORTAL,getRandomX(.5),getRandomY(),getRandomZ(.5),0,0,0);
                level().addParticle(ParticleTypes.LARGE_SMOKE,getRandomX(.5),getRandomY(),getRandomZ(.5),0,0,0);
                level().addParticle(ParticleTypes.WITCH,getRandomX(.5),getRandomY(),getRandomZ(.5),0,.05,0);
            }
        } else if (random.nextInt(24)==0) playSound(SoundEvents.PORTAL_AMBIENT,1,.3f+random.nextFloat()*.7f);
    }
}
