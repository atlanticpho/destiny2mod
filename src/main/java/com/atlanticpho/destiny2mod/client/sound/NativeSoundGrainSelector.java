package com.atlanticpho.destiny2mod.client.sound;

import com.google.gson.JsonObject;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;

/** Original random selection shared by TriggerRate and SampleAccurate plans.
 * Selected grains are one-shots, rather than looping one random OGG. */
public final class NativeSoundGrainSelector {
    private record Choice(String sound, double weight) {}
    public static final class Definition {
        private final List<Choice> choices;private final int avoid;
        private Definition(List<Choice> choices,int avoid){this.choices=List.copyOf(choices);this.avoid=avoid;}
    }
    private final List<Choice> choices;
    private final java.util.BitSet excluded=new java.util.BitSet();
    private final ArrayDeque<Integer> recent = new ArrayDeque<>();
    private final int avoid;

    public NativeSoundGrainSelector(JsonObject source) {this(prepare(source));}
    public NativeSoundGrainSelector(Definition definition){choices=definition.choices;avoid=definition.avoid;}
    public static Definition prepare(JsonObject source) {
        int avoid = source.get("avoid_repeat").getAsInt();var choices=new ArrayList<Choice>();
        for (var element : source.getAsJsonArray("choices")) {
            var row = element.getAsJsonObject();
            double weight = row.get("weight").getAsDouble();
            if (!Double.isFinite(weight) || weight <= 0) throw new IllegalArgumentException("Invalid original grain weight");
            choices.add(new Choice(row.get("sound").getAsString(), weight));
        }
        if (choices.isEmpty() || avoid < 0 || avoid >= choices.size())
            throw new IllegalArgumentException("Invalid original grain avoid count");
        return new Definition(choices,avoid);
    }

    public String next(DoubleSupplier random) {
        double total = 0;
        for (int i = 0; i < choices.size(); i++) if (!excluded.get(i)) total += choices.get(i).weight;
        double draw = random.getAsDouble();
        if (!Double.isFinite(draw) || draw < 0 || draw >= 1) throw new IllegalArgumentException("Invalid grain random input");
        double remaining = draw * total;
        int selected = -1;
        for (int i = 0; i < choices.size(); i++) {
            if (excluded.get(i)) continue;
            selected = i;
            remaining -= choices.get(i).weight;
            if (remaining < 0) break;
        }
        if (selected < 0) throw new IllegalStateException("Original grain playlist exhausted");
        if (avoid > 0) {
            excluded.set(selected);
            recent.addLast(selected);
            if (recent.size() > avoid) excluded.clear(recent.removeFirst());
        }
        return choices.get(selected).sound;
    }
}
