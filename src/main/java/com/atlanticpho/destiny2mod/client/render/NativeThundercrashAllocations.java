package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.*;

/** Runtime namespaces for one paid Thundercrash. A contact changes the selected
 * actor; an independent child changes its frame. Neither creates another paid
 * ability, borrows a Fists state, nor owns its creator's mutable input cells. */
final class NativeThundercrashAllocations {
    interface Inputs {
        NativeFistsVisualChannels.Context playerNamespace(Object actor);
        float[] read(Allocation allocation,String key);
    }
    final class Allocation {
        final long id;
        final int wrapper;
        final Object actor;
        final Allocation creator;
        final NativeSolarWork16.Frame independentFrame;
        final Map<Integer,NativeSolarWork33.Pose> externalFrames;
        final boolean contactTarget;
        final NativeFistsVisualInputCells cells;
        final NativeFistsVisualChannels.Context context;
        final NativeFistsVisualSourcePrograms programs;
        final NativeFistsAllocationLifetime lifetime;
        final NativeFistsSurfaceLocalChannels local;
        private double previousOrdinal;
        private float delta;
        private boolean linked=true,retired;

        private Allocation(long id,int wrapper,Object actor,Allocation creator,
                NativeSolarWork16.Frame independentFrame,Map<Integer,NativeSolarWork33.Pose> external,
                boolean contactTarget,Map<String,float[]> creation,double ordinal,long frame){
            this.id=id;this.wrapper=wrapper;this.actor=Objects.requireNonNull(actor);this.creator=creator;
            this.independentFrame=independentFrame;externalFrames=Map.copyOf(external);this.contactTarget=contactTarget;
            previousOrdinal=ordinal;
            String name="Thundercrash:"+paid+"/allocation:"+id+"/wrapper:"+hex(wrapper);
            cells=new NativeFistsVisualInputCells(name,hex(wrapper),source.cells);
            var timer=source.lifetimes.get(wrapper);
            lifetime=timer==null?null:new NativeFistsAllocationLifetime(timer,ordinal);
            int graph=source.wrapperGraphs.getOrDefault(wrapper,0);
            local=graph==source.localChannels.graph()?new NativeFistsSurfaceLocalChannels(name,source.localChannels):null;
            programs=new NativeFistsVisualSourcePrograms(math,unused->delta);
            var parent=contactTarget||creator==null?inputs.playerNamespace(actor):creator.context;
            context=new NativeFistsVisualChannels.Context(name,graph,
                graph==0?EMPTY:Objects.requireNonNull(source.graphs.get(graph)),parent,creation,(actual,key)->{
                    if(local!=null){var value=local.value(key);if(value!=null)return value;}
                    if(lifetime!=null&&key.equals("414428AF"))return lifetime.remaining(actual,currentOrdinal);
                    var stored=cells.read(actual.actualGraphResource(),key);
                    return stored!=null?stored:inputs.read(this,key);
                },programs);
            context.beginFrame(frame);
        }
        float[] value(String key){return context.value(key);}
        NativeSolarSequenceOwner.Callbacks setter(int sequence,NativeThermiteSourceTimeline.Work work){
            if(work.kind()==2){
                if(local==null)throw new IllegalArgumentException("No Work2 channel on the actual allocation");
                return local.callbacks(sequence,work,context);
            }
            var definition=Objects.requireNonNull(source.setters.get(new NativeFistsVisualOriginalWork3.SourceKey(sequence,work.index())));
            return NativeFistsVisualOriginalWork3.callbacks(definition,work,
                key->cells.hasOriginalName(key)?new NativeFistsVisualOriginalWork3.Target(context,cells):null,
                NativeThundercrashAllocations.this::factsChanged);
        }
        boolean expired(){return lifetime!=null&&lifetime.expired();}
        boolean retired(){return retired;}
        Map<String,Object> snapshot(){
            var result=new LinkedHashMap<String,Object>();
            result.put("allocation",id);result.put("wrapper",hex(wrapper));result.put("creator",creator==null?0:creator.id);
            result.put("contact_target",contactTarget);result.put("independent_frame",independentFrame!=null);
            result.put("linked",linked);result.put("retired",retired);result.put("context",context.snapshot());
            result.put("cells",cells.snapshot());if(lifetime!=null)result.put("lifetime",lifetime.snapshot());
            if(local!=null)result.put("local_channel",local.snapshot());return Map.copyOf(result);
        }
    }
    private static final NativeFistsVisualChannels.Graph EMPTY=emptyGraph();
    private final long paid;
    private final NativeThundercrashEffects source;
    private final NativeSolarFloatMath math;
    private final Inputs inputs;
    private final List<Allocation> allocations=new ArrayList<>();
    private double currentOrdinal;
    private long frame=Long.MIN_VALUE,nextId=1;
    NativeThundercrashAllocations(long paid,NativeThundercrashEffects source,NativeSolarFloatMath math,Inputs inputs){
        this.paid=paid;this.source=Objects.requireNonNull(source);this.math=Objects.requireNonNull(math);this.inputs=Objects.requireNonNull(inputs);
    }
    Allocation create(int wrapper,Object actor,Allocation creator,NativeSolarWork16.Frame independentFrame,
            Map<Integer,NativeSolarWork33.Pose> external,boolean contactTarget,Map<String,float[]> creation,
            double ordinal,long actualFrame){
        if(!source.wrapperSequences.containsKey(wrapper))throw new IllegalArgumentException("Unselected source wrapper");
        if(creator!=null&&!allocations.contains(creator))throw new IllegalArgumentException("Foreign paid creator");
        currentOrdinal=ordinal;
        var allocation=new Allocation(nextId++,wrapper,actor,creator,independentFrame,external,contactTarget,creation,ordinal,actualFrame);
        allocations.add(allocation);links(allocation);return allocation;
    }
    /** Called once before scene advancement, in creation order. Neither a
     * diagnostic read nor a camera query advances a Work or the source RNG. */
    void frame(long actualFrame,double ordinal){
        if(frame==actualFrame)return;
        if(ordinal<currentOrdinal)throw new IllegalArgumentException("Actual allocation clock regressed");
        frame=actualFrame;currentOrdinal=ordinal;
        for(var allocation:allocations){
            allocation.delta=(float)((ordinal-allocation.previousOrdinal)/20.0);allocation.previousOrdinal=ordinal;
            allocation.context.beginFrame(actualFrame);
        }
        for(var allocation:allocations)if(allocation.lifetime!=null)
            allocation.lifetime.frame(allocation.context,ordinal);
    }
    void factsChanged(){for(var allocation:allocations)allocation.context.invalidateOriginalPublication(allocation.context.actualFrame());}
    void retire(Allocation actual){
        if(actual.retired)return;
        if(!allocations.remove(actual))throw new IllegalArgumentException("Foreign allocation retirement");
        actual.retired=true;actual.linked=false;actual.programs.retireActualContext(actual.context);links(actual);
    }
    void close(){for(var allocation:allocations){allocation.retired=true;allocation.linked=false;allocation.programs.retireActualContext(allocation.context);}allocations.clear();}
    List<Map<String,Object>> snapshot(){return allocations.stream().map(Allocation::snapshot).toList();}
    private void links(Allocation changed){
        for(var allocation:allocations){
            if(allocation.actor!=changed.actor&&allocation.creator!=changed)continue;
            var related=new ArrayList<NativeFistsVisualChannels.Context>();
            if(allocation.linked){
                var player=inputs.playerNamespace(allocation.actor);if(player!=null)related.add(player);
                for(var candidate:allocations)if(candidate!=allocation&&candidate.linked&&candidate.actor==allocation.actor)related.add(candidate.context);
            }
            var parents=allocation.linked&&allocation.creator!=null&&allocation.creator.linked?
                List.of(allocation.creator.context):List.<NativeFistsVisualChannels.Context>of();
            allocation.context.replaceOriginalImportDomains(List.of(
                new NativeFistsVisualChannels.OriginalImportDomain("811C9DC5",related,
                    allocation.context.originalImportedEngineKeys("811C9DC5"),"MC same controlled actor; selected source namespace and creation order"),
                new NativeFistsVisualChannels.OriginalImportDomain("5F6317D5",parents,
                    allocation.context.originalImportedEngineKeys("5F6317D5"),"Actual Work16/29/30 creator allocation")));
        }
    }
    private static NativeFistsVisualChannels.Graph emptyGraph(){
        var value=new JsonObject();value.addProperty("component","00000000");value.add("channels",new JsonObject());
        var tables=new JsonObject();tables.add("parent",new JsonArray());value.add("namespace_tables",tables);
        var range=new JsonArray();range.add(-1);range.add(-1);value.add("optional_import_range",range);
        return new NativeFistsVisualChannels.Graph(value);
    }
    private static String hex(int value){return String.format("%08X",value);}
}
