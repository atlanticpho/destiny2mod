package com.atlanticpho.destiny2mod.client.render.armor;

import com.atlanticpho.destiny2mod.resource.manager.ClientArrayInput;
import com.atlanticpho.destiny2mod.armor.ArmorCatalog;
import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;
import com.atlanticpho.destiny2mod.client.render.FixedMesh;
import com.atlanticpho.destiny2mod.client.render.SurfaceSkin;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import java.util.*;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureImages;
import com.atlanticpho.destiny2mod.client.render.ModelBlocks;
import com.atlanticpho.destiny2mod.client.compat.IrisFactoryPbrImages;
import net.minecraft.client.Minecraft;

/** Immutable CPU geometry replaced atomically on resource reload. */
public final class ArmorArtAssets extends SimplePreparableReloadListener<ArmorArtAssets.Loaded> {
    public record Batch(String bone,String segment,float[] vertices,String cloth,int[] cell,float[] weights,FixedMesh mesh,SurfaceSkin skin) {
        public Batch(String bone,String segment,float[] vertices,String cloth,int[] cell,float[] weights){
            this(bone,segment,vertices,cloth,cell,weights,FixedMesh.quads(vertices),
                segment.equals("cowl")?cowl(vertices):cloth.isEmpty()?null:new SurfaceSkin(vertices,cell,weights));
        }
        private static SurfaceSkin cowl(float[] vertices){
            float[] blend=new float[vertices.length/8];
            for(int i=0;i<blend.length;i++)blend[i]=Math.clamp(((24-vertices[i*8+1]*16)-23.5f)/2,0,1);
            return new SurfaceSkin(vertices,null,blend);
        }
    }
    public record Cloth(String id,int rows,int cols,boolean closed,List<org.joml.Vector3f> nodes) {}
    public record Art(ResourceLocation texture,ResourceLocation emissiveTexture,List<Batch> batches,Map<String,Cloth> cloth,
                      Map<String,NativeGuardianFPGeometry.Bind> armBinds,int armCoverage,
                      Map<Boolean,NativeGuardianFPGeometry.Geometry> firstPerson,Bounds bounds,FittedArm fittedArm) {}
    /** Bone-local extents are prepared once. Inspection uses the exact same
     * segment transforms as the submitted vertices, including elbow hinges. */
    public record Section(String bone,String segment,float x,float y,float z,float radius){}
    public record Bounds(List<Section> sections,float leftForearmMaxX) {
        static Bounds measure(List<Batch> batches){
            var groups=new java.util.LinkedHashMap<String,List<Batch>>();
            for(var b:batches)if(b.vertices.length>0)
                groups.computeIfAbsent(b.bone+"/"+b.segment,k->new ArrayList<>()).add(b);
            var sections=new ArrayList<Section>();float leftForearmMaxX=Float.NEGATIVE_INFINITY;
            var lo=new org.joml.Vector3f();var hi=new org.joml.Vector3f();var v=new org.joml.Vector3f();
            for(var group:groups.values()){
                lo.set(Float.POSITIVE_INFINITY);
                hi.set(Float.NEGATIVE_INFINITY);
                for(var b:group)for(int i=0;i<b.vertices.length;i+=8){
                    v.set(b.vertices[i],b.vertices[i+1],b.vertices[i+2]);
                    lo.min(v);hi.max(v);
                }
                float radius=lo.distance(hi)*.5f;
                if(!Float.isFinite(radius))throw new IllegalArgumentException("Invalid wearable extent");
                lo.lerp(hi,.5f);
                var b=group.getFirst();
                if(b.bone.equals("left_arm")&&b.segment.equals("lower"))leftForearmMaxX=hi.x;
                sections.add(new Section(b.bone,b.segment,lo.x,lo.y,lo.z,radius));
            }
            if(sections.isEmpty())throw new IllegalArgumentException("Empty wearable");
            return new Bounds(List.copyOf(sections),leftForearmMaxX);
        }
    }
    // The companion arm skin and texture availability belong to the current
    // pack. Only geometry derived from the model file itself may be shared.
    private record Model(boolean installed,Art geometry) {}
    public record Loaded(Map<String,Art> models,Map<ResourceLocation,PreparedTextureImages.Batch> images,
                         Map<String,Model> definitions,ArmorSlot[] legSlots) {}
    static ArmorSlot[] legSlots=new ArmorSlot[0];
    private static volatile Map<String,Model> definitions=Map.of();
    private static volatile Map<ResourceLocation,PreparedTextureImages.Batch> prepared=new java.util.concurrent.ConcurrentHashMap<>();
    public static final ArmorArtAssets INSTANCE=new ArmorArtAssets();
    private static volatile Map<String,Art> models=Map.of();
    private static final int[] NO_CELLS=new int[0];
    private static final float[] NO_WEIGHTS=new float[0];
    private static int revision;
    public static int revision(){return revision;}
    public static Art get(String key){return models.get(key);}
    @Override protected Loaded prepare(ResourceManager manager,ProfilerFiller profiler) {
        var previousModels=definitions;
        var nextModels=new HashMap<String,Model>();
        Map<String,Art> result=new HashMap<>();
        var legs=EnumSet.noneOf(ArmorSlot.class);
        // Remote players and inspection can select either body for each published appearance.
        for(String style:ArmorCatalog.APPEARANCES.keySet())for(var slot:ArmorSlot.values()){
            if(!ArmorCatalog.hasSlot(style,slot))continue;
            for(String body:List.of("male","female")){
                String key=style+"/"+body+"/"+slot.suffix;
                var file=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"armor_models/"+key+".json");
                try {
                    var source=ClientArrayInput.resolve(manager,file);
                    var resource=source.resource();
                    boolean installed=ModelBlocks.installed(resource);
                    var model=installed?previousModels.get(key):null;
                    if(model==null||!model.installed())try(var input=resource.open()){
                        model=new Model(installed,source.binary()?decodePacked(input,key):decode(input,key));
                    }
                    var base=model.geometry();
                    if(!ModelBlocks.exists(manager,base.texture()))throw new IllegalArgumentException("Missing texture "+base.texture());
                    var emissive=base.emissiveTexture();
                    if(emissive!=null&&!ModelBlocks.exists(manager,emissive)){
                        Destiny2Mod.LOGGER.warn("Missing optional armor emissive texture {} for {}",emissive,key);
                        emissive=null;
                    }
                    int armCoverage=base.armCoverage();
                    var binds=base.armBinds();
                    FittedArm fit=null;
                    if(armCoverage==1||armCoverage==2){
                        var companion=manager.getResource(file.withPath("armor_skin/"+key+".json"));
                        if(companion.isPresent()&&!binds.isEmpty()){
                            try { fit=FittedArm.prepare(companion.get(),armCoverage,key); }
                            catch(Exception ex){ Destiny2Mod.LOGGER.error("Invalid arm skin for {}",key,ex); }
                        }
                    }
                    nextModels.put(key,model);
                    var art=new Art(base.texture(),emissive,base.batches(),base.cloth(),binds,armCoverage,
                            base.firstPerson(),base.bounds(),fit);
                    result.put(key,art);
                    if(!legs.contains(slot))for(var section:base.bounds().sections())
                        if(section.bone().endsWith("_leg")){legs.add(slot);break;}
                } catch(Exception ex){Destiny2Mod.LOGGER.error("Unable to load armor art {}",key,ex);}
            }
        }
        // Decode referenced surfaces on the reload worker. Only equipped or previewed pieces
        // request a TextureManager/Iris registration on the render thread.
        Set<ResourceLocation> surfaces=new HashSet<>();
        for(var art:result.values()){
            surfaces.add(art.texture());
            if(art.emissiveTexture()!=null)surfaces.add(art.emissiveTexture());
        }
        var previous=prepared;
        var images=new java.util.concurrent.ConcurrentHashMap<ResourceLocation,PreparedTextureImages.Batch>();
        // Only Iris consumes these companions. When installed it can switch
        // pipelines without a pack reload, so retain its reachable siblings.
        boolean iris=net.neoforged.fml.ModList.get().isLoaded("iris");
        try {
            for(var id:surfaces) {
                var dependencies=new ArrayList<ResourceLocation>();
                dependencies.add(id);
                if(iris)for(String suffix:List.of("_n.png","_s.png")){
                    var sibling=id.withPath(id.getPath().substring(0,id.getPath().length()-4)+suffix);
                    if(manager.getResource(sibling).isPresent())dependencies.add(sibling);
                }
                images.put(id,PreparedTextureImages.preparePending(manager,previous.get(id),dependencies.toArray(ResourceLocation[]::new)));
            }
            PreparedTextureImages.stageResets(manager,images);
            return new Loaded(Map.copyOf(result),images,Map.copyOf(nextModels),legs.toArray(ArmorSlot[]::new));
        } catch(RuntimeException|Error failure){images.values().forEach(PreparedTextureImages.Batch::close);throw failure;}
    }
    // Materialize small metadata only. Batch numbers used to coexist as JSON
    // nodes, their decimal strings and the final float arrays until EOF.
    private static final class BatchInput {
        String bone,segment,cloth="";
        float[] vertices,weights;
        int[] cell;
        BatchInput(ClientArrayInput input)throws java.io.IOException {
            bone=input.readUTF();segment=input.readUTF();cloth=input.readUTF();
            vertices=input.floats(false);weights=input.floats(true);cell=input.cells();
        }
        BatchInput(com.google.gson.stream.JsonReader in)throws java.io.IOException {
            in.beginObject();
            while(in.hasNext())switch(in.nextName()){
                case "bone" -> bone=in.nextString();
                case "segment" -> segment=in.nextString();
                case "cloth" -> cloth=in.nextString();
                case "vertices" -> vertices=ResourceNumbers.floats(in,false);
                case "weights" -> weights=ResourceNumbers.floats(in,false);
                case "cell" -> cell=ResourceNumbers.ints(in);
                default -> in.skipValue();
            }
            in.endObject();
        }
    }
    private static Art decodePacked(java.io.InputStream input,String key)throws java.io.IOException {
        var in=new ClientArrayInput(input,0x41524d01);
        var root=in.metadata();
        int count=in.count(65536);
        var parts=new ArrayList<BatchInput>(count);
        for(int i=0;i<count;i++)parts.add(new BatchInput(in));
        in.end();
        return assemble(root,parts,key);
    }
    private static Art decode(java.io.InputStream input,String key)throws java.io.IOException {
        var root=new JsonObject();
        var parts=new ArrayList<BatchInput>();
        boolean found=false;
        try(var in=new com.google.gson.stream.JsonReader(new java.io.InputStreamReader(
                input,java.nio.charset.StandardCharsets.UTF_8))){
            in.setLenient(true);
            in.beginObject();
            while(in.hasNext()){
                String name=in.nextName();
                switch(name){
                    case "batches" -> {
                        found=true;
                        parts.clear();
                        in.beginArray();
                        while(in.hasNext())parts.add(new BatchInput(in));
                        in.endArray();
                    }
                    case "schema","texture","emissive_texture","cloth","fp_bind" -> root.add(name,JsonParser.parseReader(in));
                    default -> in.skipValue();
                }
            }
            in.endObject();
            if(!found||in.peek()!=com.google.gson.stream.JsonToken.END_DOCUMENT)throw new JsonSyntaxException("Invalid armor file "+key);
        }
        return assemble(root,parts,key);
    }
    private static Art assemble(JsonObject root,List<BatchInput> parts,String key){
        if(root.get("schema").getAsInt()!=1)throw new IllegalArgumentException("Armor schema");
        var texture=ResourceLocation.parse(root.get("texture").getAsString());
        ResourceLocation emissiveTexture=null;
        if(root.has("emissive_texture"))try{
            emissiveTexture=ResourceLocation.parse(root.get("emissive_texture").getAsString());
        }catch(RuntimeException ex){
            Destiny2Mod.LOGGER.warn("Invalid optional armor emissive texture for {}",key,ex);
        }
        Map<String,Cloth> cloth=new HashMap<>();
        if(root.has("cloth"))for(var entry:root.getAsJsonArray("cloth")) {
            var obj=entry.getAsJsonObject();int rows=obj.get("rows").getAsInt(),cols=obj.get("cols").getAsInt();
            if(rows<2||rows>16||cols<2||cols>24)throw new IllegalArgumentException("Cloth dimensions");
            List<org.joml.Vector3f> nodes=new ArrayList<>();
            for(var point:obj.getAsJsonArray("nodes")) {var a=point.getAsJsonArray();var v=new org.joml.Vector3f(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat());if(!v.isFinite())throw new IllegalArgumentException("Cloth node");nodes.add(v);}
            if(nodes.size()!=rows*cols)throw new IllegalArgumentException("Cloth node count");
            String id=obj.get("id").getAsString();cloth.put(id,new Cloth(id,rows,cols,obj.get("closed").getAsBoolean(),List.copyOf(nodes)));
        }
        List<Batch> batches=new ArrayList<>();
        for(var part:parts){
            String bone=part.bone,segment=part.segment;

            float[] vertices=Objects.requireNonNull(part.vertices,"Armor vertices");
            if(vertices.length%32!=0)throw new IllegalArgumentException("Incomplete quad");

            String clothId=part.cloth;
            int[] cell;
            float[] weights;
            if(!clothId.isEmpty()) {
                var cage=cloth.get(clothId);if(cage==null)throw new IllegalArgumentException("Missing cloth cage");
                cell=Objects.requireNonNull(part.cell,"Cloth cells");
                if(cell.length!=4 && cell.length!=vertices.length/2)throw new IllegalArgumentException("Cloth cell count");
                for(int index:cell)if(index<0||index>=cage.nodes.size())throw new IllegalArgumentException("Cloth index");
                weights=Objects.requireNonNull(part.weights,"Cloth weights");
                if(weights.length!=vertices.length/2)throw new IllegalArgumentException("Cloth weight count");
            }else{cell=NO_CELLS;weights=NO_WEIGHTS;}
            batches.add(new Batch(bone,segment,vertices,clothId,cell,weights));
        }
        Map<String,NativeGuardianFPGeometry.Bind> binds=new HashMap<>();
        if(root.has("fp_bind")) {
            var authored=root.getAsJsonObject("fp_bind");
            for(String bone:List.of("left_arm","right_arm")) {
                var origins=authored.getAsJsonArray(bone);
                if(origins.size()!=3)throw new IllegalArgumentException("Expected shoulder, elbow and wrist");
                binds.put(bone,new NativeGuardianFPGeometry.Bind(origin(origins,0),origin(origins,1),origin(origins,2)));
            }
        }
        int armCoverage=0;
        for(var batch:batches)if(batch.bone().endsWith("_arm"))
            armCoverage|=batch.segment().equals("lower")?2:1;
        var art=new Art(texture,emissiveTexture,List.copyOf(batches),Map.copyOf(cloth),Map.copyOf(binds),armCoverage,Map.of(),Bounds.measure(batches),null);
        var left=binds.isEmpty()?NativeGuardianFPGeometry.currentBind(art,true):binds.get("left_arm");
        if(left!=null) {
            var right=binds.isEmpty()?NativeGuardianFPGeometry.currentBind(art,false):binds.get("right_arm");
            var fp=Map.of(true,NativeGuardianFPGeometry.split(art,true,left),
                    false,NativeGuardianFPGeometry.split(art,false,right));
            art=new Art(texture,emissiveTexture,art.batches(),art.cloth(),art.armBinds(),armCoverage,fp,art.bounds,null);
        }
        return art;
    }
    private static NativeGuardianFPGeometry.Origin origin(JsonArray origins,int index) {
        var xyz=origins.get(index).getAsJsonArray();
        if(xyz.size()!=3)throw new IllegalArgumentException("Invalid arm origin");
        return new NativeGuardianFPGeometry.Origin(xyz.get(0).getAsFloat(),xyz.get(1).getAsFloat(),xyz.get(2).getAsFloat());
    }
    public static void prepareDisplay(Art art){
        if(art==null)return;
        upload(art.texture());
        if(art.emissiveTexture()!=null)upload(art.emissiveTexture());
    }
    private static void upload(ResourceLocation id){
        var images=prepared.remove(id);
        if(images==null)return;
        var textures=Minecraft.getInstance().getTextureManager();
        try(images;var scope=images.bind()){
            textures.getTexture(id);
            IrisFactoryPbrImages.prepareResident(textures,id);
        }
    }
    @Override protected void apply(Loaded data,ResourceManager manager,ProfilerFiller profiler){
        PreparedTextureImages.finishResets(manager,data.images());
        prepared.values().forEach(PreparedTextureImages.Batch::close);
        legSlots=data.legSlots();
        ArmorEmissionRenderType.clear();
        prepared=data.images();models=data.models();definitions=data.definitions();revision++;
    }
}
