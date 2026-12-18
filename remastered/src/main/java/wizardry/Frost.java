package wizardry;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

final class Frost extends MobEffect {
    Frost() {
        super(MobEffectCategory.HARMFUL, 0x38ddec, ParticleTypes.SNOWFLAKE);
        var op = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        addAttributeModifier(Attributes.MOVEMENT_SPEED, Identifier.parse("ebwizardry:frost_speed"), -.5, op);
        addAttributeModifier(Attributes.JUMP_STRENGTH, Identifier.parse("ebwizardry:frost_jump"), -.5, op);
        addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, Identifier.parse("ebwizardry:frost_mining"), -.45, op);
    }

    @Override public boolean shouldApplyEffectTickThisTick(int ticks, int amplifier) { return true; }

    @Override public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (!entity.isOnFire()) return true;
        entity.clearFire();
        return false;
    }
}
