package wizardry;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

final class IdentificationScroll extends Item {
    IdentificationScroll(Properties props) { super(props.rarity(Rarity.UNCOMMON)); }

    private static boolean identify(ServerPlayer player,ItemStack candidate) {
        return candidate.getItem() instanceof SpellBook book && Magic.lookup(player,book.spell)!=null
            && Study.discover(player,book.spell);
    }

    @Override public InteractionResult use(Level level,Player player,InteractionHand hand) {
        if (player.isSpectator() || !player.isAlive()) return InteractionResult.FAIL;
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        var scroll=p.getItemInHand(hand);
        if (!scroll.is(this)) return InteractionResult.FAIL;
        boolean found=identify(p,p.getMainHandItem()) || identify(p,p.getOffhandItem());
        for (int i=0;i<9 && !found;i++) found=identify(p,p.getInventory().getItem(i));
        if (!found) {
            p.sendSystemMessage(Component.translatable("message.ebwizardry.no_unknown_book"));
            return InteractionResult.FAIL;
        }
        scroll.consume(1,p);
        p.playSound(SoundEvents.PLAYER_LEVELUP,1.25f,1);
        return InteractionResult.SUCCESS;
    }
}
