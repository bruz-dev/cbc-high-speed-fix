package cbchighspeedfix.mixin;

import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import cbchighspeedfix.*;

@Mixin(ServerLevel.class)
abstract class ServerMixin implements Flight.Tracker {
    @Unique private final Schedule<Entity> cbchighspeedfix$flights = new Schedule<>();
    @Unique private final Traffic cbchighspeedfix$traffic = new Traffic();
    public void cbchighspeedfix$watch(Entity entity) { cbchighspeedfix$flights.watch(entity); }

    @Inject(method="tick", at=@At("HEAD"))
    private void cbchighspeedfix$begin(BooleanSupplier time, CallbackInfo ci) {
        cbchighspeedfix$flights.begin();
        cbchighspeedfix$traffic.begin((ServerLevel)(Object)this);
    }

    @Inject(method="tickNonPassenger", at=@At("HEAD"), cancellable=true)
    private void cbchighspeedfix$visited(Entity e, CallbackInfo ci) {
        if (!(e instanceof Flight.Shot)) return;
        cbchighspeedfix$flights.visited(e);
        // Hold before tickCount, event callbacks, fuse countdown and physics.
        if (!cbchighspeedfix$traffic.ready(e)) ci.cancel();
    }

    // Entity management runs even when the empty dimension skips the normal entity loop.
    @Inject(method="tick", at=@At(value="INVOKE",
        target="Lnet/minecraft/world/level/entity/PersistentEntitySectionManager;tick()V"))
    private void cbchighspeedfix$finish(BooleanSupplier time, CallbackInfo ci) {
        ServerLevel level = (ServerLevel)(Object)this;
        cbchighspeedfix$flights.finish(
            e -> !e.isRemoved() && e.level() == level,
            e -> !e.isPassenger() && !level.tickRateManager().isEntityFrozen(e),
            e -> {
                e.checkDespawn();
                if (!e.isRemoved()) level.guardEntityTick(level::tickNonPassenger, e);
            });
        cbchighspeedfix$traffic.flush();
    }
}
