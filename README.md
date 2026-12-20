# CBC High Speed Fix 0.3.0

For Minecraft 1.21.1, NeoForge 21.1.228, Create Big Cannons 5.11.7 and Ritchie's Projectile Library 2.1.2. Build with Java 21 and Gradle using `gradle build`. Replace the old mod jar with the new jar from `build/libs`.

## Flight and server cost

Above build height, a flight segment entirely in open sky needs no path tickets. Within build height, the server checks the swept path before advancing the round. If a required chunk or its entities are unavailable, the round waits before its physics and fuze tick. This can extend flight time over ungenerated terrain. A long single step must still hold all its required columns until it can proceed. The mod releases its tickets after two consecutive ticks without demand. Other tickets and Minecraft's own unload scheduling can keep those chunks resident.

The block and fluid ray shortcut also covers proximity fuze rays. For long rays inside build height it requires every relevant section to be loaded and entirely air. Anything uncertain falls back to normal clipping. Entity checks and fuze logic still run. Sable, Aeronautics, Valkyrien Skies and Simulated disable the shortcut for moving structures.

## Tuning

Optional JVM properties go before `-jar`. Limits apply per dimension to this mod's path tickets. They cannot limit terrain generation work triggered by other mods, TNT or explosions.

| JVM property and default | Effect |
| --- | --- |
| `-Dcbchighspeedfix.columnsPerTick=1` | New path tickets allowed per tick, 1–64 |
| `-Dcbchighspeedfix.maxInFlight=4` | Outstanding cold requests and per-path lookahead for new requests, 1–64 |
| `-Dcbchighspeedfix.disableSkyShortcut=false` | Set true to use normal block and fluid clips for compatibility testing |

Start with the defaults. Increasing both limits can reduce waits at the cost of higher load spikes. The previous admission limits were 6 and 48.

## Verification

Run the dependency-free tests with JDK 21 from the repository root in Bash.

```bash
javac -d build/checks src/cbchighspeedfix/{AirPath,Corridor,Requests,Schedule}.java FlightTest.java ScheduleTest.java PerformanceTest.java
for test in FlightTest ScheduleTest PerformanceTest; do java -cp build/checks "$test" || exit 1; done
```

For a server comparison, use copies of the same world and identical TNT charges, aim, fuze and mod settings. Record median and p95 MSPT separately for idle, launch, sustained flight and impact. Compare a pre-generated route and fresh terrain separately. Check flight duration, impact position, fuze activation and ticket cleanup. The standalone tests measure request counts and correctness under simulated delays. They cannot measure live server MSPT.
