package wizardry;

import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

final class Weather {
    static boolean toggle(ServerPlayer p,Spell spell) {
        var level=p.level();
        if (!ServerSettings.WEATHER.get() || level.dimension()!=Level.OVERWORLD) return false;
        var server=level.getServer();
        int duration=(300+p.getRandom().nextInt(600))*20;
        if (server.getWeatherData().isRaining()) server.setWeatherParameters(duration,0,false,false);
        else server.setWeatherParameters(0,duration,true,p.getRandom().nextFloat()<spell.special().chance());
        level.sendParticles(ParticleTypes.CLOUD,p.getX(),p.getEyeY(),p.getZ(),20,.5,.3,.5,.01);
        return true;
    }

    static Vec3 floor(ServerLevel level,Vec3 at,int radius) {
        var pos=BlockPos.containing(at);
        if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)) return null;
        for (int n=0;n<=2*radius;n++) {
            var feet=pos.above(n%2==0 ? n/2 : -(n+1)/2);
            if (level.isInWorldBounds(feet) && level.getBlockState(feet).isAir()
                && !level.getBlockState(feet.below()).getCollisionShape(level,feet.below()).isEmpty())
                return new Vec3(at.x,feet.getY(),at.z);
        }
        return null;
    }

    static boolean storm(ServerPlayer p,Spell spell,float power) {
        var level=p.level();
        var pos=p.blockPosition();
        if (!level.dimensionType().hasSkyLight() || level.getChunk(pos).getSkyLightSources()
            .getLowestSourceY(pos.getX()&15,pos.getZ()&15)>pos.getY()) return false;
        var chain=spell.chain().orElseThrow();
        var direct=Magic.lookup(p,"lightning_bolt");
        if (direct==null) return false;
        var random=p.getRandom();
        int radius=spell.utility().radius();
        boolean struck=false;
        for (int i=0;i<spell.special().bolts();i++) {
            double distance=radius*(.5+.5*random.nextDouble());
            double angle=random.nextDouble()*Math.TAU;
            var at=floor(level,p.position().add(distance*Math.cos(angle),0,distance*Math.sin(angle)),radius);
            if (at==null) continue;
            struck=true;
            Lightning.impact(p,at,direct.damage()*power);
            chain.branch(p,at.add(0,1,0),power,false,new HashSet<>());
        }
        return struck;
    }
}
