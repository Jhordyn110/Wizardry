package wizardry;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

final class Travel {
    static final Set<String> CHANNELS=Set.of("levitation","flight","glide","shield","shadow_ward");
    static void install() {
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent event)->{
            if (!(event.getEntity() instanceof ServerPlayer p) || !Channel.using(p,"shadow_ward")
                || !(event.getSource().getEntity() instanceof LivingEntity attacker)
                || event.getSource().is(DamageTypeTags.BYPASSES_ARMOR) || !Burst.canHit(p,attacker)) return;
            var spell=Magic.lookup(p,"shadow_ward");
            if (spell==null) return;
            float reflected=event.getAmount()*Math.min(1,spell.param("reflected_fraction"));
            event.setAmount(event.getAmount()-reflected);
            attacker.hurtServer(p.level(),p.level().damageSources().indirectMagic(p,p),reflected);
        });
    }

    static boolean channel(ServerPlayer p,Spell s,float power,String name,int tick) {
        var v=p.getDeltaMovement();
        var direction=p.getLookAngle();
        double acceleration=Math.min(.3,s.param("acceleration")*power);
        double speed=Math.min(1,s.param("speed")*power);
        switch(name) {
            case "shield" -> {
                if (tick%5==0) p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,10,s.special().strength(),false,false));
            }
            case "shadow_ward" -> {
                if (tick%4==0) p.level().sendParticles(ParticleTypes.PORTAL,p.getX(),p.getY()+1,p.getZ(),4,.4,.7,.4,.04);
            }
            case "levitation" -> {
                double y=Math.min(v.y+acceleration,speed);
                if (y>=0) p.fallDistance=0;
                else if (v.y<0) p.fallDistance*=y/v.y;
                p.setDeltaMovement(v.x,y,v.z);
                p.needsSync=true;
            }
            case "glide" -> {
                if (v.y<-.1 && !p.isInWater()) {
                    if (Math.abs(v.x)<speed && Math.abs(v.z)<speed) v=v.add(direction.scale(acceleration));
                    p.setDeltaMovement(v.x,-Math.min(1,s.param("fall_speed")),v.z);
                    p.fallDistance=0;
                    p.needsSync=true;
                }
            }
            case "flight" -> {
                if (!p.isInWater() && !p.isInLava() && !p.isFallFlying()) {
                    double x=v.x,z=v.z,y=v.y;
                    if ((Math.abs(x)<speed || x*direction.x<0) && (Math.abs(z)<speed || z*direction.z<0)) {
                        x+=direction.x*acceleration;
                        z+=direction.z*acceleration;
                    }
                    if (Math.abs(y)<speed || y*direction.y<0) y+=direction.y*acceleration+.075;
                    p.setDeltaMovement(x,y,z);
                    p.fallDistance=0;
                    p.needsSync=true;
                }
            }
            default -> { return false; }
        }
        return true;
    }

    static boolean cast(ServerPlayer p,Spell spell,float potency,String name) {
        var level=p.level();
        if (name.equals("pocket_workbench")) {
            if (p.containerMenu!=p.inventoryMenu) return false;
            return p.openMenu(new SimpleMenuProvider((id,inventory,player)->
                new CraftingMenu(id,inventory,ContainerLevelAccess.create(level,p.blockPosition())) {
                    @Override public boolean stillValid(Player user) { return user==p && p.isAlive() && p.level()==level; }
                },Component.translatable("container.crafting"))).isPresent();
        }
        if (name.equals("pocket_furnace")) {
            int budget=Math.min(64,(int)(spell.param("items_smelted")*potency)),done=0;
            var inv=p.getInventory();
            for (int i=0;i<36 && done<budget;i++) {
                var stack=inv.getItem(i);
                if (stack.isEmpty() || stack.isDamageableItem() || stack.getItem() instanceof Wand) continue;
                var input=new SingleRecipeInput(stack.copyWithCount(1));
                var recipe=level.recipeAccess().getRecipeFor(RecipeType.SMELTING,input,level);
                if (recipe.isEmpty()) continue;
                var result=recipe.get().value().assemble(input);
                if (result.isEmpty()) continue;
                int n=Math.min(Math.min(stack.getCount(),budget-done),result.getMaxStackSize()/result.getCount());
                if (n<=0) continue;
                result=result.copyWithCount(n*result.getCount());
                if (n==stack.getCount()) inv.setItem(i,result);
                else {
                    int free=inv.getFreeSlot();
                    if (free<0) continue;
                    stack.shrink(n);
                    inv.setItem(free,result);
                }
                done+=n;
            }
            return done>0;
        }
        if (p.isPassenger()) return false;
        var start=p.getEyePosition();
        var hit=Magic.clip(p,start,start.add(p.getLookAngle().scale(spell.range())));
        if (hit==null || hit.getType()!=HitResult.Type.BLOCK) return false;
        var dir=hit.getDirection().getOpposite();
        int thickness=Math.min(4,(int)spell.param("wall_thickness"));
        for (int i=1;i<=thickness;i++) {
            var pos=hit.getBlockPos().relative(dir,i);
            if (!level.hasChunkAt(pos) || !level.isInWorldBounds(pos)) return false;
            if (dir.getAxis().isHorizontal()) pos=new BlockPos(pos.getX(),p.blockPosition().getY(),pos.getZ());
            else if (dir.getStepY()<0) pos=pos.below();
            var at=Vec3.atBottomCenterOf(pos);
            var box=p.getBoundingBox().move(at.subtract(p.position()));
            if (!level.getWorldBorder().isWithinBounds(box) || !level.noCollision(p,box) || level.containsAnyLiquid(box)) continue;
            p.teleportTo(at.x,at.y,at.z);
            return true;
        }
        return false;
    }
}
