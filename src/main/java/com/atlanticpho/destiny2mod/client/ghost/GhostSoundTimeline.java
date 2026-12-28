package com.atlanticpho.destiny2mod.client.ghost;

import java.util.*;

/** Pure event cursor: late tracking/reload skips historical voices; loop boundaries fire once. */
public final class GhostSoundTimeline {
    public record Marker(double seconds, String sound) {}
    private String key;
    private double previous;
    public String key() { return key; }
    public List<String> advance(String newKey, double now, double duration, boolean loop, List<Marker> markers) {
        if (!Double.isFinite(now) || !Double.isFinite(duration) || now < 0 || duration <= 0) return List.of();
        if (!Objects.equals(key, newKey)) {
            key = newKey;
            previous = now <= .25 ? -1e-7 : now;
        }
        if (now < previous) { previous = now; return List.of(); }
        double from = Math.max(previous, now - .25);
        List<String> result=null;
        long first = loop ? Math.max(0, (long) Math.floor(from / duration)) : 0;
        long last = loop ? (long) Math.floor(now / duration) : 0;
        for (long cycle = first; cycle <= last; cycle++) for (Marker marker : markers) {
            double at = cycle * duration + marker.seconds();
            if(at>from&&at<=now){if(result==null)result=new ArrayList<>();result.add(marker.sound());}
        }
        previous = now;
        return result==null?List.of():result;
    }
}
