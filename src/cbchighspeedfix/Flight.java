package cbchighspeedfix;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public final class Flight {
    private Flight() {}
    // Implemented by CBC base classes only. No CBC class resolution during Entity bootstrap.
    public interface Shot {}
    public interface Round extends Shot {
        boolean cbchighspeedfix$discarding();
        boolean cbchighspeedfix$grounded();
        net.minecraft.world.phys.Vec3 cbchighspeedfix$queued();
        net.minecraft.world.phys.Vec3 cbchighspeedfix$forces(net.minecraft.world.phys.Vec3 p, net.minecraft.world.phys.Vec3 v);
    }
    public interface Tracker { void cbchighspeedfix$watch(Entity entity); }
    public static boolean high(Object object) {
        return object instanceof Shot && object instanceof Entity e
            && e.level() instanceof ServerLevel level && e.getY() >= level.getMaxBuildHeight();
    }
    public static void watch(Entity e) {
        ((Tracker)e.level()).cbchighspeedfix$watch(e);
    }
}
