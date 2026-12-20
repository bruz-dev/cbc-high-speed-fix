package cbchighspeedfix.mixin;

import cbchighspeedfix.Sky;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets="rbasamoyai.createbigcannons.munitions.fuzes.ProximityFuzeItem", remap=false)
abstract class ProximityMixin {
    // CBC casts a stem and extension for every sample of the armed fuze's grid.
    // Verify each offset independently. A clear centreline says nothing about its neighbours.
    @WrapOperation(method="onProjectileClip", at=@At(value="INVOKE",
        target="Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"), require=2)
    private BlockHitResult cbchighspeedfix$probe(Level level, ClipContext context, Operation<BlockHitResult> original) {
        return Sky.clip(level,context,original);
    }
}
