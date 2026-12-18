package wizardry;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;

final class Channel {
    static final Set<String> NAMES = Set.of("grapple","greater_telekinesis","wall_of_frost","permafrost","speed_time","levitation","glide","flight","shield","shadow_ward","guardian_beam","fire_breath","frost_ray","flame_ray","lightning_ray","life_drain","ray_of_purification","lightning_web");
    private record Active(String name, int cooldown) {}
    private static final Map<ServerPlayer,Active> active = new WeakHashMap<>();

    static boolean using(ServerPlayer p,String name) {
        var current=active.get(p);
        return current!=null && p.isUsingItem() && current.name.equals(name);
    }

    static boolean pulse(ServerPlayer player, ItemStack stack, String name, int elapsed) {
        Active current = active.get(player);
        if (current != null && !current.name.equals(name)) return false;
        if (!Magic.cast(player,stack,elapsed)) return false;
        if (current == null) active.put(player,new Active(name,WandUpgrade.cooldown(stack,Magic.lookup(player,name).cooldown())));
        return true;
    }

    static void finish(ServerPlayer player, ItemStack stack) {
        Active current = active.remove(player);
        if (current == null) return;
        Routes.release(player);
        if (current.cooldown > 0) player.getCooldowns().addCooldown(stack,current.cooldown);
        player.level().playSound(null,player.blockPosition(),Wizardry.RAY_SOUNDS.get(current.name+".end").get(),
            SoundSource.PLAYERS,.7f,1f);
    }

    static void hit(LivingEntity caster, LivingEntity target, String name, Spell spell, float power, int tick) {
        float damage = spell.damage()*power;
        if (name.equals("frost_ray")) {
            target.clearFire();
            if (Burst.frostImmune(target)) return;
            target.addEffect(new MobEffectInstance(Wizardry.CHILL,spell.duration(),0));
            if (target.getType()==EntityTypes.BLAZE || target.getType()==EntityTypes.MAGMA_CUBE) damage *= 2;
        }
        if (name.equals("guardian_beam")) {
            if (tick%50!=0) return;
            if (!target.hasEffect(MobEffects.WATER_BREATHING) && !target.is(EntityTypeTags.CAN_BREATHE_UNDER_WATER))
                target.setAirSupply(Math.max(-20,target.getAirSupply()-(int)spell.param("air_depletion")));
        } else if (tick%10 != 0) return;
        if (name.equals("flame_ray") || name.equals("fire_breath")) {
            if (target.fireImmune() || target.hasEffect(MobEffects.FIRE_RESISTANCE)) return;
            target.igniteForSeconds(spell.burn());
        }
        if (name.equals("ray_of_purification")) {
            if (target.is(EntityTypeTags.UNDEAD)) damage *= spell.undeadMultiplier();
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,spell.duration()));
        }
        if (!(caster.level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        var motion = target.getDeltaMovement();
        boolean hurt = target.hurtServer(level,level.damageSources().indirectMagic(caster,caster),damage);
        target.setDeltaMovement(motion);
        if (hurt && name.equals("life_drain")) caster.heal(damage*spell.healFactor());
    }
}
