package com.atlanticpho.destiny2mod.client.animation;

import java.lang.management.ManagementFactory;
import java.util.List;

/** Same isolated controller workload for both saved-before and current classes. No game runs. */
public final class AnimationControllerAllocationProbe {
    private static final class Runner extends ObjectAnimationRunner {
        long updates;
        Runner() { super(new ObjectAnimation("allocation-probe")); }
        @Override public boolean isRunning() { return true; }
        @Override public boolean isHolding() { return false; }
        @Override public boolean isPausing() { return false; }
        @Override public boolean isTransitioning() { return false; }
        @Override public boolean isStopped() { return false; }
        @Override public void update(boolean blend) { updates++; }
    }
    private static final class Controller extends AnimationController {
        Controller(DiscreteTrackArray tracks) {
            super(List.of(), (node, type) -> null);
            tracks.ensureCapacity(2);
            for (int i = 0; i < 8; i++) {
                tracks.assignNewTrack(i % 2);
                currentRunners.add(new Runner());
            }
            setUpdatingTrackArray(tracks);
        }
        long updates() {
            long count = 0;
            for (var runner : currentRunners) count += ((Runner) runner).updates;
            return count;
        }
    }
    public static void main(String[] args) {
        var controller = new Controller(new DiscreteTrackArray());
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        bean.setThreadAllocatedMemoryEnabled(true);
        for (int i = 0; i < 50_000; i++) controller.update();
        int frames = 200_000;
        long thread = Thread.currentThread().threadId();
        long allocated = bean.getThreadAllocatedBytes(thread), started = System.nanoTime();
        for (int i = 0; i < frames; i++) controller.update();
        long nanos = System.nanoTime() - started;
        allocated = bean.getThreadAllocatedBytes(thread) - allocated;
        if (controller.updates() != 8L * (50_000 + frames)) throw new AssertionError("The workload changed");
        System.out.println("{\"label\":\"" + (args.length == 0 ? "current" : args[0])
                + "\",\"frames\":" + frames + ",\"runner_updates\":" + controller.updates()
                + ",\"allocated_bytes\":" + allocated + ",\"elapsed_ns\":" + nanos
                + ",\"real_client\":false}");
    }
}
