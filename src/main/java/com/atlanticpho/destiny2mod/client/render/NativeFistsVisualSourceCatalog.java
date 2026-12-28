package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Source resources used by the actual whole-owner context factory. */
final class NativeFistsVisualSourceCatalog {
    // D885 group3's predicate and D8AF Work0 -> CA72's object read are
    // actual owned consumers. D8B0's exported5E48E410 additionally needs a
    // real related-provider selection; it is not an unconditional local read.
    private static final Map<String,String> LINKED_INTERPOLATED_CONSUMERS=Map.of(
        "80C3D89B","CD6FA091","80C3D8B0","CD59DC04");
    private static Map<Integer,NativeFistsVisualChannels.Graph> graphs;

    private static Map<Integer,NativeFistsAllocationLifetime.Definition> lifetimeDefinitions;
    private static Map<String,NativeFistsVisualInputCells.Layout> getterLayouts;
    static void clearSources(){graphs=null;getterLayouts=null;lifetimeDefinitions=null;}
    static void install(NativeSolarSourceAssets actualAssets)throws IOException{
        var source=actualAssets.installationParameter("arc_fists_visual_graphs");
        var ports=actualAssets.installationParameter("arc_fists_visual_getters");
        var duration=actualAssets.installationParameter("arc_fists_visual_lifetimes");
        var linked=actualAssets.installationParameter("arc_fists_model_linked_visual_graphs");
        var map=new LinkedHashMap<Integer,NativeFistsVisualChannels.Graph>();
        for(var raw:actualAssets.installationParameter("arc_fists_surface_impact_graphs").getAsJsonArray("graphs"))source.getAsJsonArray("graphs").add(raw);
        for(var raw:source.getAsJsonArray("graphs")){
            var graph=new NativeFistsVisualChannels.Graph(raw.getAsJsonObject());
            map.put(graph.component(),graph);
        }
        for(var raw:linked.getAsJsonArray("graphs")){
            var graph=raw.getAsJsonObject();
            var original=graph.getAsJsonObject("default_parent_import_range");
            String key=LINKED_INTERPOLATED_CONSUMERS.get(graph.get("component").getAsString());
            if(key!=null){
                var consumers=new JsonArray();consumers.add(key);graph.add("actual_interpolated_consumer_keys",consumers);
            }
            var compiled=new NativeFistsVisualChannels.Graph(graph,original.get("first").getAsInt(),original.get("last").getAsInt());
            map.put(compiled.component(),compiled);
        }
        for(var raw:actualAssets.installationParameter("arc_fists_surface_getters").getAsJsonArray("ports"))ports.getAsJsonArray("ports").add(raw);
        for(var raw:linked.getAsJsonArray("ports"))ports.getAsJsonArray("ports").add(raw);
        var timers=new LinkedHashMap<Integer,NativeFistsAllocationLifetime.Definition>();
        for(var raw:duration.getAsJsonArray("wrappers")){
            var wrapper=raw.getAsJsonObject();var definitions=wrapper.getAsJsonArray("timers");
            timers.put((int)Long.parseUnsignedLong(wrapper.get("wrapper").getAsString(),16),new NativeFistsAllocationLifetime.Definition(definitions.get(0).getAsJsonObject()));
        }
        lifetimeDefinitions=Map.copyOf(timers);
        getterLayouts=NativeFistsVisualInputCells.prepare(ports);graphs=map;
    }
    static NativeFistsVisualChannels.Graph preparedGraph(int id){return Objects.requireNonNull(graphs.get(id),"Unknown Fists source graph");}

    static Map<String,NativeFistsVisualInputCells.Layout> getterLayouts(){return getterLayouts;}
    static Map<Integer,NativeFistsAllocationLifetime.Definition> lifetimeDefinitions(){return lifetimeDefinitions;}

    private NativeFistsVisualSourceCatalog(){}
}
