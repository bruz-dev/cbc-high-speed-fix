package cbchighspeedfix;

/** Enumerate columns touched by a horizontal projection clipped to the build slab. */
public final class Corridor {
    private Corridor() {}
    public interface Visit {
        boolean check(int x, int z);
        // A partial scan can only reject a step, never authorize movement.
        default boolean stop() { return false; }
    }
    private static int column(double coordinate) {
        return (int)Math.floor(coordinate / 16.0);
    }

    public static boolean trace(double x, double y, double z, double ex, double ey, double ez,
                                int bottom, int top, Visit visit) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z) ||
            !Double.isFinite(ex) || !Double.isFinite(ey) || !Double.isFinite(ez)) return false;
        if (Math.min(y, ey) >= top || Math.max(y, ey) < bottom) return true;
        double lo = 0, hi = 1;
        if (ey != y) {
            double a = (bottom-y)/(ey-y), b = (top-y)/(ey-y);
            lo = Math.max(0, Math.min(a,b));
            hi = Math.min(1, Math.max(a,b));
        }
        // Vanilla extends the clip ray slightly at both ends. Cover rounding at seams.
        if (lo == 0 && y >= bottom && y < top) lo -= 1e-7;
        if (hi == 1 && ey >= bottom && ey < top) hi += 1e-7;
        double dx = ex-x, dz = ez-z;
        double ax = x + lo*dx, az = z + lo*dz, bx = x + hi*dx, bz = z + hi*dz;
        if (Math.abs(ax)>30000016 || Math.abs(az)>30000016 ||
            Math.abs(bx)>30000016 || Math.abs(bz)>30000016) return false;
        int cx = column(ax), cz = column(az), tx = column(bx), tz = column(bz);
        int sx = Integer.compare(tx,cx), sz = Integer.compare(tz,cz);
        boolean ready = visit.check(cx,cz);
        while (cx != tx || cz != tz) {
            if (!ready && visit.stop()) return false;
            double fx = cx == tx ? Double.POSITIVE_INFINITY : ((cx+(sx>0?1:0))*16.0-ax)/(bx-ax);
            double fz = cz == tz ? Double.POSITIVE_INFINITY : ((cz+(sz>0?1:0))*16.0-az)/(bz-az);
            if (Math.abs(fx-fz) <= 1e-10) {
                ready &= visit.check(cx+sx,cz);
                ready &= visit.check(cx,cz+sz);
                cx += sx;
                cz += sz;
            } else if (fx < fz) cx += sx;
            else cz += sz;
            ready &= visit.check(cx,cz);
        }
        return ready;
    }
}
