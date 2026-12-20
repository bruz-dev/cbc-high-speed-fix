package cbchighspeedfix.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import cbchighspeedfix.Flight;

@Mixin(Entity.class)
abstract class EntityMixin {
    @Inject(method="onAddedToLevel", at=@At("RETURN"), remap=false)
    private void cbchighspeedfix$spawn(CallbackInfo ci) {
        if (this instanceof Flight.Shot && ((Entity)(Object)this).level() instanceof ServerLevel) Flight.watch((Entity)(Object)this);
    }

    // NeoForge appends an eager getChunk whose result is discarded (POP).
    // Suppress only this call. Never change Level.getChunk's global contract.
    @WrapOperation(method="setPosRaw", at=@At(value="INVOKE",
        target="Lnet/minecraft/world/level/Level;getChunk(II)Lnet/minecraft/world/level/chunk/LevelChunk;"))
    private LevelChunk cbchighspeedfix$move(Level level, int x, int z, Operation<LevelChunk> original) {
        if (!(this instanceof Flight.Shot) || !(((Entity)(Object)this).level() instanceof ServerLevel)) return original.call(level, x, z);
        Flight.watch((Entity)(Object)this);
        return null;
    }

    // Without this a hidden section can start entity-region IO and unload a live shot.
    @Inject(method="shouldBeSaved", at=@At("HEAD"), cancellable=true)
    private void cbchighspeedfix$transient(CallbackInfoReturnable<Boolean> ci) {
        if (!(this instanceof Flight.Shot) || !(((Entity)(Object)this).level() instanceof ServerLevel)) return;
        Entity e = (Entity)(Object)this;
        if (!((ServerLevel)e.level()).isPositionEntityTicking(e.blockPosition()))
            ci.setReturnValue(false);
    }
}
