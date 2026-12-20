package cbchighspeedfix;

import java.util.*;
import java.util.function.*;

/** Server-thread state for one dimension. Never retain a chunk or a projectile. */
public final class Requests {
    private static final class Lease {
        long renewed, used, started;
        Lease(long now) { started = renewed = used = now; }
    }

    private final Map<Long,Lease> leases = new HashMap<>();
    private final LinkedHashSet<Long> pending = new LinkedHashSet<>();
    private final Map<Long,Boolean> checked = new HashMap<>();
    private final int limit;
    private long epoch;
    private int waiting;
    public void startPath() { waiting = 0; }
    public boolean stop() { return waiting >= limit; }

    public Requests(int limit) {
        if (limit < 1) throw new IllegalArgumentException();
        this.limit = limit;
    }

    public void begin() {
        ++epoch;
        if (!checked.isEmpty()) checked.clear();
    }

    public boolean need(long key, LongPredicate loaded, LongConsumer ticket) {
        Boolean cached = checked.get(key);
        if (cached != null) {
            if (!cached && pending.contains(key)) ++waiting;
            return cached;
        }
        boolean ready = loaded.test(key);
        Lease lease = leases.get(key);
        if (lease != null) {
            lease.used = epoch;
            if (ready) lease.started = epoch;
            if (epoch - lease.renewed >= 20) {
                ticket.accept(key);
                lease.renewed = epoch;
            }
        } else if (!ready) {
            pending.add(key);
            ++waiting;
        }
        checked.put(key, ready);
        return ready;
    }

    public void flush(int budget, LongConsumer ticket, LongConsumer release) {
        // All shots have voted. Keep the entire required prefix while waiting for
        // the rest of a long step, but drop the trail after one tick of grace.
        int available = limit;
        var held = leases.entrySet().iterator();
        while (held.hasNext()) {
            var entry = held.next();
            // A stuck load must eventually yield its slot to other shots.
            if (epoch - entry.getValue().used >= 2 || epoch - entry.getValue().started >= 200) {
                release.accept(entry.getKey());
                held.remove();
            } else if (!Boolean.TRUE.equals(checked.get(entry.getKey()))) {
                --available;
            }
        }
        budget = Math.min(budget, available);
        Iterator<Long> it = pending.iterator();
        while (it.hasNext()) {
            Long key = it.next();
            if (!Boolean.FALSE.equals(checked.get(key))) { it.remove(); continue; }
            if (budget <= 0) continue;
            ticket.accept(key);
            leases.put(key, new Lease(epoch));
            it.remove();
            --budget;
        }
    }
}
