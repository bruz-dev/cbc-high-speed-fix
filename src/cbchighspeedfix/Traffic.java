package cbchighspeedfix;

import java.util.Comparator;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import net.minecraft.server.level.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class Traffic implements Corridor.Visit {
    private static final TicketType<ChunkPos> PATH = TicketType.create("cbchighspeedfix_path",
        Comparator.comparingLong(ChunkPos::toLong), 40);
    private static final int BUDGET = Math.clamp(Integer.getInteger("cbchighspeedfix.columnsPerTick", 1),1,64);
    private static final int LIMIT = Math.clamp(Integer.getInteger("cbchighspeedfix.maxInFlight", 4),1,64);
    private final Requests requests = new Requests(LIMIT);
    private final LongPredicate probe = this::loaded;
    private final LongConsumer acquire = this::request, release = this::release;
    private ServerLevel level;

    public void begin(ServerLevel level) {
        this.level = level;
        requests.begin();
    }
    private void request(long key) {
        ChunkPos p = new ChunkPos(key);
        // Radius zero requests FULL without simulating the entire corridor.
        level.getChunkSource().addRegionTicket(PATH,p,0,p);
    }
    private void release(long key) {
        ChunkPos p = new ChunkPos(key);
        level.getChunkSource().removeRegionTicket(PATH,p,0,p);
    }
    private boolean loaded(long key) {
        int x = ChunkPos.getX(key), z = ChunkPos.getZ(key);
        return level.areEntitiesLoaded(key) && level.getChunkSource().hasChunk(x,z)
            && level.getChunkSource().getChunkNow(x,z) != null;
    }
    public boolean check(int x, int z) {
        return requests.need(ChunkPos.asLong(x,z), probe, acquire);
    }
    public boolean stop() { return requests.stop(); }
    public void flush() { requests.flush(BUDGET,acquire,release); }
    public boolean ready(Entity e) {
        if (level == null || e.level()!=level) return true;
        Flight.Round round = e instanceof Flight.Round r ? r : null;
        if (round != null && round.cbchighspeedfix$discarding()) return true;
        requests.startPath();
        Vec3 p = e.position();
        int bottom = level.getMinBuildHeight(), top = level.getMaxBuildHeight();
        if (p.y >= bottom && p.y < top && !check(e.chunkPosition().x,e.chunkPosition().z)) return false;
        if (round == null || round.cbchighspeedfix$grounded()) return true;
        Vec3 queued = round.cbchighspeedfix$queued();
        Vec3 v = queued == null ? e.getDeltaMovement() : queued;
        if (queued != null && v.lengthSqr() < 1e-4) return true;
        if (queued != null) {
            // Drag depends on the not-yet-installed rebound velocity. Bound its horizontal
            // displacement by the undamped path instead of altering entity state.
            if (p.y >= top && p.y+Math.min(0,v.y)+Math.min(0,e.getGravity()) >= top) return true;
            return Corridor.trace(p.x,bottom,p.z,p.x+v.x,bottom,p.z+v.z,bottom,top,this);
        }
        Vec3 a = round.cbchighspeedfix$forces(p,v);
        Vec3 half = a.scale(0.5);
        Vec3 move = p.add(v).add(half);
        if (p.y >= top && move.y >= top && p.y + (v.y + (v.lengthSqr() < 256 ? a.y : half.y)) >= top)
            return true;
        boolean ok = trace(p,move,bottom,top);
        if (stop()) return false;
        // CBC adds in a different order for clipping. Only merge identical endpoints.
        Vec3 clip = p.add(v.add(v.lengthSqr() < 256 ? a : half));
        if (!move.equals(clip)) ok &= trace(p,clip,bottom,top);
        return ok;
    }
    private boolean trace(Vec3 p, Vec3 end, int bottom, int top) {
        return Corridor.trace(p.x,p.y,p.z,end.x,end.y,end.z,bottom,top,this);
    }
}
