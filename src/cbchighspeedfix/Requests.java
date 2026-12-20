package cbchighspeedfix;

import java.util.*;
import java.util.function.*;

/** One level, one server thread. Refresh held columns separately from the cold-start budget. */
public final class Requests {
    private final Map<Long,Long> leases = new HashMap<>();
    private final LinkedHashSet<Long> pending = new LinkedHashSet<>();
    private final Map<Long,Boolean> checked = new HashMap<>();
    private final Map<Long,Long> inFlight = new HashMap<>();
    private long epoch;
    public void begin() {
        ++epoch;
        checked.clear();
        inFlight.values().removeIf(start -> epoch-start >= 200);
        leases.values().removeIf(last -> epoch-last >= 40);
    }
    public boolean need(long key, LongPredicate loaded, LongConsumer ticket) {
        Boolean cached = checked.get(key);
        if (cached != null) return cached;
        boolean ready = loaded.test(key);
        if (ready) inFlight.remove(key);
        Long last = leases.get(key);
        if (last != null) {
            if (epoch-last >= 20) {
                ticket.accept(key);
                leases.put(key,epoch);
            }
        } else if (!ready) pending.add(key);
        checked.put(key,ready);
        return ready;
    }
    public void flush(int budget, LongConsumer ticket) {
        inFlight.keySet().retainAll(checked.keySet());
        budget = Math.min(budget, 48-inFlight.size());
        Iterator<Long> it = pending.iterator();
        while (it.hasNext()) {
            long key = it.next();
            if (!Boolean.FALSE.equals(checked.get(key))) { it.remove(); continue; }
            if (budget <= 0) continue;
            ticket.accept(key);
            leases.put(key,epoch);
            inFlight.put(key,epoch);
            it.remove();
            --budget;
        }
    }
}
