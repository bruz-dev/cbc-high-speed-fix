package cbchighspeedfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import cbchighspeedfix.Flight;
import cbchighspeedfix.Sky;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.BlockHitResult;
import com.llamalad7.mixinextras.injector.wrapoperation.*;

@Mixin(targets="rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile", remap=false)
abstract class BallisticsMixin implements Flight.Round {
    @Shadow protected Vec3 nextVelocity;
    @Shadow protected boolean removeNextTick;
    @Shadow public abstract boolean isInGround();
    @Shadow protected abstract Vec3 getForces(Vec3 position,Vec3 velocity);
    public boolean cbchighspeedfix$discarding() { return removeNextTick; }
    public boolean cbchighspeedfix$grounded() { return isInGround(); }
    public Vec3 cbchighspeedfix$queued() { return nextVelocity; }
    public Vec3 cbchighspeedfix$forces(Vec3 p,Vec3 v) { return getForces(p,v); }

    // CBC's free-flight step is v + a/2. A v + a ray leaves an unchecked gap under drag.
    @ModifyExpressionValue(method="clipAndDamage", at=@At(value="INVOKE", ordinal=0,
        target="Lrbasamoyai/createbigcannons/munitions/AbstractCannonProjectile;getForces(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 cbchighspeedfix$sweep(Vec3 acceleration) {
        Entity e = (Entity)(Object)this;
        return e.getDeltaMovement().lengthSqr() >= 256 ? acceleration.scale(0.5) : acceleration;
    }

    @WrapOperation(method="clipAndDamage", at=@At(value="INVOKE",
        target="Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"), require=2)
    private BlockHitResult cbchighspeedfix$sky(Level level, ClipContext context, Operation<BlockHitResult> original) {
        return Sky.clip(level,context,original);
    }
}
