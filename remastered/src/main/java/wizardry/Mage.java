package wizardry;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.storage.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

class Mage extends PathfinderMob {
    static final DeferredHolder<EntityType<?>,EntityType<Mage>> WIZARD=Summons.TYPES.register("wizard",id ->
        EntityType.Builder.of(Mage::new,MobCategory.CREATURE).sized(.6f,1.8f).noLootTable()
            .build(ResourceKey.create(Registries.ENTITY_TYPE,id)));
    static final DeferredHolder<EntityType<?>,EntityType<Evil>> EVIL=Summons.TYPES.register("evil_wizard",id ->
        EntityType.Builder.of(Evil::new,MobCategory.MONSTER).sized(.6f,1.8f)
            .build(ResourceKey.create(Registries.ENTITY_TYPE,id)));
    static final class Evil extends Mage implements Enemy {
        Evil(EntityType<? extends Evil> type,Level level) { super(type,level); }
    }
    static void install(IEventBus bus) {
        WizardLoot.install(bus);
        bus.addListener((EntityAttributeCreationEvent event)->{
            var stats=Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED,.5)
                .add(Attributes.MAX_HEALTH,30).add(Attributes.FOLLOW_RANGE,16).build();
            event.put(WIZARD.get(),stats);
            event.put(EVIL.get(),stats);
        });
        Wizardry.ITEMS.registerItem("wizard_spawn_egg",p->new SpawnEggItem(p.spawnEgg(WIZARD.get())));
        Wizardry.ITEMS.registerItem("evil_wizard_spawn_egg",p->new SpawnEggItem(p.spawnEgg(EVIL.get())));
    }

    enum School { MAGIC, FIRE, ICE, LIGHTNING, NECROMANCY, EARTH, SORCERY, HEALING }
    private static final EntityDataAccessor<Integer> LOOK=SynchedEntityData.defineId(Mage.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CASTING=SynchedEntityData.defineId(Mage.class,EntityDataSerializers.BOOLEAN);
    private int healDelay=50, castDelay=30;
    private final ArrayList<MageShot> shots=new ArrayList<>();
    boolean roomForShot() { return shots.size()<32; }
    int activeShots() { return shots.size(); }
    void launch(MageShot shot) { if (roomForShot()) shots.add(shot); }
    void advanceShots(ServerLevel level) {
        // Children appended by a detonation start moving on the following tick.
        for (int i=shots.size()-1;i>=0;i--) if (shots.get(i).advance(level,this)) shots.remove(i);
    }
    private MageRay ray;

    boolean canPay(int amount) {
        if (!ServerSettings.MAGE_MANA.get()) return true;
        var wand=getMainHandItem();
        return wand.getItem() instanceof Wand && Wand.mana(wand)>=amount;
    }

    boolean spend(int amount) {
        if (!canPay(amount)) return false;
        if (ServerSettings.MAGE_MANA.get() && amount>0) {
            var wand=getMainHandItem();
            wand.set(Wand.MANA.get(),Wand.mana(wand)-amount);
        }
        return true;
    }

    void regenerateMana() {
        var wand=getMainHandItem();
        if (ServerSettings.MAGE_MANA.get() && wand.getItem() instanceof Wand) {
            int mana=Wand.mana(wand);
            int next=Math.min(Wand.capacity(wand),mana+ServerSettings.MAGE_REGEN.get());
            if (mana!=next) wand.set(Wand.MANA.get(),next);
        }
    }

    boolean channeling() { return ray!=null; }

    private void stopChannel() {
        if (ray!=null) {
            ray.finish(this);
            castDelay=30+ray.spell.cooldown();
            ray=null;
        }
        entityData.set(CASTING,false);
    }

    @Override public void aiStep() {
        if (!level().isClientSide() && isNoAi() && casting()) stopChannel();
        super.aiStep();
    }
    private final MageObstacle obstacle=new MageObstacle();
    final WizardShop shop=new WizardShop(this);

    @Override protected net.minecraft.world.InteractionResult mobInteract(Player player,net.minecraft.world.InteractionHand hand) {
        if (this instanceof Evil || player.isSpectator() || !isAlive() || getTarget()!=null || hostileTo(player))
            return super.mobInteract(player,hand);
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
            return shop.open(serverPlayer,player.getItemInHand(hand)) ? net.minecraft.world.InteractionResult.SUCCESS : net.minecraft.world.InteractionResult.FAIL;
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    Mage(EntityType<? extends Mage> type,Level level) { super(type,level); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(LOOK,0);
        data.define(CASTING,false);
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(6,new WaterAvoidingRandomStrollGoal(this,.6) {
            @Override public boolean canUse() { return Mage.this.getTarget()==null && super.canUse(); }
        });
        goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,3));
        goalSelector.addGoal(8,new RandomLookAroundGoal(this));
    }
    private static final School[] SCHOOLS=School.values();
    School school() { return SCHOOLS[entityData.get(LOOK)/6]; }
    int skin() { return entityData.get(LOOK)%6; }
    boolean casting() { return entityData.get(CASTING); }
    void equip(School school,int skin) {
        equip(school,skin,MageSpells.draw(this,school,false));
    }
    void equip(School school,int skin,List<String> loadout) {
        entityData.set(LOOK,school.ordinal()*6+Math.clamp(skin,0,5));
        setItemSlot(EquipmentSlot.MAINHAND,MageSpells.wand(this,school,loadout));
        setDropChance(EquipmentSlot.MAINHAND,0);
    }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor world,DifficultyInstance difficulty,
            EntitySpawnReason reason,SpawnGroupData group) {
        var result=super.finalizeSpawn(world,difficulty,reason,group);
        equip(SCHOOLS[random.nextInt(SCHOOLS.length)],random.nextInt(6));
        return result;
    }
    @Override protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        shop.save(out);
        out.putString("School",school().name());
        out.putInt("Skin",skin());
        out.putInt("HealDelay",healDelay);
        out.putInt("CastDelay",ray==null ? castDelay : 30+ray.spell.cooldown());
    }
    @Override protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        shop.load(in);
        School school=School.MAGIC;
        String saved=in.getStringOr("School","MAGIC");
        for (var candidate:SCHOOLS) if (candidate.name().equals(saved)) school=candidate;
        entityData.set(LOOK,school.ordinal()*6+Math.clamp(in.getIntOr("Skin",0),0,5));
        // 0.17 wizards carried a default player wand without explicit bindings.
        if (getMainHandItem().getItem() instanceof Wand && !getMainHandItem().has(Wand.BINDINGS.get()))
            equip(school,skin());
        healDelay=Math.clamp(in.getIntOr("HealDelay",50),0,400);
        castDelay=Math.clamp(in.getIntOr("CastDelay",30),0,12030);
    }
    boolean hostileTo(LivingEntity t) {
        if (t==this || !t.isAlive() || t.isSpectator() || t.isInvisible() || isAlliedTo(t)
            || t.isPermanentlyInvulnerable() || t instanceof Player player && player.isCreative()) return false;
        if (t instanceof Mage other) return (this instanceof Evil)!=(other instanceof Evil);
        if (t.hasData(Summons.DATA)) {
            var owner=level().getEntity(t.getData(Summons.DATA).owner());
            return owner!=null && !isAlliedTo(owner) && (this instanceof Evil || owner==getLastHurtByMob());
        }
        if (t==getLastHurtByMob()) return true;
        return this instanceof Evil ? t instanceof Player : t instanceof Enemy;
    }
    Spell spell(String id) {
        return registryAccess().lookupOrThrow(Spell.KEY).getValue(Magic.id(id));
    }
    String choose(LivingEntity t) { return MageSpells.choose(this,t); }
    @Override protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        shop.tick();
        if ((tickCount+getId())%20==0) regenerateMana();
        advanceShots(level);
        if (healDelay>0) healDelay--;
        if (hasEffect(Battle.JAM) || hasEffect(Wizardry.PARALYSIS)) {
            stopChannel();
            return;
        }
        if (healDelay==0 && getHealth()<getMaxHealth()) {
            var healing=spell(school()==School.HEALING ? "greater_heal":"heal");
            if (healing!=null && spend(healing.cost())) {
                heal(healing.health());
                healDelay=getHealth()<10 ? 150:400;
                playSound(Wizardry.HEAL.get(),.7f,1);
                level.sendParticles(ParticleTypes.HEART,getX(),getY()+1,getZ(),7,.4,.6,.4,.01);
            }
        }
        var target=getTarget();
        if (ServerSettings.BREAK.get() && target!=null && hostileTo(target) && distanceToSqr(target)<=256 && !hasLineOfSight(target)
            && obstacle.tick(level,this)) { stopChannel(); return; }
        if (target!=null && (!hostileTo(target) || distanceToSqr(target)>256 || !hasLineOfSight(target))) {
            stopChannel();
            setTarget(null);
            getNavigation().stop();
            castDelay=Math.max(castDelay,30);
            target=null;
        }
        if (target==null && (getId()+tickCount)%10==0) {
            double best=256;
            for (var candidate:level.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(16),this::hostileTo)) {
                double d=distanceToSqr(candidate);
                if (d<best && hasLineOfSight(candidate)) {
                    target=candidate;
                    best=d;
                }
            }
            setTarget(target);
            target=getTarget();
        }
        obstacle.remember(target!=null && ServerSettings.BREAK.get() ? target.position():null);
        if (target==null && shop.getTradingPlayer()!=null) {
            getNavigation().stop();
            getLookControl().setLookAt(shop.getTradingPlayer(),30,30);
        }
        if (target==null || !(getMainHandItem().getItem() instanceof Wand)) {
            stopChannel();
            return;
        }
        getLookControl().setLookAt(target,30,30);
        if (distanceToSqr(target)>196) {
            if (tickCount%10==0) getNavigation().moveTo(target,.5);
            stopChannel();
            return;
        }
        if (castDelay<=1 || ray!=null) getNavigation().stop();
        if (ray!=null) {
            if (!ray.pulse(level,this)) stopChannel();
            return;
        }
        if (castDelay>0) castDelay--;
        entityData.set(CASTING,castDelay<=12);
        if (castDelay>0 || !roomForShot()) return;
        var id=choose(target);
        if (id==null) {
            castDelay=15;
            stopChannel();
            if (distanceToSqr(target)>4) getNavigation().moveTo(target,.5);
            return;
        }
        if (!tryAttacks(level,target,id)) {
            castDelay=30;
            entityData.set(CASTING,false);
        }
    }

    // The first pick was checked by choose. Allocate a rejection set only on failure.
    boolean tryAttacks(ServerLevel level,LivingEntity target,String first) {
        if (tryAttack(level,target,first)) return true;
        var rejected=new HashSet<String>();
        rejected.add(first);
        String next;
        while ((next=MageSpells.choose(this,target,rejected))!=null) {
            if (tryAttack(level,target,next)) return true;
            rejected.add(next);
        }
        return false;
    }

    private boolean tryAttack(ServerLevel level,LivingEntity target,String id) {
        var s=spell(id);
        if (MageSpells.RAYS.contains(id)) {
            var channel=new MageRay(id,target,s);
            if (!channel.pulse(level,this)) return false;
            ray=channel;
            return true;
        }
        if (s.projectile().isPresent()) launch(new MageShot(this,target,s));
        else if (!(MageSpells.AREAS.contains(id) ? MageSpells.area(this,id,s) : MageRay.direct(level,this,target,id,s))) return false;
        spend(s.cost());
        castDelay=30+s.cooldown();
        playSound(Wizardry.MISSILE.get(),.75f,1);
        swingForAttack(net.minecraft.world.InteractionHand.MAIN_HAND);
        return true;
    }
}
