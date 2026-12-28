package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.*;

/** Executable source selection for any exported rig; no weapon-family registry.
 * The caller supplies runtime conditions and owns event timing. A missing clip
 * invalidates the entire candidate group, never silently changes its choices.
 */
public final class NativeSourceActionLibrary {
    private final NativeActionSelector selector;
    private final Map<Integer,String> fixed=new HashMap<>();
    private final Set<String> available=new HashSet<>();

    public NativeSourceActionLibrary(Reader reader) {
        JsonObject data=JsonParser.parseReader(reader).getAsJsonObject();
        if(data.get("schema").getAsInt()!=1 || !data.get("contract").getAsString().equals("source_action_library_v1"))
            throw new IllegalArgumentException("Unsupported source action library");
        selector=new NativeActionSelector(data.getAsJsonObject("selectors"));
        data.getAsJsonObject("source_context").entrySet().forEach(e->fixed.put(Integer.valueOf(e.getKey()),e.getValue().getAsString().toUpperCase(Locale.ROOT)));
        data.getAsJsonArray("available_clips").forEach(e->available.add(e.getAsString()));
    }

    public Selection resolve(String sourceAction,Map<Integer,String> runtimeInputs) {
        return resolveByHash(NativeActionSelector.hash(sourceAction),runtimeInputs);
    }

    public Selection resolveByHash(String actionHash,Map<Integer,String> runtimeInputs) {
        Map<Integer,String> context=new HashMap<>(fixed);
        runtimeInputs.forEach((dimension,token)->{
            String normalized=token.toUpperCase(Locale.ROOT);
            if(fixed.containsKey(dimension) && !fixed.get(dimension).equals(normalized))
                throw new IllegalArgumentException("Cannot replace source-owned dimension "+dimension);
            context.put(dimension,normalized);
        });
        var choices=selector.choicesByHash(actionHash,context);
        var missing=choices.stream().map(NativeActionSelector.Choice::animation).filter(c->!available.contains(c)).distinct().sorted().toList();
        return new Selection(choices,missing);
    }

    public record Selection(List<NativeActionSelector.Choice> choices,List<String> missingClips) {
        public boolean playable() { return !choices.isEmpty() && missingClips.isEmpty(); }
        /** Caller cannot partially execute a group with missing source poses. */
        public List<NativeActionSelector.Choice> requirePlayable() {
            if(!playable())throw new IllegalStateException(choices.isEmpty()?"Source action has no clip; composition required":"Missing source clips: "+missingClips);
            return choices;
        }
    }
}
