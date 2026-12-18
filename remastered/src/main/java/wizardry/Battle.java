package wizardry;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.registries.DeferredHolder;

final class Battle extends MobEffect {
    private final String key;
    private Battle(String name,boolean benefit,int color) {
        super(benefit ? MobEffectCategory.BENEFICIAL : MobEffectCategory.HARMFUL,color);
        key=name;
        if (key.equals("curse_of_enfeeblement")) addAttributeModifier(
            net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,Magic.id(key),-.2,
            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }
    static DeferredHolder<MobEffect,Battle> register(String name,boolean good,int color) {
        return Wizardry.EFFECTS.register(name,()->new Battle(name,good,color));
    }
    static final DeferredHolder<MobEffect,Battle> JAM=register("arcane_jammer",false,0x9356ee),
        TRICK=register("mind_trick",false,0x713579), FEAR=register("fear",false,0x541538),
        CAGE=register("containment",false,0x9287ff), POWER=register("empowerment",true,0xffd372),
        FONT=register("font_of_mana",true,0x568bff), FIRE=register("fireskin",true,0xff6b19),
        ICE=register("ice_shroud",true,0xabedff);

    static final DeferredHolder<MobEffect,Battle> WEAK=register("curse_of_enfeeblement",false,0x36000b),
        UNDEAD=register("curse_of_undeath",false,0x685c00), SOUL=register("curse_of_soulbinding",false,0x511144),
        MARK=register("mark_of_sacrifice",false,0xe90e48), GHOST=register("transience",true,0xcdcdff);
    static final java.util.function.Supplier<net.neoforged.neoforge.attachment.AttachmentType<List<UUID>>> LINKS=
        Study.TYPES.register("soul_links",()->net.neoforged.neoforge.attachment.AttachmentType.builder(()->List.<UUID>of())
            .serialize(UUIDUtil.CODEC.listOf(0,32).fieldOf("links")).build());

    static void install() {
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((LivingIncomingDamageEvent e)->{
            var victim=e.getEntity();
            var source=e.getSource();
            if ((victim.hasEffect(GHOST) && !source.is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD))
                || source.getEntity() instanceof LivingEntity attacker && attacker.hasEffect(GHOST)) {
                e.setCanceled(true);
                return;
            }
            var mark=victim.getEffect(MARK);
            if (mark!=null && (source.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)
                || source.is(net.minecraft.world.damagesource.DamageTypes.MAGIC))) {
                e.setAmount(e.getAmount()*(1+.6f*(mark.getAmplifier()+1)));
                victim.removeEffect(MARK);
            }
            if (!(victim instanceof ServerPlayer p) || !p.hasData(LINKS)
                || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)
                || source.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)) return;
            for (var id:p.getData(LINKS)) if (p.level().getEntity(id) instanceof LivingEntity t
                && t.hasEffect(SOUL) && Burst.canHit(p,t))
                t.hurtServer(p.level(),p.level().damageSources().indirectMagic(p,p),e.getAmount());
        });
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e)->{
            if (e.getEntity().hasEffect(GHOST)) e.setCanceled(true);
        });
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock e)->{
            if (e.getEntity().hasEffect(GHOST)) e.setCanceled(true);
        });
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e)->{
            if (e.getEntity().hasEffect(GHOST)) e.setCanceled(true);
        });
        bus.addListener((LivingChangeTargetEvent e)->{
            if (e.getNewAboutToBeSetTarget()!=null && (e.getEntity().hasEffect(TRICK) || e.getEntity().hasEffect(FEAR)))
                e.setCanceled(true);
        });
        bus.addListener((LivingDamageEvent.Post e)->{
            var victim=e.getEntity();
            if (!(victim.level() instanceof ServerLevel world) || e.getHealthDamage()<=0
                || !(e.getSource().getDirectEntity() instanceof LivingEntity t) || t==victim || t.isAlliedTo(victim)
                || victim instanceof ServerPlayer p && !Burst.canHit(p,t)) return;
            if (victim.hasEffect(FIRE) && !t.fireImmune()) {
                var s=world.registryAccess().lookupOrThrow(Spell.KEY).getValue(Magic.id("fireskin"));
                if (s!=null) t.igniteForSeconds(s.burn());
            }
            if (victim.hasEffect(ICE) && !Burst.frostImmune(t)) {
                var s=world.registryAccess().lookupOrThrow(Spell.KEY).getValue(Magic.id("ice_shroud"));
                if (s!=null) t.addEffect(new MobEffectInstance(Wizardry.CHILL,s.duration(),s.special().strength()));
            }
        });
    }

    @Override public boolean shouldApplyEffectTickThisTick(int time,int amp) {
        return key.equals("curse_of_undeath") && time%20==0 || key.equals("containment") || key.equals("fear") && time%20==0;
    }

    @Override public boolean applyEffectTick(ServerLevel world,LivingEntity t,int amp) {
        var data=t.getPersistentData();
        if (key.equals("curse_of_undeath") && world.isBrightOutside() && world.canSeeSky(t.blockPosition())
            && !t.isInWaterOrRain() && t.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) t.igniteForSeconds(8);
        if (key.equals("fear") && t instanceof Mob mob) {
            var id=data.getIntOr("ebwizardry_fear",-1);
            if (world.getEntity(id) instanceof LivingEntity source && source.distanceToSqr(t)<144) {
                var dest=t.position().add(t.position().subtract(source.position()).normalize().scale(6));
                if (world.hasChunkAt(BlockPos.containing(dest))) mob.getNavigation().moveTo(dest.x,t.getY(),dest.z,1.25);
            }
        } else if (key.equals("containment")) {
            var origin=Vec3.atCenterOf(BlockPos.of(data.getLongOr("ebwizardry_cage",t.blockPosition().asLong())));
            var offset=t.getBoundingBox().getCenter().subtract(origin);
            double r=Math.max(1,15-amp*4);
            t.push(pull(offset.x,r-t.getBbWidth()/2),pull(offset.y,r-t.getBbHeight()/2),pull(offset.z,r-t.getBbWidth()/2));
        }
        return true;
    }
    private static double pull(double d,double radius) { return Math.abs(d)>radius ? -.15*Math.signum(d) : 0; }

    static float power(ServerPlayer p) {
        var effect=p.getEffect(POWER);
        if (effect==null) return 1;
        var spell=Magic.lookup(p,"empowering_presence");
        return spell==null ? 1 : 1+Math.min(1,spell.param("potency_per_level"))*(1+effect.getAmplifier());
    }
    static int cost(ServerPlayer p,int base) {
        var effect=p.getEffect(FONT);
        return effect==null ? base : (int)Math.ceil(base/(2.0+effect.getAmplifier()));
    }

    static boolean cast(ServerPlayer p,Spell s,float power,String name) {
        var world=p.level();
        if (name.equals("transience")) {
            if (p.hasEffect(GHOST)) return false;
            p.addEffect(new MobEffectInstance(GHOST,s.duration()));
            p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,s.duration(),0,false,false));
            return true;
        }
        if (name.equals("remove_curse")) return p.removeEffect(UNDEAD) | p.removeEffect(WEAK) | p.removeEffect(SOUL);
        if (name.equals("fireskin") || name.equals("ice_shroud")) {
            var type=name.equals("fireskin") ? FIRE : ICE;
            return p.addEffect(new MobEffectInstance(type,(int)s.param(name+"_duration"),(int)s.param(name+"_strength")));
        }
        int r=s.utility().radius();
        if (r>0) {
            boolean support=name.endsWith("_presence") || name.equals("font_of_mana");
            if (support) apply(p,p,s,power,name);
            for (var t:world.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(r),
                e->e!=p && e.isAlive() && !e.isSpectator() && e.getType()!=EntityTypes.ARMOR_STAND
                    && p.distanceToSqr(e)<=r*r && (support ? p.isAlliedTo(e) || Summons.friendly(p,e) : Burst.canHit(p,e))))
                apply(p,t,s,power,name);
            world.sendParticles(support ? ParticleTypes.ENCHANT : ParticleTypes.WITCH,p.getX(),p.getY()+1,p.getZ(),30,r*.4,.4,r*.4,.02);
            return true;
        }
        Vec3 from=p.getEyePosition();
        var wall=Magic.clip(p,from,from.add(p.getLookAngle().scale(s.range())));
        if (wall==null) return false;
        var hit=Lightning.firstTarget(p,from,wall.getLocation());
        if (hit==null) return false;
        var t=(LivingEntity)hit.getEntity();
        if (!apply(p,t,s,power,name)) return false;
        world.sendParticles(ParticleTypes.ENCHANTED_HIT,t.getX(),t.getY()+1,t.getZ(),12,.3,.5,.3,.1);
        return true;
    }

    static boolean apply(LivingEntity p,LivingEntity t,Spell s,float power,String name) {
        if (!(p.level() instanceof ServerLevel world)) return false;
        var damage=world.damageSources().indirectMagic(p,p);
        int amp=s.special().strength()+(int)((power-1)/.4);
        int duration=s.duration();
        switch(name) {
            case "mark_sacrifice" -> t.addEffect(new MobEffectInstance(MARK,duration,amp));
            case "curse_of_enfeeblement" -> {
                t.addEffect(new MobEffectInstance(WEAK,-1,Math.min(3,amp)));
                if (t.getHealth()>t.getMaxHealth()) t.setHealth(t.getMaxHealth());
            }
            case "curse_of_undeath" -> t.addEffect(new MobEffectInstance(UNDEAD,-1,amp));
            case "curse_of_soulbinding" -> {
                var links=new ArrayList<>(p.getData(LINKS));
                links.removeIf(id->!(world.getEntity(id) instanceof LivingEntity linked) || !linked.hasEffect(SOUL));
                if (links.size()>=32 || links.contains(t.getUUID())) return false;
                links.add(t.getUUID());
                t.addEffect(new MobEffectInstance(SOUL,-1));
                p.setData(LINKS,List.copyOf(links));
            }
            case "invigorating_presence" -> t.addEffect(new MobEffectInstance(MobEffects.STRENGTH,duration,amp));
            case "empowering_presence" -> t.addEffect(new MobEffectInstance(POWER,duration,amp));
            case "font_of_mana" -> t.addEffect(new MobEffectInstance(FONT,duration,amp));
            case "arcane_jammer" -> t.addEffect(new MobEffectInstance(JAM,duration,amp));
            case "mind_trick","intimidate" -> {
                if (t instanceof Mob mob) {
                    mob.setTarget(null);
                    mob.getNavigation().stop();
                    if (name.equals("intimidate")) t.getPersistentData().putInt("ebwizardry_fear",p.getId());
                    mob.addEffect(new MobEffectInstance(name.equals("intimidate") ? FEAR : TRICK,duration));
                } else t.addEffect(new MobEffectInstance(MobEffects.NAUSEA,duration));
            }
            case "containment" -> {
                t.getPersistentData().putLong("ebwizardry_cage",t.blockPosition().asLong());
                t.addEffect(new MobEffectInstance(CAGE,duration,amp));
            }
            case "enrage" -> { if (t instanceof Mob m) { m.setLastHurtByMob(p); } }
            case "ignite" -> { if (!t.fireImmune()) t.igniteForSeconds(s.burn()); }
            case "freeze" -> {
                t.clearFire();
                if (!Burst.frostImmune(t)) {
                    t.hurtServer(world,damage,s.damage()*power);
                    t.addEffect(new MobEffectInstance(Wizardry.CHILL,duration,amp));
                }
            }
            case "poison","forests_curse","wither","plague_of_darkness" -> {
                boolean poison=name.equals("poison") || name.equals("forests_curse");
                if (poison && t.is(EntityTypeTags.UNDEAD)) return true;
                t.hurtServer(world,damage,s.damage()*power);
                t.addEffect(new MobEffectInstance(poison ? MobEffects.POISON : MobEffects.WITHER,duration,amp));
                if (name.equals("forests_curse")) {
                    t.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,duration,amp));
                    t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,duration,amp));
                }
            }
            case "whirlwind" -> {
                t.setDeltaMovement(t.getEyePosition().subtract(p.getEyePosition()).normalize()
                    .scale(s.utility().repulsion()*power).add(0,1,0));
                t.needsSync=true;
            }
            case "shockwave" -> {
                double factor=Math.max(0,1-Math.max(0,t.distanceTo(p)-1)/Math.max(1,s.utility().radius()-1));
                t.hurtServer(world,damage,(float)(factor*s.damage()*power));
                t.setDeltaMovement(t.position().subtract(p.position()).add(0,1,0)
                    .scale(Math.min(4,s.param("max_repulsion_velocity"))*factor));
                t.needsSync=true;
            }
            case "reversal" -> {
                int n=0;
                for (var effect:List.copyOf(p.getActiveEffects())) {
                    if (effect.getEffect().value().getCategory()!=MobEffectCategory.HARMFUL) continue;
                    if (t.addEffect(new MobEffectInstance(effect))) {
                        p.removeEffect(effect.getEffect());
                        if (++n>=s.param("reversed_effects")) break;
                    }
                }
                return n>0;
            }
            case "banish" -> {
                if (t.isPassenger() || t.isVehicle()) return false;
                double min=s.param("minimum_teleport_distance"),max=Math.min(32,s.param("maximum_teleport_distance"));
                if (min>max) return false;
                for (int i=0;i<12;i++) {
                    double angle=p.getRandom().nextDouble()*Math.TAU;
                    double d=min+(max-min)*p.getRandom().nextDouble();
                    var at=t.position().add(d*Math.sin(angle),0,d*Math.cos(angle));
                    for (int y=3;y>=-4;y--) {
                        var dest=at.add(0,y,0);
                        var pos=BlockPos.containing(dest);
                        var box=t.getBoundingBox().move(dest.subtract(t.position()));
                        if (!world.getWorldBorder().isWithinBounds(box) || !world.hasChunksAt(BlockPos.containing(box.minX,box.minY,box.minZ),
                            BlockPos.containing(box.maxX,box.maxY,box.maxZ)) || !world.getBlockState(pos.below()).isFaceSturdy(world,pos.below(),Direction.UP)
                            || !world.noCollision(t,box) || world.containsAnyLiquid(box)) continue;
                        t.teleportTo(dest.x,dest.y,dest.z);
                        return true;
                    }
                }
                return false;
            }
            default -> { return false; }
        }
        return true;
    }
}
