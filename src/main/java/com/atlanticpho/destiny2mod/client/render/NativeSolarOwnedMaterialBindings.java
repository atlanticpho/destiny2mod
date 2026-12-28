package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** Source material layout is compiled once per resource generation. A bound
 * stage owns only that draw's resolved values and retains the original native
 * shared-scope, TFX and static-texture override order. */
final class NativeSolarOwnedMaterialBindings {
    static final boolean RUNTIME_ADMITTED = false;
    static final boolean WHOLE_SKILL_TEST_ALLOWED = false;

    record SourceResourceView(String dimension, String scalarKind, Object originalBacking) {
        SourceResourceView {
            if (dimension == null || scalarKind == null || originalBacking == null)
                throw new IllegalArgumentException("Missing typed original resource view");
        }
    }
    /** Storage presence comes from the native producer, not reflected CB order. */
    record OriginalMaterialCBuffer(boolean originalStoragePresent, int originalBindSlot) {
        OriginalMaterialCBuffer {
            if (originalStoragePresent && (originalBindSlot < 0 || originalBindSlot > 13))
                throw new IllegalArgumentException("Actual native material CB slot required");
        }
    }

    /** Value identity for a native sampler; raw float bits retain signed zero
     * and the original LOD/border values without serializing JSON per draw. */
    record SamplerDescriptor(int filter, int maxAnisotropy, int addressU, int addressV, int addressW,
                             int mipBiasBits, int minLodBits, int maxLodBits,
                             int border0, int border1, int border2, int border3) {
        static SamplerDescriptor prepare(JsonObject source) {
            if (source.has("error")) throw new IllegalArgumentException("Original sampler descriptor unresolved");
            int filter = source.get("filter").getAsInt();
            JsonArray border = source.getAsJsonArray("border_color");
            return new SamplerDescriptor(filter, filter == 85 ? source.get("max_anisotropy").getAsInt() : 1,
                    source.get("address_u").getAsInt(), source.get("address_v").getAsInt(), source.get("address_w").getAsInt(),
                    bits(source.get("mip_bias").getAsFloat()), bits(source.get("min_lod").getAsFloat()),
                    bits(source.get("max_lod").getAsFloat()), bits(border.get(0).getAsFloat()),
                    bits(border.get(1).getAsFloat()), bits(border.get(2).getAsFloat()), bits(border.get(3).getAsFloat()));
        }
        private static int bits(float value) { return Float.floatToRawIntBits(value); }
        float mipBias() { return Float.intBitsToFloat(mipBiasBits); }
        float minLod() { return Float.intBitsToFloat(minLodBits); }
        float maxLod() { return Float.intBitsToFloat(maxLodBits); }
        float[] borderColour() { return new float[]{Float.intBitsToFloat(border0), Float.intBitsToFloat(border1),
                Float.intBitsToFloat(border2), Float.intBitsToFloat(border3)}; }
    }

    // Only diagnostics request a JSON representation. Keep the immutable
    // catalog row or the register operands, not a second tree per binding.
    private interface SourceExpression {
        JsonObject copy();
    }
    private record Authored(JsonObject row) implements SourceExpression {
        public JsonObject copy() { return row.deepCopy(); }
    }
    private record FrameRegister(String op,String stage,String register) implements SourceExpression {
        public JsonObject copy() {
            var row=new JsonObject();
            row.addProperty("op",op);
            row.addProperty("stage",stage);
            row.addProperty("register",register);
            return row;
        }
    }
    private record TextureRecord(JsonObject row) implements SourceExpression {
        public JsonObject copy() {
            var expression=row.deepCopy();
            expression.addProperty("op","material_texture");
            return expression;
        }
    }
    static final class ResourceBinding {
        private final String kind;
        private final int encodedStage, slot;
        private final Object sourceResource;
        private final SourceExpression expression;
        ResourceBinding(String kind, int encodedStage, int slot, Object sourceResource, JsonObject expression) {
            this(kind, encodedStage, slot, sourceResource, new Authored(expression.deepCopy()));
        }
        private ResourceBinding(String kind, int encodedStage, int slot, Object sourceResource, SourceExpression expression) {
            this.kind = kind; this.encodedStage = encodedStage; this.slot = slot;
            this.sourceResource = sourceResource; this.expression = expression;
        }
        String kind() { return kind; }
        int encodedStage() { return encodedStage; }
        int slot() { return slot; }
        Object sourceResource() { return sourceResource; }
        JsonObject originalExpression() { return expression.copy(); }
    }

    static final class BoundStage {
        private final Map<String, float[]> buffers;
        private final List<ResourceBinding> resourceOrder;
        private BoundStage(Map<String,float[]> ownedBuffers,List<ResourceBinding> resourceOrder){
            buffers = Collections.unmodifiableMap(ownedBuffers);
            this.resourceOrder=List.copyOf(resourceOrder);
        }
        Map<String, float[]> originalConstantBuffers() { return Collections.unmodifiableMap(copyBuffers(buffers)); }
        /** Device-only borrowed arrays. Bound or prepared stage owns them. Upload must not mutate them. */
        Map<String, float[]> constantBuffersForUpload() { return buffers; }
        List<ResourceBinding> originalResourceBindOrder() { return resourceOrder; }
        private static Map<String, float[]> copyBuffers(Map<String, float[]> source) {
            Map<String, float[]> copy = new LinkedHashMap<>();
            source.forEach((key, value) -> copy.put(key, value.clone()));
            return copy;
        }
    }
    private record ResourceType(String scalarKind, String dimension) {}
    private record Binding(String kind, int slot, String providerKey, SamplerDescriptor sampler, SourceExpression expression) {}
    record MaterialTexture(String tag, Boolean sourceSrgb, int slot) {
        boolean srgb() {
            if (sourceSrgb == null) throw new IllegalArgumentException("Original texture view metadata is unresolved: " + tag);
            return sourceSrgb;
        }
        String providerKey() { return "material_texture:" + tag + ":" + srgb(); }
    }
    record TextureDimensions(String providerKey, String tag) {}
    record ObjectChannel(String providerKey, int hash) {}
    private record StaticTexture(MaterialTexture texture, SourceExpression expression,String key) {
        StaticTexture(MaterialTexture texture,SourceExpression expression){
            this(texture,expression,texture.sourceSrgb()==null?null:texture.providerKey());
        }
    }

    static final class PreparedStage {
        private final String stage;
        private final int nativeStage, materialBufferSlot;
        private final boolean readsSceneColour;
        final NativeSolarSourceTfx.Prepared tfx;
        private final String materialRegister;
        private final float[] constantRows;
        private final Map<String, Integer> buffers;
        private final Map<String,float[]> constantBuffers;
        private final ResourceBinding[] fixedBindings;
        private final OriginalMaterialCBuffer standardBuffer;
        private final Map<Integer, ResourceType> srvs, uavs;
        private final List<Binding> sharedResources, sharedSamplers, bindings;
        private final List<StaticTexture> textures;
        private final List<MaterialTexture> materialTextures;
        private final List<SamplerDescriptor> materialSamplers;
        private final List<TextureDimensions> dimensions;
        private final List<ObjectChannel> objectChannels;

        private PreparedStage(String stage, JsonObject material, JsonObject program, JsonObject abi, boolean owned) {
            this.stage = stage;
            nativeStage = switch (stage) { case "Vertex" -> 2; case "Pixel" -> 1; case "Compute" -> 5;
                default -> throw new IllegalArgumentException("Unknown original shader stage"); };
            materialBufferSlot = material.get("buffer_slot").getAsInt();
            tfx = NativeSolarSourceTfx.prepareMaterial(material,program);
            Map<String, Integer> cb = new LinkedHashMap<>();
            abi.getAsJsonObject("cbuffers").entrySet().forEach(e -> cb.put(e.getKey(), Math.multiplyExact(e.getValue().getAsInt(), 4)));
            buffers = Collections.unmodifiableMap(cb);
            materialRegister="C_cb"+materialBufferSlot;
            constantRows=tfx.immutablePrefix(cb.getOrDefault(materialRegister,0));
            standardBuffer=materialBufferSlot>=0&&materialBufferSlot<=13?new OriginalMaterialCBuffer(true,materialBufferSlot):null;
            constantBuffers=cb.isEmpty()?Map.of():cb.size()==1&&cb.containsKey(materialRegister)&&constantRows!=null
                ?Map.of(materialRegister,constantRows):null;
            Map<Integer, ResourceType> srvTypes = new LinkedHashMap<>(), uavTypes = new LinkedHashMap<>();
            var declaredDimensions = abi.getAsJsonObject("resource_dimensions");
            for (var entry : abi.getAsJsonObject("resources").entrySet()) {
                String register = entry.getKey();
                srvTypes.put(register(register), new ResourceType(entry.getValue().getAsString(),
                        declaredDimensions != null && declaredDimensions.has(register) ? declaredDimensions.get(register).getAsString() : null));
            }
            JsonObject typedUavs = abi.getAsJsonObject("original_typed_UAVs");
            if (typedUavs != null) for (var entry : typedUavs.entrySet()) {
                var expected = entry.getValue().getAsJsonObject();
                uavTypes.put(register(entry.getKey()), new ResourceType(expected.get("scalar_kind").getAsString(), expected.get("dimension").getAsString()));
            }
            srvs = Collections.unmodifiableMap(srvTypes); uavs = Collections.unmodifiableMap(uavTypes);
            JsonArray samplerRows = material.getAsJsonArray("samplers"), textureRows = material.getAsJsonArray("textures");
            if (samplerRows == null) throw new IllegalArgumentException("Original sampler table required");
            if (textureRows == null) throw new IllegalArgumentException("Original texture table required");
            // Pixel t23 inherits the transparent scope (40:12) only when the material
            // supplies neither an authored texture nor an explicit resource binding.
            boolean inheritedColour = nativeStage == 1 && srvTypes.containsKey(23);
            List<Binding> compiled = new ArrayList<>(program.getAsJsonArray("bindings").size());
            for (JsonElement element : program.getAsJsonArray("bindings")) {
                var binding = element.getAsJsonObject(); var expression = binding.getAsJsonObject("expression");
                int encoded = binding.get("encoded_target").getAsInt();
                if ((encoded >>> 5) != nativeStage) throw new IllegalArgumentException("Source binding stage differs from original shader stage");
                String kind = binding.get("kind").getAsString(), op = expression.get("op").getAsString(), key = null;
                SamplerDescriptor sampler = null;
                if (op.equals("input")) {
                    if (!kind.equals("texture") && !kind.equals("native_buffer_SRV") && !kind.equals("uav"))
                        throw new IllegalArgumentException("Unclosed original resource binding kind: " + kind);
                    key = expression.get("extern").getAsInt() + ":" + expression.get("index").getAsInt() + ":" + expression.get("kind").getAsString();
                } else if (op.equals("sampler")) {
                    int index = expression.get("index").getAsInt();
                    for (JsonElement row : samplerRows) {
                        JsonObject descriptor = row.getAsJsonObject();
                        if (descriptor.get("index").getAsInt() == index) { sampler = SamplerDescriptor.prepare(descriptor); break; }
                    }
                    if (sampler == null) throw new IllegalArgumentException("Missing original material sampler: " + index);
                } else throw new IllegalArgumentException("Unclosed original resource expression: " + op);
                if ((encoded & 31) == 23 && !kind.equals("sampler")) inheritedColour = false;
                compiled.add(new Binding(kind, encoded & 31, key, sampler, new Authored(owned ? expression : expression.deepCopy())));
            }
            bindings = List.copyOf(compiled);
            fixedBindings=new ResourceBinding[bindings.size()];
            for(int i=0;i<bindings.size();i++){
                var b=bindings.get(i);
                if(b.sampler!=null)fixedBindings[i]=new ResourceBinding(b.kind,nativeStage,b.slot,b.sampler,b.expression);
            }
            materialSamplers = bindings.stream().map(Binding::sampler).filter(java.util.Objects::nonNull).distinct().toList();
            List<Binding> shared = new ArrayList<>();
            for (var entry : abi.getAsJsonObject("resources").entrySet())
                shared.add(shared(stage, nativeStage, "texture", entry.getKey(), "shared_frame_scope"));
            sharedResources = List.copyOf(shared);
            var samplerRegisters = new LinkedHashSet<String>();
            for (var pair : abi.getAsJsonObject("texture_sampler_pairs").entrySet())
                samplerRegisters.add(pair.getValue().getAsJsonObject().get("sampler").getAsString());
            shared = new ArrayList<>();
            for (String sampler : samplerRegisters) shared.add(shared(stage, nativeStage, "sampler", sampler, "shared_frame_sampler"));
            sharedSamplers = List.copyOf(shared);
            List<StaticTexture> staticTextures = new ArrayList<>(textureRows.size());
            List<MaterialTexture> textureViews = new ArrayList<>(textureRows.size());
            for (JsonElement element : textureRows) {
                JsonObject row = element.getAsJsonObject();
                var texture = new MaterialTexture(row.get("tag").getAsString(), row.has("srgb") ? row.get("srgb").getAsBoolean() : null, row.get("slot").getAsInt());
                if (texture.slot() == 23) inheritedColour = false;
                textureViews.add(texture); staticTextures.add(new StaticTexture(texture, new TextureRecord(row)));
            }
            readsSceneColour = inheritedColour;
            textures = List.copyOf(staticTextures); materialTextures = List.copyOf(textureViews);
            List<TextureDimensions> dimensionInputs = new ArrayList<>();
            List<ObjectChannel> channels = new ArrayList<>();
            for (JsonElement value : program.getAsJsonArray("inputs")) {
                var input = value.getAsJsonObject(); String kind = input.get("kind").getAsString();
                if (kind.equals("object_channel")) {
                    String key = input.get("key").getAsString();
                    channels.add(new ObjectChannel(key, Integer.parseUnsignedInt(key, 16)));
                }
                if (!kind.equals("texture_dimensions")) continue;
                String index = input.get("key").getAsString(); var table = material.getAsJsonObject("tile_inputs");
                if (table == null || !table.has(index) || !table.getAsJsonObject(index).has("tag"))
                    throw new IllegalArgumentException("Original material texture-parameter table mapping missing: " + index);
                dimensionInputs.add(new TextureDimensions("texture_dimensions:" + index, table.getAsJsonObject(index).get("tag").getAsString()));
            }
            dimensions = List.copyOf(dimensionInputs);
            objectChannels = List.copyOf(channels);
        }
        String stage() { return stage; }
        boolean readsSceneColour() { return readsSceneColour; }
        int materialBufferSlot() { return materialBufferSlot; }
        boolean hasOutputs() { return tfx.hasOutputs(); }
        void collectScalarInputs(java.util.Set<String> keys){tfx.collectInputs(keys);}
        boolean readsResource(String key) {
            for(var binding:bindings)if(key.equals(binding.providerKey))return true;
            return false;
        }
        boolean hasBuffer(String register) { return buffers.containsKey(register); }
        List<MaterialTexture> materialTextures() { return materialTextures; }
        List<SamplerDescriptor> materialSamplers() { return materialSamplers; }
        List<TextureDimensions> textureDimensions() { return dimensions; }
        List<ObjectChannel> objectChannels() { return objectChannels; }
        private void requireType(String kind, int slot, SourceResourceView view) {
            ResourceType expected = (kind.equals("uav") ? uavs : srvs).get(slot);
            if (expected == null) return;
            String register = (kind.equals("uav") ? "u" : "t") + slot;
            if (expected.dimension == null) throw new IllegalArgumentException("Original shader resource dimension was not exported: " + register);
            if (!view.scalarKind().equals(expected.scalarKind) || !view.dimension().equals(expected.dimension))
                throw new IllegalArgumentException((kind.equals("uav") ? "Original shader UAV type differs: " : "Original shader resource type differs: ") + register);
        }
    }

    /** One submission owns stable scalar/resource inputs. A part supplies only
     * its changed frame buffers; material expressions and resource resolution
     * execute once per stage in this submission, never once per mesh part. */
    static final class Instances {
        private final PreparedStage stage;
        private final String materialRegister;
        private final Map<String,float[]> firstFrame;
        private final BoundStage first;
        Instances(PreparedStage stage,Map<String,float[]> scalars,Map<String,float[]> buffers,
                  Map<String,Object> resources,NativeSolarSourceTfx.OriginalMath math,OriginalMaterialCBuffer actual){
            this.stage=stage;materialRegister=actual.originalStoragePresent()?"C_cb"+actual.originalBindSlot():null;
            firstFrame=NativeRenderBindings.snapshot(buffers);first=bindActual(stage,scalars,buffers,resources,math,actual);
        }
        BoundStage bind(Map<String,float[]> frame){
            Map<String,float[]> changed=null;
            for(var entry:stage.buffers.entrySet()){
                String key=entry.getKey();if(key.equals(materialRegister))continue;
                float[] rows=frame.get(key);
                if(rows==firstFrame.get(key))continue;
                if(rows==null||rows.length<entry.getValue())throw new IllegalArgumentException("Missing original stage constant buffer: "+key);
                if(changed==null)changed=new LinkedHashMap<>(first.buffers);
                changed.put(key,Arrays.copyOf(rows,entry.getValue()));
            }
            return changed==null?first:new BoundStage(changed,first.resourceOrder);
        }
    }

    private NativeSolarOwnedMaterialBindings() {}
    private static int register(String register) { return Integer.parseInt(register.substring(1)); }
    private static Binding shared(String stage, int nativeStage, String kind, String register, String op) {
        return new Binding(kind, register(register), "frame:" + stage + ":" + register, null,
                new FrameRegister(op,stage,register));
    }
    static String materialTextureProviderKey(JsonObject texture) {
        return "material_texture:" + texture.get("tag").getAsString() + ":" + texture.get("srgb").getAsBoolean();
    }
    static PreparedStage prepare(String stage, JsonObject material, JsonObject tfx, JsonObject abi) {
        return new PreparedStage(stage, material, tfx, abi,false);
    }

    // The catalog has already isolated and interned these two trees. Accessors
    // still make independent copies for all callers outside the prepared data.
    static PreparedStage prepareCatalogStage(String stage,JsonObject material,JsonObject tfx,JsonObject abi){
        return new PreparedStage(stage,material,tfx,abi,true);
    }

    /** Raw-source overloads are retained for standalone source tools. Runtime
     * callers use the prepared descriptor owned by SourceAssets.Stage. */
    static BoundStage bind(String stage, JsonObject material, JsonObject tfx, JsonObject abi,
                           Map<String, float[]> scalars, Map<String, float[]> buffers, Map<String, Object> resources,
                           NativeSolarSourceTfx.OriginalMath math) {
        return bind(prepare(stage, material, tfx, abi), scalars, buffers, resources, math);
    }
    static BoundStage bindActual(String stage, JsonObject material, JsonObject tfx, JsonObject abi,
                                 Map<String, float[]> scalars, Map<String, float[]> buffers, Map<String, Object> resources,
                                 NativeSolarSourceTfx.OriginalMath math, OriginalMaterialCBuffer actualBuffer) {
        return bindActual(prepare(stage, material, tfx, abi), scalars, buffers, resources, math, actualBuffer);
    }
    static BoundStage bind(PreparedStage stage, Map<String, float[]> scalars, Map<String, float[]> buffers,
                           Map<String, Object> resources, NativeSolarSourceTfx.OriginalMath math) {
        return bindActual(stage, scalars, buffers, resources, math, stage.standardBuffer!=null?stage.standardBuffer:new OriginalMaterialCBuffer(true,stage.materialBufferSlot));
    }
    static BoundStage bindActual(PreparedStage stage, Map<String, float[]> scalars, Map<String, float[]> frameBuffers,
                                 Map<String, Object> resources, NativeSolarSourceTfx.OriginalMath math, OriginalMaterialCBuffer actualBuffer) {
        return bindRasterInputs(stage,scalars,frameBuffers,resources,math,actualBuffer,null);
    }

    /** Only the synchronous render thread draw can lend these arrays. Queued
     * dispatches, retained bindings and standalone callers always own a copy. */
    static final class RasterRows {
        private final Map<Integer,float[]> rows=new java.util.HashMap<>();
        float[] acquire(int length){return rows.computeIfAbsent(length,n->new float[n]);}
    }

    static BoundStage bindRasterInputs(PreparedStage stage,Map<String,float[]> scalars,Map<String,float[]> frameBuffers,
                                       Map<String,Object> resources,NativeSolarSourceTfx.OriginalMath math,
                                       OriginalMaterialCBuffer actualBuffer,RasterRows scratch) {
        if (stage == null || scalars == null || frameBuffers == null || resources == null || actualBuffer == null)
            throw new IllegalArgumentException("Missing original material assembly input");
        if (!actualBuffer.originalStoragePresent() && stage.tfx.hasOutputs())
            throw new IllegalArgumentException("Original output-storage absence must match the actual TFX destination producer");
        boolean standard=actualBuffer.originalBindSlot()==stage.materialBufferSlot;
        String materialRegister=standard?stage.materialRegister:"C_cb"+actualBuffer.originalBindSlot();
        float[] materialRows=null;
        if(actualBuffer.originalStoragePresent()){
            if(standard&&stage.constantRows!=null)materialRows=stage.constantRows;
            else{
                int length=stage.buffers.getOrDefault(materialRegister,0);
                materialRows=scratch==null?NativeSolarSourceTfx.bindPrefix(stage.tfx,scalars,math,length):
                        NativeSolarSourceTfx.bindInto(stage.tfx,scalars,math,scratch.acquire(length));
            }
        }
        var fixed=standard&&actualBuffer.originalStoragePresent()?stage.constantBuffers:null;
        Map<String,float[]> buffers=fixed!=null?fixed:new LinkedHashMap<>(stage.buffers.size()*2);
        if(fixed==null)for (var entry : stage.buffers.entrySet()) {
            float[] rows = actualBuffer.originalStoragePresent() && entry.getKey().equals(materialRegister) ? materialRows : frameBuffers.get(entry.getKey());
            if (rows == null || rows.length < entry.getValue())
                throw new IllegalArgumentException("Missing original stage constant buffer: " + entry.getKey());
            // An immediate draw finishes its uploads before the next bind.
            // Queued commands own a detached ABI prefix even on an exact fit.
            boolean exactDraw=scratch!=null && rows.length==entry.getValue();
            buffers.put(entry.getKey(),rows==materialRows||exactDraw?rows:Arrays.copyOf(rows,entry.getValue()));
        }
        List<ResourceBinding> complete = new ArrayList<>(stage.sharedResources.size() + stage.sharedSamplers.size() + stage.bindings.size() + stage.textures.size());
        for (Binding binding : stage.sharedResources) {
            Object value = resources.get(binding.providerKey); if (value == null) continue;
            if (!(value instanceof SourceResourceView view)) throw new IllegalArgumentException("Typed shared frame view required: t" + binding.slot);
            stage.requireType(binding.kind, binding.slot, view);
            complete.add(new ResourceBinding(binding.kind, stage.nativeStage, binding.slot, view, binding.expression));
        }
        for (Binding binding : stage.sharedSamplers) {
            Object value = resources.get(binding.providerKey); if (value == null) continue;
            SamplerDescriptor descriptor;
            if (value instanceof SamplerDescriptor prepared) descriptor = prepared;
            else if (value instanceof JsonObject source) descriptor = SamplerDescriptor.prepare(source);
            else throw new IllegalArgumentException("Source shared sampler descriptor required");
            complete.add(new ResourceBinding(binding.kind, stage.nativeStage, binding.slot, descriptor, binding.expression));
        }
        for (int i=0;i<stage.bindings.size();i++) {
            if(stage.fixedBindings[i]!=null){complete.add(stage.fixedBindings[i]);continue;}
            Binding binding=stage.bindings.get(i);
            Object value=resources.get(binding.providerKey);
            if (value == null) throw new IllegalArgumentException("Missing original resource provider: " + binding.providerKey);
            if (!(value instanceof SourceResourceView view))
                throw new IllegalArgumentException("Original resource view needs explicit type and dimension: " + binding.providerKey);
            stage.requireType(binding.kind, binding.slot, view);
            complete.add(new ResourceBinding(binding.kind, stage.nativeStage, binding.slot, value, binding.expression));
        }
        for (StaticTexture binding : stage.textures) {
            MaterialTexture texture = binding.texture; String key = binding.key!=null?binding.key:texture.providerKey(); Object value = resources.get(key);
            if (!(value instanceof SourceResourceView view))
                throw new IllegalArgumentException("Missing original material texture view: " + key);
            stage.requireType("texture", texture.slot, view);
            complete.add(new ResourceBinding("texture", stage.nativeStage, texture.slot, view, binding.expression));
        }
        return new BoundStage(buffers,complete);
    }
}
