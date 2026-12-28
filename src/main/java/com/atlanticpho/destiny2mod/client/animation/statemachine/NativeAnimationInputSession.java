package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleSupplier;

/**
 * One held weapon's source animation inputs, with explicit MC scheduling.
 * Shot confirmation and selected clip identity come from the real MC firing
 * path. ADS progress and RNG are MC adapters; parameter arithmetic, firing
 * gates and authored event outputs retain their decoded source definitions.
 */
public final class NativeAnimationInputSession {
    private record Shot(String[] clips, int mode, boolean forcedStop, NativeAnimationFiringInput.Providers providers) {}
    private record Event(String channel, String sourceIdentity, int frame, float normalizedTime) {}

    /** Resource-owned program/routes/events. RNG and all event/parameter state
     * belong to sessions created from this definition, never to the definition. */
    public static final class Definition {
        private final NativeAnimationParameters.Program program;
        private final int hipMode,adsMode;
        private final Map<String,List<Event>> events;
        private final Map<String,NativeAnimationRandomInput.Choices> choices;
        public Definition(JsonObject parameterProgram,JsonObject inputRoutes,JsonObject randomReport){
            program=NativeAnimationParameters.compileProgram(parameterProgram);
            JsonObject trigger = inputRoutes.getAsJsonObject("lifecycle").getAsJsonObject("trigger");
            hipMode = trigger.get("hip_mode").getAsInt(); adsMode = trigger.get("ads_mode").getAsInt();
            Map<String,List<Event>> compiledEvents=new HashMap<>();
            Map<String,NativeAnimationRandomInput.Choices> compiledChoices=new HashMap<>();
            if (randomReport != null) for (var entry : randomReport.getAsJsonArray("bindings")) {
                JsonObject binding = entry.getAsJsonObject(), sequence = binding.getAsJsonObject("sequence");
                String channel = sequence.get("channel").getAsString();
                String identity = sequence.get("component").getAsString() + ":" + sequence.get("sha256").getAsString();
                compiledChoices.computeIfAbsent(identity, ignored -> {
                    var choices = sequence.getAsJsonArray("choices");
                    float[] values = new float[choices.size()], weights = new float[choices.size()];
                    for (int i = 0; i < choices.size(); i++) {
                        JsonObject choice = choices.get(i).getAsJsonObject();
                        values[i] = choice.get("value").getAsFloat(); weights[i] = choice.get("weight").getAsFloat();
                    }
                    return new NativeAnimationRandomInput.Choices(values, weights);
                });
                int frame = binding.get("frame").getAsInt();
                float normalized = binding.get("normalized_time").getAsFloat();
                compiledEvents.computeIfAbsent(sourceClip(binding.get("clip").getAsString()), ignored -> new ArrayList<>())
                    .add(new Event(channel, identity, frame, normalized));
            }
            events=compiledEvents; choices=compiledChoices;
        }
    }

    private final Definition definition;
    private final int hipMode, adsMode;
    private final DoubleSupplier random;
    private final Map<String, List<Event>> events;
    private final Map<String,NativeAnimationRandomInput> randomInputs=new HashMap<>();
    private final Map<String, float[]> retainedSequenceOutputs = new HashMap<>();
    private final ArrayDeque<Shot> pendingShots = new ArrayDeque<>();
    private final List<Event> shotEvents = new ArrayList<>();
    private final NativeAnimationFiringInput firing = new NativeAnimationFiringInput();
    private NativeAnimationParameters parameters;
    private boolean advancing;

    public NativeAnimationInputSession(JsonObject parameterProgram, JsonObject inputRoutes,
                                       JsonObject randomReport, DoubleSupplier minecraftRandom) {
        this(new Definition(parameterProgram,inputRoutes,randomReport),minecraftRandom);
    }
    public NativeAnimationInputSession(Definition definition,DoubleSupplier minecraftRandom){
        this.definition=java.util.Objects.requireNonNull(definition);
        parameters=definition.program.newState();random=minecraftRandom;
        hipMode=definition.hipMode;adsMode=definition.adsMode;events=definition.events;
        resetRandomInputs();
    }

    /** Call once at actual local shot dispatch, after its source clip is selected. */
    public void confirmedShot(String selectedSourceClip, float scope, boolean forcedStop,
                              NativeAnimationFiringInput.SourceProviders source, float evaluatedSourceRate) {
        if (advancing) throw new IllegalStateException("Reentrant shot confirmation");
        if(selectedSourceClip==null||selectedSourceClip.isEmpty())throw new IllegalArgumentException("Missing selected source clip");
        var providers = NativeAnimationFiringInput.providers(source, scope, evaluatedSourceRate);
        pendingShots.addLast(new Shot(new String[]{sourceClip(selectedSourceClip)},
                scope > .5f ? adsMode : hipMode, forcedStop, providers));
    }

    /** Alternative views of the same actual shot share one source event output. */
    public void confirmedShot(List<String> selectedSourceClips, float scope, boolean forcedStop,
                              NativeAnimationFiringInput.SourceProviders source, float evaluatedSourceRate) {
        if (advancing) throw new IllegalStateException("Reentrant shot confirmation");
        if (selectedSourceClips == null || selectedSourceClips.isEmpty())throw new IllegalArgumentException("Missing selected source clip");
        var clips=new String[selectedSourceClips.size()];
        int index=0;
        for(String clip:selectedSourceClips) {
            if(clip==null||clip.isEmpty())throw new IllegalArgumentException("Missing selected source clip");
            clips[index++]=sourceClip(clip);
        }
        var providers = NativeAnimationFiringInput.providers(source, scope, evaluatedSourceRate);
        pendingShots.addLast(new Shot(clips,
            scope > .5f ? adsMode : hipMode, forcedStop, providers));
    }

    /**
     * Optional nonzero source event markers, called once for an action's forward
     * timeline interval. Restarting/looping actions must split their intervals.
     * Frame-zero fire events are already queued by confirmedShot.
     */
    public void actionAdvanced(String selectedSourceClip, float previousNormalized, float currentNormalized) {
        if (!Float.isFinite(previousNormalized) || !Float.isFinite(currentNormalized)
                || previousNormalized < 0 || currentNormalized > 1 || previousNormalized > currentNormalized)
            throw new IllegalArgumentException("Invalid source action interval");
        for (Event event : events.getOrDefault(sourceClip(selectedSourceClip), List.of())) {
            if (event.frame != 0 && event.normalizedTime > previousNormalized && event.normalizedTime <= currentNormalized) write(event);
        }
    }

    /** Once per rendered input update, before any layer reads its parameters. */
    public NativeAnimationParameters update(float dt, float scope, boolean triggerHeld, boolean forcedStop,
            NativeAnimationFiringInput.SourceProviders source, float evaluatedSourceRate,
            Map<String, float[]> otherProperties, Map<Integer, float[]> engineInputs,
            Map<String, Map<String, float[]>> actionInputs) {
        return update(dt,scope,scope,triggerHeld,forcedStop,source,evaluatedSourceRate,otherProperties,engineInputs,actionInputs);
    }

    /** Raw barrel scope and the visible aim weight may have different source curves. */
    public NativeAnimationParameters update(float dt, float rawScope, float aimWeight, boolean triggerHeld, boolean forcedStop,
            NativeAnimationFiringInput.SourceProviders source, float evaluatedSourceRate,
            Map<String, float[]> otherProperties, Map<Integer, float[]> engineInputs,
            Map<String, Map<String, float[]>> actionInputs) {
        if (advancing || !Float.isFinite(rawScope) || rawScope < 0 || rawScope > 1
                || !Float.isFinite(aimWeight) || aimWeight < 0 || aimWeight > 1)
            throw new IllegalArgumentException("Invalid animation input update");
        var providers = NativeAnimationFiringInput.providers(source, rawScope, evaluatedSourceRate);
        advancing = true;
        boolean opened = false;
        try {
            firing.beginUpdate(dt, triggerHeld, forcedStop, providers); opened = true;
            while (!pendingShots.isEmpty()) {
                Shot shot = pendingShots.removeFirst();
                shotEvents.clear();
                firing.confirmedShot(shot.mode, shot.forcedStop, shot.providers);
                for(String clip:shot.clips) for (Event event : events.getOrDefault(clip, List.of())) if (event.frame == 0) {
                    write(event);
                }
            }
            var properties=HashMap.<String,float[]>newHashMap(3+retainedSequenceOutputs.size()+(otherProperties==null?0:otherProperties.size()));
            if(otherProperties!=null)for(var entry:otherProperties.entrySet()){
                NativeParameterInterpolation.validate(entry.getValue());
                properties.put(entry.getKey(),entry.getValue().clone());
            }
            properties.putAll(retainedSequenceOutputs);
            properties.put("43A361CE",NativeAnimationParameters.scalar(aimWeight));
            properties.put("779901A3",NativeAnimationParameters.scalar(1-aimWeight));
            properties.put("FB2E53BC",NativeAnimationParameters.scalar(firing.value()));
            parameters.beginFrame(dt,properties,engineInputs,actionInputs);
            return parameters;
        } finally {
            if (opened) firing.endUpdate();
            advancing = false;
        }
    }

    public NativeAnimationParameters parameters() { return parameters; }

    /** Call on held instance/slot change, reload of the source program, or logout. */
    public void reset() {
        if (advancing) throw new IllegalStateException("Reset during input update");
        parameters = definition.program.newState();
        firing.reset(); pendingShots.clear(); retainedSequenceOutputs.clear(); shotEvents.clear();
        resetRandomInputs();
    }
    private void resetRandomInputs(){
        randomInputs.clear();definition.choices.forEach((identity,choices)->randomInputs.put(identity,new NativeAnimationRandomInput(choices)));
    }

    private void write(Event event) {
        // Different views of a shot can report the same source event.
        for (int i=0;i<shotEvents.size();i++) {
            Event previous=shotEvents.get(i);
            if(previous.frame!=event.frame || !previous.channel.equals(event.channel))continue;
            if(previous.sourceIdentity.equals(event.sourceIdentity))return;
            if(event.frame==0)throw new IllegalArgumentException("Conflicting shot sequence writers require source event ordering");
        }
        shotEvents.add(event);
        retainedSequenceOutputs.put(event.channel, NativeAnimationParameters.scalar(randomInputs.get(event.sourceIdentity).onEvent(random)));
    }
    private static String sourceClip(String clip) {
        String tag=clip.startsWith("native.")?clip.substring(7):clip;
        if(tag.length()!=8)return clip;
        for(int i=0;i<8;i++){
            char c=tag.charAt(i);
            if((c<'0'||c>'9')&&(c<'A'||c>'F')&&(c<'a'||c>'f'))return clip;
        }
        return tag.toUpperCase(java.util.Locale.ROOT);
    }
}
