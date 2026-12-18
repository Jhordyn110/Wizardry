package wizardry;

import java.util.Map;
import java.util.Comparator;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.item.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

final class Army {
    private static final Map<String,EntityType<? extends Mob>> LEGACY=new java.util.HashMap<>(Map.of(
        "summon_zombie",EntityTypes.ZOMBIE,"summon_skeleton",EntityTypes.SKELETON,
        "summon_wither_skeleton",EntityTypes.WITHER_SKELETON,"summon_skeleton_legion",EntityTypes.SKELETON,
        "spider_swarm",EntityTypes.CAVE_SPIDER,"silverfish_swarm",EntityTypes.SILVERFISH,
        "vex_swarm",EntityTypes.VEX,"summon_iron_golem",EntityTypes.IRON_GOLEM));
    static {
        LEGACY.put("summon_spirit_horse",EntityTypes.HORSE);
        LEGACY.put("summon_spirit_wolf",EntityTypes.WOLF);
        LEGACY.put("decoy",EntityTypes.HUSK);
    }

    static final Map<String,EntityType<? extends Mob>> TYPES=new java.util.LinkedHashMap<>();

    static Mob create(String name,ServerPlayer player,int number) {
        var type=TYPES.get(name);
        if (player.getOffhandItem().is(Minions.CHARM.get())) {
            if (name.equals("summon_zombie")) type=Minions.HUSK_MINION.get();
            if (name.equals("summon_skeleton") || name.equals("summon_skeleton_legion")) type=Minions.STRAY_MINION.get();
        }
        Mob mob=type.create(player.level(),EntitySpawnReason.MOB_SUMMONED);
        mob.getPersistentData().putString("ebwizardry_spell",name);
        mob.setCanPickUpLoot(false);
        switch (name) {
            case "summon_skeleton_legion" -> {
                mob.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.CHAINMAIL_HELMET));
                mob.setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.CHAINMAIL_CHESTPLATE));
                mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(number%2==0 ? Items.BOW : Items.IRON_SWORD));
            }
            case "summon_skeleton" -> mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.BOW));
            case "summon_wither_skeleton" -> mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STONE_SWORD));
            case "vex_swarm" -> mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));
        }
        for (var slot:EquipmentSlot.values()) mob.setDropChance(slot,0);
        return mob;
    }

    private static boolean bound(Entity entity) {
        return entity instanceof Mob && entity.hasData(Summons.DATA) &&
            (TYPES.containsValue(entity.getType()) || entity.getType()==Minions.STRAY_MINION.get()
                || entity.getType()==Minions.HUSK_MINION.get() || LEGACY.containsValue(entity.getType()));
    }

    static void install() {
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((EntityJoinLevelEvent e)->{
            if (!(e.getLevel() instanceof ServerLevel) || !bound(e.getEntity())) return;
            var mob=(Mob)e.getEntity();
            mob.targetSelector.removeAllGoals(g->true);
            if (mob instanceof net.minecraft.world.entity.monster.Silverfish || mob instanceof net.minecraft.world.entity.monster.spider.CaveSpider) {
                mob.goalSelector.removeAllGoals(g->true);
                mob.goalSelector.addGoal(1,new MeleeAttackGoal((PathfinderMob)mob,1,true));
            }
        });
        bus.addListener((LivingDropsEvent e)->{ if (bound(e.getEntity())) e.setCanceled(true); });
        bus.addListener((LivingExperienceDropEvent e)->{ if (bound(e.getEntity())) e.setCanceled(true); });
        bus.addListener((EntityMobGriefingEvent e)->{ if (bound(e.getEntity())) e.setCanGrief(false); });
        bus.addListener((LivingConversionEvent.Pre e)->{ if (bound(e.getEntity())) e.setCanceled(true); });
        bus.addListener((LivingChangeTargetEvent e)->{
            if (!bound(e.getEntity()) || e.getNewAboutToBeSetTarget()==null) return;
            var mob=(Mob)e.getEntity();
            if (mob.level() instanceof ServerLevel level && (!(level.getEntity(mob.getData(Summons.DATA).owner()) instanceof ServerPlayer p)
                || !Summons.enemy(p,mob,e.getNewAboutToBeSetTarget()))) e.setCanceled(true);
        });
        bus.addListener((ProjectileImpactEvent e)->{
            if (e.getProjectile().getOwner() instanceof Mob mob && bound(mob)
                && mob.level() instanceof ServerLevel level && e.getRayTraceResult() instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity victim && (!(level.getEntity(mob.getData(Summons.DATA).owner()) instanceof ServerPlayer p)
                || !Burst.canHit(p,victim))) e.setCanceled(true);
        });
        bus.addListener((LivingDamageEvent.Post e)->{
            if (e.getSource().getDirectEntity() instanceof Mob mob && bound(mob)
                && mob.getPersistentData().getStringOr("ebwizardry_spell","").equals("summon_ice_giant"))
                e.getEntity().addEffect(new MobEffectInstance(Wizardry.CHILL,300,0));
        });
        bus.addListener((EntityTickEvent.Pre e)->{
            if (!(e.getEntity().level() instanceof ServerLevel level) || !bound(e.getEntity())) return;
            var mob=(Mob)e.getEntity();
            var bond=mob.getData(Summons.DATA);
            if (level.getGameTime()>=bond.expires() || !(level.getEntity(bond.owner()) instanceof ServerPlayer p) || !p.isAlive()) {
                if (mob instanceof Phoenix) level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,
                    mob.getX(),mob.getY()+.8,mob.getZ(),15,.3,.6,.3,.04);
                mob.discard();
                return;
            }
            var id=mob.getPersistentData().getStringOr("ebwizardry_spell","");
            if (id.equals("decoy") || mob instanceof Phoenix) return;
            if (id.startsWith("summon_spirit_") && !p.getPersistentData().getStringOr(id,"").equals(mob.getStringUUID())) {
                mob.discard();
                return;
            }
            if (id.equals("summon_spirit_horse")) return;
            var target=mob.getTarget();
            if (target!=null && !Summons.enemy(p,mob,target)) mob.setTarget(null);
            if (mob.isNoAi() || mob.getTarget()!=null || (mob.tickCount+mob.getId())%10!=0) return;
            var nearest=level.getEntitiesOfClass(LivingEntity.class,mob.getBoundingBox().inflate(16),
                t->Summons.enemy(p,mob,t) && mob.hasLineOfSight(t)).stream()
                .min(Comparator.comparingDouble(t->mob.distanceToSqr(t)));
            nearest.ifPresent(mob::setTarget);
        });
    }
}
