package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Original owned6640 sound work,18C1330/18C0710/18C15E0/18C0A90.
 * Source conversion only. Registration waits for the complete skill assembly.
 */
final class NativeSolarWork6 extends NativeSolarSequenceOwner.Callbacks {
    static final int EMPTY_NAME = 0x811C9DC5;

    record Parameter(int sourceOffset, int originalName, int originalBoundInput) {}
    record Route(int sourceOffset, int originalKind, int originalSocketName) {
        Route {
            // These are the complete three route kinds in the13 owned works.
            // Do not silently reinterpret an additional original route.
            if (originalKind != 0 && originalKind != 2 && originalKind != 4 && originalKind != 9)
                throw new IllegalArgumentException("Unconverted original audio route");
        }
    }
    record Definition(int sequence, int workIndex, int sourceOffset, int soundTag,
                      int entryEvent, int companionEvent, List<Route> routes,
                      List<Parameter> parameters) {
        Definition { routes = List.copyOf(routes); parameters = List.copyOf(parameters); }
    }
    record ParameterValue(int name, float value) {}

    /** Actor-backed bindings retain the real actor allocation and follow its pose. */
    interface Placement {
        /** AAB000 stores owner110 separately from the positional owner118. */
        void originalAudioOwnerAab000(NativeSolarAudioPlacement.WeakOwner owner);
    }
    interface Scene {
        int selectedActor();
        Placement actorPlacement(int originalActor);
        /** AAAC70: preserve its original failed-socket request; no actor fallback. */
        Placement socketPlacement(int originalActor, int originalSocketName);
        /**10E7CE0 on this actual sequence owner; null means the source absent branch. */
        NativeSolarAudioPlacement.WeakOwner audioOwner();
        /** Actual AA68D0 shared mixer table; null only if its global allocation is absent. */
        NativeSolarAudioParameters.SynchronizationTable audioSynchronization();
    }
    interface Playback {
        /** AB7C60 submits a one-shot without storing a controllable handle. */
        void playOneShot(Definition source, Placement placement,
                         NativeSolarAudioParameters parameters);
        /** ABA720 returns -1 only if the original playback request could not start. */
        int startControlled(Definition source, Placement placement,
                            NativeSolarAudioParameters parameters);
        /** AB07E0 for every stored handle, in original parameter then handle order. */
        void parameter(int handle, int originalName, float value);
        /** ABAB90 -> ABEB80: fade=-1 (use source stop behavior), mode=4. */
        void stop(int handle, float originalFadeSeconds, int originalMode);
    }

    private final Definition source;
    interface Inputs {
        int originalSequence();
        float[] readOriginalFloat4(int originalBoundInput);
    }
    private final Inputs inputs;
    private final Scene scene;
    private final Playback playback;
    private final ArrayList<Integer> handles = new ArrayList<>();
    // Original work state+38 is a one-use synchronization token, not a time value.
    private long syncToken = -1L;

    NativeSolarWork6(Definition source, NativeSolarSequenceGraphBindings.Bound inputs,
                     Scene scene, Playback playback) {
        this(source,new Inputs(){
            public int originalSequence(){return inputs.originalSequence();}
            public float[] readOriginalFloat4(int index){return inputs.readOriginalFloat4(index);}
        },scene,playback);
    }
    NativeSolarWork6(Definition source, Inputs inputs,Scene scene,Playback playback) {
        this.source = Objects.requireNonNull(source);
        this.inputs = Objects.requireNonNull(inputs);
        this.scene = Objects.requireNonNull(scene);
        this.playback = Objects.requireNonNull(playback);
        if (inputs.originalSequence() != source.sequence())
            throw new IllegalArgumentException("Audio parameters belong to a different sequence");
    }

    /**18C1300, original registry slot60. */
    void synchronizationToken(long originalToken) { syncToken = originalToken; }

    /**18C12C0, original slot20: the owner forwards reset/stop separately. */
    void forwarded(boolean stop) { if (stop) stop(); else start(); }

    @Override int slots(){return START|END|STOP|TICK;}
    NativeSolarSequenceOwner.Callbacks callbacks(){return this;}
    @Override void start08(int i,NativeSolarWorkClock.State s,float v){start();}
    @Override void end10(int i,NativeSolarWorkClock.State s){stop();}
    @Override void stop18(int i,NativeSolarWorkClock.State s){stop();}
    @Override void tick30(int i,NativeSolarWorkClock.State s,float v){tick();}

    private void start() {
        if(!handles.isEmpty())stop();
        int actor = scene.selectedActor();
        try {
        for (Route route : source.routes()) {
            Placement placement = route.originalKind() == 2 || route.originalKind() == 4
                    ? scene.socketPlacement(actor, route.originalSocketName())
                    : scene.actorPlacement(actor);
            //18C1528 -> AAB000 precedes18C0710 and all parameter reads.
            var audioOwner = scene.audioOwner();
            if (audioOwner != null) placement.originalAudioOwnerAab000(audioOwner);
            ArrayList<ParameterValue> parameters = new ArrayList<>(Math.min(6,source.parameters().size()));
            //18C0710 clamps only the initial parameter bundle to six entries.
            for (int i = 0; i < Math.min(6, source.parameters().size()); i++) {
                Parameter parameter = source.parameters().get(i);
                parameters.add(new ParameterValue(parameter.originalName(), read(parameter)));
            }
            long token = syncToken;
            var bundle = NativeSolarAudioParameters.ownedWork6(parameters, token,
                    token == -1L ? null : scene.audioSynchronization());
            syncToken = -1L;
            // All owned source60..63 bytes are zero, and source switch arrays empty.
            // AB1720's zero start/end range resolves to the complete source range.
            if (source.companionEvent() == EMPTY_NAME) {
                playback.playOneShot(source, placement, bundle);
            } else {
                int handle = playback.startControlled(source, placement, bundle);
                if (handle != -1) handles.add(handle);
            }
        }
        }catch(RuntimeException|Error failure){stop();throw failure;}
    }

    private float read(Parameter parameter) {
        //18C0C90: owned expression count=0, global flag=0, input count=1.
        //18C0F70 ->1647370 reads all lanes; Work6 forwards lane x to the RTPC.
        return inputs.readOriginalFloat4(parameter.originalBoundInput())[0];
    }

    private void tick() {
        if(handles.isEmpty())return;
        // None of these13 owned routes is13..24, so the18C16CE position branch
        // is absent. Actor/socket placement follows the actor through the mixer.
        for (Parameter parameter : source.parameters()) {
            float value = read(parameter);
            for (int handle : handles) playback.parameter(handle, parameter.originalName(), value);
        }
    }

    private void stop() {
        for (int handle : handles) playback.stop(handle, -1.0f, 4);
        handles.clear();
    }
}
