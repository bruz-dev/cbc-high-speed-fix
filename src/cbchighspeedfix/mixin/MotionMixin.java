package cbchighspeedfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import cbchighspeedfix.Flight;

@Mixin(targets={"rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile",
    "rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile",
    "rbasamoyai.createbigcannons.munitions.autocannon.AbstractAutocannonProjectile"}, remap=false)
abstract class MotionMixin {
    @ModifyExpressionValue(method="tick", at=@At(value="INVOKE",
        target="Lnet/minecraft/world/level/Level;hasChunk(II)Z"))
    private boolean cbchighspeedfix$moveAllowed(boolean loaded) {
        return loaded || Flight.high(this);
    }
}
