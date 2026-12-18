package wizardry;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

final class Routes {
    static final Set<String> CHANNELS=Set.of("grapple","greater_telekinesis");
    static final net.neoforged.neoforge.registries.DeferredBlock<Block> STONE=
        Wizardry.BLOCKS.registerSimpleBlock("transportation_stone",p->p.strength(1.5f,6));
    record Journey(BlockPos target,long end,String dimension) {}
    static final Map<ServerPlayer,Journey> TRIPS=new WeakHashMap<>(),GUIDES=new WeakHashMap<>();
    static final Map<ServerPlayer,UUID> HELD=new WeakHashMap<>();

    static final Map<ServerPlayer,Long> DEATHS=new WeakHashMap<>();
    static void install() {
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e)->{
            if (e.getEntity() instanceof ServerPlayer p) DEATHS.put(p,p.level().getGameTime());
        });
        Wizardry.ITEMS.registerSimpleBlockItem("transportation_stone",STONE);
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e)->{
            if (e.getEntity() instanceof ServerPlayer p) tick(p);
        });
    }

    static boolean circle(ServerLevel w,BlockPos pos) {
        if (!w.isInWorldBounds(pos.above()) || !w.hasChunkAt(pos) || !w.isEmptyBlock(pos) || !w.isEmptyBlock(pos.above())) return false;
        for (int i=-1;i<=1;i++) for (int j=-1;j<=1;j++) if (i!=0 || j!=0) {
            var a=pos.offset(i,0,j);
            if (!w.hasChunkAt(a) || !w.getBlockState(a).is(STONE.get())) return false;
        }
        return w.getBlockState(pos.below()).isFaceSturdy(w,pos.below(),Direction.UP);
    }
    static boolean mark(ServerPlayer p,BlockPos clicked,Direction side) {
        var name=Wand.selected(p.getMainHandItem());
        var w=p.level();
        BlockPos place=null;
        if (name.equals("clairvoyance") && p.isShiftKeyDown()) place=clicked.relative(side);
        if (name.equals("transportation") && w.getBlockState(clicked).is(STONE.get())) {
            for (var pos:BlockPos.betweenClosed(clicked.offset(-1,0,-1),clicked.offset(1,0,1)))
                if (circle(w,pos)) { place=pos.immutable(); break; }
        }
        if (place==null || !w.getWorldBorder().isWithinBounds(place)) return false;
        var key="ebwizardry_"+name;
        p.getPersistentData().putLong(key,place.asLong());
        p.getPersistentData().putString(key+"_world",w.dimension().toString());
        p.sendSystemMessage(Component.translatable("ebwizardry.destination"),true);
        return true;
    }
    static void tick(ServerPlayer p) {
        var w=p.level();
        long now=w.getGameTime();
        var j=TRIPS.get(p);
        if (j!=null) {
            if (!p.isAlive() || p.isPassenger() || p.isSpectator() || !j.dimension.equals(w.dimension().toString())) TRIPS.remove(p);
            else if (now>=j.end) {
                TRIPS.remove(p);
                var pos=j.target;
                var dest=Vec3.atBottomCenterOf(pos);
                var box=p.getBoundingBox().move(dest.subtract(p.position()));
                if (circle(w,pos) && w.getWorldBorder().isWithinBounds(box) && w.noCollision(p,box)) {
                    p.teleportTo(dest.x,dest.y,dest.z);
                    p.resetFallDistance();
                }
            } else w.sendParticles(ParticleTypes.PORTAL,p.getX(),p.getY()+1,p.getZ(),4,.3,.6,.3,.1);
        }
        var guide=GUIDES.get(p);
        if (guide!=null && now%10==0) {
            var delta=Vec3.atCenterOf(guide.target).subtract(p.position());
            if (now>=guide.end || !p.isAlive() || delta.lengthSqr()<2 || !guide.dimension.equals(w.dimension().toString())) GUIDES.remove(p);
            else for (int i=1;i<=Math.min(12,delta.length()*2);i++) {
                var a=p.position().add(0,1,0).add(delta.normalize().scale(i*.5));
                w.sendParticles(ParticleTypes.END_ROD,a.x,a.y,a.z,1,0,0,0,0);
            }
        }
    }
    static boolean cast(ServerPlayer p,Spell s,float power,String name) {
        var w=p.level();
        if (name.equals("resurrection")) {
            if (w.getServer().isHardcore()) return false;
            var dead=w.getServer().getPlayerList().getPlayers().stream().filter(t->t!=p && t.level()==w && t.isDeadOrDying()
                && !t.wonGame && p.isAlliedTo(t) && DEATHS.containsKey(t)
                && w.getGameTime()-DEATHS.get(t)>s.param("wait_time")/power && p.distanceToSqr(t)<=Math.pow(Math.min(16,s.param("effect_radius")),2))
                .min(Comparator.comparingDouble(t->p.distanceToSqr(t))).orElse(null);
            if (dead==null || dead.connection.player!=dead) return false;
            var pos=dead.position();
            if (!w.hasChunkAt(dead.blockPosition()) || !w.getWorldBorder().isWithinBounds(dead.blockPosition())) return false;
            var conn=dead.connection;
            conn.handleClientCommand(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
            var revived=conn.player;
            if (revived==dead || !revived.isAlive()) return false;
            DEATHS.remove(dead);
            revived.setHealth(revived.getMaxHealth()/2);
            if (w.noCollision(revived,revived.getBoundingBox().move(pos.subtract(revived.position()))))
                revived.teleportTo(w,pos.x,pos.y,pos.z,Set.of(),revived.getYRot(),0,true);
            return true;
        }
        if (CHANNELS.contains(name)) return move(p,s,name);
        var key="ebwizardry_"+name;
        var data=p.getPersistentData();
        var dim=w.dimension().toString();
        if (!dim.equals(data.getStringOr(key+"_world","")) || !data.contains(key)) return false;
        var pos=BlockPos.of(data.getLongOr(key,0));
        if (name.equals("clairvoyance")) {
            if (pos.distSqr(p.blockPosition())>Math.pow(Math.min(s.param("range"),256),2)) return false;
            GUIDES.put(p,new Journey(pos,w.getGameTime()+(int)s.param("duration"),dim));
        } else {
            if (TRIPS.containsKey(p) || p.isPassenger() || !circle(w,pos)) return false;
            TRIPS.put(p,new Journey(pos,w.getGameTime()+(int)s.param("teleport_countdown"),dim));
        }
        return true;
    }
    static void release(ServerPlayer p) {
        var id=HELD.remove(p);
        if (id!=null && p.level().getEntity(id) instanceof FallingBlockEntity b) {
            var s=Magic.lookup(p,"greater_telekinesis");
            if (s!=null) {
                b.setDeltaMovement(p.getLookAngle().scale(Math.min(2,s.param("throw_velocity")*6)));
                b.setHurtsEntities(1,s.damage());
                b.needsSync=true;
            }
        }
    }
    static boolean move(ServerPlayer p,Spell s,String name) {
        var w=p.level();
        var from=p.getEyePosition();
        var dir=p.getLookAngle();
        if (name.equals("greater_telekinesis") && HELD.containsKey(p)) {
            if (!(w.getEntity(HELD.get(p)) instanceof FallingBlockEntity b) || b.distanceToSqr(p)>144) { HELD.remove(p); return false; }
            var end=Magic.clip(p,from,from.add(dir.scale(Math.min(s.param("hold_range"),8))));
            if (end==null) return false;
            var v=end.getLocation().subtract(b.getBoundingBox().getCenter()).scale(.35);
            b.setDeltaMovement(v.length()>1 ? v.normalize():v.add(0,.04,0));
            b.needsSync=true;
            return true;
        }
        var hit=Magic.clip(p,from,from.add(dir.scale(s.range())));
        if (hit==null || hit.getType()!=HitResult.Type.BLOCK) return false;
        if (name.equals("grapple")) {
            var delta=hit.getLocation().subtract(from);
            p.setDeltaMovement(delta.normalize().scale(Math.min(Math.min(s.param("reel_speed"),1.5),delta.length()*.35)));
            p.syncVelocity=true;
            p.resetFallDistance();
            if (p.tickCount%3==0) Lightning.sparks(p,from,hit.getLocation());
            return true;
        }
        var pos=hit.getBlockPos();
        var state=w.getBlockState(pos);
        if (!Terrain.allowed(p,pos) || state.hasBlockEntity() || !state.getFluidState().isEmpty()
            || !state.isCollisionShapeFullBlock(w,pos) || state.getDestroySpeed(w,pos)<0 || state.getDestroySpeed(w,pos)>3
            || !p.hasCorrectToolForDrops(state,w,pos) || NeoForge.EVENT_BUS.post(new BreakBlockEvent(w,pos,state,p)).isCanceled()) return false;
        var b=FallingBlockEntity.fall(w,pos,state);
        if (b.isRemoved()) return false;
        b.setDeltaMovement(0,.45,0);
        HELD.put(p,b.getUUID());
        return true;
    }
}
