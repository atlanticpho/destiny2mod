package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;

/** Interpreter for exported original action selectors; does not schedule game inputs. */
public final class NativeActionSelector {
    private record Link(int dimension, int entry) {}
    private record Condition(String name, int greater, int less, int result, long[] fields) {}
    private record Token(long[] fields, List<String> ancestors) {}
    private record Group(List<Choice> choices,double total) {}
    private record Action(int type, List<Group> groups, Link[] links, Condition[] conditions) {}

    private final Map<String, Action> actions = new HashMap<>();
    private final Map<Integer, Map<String, Token>> registry = new HashMap<>();

    public NativeActionSelector(Reader input) {
        this(JsonParser.parseReader(input).getAsJsonObject());
    }

    // Compile once per resource version. Export metadata and JSON trees are not playback state.
    public NativeActionSelector(JsonObject resource) {
        var dimensions = new HashSet<Integer>();
        boolean needsAncestors = false;
        for (JsonElement value : resource.getAsJsonArray("actions")) {
            JsonObject row = value.getAsJsonObject();
            String key = row.get("action_hash").getAsString().toUpperCase(java.util.Locale.ROOT);
            int type = row.get("type").getAsInt();
            var groups = new ArrayList<Group>();
            if (type == 1 || type == 2) {
                for (var group : row.getAsJsonArray("choices")) {
                    var choices = new ArrayList<Choice>(group.getAsJsonArray().size());
                    double total=0;
                    for (var element : group.getAsJsonArray()) {
                        var c = element.getAsJsonObject();
                        double weight=c.get("weight").getAsDouble();
                        choices.add(new Choice(c.get("clip").getAsString(), weight));
                        total+=weight;
                    }
                    groups.add(new Group(List.copyOf(choices),total));
                }
            }
            Link[] links = null;
            Condition[] conditions = null;
            if (type == 2) {
                var edges = row.getAsJsonArray("links");
                links = new Link[edges.size()];
                for (int i = 0; i < links.length; i++) {
                    var edge = edges.get(i).getAsJsonArray();
                    links[i] = new Link(edge.get(0).getAsInt(), edge.get(1).getAsInt());
                    dimensions.add(links[i].dimension);
                }
                var nodes = row.getAsJsonArray("conditions");
                conditions = new Condition[nodes.size()];
                for (int i = 0; i < conditions.length; i++) {
                    var node = nodes.get(i).getAsJsonObject();
                    conditions[i] = new Condition(node.get("name_hash").getAsString(), node.get("greater").getAsInt(),
                            node.get("less").getAsInt(), node.get("result").getAsInt(), fields(node));
                    needsAncestors |= conditions[i].fields == null;
                }
            }
            actions.put(key, new Action(type, groups, links, conditions));
        }
        var tokens = resource.getAsJsonObject("token_registry");
        if (tokens == null) return;
        for (int dimension : dimensions) {
            var rows = tokens.getAsJsonObject(Integer.toString(dimension));
            if (rows == null) continue;
            var table = new HashMap<String, Token>();
            for (var entry : rows.entrySet()) {
                var row = entry.getValue().getAsJsonObject();
                long[] mask = fields(row);
                List<String> ancestors=List.of();
                if (needsAncestors || mask == null) {
                    var parents=row.getAsJsonArray("ancestors");
                    ancestors=new ArrayList<>(parents.size());
                    for (var parent : parents) ancestors.add(parent.getAsString());
                }
                table.put(entry.getKey(), new Token(mask, ancestors));
            }
            registry.put(dimension, table);
        }
    }

    private static long[] fields(JsonObject row) {
        JsonArray values = row.getAsJsonArray("packed_fields");
        if (values == null) return null;
        long[] mask = new long[values.size()];
        for (int i = 0; i < mask.length; i++) mask[i] = values.get(i).getAsLong();
        return mask;
    }

    public static String hash(String text) {
        int value = 0x811c9dc5;
        for (byte b : text.getBytes(StandardCharsets.UTF_8)) value = value * 16777619 ^ (b & 255);
        return String.format(java.util.Locale.ROOT, "%08X", value);
    }

    /** Return the original weighted candidate group, without inventing missing context. */
    public List<Choice> choices(String action, Map<Integer, String> context) {
        return choicesByHash(hash(action),context);
    }

    /** Hash entry point also preserves source actions whose names are not recovered. */
    public List<Choice> choicesByHash(String action, Map<Integer, String> context) {
        return groupByHash(action,context).choices;
    }
    private Group groupByHash(String action,Map<Integer,String> context) {
        Action row = actions.get(action.toUpperCase(java.util.Locale.ROOT));
        if (row == null) throw new IllegalArgumentException("Unknown source action: " + action);
        if (row.type != 1 && row.type != 2) throw new IllegalArgumentException("Unsupported source selector type");
        int group = row.type == 2 ? resolveLink(row, context, 0, row.links.length) : 0;
        return row.groups.get(group);
    }

    // SK2999 F67190/F67330: authored child order, then the link entry's
    // explicit fallback. Climbing to a parent or globally ranking ancestors
    // loses this fallback (notably the source pulse-rifle fire branch).
    private int resolveLink(Action row, Map<Integer, String> context, int link,
                            int remaining) {
        if (remaining<=0) throw new IllegalArgumentException("Selector link cycle");
        Link edge = row.links[link];
        int dim = edge.dimension, entry = edge.entry;
        String token = context.get(dim);
        if (token == null) throw new IllegalArgumentException("Missing source dimension " + dim);
        token = token.toUpperCase(java.util.Locale.ROOT);
        var tokens = registry.get(dim);
        Token input = tokens == null ? null : tokens.get(token);
        if (tokens != null && input == null) throw new IllegalArgumentException("Unknown source token " + token);
        Integer found = search(row, context, entry, token, input, remaining, row.conditions.length);
        return found == null ? result(row, context, entry, remaining) : found;
    }

    private int result(Action row, Map<Integer, String> context, int index,
                       int remaining) {
        int result = row.conditions[index].result;
        if (result == 0) throw new IllegalArgumentException("Invalid selector link");
        return result < 0 ? -result - 1 : resolveLink(row, context, result - 1, remaining-1);
    }

    private Integer search(Action row, Map<Integer, String> context, int index,
                           String token, Token input, int seenLinks,
                           int remaining) {
        Integer chosen = null;
        while (index >= 0) {
            if (remaining--<=0) throw new IllegalArgumentException("Selector child cycle");
            Condition node = row.conditions[index];
            if (node.name.equals(token)) return result(row, context, index, seenLinks);
            if (subset(node, input, token)) {
                Integer child = search(row, context, node.greater, token,
                        input, seenLinks, remaining);
                if (child == null) return result(row, context, index, seenLinks);
                chosen = child;
            }
            index = node.less;
        }
        return chosen;
    }

    private boolean subset(Condition node, Token input, String token) {
        if (input != null && node.fields != null && input.fields != null) {
            long[] a = node.fields, b = input.fields;

            if ((a[a.length-1] & b[b.length-1] & 0x80000000L) == 0) return false;
            for (int i = 0; i < a.length; i++) if ((a[i] & ~b[i]) != 0) return false;
            return true;
        }
        return (input != null && input.ancestors.contains(node.name)) || node.name.equals(token);
    }

    public String choose(String action, Map<Integer, String> context, RandomGenerator random) {
        var group=groupByHash(hash(action),context);
        var choices=group.choices;
        double value=random.nextDouble()*group.total;
        for (Choice choice : choices) {
            value -= choice.weight(); if (value < 0) return choice.animation();
        }
        throw new IllegalStateException("Unable to choose source clip");
    }

    public record Choice(String clip, double weight) {
        public String animation() { return "native." + clip.toLowerCase(java.util.Locale.ROOT); }
    }
}
