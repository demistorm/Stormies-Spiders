package win.demistorm.stormiespiders.mixin;

import win.demistorm.stormiespiders.common.entity.mob.IClimberEntity;
import win.demistorm.stormiespiders.common.entity.mob.ILivingEntityDataManagerHook;
import win.demistorm.stormiespiders.common.entity.mob.ILivingEntityJumpHook;
import win.demistorm.stormiespiders.common.entity.mob.ILivingEntityLookAtHook;
import win.demistorm.stormiespiders.common.entity.mob.ILivingEntityTravelHook;
import win.demistorm.stormiespiders.config.RotationOverrideConfig;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements ILivingEntityLookAtHook, ILivingEntityDataManagerHook, ILivingEntityTravelHook, ILivingEntityJumpHook {
	@ModifyVariable(method = "lookAt", at = @At("HEAD"), ordinal = 0)
	private Vec3 onLookAtModify(Vec3 vec, Anchor anchor, Vec3 vec2) {
		return this.onLookAt(anchor, vec);
	}

	@Override
	public Vec3 onLookAt(Anchor anchor, Vec3 vec) {
		return vec;
	}

	@Inject(method = "onSyncedDataUpdated", at = @At("HEAD"))
	private void onNotifyDataManagerChange(EntityDataAccessor<?> key, CallbackInfo ci) {
		this.onNotifyDataManagerChange(key);
	}

	@Override
	public void onNotifyDataManagerChange(EntityDataAccessor<?> key) { }

	@Inject(method = "isInWall", at = @At("HEAD"), cancellable = true)
	private void onIsInWall(CallbackInfoReturnable<Boolean> ci) {
		Entity vehicle = ((LivingEntity) (Object) this).getVehicle();
		if (vehicle instanceof IClimberEntity climber && climber.hasAttachmentSync()
				&& !RotationOverrideConfig.isClimberDisabled(vehicle.getType())
				&& climber.getOrientation().normal.y < 0.7f) {
			ci.setReturnValue(false);
		}
	}

	@Inject(method = "travel", at = @At("HEAD"), cancellable = true)
	private void onTravelPre(Vec3 relative, CallbackInfo ci) {
		if(this.onTravel(relative, true)) {
			ci.cancel();
		}
	}

	@Inject(method = "travel", at = @At("RETURN"))
	private void onTravelPost(Vec3 relative, CallbackInfo ci) {
		this.onTravel(relative, false);
	}

	@Override
	public boolean onTravel(Vec3 relative, boolean pre) {
		return false;
	}

	@Inject(method = "jumpFromGround()V", at = @At("HEAD"), cancellable = true)
	private void onJump(CallbackInfo ci) {
		if(this.onJump()) {
			ci.cancel();
		}
	}

	@Override
	public boolean onJump() {
		return false;
	}

	@Inject(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("TAIL"))
	private void onKnockback(double power, double xd, double zd, DamageSource source, float damage, boolean comesFromEffect, CallbackInfo ci) {
		if (power > 0.0 && (Object) this instanceof IClimberEntity climber) {
			climber.onKnockback();
		}
	}
}
