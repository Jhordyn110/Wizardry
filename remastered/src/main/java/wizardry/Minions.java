package wizardry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.skeleton.*;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.monster.zombie.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.*;

final class Minions {
    static final DeferredHolder<EntityType<?>,EntityType<MagicSlime>> MAGIC_SLIME=type("magic_slime",MagicSlime::new,EntityTypes.SLIME);
    static final DeferredItem<Item> CHARM=Wizardry.ITEMS.registerSimpleItem("charm_minion_variants",()->new Item.Properties().stacksTo(1));
    private static <T extends Mob> DeferredHolder<EntityType<?>,EntityType<T>> type(
        String name,EntityType.EntityFactory<T> factory,EntityType<?> base) {
        return Summons.TYPES.register(name,id->EntityType.Builder.of(factory,MobCategory.CREATURE)
            .sized(base.getWidth(),base.getHeight()).noLootTable().build(ResourceKey.create(Registries.ENTITY_TYPE,id)));
    }
    static final DeferredHolder<EntityType<?>,EntityType<Zombie>> ZOMBIE_MINION=type("zombie_minion",Zombie::new,EntityTypes.ZOMBIE);
    static final DeferredHolder<EntityType<?>,EntityType<Husk>> HUSK_MINION=type("husk_minion",Husk::new,EntityTypes.HUSK);
    static final DeferredHolder<EntityType<?>,EntityType<Skeleton>> SKELETON_MINION=type("skeleton_minion",Skeleton::new,EntityTypes.SKELETON);
    static final DeferredHolder<EntityType<?>,EntityType<Stray>> STRAY_MINION=type("stray_minion",Stray::new,EntityTypes.STRAY);
    static final DeferredHolder<EntityType<?>,EntityType<WitherSkeleton>> WITHER_SKELETON_MINION=type("wither_skeleton_minion",WitherSkeleton::new,EntityTypes.WITHER_SKELETON);
    static final DeferredHolder<EntityType<?>,EntityType<CaveSpider>> SPIDER_MINION=type("spider_minion",CaveSpider::new,EntityTypes.CAVE_SPIDER);
    static final DeferredHolder<EntityType<?>,EntityType<Silverfish>> SILVERFISH_MINION=type("silverfish_minion",Silverfish::new,EntityTypes.SILVERFISH);
    static final DeferredHolder<EntityType<?>,EntityType<Vex>> VEX_MINION=type("vex_minion",Vex::new,EntityTypes.VEX);
    static final DeferredHolder<EntityType<?>,EntityType<Wolf>> SPIRIT_WOLF=type("spirit_wolf",Wolf::new,EntityTypes.WOLF);
    static final DeferredHolder<EntityType<?>,EntityType<Horse>> SPIRIT_HORSE=type("spirit_horse",Horse::new,EntityTypes.HORSE);
    static final DeferredHolder<EntityType<?>,EntityType<IronGolem>> SPECTRAL_GOLEM=type("spectral_golem",IronGolem::new,EntityTypes.IRON_GOLEM);
    static final DeferredHolder<EntityType<?>,EntityType<Decoy>> DECOY=type("decoy",Decoy::new,EntityTypes.HUSK);

    static void install(IEventBus bus) {
        bus.addListener((EntityAttributeCreationEvent e)->{
            e.put(MAGIC_SLIME.get(),DefaultAttributes.getSupplier(EntityTypes.SLIME));
            e.put(ZOMBIE_MINION.get(),DefaultAttributes.getSupplier(EntityTypes.ZOMBIE));
            Army.TYPES.put("summon_zombie",ZOMBIE_MINION.get());
            e.put(HUSK_MINION.get(),DefaultAttributes.getSupplier(EntityTypes.HUSK));
            e.put(SKELETON_MINION.get(),DefaultAttributes.getSupplier(EntityTypes.SKELETON));
            Army.TYPES.put("summon_skeleton",SKELETON_MINION.get());
            e.put(STRAY_MINION.get(),DefaultAttributes.getSupplier(EntityTypes.STRAY));
            e.put(WITHER_SKELETON_MINION.get(),DefaultAttributes.getSupplier(EntityTypes.WITHER_SKELETON));
            Army.TYPES.put("summon_wither_skeleton",WITHER_SKELETON_MINION.get());
            e.put(SPIDER_MINION.get(),DefaultAttributes.getSupplier(EntityTypes.CAVE_SPIDER));
            Army.TYPES.put("spider_swarm",SPIDER_MINION.get());
            e.put(SILVERFISH_MINION.get(),DefaultAttributes.getSupplier(EntityTypes.SILVERFISH));
            Army.TYPES.put("silverfish_swarm",SILVERFISH_MINION.get());
            e.put(VEX_MINION.get(),DefaultAttributes.getSupplier(EntityTypes.VEX));
            Army.TYPES.put("vex_swarm",VEX_MINION.get());
            e.put(SPIRIT_WOLF.get(),DefaultAttributes.getSupplier(EntityTypes.WOLF));
            Army.TYPES.put("summon_spirit_wolf",SPIRIT_WOLF.get());
            e.put(SPIRIT_HORSE.get(),DefaultAttributes.getSupplier(EntityTypes.HORSE));
            Army.TYPES.put("summon_spirit_horse",SPIRIT_HORSE.get());
            e.put(SPECTRAL_GOLEM.get(),DefaultAttributes.getSupplier(EntityTypes.IRON_GOLEM));
            Army.TYPES.put("summon_iron_golem",SPECTRAL_GOLEM.get());
            e.put(DECOY.get(),DefaultAttributes.getSupplier(EntityTypes.HUSK));
            Army.TYPES.put("decoy",DECOY.get());
            Army.TYPES.put("summon_skeleton_legion",SKELETON_MINION.get());
        });
    }

    static final class Decoy extends Husk {
        Decoy(EntityType<? extends Decoy> type,Level level) { super(type,level); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));
            goalSelector.addGoal(1,new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this,1));
            goalSelector.addGoal(2,new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this,LivingEntity.class,6));
            goalSelector.addGoal(3,new net.minecraft.world.entity.ai.goal.RandomLookAroundGoal(this));
        }
    }
}
