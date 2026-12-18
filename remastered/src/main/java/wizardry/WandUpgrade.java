package wizardry;

import java.util.*;
import java.util.function.Supplier;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.registries.DeferredItem;

final class WandUpgrade extends Item {
    // Each field occupies two bits. Keep offsets stable across saves.
    enum Kind {
        STORAGE(0), SIPHON(2), CONDENSER(4), RANGE(6), DURATION(8), COOLDOWN(10), BLAST(12), ATTUNEMENT(14), MELEE(16);
        final int shift;
        Kind(int shift) { this.shift=shift; }
        int level(int bits) { return (bits>>>shift)&3; }
        int level(ItemStack stack) { return level(stack.getOrDefault(LEVELS.get(),0)); }
    }
    static final Supplier<DataComponentType<Integer>> LEVELS=Wand.DATA.registerComponentType("upgrades",b->
        b.persistent(Codec.intRange(0,0x3ffff)).networkSynchronized(ByteBufCodecs.VAR_INT));
    static final List<DeferredItem<WandUpgrade>> ITEMS=new ArrayList<>();
    final Kind kind;
    WandUpgrade(Properties props,Kind kind) { super(props); this.kind=kind; }
    static void install() {
        for (var kind:Kind.values())
            ITEMS.add(Wizardry.ITEMS.registerItem(kind.name().toLowerCase(Locale.ROOT)+"_upgrade",p->new WandUpgrade(p,kind)));
        // Scan the ordinary inventory once per interval. The offhand is outside slots 0..35.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post event)->{
            var server=event.getServer();
            if (server.getTickCount()%50!=0) return;
            for (var player:server.getPlayerList().getPlayers()) {
                if (!player.isAlive() || player.isSpectator()) continue;
                var inventory=player.getInventory();
                for (int i=0;i<36;i++) condense(inventory.getItem(i));
                condense(player.getOffhandItem());
            }
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,(LivingDeathEvent event)->{
            if (event.getSource().getEntity() instanceof ServerPlayer p && event.getEntity()!=p && !event.getEntity().hasData(Summons.DATA)) {
                if (siphon(p,p.getMainHandItem()) || siphon(p,p.getOffhandItem())) return;
                for (int i=0;i<9;i++) if (siphon(p,p.getInventory().getItem(i))) return;
            }
        });
        NeoForge.EVENT_BUS.addListener((ItemAttributeModifierEvent e)->{
            var stack=e.getItemStack();
            if (!(stack.getItem() instanceof Wand)) return;
            int level=Kind.MELEE.level(stack);
            if (level==0 || Wand.mana(stack)==0) return;
            e.addModifier(Attributes.ATTACK_DAMAGE,new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,level*2,
                AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND);
            e.addModifier(Attributes.ATTACK_SPEED,new AttributeModifier(Item.BASE_ATTACK_SPEED_ID,-2.4,
                AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND);
        });
    }
    private static void condense(ItemStack stack) {
        if (!(stack.getItem() instanceof Wand)) return;
        int amount=Kind.CONDENSER.level(stack);
        if (amount>0) recharge(stack,amount);
    }

    private static boolean siphon(ServerPlayer p,ItemStack stack) {
        if (!(stack.getItem() instanceof Wand)) return false;
        int level=Kind.SIPHON.level(stack);
        if (level==0 || Wand.mana(stack)>=Wand.capacity(stack)) return false;
        recharge(stack,5*level+p.getRandom().nextInt(5));
        return true;
    }
    static void recharge(ItemStack stack,int amount) {
        int before=Wand.mana(stack);
        int after=Math.min(Wand.capacity(stack),before+amount);
        if (after>before) stack.set(Wand.MANA.get(),after);
    }
    boolean apply(ItemStack stack,ItemStack material) {
        if (!(stack.getItem() instanceof Wand wand) || material.isEmpty() || !material.is(this)) return false;
        int bits=stack.getOrDefault(LEVELS.get(),0);
        int total=0;
        for (var k:Kind.values()) total+=k.level(bits);
        if (kind.level(bits)>=3 || total>=3+2*wand.tier+(wand.element.isEmpty()?3:0)) return false;
        int mana=Wand.mana(stack);
        if (kind==Kind.ATTUNEMENT) {
            var slots=new ArrayList<>(Wand.bindings(stack));
            slots.add("none");
            stack.set(Wand.BINDINGS.get(),List.copyOf(slots));
        }
        stack.set(LEVELS.get(),bits+(1<<kind.shift));
        if (kind==Kind.STORAGE) stack.set(Wand.MANA.get(),mana);
        material.shrink(1);
        return true;
    }

    static int cooldown(ItemStack wand,int ticks) {
        return ticks*(100-15*Kind.COOLDOWN.level(wand))/100;
    }

    // Server thread only. Identity avoids mixing definitions after a registry reload.
    private record Cached(Spell original,int bits,Spell modified) {}
    private static final Cached[] CACHE=new Cached[128];
    private static final String SNAPSHOT="ebwizardry_modifiers";
    static void capture(net.minecraft.world.entity.Entity entity,ServerPlayer player) {
        var wand=player.getMainHandItem();
        if (!(wand.getItem() instanceof Wand)) return;
        int bits=wand.getOrDefault(LEVELS.get(),0)&0x3fc0;
        if (bits!=0) entity.getPersistentData().putInt(SNAPSHOT,bits);
    }
    static Spell resolve(net.minecraft.world.entity.Entity entity,ServerPlayer player,String name) {
        var spell=Magic.lookup(player,name);
        return spell==null ? null : modify(entity.getPersistentData().getIntOr(SNAPSHOT,0),spell);
    }
    static Spell modify(ItemStack wand,Spell s) {
        return modify(wand.getOrDefault(LEVELS.get(),0),s);
    }
    private static Spell modify(int raw,Spell s) {
        int bits=raw&0x3fc0;
        if (bits==0) return s;
        int index=(System.identityHashCode(s)^(bits>>>6)) & (CACHE.length-1);
        var cached=CACHE[index];
        if (cached!=null && cached.original==s && cached.bits==bits) return cached.modified;
        var modified=compute(bits,s);
        CACHE[index]=new Cached(s,bits,modified);
        return modified;
    }
    private static Spell compute(int bits,Spell s) {
        float range=1+Kind.RANGE.level(bits)*.25f;
        float duration=1+Kind.DURATION.level(bits)*.25f;
        float blast=1+Kind.BLAST.level(bits)*.25f;
        var special=s.special();
        if (duration!=1 || blast!=1) {
            var params=new HashMap<>(special.parameters());
            params.replaceAll((key,value)->key.endsWith("duration") || key.endsWith("lifetime") ? value*duration :
                key.endsWith("radius") ? value*blast : value);
            special=new Spell.Special(special.chain(),special.chance(),special.bolts(),Math.round(special.lifetime()*duration),
                special.count(),special.radius(),special.strength(),special.npc(),Map.copyOf(params));
        }
        var flight=s.projectile();
        if (flight.isPresent() && flight.get().burst().isPresent()) {
            var f=flight.get();
            var b=f.burst().get();
            var burst=new Burst(b.kind(),Math.round(b.radius()*blast),b.splash(),b.limit(),Math.round(b.duration()*duration),
                b.strength(),b.shards());
            flight=Optional.of(new Flight(f.lifetime(),f.gravity(),f.maxHits(),f.push(),f.impact(),f.strength(),Optional.of(burst),f.seeking(),f.disc()));
        }
        var effects=s.effects();
        if (duration!=1 && !effects.isEmpty())
            effects=effects.stream().map(b->new Boon(b.effect(),Math.round(b.ticks()*duration),b.amplifier())).toList();
        var u=s.utility();
        if (u!=Utility.EMPTY) u=new Utility(u.hunger(),u.saturation(),u.horizontal(),u.vertical(),u.evade(),
            Math.round(u.radius()*blast),u.repulsion(),u.chargeSpeed(),Math.round(u.duration()*duration),
            u.knockback(),u.critical(),u.playerDuration(),u.interval(),u.targets(),u.splash(),Math.round(u.secondaryRange()*range));
        int cooldown=s.cooldown()*(100-15*Kind.COOLDOWN.level(bits))/100;
        return new Spell(s.cost(),cooldown,Math.round(s.range()*range),s.damage(),s.burn(),
            Math.round(s.duration()*duration),s.health(),s.tier(),s.charge(),s.element(),effects,flight,u,
            s.healFactor(),s.undeadMultiplier(),special);
    }
}
