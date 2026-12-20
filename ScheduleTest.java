import cbchighspeedfix.Schedule;
import java.util.*;
public final class ScheduleTest {
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        Schedule<Integer> s = new Schedule<>();
        int[] counts = new int[512];
        for (int i=0;i<counts.length;i++) s.watch(i);
        Random random = new Random(42);
        for (int tick=1;tick<=2000;tick++) {
            s.begin();
            for (int i=0;i<counts.length;i++) {
                if (random.nextBoolean()) { s.visited(i); ++counts[i]; }
                s.watch(i);
            }
            s.finish(e -> true, e -> true, e -> { s.visited(e); ++counts[e]; });
            for (int count : counts) check(count == tick);
        }
        s.begin();
        s.finish(e -> e < 2, e -> e != 0, e -> { check(e == 1); s.watch(2); ++counts[e]; });
        check(counts[0]==2000 && counts[1]==2001);
        s.begin();
        s.finish(e -> false, e -> true, e -> check(false));
        s.begin();
        s.finish(e -> true, e -> true, e -> check(false));
        s.watch(4);
        s.finish(e -> true, e -> true, e -> check(false));
        s.begin();
        s.finish(e -> true, e -> true, e -> { s.watch(5); ++counts[e]; });
        check(counts[4]==2001 && counts[5]==2000);
        s.begin();
        s.finish(e -> true, e -> true, e -> ++counts[e]);
        check(counts[4]==2002 && counts[5]==2001);
        System.out.println("PASS: 1,024,000 mixed tick decisions plus freeze, removal and spawn tests");
    }
}
