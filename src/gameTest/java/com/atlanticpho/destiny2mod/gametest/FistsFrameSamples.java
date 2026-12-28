package com.atlanticpho.destiny2mod.gametest;

import java.util.ArrayDeque;
import jdk.jfr.*;

/** Optional validation addon. Times CPU wall intervals without requesting graphics readback. */
public final class FistsFrameSamples {
    @Name("destiny.FistsCpuPhase") @Threshold("2 ms") @StackTrace(false)
    static final class Sample extends Event { String phase; }
    private static final ThreadLocal<ArrayDeque<Sample>> samples=ThreadLocal.withInitial(ArrayDeque::new);
    public static void begin(String phase){var s=new Sample();s.phase=phase;s.begin();samples.get().push(s);}
    public static void end(){samples.get().pop().commit();}
}
