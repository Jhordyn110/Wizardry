package wizardry;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.level.Level;

final class MagicSlime extends Slime {
    MagicSlime(EntityType<? extends MagicSlime> type,Level level) {
        super(type,level);
        setSize(2,true);
        setPersistenceRequired();
    }
    @Override protected void registerGoals() { /* Always rides its victim. */ }
    @Override protected int getSplitCount() { return 0; }
    @Override protected boolean canDealDamage() { return false; }
    @Override public boolean hurtServer(ServerLevel world,DamageSource source,float amount) {
        return !source.is(DamageTypes.IN_WALL) && super.hurtServer(world,source,amount);
    }

    static boolean attach(ServerPlayer caster,LivingEntity target,int duration) {
        if (duration<=0 || target instanceof Slime || target.isVehicle() || !Burst.canHit(caster,target)) return false;
        var world=caster.level();
        if (Summons.available(caster)<=0) return false;
        var slime=new MagicSlime(Minions.MAGIC_SLIME.get(),world);
        slime.setPos(target.position());
        slime.setData(Summons.DATA,new Summons.Bond(caster.getUUID(),world.getGameTime()+duration));
        if (!slime.startRiding(target,true,true)) return false;
        if (world.addFreshEntity(slime)) return true;
        slime.stopRiding();
        return false;
    }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel world) || isRemoved()) return;
        var bond=hasData(Summons.DATA) ? getData(Summons.DATA) : null;
        if (bond==null || !isAlive() || world.getGameTime()>=bond.expires()
            || !(world.getEntity(bond.owner()) instanceof ServerPlayer owner) || !owner.isAlive()
            || !(getVehicle() instanceof LivingEntity victim) || !Burst.canHit(owner,victim)) {
            world.sendParticles(ParticleTypes.ITEM_SLIME,getX(),getY(),getZ(),30,.35,.35,.35,.15);
            playSound(SoundEvents.SLIME_SQUISH,1,.6f);
            discard();
            return;
        }
        if (tickCount%16==1) {
            victim.hurtServer(world,world.damageSources().indirectMagic(this,owner),1);
            if (victim.isAlive() && getVehicle()==victim)
                victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,20,2));
            playSound(SoundEvents.SLIME_ATTACK,1,1);
        }
    }
}
