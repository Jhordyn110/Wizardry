package wizardry;

import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.equipment.*;
import net.neoforged.neoforge.registries.DeferredItem;

final class WizardArmour extends Item {
    private static final ArmorType[] SLOTS={ArmorType.HELMET,ArmorType.CHESTPLATE,ArmorType.LEGGINGS,ArmorType.BOOTS};
    static final List<DeferredItem<WizardArmour>> ITEMS=new ArrayList<>();
    final ArmorType slot;
    final String school;
    private final ItemAttributeModifiers protection;

    static void install() {
        String[] parts={"hat","robe","leggings","boots"};
        for (var element:Mage.School.values()) {
            String name=element.name().toLowerCase(Locale.ROOT);
            String suffix=element==Mage.School.MAGIC ? "" : "_"+name;
            var silk=new ArmorMaterial(15,Map.of(ArmorType.HELMET,2,ArmorType.CHESTPLATE,5,
                ArmorType.LEGGINGS,4,ArmorType.BOOTS,2),15,SoundEvents.ARMOR_EQUIP_LEATHER,0,0,
                Wizardry.CRYSTALS,ResourceKey.create(EquipmentAssets.ROOT_ID,Magic.id("wizard_armour"+suffix)));
            for (int i=0;i<4;i++) {
                var slot=SLOTS[i];
                ITEMS.add(Wizardry.ITEMS.registerItem("wizard_"+parts[i]+suffix,p->new WizardArmour(p,silk,slot,name)));
            }
        }
    }
    WizardArmour(Properties properties,ArmorMaterial silk,ArmorType slot,String school) {
        super(properties.durability(slot.getDurability(silk.durability())).attributes(silk.createAttributes(slot))
            .enchantable(silk.enchantmentValue()).component(DataComponents.EQUIPPABLE,
                Equippable.builder(slot.getSlot()).setEquipSound(silk.equipSound()).setAsset(silk.assetId()).build()));
        this.slot=slot;
        this.school=school;
        this.protection=silk.createAttributes(slot);
    }
    static WizardArmour piece(Mage.School school,int index) { return ITEMS.get(school.ordinal()*4+index).get(); }

    // The original uses wear as a mana counter. A drained piece stays equipped without defence.
    @Override public <T extends LivingEntity> int damageItem(ItemStack stack,int amount,T owner,Consumer<ItemStack> broken) {
        if (amount>0 && !(owner instanceof ServerPlayer p && p.isCreative())) {
            int wear=Math.min(stack.getMaxDamage(),stack.getDamageValue()+amount);
            stack.setDamageValue(wear);
            if (wear==stack.getMaxDamage()) stack.set(DataComponents.ATTRIBUTE_MODIFIERS,ItemAttributeModifiers.EMPTY);
        }
        return 0;
    }
    @Override public InteractionResult useOn(UseOnContext ctx) {
        if (ctx.getHand()!=InteractionHand.MAIN_HAND || !ctx.getLevel().getBlockState(ctx.getClickedPos()).is(Wizardry.TABLE.get()))
            return InteractionResult.PASS;
        var stack=ctx.getItemInHand();
        var player=ctx.getPlayer();
        if (player==null || player.isSpectator() || stack.getDamageValue()==0 || !player.getOffhandItem().is(Wizardry.CRYSTALS))
            return InteractionResult.FAIL;
        if (player instanceof ServerPlayer p) {
            stack.setDamageValue(Math.max(0,stack.getDamageValue()-100));
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS,protection);
            p.getOffhandItem().consume(1,p);
        }
        return InteractionResult.SUCCESS;
    }
    static int cost(ServerPlayer p,Spell spell,boolean channel,int elapsed) {
        if (channel && elapsed%10!=0) return 0;
        int pieces=0;
        for (var slot:SLOTS) {
            var stack=p.getItemBySlot(slot.getSlot());
            if (stack.getItem() instanceof WizardArmour armour && armour.slot==slot && armour.school.equals(spell.element())) pieces++;
        }
        int total=spell.cost()*(10-pieces)/10;
        return Battle.cost(p,channel ? Spell.channelCost(total,elapsed) : total);
    }
}
