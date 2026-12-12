package win.demistorm.stormiespiders.common.entity.movement;

import win.demistorm.stormiespiders.commonInit;
import win.demistorm.stormiespiders.common.entity.mob.IClimberEntity;
import win.demistorm.stormiespiders.config.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;

public class BetterSpiderPathNavigator<T extends Mob & IClimberEntity> extends AdvancedClimberPathNavigator<T> {
	private boolean useVanillaBehaviour;
	private BlockPos targetPosition;
	private boolean wasFollowingPath;

	public BetterSpiderPathNavigator(T entity, Level worldIn, boolean useVanillaBehaviour) {
		super(entity, worldIn, false, true, Config.COMMON.canCrawlOnCeiling());
		this.useVanillaBehaviour = useVanillaBehaviour;
	}

	@Override
	public Path createPath(BlockPos pos, int p_179680_2_) {
		this.targetPosition = pos;
		return super.createPath(pos, p_179680_2_);
	}

	@Override
	public Path createPath(Entity entityIn, int p_75494_2_) {
		this.targetPosition = entityIn.blockPosition();
		return super.createPath(entityIn, p_75494_2_);
	}

	@Override
	public boolean moveTo(Entity entityIn, double speedIn) {
		Path path = this.createPath(entityIn, 0);
		if(path != null) {
			return this.moveTo(path, speedIn);
		} else {
			this.targetPosition = entityIn.blockPosition();
			this.speedModifier = speedIn;
			return true;
		}
	}

	@Override
	public void stop() {
		super.stop();
		this.targetPosition = null;
		this.wasFollowingPath = false;
	}

	@Override
	public void tick() {
		if(!this.isDone()) {
			this.wasFollowingPath = true;
			super.tick();
		} else if(this.wasFollowingPath && this.targetPosition != null) {
			this.wasFollowingPath = false;
			if(!this.targetPosition.closerThan(this.mob.blockPosition(), Math.max((double) this.mob.getBbWidth(), 1.0D)) && (!(this.mob.getY() > (double) this.targetPosition.getY()) || !(commonInit.blockPos(this.targetPosition.getX(), this.mob.getY(), this.targetPosition.getZ())).closerThan(this.mob.blockPosition(), Math.max((double) this.mob.getBbWidth(), 1.0D)))) {
				Path path = this.createPath(this.targetPosition, 0);
				if(path != null && path.getNodeCount() > 1 && this.moveTo(path, this.speedModifier)) {
					super.tick();
					if(!this.isDone()) {
						this.wasFollowingPath = true;
					} else {
						this.targetPosition = null;
					}
				} else {
					this.targetPosition = null;
				}
			} else {
				this.targetPosition = null;
			}
		} else {
			this.wasFollowingPath = false;
		}
	}
}
