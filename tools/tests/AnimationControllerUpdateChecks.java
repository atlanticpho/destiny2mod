package com.atlanticpho.destiny2mod.client.animation;

import java.util.ArrayList;
import java.util.List;

/** Exercises the public controller flow, including callbacks that change track layout. */
public final class AnimationControllerUpdateChecks {
    private static int checks;
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    private static final class Controller extends AnimationController {
        Controller() { super(List.of(), (node, type) -> null); }
        void install(int index, ObjectAnimationRunner runner) {
            while (currentRunners.size() <= index) currentRunners.add(null);
            currentRunners.set(index, runner);
        }
    }
    private static class Runner extends ObjectAnimationRunner {
        final int id;
        final List<String> calls;
        Runnable callback;
        Runner(int id, List<String> calls) {
            super(new ObjectAnimation("controller-check"));
            this.id = id;
            this.calls = calls;
        }
        @Override public boolean isRunning() { return true; }
        @Override public boolean isHolding() { return false; }
        @Override public boolean isPausing() { return false; }
        @Override public boolean isTransitioning() { return false; }
        @Override public boolean isStopped() { return false; }
        @Override public void update(boolean blend) {
            calls.add(id + ":" + blend);
            if (callback != null) callback.run();
        }
        @Override public void updateSoundOnly() { calls.add("sound:" + id); }
    }
    public static void main(String[] args) {
        var calls = new ArrayList<String>();
        var controller = new Controller();
        var tracks = new DiscreteTrackArray();
        tracks.ensureCapacity(2);
        check(tracks.assignNewTrack(1) == 0 && tracks.assignNewTrack(0) == 1,
                "Absolute track identity differs from priority-line order");
        var first = new Runner(1, calls);
        controller.install(0, new Runner(0, calls));
        controller.install(1, first);
        controller.setBlending(1, true);
        controller.setUpdatingTrackArray(tracks);
        var initialOrder = tracks.updateOrder();
        first.callback = () -> {
            first.callback = null;
            int added = tracks.assignNewTrack(0);
            controller.install(added, new Runner(added, calls));
        };
        controller.update();
        check(calls.equals(List.of("1:true", "0:false", "2:false")),
                "A callback-added runner updates once without changing this frame's priority order");
        check(tracks.updateOrder() != initialOrder, "An actual layout change rebuilds the order");
        var stableOrder = tracks.updateOrder();
        calls.clear();
        controller.update();
        check(calls.equals(List.of("1:true", "2:false", "0:false")),
                "The following update observes the new priority order");
        check(tracks.updateOrder() == stableOrder, "Unchanged track layout reuses its prepared order");
        tracks.ensureCapacity(2);
        check(tracks.updateOrder() == stableOrder, "A capacity check without change keeps the order");

        calls.clear();
        controller.setUpdatingTrackArray(List.of(2, 2, 0));
        controller.update();
        check(calls.equals(List.of("2:false", "2:false", "0:false", "1:true")),
                "The existing arbitrary-Iterable API retains explicit duplicates and remaining tracks");
        calls.clear();
        controller.setUpdatingTrackArray(null);
        controller.update();
        check(calls.equals(List.of("0:false", "1:true", "2:false")), "An unbound order updates all runners");
        calls.clear();
        controller.updateSoundOnly();
        check(calls.equals(List.of("sound:0", "sound:1", "sound:2")), "The sound-only path is unchanged");

        var next = new Runner(4, calls);
        var transition = new Runner(3, calls) {
            @Override public ObjectAnimationRunner getTransitionTo() { return next; }
        };
        var transitioning = new Controller();
        transitioning.install(0, transition);
        calls.clear();
        transitioning.update();
        check(calls.equals(List.of("3:false", "4:false")), "Both sides of the completed transition update");
        check(transitioning.getAnimation(0) == next, "The completed transition installs the next runner");

        var failing = new Controller();
        var broken = new Runner(5, calls);
        var original = new IllegalStateException("actual runner failure");
        broken.callback = () -> { throw original; };
        failing.install(0, broken);
        failing.install(1, new Runner(6, calls));
        calls.clear();
        try {
            failing.update();
            throw new AssertionError("The controller swallowed a failed partial update");
        } catch (IllegalStateException actual) {
            check(actual == original, "Runner failure propagates unchanged to the owning update boundary");
        }
        check(calls.equals(List.of("5:false")), "A failed update is not presented as a successful full pass");
        System.out.println("PASS AnimationControllerUpdateChecks: " + checks
                + " checks; priority, mutation, order reuse, generic API, sound, transition and failure semantics");
    }
}
