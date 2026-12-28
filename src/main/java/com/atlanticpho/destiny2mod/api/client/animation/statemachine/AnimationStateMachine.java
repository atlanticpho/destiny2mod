package com.atlanticpho.destiny2mod.api.client.animation.statemachine;

import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import org.jetbrains.annotations.Nullable;

/** Publish a state set only after its entry actions complete. */
public class AnimationStateMachine<T extends AnimationStateContext> {
    private List<AnimationState<T>> currentStates;
    private boolean transitioning;
    protected T context;
    private Supplier<Iterable<? extends AnimationState<T>>> statesSupplier;
    @Nonnull
    private final AnimationController animationController;

    public AnimationStateMachine(@Nonnull AnimationController animationController) {
        this.animationController = Objects.requireNonNull(animationController);
    }

    public void update() {
        if (this.context != null && this.currentStates != null) {
            this.currentStates.forEach(state -> state.update(this.context));
        }
        this.animationController.update();
    }

    public void visualUpdate() {
        if (this.context != null && this.currentStates != null) {
            this.currentStates.forEach(state -> state.update(this.context));
        }
        this.animationController.updateSoundOnly();
    }

    public void trigger(String condition) {
        if (this.context == null || this.currentStates == null) {
            return;
        }
        ListIterator<AnimationState<T>> iterator = this.currentStates.listIterator();
        while (iterator.hasNext()) {
            AnimationState<T> state = iterator.next();
            AnimationState<T> nextState = state.transition(this.context, condition);
            if (nextState == null) continue;
            state.exitAction(this.context);
            iterator.set(nextState);
            nextState.entryAction(this.context);
        }
    }

    public void initialize() {
        if (this.context == null) {
            throw new IllegalStateException("Context must not be null before initialization");
        }
        if (this.currentStates != null || transitioning) {
            throw new IllegalStateException("State machine is already initialized");
        }
        var entered = new LinkedList<AnimationState<T>>();
        transitioning = true;
        try {
            var states = statesSupplier == null ? null : statesSupplier.get();
            if (states != null) for (var state : states) {
                state.entryAction(context);
                entered.add(state);
            }
            currentStates = entered;
        } catch (RuntimeException | Error failure) {
            while (!entered.isEmpty()) {
                try { entered.removeLast().exitAction(context); }
                catch (RuntimeException | Error cleanup) { if (cleanup != failure) failure.addSuppressed(cleanup); }
            }
            throw failure;
        } finally {
            transitioning = false;
        }
    }

    public void exit() {
        this.checkNullPointer();
        var states = currentStates;
        currentStates = null;
        transitioning = true;
        try {
            Throwable failure = null;
            for (var state : states) {
                try { state.exitAction(context); }
                catch (RuntimeException | Error e) {
                    if (failure == null) failure = e;
                    else if (e != failure) failure.addSuppressed(e);
                }
            }
            if (failure instanceof RuntimeException e) throw e;
            if (failure instanceof Error e) throw e;
        } finally {
            transitioning = false;
        }
    }

    @Nonnull
    public AnimationController getAnimationController() {
        return this.animationController;
    }

    public boolean isInitialized() {
        return this.currentStates != null;
    }

    @Nullable
    public T getContext() {
        return this.context;
    }

    public void processContextIfExist(Consumer<T> consumer) {
        if (this.context != null) {
            consumer.accept(this.context);
        }
    }

    public void setContext(@Nonnull T context) {
        AnimationStateMachine<?> stateMachine = context.getStateMachine();
        if (stateMachine != null && stateMachine != this) {
            throw new IllegalStateException("Context is already used");
        }
        if (this.currentStates != null || transitioning) {
            throw new IllegalStateException("State machine is already initialized, call exit() first");
        }
        if (this.context != null) {
            this.context.setStateMachine(null);
        }
        context.setStateMachine(this);
        this.context = context;
    }

    public void setStatesSupplier(Supplier<Iterable<? extends AnimationState<T>>> statesSupplier) {
        this.statesSupplier = statesSupplier;
    }

    private void checkNullPointer() {
        if (this.context == null) {
            throw new IllegalStateException("Context has not been initialized");
        }
        if (this.currentStates == null) {
            throw new IllegalStateException("State machine has not been initialized");
        }
    }
}
