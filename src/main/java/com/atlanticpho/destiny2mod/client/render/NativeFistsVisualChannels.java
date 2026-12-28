package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.util.HashSet;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Per-allocation source namespace lookup. Only actually requested consumer
 * keys are resolved. Source getters, authored input cells, creation rows and
 * inherited parent namespaces retain distinct owners and provenance. */
final class NativeFistsVisualChannels {
    @FunctionalInterface interface LeafReader {
        /** Null means this actual context has no provider for this key. */
        float[] read(Context actualContext,String originalKey);
    }
    @FunctionalInterface interface OriginalExpression {
        /** Receives the whole original channel, including its interpolator.
         * Stateful channels must sample their actual per-allocation state;
         * returning the unsmoothed expression is not an admitted substitute. */
        float[] evaluate(Context actualContext,JsonObject originalChannel,
                         Map<String,float[]> actualDependencies);
        default float[] evaluate(Context actualContext,NativeFistsVisualSourcePrograms.Program program,Map<String,float[]> dependencies){
            return evaluate(actualContext,program.sourceCopy(),dependencies);
        }
    }
    static final class Missing extends IllegalStateException {
        Missing(String context,String key,String reason){super("Actual Fists channel "+key+" missing in "+context+": "+reason);}
    }
    /** One actually constructed import namespace, in original provider order.
     * A retained key is admitted only after this complete actual domain has
     * failed to find an export; an unimplemented existing exporter still fails. */
    record OriginalImportDomain(String namespace,List<Context> orderedActualProviders,
                                Set<String> retainAfterActualExportMiss,String sourceProof) {
        OriginalImportDomain {namespace=key(namespace);orderedActualProviders=new java.util.ArrayList<>(orderedActualProviders);
            retainAfterActualExportMiss=Set.copyOf(retainAfterActualExportMiss);
            if(sourceProof==null||sourceProof.isBlank())throw new IllegalArgumentException("Actual import-domain source proof required");}
        @Override public List<Context> orderedActualProviders(){return java.util.Collections.unmodifiableList(orderedActualProviders);}
    }
    /** Shared source graph, with the engine imports grouped once per resource version. */
    static final class Graph {
        private final JsonObject source;
        private final Map<String,Set<String>> engines;
        private final Map<String,NativeFistsVisualSourcePrograms.Program> programs;
        private final int component;
        private final Map<String,JsonObject> importRows=new LinkedHashMap<>();
        private final Map<String,String> exports=new LinkedHashMap<>(),parentKeys=new LinkedHashMap<>(),creationKeys=new LinkedHashMap<>();
        private final Set<String> ambiguousImports=new HashSet<>(),ambiguousParents=new HashSet<>(),ambiguousExports=new HashSet<>();
        private final boolean invalidRange;
        Graph(JsonObject original){this(original,original.getAsJsonArray("optional_import_range"));}
        private Graph(JsonObject original,com.google.gson.JsonArray range){
            this(original,range==null||range.size()!=2?-2:range.get(0).getAsInt(),
                range==null||range.size()!=2?-2:range.get(1).getAsInt());
        }
        Graph(JsonObject original,int first,int last){
            // Input belongs to the resource generation. Only each Context owns mutable channel state.
            source=original;component=Integer.parseUnsignedInt(source.get("component").getAsString(),16);
            var compiled=new LinkedHashMap<String,NativeFistsVisualSourcePrograms.Program>();
            for(var entry:source.getAsJsonObject("channels").entrySet()){
                var channel=entry.getValue().getAsJsonObject();
                if(!channel.get("bytecode").getAsString().isEmpty())compiled.put(entry.getKey(),new NativeFistsVisualSourcePrograms.Program(channel));
            }
            programs=compiled;
            var imports=new LinkedHashMap<String,Set<String>>();
            var rows=source.getAsJsonObject("namespace_tables").getAsJsonArray("parent");
            if(rows!=null)for(var item:rows){
                var row=item.getAsJsonObject();
                String target=key(row.get("target_hash").getAsString());
                var prev=importRows.putIfAbsent(target,row);
                if(prev!=null&&!prev.equals(row))ambiguousImports.add(target);
                String parent=row.get("hash").getAsString(),old=parentKeys.putIfAbsent(target,parent);
                if(old!=null&&!old.equals(parent))ambiguousParents.add(target);
                var channel=source.getAsJsonObject("channels").getAsJsonObject(target);
                if(channel!=null&&channel.get("bytecode").getAsString().isEmpty())
                    imports.computeIfAbsent(row.get("namespace").getAsString(),unused->new HashSet<>()).add(target);
            }
            imports.replaceAll((namespace,keys)->Set.copyOf(keys));
            engines=imports;
            var local=source.getAsJsonObject("namespace_tables").getAsJsonArray("local");
            if(local!=null)for(var item:local){
                var row=item.getAsJsonObject();
                String name=row.get("hash").getAsString(),target=key(row.get("target_hash").getAsString());
                String old=exports.putIfAbsent(name,target);
                if(old!=null&&!old.equals(target))ambiguousExports.add(name);
            }
            invalidRange=!(first==-1&&last==-1)&&(first<0||last<first||rows==null||last>=rows.size());
            if(!invalidRange&&first>=0)for(int i=first;i<=last;i++){
                var row=rows.get(i).getAsJsonObject();
                creationKeys.putIfAbsent(row.get("hash").getAsString(),row.get("target_hash").getAsString());
            }
        }
        int component(){return component;}
    }
    static final class Context {
        private final String allocation;
        private final int graphResource;
        private final JsonObject graph;
        private final Graph definition;
        private final Context parent;
        private final Map<String,float[]> creation;
        private final Set<String> ignoredActualCreationKeys;
        private final LeafReader leaves;
        private final OriginalExpression evaluator;
        private final Map<String,float[]> cache=new LinkedHashMap<>();

        private final Set<String> resolving=new HashSet<>();
        private Set<String> mcExportedKeys;
        private long frame=Long.MIN_VALUE;
        private boolean originalDomainsBound;
        private Map<String,OriginalImportDomain> originalDomains=Map.of();
        private final Map<String,float[]> retainedOriginalInputStorage=new LinkedHashMap<>();
        private final Map<String,Context> boundOriginalProviders=new LinkedHashMap<>();
        private long importGeneration,providerBinds,providerUnbinds;

        Context(String actualAllocationContext,int actualGraphResource,JsonObject originalGraph,
                Context actualParent,Map<String,float[]> actualCreationNamespace,
                LeafReader actualLeaves,OriginalExpression actualObjectEvaluator){
            this(actualAllocationContext,actualGraphResource,new Graph(originalGraph),actualParent,actualCreationNamespace,actualLeaves,actualObjectEvaluator);
        }
        Context(String actualAllocationContext,int actualGraphResource,Graph preparedGraph,
                Context actualParent,Map<String,float[]> actualCreationNamespace,
                LeafReader actualLeaves,OriginalExpression actualObjectEvaluator){
            if(actualAllocationContext==null||actualAllocationContext.isBlank())throw new IllegalArgumentException("Actual allocation context required");
            allocation=actualAllocationContext;graphResource=actualGraphResource;
            definition=preparedGraph;
            graph=definition.source;
            if(definition.component!=actualGraphResource)throw new IllegalArgumentException("Different original graph resource");
            parent=actualParent;leaves=Objects.requireNonNull(actualLeaves);evaluator=Objects.requireNonNull(actualObjectEvaluator);
            var rows=new LinkedHashMap<String,float[]>();var ignored=new HashSet<String>();
            // These are actual appended creation rows. CurrentD16550 first
            // restricts them to the source optional-import range. The four
            // independent native inline slots have a different local-first
            // branch and are not conflated with this ordered append domain.
            for(var e:Objects.requireNonNull(actualCreationNamespace).entrySet()){
                String original=key(e.getKey()),target=creationTarget(original);
                if(target!=null)rows.put(target,vector(e.getValue()));else ignored.add(original);
            }
            creation=rows;ignoredActualCreationKeys=Set.copyOf(ignored);
        }
        /** This closure describes actual MC allocations and admitted peer links;
         * it does not assert that an uncaptured native business publisher is absent. */
        void bindOriginalImportDomains(List<OriginalImportDomain> actualDomains){
            if(originalDomainsBound||frame!=Long.MIN_VALUE)throw new IllegalStateException("Original import domains bind once before actual allocation frames");
            replaceOriginalImportDomains(actualDomains);
        }
        /** The MOD's real related-actor domain changes when an FX allocation
         * is created or released. Existing bindings retain their provider until
         * it actually unlinks; a later exporter does not steal a live binding. */
        void replaceOriginalImportDomains(List<OriginalImportDomain> actualDomains){
            if(!resolving.isEmpty())throw new IllegalStateException("Cannot replace an import domain during its source query");
            var domains=new LinkedHashMap<String,OriginalImportDomain>();
            for(var domain:actualDomains){
                if(domains.putIfAbsent(domain.namespace(),domain)!=null)throw new IllegalArgumentException("Duplicate actual source import namespace");
                var imported=originalImportedEngineKeys(domain.namespace());
                var retained=domain.retainAfterActualExportMiss();
                if(imported!=retained&&!imported.containsAll(retained))throw new IllegalArgumentException("Retained source cell is not an original engine import in this namespace");
            }
            if(originalDomainsBound&&originalDomains.equals(domains))return;
            for(var it=boundOriginalProviders.entrySet().iterator();it.hasNext();){
                var bound=it.next();
                var row=originalImport(bound.getKey());
                var domain=row==null?null:domains.get(key(row.get("namespace").getAsString()));
                if(domain==null||!domain.orderedActualProviders().contains(bound.getValue())){
                    // Actual D15350 -> D145E0 unbind restores source initial
                    // storage. A last-provider value is not the unbound value.
                    retainedOriginalInputStorage.remove(bound.getKey());
                    it.remove();
                    providerUnbinds++;
                }
            }
            originalDomains=domains;originalDomainsBound=true;
            importGeneration++;
            cache.clear();
        }
        void appendRelatedProvider(Context added){
            var domain=originalDomains.get("811C9DC5");
            if(domain==null||domain.retainAfterActualExportMiss().isEmpty())return;
            if(!resolving.isEmpty())throw new IllegalStateException("Cannot append an import during its source query");
            domain.orderedActualProviders.add(added);
            importGeneration++;
            cache.clear();
        }
        Set<String> originalImportedEngineKeys(String namespace){
            return definition.engines.getOrDefault(key(namespace),Set.of());
        }
        /** A source player graph includes unrelated game systems. The MOD
         * advertises only its implemented player quantities to related FX,
         * rather than presenting every native export as a live MC provider. */
        void limitMcExportedKeys(Set<String> actualImplementedKeys){
            if(frame!=Long.MIN_VALUE||mcExportedKeys!=null)throw new IllegalStateException("MC export capability binds once before publication");
            var selected=new HashSet<String>();
            for(String raw:actualImplementedKeys){String k=key(raw);
                if(originalExport(k)==null)throw new IllegalArgumentException("MC export is not a source graph export: "+k);
                selected.add(k);}
            mcExportedKeys=Set.copyOf(selected);
        }
        String actualAllocationContext(){return allocation;}
        int actualGraphResource(){return graphResource;}
        Context actualParent(){return parent;}
        long actualFrame(){return frame;}
        void beginFrame(long actualFrame){
            // Advance only the explicitly bound actual namespace provider.
            // This does not select an actor or invent an absent provider.
            if(parent!=null)parent.beginFrame(actualFrame);
            if(frame==actualFrame)return;
            if(!resolving.isEmpty())throw new IllegalStateException("Cannot advance a resolving source frame");
            frame=actualFrame;cache.clear();
            // Only original stateful channels proven to feed actual owned
            // consumers are scheduled here. Their history must advance even
            // on a frame when that downstream Work does not query its value.
            if(graph.has("actual_interpolated_consumer_keys"))for(var name:graph.getAsJsonArray("actual_interpolated_consumer_keys"))value(name.getAsString());
        }
        float scalar(String originalKey){return value(originalKey)[0];}
        float[] value(String originalKey){
            String k=key(originalKey);if(frame==Long.MIN_VALUE)throw new Missing(allocation,k,"no actual frame publication");
            float[] old=cache.get(k);if(old!=null)return old.clone();
            if(!resolving.add(k))throw new Missing(allocation,k,"source feedback cycle needs its original state consumer");
            try{
                var channels=graph.getAsJsonObject("channels");
                JsonObject c=channels.has(k)?channels.getAsJsonObject(k):null;
                float[] result;
                if(creation.containsKey(k)){
                    if(c!=null&&!c.get("bytecode").getAsString().isEmpty())throw new Missing(allocation,k,"creation override of computed output requires original authority proof");
                    result=creation.get(k);
                }else if(c!=null&&!c.get("bytecode").getAsString().isEmpty()){
                    var program=definition.programs.get(k);var deps=new LinkedHashMap<String,float[]>();
                    for(String input:program.inputs){String d=key(input);deps.put(d,value(d));}
                    result=evaluator.evaluate(this,program,Map.copyOf(deps));
                    
                }else{
                    // A getter on this actual allocation wins before its own
                    // declared inheritance. It cannot borrow a different child.
                    result=leaves.read(this,k);
                    
                    if(result==null){
                        if(originalDomainsBound)result=originalImportValue(k,c);
                        else {
                            String inherited=parentKey(k);
                            if(inherited==null)throw new Missing(allocation,k,"no actual local getter or declared parent alias");
                            if(parent==null)throw new Missing(allocation,k,"declared parent namespace has no actual parent allocation");
                            if(parent.frame!=frame)throw new Missing(allocation,k,"actual parent frame is not current");
                            result=parent.value(inherited);
                        }
                    }
                }
                result=vector(result);if(retainedOriginalInputStorage.containsKey(k))retainedOriginalInputStorage.put(k,result.clone());cache.put(k,result);return result.clone();
            }finally{resolving.remove(k);}
        }
        /** Only source consumers determine this set. No eager all-graph fill. */
        Map<String,float[]> requested(Set<String> actualConsumerKeys){var out=new LinkedHashMap<String,float[]>();for(String k:actualConsumerKeys)out.put(key(k),value(k));return Map.copyOf(out);}
        Map<String,Object> snapshot(){var result=new LinkedHashMap<String,Object>();result.put("actual_allocation_context",allocation);result.put("graph",String.format("%08X",graphResource));result.put("actual_frame",frame);result.put("actual_creator_lineage",parent==null?"none":parent.allocation);result.put("actual_creation_keys",creation.keySet());result.put("ignored_actual_append_creation_keys",ignoredActualCreationKeys);result.put("actually_requested_keys",Set.copyOf(cache.keySet()));result.put("unrequested_leaves_required",false);result.put("original_import_domains",originalDomains.values().stream().map(d->Map.of("namespace",d.namespace(),"actual_provider_order",d.orderedActualProviders().stream().map(Context::actualAllocationContext).toList(),"retained_keys_after_actual_miss",d.retainAfterActualExportMiss(),"source_proof",d.sourceProof())).toList());result.put("retained_actual_source_input_keys",Set.copyOf(retainedOriginalInputStorage.keySet()));result.put("actual_import_generation",importGeneration);result.put("actual_provider_binds",providerBinds);result.put("actual_provider_unbinds",providerUnbinds);var bindings=new LinkedHashMap<String,String>();boundOriginalProviders.forEach((k,v)->bindings.put(k,v.actualAllocationContext()));result.put("actual_bound_providers",Map.copyOf(bindings));result.put("actual_unlink_restores_original_initial_storage",true);result.put("native_all_business_publisher_capture",false);result.put("source_initial_values_are_permanent_constants",false);return Map.copyOf(result);}
        /** Actual original setter publication after a Work tick invalidates
         * same-frame lookup caches. This does not replay any Work or advance
         * an already sampled stateful interpolator a second time. */
        void invalidateOriginalPublication(long actualPublishedFrame){
            if(frame!=actualPublishedFrame)return;
            if(!resolving.isEmpty())throw new IllegalStateException("Original publication during a recursive query");
            cache.clear();
        }
        private float[] originalImportValue(String target,JsonObject originalChannel){
            JsonObject selected=originalImport(target);
            if(selected==null)throw new Missing(allocation,target,"no declared original namespace import");
            String namespace=key(selected.get("namespace").getAsString()),requested=key(selected.get("hash").getAsString());
            var domain=originalDomains.get(namespace);if(domain==null)throw new Missing(allocation,target,"actual original import namespace has not been constructed: "+namespace);
            var bound=boundOriginalProviders.get(target);
            if(bound!=null){
                String exported=Objects.requireNonNull(bound.originalExport(requested),"Bound source export disappeared without an actual unlink");
                if(bound.frame!=frame)bound.beginFrame(frame);
                float[] value=bound.value(exported);return value;
            }
            for(var actualProvider:domain.orderedActualProviders){
                String exported=actualProvider.originalExport(requested);if(exported==null)continue;
                // This is a found actual exporter. Its implementation failure
                // is not converted into a missing-provider template path.
                if(actualProvider.frame!=frame)actualProvider.beginFrame(frame);
                float[] value=actualProvider.value(exported);boundOriginalProviders.put(target,actualProvider);providerBinds++;return value;
            }
            if(!domain.retainAfterActualExportMiss().contains(target))throw new Missing(allocation,target,"actual export miss is outside the admitted retained-input source scope");
            if(originalChannel==null||!originalChannel.get("bytecode").getAsString().isEmpty()||!originalChannel.has("runtime_initial_bits"))throw new Missing(allocation,target,"no exact original runtime input storage");
            var current=retainedOriginalInputStorage.get(target);
            if(current==null){var bits=originalChannel.getAsJsonArray("runtime_initial_bits");if(bits.size()!=4)throw new IllegalArgumentException("Exact original float4 input storage required");current=new float[4];for(int i=0;i<4;i++)current[i]=Float.intBitsToFloat(Integer.parseUnsignedInt(bits.get(i).getAsString(),16));retainedOriginalInputStorage.put(target,current);}
            return current.clone();
        }
        private JsonObject originalImport(String target){
            if(definition.ambiguousImports.contains(target))throw new Missing(allocation,target,"ambiguous original namespace import order");
            return definition.importRows.get(target);
        }
        float[] exportedValue(String requested){
            String local=originalExport(requested);
            return local==null?null:value(local);
        }
        private String originalExport(String requested){
            if(mcExportedKeys!=null&&!mcExportedKeys.contains(requested))return null;
            if(definition.ambiguousExports.contains(requested))throw new Missing(allocation,requested,"ambiguous actual original export rows");
            return definition.exports.get(requested);
        }
        private String creationTarget(String originalKey){
            if(definition.invalidRange)throw new IllegalArgumentException("Original optional-import range differs");
            return definition.creationKeys.get(originalKey);
        }
        private String parentKey(String k){
            if(definition.ambiguousParents.contains(k))throw new Missing(allocation,k,"multiple original parent aliases need actual query order");
            return definition.parentKeys.get(k);
        }
    }
    static String key(String value){
        if(value==null||value.length()!=8)throw new IllegalArgumentException("Original eight-hex channel key required");
        boolean lower=false;
        for(int i=0;i<8;i++){
            char c=value.charAt(i);
            if(c>='0'&&c<='9'||c>='A'&&c<='F')continue;
            if(c<'a'||c>'f')throw new IllegalArgumentException("Original eight-hex channel key required");
            lower=true;
        }
        return lower?value.toUpperCase(java.util.Locale.ROOT):value;
    }
    private static float[] vector(float[] value){if(value==null||value.length!=4)throw new IllegalArgumentException("Actual float4 source value required");return value.clone();}
    private NativeFistsVisualChannels(){}
}
