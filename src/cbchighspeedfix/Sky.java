package cbchighspeedfix;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.fml.ModList;

/** Only shortcut block/fluid clips. CBC's entity sweep and fuze hooks still run. */
public final class Sky {
    private static final boolean FAST = !Boolean.getBoolean("cbchighspeedfix.disableSkyShortcut")
        && !ModList.get().isLoaded("sable") && !ModList.get().isLoaded("aeronautics")
        && !ModList.get().isLoaded("valkyrienskies") && !ModList.get().isLoaded("simulated");

    public static BlockHitResult clip(Level level, ClipContext context, Operation<BlockHitResult> original) {
        Vec3 from = context.getFrom(), to = context.getTo();
        if (FAST && !level.isClientSide() && Math.min(from.y,to.y) >= level.getMaxBuildHeight()) {
            Vec3 back = from.subtract(to);
            return BlockHitResult.miss(to, Direction.getNearest(back.x,back.y,back.z),BlockPos.containing(to));
        }
        return original.call(level,context);
    }
}
