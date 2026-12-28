package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.util.HashSet;
import java.util.Set;

/** Bind the original group tree to the source emitters registered by this resource generation. */
final class NativeBurningMaulTerminalSelection {
    static NativeThermiteSourceTimeline.Plan prepare(JsonObject selected, Set<Integer> registeredWorks) {
        var groups = selected.getAsJsonArray("groups");
        var works = selected.getAsJsonArray("works");
        var parents = new HashSet<Integer>();
        for (int index : registeredWorks) {
            int parent = works.get(index).getAsJsonObject().get("parent").getAsInt();
            while (parent >= 0 && parents.add(parent))
                parent = groups.get(parent).getAsJsonObject().get("parent").getAsInt();
        }
        for (var entry : groups) {
            var children = entry.getAsJsonObject().getAsJsonArray("children");
            for (int i = children.size()-1; i >= 0; i--) {
                int key = children.get(i).getAsInt();
                if (!((key & 255) == 0 ? parents : registeredWorks).contains(key >>> 16))
                    children.remove(i);
            }
        }
        return new NativeThermiteSourceTimeline.Plan(selected);
    }
    private NativeBurningMaulTerminalSelection() {}
}
