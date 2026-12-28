package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Original fixed-speed, absolute-parameter and parameter-speed layer clocks. */
public final class NativeAnimationLayerClock {
    public record Spec(int mode, float speed, String parameter, boolean executable) {
        public static Spec read(JsonObject source) {
            return new Spec(source.get("mode").getAsInt(), source.get("speed").getAsFloat(),
                source.has("parameter") && !source.get("parameter").isJsonNull()
                    ? source.get("parameter").getAsString() : null,
                source.has("clock_executable") && source.get("clock_executable").getAsBoolean());
        }
    }

    private final Map<Object, Float> values = new HashMap<>();
    private final Set<Object> updated = new HashSet<>();

    public void begin() { updated.clear(); }
    public void release(Object identity) { values.remove(identity); updated.remove(identity); }

    public float sample(Object identity, Spec spec, float duration, float dt,
                        NativeAnimationParameters parameters, String activity) {
        if (!updated.contains(identity)) {
            Float input = null;
            if (spec.mode != 1) {
                try { input = parameters.read(spec.parameter, activity)[0]; }
                catch (NativeAnimationParameters.UnavailableInput unavailable) {
                return values.getOrDefault(identity,0f);
                }
            }
            Float previous = values.get(identity);
            float next = advance(spec, previous == null ? 0 : previous,
                duration, dt, previous == null, input);
            values.put(identity, next);
            // Commit only after both parameter evaluation and time advancement
            // succeed. A failed lookup must remain retryable in this update.
            updated.add(identity);
        }
        return values.get(identity);
    }

    public static float advance(Spec spec, float before, float duration, float dt,
                                boolean isNew, Float parameter) {
        if (!spec.executable || !Float.isFinite(before) || !Float.isFinite(duration)
            || !Float.isFinite(dt) || duration <= 0 || dt < 0
            || parameter != null && !Float.isFinite(parameter))
            throw new IllegalArgumentException("Invalid or unrecovered source layer clock");
        if (spec.mode == 2)
            return parameter == null ? (isNew ? 0 : before)
                : Math.min(Math.max(parameter, 0), 1) * duration;
        if (isNew) return 0;
        float delta;
        if (spec.mode == 1) delta = dt * spec.speed;
        else if (spec.mode == 3) {
            if (parameter == null) return before;
            float limit = duration * .5f;
            delta = Math.max(-limit, Math.min(limit, parameter * dt));
            if (Math.abs(delta) <= .0001f) return before;
        } else throw new IllegalArgumentException("Unknown source layer clock mode");
        float result = (before + delta) % duration;
        return result < 0 ? duration + result : result;
    }
}
