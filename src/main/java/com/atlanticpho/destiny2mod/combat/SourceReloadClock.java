package com.atlanticpho.destiny2mod.combat;

/** Native mode-2 animation rate: original full clip / evaluated full duration.
 * Content-row feed and readiness are independent earlier deadlines. */
public record SourceReloadClock(double originalCompletionSeconds, double originalClipSeconds,
                                int completionMillis, double feedFraction, double readyFraction) {
    public SourceReloadClock(double originalCompletionSeconds, double originalClipSeconds, int completionMillis) {
        this(originalCompletionSeconds, originalClipSeconds, completionMillis, 1, 1);
    }
    public SourceReloadClock {
        if (!Double.isFinite(originalCompletionSeconds) || originalCompletionSeconds < .05
                || originalCompletionSeconds > 30 || !Double.isFinite(originalClipSeconds)
                || originalClipSeconds <= 0 || completionMillis <= 0
                || !Double.isFinite(feedFraction) || feedFraction < 0 || feedFraction > 1
                || !Double.isFinite(readyFraction) || readyFraction < 0 || readyFraction > 1)
            throw new IllegalArgumentException("Invalid source reload clock");
    }

    public double playbackRate() { return originalClipSeconds * 1000 / completionMillis; }
    public double animationMillis() { return originalClipSeconds * 1000 / playbackRate(); }
    public double feedMillis() { return completionMillis * feedFraction; }
    public double readyMillis() { return completionMillis * Math.max(feedFraction, readyFraction); }
    public double markerMillis(double originalSeconds) { return originalSeconds * 1000 / playbackRate(); }
    public SourceReloadClock withCompletionMillis(int duration) {
        return new SourceReloadClock(originalCompletionSeconds, originalClipSeconds, duration, feedFraction, readyFraction);
    }
}
