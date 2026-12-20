package cbchighspeedfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;

@Mixin(targets={"rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption",
    "rbasamoyai.createbigcannons.cannon_control.contraption.MountedAutocannonContraption"}, remap=false)
abstract class LaunchMixin {
    // Inspect world height before CBC translates coordinates for Sable.
    @WrapOperation(method="fireShot", at=@At(value="INVOKE",
        target="Lrbasamoyai/createbigcannons/CBCCompatTransformers;transformBlockPos(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;"))
    private BlockPos cbchighspeedfix$launch(Level level, BlockPos pos, Operation<BlockPos> original,
                                    @Share("high") LocalBooleanRef high) {
        high.set(pos.getY() >= level.getMaxBuildHeight());
        return original.call(level, pos);
    }

    @WrapWithCondition(method="fireShot", at=@At(value="INVOKE",
        target="Lrbasamoyai/ritchiesprojectilelib/RitchiesProjectileLib;queueForceLoad(Lnet/minecraft/server/level/ServerLevel;II)V"))
    private boolean cbchighspeedfix$launchTicket(ServerLevel level, int x, int z,
                                         @Share("high") LocalBooleanRef high) {
        return !high.get();
    }
}
