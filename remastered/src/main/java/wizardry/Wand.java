package wizardry;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredRegister;

final class Wand extends Item {
    static final DeferredRegister.DataComponents DATA =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, "ebwizardry");
    final String element;
    final int tier;
    final int capacity;
    static final java.util.function.Supplier<net.minecraft.core.component.DataComponentType<java.util.List<String>>> BINDINGS =
        DATA.registerComponentType("bindings", b -> b.persistent(Codec.string(1,256).listOf(5,8))
            .networkSynchronized(ByteBufCodecs.stringUtf8(256).apply(ByteBufCodecs.list(8))));
    static final java.util.function.Supplier<net.minecraft.core.component.DataComponentType<Integer>> XP =
        DATA.registerComponentType("progression", b -> b.persistent(Codec.intRange(0,1000000)).networkSynchronized(ByteBufCodecs.VAR_INT));
    static final String[] SLOTS = {"magic_missile", "fireball", "frost_ray", "heal", "blink"};
    static final java.util.function.Supplier<net.minecraft.core.component.DataComponentType<Integer>> MANA =
        DATA.registerComponentType("mana", b -> b.persistent(Codec.intRange(0, 3625)).networkSynchronized(ByteBufCodecs.VAR_INT));
    static final java.util.function.Supplier<net.minecraft.core.component.DataComponentType<Integer>> SLOT =
        DATA.registerComponentType("slot", b -> b.persistent(Codec.intRange(0, 7)).networkSynchronized(ByteBufCodecs.VAR_INT));

    Wand(Properties properties) {
        this(properties,1,1000);
    }

    Wand(Properties properties, int tier, int capacity) {
        this(properties,tier,capacity,"");
    }

    float potency(String school) {
        return !element.isEmpty() && element.equals(school) ? 1f + (tier+1)*.15f : 1f;
    }

    Wand(Properties properties, int tier, int capacity, String element) {
        super(properties.stacksTo(1));
        this.element = element;
        this.tier = tier;
        this.capacity = capacity;
    }

    static int capacity(ItemStack stack) {
        return Math.round(((Wand)stack.getItem()).capacity*(1+.15f*WandUpgrade.Kind.STORAGE.level(stack)));
    }

    static java.util.List<String> bindings(ItemStack stack) {
        var slots=stack.getOrDefault(BINDINGS.get(), ((Wand)stack.getItem()).tier == 0
            ? java.util.List.of("magic_missile","heal","none","none","none") : java.util.List.of(SLOTS));
        int size=slotCount(stack);
        if (slots.size()==size) return slots;
        var corrected=new java.util.ArrayList<>(slots.subList(0,Math.min(size,slots.size())));
        while (corrected.size()<size) corrected.add("none");
        return java.util.List.copyOf(corrected);
    }

    static int slotCount(ItemStack stack) {
        return SLOTS.length+WandUpgrade.Kind.ATTUNEMENT.level(stack);
    }

    static String selected(ItemStack stack) {
        return bindings(stack).get(slot(stack));
    }

    private void bind(ServerPlayer p, ItemStack stack, SpellBook book) {
        Spell spell = Magic.lookup(p, book.spell);
        if (spell == null || spell.tier() > tier || !spell.supported(book.spell)) {
            p.sendSystemMessage(Component.translatable("message.ebwizardry.incompatible"), true);
            return;
        }
        var updated = new java.util.ArrayList<>(bindings(stack));
        updated.set(slot(stack), book.spell);
        stack.set(BINDINGS.get(), java.util.List.copyOf(updated));
        status(p, stack);
    }

    static int mana(ItemStack stack) {
        return Math.clamp(stack.getOrDefault(MANA.get(), capacity(stack)), 0, capacity(stack));
    }

    static int slot(ItemStack stack) {
        return Math.floorMod(stack.getOrDefault(SLOT.get(), 0), slotCount(stack));
    }

    static void status(ServerPlayer player, ItemStack wand) {
        int tier = ((Wand)wand.getItem()).tier;
        String progression = tier==3 ? "" : "  •  XP " + wand.getOrDefault(XP.get(),0) + "/" + Tome.REQUIRED[tier];
        player.sendSystemMessage(Component.translatable(Magic.id(selected(wand)).toLanguageKey("spell"))
            .append("  •  " + mana(wand) + "/" + capacity(wand) + progression), true);
    }

    @Override public boolean isBarVisible(ItemStack s) { return mana(s) < capacity(s); }
    @Override public int getBarWidth(ItemStack s) { return Math.round(13f * mana(s) / capacity(s)); }
    @Override public int getBarColor(ItemStack s) { return 0x519aff; }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (ctx.getPlayer() instanceof ServerPlayer user && ctx.getHand()==InteractionHand.MAIN_HAND && !user.isSpectator()
            && Routes.mark(user,ctx.getClickedPos(),ctx.getClickedFace())) return InteractionResult.SUCCESS;
        if (!level.getBlockState(ctx.getClickedPos()).is(Wizardry.TABLE.get())) return InteractionResult.PASS;
        if (ctx.getPlayer() instanceof ServerPlayer p && !p.isSpectator() && ctx.getHand() == InteractionHand.MAIN_HAND) {
            ItemStack wand = p.getMainHandItem();
            ItemStack crystal = p.getOffhandItem();
            if (crystal.getItem() instanceof WandUpgrade upgrade) {
                if (!upgrade.apply(wand,crystal)) {
                    p.sendSystemMessage(Component.translatable("message.ebwizardry.upgrade_limit"),true);
                    return InteractionResult.FAIL;
                }
                status(p,wand);
                return InteractionResult.SUCCESS;
            }
            if (crystal.getItem() instanceof Tome tome) {
                tome.upgrade(p, wand, crystal);
                return InteractionResult.SUCCESS;
            }
            if (crystal.getItem() instanceof SpellBook book) {
                bind(p, wand, book);
                return InteractionResult.SUCCESS;
            }
            if (crystal.is(Wizardry.CRYSTALS) && mana(wand) < capacity(wand)) {
                crystal.consume(1, p);
                wand.set(MANA.get(), Math.min(capacity(wand), mana(wand) + 100));
            }
            status(p, wand);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || player.isSpectator()) return InteractionResult.PASS;
        ItemStack wand = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            if (!Magic.request(p)) return InteractionResult.FAIL;
            if (p.isShiftKeyDown()) {
                if (Field.dispel(p)) return InteractionResult.SUCCESS;
                wand.set(SLOT.get(), (slot(wand) + 1) % slotCount(wand));
            } else {
                String name = selected(wand);
                Spell spell = Magic.lookup(p, name);
                if (spell != null && spell.supported(name) && spell.tier() <= tier && !p.getCooldowns().isOnCooldown(wand)) {
                    boolean ray = Channel.NAMES.contains(name);
                    if (mana(wand) < WizardArmour.cost(p,spell,ray,0)) return InteractionResult.FAIL;
                    if (spell.charge() > 0) p.startUsingItem(hand);
                    else if (ray) {
                        if (Channel.pulse(p,wand,name,0)) p.startUsingItem(hand);
                    } else Magic.cast(p,wand,0);
                }
            }
            status(p, wand);
        }

        return InteractionResult.SUCCESS;
    }

    @Override public int getUseDuration(ItemStack stack, LivingEntity user) { return 72000; }

    @Override public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        int tick = 72000 - remaining;
        if (!(user instanceof ServerPlayer p)) return;
        Spell spell = Magic.lookup(p, selected(stack));
        if (spell == null) { p.stopUsingItem(); return; }
        if (Channel.NAMES.contains(selected(stack))) {
            // Instant rays already paid their first pulse in use().
            if (tick > 0 && tick >= spell.charge() && !Channel.pulse(p,stack,selected(stack),tick)) p.stopUsingItem();
        } else if (spell.charge() > 0) {
            if (tick + 1 >= spell.charge()) {
                Magic.cast(p, stack, spell.charge());
                p.stopUsingItem();
            }
        } else p.stopUsingItem();
    }

    @Override public void hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity attacker) {
        if (attacker instanceof ServerPlayer) {
            int level=WandUpgrade.Kind.MELEE.level(stack);
            if (level>0 && mana(stack)>0) stack.set(MANA.get(),Math.max(0,mana(stack)-level*4));
        }
    }

    @Override public void onStopUsing(ItemStack stack, LivingEntity user, int count) {
        if (user instanceof ServerPlayer player) Channel.finish(player,stack);
    }
}
