package cbchighspeedfix.mixin;

import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import cbchighspeedfix.Flight;

@Mixin(targets={"rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile",
    "rbasamoyai.createbigcannons.munitions.fragment_burst.CBCProjectileBurst"}, remap=false)
abstract class TicketMixin implements Flight.Shot {
    @WrapWithCondition(method="tick", at=@At(value="INVOKE",
        target="Lrbasamoyai/ritchiesprojectilelib/RitchiesProjectileLib;queueForceLoad(Lnet/minecraft/server/level/ServerLevel;II)V"))
    private boolean cbchighspeedfix$ticket(ServerLevel level, int x, int z) {
        if (Flight.high(this)) return false;
        // The RPL queue synchronously probes chunks. Traffic prepares every airborne round,
        // including TNT shots below 320 blocks/second and rounds slowed by drag.
        if (this instanceof Flight.Round round && !round.cbchighspeedfix$grounded())
            return false;
        return true;
    }
}
