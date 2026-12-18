package wizardry;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import static net.minecraft.world.entity.EntityTypes.*;

final class Spirits {
    static final Map<EntityType<?>,EntityType<? extends Mob>> NEXT=new HashMap<>();
    static {
        cycle(PIG,ZOMBIFIED_PIGLIN);
        cycle(COW,MOOSHROOM);
        cycle(CHICKEN,BAT);
        cycle(ZOMBIE,HUSK);
        cycle(SKELETON,STRAY,WITHER_SKELETON);
        cycle(SPIDER,CAVE_SPIDER);
        cycle(SLIME,MAGMA_CUBE);
    }
    @SafeVarargs private static void cycle(EntityType<? extends Mob>... types) {
        for (int i=0;i<types.length;i++) NEXT.put(types[i],types[(i+1)%types.length]);
    }
    static void tame(ServerPlayer p,Mob m) {
        if (m instanceof AbstractHorse horse) {
            horse.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(24);
            horse.setTamed(true);
            horse.setOwner(p);
            horse.setItemSlot(EquipmentSlot.SADDLE,Gear.make("spirit_saddle",Long.MAX_VALUE));
        } else if (m instanceof TamableAnimal a) a.tame(p);
        m.setHealth(m.getMaxHealth());
        m.setCustomName(net.minecraft.network.chat.Component.translatable("spell.ebwizardry."+m.getPersistentData().getStringOr("ebwizardry_spell","")));
    }
    static boolean cast(ServerPlayer p,Spell s,float power,String name) {
        var level=p.level();
        if (name.equals("decoy")) {
            var mobs=level.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(16));
            if (mobs.stream().filter(m->Summons.friendly(p,m)).count()>=ServerSettings.LIMIT.get()) return false;
            var copy=Army.create(name,p,0);
            copy.setPermanentlyInvulnerable(true);
            copy.setCustomNameVisible(true);
            copy.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(.25);
            copy.setPos(p.position());
            copy.setCustomName(p.getName());
            copy.setData(Summons.DATA,new Summons.Bond(p.getUUID(),level.getGameTime()+(int)s.param("decoy_lifetime")));
            if (!level.addFreshEntity(copy)) return false;
            for (var m:mobs) if (m.getTarget()==p && p.getRandom().nextFloat()<s.param("mob_trick_chance")) m.setTarget(copy);
            return true;
        }
        var from=p.getEyePosition();
        var wall=Magic.clip(p,from,from.add(p.getLookAngle().scale(s.range())));
        if (wall==null) return false;
        var hit=Lightning.firstTarget(p,from,wall.getLocation());
        if (hit==null || !(hit.getEntity() instanceof Mob old) || old.hasData(Summons.DATA) ||
            old.isPassenger() || old.isVehicle() || !NEXT.containsKey(old.getType())) return false;
        var mob=NEXT.get(old.getType()).create(level,EntitySpawnReason.CONVERSION);
        if (mob==null) return false;
        mob.setPos(old.position());
        if (!level.noCollision(mob)) return false;
        mob.setHealth(Math.min(old.getHealth(),mob.getMaxHealth()));
        mob.setCustomName(old.getCustomName());
        mob.setBaby(old.isBaby());
        if (!level.addFreshEntity(mob)) return false;
        old.discard();
        return true;
    }
}
