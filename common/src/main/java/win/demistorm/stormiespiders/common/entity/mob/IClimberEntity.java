package win.demistorm.stormiespiders.common.entity.mob;

import win.demistorm.stormiespiders.common.entity.movement.IAdvancedPathFindingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface IClimberEntity extends IAdvancedPathFindingEntity {
	public float getAttachmentOffset(Direction.Axis axis, float partialTicks);

	public float getVerticalOffset(float partialTicks);

	public Orientation getOrientation();

	public Orientation calculateOrientation(float partialTicks);

	public void setRenderOrientation(Orientation orientation);

	@Nullable
	public Orientation getRenderOrientation();

	public float getMovementSpeed();

	public Pair<Direction, Vec3> getGroundDirection();

	public boolean canClimbOnBlock(BlockState state, BlockPos pos);

	public boolean canAttachToSide(Direction side);

	default boolean hasAttachmentSync() { return true; }

	public void setJumping(boolean jumping);

	public float getBlockSlipperiness(BlockPos pos);

	public boolean canClimberTriggerWalking();

	public boolean canClimbInWater();

	public void setCanClimbInWater(boolean value);

	public boolean canClimbInLava();

	public void setCanClimbInLava(boolean value);

	public float getCollisionsInclusionRange();

	public void setCollisionsInclusionRange(float range);

	public float getCollisionsSmoothingRange();

	public void setCollisionsSmoothingRange(float range);
	
	public void setJumpDirection(@Nullable Vec3 dir);

	public default boolean isEscapingWater() { return false; }

	public default void setEscapingWater(boolean value) {}

	@Nullable
	public default Vec3 getWaterEscapeTarget() { return null; }

	public default void setWaterEscapeTarget(@Nullable Vec3 target) {}

	public default void onKnockback() {}
}
