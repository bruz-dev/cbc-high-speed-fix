import cbchighspeedfix.*;
import java.util.*;

public class FlightTest {
    static void check(boolean b) { if (!b) throw new AssertionError(); }
    static long key(int x,int z) { return ((long)x<<32) | (z&0xffffffffL); }
    static Set<Long> path(double x,double y,double z,double a,double b,double c) {
        Set<Long> set = new HashSet<>();
        check(Corridor.trace(x,y,z,a,b,c,-64,320,(u,v)->{set.add(key(u,v));return true;}));
        return set;
    }
    public static void main(String[] args) {
        check(path(0,320,0,30000,320,-30000).isEmpty());
        check(path(0,321,0,30000,900,-30000).isEmpty());
        check(path(0,319.999,0,30000,319.999,0).size()==1877);
        check(path(.5,100,.5,30000.5,100,30000.5).size()==5626);
        check(path(.5,100,.5,-29999.5,100,-29999.5).size()==5626);
        check(path(.5,420,.5,320.5,220,.5).size()==11);
        check(path(.5,220,.5,320.5,420,.5).size()==11);
        check(path(0,-65,0,100,-66,200).isEmpty());
        check(path(-16,0,-16,-16,0,-16).equals(Set.of(key(-1,-1))));
        Random r = new Random(47);
        for(int i=0;i<5000;i++){
            double x=r.nextDouble(-30000,30000), z=r.nextDouble(-30000,30000), y=r.nextDouble(-200,800);
            double a=x+r.nextDouble(-5000,5000),c=z+r.nextDouble(-5000,5000),b=r.nextDouble(-200,800);
            var set=path(x,y,z,a,b,c);
            check(set.equals(path(a,b,c,x,y,z)));
            for(int j=0;j<=1000;j++){
                double t=j*.001,h=y+(b-y)*t;
                if(h>=-64 && h<320) check(set.contains(key((int)Math.floor((x+(a-x)*t)/16),
                    (int)Math.floor((z+(c-z)*t)/16))));
            }
        }
        System.out.println("PASS: ceiling, return, exact seams, 30 km, 5000 reversible rays and 5005000 samples");
        Requests q = new Requests(48);
        Map<Long,Integer> issued = new HashMap<>();
        int[] tick={0}, fresh={0}, calls={0};
        boolean all=false;
        for(;tick[0]<1000&&!all;tick[0]++) {
            q.begin();
            all=true;
            fresh[0]=calls[0]=0;
            for(int j=0;j<8;j++)for(long k=0;k<1876;k++)
                all &= q.need(k,id->{calls[0]++;return issued.containsKey(id)&&tick[0]-issued.get(id)>=10;},
                            id->check(issued.containsKey(id)));
            q.flush(6,id->{check(issued.putIfAbsent(id,tick[0])==null);fresh[0]++;},id->check(false));
            check(fresh[0]<=6 && calls[0]==1876);
            if(tick[0]==9)check(issued.size()==48);
        }
        check(all && issued.size()==1876);
        q.begin();
        q.need(-1,id->false,id->check(false));
        q.flush(0,id->check(false),id->check(false));
        for(int i=0;i<45;i++){q.begin();q.flush(6,id->check(false),id->{});}
        check(!q.need(0,id->false,id->check(false)));
        q.flush(6,id->check(id==0),id->check(false));
        System.out.println("PASS: shared cold paths, expiry, stale cancellation, request and backlog limits");
    }
}
