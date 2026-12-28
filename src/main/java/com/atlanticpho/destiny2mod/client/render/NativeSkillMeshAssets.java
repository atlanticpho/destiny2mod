package com.atlanticpho.destiny2mod.client.render;


import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.atlanticpho.destiny2mod.resource.manager.GeometryReader;
import java.io.IOException;
import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.ability.NativeTitanDashAnimations;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import com.atlanticpho.destiny2mod.ability.ArcSuperSelection;
import com.atlanticpho.destiny2mod.ability.NativeSuperAnimations;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import net.minecraft.client.Minecraft;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Original rigid poly_mesh surfaces and admitted, source-owned skill sockets.
 * Original geometry and locator data stay pinned. Explicit target-palm
 * adaptations load separately; no fallback to the current gun pose. */
public final class NativeSkillMeshAssets extends com.atlanticpho.destiny2mod.client.BulkAssetReloadListener<NativeSkillMeshAssets.Loaded> {
    public enum View { TP, FP }
    public enum Hand { RIGHT, LEFT }
    public record Batch(float[] vertices,Integer sourcePartFlags,FixedMesh geometry) {
        public Batch(float[] vertices,Integer sourcePartFlags){
            this(vertices,sourcePartFlags,FixedMesh.triangles(vertices));
        }
    }
    public record Mesh(List<Batch> batches,String sourceModelTag) {
        public Mesh(List<Batch> batches){this(batches,null);}
    }
    public record Pose(Vector3f position,Quaternionf rotation) {}
    /** Geometric MC shield mount; no native grip or shared contact is inferred. */
    public record ShieldMount(Vector3f center,Quaternionf rotation,float minSupportX,float clearance) {}
    private record Key(float tick,Pose pose) {}
    public static final class Curve {
        private final List<Key> keys;
        private final float end;
        private Curve(List<Key> keys,float end){this.keys=keys;this.end=end;}
        public float end(){return end;}
        public Pose sample(float time) {
            Key a=keys.getFirst(),b=keys.getLast();
            if(time<=a.tick())b=a;
            else for(int i=1;i<keys.size();i++)if(time<=keys.get(i).tick()){a=keys.get(i-1);b=keys.get(i);break;}
            float f=a==b?0:Math.clamp((time-a.tick())/(b.tick()-a.tick()),0,1);
            return new Pose(new Vector3f(a.pose().position()).lerp(b.pose().position(),f),
                new Quaternionf(a.pose().rotation()).slerp(b.pose().rotation(),f));
        }
    }
    public record Binding(String bodyClip,long inventoryHash,View view,int action,Hand hand,Mesh mesh,
        ResourceLocation texture,ResourceLocation emission,Matrix4f meshToLocator,Curve curve,
        float start,float end,boolean hideHeld,Vector3f gripInLocator,ShieldMount shieldMount,float[] shieldVertices,Matrix4f locatorToMesh) {}
    /** Same-skill original surface only. No hand/socket transform or native
     * projectile dispatch is inherited by the world-space MC adaptation. */
    public record WorldMesh(Mesh mesh,ResourceLocation texture,ResourceLocation emission,Vector3f modelOrigin,Vector3f modelForward,boolean primaryProjectileOnly,boolean flightOnly) {
        public WorldMesh(Mesh mesh,ResourceLocation texture,ResourceLocation emission,Vector3f modelOrigin,Vector3f modelForward,boolean primaryProjectileOnly){
            this(mesh,texture,emission,modelOrigin,modelForward,primaryProjectileOnly,false);
        }
        public WorldMesh(Mesh mesh,ResourceLocation texture,ResourceLocation emission,Vector3f modelOrigin,Vector3f modelForward){
            this(mesh,texture,emission,modelOrigin,modelForward,false);
        }
    }
    /** Static source-bind frame on an explicitly MC-owned continuous-super lifetime.
     * This record has no animation curve and cannot accidentally loop a native cast. */
    public record RestBinding(int superSelection,Set<Integer> actions,Hand hand,Mesh mesh,
        ResourceLocation texture,ResourceLocation emission,Matrix4f meshToLocator,Pose socket,
        boolean hideHeld,Binding sourceBinding) {}
    public record Loaded(Binding crackshot,List<Binding> bindings,List<RestBinding> restBindings,Map<Long,WorldMesh> worldComponents,Map<Long,WorldMesh> childComponents,Map<ResourceLocation,NativeImage> rigidTextures,Map<ResourceLocation,ResourceLocation> grenadeNormals,NativeVoidShieldMaterial.Maps shieldMaps,Map<ResourceLocation,PreparedTextureImages.Batch> colors) {}
    public static final NativeSkillMeshAssets INSTANCE=new NativeSkillMeshAssets();
    private static Binding crackshot;
    static Binding crackshot(){return crackshot;}
    private static volatile List<Binding> bindings=List.of();
    private static volatile List<RestBinding> restBindings=List.of();
    private static volatile Map<Long,WorldMesh> worldComponents=Map.of();
    private static volatile Map<Long,WorldMesh> childComponents=Map.of();
    public static List<Binding> bindings(){return bindings;}
    public static List<RestBinding> restBindings(){return restBindings;}
    // Explicit MC transport roles. A unique held prop is not automatically a
    // projectile: the Blade Barrage surface is an entire knife fan, and roaming
    // staff/sword/bow props must not be launched as individual damage transports.
    private static final Set<Long> WORLD_PROJECTILE_SKILLS=Set.of(4016776972L,4016776975L,4220332374L,852252789L,3769507632L,4260353955L);
    public static Optional<WorldMesh> worldMesh(long inventoryHash) {
        return Optional.ofNullable(worldComponents.get(inventoryHash));
    }
    static Optional<WorldMesh> worldMesh(long inventoryHash,boolean derived){
        if(!derived)return worldMesh(inventoryHash);
        var child=childComponents.get(inventoryHash);
        return child==null?worldMesh(inventoryHash).filter(mesh->!mesh.primaryProjectileOnly()):Optional.of(child);
    }
    private NativeSkillMeshAssets(){}

    private static float number(JsonElement value) {
        return value.getAsFloat();
    }
    private static float[] vector(JsonArray source,int size) {
        if(source==null||source.size()!=size)throw new IllegalArgumentException("Invalid mesh vector");
        float[] result=new float[size];for(int i=0;i<size;i++)result[i]=number(source.get(i));return result;
    }
    private static Vector3f vector3(JsonObject row,String key) {
        if(!row.has(key))return new Vector3f();var v=vector(row.getAsJsonArray(key),3);return new Vector3f(v[0],v[1],v[2]);
    }
    // Scope shared bindings to the effective resource stack for this reload.
    private static final class Inputs {
        private final ResourceManager resources;
        private final Map<ResourceLocation,Mesh> models=new HashMap<>();
        private final Map<ResourceLocation,JsonObject> proofs=new HashMap<>();
        Inputs(ResourceManager resources){this.resources=resources;}

        Mesh geometry(ResourceLocation id)throws IOException{
            var result=models.get(id);
            if(result!=null)return result;
            var resource=resources.getResourceOrThrow(id);
            var decoder="mod/destiny2mod".equals(resource.sourcePackId())?BUNDLED:PACK;
            result=decoder.read(resource,id.toString());
            models.put(id,result);
            return result;
        }

        private JsonObject proof(ResourceLocation id)throws IOException{
            var result=proofs.get(id);
            if(result!=null)return result;
            result=json(resources,id);
            proofs.put(id,result);
            return result;
        }

    }
    private static JsonObject json(ResourceManager manager,ResourceLocation id) throws IOException {
        try(var reader=manager.openAsReader(id)){return JsonParser.parseReader(reader).getAsJsonObject();}
    }
    private static ResourceLocation resource(JsonObject row,String key) {
        var id=ResourceLocation.parse(row.get(key).getAsString());
        if(!id.getNamespace().equals("destiny2mod"))throw new IllegalArgumentException("Unowned skill mesh resource");return id;
    }
    /** Convert source geometry/locator lengths only, never MC body or palm positions. */
    static Vector3f sourceMetric(Vector3f value){return value.mul(NativeSkillSourceSpaceCompatibility.sourceLength(1f));}
    private static Matrix4f sourceMetricTranslation(Matrix4f value){
        return value.m30(NativeSkillSourceSpaceCompatibility.sourceLength(value.m30())).m31(NativeSkillSourceSpaceCompatibility.sourceLength(value.m31())).m32(NativeSkillSourceSpaceCompatibility.sourceLength(value.m32()));
    }
    private static Curve curve(JsonObject root) {
        // Historical source sockets stored native lengths with a 1:1 block label.
        // The Hand-driven FP adapter instead stores the actual MC palm offset;
        // anatomy only rotates that offset and must not rescale the MC hand.
        boolean mcPalmPosition=!NativeSkillSourceSpaceCompatibility.sourceSocketLengths(root);
        float end=number(root.get("source_end_ticks"));
        var keys=new ArrayList<Key>(root.getAsJsonArray("frames").size());
        for(var value:root.getAsJsonArray("frames")) {
            var v=vector(value.getAsJsonArray(),8);var q=new Quaternionf(v[4],v[5],v[6],v[7]);
            keys.add(new Key(v[0],new Pose(mcPalmPosition?new Vector3f(v[1],v[2],v[3]):sourceMetric(new Vector3f(v[1],v[2],v[3])),q.normalize())));
        }
        return new Curve(keys,end);
    }
    private static final class Bone {
        String name,parent;
        final Vector3f pivot=new Vector3f();
        float rx,ry,rz;
        Integer flags;
        Poly poly;
        Matrix4f transform;
        boolean visiting;

        Matrix4f transform(Map<String,Bone> bones){
            if(transform!=null)return transform;
            if(visiting)throw new IllegalArgumentException("Cyclic mesh bones");
            visiting=true;
            if(parent!=null){
                var owner=bones.get(parent);
                var pp=owner.pivot;
                transform=new Matrix4f(owner.transform(bones)).translate((pivot.x-pp.x)/16,(pp.y-pivot.y)/16,(pivot.z-pp.z)/16);
            }else{
                // BedrockModel's root is (x,24-y,z); cancel that host-only 24px origin.
                transform=new Matrix4f().translation(pivot.x/16,-pivot.y/16,pivot.z/16);
            }
            visiting=false;
            float rad=(float)(Math.PI/180);
            return transform.rotateZYX(rz*rad,ry*rad,rx*rad);
        }
    }
    private static final com.atlanticpho.destiny2mod.client.PreparedJson<Mesh> BUNDLED=
            new com.atlanticpho.destiny2mod.client.PreparedJson<>(reader->mesh(new GeometryReader(reader)));
    private static final com.atlanticpho.destiny2mod.client.PreparedJson<Mesh> PACK=
            new com.atlanticpho.destiny2mod.client.PreparedJson<>(reader->mesh(new JsonReader(reader)));

    // Store only scalar bits until the face count and parent transforms are known.
    // A page is never resized or copied, even for large weapon meshes.
    private static final class Scalars {
        private final List<int[]> pages=new ArrayList<>();
        private int size;
        void put(int bits){
            if((size&4095)==0)pages.add(new int[4096]);
            pages.getLast()[size++&4095]=bits;
        }
        int get(int i){
            Objects.checkIndex(i,size);
            return pages.get(i>>>12)[i&4095];
        }
        float value(int i){return Float.intBitsToFloat(get(i));}
        void vectors(JsonReader input,int width)throws IOException{
            input.beginArray();
            while(input.hasNext()){
                input.beginArray();
                for(int i=0;i<width;i++){
                    float v=scalar(input);
                    put(Float.floatToRawIntBits(v));
                }
                input.endArray();
            }
            input.endArray();
        }
        void faces(JsonReader input)throws IOException{
            int[] corners=new int[12];
            input.beginArray();
            while(input.hasNext()){
                input.beginArray();
                int count=0;
                while(input.hasNext()){
                    if(count==12)throw new IllegalArgumentException("Invalid native mesh face");
                    input.beginArray();
                    for(int i=0;i<3;i++)corners[count++]=input.nextInt();
                    input.endArray();
                }
                input.endArray();
                if(count<9)throw new IllegalArgumentException("Invalid native mesh face");
                for(int i=0;i<9;i++)put(corners[i]);
                if(count==12){
                    for(int i=0;i<3;i++)put(corners[i]);
                    for(int i=6;i<12;i++)put(corners[i]);
                }
            }
            input.endArray();
        }
    }
    private static float scalar(JsonReader input)throws IOException{
        float value=input instanceof GeometryReader g?g.nextFloat(false):Float.parseFloat(input.nextString());
        return value;
    }
    private static final class Poly {
        final Scalars positions=new Scalars(),normals=new Scalars(),uvs=new Scalars(),indices=new Scalars();
        boolean normalized;

        Poly(JsonReader input)throws IOException{
            input.beginObject();
            while(input.hasNext())switch(input.nextName()){
                case "positions" -> positions.vectors(input,3);
                case "normals" -> normals.vectors(input,3);
                case "uvs" -> uvs.vectors(input,2);
                case "polys" -> indices.faces(input);
                case "normalized_uvs" -> normalized=input.nextBoolean();
                default -> input.skipValue();
            }
            input.endObject();
        }
    }
    private static Bone readBone(JsonReader input)throws IOException{
        var bone=new Bone();
        input.beginObject();
        while(input.hasNext())switch(input.nextName()){
            case "name" -> bone.name=input.nextString();
            case "parent" -> bone.parent=input.nextString();
            case "source_part_flags" -> bone.flags=input.nextInt();
            case "pivot" -> {
                input.beginArray();
                bone.pivot.set(scalar(input),scalar(input),scalar(input));
                input.endArray();
            }
            case "rotation" -> {
                input.beginArray();
                bone.rx=scalar(input);bone.ry=scalar(input);bone.rz=scalar(input);
                input.endArray();
            }
            case "poly_mesh" -> bone.poly=new Poly(input);
            default -> input.skipValue();
        }
        input.endObject();
        return bone;
    }
    private static Mesh mesh(JsonReader input)throws IOException{
        var bones=new LinkedHashMap<String,Bone>();
        float width=0,height=0;
        boolean golden=false;
        input.beginObject();
        while(input.hasNext())switch(input.nextName()){
            case "policy" -> golden=input.nextString().equals("ORIGINAL_GOLDEN_GPU_SKIN_NO_RIGID_VERTICES");
            case "minecraft:geometry" -> {
                input.beginArray();
                input.beginObject();
                while(input.hasNext())switch(input.nextName()){
                    case "description" -> {
                        input.beginObject();
                        while(input.hasNext())switch(input.nextName()){
                            case "texture_width" -> width=scalar(input);
                            case "texture_height" -> height=scalar(input);
                            default -> input.skipValue();
                        }
                        input.endObject();
                    }
                    case "bones" -> {
                        input.beginArray();
                        while(input.hasNext()){
                            var bone=readBone(input);
                            bones.put(bone.name,bone);
                        }
                        input.endArray();
                    }
                    default -> input.skipValue();
                }
                input.endObject();
                input.endArray();
            }
            default -> input.skipValue();
        }
        input.endObject();
        if(golden)return new Mesh(List.of(),"80C3342C");
        var batches=new ArrayList<Batch>();
        var pos=new Vector3f();
        var normal=new Vector3f();
        var normals=new Matrix3f();
        for(var row:bones.values()){
            var poly=row.poly;
            if(poly==null||poly.indices.size==0)continue;
            var transform=row.transform(bones);
            normals.set(transform).invert().transpose();
            var pivot=row.pivot;
            boolean normalized=poly.normalized;
            var packed=new float[Math.multiplyExact(poly.indices.size/3,8)];
            for(int i=0,out=0;i<poly.indices.size;i+=3){
                int p=Math.multiplyExact(poly.indices.get(i),3),n=Math.multiplyExact(poly.indices.get(i+1),3);
                int uv=Math.multiplyExact(poly.indices.get(i+2),2);
                pos.set((poly.positions.value(p)-pivot.x)/16,(pivot.y-poly.positions.value(p+1))/16,
                        (poly.positions.value(p+2)-pivot.z)/16);
                sourceMetric(transform.transformPosition(pos));
                normals.transform(normal.set(poly.normals.value(n),-poly.normals.value(n+1),poly.normals.value(n+2)));
                normal.normalize();
                float u=poly.uvs.value(uv),v=poly.uvs.value(uv+1);
                packed[out++]=pos.x;packed[out++]=pos.y;packed[out++]=pos.z;
                packed[out++]=normalized?u:u/width;packed[out++]=normalized?v:v/height;
                packed[out++]=normal.x;packed[out++]=normal.y;packed[out++]=normal.z;
            }
            batches.add(new Batch(packed,row.flags));
            row.poly=null;
        }
        return new Mesh(List.copyOf(batches));
    }
    // Verified disk geometry has no decoded bash locator. It uses the same MC
    // forearm convention as other shield mounts, measured on this actual mesh.
    private static Binding bash(ResourceManager manager,Inputs inputs,JsonObject row) throws Exception {
        var entry=NativeTitanDashAnimations.action(NativeTitanDashAnimations.SHIELD_BASH);
        var model=resource(row,"mesh");var texture=resource(row,"texture");
        var geometry=inputs.geometry(model);
        var min=new Vector3f(Float.POSITIVE_INFINITY);var max=new Vector3f(Float.NEGATIVE_INFINITY);
        var point=new Vector3f();
        for(var batch:geometry.batches()){
            var v=batch.vertices();
            for(int i=0;i<v.length;i+=8){
                point.set(v[i],v[i+1],v[i+2]);min.min(point);max.max(point);
            }
        }
        var center=new Vector3f(min).lerp(max,.5f);
        var mount=new ShieldMount(center,new Quaternionf().rotationY(-(float)Math.PI/2),center.z-max.z,1f/64);
        return new Binding(entry.clip(),entry.inventoryHash(),View.TP,entry.action(),Hand.LEFT,geometry,texture,null,
            new Matrix4f(),null,0,entry.duration(),true,null,mount,null,null);
    }
    @Override protected Loaded prepare(ResourceManager manager,ProfilerFiller profiler) {
        var inputs=new Inputs(manager);
        var combined=loadBindings(manager,inputs);
        var projectiles=loadWorldComponents(manager,inputs);
        var children=new HashMap<Long,WorldMesh>();
        var surfaces=new HashSet<ResourceLocation>();
        var grenadeNormals=new HashMap<ResourceLocation,ResourceLocation>();
        try {
            var catalogue=json(manager,ResourceLocation.parse("destiny2mod:guardian_grenade_projectiles.json"));
            for(var item:catalogue.getAsJsonArray("bindings")){
                var row=item.getAsJsonObject();
                var id=resource(row,"mesh");
                var texture=resource(row,"texture");
                var proof=row.getAsJsonObject("void_reference");
                if(proof!=null){
                    var normal=resource(row,"normal");
                    grenadeNormals.put(texture,normal);
                    surfaces.add(normal);
                }
                var geometry=inputs.geometry(id);
                surfaces.add(texture);
                var projectile=new WorldMesh(geometry,texture,null,new Vector3f(),new Vector3f(0,0,-1),true,proof!=null);
                var role=row.has("derived")&&row.get("derived").getAsBoolean()?children:projectiles;
                role.putIfAbsent(row.get("inventory_hash").getAsLong(),projectile);
            }
        } catch(Exception error){throw new IllegalStateException("Loading grenade projectile meshes",error);}
        // 314D4 slots 0/1 hold the same two model components as 393FC/392BD.
        // Reuse the prepared hand geometry in release order without its wrist socket.
        for(var b:combined)if(b.inventoryHash()==2625980631L&&b.view()==View.TP){
            var destination=b.hand()==Hand.RIGHT?projectiles:children;
            destination.put(b.inventoryHash(),new WorldMesh(b.mesh(),b.texture(),b.emission(),
                    new Vector3f(),projectileForward(b.inventoryHash())));
        }
        for(long inventory:WORLD_PROJECTILE_SKILLS){
            if(projectiles.containsKey(inventory))continue;
            Binding surface=null;
            for(var binding:combined){
                if(binding.view()!=View.TP||binding.inventoryHash()!=inventory)continue;
                if(surface==null)surface=binding;
                else if(!Objects.equals(surface.mesh(),binding.mesh())||!Objects.equals(surface.texture(),binding.texture())
                        ||!Objects.equals(surface.emission(),binding.emission())){surface=null;break;}
            }
            if(surface==null)continue;
            var origin=inventory==com.atlanticpho.destiny2mod.ability.NativeHunterSuperAuthority.GATHERING_STORM
                    ?gatheringStormTip(surface.mesh()):new Vector3f();
            projectiles.put(inventory,new WorldMesh(surface.mesh(),surface.texture(),surface.emission(),origin,projectileForward(inventory)));
        }
        var rest=loadRestBindings(manager,inputs,combined);
        
        var rigid=new HashMap<ResourceLocation,NativeImage>();
        NativeVoidShieldMaterial.Maps shield;
        try{
            var row=json(manager,ResourceLocation.parse("destiny2mod:native_skills/void_mesh/bash.json"));
            var binding=bash(manager,inputs,row);
            for(var key:List.of("texture","control","normal")){
                var id=resource(row,key);
                try(var stream=manager.open(id)){rigid.put(id,NativeImage.read(stream));}
            }
            var triangles=new java.util.IdentityHashMap<Mesh,float[]>();
            shield=new NativeVoidShieldMaterial.Maps(binding.texture(),resource(row,"control"),resource(row,"normal"));
            // The held Sentinel model 80C333CC and bash 80C3813B both use
            // 80C333C7. Keep the Sentinel socket and geometry; select the same
            // albedo/control/normal inputs instead of the baked preview PNG.
            combined.replaceAll(b->b.inventoryHash()!=4260353952L?b:
                    new Binding(b.bodyClip(),b.inventoryHash(),b.view(),b.action(),b.hand(),b.mesh(),
                        binding.texture(),null,b.meshToLocator(),b.curve(),b.start(),b.end(),
                        b.hideHeld(),b.gripInLocator(),b.shieldMount(),
                    b.view()==View.TP?triangles.computeIfAbsent(b.mesh(),NativeVoidShieldMaterial::prepare):null,b.locatorToMesh()));
            combined.add(binding);
        }catch(Exception error){
            rigid.values().forEach(NativeImage::close);
            throw new IllegalStateException("Preparing Shield Bash mesh and surfaces",error);
        }
        // A single uploaded surface per catalogue texture, including geometry
        // shared by different elemental entities. No texture work at launch.
        try{
            for(var id:surfaces){
                if(!rigid.containsKey(id))try(var input=manager.open(id)){rigid.put(id,NativeImage.read(input));}
            }
        }catch(Exception error){
            rigid.values().forEach(NativeImage::close);
            throw new IllegalStateException("Preparing grenade surfaces",error);
        }
        // Both C609D6F0 rows attach 80C33464. Share its existing model-to-locator
        // transform only. Each directional body supplies its own wrist motion.
        var colors=new java.util.concurrent.ConcurrentHashMap<ResourceLocation,PreparedTextureImages.Batch>();
        try{
        Binding common=null;
        for(var binding:combined){
            if(binding.view()!=View.TP||binding.hand()!=Hand.RIGHT||!"80C3342C".equals(binding.mesh().sourceModelTag()))continue;

            common=binding;
        }
        // Only the ordinary mesh color inputs. Native effect data, shield
        // channels and grenade uniforms keep their authored representation.
        var candidates=new LinkedHashSet<ResourceLocation>();
        for(var b:combined)includeSurface(candidates,b.mesh(),b.texture(),b.emission());
        for(var b:projectiles.values())includeSurface(candidates,b.mesh(),b.texture(),b.emission());
        for(var b:rest)includeSurface(candidates,b.mesh(),b.texture(),b.emission());

        for(var id:candidates){
                if(!rigid.containsKey(id)&&id.getPath().startsWith("textures/skill_meshes/"))
                    colors.put(id,PreparedTextureImages.preparePending(manager,pendingColors.get(id),id));
            }
            PreparedTextureImages.stageResets(manager,colors);
        return new Loaded(common,List.copyOf(combined),rest,Map.copyOf(projectiles),Map.copyOf(children),Map.copyOf(rigid),Map.copyOf(grenadeNormals),shield,colors);
        }catch(RuntimeException|Error error){
            colors.values().forEach(PreparedTextureImages.Batch::close);
            rigid.values().forEach(NativeImage::close);
            throw error;
        }
    }
    private static Vector3f projectileForward(long inventory){
        return inventory==4016776975L||inventory==4016776972L||inventory==com.atlanticpho.destiny2mod.ability.NativeHunterSuperAuthority.GATHERING_STORM
            ?new Vector3f(0,-1,0):new Vector3f(0,0,-1);
    }
    /** The original model points down its MC -Y axis. Use the actual leading
     * tip for the MC collision frame so only that tip reaches the contact. */
    private static Vector3f gatheringStormTip(Mesh mesh){
        var tip=new Vector3f(0,Float.POSITIVE_INFINITY,0);
        for(var batch:mesh.batches()){
            if(!NativePartVisibility.visible(batch.sourcePartFlags(),false,false))continue;
            var vertices=batch.vertices();
            for(int i=0;i<vertices.length;i+=8)if(vertices[i+1]<tip.y)tip.set(vertices[i],vertices[i+1],vertices[i+2]);
        }
        if(!tip.isFinite())throw new IllegalArgumentException("Missing Gathering Storm contact geometry");
        return tip;
    }

    private static ArrayList<Binding> loadBindings(ResourceManager manager,Inputs inputs) {
        var contract=manager.getResource(ResourceLocation.parse("destiny2mod:guardian_skill_meshes.json"));var result=new ArrayList<Binding>();
        if(contract.isEmpty())return result;
        try(var reader=new JsonReader(contract.get().openAsReader())) {
            var palmAdapters=NativeSkillGripAdapters.load(manager);
            var shieldMounts=NativeSkillGripAdapters.loadShields(manager);
            reader.beginObject();
            while(reader.hasNext()){
                if(!reader.nextName().equals("bindings")){reader.skipValue();continue;}
                reader.beginArray();
                while(reader.hasNext()){
                    String body=null,viewName=null,handName=null,model=null,colour=null,glow=null,socket=null;
                    long inventory=0;
                    int action=0;
                    boolean hide=false,confirmed=false,golden=false;
                    float start=0,end=Float.NaN;
                    Matrix4f transform=null;
                    reader.beginObject();
                    while(reader.hasNext())switch(reader.nextName()){
                        case "body_clip" -> body=reader.nextString();
                        case "inventory_hash" -> inventory=reader.nextLong();
                        case "view" -> viewName=reader.nextString();
                        case "action" -> action=reader.nextInt();
                        case "hand" -> handName=reader.nextString();
                        case "mesh" -> model=reader.nextString();
                        case "texture" -> colour=reader.nextString();
                        case "emission" -> glow=reader.nextString();
                        case "socket_curve" -> socket=reader.nextString();
                        case "visible_start_ticks" -> start=(float)reader.nextDouble();
                        case "visible_end_ticks" -> end=(float)reader.nextDouble();
                        case "hide_held" -> hide=reader.nextBoolean();
                        case "source_binding_confirmed" -> confirmed=reader.nextBoolean();
                        case "golden_owned_registry" -> {golden=true;reader.skipValue();}
                        case "mesh_to_locator" -> {
                            reader.beginArray();
                            transform=new Matrix4f().set(
                                    (float)reader.nextDouble(),(float)reader.nextDouble(),(float)reader.nextDouble(),(float)reader.nextDouble(),
                                    (float)reader.nextDouble(),(float)reader.nextDouble(),(float)reader.nextDouble(),(float)reader.nextDouble(),
                                    (float)reader.nextDouble(),(float)reader.nextDouble(),(float)reader.nextDouble(),(float)reader.nextDouble(),
                                    (float)reader.nextDouble(),(float)reader.nextDouble(),(float)reader.nextDouble(),(float)reader.nextDouble());
                            reader.endArray();
                        }
                        default -> reader.skipValue();
                    }
                    reader.endObject();
                    if(!confirmed)continue;
                    try {
                        var view=View.valueOf(viewName.toUpperCase(Locale.ROOT));
                        var hand=Hand.valueOf(handName.toUpperCase(Locale.ROOT));
                        var geometry=inputs.geometry(ResourceLocation.parse(model));
                        var texture=golden?null:ResourceLocation.parse(colour);
                        var emission=glow==null?null:ResourceLocation.parse(glow);
                        var curve=curve(inputs.proof(ResourceLocation.parse(socket)));
                        var matrix=sourceMetricTranslation(transform);
                        var key=NativeSkillGripAdapters.key(viewName,body,inventory,handName);
                        result.add(new Binding(body,inventory,view,action,hand,geometry,texture,emission,matrix,
                                curve,start,Float.isNaN(end)?curve.end():end,hide,
                                NativeSkillGripAdapters.resolve(palmAdapters.get(key),matrix),
                                NativeSkillGripAdapters.resolveShield(shieldMounts.get(key)),null,
                                NativeHunterDefaultHeldFactory.supports(inventory)&&hand==Hand.RIGHT?new Matrix4f(matrix).invert():null));
                    }catch(Exception error){Destiny2Mod.LOGGER.error("Could not load skill mesh {} for {}",model,body,error);}
                }
                reader.endArray();
            }
            reader.endObject();
            return result;
        }catch(Exception error){Destiny2Mod.LOGGER.error("Could not load native skill mesh contract",error);result.clear();return result;}
    }
    private static List<RestBinding> loadRestBindings(ResourceManager manager,Inputs inputs,List<Binding> sourceBindings) {
        var contract=manager.getResource(ResourceLocation.parse("destiny2mod:guardian_skill_mesh_adapters.json"));
        if(contract.isEmpty())return List.of();var result=new ArrayList<RestBinding>();
        try(var reader=contract.get().openAsReader()) {
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            for(var value:root.getAsJsonArray("bindings"))try {
                var row=value.getAsJsonObject();
                int selection=row.get("super_selection").getAsInt();var actions=new HashSet<Integer>();
                for(var action:row.getAsJsonArray("MC_actions"))actions.add(action.getAsInt());
                var model=resource(row,"mesh");var texture=resource(row,"texture");var socket=resource(row,"static_socket");
                var geometry=inputs.geometry(model);
                ResourceLocation emission=row.has("emission")?resource(row,"emission"):null;
                var source=inputs.proof(socket);Hand hand=Hand.valueOf(row.get("hand").getAsString().toUpperCase(Locale.ROOT));
                var q=vector(source.getAsJsonArray("rotation_xyzw"),4);var rotation=new Quaternionf(q[0],q[1],q[2],q[3]);
                var m=vector(row.getAsJsonArray("mesh_to_locator"),16);var matrix=sourceMetricTranslation(new Matrix4f().set(m));
                if(!matrix.isFinite()||Math.abs(matrix.determinant())<1e-8||Math.abs(matrix.m03())>1e-6||Math.abs(matrix.m13())>1e-6||Math.abs(matrix.m23())>1e-6||Math.abs(matrix.m33()-1)>1e-6)
                    throw new IllegalArgumentException("Invalid original mesh grip frame");
                Binding sourceBinding=null;
                for(var binding:sourceBindings)if(binding.view()==View.TP&&binding.hand()==hand&&binding.mesh()==geometry){sourceBinding=binding;break;}
                result.add(new RestBinding(selection,Set.copyOf(actions),hand,geometry,texture,emission,matrix,
                    new Pose(sourceMetric(vector3(source,"position")),rotation.normalize()),row.has("hide_held")&&row.get("hide_held").getAsBoolean(),sourceBinding));
            }catch(Exception error){Destiny2Mod.LOGGER.error("Could not admit MC static skill mesh adapter {}",value,error);}
            return List.copyOf(result);
        }catch(Exception error){Destiny2Mod.LOGGER.error("Could not load MC static skill mesh adapters",error);return List.of();}
    }
    private static Map<Long,WorldMesh> loadWorldComponents(ResourceManager manager,Inputs inputs){
        var contract=manager.getResource(ResourceLocation.parse("destiny2mod:guardian_skill_world_meshes.json"));
        var result=new HashMap<Long,WorldMesh>();if(contract.isEmpty())return result;
        try(var reader=contract.get().openAsReader()){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            for(var value:root.getAsJsonArray("bindings"))try{
                var row=value.getAsJsonObject();long inventory=row.get("inventory_hash").getAsLong();
                var model=resource(row,"mesh");var texture=resource(row,"texture");
                ResourceLocation emission=row.has("emission")?resource(row,"emission"):null;
                var origin=vector(row.getAsJsonArray("MC_model_origin_blocks"),3);var forward=vector(row.getAsJsonArray("MC_model_forward"),3);
                var point=new Vector3f(origin[0],origin[1],origin[2]);var direction=new Vector3f(forward[0],forward[1],forward[2]);
                if(point.length()>16||Math.abs(direction.lengthSquared()-1)>.001f)throw new IllegalArgumentException("Invalid MC component frame");
                var geometry=inputs.geometry(model);
                result.put(inventory,new WorldMesh(geometry,texture,emission,sourceMetric(point),direction));
            }catch(Exception error){Destiny2Mod.LOGGER.error("Could not admit source-derived world mesh {}",value,error);}
            return result;
        }catch(Exception error){Destiny2Mod.LOGGER.error("Could not load source-derived world meshes",error);return new HashMap<>();}
    }
    private static final Map<Long,Set<ResourceLocation>> superSurfaces=new HashMap<>();
    private static final Map<Integer,Set<ResourceLocation>> restSurfaces=new HashMap<>();
    private static volatile Map<ResourceLocation,PreparedTextureImages.Batch> pendingColors=new java.util.concurrent.ConcurrentHashMap<>();
    private static GuardianClass preparedClass;
    private static GuardianElement preparedElement;
    private static int preparedSelection;

    private static <K> void indexSurface(Map<K,Set<ResourceLocation>> surfaces,K key,Mesh mesh,ResourceLocation colour,ResourceLocation emission) {
        if(mesh.sourceModelTag()!=null||colour==null)return;
        var textures=surfaces.computeIfAbsent(key,unused->new LinkedHashSet<>());
        textures.add(colour);
        if(emission!=null)textures.add(emission);
    }
    private static void includeSurface(Set<ResourceLocation> textures,Mesh mesh,ResourceLocation colour,ResourceLocation emission) {
        if(mesh.sourceModelTag()!=null||colour==null)return;
        textures.add(colour);
        if(emission!=null)textures.add(emission);
    }
    // A remote actor can use a different prop than the local selection. A
    // TextureManager registration can claim the prepared image only once.
    static PreparedTextureImages.Batch pendingColor(ResourceLocation id){
        return pendingColors.get(id);
    }
    public static void prepareTrackedProp(long inventory){
        var textures=superSurfaces.get(NativeSuperAnimations.heldPropFamily(inventory));
        if(textures!=null)installColors(textures,false);
    }
    /** Selection arrives before the paid action. */
    public static void prepareEquippedSuper() {
        var loadout=GuardianSkillClient.elementalLoadout;
        var choices=GuardianSkillClient.loadout;
        if(loadout==null||choices==null||choices.guardianClass()!=loadout.guardianClass().ordinal())return;
        var kind=loadout.guardianClass();var element=loadout.element();int selection=choices.superType();
        if(kind==preparedClass&&element==preparedElement&&selection==preparedSelection)return;
        preparedClass=kind;preparedElement=element;preparedSelection=selection;
        var entry=NativeSuperAnimations.selected(kind,element,selection);
        var textures=entry!=null ? superSurfaces.get(NativeSuperAnimations.heldPropFamily(entry.inventoryHash()))
                : element==GuardianElement.ARC ? restSurfaces.get(ArcSuperSelection.selected(kind,selection)) : null;
        if(textures!=null)installColors(textures,true);
    }
    private static void installColors(Set<ResourceLocation> textures,boolean local){
        var manager=Minecraft.getInstance().getTextureManager();
        for(var id:textures){
            var prepared=pendingColors.remove(id);
            if(prepared==null){
                if(local&&ModelBlocks.binding(id)==null)manager.preload(id,net.minecraft.Util.backgroundExecutor());
            }
            else try(prepared;var scope=prepared.bind()){manager.getTexture(id);}
        }
    }
    private static Set<ResourceLocation> rigidTextures=Set.of();
    @Override protected void apply(Loaded loaded,ResourceManager manager,ProfilerFiller profiler){
        crackshot=loaded.crackshot();bindings=loaded.bindings();restBindings=loaded.restBindings();worldComponents=loaded.worldComponents();childComponents=loaded.childComponents();
        var textureManager=Minecraft.getInstance().getTextureManager();
        for(var id:rigidTextures)if(!loaded.rigidTextures().containsKey(id))textureManager.release(id);
        var shield=loaded.shieldMaps();
        DynamicTexture control=null,normal=null;
        for(var entry:loaded.rigidTextures().entrySet()){
            var id=entry.getKey();
            var texture=new DynamicTexture(entry.getValue());
            textureManager.register(id,texture);
            if(id.equals(shield.control()))control=texture;
            if(id.equals(shield.normal()))normal=texture;
        }
        rigidTextures=loaded.rigidTextures().keySet();
        PreparedTextureImages.finishResets(manager,loaded.colors());
        pendingColors.values().forEach(PreparedTextureImages.Batch::close);
        pendingColors=loaded.colors();
        NativeVoidShieldMaterial.apply(shield,control,normal);
        NativeVoidGrenadeMaterial.apply(loaded.grenadeNormals(),textureManager);
        superSurfaces.clear();restSurfaces.clear();
        for(var b:bindings)indexSurface(superSurfaces,b.inventoryHash(),b.mesh(),b.texture(),b.emission());
        worldComponents.forEach((hash,b)->indexSurface(superSurfaces,hash,b.mesh(),b.texture(),b.emission()));
        for(var b:restBindings)indexSurface(restSurfaces,b.superSelection(),b.mesh(),b.texture(),b.emission());
        preparedClass=null;
        prepareEquippedSuper();
    }
}
