package wizardry;

import com.mojang.serialization.MapCodec;
import java.util.*;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.*;

final class Remnant extends Vex {
    static final DeferredHolder<EntityType<?>,EntityType<Remnant>> TYPE=Summons.TYPES.register("remnant",id ->
        EntityType.Builder.of(Remnant::new,MobCategory.MONSTER).sized(.8f,.8f)
            .build(ResourceKey.create(Registries.ENTITY_TYPE,id)));
    private static final int[] COLORS={0xff5714,0x71dfff,0xffef48,0xa145e0,0x69d145,0xb880ff,0xffedc8};
    private static final EntityDataAccessor<Integer> SCHOOL=SynchedEntityData.defineId(Remnant.class,EntityDataSerializers.INT);
    static final List<DeferredItem<Item>> DUST=new ArrayList<>();

    static void install(IEventBus bus) {
        for (var school:Mage.School.values()) if (school!=Mage.School.MAGIC)
            DUST.add(Wizardry.ITEMS.registerSimpleItem("spectral_dust_"+school.name().toLowerCase(Locale.ROOT)));
        Wizardry.ITEMS.registerItem("remnant_spawn_egg",p->new SpawnEggItem(p.spawnEgg(TYPE.get())));
        bus.addListener((EntityAttributeCreationEvent e)->e.put(TYPE.get(),Vex.createAttributes()
            .add(Attributes.MAX_HEALTH,16).add(Attributes.ATTACK_DAMAGE,4).build()));
        var functions=DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE,"ebwizardry");
        functions.register("spectral_dust",()->Dust.CODEC);
        functions.register(bus);
    }

    private static final class Dust implements LootItemFunction {
        static final MapCodec<Dust> CODEC=MapCodec.unit(new Dust());
        @Override public MapCodec<Dust> codec() { return CODEC; }
        @Override public ItemStack apply(ItemStack stack,LootContext context) {
            return context.getOptional(LootContextParams.THIS_ENTITY) instanceof Remnant r ?
                new ItemStack(DUST.get(r.element()).get(),stack.getCount()) : ItemStack.EMPTY;
        }
    }

    Remnant(EntityType<? extends Remnant> type,Level level) {
        super(type,level);
        xpReward=8;
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(SCHOOL,0);
    }
    int element() { return entityData.get(SCHOOL); }
    @Override protected void populateDefaultEquipmentSlots(RandomSource random,DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
    }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor world,DifficultyInstance difficulty,
            EntitySpawnReason reason,SpawnGroupData group) {
        var result=super.finalizeSpawn(world,difficulty,reason,group);
        entityData.set(SCHOOL,random.nextInt(COLORS.length));
        setBoundOrigin(blockPosition());
        return result;
    }
    @Override protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Element",element()+1);
    }
    @Override protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        entityData.set(SCHOOL,Math.clamp(in.getIntOr("Element",1),1,COLORS.length)-1);
    }
    @Override public boolean hurtServer(ServerLevel world,DamageSource source,float amount) {
        if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)) amount*=.25f;
        return super.hurtServer(world,source,amount);
    }
    @Override public void tick() {
        super.tick();
        if (level().isClientSide()) {
            var dust=new DustParticleOptions(COLORS[element()],.65f);
            for (int i=0;i<(deathTime>0 ? 8:1);i++)
                level().addParticle(dust,getRandomX(.65),getRandomY(),getRandomZ(.65),0,.02,0);
        }
    }
}
