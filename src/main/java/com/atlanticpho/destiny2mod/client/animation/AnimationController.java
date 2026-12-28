package com.atlanticpho.destiny2mod.client.animation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.function.Supplier;
import javax.annotation.Nullable;

/** Runs ordered animation tracks and their queued transitions. */
public class AnimationController {
    protected final ArrayList<ObjectAnimationRunner> currentRunners = new ArrayList<>();
    protected final ArrayList<Boolean> blending = new ArrayList<>();
    private final AnimationListenerSupplier listenerSupplier;
    private final ArrayList<Queue<AnimationPlan>> animationQueue = new ArrayList<>();
    protected Map<String, ObjectAnimation> prototypes = new HashMap<>();
    // Compiled tracks belong to the resource generation. A display owns only
    // its active runners and any independent reference poses used by ADS etc.
    private final Map<String, ObjectAnimation.Template> clips = new HashMap<>();
    @Nullable
    protected Iterable<Integer> updatingTrackArray = null;

    public AnimationController(List<ObjectAnimation> animationPrototypes, AnimationListenerSupplier model) {
        for (ObjectAnimation prototype : animationPrototypes) {
            if (prototype == null) {
                continue;
            }
            this.prototypes.put(prototype.name, prototype);
        }
        this.listenerSupplier = model;
    }

    public static AnimationController fromTemplates(List<ObjectAnimation.Template> clips, AnimationListenerSupplier model) {
        var controller = new AnimationController(List.of(), model);
        for (var clip : clips) controller.clips.put(clip.name(), clip);
        return controller;
    }

    public void provideTemplateIfAbsent(ObjectAnimation.Template clip) {
        if (!prototypes.containsKey(clip.name())) clips.putIfAbsent(clip.name(), clip);
    }

    public void providePrototypeIfAbsent(String name, Supplier<ObjectAnimation> supplier) {
        if (!containPrototype(name)) {
            this.prototypes.put(name, supplier.get());
        }
    }

    public boolean containPrototype(String name) {
        return clips.containsKey(name) || prototypes.containsKey(name);
    }

    /** 取动画原型（未加 listener 的模板），用于读取 static_idle 等常量动画的静态值。 */
    @Nullable
    public ObjectAnimation getPrototype(String name) {
        var pose = prototypes.get(name);
        if (pose != null) return pose;
        var clip = clips.get(name);
        if (clip == null) return null;
        // Sampling clients need a private pose, never the playing runner.
        pose = clip.instantiate();
        prototypes.put(name, pose);
        return pose;
    }

    @Nullable
    public ObjectAnimationRunner getAnimation(int track) {
        if (track >= this.currentRunners.size()) {
            return null;
        }
        return this.currentRunners.get(track);
    }

    public void removeAnimation(int track) {
        if (track < this.currentRunners.size()) {
            this.currentRunners.set(track, null);
        }
        if (track < this.animationQueue.size()) {
            this.animationQueue.set(track, null);
        }
    }

    public void queueAnimation(int track, Queue<AnimationPlan> queue) {
        for (int i = this.animationQueue.size(); i <= track; ++i) {
            this.animationQueue.add(null);
        }
        this.animationQueue.set(track, queue);
        if (queue != null) {
            runNext(track, queue);
        }
    }

    public void runAnimation(int track, String animationName, ObjectAnimation.PlayType playType, float transitionTimeS) {
        if (track < this.animationQueue.size()) {
            this.animationQueue.set(track, null);
        }
        this.run(track, animationName, playType, transitionTimeS);
    }

    private void runNext(int track, Queue<AnimationPlan> queue) {
        while (!queue.isEmpty()) {
            AnimationPlan plan = queue.poll();
            if (plan != null && run(track, plan.animationName, plan.playType, plan.transitionTimeS)) return;
        }
    }

    private synchronized boolean run(int track, String animationName, ObjectAnimation.PlayType playType, float transitionTimeS) {
        ObjectAnimation prototype = prototypes.get(animationName);
        var clip = prototype == null ? clips.get(animationName) : null;
        if (prototype == null && clip == null) return false;
        for (int i = this.currentRunners.size(); i <= track; ++i) {
            this.currentRunners.add(null);
        }
        ObjectAnimation animation = prototype == null ? clip.instantiate() : new ObjectAnimation(prototype);
        animation.applyAnimationListeners(this.listenerSupplier);
        animation.playType = playType;
        ObjectAnimationRunner runner = new ObjectAnimationRunner(animation);
        runner.setProgressNs(0L);
        runner.run();
        ObjectAnimationRunner oldRunner = this.currentRunners.get(track);
        if (transitionTimeS > 0.0f) {
            if (oldRunner != null) {
                oldRunner.transition(runner, (long) ((double) transitionTimeS * 1.0E9));
            } else {
                this.currentRunners.set(track, runner);
            }
        } else {
            this.currentRunners.set(track, runner);
        }
        return true;
    }

    public void setBlending(int track, boolean blend) {
        for (int i = this.blending.size(); i <= track; ++i) {
            this.blending.add(false);
        }
        this.blending.set(track, blend);
    }

    @Nullable
    public Iterable<Integer> getUpdatingTrackArray() {
        return this.updatingTrackArray;
    }

    public void setUpdatingTrackArray(@Nullable Iterable<Integer> updatingTrackArray) {
        this.updatingTrackArray = updatingTrackArray;
    }

    public synchronized void update() {
        if (this.updatingTrackArray == null) {
            for (int i = 0; i < this.currentRunners.size(); ++i) this.updateByTrack(i, false);
            return;
        }
        // Normal state machines own a DiscreteTrackArray. Its immutable order
        // survives callback mutations without copying it on every frame.
        var order = this.updatingTrackArray instanceof DiscreteTrackArray tracks
                ? tracks.updateOrder() : DiscreteTrackArray.UpdateOrder.copyOf(this.updatingTrackArray);
        for (int track : order.tracks) this.updateByTrack(track, false);
        for (int i = 0; i < this.currentRunners.size(); ++i) {
            if (!order.contains(i)) this.updateByTrack(i, false);
        }
    }

    public synchronized void updateSoundOnly() {
        for (int i = 0; i < this.currentRunners.size(); ++i) {
            this.updateByTrack(i, true);
        }
    }

    private void updateByTrack(int track, boolean isSoundOnly) {
        Queue<AnimationPlan> queue;
        if (track >= this.currentRunners.size()) {
            return;
        }
        boolean blend = track < this.blending.size() ? this.blending.get(track) : false;
        ObjectAnimationRunner runner = this.currentRunners.get(track);
        if (runner == null) {
            return;
        }
        if (runner.isRunning() || runner.isHolding() || runner.isPausing() || runner.isTransitioning()) {
            if (isSoundOnly) {
                runner.updateSoundOnly();
            } else {
                runner.update(blend);
            }
        }
        if (runner.getTransitionTo() != null) {
            if (isSoundOnly) {
                runner.getTransitionTo().updateSoundOnly();
            } else {
                runner.getTransitionTo().update(blend);
            }
            if (!runner.isTransitioning()) {
                this.currentRunners.set(track, runner.getTransitionTo());
                runner = runner.getTransitionTo();
            }
        }
        if ((runner.isHolding() || runner.isStopped()) && !runner.isTransitioning() && track < this.animationQueue.size() && (queue = this.animationQueue.get(track)) != null) {
            runNext(track, queue);
        }
    }
}
