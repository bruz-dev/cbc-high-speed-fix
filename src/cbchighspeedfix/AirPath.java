package cbchighspeedfix;

/** Conservative proof for both collider and fluid rays. Any uncertainty falls back to CBC. */
public final class AirPath implements Corridor.Visit {
    @FunctionalInterface
    public interface Sections {
        boolean empty(int x, int z, int firstY, int lastY);
    }

    private final Sections sections;
    private final int first, last;
    private AirPath(Sections sections, int first, int last) {
        this.sections = sections;
        this.first = first;
        this.last = last;
    }

    public boolean check(int x, int z) { return sections.empty(x,z,first,last); }
    public boolean stop() { return true; }

    public static boolean clear(double x, double y, double z, double ex, double ey, double ez,
                                int bottom, int top, Sections sections) {
        // Include vanilla's endpoint extension. Test the full vertical range in each
        // column so horizontal corners and simultaneous Y crossings are conservative.
        double pad = Math.abs(ey-y) * 1e-7;
        double low = Math.min(y,ey) - pad, high = Math.max(y,ey) + pad;
        if (!Double.isFinite(low) || !Double.isFinite(high)) return false;
        if (low >= top || high < bottom) return true;
        double dx = ex-x, dz = ez-z;
        if (dx*dx + dz*dz + (ey-y)*(ey-y) < 256) return false;
        int first = (int)Math.floor(Math.max(bottom,low)) >> 4;
        int last = (int)Math.floor(Math.min(top-1,high)) >> 4;
        // Project at constant height to include the extended X/Z endpoints too.
        return Corridor.trace(x,0,z,ex,0,ez,-1,1,new AirPath(sections,first,last));
    }
}
