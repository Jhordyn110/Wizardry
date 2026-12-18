package wizardry;

import net.minecraft.world.item.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.chat.Component;

final class Tome extends Item {
    static final int[] REQUIRED = {1500,3500,6000};
    final int rank;

    Tome(Properties p, int rank) {
        super(p.stacksTo(1));
        this.rank = rank;
    }

    void upgrade(ServerPlayer p, ItemStack stack, ItemStack tome) {
        Wand old = (Wand)stack.getItem();
        int xp = stack.getOrDefault(Wand.XP.get(),0);
        int needed = REQUIRED[rank-1];
        if (old.tier+1 != rank || (xp < needed && !p.hasInfiniteMaterials())) {
            p.sendSystemMessage(Component.translatable("message.ebwizardry.upgrade",xp,needed),true);
            return;
        }
        Wand next = switch (rank) {
            case 1 -> Wizardry.WAND.get();
            case 2 -> Wizardry.ADVANCED.get();
            default -> Wizardry.MASTER.get();
        };
        if (!old.element.isEmpty()) {
            next = Wizardry.SPECIALISTS.stream().map(e -> e.get())
                .filter(w -> w.tier==rank && w.element.equals(old.element)).findFirst().orElseThrow();
        }
        ItemStack result = stack.transmuteCopy(next,1);
        result.set(Wand.MANA.get(),Wand.mana(stack));
        result.set(Wand.BINDINGS.get(),Wand.bindings(stack));
        result.set(Wand.XP.get(),Math.max(0,xp-needed));
        var study = p.getData(Study.DATA);
        p.setData(Study.DATA,new Study(study.known(),study.recent(),Math.max(rank,study.highest())));
        p.setItemInHand(InteractionHand.MAIN_HAND,result);
        tome.shrink(1);
        Wand.status(p,result);
    }
}
