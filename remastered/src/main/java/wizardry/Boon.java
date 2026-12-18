package wizardry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

record Boon(Holder<MobEffect> effect, int ticks, int amplifier) {
    static final Codec<Boon> CODEC = RecordCodecBuilder.create(i -> i.group(
        MobEffect.CODEC.fieldOf("effect").forGetter(Boon::effect),
        Codec.intRange(1,12000).fieldOf("ticks").forGetter(Boon::ticks),
        Codec.intRange(0,10).fieldOf("amplifier").forGetter(Boon::amplifier)
    ).apply(i, Boon::new));

    MobEffectInstance instance(float potency) {
        return new MobEffectInstance(effect, ticks, amplifier + (int)((potency - 1) / 0.4));
    }
}
