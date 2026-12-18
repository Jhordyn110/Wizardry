package wizardry;

import java.util.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.*;

record Study(List<String> known, List<Cast> recent, int highest) {
    record Cast(String spell, long tick) {
        static final Codec<Cast> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("spell").forGetter(Cast::spell),
            Codec.LONG.fieldOf("tick").forGetter(Cast::tick)
        ).apply(i,Cast::new));
    }
    static final Codec<Study> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.STRING.listOf().fieldOf("known").forGetter(Study::known),
        Cast.CODEC.listOf(0,5).fieldOf("recent").forGetter(Study::recent),
        Codec.intRange(0,3).fieldOf("highest").forGetter(Study::highest)
    ).apply(i,Study::new));
    static final DeferredRegister<AttachmentType<?>> TYPES =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "ebwizardry");
    static final DeferredHolder<AttachmentType<?>,AttachmentType<Study>> DATA =
        TYPES.register("study", () -> AttachmentType.builder(() -> new Study(List.of("magic_missile"), List.of(),0))
            .serialize(CODEC.fieldOf("study")).copyOnDeath().build());

    static boolean discover(ServerPlayer player,String name) {
        var old=player.getData(DATA);
        if (old.known.contains(name)) return false;
        var names=new ArrayList<>(old.known);
        names.add(name);
        player.setData(DATA,new Study(List.copyOf(names),old.recent,old.highest));
        player.sendSystemMessage(Component.translatable("message.ebwizardry.discovery",
            Component.translatable(Magic.id(name).toLanguageKey("spell"))));
        return true;
    }

    static void recordCast(ServerPlayer player, ItemStack stack, Spell spell, String name) {
        Study old = player.getData(DATA);
        var wand = (Wand)stack.getItem();
        long now = player.level().getGameTime();
        var recent = new ArrayList<>(old.recent);
        recent.removeIf(c -> now-c.tick >= 1200 || now < c.tick);
        int repeats = 0;
        for (Cast c : recent) if (c.spell.equals(name)) repeats++;
        float gain = 1f - repeats/5f * .75f;
        if (wand.potency(spell.element()) > 1) gain *= 1.2f;
        if (old.highest > wand.tier) gain *= 1.5f;
        List<String> known = old.known;
        if (!known.contains(name)) {
            var expanded = new ArrayList<>(known);
            expanded.add(name);
            known = List.copyOf(expanded);
            gain *= 5;
            player.sendSystemMessage(Component.translatable("message.ebwizardry.discovery",
                Component.translatable(Magic.id(name).toLanguageKey("spell"))));
        }
        if (recent.size()==5) recent.removeFirst();
        recent.add(new Cast(name,now));
        player.setData(DATA,new Study(known,List.copyOf(recent),old.highest));
        if (wand.tier < 3) {
            int xp = stack.getOrDefault(Wand.XP.get(),0);
            stack.set(Wand.XP.get(),Math.min(1000000,xp+(int)(gain*spell.cost())));
        }
    }
}
