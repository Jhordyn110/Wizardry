package wizardry;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;

/** Server-side construct using the vanilla item display protocol for its model. */
final class Hammer extends Display.ItemDisplay {
    private final ServerPlayer owner;
    private final Spell spell;
    private final float power;
    private final Set<Integer> struck=new HashSet<>();
    private double speed=-2;
    private boolean landed;
    private int nextPulse;

    private Hammer(ServerPlayer owner,Spell spell,float power,Vec3 location) {
        super(EntityTypes.ITEM_DISPLAY,owner.level());
        this.owner=owner;
        this.spell=spell;
        this.power=power;
        var model=new ItemStack(Items.STICK);
        model.set(DataComponents.ITEM_MODEL,Magic.id("lightning_hammer"));
        getSlot(0).set(model);
        setPos(location.add(0,50.5,0));
    }

    static boolean cast(ServerPlayer p,Spell spell,float power) {
        var start=p.getEyePosition();
        var hit=Magic.clip(p,start,start.add(p.getLookAngle().scale(spell.range())));
        var level=p.level();
        if (hit==null || hit.getType()!=HitResult.Type.BLOCK || hit.getDirection()!=Direction.UP
            || !level.dimensionType().hasSkyLight()) return false;
        var pos=hit.getBlockPos();
        if (!level.isInWorldBounds(pos.above(52)) || !level.getWorldBorder().isWithinBounds(pos)
            || level.getChunk(pos).getSkyLightSources().getLowestSourceY(pos.getX()&15,pos.getZ()&15)>pos.getY()+1)
            return false;
        return level.addFreshEntity(new Hammer(p,spell,power,hit.getLocation()));
    }

    @Override public boolean shouldBeSaved() { return false; }

    @Override public void tick() {
        super.tick();
        var level=owner.level();
        if (owner.isRemoved() || !owner.isAlive() || level!=level() || !level.hasChunkAt(blockPosition())) {
            discard();
            return;
        }
        if (tickCount>=spell.duration()) {
            playSound(SoundEvents.GENERIC_EXPLODE.value(),1,1);
            level.sendParticles(ParticleTypes.EXPLOSION,getX(),getY(),getZ(),1,0,0,0,0);
            discard();
            return;
        }
        if (tickCount%3==0)
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,getX(),getY()+.5,getZ(),2,.25,.5,.25,.01);
        if (!landed) fallStep(level);
        else if (tickCount>=nextPulse) {
            nextPulse=tickCount+spell.utility().interval();
            pulse(level);
        }
    }

    private void fallStep(ServerLevel level) {
        var feet=position().add(0,-.5,0);
        speed-=.04;
        var hit=Magic.clip(owner,feet,feet.add(0,speed,0));
        if (hit==null) { discard(); return; }
        Vec3 end=hit.getLocation();
        var swept=new AABB(end.x-.5,end.y,end.z-.5,end.x+.5,feet.y+1.9,end.z+.5);
        for (var target:level.getEntitiesOfClass(LivingEntity.class,swept,
                e -> e.getType()!=EntityTypes.ARMOR_STAND && Burst.canHit(owner,e))) {
            if (struck.add(target.getId()))
                target.hurtServer(level,level.damageSources().indirectMagic(this,owner),spell.damage()*power);
        }
        setPos(end.add(0,.5,0));
        speed*=.98;
        if (hit.getType()==HitResult.Type.BLOCK) {
            landed=true;
            nextPulse=tickCount+spell.utility().interval();
            Lightning.visualBolt(owner,end);
            playSound(SoundEvents.ANVIL_LAND,1,.6f);
            level.sendParticles(ParticleTypes.CLOUD,end.x,end.y+.1,end.z,24,.5,.05,.5,.12);
        }
    }

    private void pulse(ServerLevel level) {
        var settings=spell.utility();
        Vec3 center=position().add(0,.5,0);
        for (var target:Lightning.nearby(owner,center,settings.radius(),settings.targets(),Set.of())) {
            var velocity=target.getDeltaMovement();
            var source=level.damageSources().indirectMagic(this,owner);
            if (!target.hurtServer(level,source,settings.splash()*power))
                continue;
            target.setDeltaMovement(velocity);
            target.knockback(.4,getX()-target.getX(),getZ()-target.getZ(),source,settings.splash()*power,true);
            Lightning.sparks(owner,center.add(0,.8,0),target.getBoundingBox().getCenter());
            target.playSound(Wizardry.HAMMER_HIT.get(),1,1.5f+target.getRandom().nextFloat()*.4f);
        }
    }
}
