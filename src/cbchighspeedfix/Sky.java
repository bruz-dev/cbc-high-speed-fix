package cbchighspeedfix;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.fml.ModList;

/** Only shortcut block/fluid clips. CBC's entity sweep and fuze hooks still run. */
public final class Sky {
    private static final boolean FAST = !Boolean.getBoolean("cbchighspeedfix.disableSkyShortcut")
        && !ModList.get().isLoaded("sable") && !ModList.get().isLoaded("aeronautics")
        && !ModList.get().isLoaded("valkyrienskies") && !ModList.get().isLoaded("simulated");

    private static boolean empty(ServerLevel level, int x, int z, int first, int last) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(x,z);
        if (chunk == null) return false;
        for (int y = first; y <= last; ++y) {
            if (!chunk.getSection(level.getSectionIndexFromSectionY(y)).hasOnlyAir()) return false;
        }
        return true;
    }

    public static BlockHitResult clip(Level level, ClipContext context, Operation<BlockHitResult> original) {
        Vec3 from = context.getFrom(), to = context.getTo();
        if (FAST && level instanceof ServerLevel server &&
            AirPath.clear(from.x,from.y,from.z,to.x,to.y,to.z,level.getMinBuildHeight(),level.getMaxBuildHeight(),
                (x,z,first,last) -> empty(server,x,z,first,last))) {
            Vec3 back = from.subtract(to);
            return BlockHitResult.miss(to, Direction.getNearest(back.x,back.y,back.z),BlockPos.containing(to));
        }
        return original.call(level,context);
    }
}
