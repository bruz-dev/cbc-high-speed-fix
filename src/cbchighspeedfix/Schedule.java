package cbchighspeedfix;

import java.util.*;
import java.util.function.*;

/** Confined to one server level and its owner thread. Vanilla has first refusal. */
public final class Schedule<T> {
    private final Map<T,Long> watched = new LinkedHashMap<>();
    private long epoch;
    public void begin() { ++epoch; }
    public void watch(T e) { watched.putIfAbsent(e, epoch); }
    public void visited(T e) { watched.put(e, epoch); }

    public void finish(Predicate<T> keep, Predicate<T> ready, Consumer<T> tick) {
        if (watched.isEmpty()) return;
        // A fuze can remove other projectiles or create more during this pass.
        for (T e : new ArrayList<>(watched.keySet())) {
            if (!keep.test(e)) { watched.remove(e); continue; }
            if (watched.get(e) == epoch || !ready.test(e)) continue;
            visited(e);
            tick.accept(e);
            if (!keep.test(e)) watched.remove(e);
        }
    }
}
