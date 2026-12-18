package wizardry;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

final class StaticAura extends MobEffect {
    private static final ThreadLocal<Boolean> retaliating=ThreadLocal.withInitial(() -> false);

    StaticAura() {
        super(MobEffectCategory.BENEFICIAL,0x71bcff,ParticleTypes.ELECTRIC_SPARK);
    }

    static void defend(LivingDamageEvent.Post event) {
        var defender=event.getEntity();
        if (!(defender.level() instanceof ServerLevel level) || !defender.hasEffect(Wizardry.AURA)
            || event.getHealthDamage()<=0 || retaliating.get()) return;
        var source=event.getSource();
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker==defender
            || source.getDirectEntity()!=attacker || source.is(DamageTypeTags.IS_PROJECTILE)
            || source.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)
            || !attacker.isAlive() || defender.isAlliedTo(attacker) || defender.distanceToSqr(attacker)>=100
            || attacker instanceof Player player && (player.isCreative() || player.isSpectator())
            || defender instanceof ServerPlayer p && !Burst.canHit(p,attacker)) return;
        var spell=level.registryAccess().lookupOrThrow(Spell.KEY).getValue(Magic.id("static_aura"));
        if (spell==null) return;
        retaliating.set(true);
        try {
            if (attacker.hurtServer(level,level.damageSources().indirectMagic(defender,defender),spell.damage())) {
                Lightning.sparks(defender,defender.getBoundingBox().getCenter(),attacker.getBoundingBox().getCenter());
                attacker.playSound(Wizardry.RETALIATE.get(),1,1.5f+attacker.getRandom().nextFloat()*.4f);
            }
        } finally {
            retaliating.remove();
        }
    }
}
