package wizardry;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

// Pursue only the last visible position. Never inspect the hidden target's route.
final class MageObstacle {
    private Vec3 lastSeen;
    private BlockPos block;
    private BlockState original;
    private int stuck,progress,age;

    void remember(Vec3 position) {
        lastSeen=position;
        block=null;
        original=null;
        stuck=progress=age=0;
    }
    private static boolean allowed(ServerLevel level,Mage mage,BlockPos pos,BlockState state) {
        return level.getWorldBorder().isWithinBounds(pos) && !state.hasBlockEntity() &&
            state.getDestroySpeed(level,pos)>=0 && !state.getCollisionShape(level,pos).isEmpty() &&
            state.canEntityDestroy(level,pos,mage) && EventHooks.canEntityGrief(level,mage);
    }
    boolean tick(ServerLevel level,Mage mage) {
        if (lastSeen==null || !ServerSettings.BREAK.get() || ++age>160) {
            remember(null);
            return false;
        }
        if (age%20==1 && block==null && mage.getNavigation().isDone()) {
            var path=mage.getNavigation().createPath(BlockPos.containing(lastSeen),0);
            if (path!=null && path.canReach()) mage.getNavigation().moveTo(path,.5);
        }
        if (!mage.getNavigation().isDone()) {
            stuck=progress=0;
            block=null;
            return true;
        }
        if (++stuck<=60) return true;
        if (block==null) {
            var delta=lastSeen.subtract(mage.position()).multiply(1,0,1);
            if (delta.lengthSqr()<.01) { remember(null); return false; }
            var direction=delta.normalize();
            for (int i=1;i<=2;i++) {
                var pos=BlockPos.containing(mage.position().add(0,mage.getBbHeight()*.5,0).add(direction.scale(i)));
                if (!level.hasChunkAt(pos)) break;
                var state=level.getBlockState(pos);
                if (state.getCollisionShape(level,pos).isEmpty()) continue;
                if (allowed(level,mage,pos,state)) { block=pos; original=state; }
                break;
            }
        }
        if (block==null || !level.hasChunkAt(block) || level.getBlockState(block)!=original ||
            !block.closerToCenterThan(mage.position(),3)) {
            remember(null);
            return false;
        }
        mage.getLookControl().setLookAt(block.getX()+.5,block.getY()+.5,block.getZ()+.5);
        if (++progress%8==0) level.playSound(null,block,SoundEvents.STONE_HIT,SoundSource.HOSTILE,.25f,.9f);
        if (progress>=40) {
            if (allowed(level,mage,block,original) && EventHooks.onEntityDestroyBlock(mage,block,original))
                level.destroyBlock(block,true,mage);
            remember(null);
        }
        return true;
    }
}
