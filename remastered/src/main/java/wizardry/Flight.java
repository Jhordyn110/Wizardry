package wizardry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

record Flight(int lifetime, boolean gravity, int maxHits, float push,
              Optional<Holder<MobEffect>> impact, int strength, Optional<Burst> burst, int seeking, boolean disc) {
    static final Codec<Flight> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.intRange(1,200).fieldOf("lifetime").forGetter(Flight::lifetime),
        Codec.BOOL.optionalFieldOf("gravity",false).forGetter(Flight::gravity),
        Codec.intRange(1,16).optionalFieldOf("max_hits",1).forGetter(Flight::maxHits),
        Codec.floatRange(0,1).optionalFieldOf("knockback_strength",0f).forGetter(Flight::push),
        MobEffect.CODEC.optionalFieldOf("impact").forGetter(Flight::impact),
        Codec.intRange(0,4).optionalFieldOf("strength",0).forGetter(Flight::strength),
        Burst.CODEC.optionalFieldOf("burst").forGetter(Flight::burst),
        Codec.intRange(0,8).optionalFieldOf("seeking_strength",0).forGetter(Flight::seeking),
        Codec.BOOL.optionalFieldOf("disc",false).forGetter(Flight::disc)
    ).apply(i, Flight::new));

    double acceleration() { return burst.isPresent() ? .03 : .05; }

    double speed(int range, double height) {
        return gravity ? range / Math.sqrt(2 * Math.max(.1,height) / acceleration()) : (double)range / lifetime;
    }
}
