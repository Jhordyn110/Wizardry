package wizardry;

import java.util.*;
import java.util.function.Supplier;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

final class Gear extends Item {
    static final Supplier<DataComponentType<Long>> END=Wand.DATA.registerComponentType("expiry",b->
        b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));
    static final Supplier<DataComponentType<String>> BUFF=Wand.DATA.registerComponentType("imbuement",b->
        b.persistent(Codec.string(1,32)).networkSynchronized(ByteBufCodecs.stringUtf8(32)));
    static final Map<String,Supplier<Gear>> ITEMS=new HashMap<>();
    static final Map<EquipmentSlot,String> SUIT=Map.of(EquipmentSlot.HEAD,"helmet",EquipmentSlot.CHEST,"chestplate",
        EquipmentSlot.LEGS,"leggings",EquipmentSlot.FEET,"boots");
    final String kind;
    Gear(String id,Properties props) {
        super(switch(id) {
            case "spirit_saddle" -> props.stacksTo(1).component(net.minecraft.core.component.DataComponents.EQUIPPABLE,Equippable.saddle());
            case "spectral_pickaxe" -> props.pickaxe(ToolMaterial.IRON,1,-2.8f);
            case "spectral_sword" -> props.sword(ToolMaterial.IRON,3,-2.4f);
            case "flaming_axe","frost_axe" -> props.axe(ToolMaterial.IRON,5,-3);
            case "flamecatcher","spectral_bow" -> props.stacksTo(1);
            default -> props.humanoidArmor(ArmorMaterials.IRON,ArmorType.valueOf(id.substring(9).toUpperCase(Locale.ROOT)));
        });
        kind=id;
    }
    static void install() {
        for (var id:"spirit_saddle spectral_sword spectral_pickaxe spectral_bow spectral_helmet spectral_chestplate spectral_leggings spectral_boots flaming_axe frost_axe flamecatcher".split(" "))
            ITEMS.put(id,Wizardry.ITEMS.registerItem(id,p->new Gear(id,p)));
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent e)->{
            if (!(e.getSource().getEntity() instanceof ServerPlayer p)) return;
            var direct=e.getSource().getDirectEntity();
            var stack=direct==p ? p.getMainHandItem() : direct instanceof AbstractArrow arrow ? arrow.getWeaponItem() : null;
            if (stack==null || stack.getOrDefault(END.get(),0L)<=p.level().getGameTime()) return;
            var t=e.getEntity();
            String buff=stack.getOrDefault(BUFF.get(),"");
            if (stack.getItem() instanceof Gear g && (g.kind.endsWith("_axe") || g.kind.equals("flamecatcher"))) buff=g.kind;
            if (buff.isEmpty()) return;
            if (!Burst.canHit(p,t)) { e.setCanceled(true); return; }
            switch(buff) {
                case "flaming_weapon" -> t.igniteForSeconds(4);
                case "imbue_weapon" -> e.setAmount(e.getAmount()+3);
                case "frost_axe","freezing_weapon" -> t.addEffect(new net.minecraft.world.effect.MobEffectInstance(Wizardry.CHILL,100));
                case "flamecatcher","flaming_axe" -> {
                    var spell=Magic.lookup(p,buff);
                    if (spell==null) return;
                    if (buff.equals("flamecatcher")) e.setAmount(spell.damage());
                    t.igniteForSeconds(spell.burn());
                }
            }
        });
    }

    static ItemStack make(String kind,long end) {
        var item=new ItemStack(ITEMS.get(kind).get());
        item.set(END.get(),end);
        return item;
    }
    static boolean cast(ServerPlayer p,Spell s,float power,String name) {
        long now=p.level().getGameTime();
        long end=now+(long)s.param("item_lifetime");
        if (name.equals("conjure_armour")) {
            boolean added=false;
            for (var entry:SUIT.entrySet()) if (p.getItemBySlot(entry.getKey()).isEmpty()) {
                p.setItemSlot(entry.getKey(),make("spectral_"+entry.getValue(),end));
                added=true;
            }
            return added;
        }
        if (name.endsWith("_weapon")) {
            for (int i=-1;i<9;i++) {
                var stack=i<0 ? p.getOffhandItem() : p.getInventory().getItem(i);
                if (!(stack.is(net.minecraft.tags.ItemTags.SWORDS) || stack.getItem() instanceof BowItem)) continue;
                if (stack.getItem() instanceof Gear || stack.getOrDefault(END.get(),0L)>now) continue;
                stack.set(END.get(),now+s.duration());
                stack.set(BUFF.get(),name);
                return true;
            }
            return false;
        }
        if (end<=now || p.getInventory().getFreeSlot()<0) return false;
        var stack=make(name.replace("conjure_","spectral_"),end);
        if (name.equals("flamecatcher")) stack.set(Wand.XP.get(),(int)s.param("shot_count"));
        return p.getInventory().add(stack);
    }
    @Override public void inventoryTick(ItemStack stack,ServerLevel level,Entity owner,EquipmentSlot slot) {
        if (kind.equals("spirit_saddle") && !(owner instanceof net.minecraft.world.entity.animal.equine.AbstractHorse && owner.hasData(Summons.DATA)) || stack.getOrDefault(END.get(),0L)<=level.getGameTime()) stack.setCount(0);
    }
    @Override public InteractionResult use(Level level,Player user,InteractionHand hand) {
        if (!kind.equals("flamecatcher") && !kind.equals("spectral_bow")) return super.use(level,user,hand);
        var item=user.getItemInHand(hand);
        if (item.getOrDefault(END.get(),0L)<=level.getGameTime() || user.getCooldowns().isOnCooldown(item)) return InteractionResult.FAIL;
        if (user instanceof ServerPlayer p) {
            int shots=item.getOrDefault(Wand.XP.get(),1);
            if (shots<=0) return InteractionResult.FAIL;
            var arrow=new Arrow(level,p,new ItemStack(net.minecraft.world.item.Items.ARROW),item.copy());
            arrow.pickup=AbstractArrow.Pickup.DISALLOWED;
            arrow.shoot(p.getLookAngle().x,p.getLookAngle().y,p.getLookAngle().z,3,1);
            if (!p.level().addFreshEntity(arrow)) return InteractionResult.FAIL;
            p.getCooldowns().addCooldown(item,20);
            if (kind.equals("flamecatcher")) {
                if (shots==1) item.setCount(0); else item.set(Wand.XP.get(),shots-1);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
