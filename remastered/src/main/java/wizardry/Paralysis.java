package wizardry;

import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

final class Paralysis extends MobEffect {
    // Stored alongside NoAI across chunk saves. Only undo changes made by this effect.
    static final java.util.function.Supplier<AttachmentType<Boolean>> RESTORE =
        Study.TYPES.register("restore_ai", () -> AttachmentType.builder(() -> true)
            .serialize(Codec.BOOL.fieldOf("restore")).build());

    Paralysis() {
        super(MobEffectCategory.HARMFUL,0x8ad9ff,ParticleTypes.ELECTRIC_SPARK);
        for (var attribute:java.util.List.of(Attributes.MOVEMENT_SPEED,Attributes.JUMP_STRENGTH,Attributes.FLYING_SPEED))
            addAttributeModifier(attribute,Identifier.parse("ebwizardry:paralysis"),-1,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    static void install() {
        NeoForge.EVENT_BUS.addListener((EntityTickEvent.Post e) -> {
            if (e.getEntity() instanceof Mob mob && !mob.level().isClientSide() && mob.hasData(RESTORE)
                && !mob.hasEffect(Wizardry.PARALYSIS)) {
                mob.removeData(RESTORE);
                mob.setNoAi(false);
            }
        });
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> {
            LivingEntity target=e.getEntity();
            if (e.getHealthDamage()<=0 || !target.hasEffect(Wizardry.PARALYSIS)) return;
            var spell=target.registryAccess().lookupOrThrow(Spell.KEY).getValue(Magic.id("paralysis"));
            if (spell!=null && target.getHealth()<=spell.utility().critical())
                target.removeEffect(Wizardry.PARALYSIS);
        });
    }

    @Override public void onEffectStarted(LivingEntity entity,int amplifier) {
        if (!(entity.level() instanceof ServerLevel)) return;
        if (entity instanceof Mob mob && !mob.isNoAi()) {
            mob.setData(RESTORE,true);
            mob.getNavigation().stop();
            mob.setNoAi(true);
        }
        entity.stopUsingItem();
    }

    @Override public boolean shouldApplyEffectTickThisTick(int ticks,int amplifier) { return true; }

    @Override public boolean applyEffectTick(ServerLevel level,LivingEntity target,int amplifier) {
        var v=target.getDeltaMovement();
        if (v.x!=0 || v.z!=0) {
            target.setDeltaMovement(0,v.y,0);
            if (target instanceof ServerPlayer) target.syncVelocity=true;
        }
        return true;
    }

    static void apply(LivingEntity target,Spell spell) {
        float factor=target instanceof Player ? spell.utility().playerDuration() : 1;
        int ticks=(int)(spell.duration()*factor);
        if (ticks>0) target.addEffect(new MobEffectInstance(Wizardry.PARALYSIS,ticks));
    }
}
