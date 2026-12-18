package wizardry;

import java.util.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Persistent spell state on a vanilla display. No chunk tickets or retained player instances. */
record Field(UUID owner, boolean cloud, float power, long created,String sigil) {
    static final Codec<Field> CODEC=RecordCodecBuilder.create(i -> i.group(
        UUIDUtil.CODEC.fieldOf("owner").forGetter(Field::owner),
        Codec.BOOL.fieldOf("cloud").forGetter(Field::cloud),
        Codec.FLOAT.fieldOf("power").forGetter(Field::power),
        Codec.LONG.fieldOf("created").forGetter(Field::created),
        Codec.STRING.optionalFieldOf("sigil","lightning_sigil").forGetter(Field::sigil)
    ).apply(i,Field::new));
    static final java.util.function.Supplier<AttachmentType<Field>> DATA=Study.TYPES.register("field",
        () -> AttachmentType.builder(() -> new Field(new UUID(0,0),false,1,0,"lightning_sigil"))
            .serialize(CODEC.fieldOf("field")).build());

    static void install() {
        NeoForge.EVENT_BUS.addListener((EntityTickEvent.Post event) -> {
            if (event.getEntity() instanceof Display.ItemDisplay d && d.level() instanceof ServerLevel level
                && d.hasData(DATA)) d.getData(DATA).tick(level,d);
        });
    }

    private static Vec3 floor(ServerPlayer p,int range) {
        var start=p.getEyePosition();
        var hit=Magic.clip(p,start,start.add(p.getLookAngle().scale(range)));
        return hit!=null && hit.getType()==HitResult.Type.BLOCK && hit.getDirection()==Direction.UP
            && p.level().getWorldBorder().isWithinBounds(hit.getBlockPos()) ? hit.getLocation() : null;
    }

    static boolean dispel(ServerPlayer p) {
        var point=floor(p,5);
        if (point==null) return false;
        for (var d:p.level().getEntitiesOfClass(Display.ItemDisplay.class,new AABB(point,point).inflate(1,.2,1))) {
            if (!d.hasData(DATA)) continue;
            var field=d.getData(DATA);
            if (!field.cloud && field.owner.equals(p.getUUID())) {
                d.discard();
                return true;
            }
        }
        return false;
    }

    static boolean cast(ServerPlayer p,Spell spell,float power,String name) {
        boolean cloud=name.equals("stormcloud");
        var point=floor(p,spell.range());
        if (point==null) return false;
        var at=point.add(0,cloud ? 5 : .02,0);
        var level=p.level();
        if (!level.isInWorldBounds(BlockPos.containing(at))) return false;
        double radius=spell.utility().radius()*2;
        if (!level.getEntitiesOfClass(Display.ItemDisplay.class,new AABB(at,at).inflate(radius,.2,radius),
            e->e.hasData(DATA) && e.getData(DATA).cloud==cloud && (cloud || e.getData(DATA).sigil.equals(name)) && e.distanceToSqr(at)<radius*radius).isEmpty()) return false;
        var d=new Display.ItemDisplay(EntityTypes.ITEM_DISPLAY,level);
        d.setPos(at);
        WandUpgrade.capture(d,p);
        d.setData(DATA,new Field(p.getUUID(),cloud,power,level.getGameTime(),cloud ? "lightning_sigil" : name));
        if (!cloud) {
            var model=new ItemStack(Items.STICK);
            model.set(DataComponents.ITEM_MODEL,Magic.id(name));
            d.getSlot(0).set(model);
        }
        return level.addFreshEntity(d);
    }

    private void tick(ServerLevel level,Display.ItemDisplay d) {
        long age=level.getGameTime()-created;
        if (!(level.getEntity(owner) instanceof ServerPlayer p) || !p.isAlive()) {
            if (age>600) d.discard();
            return;
        }
        String name=cloud ? "stormcloud" : sigil;
        var spell=WandUpgrade.resolve(d,p,name);
        if (spell==null || !spell.supported(name) || (cloud && age>=spell.duration())) {
            d.discard();
            return;
        }
        var at=d.position();
        var u=spell.utility();
        int r=u.radius();
        if (cloud && age%5==0) {
            level.sendParticles(ParticleTypes.SMOKE,at.x,at.y,at.z,14,r*.45,.2,r*.45,.005);
            level.sendParticles(ParticleTypes.RAIN,at.x,at.y-.2,at.z,8,r*.45,.1,r*.45,0);
        }
        var bounds=new AABB(at.x-r,at.y-(cloud ? 10 : .02),at.z-r,at.x+r,at.y+(cloud ? 2 : .18),at.z+r);
        for (var t:level.getEntitiesOfClass(LivingEntity.class,bounds,e ->
            (cloud ? e.tickCount>0 && e.tickCount%150==0 : e.position().subtract(at).horizontalDistanceSqr()<=r*r)
            && !e.isPermanentlyInvulnerable() && e.getType()!=EntityTypes.ARMOR_STAND && Burst.canHit(p,e))) {
            if (!cloud && !sigil.equals("lightning_sigil")) {
                boolean fire=sigil.equals("fire_sigil");
                if (fire ? !t.fireImmune() : !Burst.frostImmune(t)) {
                    var motion=t.getDeltaMovement();
                    t.hurtServer(level,level.damageSources().indirectMagic(p,p),spell.damage()*power);
                    t.setDeltaMovement(motion);
                    if (fire) t.igniteForSeconds(spell.burn());
                    else t.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        Wizardry.CHILL,spell.duration(),spell.special().strength()));
                }
                d.playSound(fire ? Wizardry.COMBUST.get() : Wizardry.FREEZE.get(),1,1);
                level.sendParticles(fire ? ParticleTypes.FLAME : ParticleTypes.SNOWFLAKE,
                    at.x,at.y+.3,at.z,18,.4,.3,.4,.04);
                d.discard();
                return;
            }
            var center=t.getBoundingBox().getCenter();
            boolean hit=strike(p,t,at,spell.damage());
            if (cloud) {
                d.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER,1,1.6f);
            } else if (hit) {
                for (var other:Lightning.nearby(p,center,u.secondaryRange(),u.targets(),Set.of(t.getId())))
                    strike(p,other,center,u.splash());
                d.discard();
                return;
            }
        }
    }

    private boolean strike(ServerPlayer p,LivingEntity t,Vec3 origin,int damage) {
        var motion=t.getDeltaMovement();
        boolean hit=t.hurtServer(p.level(),p.level().damageSources().indirectMagic(p,p),damage*power);
        t.setDeltaMovement(motion);
        if (!hit && !cloud) return false;
        Lightning.sparks(p,origin,t.getBoundingBox().getCenter());
        t.playSound(cloud ? Wizardry.STORM.get() : Wizardry.TRIGGER.get(),1,1.5f);
        return hit;
    }
}
