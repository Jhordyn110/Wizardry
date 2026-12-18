package wizardry;

import java.util.*;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.*;

final class Summons {
    static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,"ebwizardry");
    static final DeferredHolder<EntityType<?>,EntityType<BlazeMinion>> FIRE=TYPES.register("blaze_minion",id ->
        EntityType.Builder.of(BlazeMinion::new,MobCategory.CREATURE).sized(.6f,1.8f).fireImmune().noLootTable()
            .build(ResourceKey.create(Registries.ENTITY_TYPE,id)));
    static final DeferredHolder<EntityType<?>,EntityType<BlazeMinion>> ICE=TYPES.register("ice_wraith",id ->
        EntityType.Builder.of(BlazeMinion::new,MobCategory.MONSTER).sized(.6f,1.8f).noLootTable()
            .build(ResourceKey.create(Registries.ENTITY_TYPE,id)));
    static final DeferredHolder<EntityType<?>,EntityType<BlazeMinion>> WRAITH=TYPES.register("lightning_wraith",id ->
        EntityType.Builder.of(BlazeMinion::new,MobCategory.MONSTER).sized(.6f,1.8f).noLootTable()
            .build(ResourceKey.create(Registries.ENTITY_TYPE,id)));
    static final DeferredHolder<EntityType<?>,EntityType<Elemental>> ELEMENTAL=TYPES.register("storm_elemental",id ->
        EntityType.Builder.of(Elemental::new,MobCategory.CREATURE).sized(.6f,1.8f).noLootTable()
            .build(ResourceKey.create(Registries.ENTITY_TYPE,id)));

    static final DeferredHolder<EntityType<?>,EntityType<Phoenix>> PHOENIX=TYPES.register("phoenix",id ->
        EntityType.Builder.of(Phoenix::new,MobCategory.CREATURE).sized(.6f,1.8f).fireImmune().noLootTable()
            .build(ResourceKey.create(Registries.ENTITY_TYPE,id)));
    static final DeferredHolder<EntityType<?>,EntityType<IceGiant>> GIANT=TYPES.register("ice_giant",id ->
        EntityType.Builder.of(IceGiant::new,MobCategory.CREATURE).sized(1.4f,2.9f).noLootTable()
            .build(ResourceKey.create(Registries.ENTITY_TYPE,id)));

    static final DeferredHolder<EntityType<?>,EntityType<ShadowWraith>> SHADOW=TYPES.register("shadow_wraith",id ->
        EntityType.Builder.of(ShadowWraith::new,MobCategory.CREATURE).sized(.6f,1.8f).noLootTable()
            .clientTrackingRange(5).updateInterval(10).build(ResourceKey.create(Registries.ENTITY_TYPE,id)));

    record Bond(UUID owner,long expires) {
        static final Codec<Bond> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("owner").forGetter(Bond::owner),
            Codec.LONG.fieldOf("expires").forGetter(Bond::expires)
        ).apply(i,Bond::new));
    }
    static final java.util.function.Supplier<AttachmentType<Bond>> DATA=Study.TYPES.register("bond",
        ()->AttachmentType.builder(()->new Bond(new UUID(0,0),0)).serialize(Bond.CODEC.fieldOf("bond")).build());

    static void install(IEventBus bus) {
        Minions.install(bus);
        Remnant.install(bus);
        Army.install();
        TYPES.register(bus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((LivingChangeTargetEvent event)->{
            if (event.getEntity() instanceof SnowGolem snow && snow.hasData(DATA)
                && snow.level() instanceof ServerLevel level && event.getNewAboutToBeSetTarget()!=null) {
                var target=event.getNewAboutToBeSetTarget();
                var id=snow.getData(DATA).owner();
                if ((target.hasData(DATA) && id.equals(target.getData(DATA).owner()))
                    || (level.getEntity(id) instanceof ServerPlayer owner && !Burst.canHit(owner,target))) event.setCanceled(true);
            }
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
            (net.neoforged.neoforge.event.entity.ProjectileImpactEvent event)->{
                if (!(event.getProjectile() instanceof net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball ball)
                    || !(ball.level() instanceof ServerLevel level)
                    || !(event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit)
                    || !(hit.getEntity() instanceof LivingEntity victim)) return;
                var source=ball.getOwner();
                if (source instanceof SnowGolem snow && snow.hasData(DATA)) {
                    var owner=snow.getData(DATA).owner();
                    if ((victim.hasData(DATA) && owner.equals(victim.getData(DATA).owner()))
                        || (level.getEntity(owner) instanceof ServerPlayer p && !Burst.canHit(p,victim)))
                        event.setCanceled(true);
                } else if (ball.hasData(DATA) && source instanceof ServerPlayer p && !Burst.canHit(p,victim)) {
                    event.setCanceled(true);
                }
            });
        bus.addListener((EntityAttributeCreationEvent e)->{
            e.put(PHOENIX.get(),Mob.createMobAttributes().add(Attributes.MAX_HEALTH,30)
                .add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.FOLLOW_RANGE,30).add(Attributes.ATTACK_DAMAGE,6).build());
            e.put(SHADOW.get(),Mob.createMobAttributes().add(Attributes.MAX_HEALTH,30)
                .add(Attributes.MOVEMENT_SPEED,1).add(Attributes.FOLLOW_RANGE,16).add(Attributes.ATTACK_DAMAGE,6).build());
            e.put(GIANT.get(),IceGiant.createAttributes().build());
            Army.TYPES.put("summon_phoenix",PHOENIX.get());
            Army.TYPES.put("summon_ice_giant",GIANT.get());
            e.put(FIRE.get(),Blaze.createAttributes().build());
            e.put(ICE.get(),Blaze.createAttributes().build());
            e.put(WRAITH.get(),Blaze.createAttributes().build());
            e.put(ELEMENTAL.get(),Mob.createMobAttributes().add(Attributes.MAX_HEALTH,30)
                .add(Attributes.MOVEMENT_SPEED,1).add(Attributes.FOLLOW_RANGE,16).add(Attributes.ATTACK_DAMAGE,6).build());
        });
    }

    static boolean friendly(ServerPlayer p,LivingEntity t) {
        if (!t.hasData(DATA)) return false;
        var id=t.getData(DATA).owner();
        return id.equals(p.getUUID()) || (p.level().getEntity(id) instanceof ServerPlayer owner
            && (p.isAlliedTo(owner) || !p.canHarmPlayer(owner)));
    }

    static int available(ServerPlayer p) {
        return ServerSettings.LIMIT.get()-p.level().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(32),
            m->m.isAlive() && m.hasData(DATA) && m.getData(DATA).owner().equals(p.getUUID())).size();
    }

    static boolean cast(ServerPlayer p,Spell spell,float power,String name) {
        var level=p.level();
        var settings=spell.special();
        int radius=settings.radius();
        int available=available(p);
        boolean snow=name.equals("summon_snow_golem");
        boolean spirit=name.startsWith("summon_spirit_");
        int requested=snow || spirit ? 1 : settings.count();
        if (available<=0) return false;
        requested=Math.min(available,requested);
        int total=0;
        var candidates=new ArrayList<BlockPos>();
        for (int x=-radius;x<=radius;x++) for (int z=-radius;z<=radius;z++)
            if (x*x+z*z<=radius*radius && (x!=0 || z!=0)) candidates.add(p.blockPosition().offset(x,0,z));
        while (!candidates.isEmpty() && total<requested) {
            var pos=candidates.remove(p.getRandom().nextInt(candidates.size()));
            if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)) continue;
            for (int dy:new int[]{0,1,-1,2,-2}) {
                var feet=pos.above(dy);
                if (!level.isInWorldBounds(feet.above()) || !level.getBlockState(feet.below())
                    .isFaceSturdy(level,feet.below(),Direction.UP)) continue;
                Mob mob=switch(name) {
                    case "summon_snow_golem" -> new SnowGolem(EntityTypes.SNOW_GOLEM,level);
                    case "summon_blaze" -> new BlazeMinion(FIRE.get(),level);
                    case "summon_ice_wraith" -> new BlazeMinion(ICE.get(),level);
                    case "summon_lightning_wraith" -> new BlazeMinion(WRAITH.get(),level);
                    case "summon_shadow_wraith" -> new ShadowWraith(SHADOW.get(),level);
                    case "summon_storm_elemental" -> new Elemental(ELEMENTAL.get(),level);
                    default -> Army.create(name,p,total);
                };
                mob.setPos(Vec3.atBottomCenterOf(feet));
                if (!level.noCollision(mob) || !level.getEntities(mob,mob.getBoundingBox(),Entity::isAlive).isEmpty()
                    || level.containsAnyLiquid(mob.getBoundingBox())) continue;
                mob.setData(DATA,new Bond(p.getUUID(),snow || spirit ? Long.MAX_VALUE : level.getGameTime()+settings.lifetime()));
                mob.setPersistenceRequired();
                if (!snow) {
                    var attack=mob.getAttribute(Attributes.ATTACK_DAMAGE);
                    if (attack!=null) attack.setBaseValue(attack.getBaseValue()*power);
                }
                if (spirit) Spirits.tame(p,mob);
                if (level.addFreshEntity(mob)) {
                    if (spirit) p.getPersistentData().putString(name,mob.getStringUUID());
                    total++;
                    level.sendParticles(mob instanceof ShadowWraith ? ParticleTypes.PORTAL : snow || mob.getType()==ICE.get() || mob instanceof IceGiant ? ParticleTypes.SNOWFLAKE :
                        mob.getType()==FIRE.get() || mob instanceof Phoenix ? ParticleTypes.FLAME : ParticleTypes.ELECTRIC_SPARK,mob.getX(),mob.getY()+1,mob.getZ(),15,.3,.6,.3,.04);
                }
                break;
            }
        }
        return total>0;
    }

    static boolean enemy(ServerPlayer owner,Mob mob,LivingEntity t) {
        return t!=mob && (t instanceof Enemy || t instanceof Elemental || t instanceof Mob m && m.getTarget()==owner)
            && mob.distanceToSqr(t)<=256 && Burst.canHit(owner,t) && !t.isPermanentlyInvulnerable();
    }

    static final class Combat {
        private final WildMobs wild=new WildMobs();
        int delay,step;
        void tick(Mob mob,ServerLevel level) {
            if (!mob.hasData(DATA)) { wild.tick(mob,level); return; }
            var bond=mob.getData(DATA);
            if (level.getGameTime()>=bond.expires() || !(level.getEntity(bond.owner()) instanceof ServerPlayer owner)
                || !owner.isAlive()) {
                mob.discard();
                return;
            }
            if (delay>0) delay--;
            var target=mob.getTarget();
            if (target!=null && !enemy(owner,mob,target)) {
                mob.setTarget(null);
                mob.getNavigation().stop();
                target=null;
                step=0;
            }
            if (target==null && mob.tickCount%10==1) {
                double best=257;
                for (var e:level.getEntitiesOfClass(LivingEntity.class,mob.getBoundingBox().inflate(16),
                    t->enemy(owner,mob,t))) {
                    double d=mob.distanceToSqr(e);
                    if (d<best && mob.hasLineOfSight(e)) { best=d; target=e; }
                }
                mob.setTarget(target);
                if (mob instanceof ShadowWraith && target!=null) delay=Math.max(delay,30);
            }
            if (target==null) {
                if (mob.tickCount%20==0 && mob.distanceToSqr(owner)>64) mob.getNavigation().moveTo(owner,.8);
                return;
            }
            boolean flying=mob instanceof BlazeMinion;
            double distance=mob.distanceToSqr(target);
            boolean ice=mob.getType()==ICE.get();
            boolean fire=mob.getType()==FIRE.get();
            var arc=flying && !fire ? Magic.lookup(owner,ice ? "ice_shard" : "arc") : null;
            if (flying && !fire && arc==null) return;
            int range=fire ? 16 : flying ? arc.range() : 15;
            mob.getLookControl().setLookAt(target,30,30);
            if (distance>range*range || !mob.hasLineOfSight(target)) {
                if (mob.tickCount%10==1) mob.getNavigation().moveTo(target,1);
                return;
            }
            mob.getNavigation().stop();
            if (delay>0) return;
            if (distance<4) {
                mob.doHurtTarget(level,target);
                delay=20;
            } else if (mob instanceof ShadowWraith) {
                var orb=Magic.lookup(owner,"darkness_orb");
                if (orb==null) return;
                Magic.launchMinionShot(owner,mob,target,orb,false);
                mob.playSound(net.minecraft.sounds.SoundEvents.WITHER_SHOOT,.4f,1.4f);
                delay=30+orb.cooldown();
            } else if (!flying) {
                Magic.launchMinionShot(owner,mob,target,true);
                delay=30;
            } else if (step==0) {
                step=1;
                delay=60;
            } else {
                if (fire) {
                    var from=mob.position().add(0,mob.getBbHeight()*.5+.5,0);
                    var direction=target.getBoundingBox().getCenter().subtract(from).normalize();
                    var shot=new SummonedFireball(level,mob,direction,owner.getUUID());
                    shot.setPos(from);
                    if (level.addFreshEntity(shot)) mob.playSound(net.minecraft.sounds.SoundEvents.BLAZE_SHOOT,1,1);
                } else if (ice) {
                    Magic.launchMinionShot(owner,mob,target,false);
                    mob.playSound(Wizardry.ICE.get(),1,1.4f);
                } else {
                    Lightning.sparks(mob,mob.getEyePosition(),target.getBoundingBox().getCenter());
                    target.hurtServer(level,level.damageSources().indirectMagic(mob,owner),arc.damage());
                    mob.playSound(Wizardry.STORM.get(),1,1.4f);
                }
                delay=6;
                if (++step==4) { step=0; delay+=100; }
            }
        }
    }

    // Transient vanilla projectile. Never reload it without its owner filter.
    static final class SummonedFireball extends SmallFireball {
        private final UUID caster;
        SummonedFireball(ServerLevel level,Mob mob,Vec3 direction,UUID caster) {
            super(level,mob,direction);
            this.caster=caster;
        }
        @Override public boolean shouldBeSaved() { return false; }
        @Override protected boolean canHitEntity(Entity target) {
            return super.canHitEntity(target) && level() instanceof ServerLevel level
                && level.getEntity(caster) instanceof ServerPlayer p
                && target instanceof LivingEntity living && Burst.canHit(p,living);
        }
        @Override public void tick() {
            if (tickCount>=100 || !(level() instanceof ServerLevel world)
                || !(world.getEntity(caster) instanceof ServerPlayer p) || !p.isAlive()
                || getOwner()==null || !getOwner().isAlive()) discard();
            else super.tick();
        }
        @Override protected void onHitBlock(net.minecraft.world.phys.BlockHitResult hit) {
            discard();
        }
    }

    static final class BlazeMinion extends Blaze {
        private final Combat combat=new Combat();
        BlazeMinion(EntityType<? extends Blaze> type,Level level) { super(type,level); }
        @Override protected void registerGoals() { /* Combat handles targeting and movement. */ }
        @Override public boolean isSensitiveToWater() { return getType()==FIRE.get(); }
        @Override public void checkDespawn() { if (!hasData(DATA)) super.checkDespawn(); }
        @Override protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            combat.tick(this,level);
        }
        @Override public void tick() {
            if (!level().isClientSide() && hasData(DATA) && level().getGameTime()>=getData(DATA).expires()) {
                discard();
                return;
            }
            super.tick();
        }
        @Override public void aiStep() {
            super.aiStep();
            if (level().isClientSide() && getType()!=FIRE.get()) level().addParticle(getType()==ICE.get() ? ParticleTypes.CLOUD : ParticleTypes.ELECTRIC_SPARK,getX(),getY()+1,getZ(),0,.02,0);
        }
    }

    static final class Elemental extends PathfinderMob {
        private final Combat combat=new Combat();
        Elemental(EntityType<? extends PathfinderMob> type,Level level) { super(type,level); }
        @Override protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            combat.tick(this,level);
        }
        @Override protected net.minecraft.sounds.SoundEvent getAmbientSound() { return net.minecraft.sounds.SoundEvents.BLAZE_AMBIENT; }
        @Override protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) { return net.minecraft.sounds.SoundEvents.BLAZE_HURT; }
        @Override protected net.minecraft.sounds.SoundEvent getDeathSound() { return net.minecraft.sounds.SoundEvents.BLAZE_DEATH; }
        @Override public boolean causeFallDamage(double distance,float multiplier,net.minecraft.world.damagesource.DamageSource source) { return false; }
        @Override public void thunderHit(ServerLevel level,LightningBolt bolt) { /* Immune to lightning. */ }
        @Override public void tick() {
            if (!level().isClientSide() && hasData(DATA) && level().getGameTime()>=getData(DATA).expires()) {
                discard();
                return;
            }
            super.tick();
        }
        @Override public void aiStep() {
            super.aiStep();
            if (!level().isClientSide() && tickCount%120==1) playSound(Wizardry.WIND.get(),1,1);
            if (!onGround() && getDeltaMovement().y<0) setDeltaMovement(getDeltaMovement().multiply(1,.6,1));
            if (level().isClientSide()) for (int i=0;i<4;i++) {
                double angle=tickCount*.3+i*Math.PI/2;
                level().addParticle(i==0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.ELECTRIC_SPARK,
                    getX()+.35*Math.sin(angle),getY()+random.nextDouble()*1.8,getZ()+.35*Math.cos(angle),0,.03,0);
            }
        }
    }
}
