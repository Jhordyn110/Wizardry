package wizardry;

import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

final class WizardLoot implements LootItemFunction {
    private static final MapCodec<WizardLoot> CODEC=MapCodec.unit(new WizardLoot());
    static void install(IEventBus bus) {
        var functions=DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE,"ebwizardry");
        functions.register("wizard_spell",()->CODEC);
        functions.register(bus);
    }
    @Override public MapCodec<WizardLoot> codec() { return CODEC; }
    @Override public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY);
    }
    @Override public ItemStack apply(ItemStack input,LootContext ctx) {
        return ServerSettings.DROP_BOOKS.get() && ctx.getOptional(LootContextParams.THIS_ENTITY) instanceof Mage.Evil mage
            ? book(mage,ctx.getRandom()) : ItemStack.EMPTY;
    }
    static ItemStack book(Mage mage,RandomSource rng) {
        var stack=mage.getMainHandItem();
        if (!(stack.getItem() instanceof Wand)) return ItemStack.EMPTY;
        SpellBook result=null;
        int count=0;
        for (var id:Wand.bindings(stack)) {
            var entry=Wizardry.BOOKS.get(id);
            if (entry!=null && !MageSpells.BASIC.equals(id) && MageSpells.enabled(mage,id)
                && rng.nextInt(++count)==0) result=entry.get();
        }
        return result==null ? ItemStack.EMPTY : new ItemStack(result);
    }
}
