package wizardry;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.level.storage.*;

final class WizardShop implements Merchant {
    private final Mage mage;
    private Player customer;
    private MerchantOffers offers;
    private int reset;

    WizardShop(Mage mage) { this.mage=mage; }

    boolean open(ServerPlayer player,ItemStack held) {
        if (customer!=null || mage instanceof Mage.Evil || mage.getTarget()!=null || !mage.isAlive()
            || player.isSpectator() || !player.isAlive() || !player.isWithinEntityInteractionRange(mage,1)
            || !mage.hasLineOfSight(player) || mage.hostileTo(player) || player.containerMenu!=player.inventoryMenu) return false;
        if (offers==null) {
            offers=new MerchantOffers();
            offers.add(buyBook(Wizardry.BOOKS.get("magic_missile").get(),0,7));
            for (int i=0;i<3;i++) addOffer();
        }
        // The modern merchant validates a specific item, unlike the legacy metadata wildcard.
        if (held.getItem() instanceof SpellBook book && Wizardry.BOOKS.containsKey(book.spell))
            offers.set(0,buyBook(book,offers.getFirst().getUses(),offers.getFirst().getMaxUses()));
        customer=player;
        openTradingScreen(player,mage.getDisplayName(),1);
        if (player.containerMenu instanceof MerchantMenu) return true;
        customer=null;
        return false;
    }
    private static MerchantOffer buyBook(Item book,int uses,int max) {
        return new MerchantOffer(new ItemCost(book),Optional.empty(),new ItemStack(Wizardry.CRYSTAL.get(),5),uses,max,0,0);
    }
    private static final Mage.School[] SCHOOLS=Mage.School.values();

    private boolean sold(Item item) {
        for (var offer:offers) if (offer.getResult().is(item)) return true;
        return false;
    }

    Item select(int tier,int roll) {
        var rng=mage.getRandom();
        var school=mage.school();
        boolean specialist=school!=Mage.School.MAGIC;
        if (roll<(tier==0 ? 4:5)) {
            var pool=new ArrayList<SpellBook>();
            var preferred=new ArrayList<SpellBook>();
            for (var entry:Wizardry.BOOKS.entrySet()) {
                var spell=mage.spell(entry.getKey());
                var book=entry.getValue().get();
                if (spell==null || spell.tier()!=tier || sold(book)) continue;
                pool.add(book);
                if (specialist && school.name().equalsIgnoreCase(spell.element())) preferred.add(book);
            }
            if (tier==3 || (!preferred.isEmpty() && rng.nextInt(4)>0)) pool=preferred;
            if (!pool.isEmpty()) return pool.get(rng.nextInt(pool.size()));
        }
        if (roll<6) {
            var element=specialist && rng.nextInt(4)>0 ? school :
                tier==3 ? Mage.School.MAGIC : SCHOOLS[rng.nextInt(SCHOOLS.length)];
            return MageSpells.wandItem(element,tier);
        }
        if (tier==2 && roll>=8) return WandUpgrade.ITEMS.get(rng.nextInt(WandUpgrade.ITEMS.size())).get();
        if (tier==1 && roll>=8) {
            if (roll>=10) return Wizardry.IDENTIFY.get();
            var element=specialist && rng.nextInt(4)>0 ? school : SCHOOLS[rng.nextInt(SCHOOLS.length)];
            return WizardArmour.piece(element,rng.nextInt(4));
        }
        return switch(tier) {
            case 1 -> Wizardry.FIRST.get();
            case 2 -> Wizardry.SECOND.get();
            case 3 -> Wizardry.THIRD.get();
            default -> throw new IllegalArgumentException("novice tome");
        };
    }

    static MerchantOffer sale(Item item,int tier,boolean gold,net.minecraft.util.RandomSource rng) {
        int price=(8+tier*16+rng.nextInt(9))/(gold ? 3:6);
        var extra=tier==3 ? new ItemCost(Wizardry.ASTRAL.get()) : new ItemCost(Wizardry.CRYSTAL.get(),tier*3+1+rng.nextInt(4));
        return new MerchantOffer(new ItemCost(gold ? Items.GOLD_INGOT : Items.EMERALD,price),Optional.of(extra),
            new ItemStack(item),7,0,0);
    }

    private void addOffer() {
        if (offers.size()>=12) return;
        var rng=mage.getRandom();
        double chance=.5+.04*Math.max(0,offers.size()-4);
        for (int attempt=0;attempt<24;attempt++) {
            int tier=0;
            while (tier<3 && rng.nextDouble()<chance*(tier==2 ? .6:1)) tier++;
            int roll=tier==0 ? rng.nextInt(5) : tier==3 && mage.school()==Mage.School.MAGIC
                ? 5+rng.nextInt(3) : rng.nextInt(tier==3 ? 8:12);
            Item item=select(tier,roll);
            if (sold(item)) continue;
            offers.add(sale(item,tier,rng.nextBoolean(),rng));
            return;
        }
        for (var book:Wizardry.BOOKS.values()) {
            var spell=mage.spell(book.get().spell);
            if (spell!=null && spell.tier()<3 && !sold(book.get())) {
                offers.add(sale(book.get(),spell.tier(),rng.nextBoolean(),rng));
                return;
            }
        }
    }

    void restock() {
        var rng=mage.getRandom();
        for (int i=0;i<offers.size();i++) {
            var offer=offers.get(i);
            if (offer.isOutOfStock()) {
                int extra=2+rng.nextInt(6)+rng.nextInt(6);
                offers.set(i,new MerchantOffer(offer.getItemCostA(),offer.getItemCostB(),offer.getResult().copy(),
                    offer.getUses(),offer.getMaxUses()+extra,0,0));
            }
        }
        addOffer();
        mage.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION,200));
    }
    void tick() {
        if (customer!=null) {
            if (!stillValid(customer) || !(customer.containerMenu instanceof MerchantMenu)) customer=null;
        } else if (reset>0 && --reset==0 && offers!=null) {
            restock();
        }
    }
    void save(ValueOutput out) {
        if (offers!=null) {
            out.store("Offers",MerchantOffers.CODEC,offers);
            out.putInt("TradeReset",reset);
        }
    }
    void load(ValueInput in) {
        offers=in.read("Offers",MerchantOffers.CODEC).filter(o->!o.isEmpty()).orElse(null);
        reset=Math.clamp(in.getIntOr("TradeReset",0),0,40);
    }
    @Override public boolean stillValid(Player player) {
        return customer==player && mage.isAlive() && player.isAlive() && mage.getTarget()==null
            && !player.isSpectator() && !mage.hostileTo(player) && player.level()==mage.level() && !player.isRemoved() && mage.hasLineOfSight(player)
            && player.isWithinEntityInteractionRange(mage,4);
    }
    @Override public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        if (mage.getRandom().nextInt(5)>0) reset=40;
        if (customer instanceof ServerPlayer p && offer.getResult().getItem() instanceof SpellBook book) {
            Study.discover(p,book.spell);
        }
    }
    @Override public Player getTradingPlayer() { return customer; }
    @Override public void setTradingPlayer(Player p) { customer=p; }
    @Override public MerchantOffers getOffers() { return offers==null ? new MerchantOffers():offers; }
    @Override public void overrideOffers(MerchantOffers replacement) { offers=replacement; }
    @Override public void notifyTradeUpdated(ItemStack stack) {
        if (customer!=null && !stack.isEmpty()) mage.playSound(SoundEvents.VILLAGER_YES,.5f,1);
    }
    @Override public boolean isClientSide() { return mage.level().isClientSide(); }
    @Override public boolean showProgressBar() { return false; }
    @Override public int getVillagerXp() { return 0; }
    @Override public void overrideXp(int ignored) { /* No villager advancement track. */ }
    @Override public SoundEvent getNotifyTradeSound() { return SoundEvents.VILLAGER_YES; }
}
