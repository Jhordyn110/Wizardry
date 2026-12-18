package wizardry;

import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageType;

import static net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.*;

final class Protection extends MobEffect {
    private static final TagKey<DamageType> MAGIC = TagKey.create(Registries.DAMAGE_TYPE,
        Identifier.parse("ebwizardry:magic"));

    enum Kind { OAK, IRON, DIAMOND, WARD }

    Protection(Kind kind) {
        super(MobEffectCategory.BENEFICIAL, 0xc991d0);
        if (kind == Kind.WARD) return;
        Identifier key = Identifier.fromNamespaceAndPath("ebwizardry", kind.name().toLowerCase(java.util.Locale.ROOT)+"flesh");
        addAttributeModifier(Attributes.MOVEMENT_SPEED,key,-.1,ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.ARMOR,key,kind == Kind.OAK ? 3 : 4,ADD_VALUE);
        switch (kind) {
            case OAK -> addAttributeModifier(Attributes.MAX_HEALTH,key,.2,ADD_MULTIPLIED_BASE);
            case IRON -> addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE,key,.3,ADD_VALUE);
            case DIAMOND -> addAttributeModifier(Attributes.ARMOR_TOUGHNESS,key,3,ADD_VALUE);
        }
    }

    static void reduceMagic(LivingIncomingDamageEvent event) {
        if (!event.getSource().is(MAGIC)) return;
        var ward = event.getEntity().getEffect(Wizardry.WARD);
        if (ward != null) {
            float factor = Math.max(0,1-.2f*(ward.getAmplifier()+1));
            event.setAmount(event.getAmount()*factor);
        }
    }
}
