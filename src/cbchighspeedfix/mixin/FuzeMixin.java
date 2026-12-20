package cbchighspeedfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import cbchighspeedfix.Flight;

@Mixin(targets={"rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBigCannonProjectile",
    "rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakAutocannonProjectile"}, remap=false)
abstract class FuzeMixin {
    @ModifyExpressionValue(method="canDetonate", at=@At(value="INVOKE",
        target="Lnet/minecraft/world/level/Level;hasChunkAt(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean cbchighspeedfix$fuzeAllowed(boolean loaded) {
        return loaded || Flight.high(this);
    }
}
