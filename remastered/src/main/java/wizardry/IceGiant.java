package wizardry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

final class IceGiant extends IronGolem {
    IceGiant(EntityType<? extends IronGolem> type, Level level) {
        super(type,level);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(1,new MeleeAttackGoal(this,1,true));
        goalSelector.addGoal(2,new MoveTowardsTargetGoal(this,.9,32));
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,6));
        goalSelector.addGoal(7,new RandomLookAroundGoal(this));
    }
}
