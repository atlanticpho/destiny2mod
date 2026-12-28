package com.atlanticpho.destiny2mod.combat;

import java.util.function.LongSupplier;

/** One charge per accepted discharge. The owner supplies cancellation and weapon identity. */
public final class WeaponChargeClock {
    private final LongSupplier clock;
    private String request;
    private long started, duration;
    public WeaponChargeClock() { this(System::nanoTime); }
    public WeaponChargeClock(LongSupplier clock) { this.clock = clock; }
    public void begin(String token, long millis) {
        if (token == null || token.isEmpty() || millis < 1 || millis > 60000)
            throw new IllegalArgumentException("Invalid weapon charge");
        if (token.equals(request)) return;
        request = token; started = clock.getAsLong(); duration = millis * 1_000_000L;
    }
    public boolean ready(String token) {
        return request != null && request.equals(token) && clock.getAsLong() - started >= duration;
    }
    public boolean consume(String token) {
        if (!ready(token)) return false;
        clear(); return true;
    }
    public boolean perfectRelease(String token){
        if(request==null||!request.equals(token))return false;
        long over=clock.getAsLong()-started-duration;
        return over>=0&&over<=500_000_000L;
    }
    public double fraction(String token) {
        return request != null && request.equals(token)
            ? Math.clamp((double)(clock.getAsLong()-started)/duration,0,1) : 0;
    }
    public void clear() { request = null; }
}
