import cbchighspeedfix.*;
import java.util.*;

public final class PerformanceTest implements Corridor.Visit {
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }

    final Requests requests = new Requests(4);
    final Map<Long,Integer> held = new HashMap<>();
    int tick, issued, probes, peak, releases, starts;
    boolean loaded(long id) {
        ++probes;
        return held.containsKey(id) && tick - held.get(id) >= 10;
    }
    void acquire(long id) {
        if (held.putIfAbsent(id,tick) == null) {
            ++issued;
            check(++starts == 1);
        }
    }
    public boolean check(int x, int z) {
        return requests.need(FlightTest.key(x,z),this::loaded,this::acquire);
    }
    public boolean stop() { return requests.stop(); }
    void begin() { tick++; starts = 0; requests.begin(); }
    void flush() {
        requests.flush(1,this::acquire,id->{check(held.remove(id)!=null); ++releases;});
        int cold = 0;
        for (int start : held.values()) if (tick-start < 10) ++cold;
        check(cold <= 4);
        peak = Math.max(peak,held.size());
    }
    boolean step(double x,double end) {
        requests.startPath();
        return Corridor.trace(x,150,.5,end,150,.5,-64,320,this);
    }
    void flight() {
        // Eight shots share the same 400 blocks/s path. Hold each full physics
        // step until every touched column has finished its simulated 10-tick load.
        for (double x=.5; x<30000.5;) {
            begin();
            boolean ready = step(x,x+20);
            int count = probes;
            for(int i=1;i<8;++i) check(step(x,x+20)==ready);
            check(probes == count);
            flush();
            if (ready) {
                for (long id : FlightTest.path(x,150,.5,x+20,150,.5)) check(loaded(id));
                x += 20;
            }
            check(tick < 30000);
        }
        begin(); flush(); begin(); flush();
        check(held.isEmpty() && issued==1876 && releases==issued && peak<=5);
        System.out.println("PASS shared 30 km, 400 blocks/s simulated flight: "+issued+
            " distinct loads, "+peak+" peak tickets, "+tick+" server ticks including waits and cleanup");
    }
    void backlog() {
        for(int i=0;i<10;++i) {
            begin();
            int before = probes;
            check(!step(.5,30000.5));
            check(probes-before <= 8);
            flush();
        }
        check(issued==4);
        System.out.println("PASS stalled 30 km ray: "+probes+" probes over ten ticks, "+issued+" starts");
        begin(); flush(); begin(); flush();
        check(held.isEmpty());
    }
    static void stalled() {
        Requests q = new Requests(1);
        List<Long> starts = new ArrayList<>(), releases = new ArrayList<>();
        for (int i=0;i<=200;i++) {
            q.begin();
            for(long key=1;key<=2;key++) {
                q.startPath();
                check(!q.need(key,id->false,id->check(id==1)));
            }
            q.flush(1,starts::add,releases::add);
        }
        check(starts.equals(List.of(1L,2L)) && releases.equals(List.of(1L)));
        System.out.println("PASS stuck request yields its slot to another shot");
    }
    static void air() {
        int[] calls = {0};
        AirPath.Sections empty = (x,z,a,b)->{++calls[0];return true;};
        check(AirPath.clear(.5,500,.5,30000.5,330,.5,-64,320,empty));
        check(calls[0]==0);
        check(AirPath.clear(.5,150,.5,30000.5,150,.5,-64,320,empty));
        check(calls[0]==1876);
        check(!AirPath.clear(.5,150,.5,30000.5,150,.5,-64,320,(x,z,a,b)->x!=1500));
        check(!AirPath.clear(.5,350,.5,32.5,300,32.5,-64,320,(x,z,a,b)->x!=2 || z!=1));
        check(!AirPath.clear(0,350,0,0,-100,0,-64,320,(x,z,a,b)->a!=-4 || b!=19));
        check(!AirPath.clear(1,321,0,100,320,0,-64,320,(x,z,a,b)->false));
        Random random = new Random(501);
        for(int i=0;i<10000;++i) {
            double x=random.nextDouble(-200,200), y=random.nextDouble(-100,500), z=random.nextDouble(-200,200);
            double dx=random.nextDouble(-500,500),dy=random.nextDouble(-600,600),dz=random.nextDouble(-500,500);
            double t=random.nextDouble(), h=y+t*dy;
            if (h < -64 || h >= 320) continue;
            int bx=(int)Math.floor((x+t*dx)/16), bz=(int)Math.floor((z+t*dz)/16), by=(int)Math.floor(h/16);
            check(!AirPath.clear(x,y,z,x+dx,y+dy,z+dz,-64,320,
                (u,v,a,b)->u!=bx || v!=bz || by<a || by>b));
        }
        System.out.println("PASS air shortcut, return, corners, negative sections and randomized obstacles");
    }
    public static void main(String[] args) {
        air();
        stalled();
        new PerformanceTest().backlog();
        new PerformanceTest().flight();
    }
}
