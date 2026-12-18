package wizardry;

import java.util.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

record Zone(UUID owner,String name,long start,float power,Vec3 direction) {
    static final Codec<Zone> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("owner").forGetter(Zone::owner),
        Codec.string(1,64).fieldOf("name").forGetter(Zone::name),
        Codec.LONG.fieldOf("start").forGetter(Zone::start),
        Codec.floatRange(0,10).fieldOf("power").forGetter(Zone::power),
        Vec3.CODEC.fieldOf("direction").forGetter(Zone::direction)
    ).apply(i,Zone::new));
    static final java.util.function.Supplier<AttachmentType<Zone>> DATA=Study.TYPES.register("zone",
        ()->AttachmentType.builder(()->new Zone(new UUID(0,0),"none",0,1,Vec3.ZERO)).serialize(CODEC.fieldOf("zone")).build());
    static void install() {
        NeoForge.EVENT_BUS.addListener((EntityTickEvent.Post e)->{
            if (e.getEntity() instanceof Display.ItemDisplay d && d.level() instanceof ServerLevel world && d.hasData(DATA))
                d.getData(DATA).tick(world,d);
        });
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent e)->{
            if (e.getSource().getDirectEntity() instanceof EvokerFangs f && f.hasData(DATA)
                && e.getSource().getEntity() instanceof ServerPlayer p) {
                if (!Burst.canHit(p,e.getEntity())) e.setCanceled(true);
                else e.setAmount(e.getAmount()*f.getData(DATA).power);
            }
        });
    }

    static boolean cast(ServerPlayer p,Spell s,float power,String name) {
        var world=p.level();
        var dir=p.getLookAngle().multiply(1,0,1).normalize();
        var zone=new Zone(p.getUUID(),name,world.getGameTime(),power,dir);
        Vec3 at=p.position();
        switch(name) {
            case "fangs" -> {
                boolean success=false;
                if (dir.lengthSqr()<.5) return false;
                for (int i=0;i<s.range();i++) {
                    var point=Weather.floor(world,at.add(dir.scale((i+1)*1.25)),5);
                    if (point==null) continue;
                    var fang=new EvokerFangs(world,point.x,point.y,point.z,(float)Math.atan2(dir.z,dir.x),i,p);
                    fang.setData(DATA,zone);
                    success|=world.addFreshEntity(fang);
                }
                return success;
            }
            case "zombie_apocalypse" -> {
                int height=0;
                while (height<8 && world.isEmptyBlock(p.blockPosition().above(height+1))) height++;
                if (height<3) return false;
                at=at.add(0,height-1,0);
            }
            case "healing_aura","ring_of_fire","forcefield","tornado","boulder" -> {}
            default -> {
                var from=p.getEyePosition();
                var hit=Magic.clip(p,from,from.add(p.getLookAngle().scale(s.range())));
                if (hit==null || hit.getType()!=HitResult.Type.BLOCK) return false;
                if ((name.equals("snare") || name.equals("combustion_rune")) && hit.getDirection()!=Direction.UP) return false;
                at=hit.getLocation().add(0,.025,0);
                if (name.equals("detonate") || name.equals("celestial_smite")) {
                    zone.blast(p,s,at,name.equals("detonate") ? s.param("blast_radius") : s.param("effect_radius"));
                    return true;
                }
                if (name.equals("arrow_rain") || name.equals("hailstorm")) at=at.add(0,5,0).subtract(dir.scale(3));
            }
        }
        if (!world.isInWorldBounds(BlockPos.containing(at)) || !world.hasChunkAt(BlockPos.containing(at))) return false;
        var existing=world.getEntitiesOfClass(Display.ItemDisplay.class,new AABB(at,at).inflate(1),d->d.hasData(DATA) && d.getData(DATA).name.equals(name));
        if (!existing.isEmpty()) return false;
        if (name.equals("decay")) {
            for (int i=1;i<Math.min(8,s.param("decay_patches_spawned"));i++) {
                var extra=Weather.floor(world,at.add(2*Math.sin(i*1.57),0,2*Math.cos(i*1.57)),2);
                if (extra!=null) zone.spawn(p,extra);
            }
        }
        return zone.spawn(p,at);
    }

    private boolean spawn(ServerPlayer p,Vec3 at) {
        var world=p.level();
        var d=new Display.ItemDisplay(EntityTypes.ITEM_DISPLAY,world);
        d.setData(DATA,this);
        WandUpgrade.capture(d,p);
        d.setPos(at);
        ItemStack stack=switch(name) {
            case "radiant_totem" -> new ItemStack(Items.END_ROD);
            case "withering_totem" -> new ItemStack(Items.WITHER_SKELETON_SKULL);
            case "boulder" -> new ItemStack(Items.STONE);
            case "snare" -> new ItemStack(Items.TRIPWIRE_HOOK);
            case "combustion_rune" -> {
                var model=new ItemStack(Items.STICK);
                model.set(DataComponents.ITEM_MODEL,Magic.id(name));
                yield model;
            }
            default -> ItemStack.EMPTY;
        };
        if (!stack.isEmpty()) d.getSlot(0).set(stack);
        return world.addFreshEntity(d);
    }

    private void blast(ServerPlayer p,Spell s,Vec3 at,double radius) {
        var world=p.level();
        boolean smite=name.equals("celestial_smite");
        radius=Math.min(radius,12);
        for (var t:world.getEntitiesOfClass(LivingEntity.class,new AABB(at,at).inflate(radius),e->Burst.canHit(p,e))) {
            double distance=t.distanceToSqr(at);
            if (distance>radius*radius) continue;
            float damage=smite ? s.damage() : (float)Math.max(0,(name.equals("detonate") ? s.param("max_damage") : radius*6)-Math.sqrt(distance)*4);
            t.hurtServer(world,world.damageSources().indirectMagic(p,p),damage*power);
            if (smite) t.igniteForSeconds(s.burn());
        }
        world.sendParticles(smite ? ParticleTypes.END_ROD : ParticleTypes.EXPLOSION,at.x,at.y,at.z,12,.5,smite ? 3 : .5,.02,.05);
    }

    private void tick(ServerLevel world,Display.ItemDisplay d) {
        long age=world.getGameTime()-start;
        if (!(world.getEntity(owner) instanceof ServerPlayer p) || !p.isAlive()) {
            if (age>=600) d.discard();
            return;
        }
        var s=WandUpgrade.resolve(d,p,name);
        if (s==null) { d.discard(); return; }
        Vec3 at=d.position();
        double radius=Math.clamp(s.param("effect_radius"),1,12);
        boolean expired=s.param("duration")>0 && age>=s.param("duration");
        if (expired && !name.equals("withering_totem")) { d.discard(); return; }
        if (name.equals("black_hole")) {
            if (age%2!=0) return;
            var center=at.add(0,.8,0);
            world.sendParticles(ParticleTypes.REVERSE_PORTAL,center.x,center.y,center.z,14,.65,.65,.65,.05);
            for (var t:world.getEntitiesOfClass(Entity.class,d.getBoundingBox().inflate(radius),
                e->e instanceof LivingEntity l ? Burst.canHit(p,l) : e instanceof net.minecraft.world.entity.item.ItemEntity)) {
                var diff=center.subtract(t.getBoundingBox().getCenter());
                if (diff.lengthSqr()>radius*radius) continue;
                t.setDeltaMovement(t.getDeltaMovement().scale(.7).add(diff.normalize().scale(.28)));
                t.needsSync=true;
                if (diff.lengthSqr()<1 && age%10==0 && t instanceof LivingEntity l)
                    l.hurtServer(world,world.damageSources().indirectMagic(p,p),2*power);
            }
            return;
        }
        var random=p.getRandom();
        if (name.equals("arrow_rain") || name.equals("hailstorm")) {
            Magic.rain(p,at.add((random.nextDouble()*2-1)*radius,random.nextDouble(),(random.nextDouble()*2-1)*radius),
                direction.add(0,-.6,0),power,name.equals("hailstorm"));
            return;
        }
        if (name.equals("zombie_apocalypse")) {
            if (age<d.getPersistentData().getLongOr("next",10)) return;
            d.getPersistentData().putLong("next",age+Math.max(1,(int)s.param("minion_spawn_interval"))+random.nextInt(20));
            if (world.getEntitiesOfClass(Mob.class,d.getBoundingBox().inflate(32),
                m->m.hasData(Summons.DATA) && m.getData(Summons.DATA).owner().equals(owner)).size()>=ServerSettings.LIMIT.get()) return;
            var mob=Army.create("summon_zombie",p,0);
            mob.setPos(at);
            if (!world.noCollision(mob)) return;
            mob.setData(Summons.DATA,new Summons.Bond(owner,world.getGameTime()+(int)s.param("minion_lifetime")));
            mob.setPersistenceRequired();
            mob.setDeltaMovement((random.nextDouble()-.5)*.2,0,(random.nextDouble()-.5)*.2);
            world.addFreshEntity(mob);
            return;
        }
        boolean wind=name.equals("tornado"), rock=name.equals("boulder");
        if (wind || rock) {
            var next=Weather.floor(world,at.add(direction.scale(Math.min(1,s.param("speed")))),1);
            if (next==null) { d.discard(); return; }
            d.setPos(next);
            at=next;
        }
        boolean trap=name.equals("snare") || name.equals("combustion_rune");
        if (age%5==0) {
            var fx=switch(name) {
                case "ring_of_fire","combustion_rune" -> ParticleTypes.FLAME;
                case "blizzard" -> ParticleTypes.SNOWFLAKE;
                case "healing_aura","radiant_totem" -> ParticleTypes.HAPPY_VILLAGER;
                case "tornado","boulder" -> ParticleTypes.CLOUD;
                default -> ParticleTypes.PORTAL;
            };
            world.sendParticles(fx,at.x,at.y+.3,at.z,trap ? 2:15,radius*.45,wind ? 2:.3,radius*.45,.01);
        }
        if (!expired && !trap && !wind && !rock && !name.equals("forcefield") && age%5!=0) return;
        var box=new AABB(at,at).inflate(radius,wind ? 8:radius,radius);
        if (name.equals("forcefield")) {
            for (var e:world.getEntities(d,box.inflate(1),t-> t instanceof LivingEntity living && Burst.canHit(p,living)
                || t instanceof Projectile proj && proj.getOwner()!=p)) {
                var away=e.position().subtract(at);
                if (Math.abs(away.length()-radius)<1 && away.dot(e.getDeltaMovement())<0) {
                    e.setDeltaMovement(e.getDeltaMovement().scale(-.8).add(away.normalize().scale(.25)));
                    e.needsSync=true;
                }
            }
            return;
        }
        var targets=world.getEntitiesOfClass(LivingEntity.class,box,e->e.isAlive() && !e.isSpectator() && e.getType()!=EntityTypes.ARMOR_STAND);
        boolean totem=name.endsWith("_totem");
        if (totem) targets.sort(Comparator.comparingDouble(d::distanceToSqr));
        int remaining=Math.clamp((int)s.param("max_targets"),1,8);
        for (var t:targets) {
            var delta=t.position().subtract(at);
            if (delta.horizontalDistanceSqr()>radius*radius || trap && Math.abs(delta.y)>.5) continue;
            boolean hostile=Burst.canHit(p,t);
            if (!hostile) {
                if (name.equals("healing_aura") || (name.equals("radiant_totem") && age%10==0 && remaining>0))
                    if (Utility.heal(p,t,s.health()*power)) remaining--;
                continue;
            }
            if (totem && !expired && (age%20!=0 || remaining--<=0)) continue;
            if (name.equals("healing_aura") && (!t.is(EntityTypeTags.UNDEAD) || age%10!=0)) continue;
            var source=world.damageSources().indirectMagic(p,p);
            if (expired) {
                float damage=Math.min(s.param("max_explosion_damage"),d.getPersistentData().getFloatOr("drained",0)*.2f);
                if (damage>0 && t.hurtServer(world,source,damage))
                    t.addEffect(new MobEffectInstance(MobEffects.WITHER,s.duration(),s.special().strength()));
                continue;
            }
            if (name.equals("combustion_rune")) { blast(p,s,at,s.param("blast_radius")); d.discard(); return; }
            if (name.equals("decay")) {
                if (!t.hasEffect(MobEffects.WITHER)) t.addEffect(new MobEffectInstance(MobEffects.WITHER,s.duration()));
                continue;
            }
            if (name.equals("ring_of_fire") && t.fireImmune()) continue;
            if (name.equals("blizzard") && Burst.frostImmune(t)) continue;
            var motion=t.getDeltaMovement();
            float damage=(name.equals("blizzard") ? 1 : s.damage())*power;
            if (t.hurtServer(world,source,damage) && name.equals("withering_totem"))
                d.getPersistentData().putFloat("drained",d.getPersistentData().getFloatOr("drained",0)+damage);
            if (s.burn()>0) t.igniteForSeconds(s.burn());
            if (name.equals("blizzard")) t.addEffect(new MobEffectInstance(Wizardry.CHILL,20));
            if (wind) t.setDeltaMovement(direction.add(0,Math.min(1,motion.y+s.param("upward_acceleration")),0));
            else if (rock) t.setDeltaMovement(motion.add(direction.scale(Math.min(3,s.param("knockback_strength")))));
            else t.setDeltaMovement(motion);
            if (trap) {
                t.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,s.duration(),s.special().strength()));
                d.discard();
                return;
            }
        }
        if (expired) d.discard();
    }
}
