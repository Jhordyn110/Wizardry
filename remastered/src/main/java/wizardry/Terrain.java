package wizardry;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.DeferredBlock;

final class Terrain extends Block {
    static final Set<String> CHANNELS=Set.of("wall_of_frost","permafrost","speed_time");
    static final DeferredBlock<Terrain> BRIDGE=block("spectral_block",0),LIGHT=block("magic_light",1),
        ICE=block("dry_frosted_ice",2),WEB=block("vanishing_cobweb",3),
        THORNS=block("thorns",4),FROST=block("permafrost",5);
    private final int kind;
    private Terrain(Properties props,int kind) { super(props); this.kind=kind; }
    private static DeferredBlock<Terrain> block(String id,int kind) {
        return Wizardry.BLOCKS.registerBlock(id,props->{
            props.noLootTable().noOcclusion().pushReaction(PushReaction.IMMOVEABLE).strength(kind==0 ? -1:.5f);
            if (kind==1 || kind>=3) props.noCollision();
            if (kind==1) props.lightLevel(state->15);
            return new Terrain(props,kind);
        });
    }

    @Override protected void tick(BlockState state,ServerLevel level,BlockPos pos,RandomSource random) {
        if (level.getBlockState(pos).is(this)) level.removeBlock(pos,false);
    }
    @Override protected void entityInside(BlockState state,Level level,BlockPos pos,Entity entity,InsideBlockEffectApplier applier,boolean precise) {
        if (kind==3) entity.makeStuckInBlock(state,new Vec3(.25,.05,.25));
        if (level instanceof ServerLevel world && entity instanceof LivingEntity t && (kind==4 || kind==5)) {
            if (t.tickCount%(kind==4 ? 20:30)!=0 || kind==5 && Burst.frostImmune(t)) return;
            var spell=world.registryAccess().lookupOrThrow(Spell.KEY).getValue(Magic.id(kind==4 ? "forest_of_thorns":"permafrost"));
            if (spell==null) return;
            t.hurtServer(world,world.damageSources().magic(),spell.damage());
            if (kind==5) t.addEffect(new MobEffectInstance(Wizardry.CHILL,spell.duration(),spell.special().strength()));
        }
    }

    private static final String LOCK="ebwizardry_lock";
    static boolean locked(ServerPlayer p,BlockPos pos) {
        var be=p.level().getBlockEntity(pos);
        return be!=null && be.getPersistentData().contains(LOCK)
            && !be.getPersistentData().getStringOr(LOCK,"").equals(p.getStringUUID());
    }
    static void install() {
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock e)->{
            if (e.getEntity() instanceof ServerPlayer p && locked(p,e.getPos())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.block.BreakBlockEvent e)->{
            if (e.getPlayer() instanceof ServerPlayer p && locked(p,e.getPos())) e.setCanceled(true);
        });
    }

    static boolean allowed(ServerPlayer p,BlockPos pos) {
        var level=p.level();
        return p.mayBuild() && level.isInWorldBounds(pos) && level.hasChunkAt(pos)
            && level.getWorldBorder().isWithinBounds(pos) && level.mayInteract(p,pos) && !locked(p,pos);
    }
    private static boolean put(ServerPlayer p,BlockPos pos,DeferredBlock<Terrain> handle,int ticks) {
        var world=p.level();
        if (ticks<=0 || !allowed(p,pos) || !world.isEmptyBlock(pos)) return false;
        var block=handle.get();
        var state=block.defaultBlockState();
        if (!world.isUnobstructed(state,pos,net.minecraft.world.phys.shapes.CollisionContext.empty())
            || !world.setBlockAndUpdate(pos,state)) return false;
        world.scheduleTick(pos,block,Math.min(24000,ticks));
        return true;
    }

    static boolean cast(ServerPlayer p,Spell s,String name,int tick) {
        var world=p.level();
        var base=p.blockPosition();
        int duration=(int)s.param("duration");
        var dir=p.getDirection();
        if (CHANNELS.contains(name) && tick%4!=0 && !name.equals("speed_time")) return true;
        switch(name) {
            case "speed_time" -> {
                var clock=world.dimensionType().defaultClock();
                if (clock.isEmpty() || !world.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.ADVANCE_TIME)) return false;
                world.getServer().clockManager().addTicks(clock.get(),Math.min(100,(int)s.param("time_increment")));
                return true;
            }
            case "vanishing_box" -> {
                if (p.containerMenu!=p.inventoryMenu) return false;
                return p.openMenu(new SimpleMenuProvider((id,inv,user)->ChestMenu.threeRows(id,inv,p.getEnderChestInventory()),
                    Component.translatable("container.enderchest"))).isPresent();
            }
            case "spectral_pathway" -> {
                boolean made=false;
                for (int i=0;i<Math.min(48,s.param("length"));i++) {
                    var a=base.below().relative(dir,i);
                    made|=put(p,a,BRIDGE,duration);
                    made|=put(p,a.relative(dir.getClockWise()),BRIDGE,duration);
                }
                return made;
            }
            case "frost_barrier" -> {
                boolean made=false;
                for (int x=-2;x<=2;x++) for (int y=0;y<3;y++)
                    made|=put(p,base.relative(dir,2).relative(dir.getClockWise(),x).above(y),ICE,duration);
                return made;
            }
            case "forest_of_thorns" -> {
                int r=Math.clamp((int)s.param("effect_radius"),1,6);
                boolean made=false;
                for (int x=-r;x<=r;x++) for (int z=-r;z<=r;z++) {
                    double d=Math.hypot(x,z);
                    if (d>r+.4 || d<r-.6) continue;
                    var a=base.offset(x,0,z);
                    if (put(p,a,THORNS,duration)) { made=true; put(p,a.above(),THORNS,duration); }
                }
                return made;
            }
            case "growth_aura","divination" -> {
                boolean grow=name.equals("growth_aura"),changed=false;
                int r=Math.clamp(grow ? (int)s.param("effect_radius"):s.range(),1,10);
                BlockPos closest=null;
                double distance=Double.MAX_VALUE;
                for (var pos:BlockPos.betweenClosed(base.offset(-r,-r,-r),base.offset(r,r,r))) {
                    double d=base.distSqr(pos);
                    if (d>r*r || !world.hasChunkAt(pos)) continue;
                    var state=world.getBlockState(pos);
                    if (grow && state.getBlock() instanceof BonemealableBlock crop && allowed(p,pos)
                        && crop.isValidBonemealTarget(world,pos,state,BonemealSource.INTERACTION)) {
                        if (crop.isBonemealSuccess(world,p.getRandom(),pos,state,BonemealSource.INTERACTION))
                            crop.performBonemeal(world,p.getRandom(),pos.immutable(),state,BonemealSource.INTERACTION);
                        changed=true;
                    } else if (!grow && d<distance && (state.is(net.neoforged.neoforge.common.Tags.Blocks.ORES)
                        || Magic.id("crystal_ore").equals(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock())))) {
                        distance=d;
                        closest=pos.immutable();
                    }
                }
                if (grow) return changed;
                if (closest!=null) {
                    var delta=Vec3.atCenterOf(closest).subtract(p.getEyePosition()).normalize();
                    p.push(delta.x*.2,delta.y*.2,delta.z*.2);
                    p.needsSync=true;
                    for (int i=1;i<=6;i++) {
                        var a=p.getEyePosition().add(delta.scale(i*.35));
                        world.sendParticles(ParticleTypes.END_ROD,a.x,a.y,a.z,1,0,0,0,0);
                    }
                }
                p.sendSystemMessage(Component.translatable(closest==null ? "ebwizardry.no_ore" : "ebwizardry.ore",Math.round(Math.sqrt(distance))),true);
                return true;
            }
        }
        var start=p.getEyePosition();
        var hit=Magic.clip(p,start,start.add(p.getLookAngle().scale(s.range())));
        if (hit==null) return false;
        if (name.equals("telekinesis")) {
            var item=net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(world,p,start,hit.getLocation(),
                new AABB(start,hit.getLocation()).inflate(.7),e->e instanceof ItemEntity,.5f);
            if (item!=null) {
                var t=item.getEntity();
                t.setDeltaMovement(start.subtract(t.position()).normalize().scale(.8));
                t.needsSync=true;
                return true;
            }
        }
        if (hit.getType()!=HitResult.Type.BLOCK) return CHANNELS.contains(name);
        var pos=hit.getBlockPos();
        var dest=pos.relative(hit.getDirection());
        switch(name) {
            case "light": return put(p,dest,LIGHT,duration);
            case "conjure_block": return put(p,dest,BRIDGE,(int)s.param("block_lifetime"));
            case "permafrost": return put(p,dest,FROST,duration) || world.getBlockState(dest).is(FROST.get());
            case "wall_of_frost":
                boolean built=put(p,dest,ICE,duration);
                if (hit.getDirection()==Direction.UP) built|=put(p,dest.above(),ICE,duration);
                return built || world.getBlockState(pos).is(ICE.get());
            case "cobwebs":
                boolean web=false;
                for (var a:BlockPos.betweenClosed(dest.offset(-1,-1,-1),dest.offset(1,1,1)))
                    if (Math.sqrt(a.distSqr(dest))<=s.param("effect_radius")) web|=put(p,a.immutable(),WEB,duration);
                return web;
            case "mine":
                return allowed(p,pos) && world.getBlockEntity(pos)==null && world.getBlockState(pos).getDestroySpeed(world,pos)>=0
                    && p.gameMode.destroyBlock(pos);
            case "telekinesis":
                return allowed(p,pos) && world.getBlockState(pos).useWithoutItem(world,p,hit).consumesAction();
            case "arcane_lock":
                if (!allowed(p,pos) || !(world.getBlockEntity(pos) instanceof Container container)) return false;
                var be=world.getBlockEntity(pos);
                if (be.getBlockState().getBlock() instanceof ChestBlock &&
                    be.getBlockState().getValue(ChestBlock.TYPE)!=net.minecraft.world.level.block.state.properties.ChestType.SINGLE) return false;
                var tag=be.getPersistentData();
                if (tag.contains(LOCK)) tag.remove(LOCK); else tag.putString(LOCK,p.getStringUUID());
                be.setChanged();
                return true;
            default: return false;
        }
    }
}
