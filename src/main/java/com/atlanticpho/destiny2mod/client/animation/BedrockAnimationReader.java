package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;
import com.atlanticpho.destiny2mod.resource.manager.GeometryReader;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.animation.AnimationChannelContent.LerpMode;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel.ChannelType;
import com.atlanticpho.destiny2mod.client.animation.interpolator.CustomInterpolator;
import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import it.unimi.dsi.fastutil.ints.IntArrays;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;

/** One streaming decoder per resource. Only finished channels escape preparation. */
public final class BedrockAnimationReader {
    private static final Pattern DECIMAL = Pattern.compile("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?");
    private final JsonReader in;
    // Private to the file reader. Only complete, read-only template arrays
    // are shared. AnimationChannelContent's editable copies still clone them.
    private final it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet<float[]> sequences =
            new it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet<>(
                    it.unimi.dsi.fastutil.floats.FloatArrays.HASH_STRATEGY);
    // Shared scratch across channels of this file. Keep double times until sorting
    // and last-write resolution, even when two keys round to the same float.
    private double[] times = new double[32];
    // Adjacent channels usually share a sample clock. Reuse a parsed timestamp
    // only on an exact textual match at the same position in this file.
    private String[] timeKeys = new String[32];
    private double[] timeValues = new double[32];

    private double timestamp(String key) {
        if(count==timeKeys.length){
            timeKeys=Arrays.copyOf(timeKeys,count*2);
            timeValues=Arrays.copyOf(timeValues,count*2);
        }
        if(!key.equals(timeKeys[count])){
            timeValues[count]=Double.parseDouble(key);
            timeKeys[count]=key;
        }
        return timeValues[count];
    }
    private float[] xyz = new float[96], after;
    private LerpMode[] modes;
    private ResourceLocation[] sounds = new ResourceLocation[8];
    private int count;
    private boolean sorted, split, curved;

    private BedrockAnimationReader(JsonReader input) {
        in = input;
        in.setLenient(true);
    }

    public static List<ObjectAnimation> read(Reader input) {
        return decode(new JsonReader(input));
    }

    public static List<ObjectAnimation> readBundled(Reader input) {
        return decode(new GeometryReader(input));
    }

    private static List<ObjectAnimation> decode(JsonReader input) {
        var reader = new BedrockAnimationReader(input);
        try {
            return reader.file();
        } catch (IOException | IllegalArgumentException | IllegalStateException error) {
            throw new JsonParseException("Invalid animation at " + reader.in.getPath(), error);
        }
    }

    private List<ObjectAnimation> file() throws IOException {
        var result = new ArrayList<ObjectAnimation>();
        var names = new HashSet<String>();
        boolean found = false;
        in.beginObject();
        while (in.hasNext()) {
            if (!in.nextName().equals("animations")) { in.skipValue(); continue; }
            found = true;
            in.beginObject();
            while (in.hasNext()) {
                String name = in.nextName();
                if (!names.add(name)) throw new JsonParseException("Duplicate animation " + name);
                var animation = new ObjectAnimation(name);
                in.beginObject();
                while (in.hasNext()) {
                    String field = in.nextName();
                    if (in.peek() == JsonToken.NULL) { in.nextNull(); continue; }
                    switch (field) {
                        case "bones" -> bones(animation);
                        case "sound_effects" -> sound(animation);
                        // The controller owns play mode. Duration follows the last actual key.
                        default -> in.skipValue();
                    }
                }
                in.endObject();
                result.add(animation);
            }
            in.endObject();
        }
        in.endObject();
        if (!found || in.peek() != JsonToken.END_DOCUMENT) throw new JsonParseException("Expected one animation document");
        return List.copyOf(result);
    }

    private void bones(ObjectAnimation animation) throws IOException {
        in.beginObject();
        while (in.hasNext()) {
            String node = in.nextName();
            ObjectAnimationChannel position = null, rotation = null, scale = null;
            in.beginObject();
            while (in.hasNext()) {
                String field = in.nextName();
                if (in.peek() == JsonToken.NULL) { in.nextNull(); continue; }
                switch (field) {
                    case "position" -> position = track(node, ChannelType.TRANSLATION);
                    case "rotation" -> rotation = track(node, ChannelType.ROTATION);
                    case "scale" -> scale = track(node, ChannelType.SCALE);
                    default -> in.skipValue();
                }
            }
            in.endObject();
            // Listener order is independent of the order of fields in a JSON object.
            if (position != null) animation.addChannel(position);
            if (rotation != null) animation.addChannel(rotation);
            if (scale != null) animation.addChannel(scale);
        }
        in.endObject();
    }

    private void reset() {
        count = 0;
        sorted = true;
        split = curved = false;
    }

    private void time(double value) {
        if (count == times.length) times = Arrays.copyOf(times, count * 2);
        if (count > 0 && Double.compare(value, times[count-1]) <= 0) sorted = false;
        times[count] = value;
    }

    /** Normal exports are already ordered. Only unusual source order needs an index. */
    private int[] order() {
        if (sorted) return null;
        int[] index = new int[count];
        for (int i = 0; i < count; i++) index[i] = i;
        IntArrays.stableSort(index, (a,b) -> Double.compare(times[a], times[b]));
        int size = 0;
        for (int i : index) {
            if (size > 0 && Double.compare(times[index[size-1]], times[i]) == 0) size--;
            index[size++] = i;
        }
        count = size;
        return index;
    }

    private ObjectAnimationChannel track(String node, ChannelType type) throws IOException {
        reset();
        if (in.peek() == JsonToken.BEGIN_OBJECT) {
            in.beginObject();
            while (in instanceof GeometryReader g
                    ? g.hasNextName(count<timeKeys.length ? timeKeys[count] : null) : in.hasNext()) {
                String key = in.nextName();
                try { time(timestamp(key)); }
                catch (NumberFormatException error) {
                    Destiny2Mod.LOGGER.warn("Molang is not supported: \"{}\"", key);
                    in.skipValue();
                    while (in.hasNext()) { in.nextName(); in.skipValue(); }
                    break;
                }
                frame(type);
            }
            in.endObject();
        } else if (in.peek() == JsonToken.STRING) {
            Destiny2Mod.LOGGER.warn("Molang is not supported: \"{}\"", in.nextString());
        } else {
            time(0);
            frame(type);
        }
        int[] order = order();
        var channel = new ObjectAnimationChannel(type);
        channel.node = node;
        var content = channel.content;
        content.keyframeTimeS = new float[count];
        content.xyz = new float[count * 3];
        if (split) content.post = new float[count * 3];
        if (curved) content.lerpModes = new LerpMode[count];
        for (int i = 0; i < count; i++) {
            int src = order == null ? i : order[i];
            content.keyframeTimeS[i] = (float) times[src];
            System.arraycopy(xyz, 3*src, content.xyz, 3*i, 3);
            if (split) System.arraycopy(after, 3*src, content.post, 3*i, 3);
            if (curved) content.lerpModes[i] = modes[src];
        }
        content.keyframeTimeS=sequences.addOrGet(content.keyframeTimeS);
        content.xyz=sequences.addOrGet(content.xyz);
        if(content.post!=null)content.post=sequences.addOrGet(content.post);
        channel.interpolator = new CustomInterpolator();
        channel.interpolator.compile(content);
        return channel;
    }

    private void frame(ChannelType type) throws IOException {
        int at = count * 3;
        if (at == xyz.length) xyz = Arrays.copyOf(xyz, at * 2);
        if (after != null && after.length < xyz.length) after = Arrays.copyOf(after, xyz.length);
        boolean pre = false, post = false;
        LerpMode mode = LerpMode.LINEAR;
        if (in.peek() == JsonToken.BEGIN_OBJECT) {
            in.beginObject();
            while (in.hasNext()) {
                switch (in.nextName()) {
                    case "pre" -> { vector(type, xyz, at); pre = true; }
                    case "post" -> {
                        if (after == null) after = new float[xyz.length];
                        vector(type, after, at);
                        post = true;
                    }
                    case "lerp_mode" -> mode = interpolation(type, in.nextString());
                    default -> in.skipValue();
                }
            }
            in.endObject();
            if (!pre && !post) throw new JsonParseException("Missing key value at " + in.getPath());
            if (!pre) System.arraycopy(after, at, xyz, at, 3);
        } else if (in.peek() == JsonToken.NUMBER) {
            float value = component(type);
            Arrays.fill(xyz, at, at + 3, value);
        } else vector(type, xyz, at);
        if (pre && post && !split) {
            System.arraycopy(xyz, 0, after, 0, at);
            split = true;
        }
        if (split && !post) System.arraycopy(xyz, at, after, at, 3);
        if (mode != LerpMode.LINEAR && !curved) {
            if (modes == null || modes.length < times.length) modes = new LerpMode[times.length];
            Arrays.fill(modes, 0, count, LerpMode.LINEAR);
            curved = true;
        }
        if (curved) {
            if (count == modes.length) modes = Arrays.copyOf(modes, times.length);
            modes[count] = mode;
        }
        count++;
    }

    private static LerpMode interpolation(ChannelType type, String name) {
        if (type == ChannelType.ROTATION)
            return "catmullrom".equals(name) ? LerpMode.CATMULLROM : LerpMode.LINEAR;
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "catmullrom" -> LerpMode.CATMULLROM;
            case "spherical_linear" -> LerpMode.SPHERICAL_LINEAR;
            case "spherical_squad" -> LerpMode.SPHERICAL_SQUAD;
            default -> LerpMode.LINEAR;
        };
    }

    private void vector(ChannelType type, float[] dst, int at) throws IOException {
        in.beginArray();
        for (int i = 0; i < 3; i++) dst[at+i] = component(type);
        while (in.hasNext()) in.skipValue();
        in.endArray();
    }

    private float component(ChannelType type) throws IOException {
        boolean quoted = in.peek() == JsonToken.STRING;
        float value;
        if (quoted) {
            String text = in.nextString();
            String trimmed = text.trim();
            value = DECIMAL.matcher(trimmed).matches() ? ResourceNumbers.decimal(trimmed,false) : Float.NaN;
            if (!Float.isFinite(value)) {
                Destiny2Mod.LOGGER.warn("Molang is not supported: \"{}\"", text);
                value = 0;
            }
        } else value = in instanceof GeometryReader g ? g.nextFloat(false) : ResourceNumbers.decimal(in.nextString(),false);
        return switch (type) {
            case TRANSLATION -> value * .0625f;
            case ROTATION -> (float) Math.toRadians(value);
            case SCALE -> value;
        };
    }

    private void sound(ObjectAnimation animation) throws IOException {
        reset();
        in.beginObject();
        while (in.hasNext()) {
            double tick = Double.parseDouble(in.nextName());
            if (in.peek() != JsonToken.BEGIN_OBJECT) { in.skipValue(); continue; }
            ResourceLocation id = null;
            in.beginObject();
            while (in.hasNext()) {
                if ("effect".equals(in.nextName())) id = ResourceLocation.parse(in.nextString());
                else in.skipValue();
            }
            in.endObject();
            if (id == null) throw new JsonParseException("Missing effect at " + in.getPath());
            time(tick);
            if (count == sounds.length) sounds = Arrays.copyOf(sounds, count * 2);
            sounds[count++] = id;
        }
        in.endObject();
        int[] order = order();
        var data = new AnimationSoundChannelContent();
        data.keyframeTimeS = new double[count];
        data.keyframeSoundName = new ResourceLocation[count];
        for (int i = 0; i < count; i++) {
            int src = order == null ? i : order[i];
            data.keyframeTimeS[i] = times[src];
            data.keyframeSoundName[i] = sounds[src];
        }
        animation.setSoundChannel(new ObjectAnimationSoundChannel(data));
    }
}
