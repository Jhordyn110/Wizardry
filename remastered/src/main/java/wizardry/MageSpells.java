package wizardry;

import java.util.*;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** NPC spell pool. An enabled definition also needs an implemented server behaviour. */
final class MageSpells {
    static final String BASIC="magic_missile";
    static final List<String> PROJECTILES=List.of(BASIC,"firebolt","fireball","iceball","ice_shard","dart",
        "lightning_arrow","thunderbolt","darkness_orb","force_arrow","ice_lance","homing_spark",
        "lightning_disc","firebomb","smoke_bomb","poison_bomb","spark_bomb","ice_charge","force_orb");
    static final List<String> RAYS=List.of("flame_ray","frost_ray","lightning_ray","life_drain",
        "guardian_beam","ray_of_purification","fire_breath","lightning_web");
    static final List<String> DIRECT=List.of("poison","wither","ignite","freeze","whirlwind","paralysis",
        "mind_trick","arcane_jammer","containment","arc","chain_lightning");
    static final List<String> AREAS=List.of("blinding_flash","forests_curse","plague_of_darkness","shockwave","intimidate");
    private static final List<String> POOL=java.util.stream.Stream.of(PROJECTILES,RAYS,DIRECT,AREAS)
        .flatMap(List::stream).toList();
    private static final Mage.School[] SCHOOLS=Mage.School.values();

    static boolean enabled(Mage mage,String id) {
        if (!POOL.contains(id)) return false;
        var spell=mage.spell(id);
        return spell!=null && spell.special().npc() && spell.supported(id)
            && PROJECTILES.contains(id)==spell.projectile().isPresent();
    }
    static int tier(int roll,boolean master) {
        return roll<10 ? 0 : roll<16 ? 1 : roll<19 || !master ? 2 : 3;
    }
    static List<String> draw(Mage mage,Mage.School school,boolean master) {
        var rng=mage.getRandom();
        var available=new ArrayList<String>();
        for (String key:POOL) if (enabled(mage,key)) available.add(key);
        var chosen=new ArrayList<String>(4);
        if (available.remove(BASIC)) chosen.add(BASIC);
        for (int i=0;i<3 && !available.isEmpty();i++) {
            var element=school==Mage.School.MAGIC ? SCHOOLS[rng.nextInt(SCHOOLS.length)] : school;
            int level=tier(rng.nextInt(20),master);
            var matches=new ArrayList<String>();
            for (String key:available) {
                var s=mage.spell(key);
                if (s.tier()==level && element.name().equalsIgnoreCase(s.element())) matches.add(key);
            }
            var pool=matches.isEmpty() ? available : matches;
            var pick=pool.get(rng.nextInt(pool.size()));
            chosen.add(pick);
            available.remove(pick);
        }
        return List.copyOf(chosen);
    }
    static ItemStack wand(Mage mage,Mage.School school,List<String> spells) {
        int tier=0;
        var slots=new ArrayList<String>(5);
        for (var key:spells) {
            if (slots.size()==4 || slots.contains(key) || !enabled(mage,key)) continue;
            slots.add(key);
            tier=Math.max(tier,mage.spell(key).tier());
        }
        if (mage instanceof Mage.Evil) tier+=mage.getRandom().nextInt(4-tier);
        var item=wandItem(school,tier);
        var wand=new ItemStack(item);
        while (slots.size()<5) slots.add("none");
        wand.set(Wand.BINDINGS.get(),List.copyOf(slots));
        return wand;
    }
    static Wand wandItem(Mage.School school,int tier) {
        return school!=Mage.School.MAGIC ? Wizardry.SPECIALISTS.get((school.ordinal()-1)*4+tier).get() :
            switch(tier) {
                case 0 -> Wizardry.NOVICE.get();
                case 1 -> Wizardry.WAND.get();
                case 2 -> Wizardry.ADVANCED.get();
                default -> Wizardry.MASTER.get();
            };
    }
    static boolean useful(String id,LivingEntity t) {
        return switch(id) {
            case "firebomb","fireball","firebolt","flame_ray","fire_breath" -> !t.fireImmune() && !t.hasEffect(MobEffects.FIRE_RESISTANCE);
            case "ignite" -> !t.isOnFire() && !t.fireImmune() && !t.hasEffect(MobEffects.FIRE_RESISTANCE);
            case "ice_lance","ice_charge","iceball","ice_shard","frost_ray","freeze" -> !Burst.frostImmune(t);
            case "blinding_flash","smoke_bomb" -> !t.hasEffect(MobEffects.BLINDNESS);
            case "intimidate" -> t instanceof Mob && !t.hasEffect(Battle.FEAR);
            case "forests_curse","poison" -> !t.is(EntityTypeTags.UNDEAD) && !t.hasEffect(MobEffects.POISON);
            case "plague_of_darkness","darkness_orb","wither" -> t.canBeAffected(new MobEffectInstance(MobEffects.WITHER,1));
            case "containment" -> !t.hasEffect(Battle.CAGE);
            case "mind_trick" -> !t.hasEffect(Battle.TRICK) && !t.hasEffect(MobEffects.NAUSEA);
            case "paralysis" -> !t.hasEffect(Wizardry.PARALYSIS);
            case "arcane_jammer" -> (t instanceof Mage || t instanceof Player) && !t.hasEffect(Battle.JAM);
            default -> true;
        };
    }
    static boolean usable(Mage mage,LivingEntity target,String id) {
        var stack=mage.getMainHandItem();
        if (!(stack.getItem() instanceof Wand wand) || !enabled(mage,id)) return false;
        var s=mage.spell(id);
        int range=AREAS.contains(id) ? s.utility().radius() : s.range();
        return s.tier()<=wand.tier && mage.distanceToSqr(target)<=range*range && useful(id,target)
            && s.projectile().flatMap(Flight::burst).map(b->!b.immune(target)).orElse(true);
    }
    static boolean area(Mage caster,String id,Spell spell) {
        if (!(caster.level() instanceof net.minecraft.server.level.ServerLevel world) || !AREAS.contains(id)) return false;
        int radius=spell.utility().radius();
        var center=caster.getEyePosition();
        int affected=0;
        for (var t:world.getEntitiesOfClass(LivingEntity.class,caster.getBoundingBox().inflate(radius),
                victim->caster.hostileTo(victim) && caster.distanceToSqr(victim)<=radius*radius && useful(id,victim))) {
            if (!MageShot.visible(caster,center,t)) continue;
            if (id.equals("blinding_flash")) t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,spell.duration()),caster);
            else if (!Battle.apply(caster,t,spell,1,id)) continue;
            if (++affected>=64) break;
        }
        if (affected==0) return false;
        var particles=switch(id) {
            case "blinding_flash" -> net.minecraft.core.particles.ParticleTypes.END_ROD;
            case "shockwave" -> net.minecraft.core.particles.ParticleTypes.CLOUD;
            default -> net.minecraft.core.particles.ParticleTypes.WITCH;
        };
        world.sendParticles(particles,center.x,center.y,center.z,32,radius*.35,.4,radius*.35,.04);
        return true;
    }

    // Reservoir sampling selects uniformly without copying or shuffling the inventory.
    static String choose(Mage mage,LivingEntity target) {
        return choose(mage,target,Set.of());
    }
    static String choose(Mage mage,LivingEntity target,Set<String> rejected) {
        var stack=mage.getMainHandItem();
        if (!(stack.getItem() instanceof Wand)) return null;
        String result=null;
        int count=0;
        for (var id:Wand.bindings(stack)) {
            if (!rejected.contains(id) && usable(mage,target,id) && mage.canPay(RAYS.contains(id) ? mage.spell(id).channelCost(0) : mage.spell(id).cost())
                && mage.getRandom().nextInt(++count)==0) result=id;
        }
        return result;
    }
}
