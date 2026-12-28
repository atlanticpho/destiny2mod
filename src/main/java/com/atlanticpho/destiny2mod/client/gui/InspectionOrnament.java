package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.resource.manager.ClientArrayInput;
import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;

import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.render.BlockTexture;
import com.atlanticpho.destiny2mod.resource.manager.PreparedContent;
import com.atlanticpho.destiny2mod.client.render.NativeSolarSourceTfx.FrameOutputs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.io.*;
import java.nio.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import static org.lwjgl.opengl.GL33C.*;

/** Inspection-only ornament source. The selected entity parts replace the FIXED mesh as one unit. */
final class InspectionOrnament implements AutoCloseable {
    record Image(String path,int[] origin,int[] size){}
    record Plate(int width,int height,List<Image> images){}
    record Piece(String mesh,Map<String,Plate> plates,Map<Integer,String> parts){}
    record Dye(boolean locked,String diffuse,String normal,Map<String,float[]> fields,Map<Integer,JsonObject> animation){}
    record Item(List<Piece> pieces,List<Dye> dyes){}
    record Recipe(boolean map,float[] decode,float gain,float power){}
    record Index(Map<String,Item> items,Map<String,Recipe> materials){}
    private static final PreparedContent<Map<Integer,Part>> MESHES=new PreparedContent<>();
    record Source(Map<String,Map<Integer,Part>> meshes,Index index,Map<String,List<Dye>> shaders,Map<String,Pixels> textures,Map<String,ResourceLocation> packaged,Map<Plate,Pixels> plates,String vertex,String fragment,int width,int height,byte[] lookup){}
    private static String text(ResourceManager rm,String file)throws IOException{
        try(var in=rm.openAsReader(ResourceLocation.parse(file))){
            var source=new StringWriter();
            in.transferTo(source);
            return source.toString();
        }
    }
    private static JsonObject json(ResourceManager rm,String file)throws IOException{
        try(var reader=rm.openAsReader(ResourceLocation.parse(file))){
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
    private static ResourceLocation ornamentResource(String path)throws IOException{
        if(path.startsWith("/")||path.contains("..")||path.contains("\\")||path.contains(":"))throw new IOException("Invalid ornament path "+path);
        return ResourceLocation.fromNamespaceAndPath("destiny2mod","inspection_ornaments/"+path.toLowerCase(Locale.ROOT));
    }
    private static Pixels readImage(ResourceManager rm,ResourceLocation id,String key,Source previous,Map<String,ResourceLocation> packaged,
                                    BlockTexture.Reader dds)throws IOException{
        var resource=rm.getResourceOrThrow(id);
        if(com.atlanticpho.destiny2mod.client.render.ModelBlocks.installed(resource)){
            packaged.put(key,id);
            if(previous!=null&&id.equals(previous.packaged.get(key)))return previous.textures.get(key);
        }
        try(var input=resource.open()){
            if(id.getPath().endsWith(".dds")){
                dds.read(input);
                return new Pixels(dds.inspection());
            }
            var image=ImageIO.read(input);
            if(image==null)throw new IOException("Invalid ornament image "+id);
            int w=image.getWidth(),h=image.getHeight();
            var pixels=ByteBuffer.allocateDirect(Math.multiplyExact(Math.multiplyExact(w,h),4)).order(ByteOrder.nativeOrder()).asIntBuffer();
            var row=new int[w];
            for(int y=0;y<h;y++){image.getRGB(0,y,w,1,row,0,w);pixels.put(row);}
            return new Pixels(w,h,pixels.flip().asReadOnlyBuffer());
        }
    }
    static Source prepare(ResourceManager rm,EquipmentInspection.Appearance page)throws IOException{
        var gson=new Gson();
        Index index;
        try(var reader=rm.openAsReader(ResourceLocation.parse("destiny2mod:native_skills/character_scene/inspection_ornaments.json"))){
            index=gson.fromJson(reader,Index.class);
        }
        var reachable=new HashSet<String>();
        for(var slots:page.weapons().values())for(var slot:slots)if(!slot.flair()&&!slot.shader()){
            reachable.add(slot.initial());
            reachable.addAll(slot.choices());
        }
        index.items.keySet().retainAll(reachable);
        var shaders=new HashMap<String,List<Dye>>();
        var textures=new HashMap<String,Pixels>();
        var packaged=new HashMap<String,ResourceLocation>();
        var dds=new BlockTexture.Reader();
        var previous=version;
        var meshes=new HashMap<String,Map<Integer,Part>>();
        var selected=new HashMap<String,Set<Integer>>();
        var images=new HashSet<String>();
        for(var item:index.items.values()){
            for(var dye:item.dyes){images.add(dye.diffuse);images.add(dye.normal);}
            for(var piece:item.pieces){
                selected.computeIfAbsent(piece.mesh,k->new TreeSet<>()).addAll(piece.parts.keySet());
                for(var plate:piece.plates.values())for(var image:plate.images)images.add(image.path);
            }
        }
        for(String path:images)textures.put(path,readImage(rm,ornamentResource(path),path,previous,packaged,dds));
        var geometry=new PartReader();
        for(var entry:selected.entrySet()){
            var source=ClientArrayInput.resolve(rm,ornamentResource(entry.getKey()));
            var resource=source.resource();
            PreparedContent.Decoder<Map<Integer,Part>,IOException> read=()->{
                try(var stream=resource.open()){
                    return source.binary()?geometry.packed(stream,entry.getValue()):readParts(stream,entry.getValue(),geometry);
                }
            };
            var parts=com.atlanticpho.destiny2mod.client.render.ModelBlocks.installed(resource)
                ?MESHES.resolve(entry.getKey()+":"+entry.getValue(),read):read.decode();
            meshes.put(entry.getKey(),parts);
        }
        for(var slotsForItem:page.weapons().values())for(var slot:slotsForItem)if(slot.shader())for(var key:slot.choices()){
            String id=page.entries().get(key).id();
            if(shaders.containsKey(id))continue;
            var name=ResourceLocation.parse(id);
            var preset=json(rm,name.getNamespace()+":shaders/"+name.getPath()+".json");
            var channels=new Dye[3];
            for(var entry:preset.getAsJsonArray("dyes")){
                var obj=entry.getAsJsonObject();
                int channel=switch(obj.get("channel").getAsString()){case "Weapon1"->0;case "Weapon2"->1;case "Weapon3"->2;default->-1;};
                if(channel<0)continue;
                var maps=obj.getAsJsonArray("textures");
                for(var path:maps){
                    String ref=path.getAsString();
                    if(!ref.startsWith("../textures/"))throw new IOException(ref);
                    if(!textures.containsKey(ref))textures.put(ref,readImage(rm,ResourceLocation.fromNamespaceAndPath(name.getNamespace(),ref.substring(3)),ref,previous,packaged,dds));
                }
                var animation=new JsonObject();
                for(var row:obj.getAsJsonObject("tfx").getAsJsonObject("Pixel").getAsJsonObject("outputs").entrySet())
                    animation.add(row.getKey(),row.getValue().getAsJsonObject().get("expression"));
                var dye=new JsonObject();
                dye.add("fields",obj.get("fields"));dye.add("animation",animation);
                dye.add("diffuse",maps.get(0));dye.add("normal",maps.get(1));
                channels[channel]=gson.fromJson(dye,Dye.class);
            }
            shaders.put(id,List.of(channels));
        }
        var plates=new HashMap<Plate,Pixels>();
        var blanks=new HashMap<BlockTexture.Layout,ByteBuffer>();
        for(var item:index.items.values())for(var piece:item.pieces)for(var plate:piece.plates.values()){
            if(plate.images.isEmpty())continue;
            var first=plate.images.getFirst();
            if(plate.images.size()==1&&first.origin[0]==0&&first.origin[1]==0&&first.size[0]==plate.width&&first.size[1]==plate.height)continue;
            if(textures.get(first.path).blocks==null)continue;
            var tiles=new ArrayList<BlockTexture.Tile>();
            for(var region:plate.images){
                var img=textures.get(region.path);
                if(img.blocks==null||img.width!=region.size[0]||img.height!=region.size[1])throw new IOException(region.path);
                tiles.add(new BlockTexture.Tile(img.blocks,region.origin[0],region.origin[1]));
            }
            plates.put(plate,new Pixels(BlockTexture.plate(plate.width,plate.height,tiles,blanks)));
        }
        var lut=json(rm,"destiny2_shared:native/iridescence_lookup.json");
        String fragment=text(rm,"destiny2mod:shaders/inspection/ornament.fsh");
        for(String name:List.of("lighting","gbuffer","dye")){
            String file="destiny2_native_"+name+".glsl";
            fragment=fragment.replace("#moj_import <"+file+">",text(rm,"minecraft:shaders/include/"+file));
        }
        try(var in=rm.getResourceOrThrow(ResourceLocation.parse(lut.get("resource").getAsString())).open()){
            return new Source(Map.copyOf(meshes),index,Map.copyOf(shaders),Map.copyOf(textures),Map.copyOf(packaged),Map.copyOf(plates),text(rm,"destiny2mod:shaders/inspection/ornament.vsh"),fragment,
                    lut.get("width").getAsInt(),lut.get("height").getAsInt(),in.readAllBytes());
        }
    }
    private record Pixels(int width,int height,IntBuffer argb,BlockTexture blocks){
        Pixels(int w,int h,IntBuffer argb){this(w,h,argb,null);}
        Pixels(BlockTexture t){this(t.width,t.height,null,t);}
    }
    private record Batch(int offset,int count,Recipe recipe,int[] textures){}
    private record Cpu(GuiRenderResources.View view,float[] vertices,int[] indices,List<Batch> batches,
                       List<Pixels> images,int[] dyeSlots,float[] fields,FrameOutputs animation){}
    private static final int STRIDE=16;
    // CPU indices are local to this part. The assembled GPU buffer still
    // uses 32-bit indices after adding the offset of each selected part.
    private record Part(float[] vertices,char[] local,int[] wide,Vector3f min,Vector3f max) {
        int count(){return local!=null?local.length:wide.length;}
        int append(int start,int[] out,int cursor){
            if(local!=null)for(char value:local)out[cursor++]=start+value;
            else for(int value:wide)out[cursor++]=start+value;
            return cursor;
        }
    }

    // One scratch owner for the worker pass. JSON field order is arbitrary.
    // Write the final vertex layout directly, skipping unused source lanes.
    private static final class PartReader {
        private float[] rows=new float[STRIDE*256];
        private int[] indices=new int[768];

        Part read(com.google.gson.stream.JsonReader in)throws IOException{
            int vertices=-1,indexCount=-1,fields=0;
            in.beginObject();
            while(in.hasNext()){
                String name=in.nextName();
                if(name.equals("triangles")){
                    indexCount=0;
                    in.beginArray();
                    while(in.hasNext()){
                        if(indexCount+3>indices.length)indices=Arrays.copyOf(indices,Math.multiplyExact(indices.length,2));
                        in.beginArray();
                        for(int j=0;j<3;j++)indices[indexCount++]=in.nextInt();
                        in.endArray();
                    }
                    in.endArray();
                    continue;
                }
                int offset=switch(name){
                    case "positions"->0; case "normals"->3; case "tangents"->6;
                    case "uv"->10; case "uv1"->12; case "colour_slots"->14;
                    default->-1;
                };
                if(offset<0){in.skipValue();continue;}
                fields|=1<<offset;
                int n=0;
                in.beginArray();
                while(in.hasNext()){
                    int at=n*STRIDE+offset;
                    if(at>=rows.length)rows=Arrays.copyOf(rows,Math.multiplyExact(rows.length,2));
                    in.beginArray();
                    if(offset<10){
                        rows[at]=-ResourceNumbers.next(in);
                        rows[at+2]=ResourceNumbers.next(in);
                        rows[at+1]=ResourceNumbers.next(in);
                        if(offset==6)rows[at+3]=ResourceNumbers.next(in);
                    }else{
                        rows[at]=ResourceNumbers.next(in);
                        rows[at+1]=ResourceNumbers.next(in);
                    }
                    while(in.hasNext())in.skipValue();
                    in.endArray();n++;
                }
                in.endArray();
                if(vertices!=-1&&n!=vertices)throw new IOException("Mismatched ornament vertex counts");
                vertices=n;
            }
            in.endObject();
            if(fields!=(1|1<<3|1<<6|1<<10|1<<12|1<<14)||indexCount<0)
                throw new IOException("Incomplete ornament part");
            return finish(rows,vertices,indexCount,false);
        }
        Map<Integer,Part> packed(InputStream input,Set<Integer> selected)throws IOException {
            var in=new ClientArrayInput(input,0x4f524e01);
            var parts=new HashMap<Integer,Part>();
            int count=in.count(65536);
            for(int part=0;part<count;part++){
                int vertices=in.count(1<<20),length=in.count(1<<23);
                if(length%3!=0)throw new IOException("Incomplete ornament triangle");
                if(!selected.contains(part)){
                    in.skipNBytes(((long)vertices*STRIDE+length)*4);
                    continue;
                }
                float[] packedRows=new float[vertices*STRIDE];
                for(int i=0;i<packedRows.length;i++)packedRows[i]=in.scalar();
                if(indices.length<length)indices=new int[length];
                for(int i=0;i<length;i++)indices[i]=in.readInt();
                parts.put(part,finish(packedRows,vertices,length,true));
                }
            in.end();
        return parts;
        }
        private Part finish(float[] rows,int vertices,int indexCount,boolean ownRows)throws IOException {
            var lo=new Vector3f(Float.POSITIVE_INFINITY);
            var hi=new Vector3f(Float.NEGATIVE_INFINITY);
            var point=new Vector3f();
            for(int at=0;at<vertices*STRIDE;at+=STRIDE){
                point.set(rows[at],rows[at+1],rows[at+2]);lo.min(point);hi.max(point);
            }
            char[] local=vertices<=65536?new char[indexCount]:null;
            for(int i=0;i<indexCount;i++){
                int x=indices[i];
                if(x<0||x>=vertices)throw new IOException("Non-local ornament index");
                if(local!=null)local[i]=(char)x;
            }
            return new Part(ownRows?rows:Arrays.copyOf(rows,vertices*STRIDE),local,
                    local==null?Arrays.copyOf(indices,indexCount):null,lo,hi);
        }
    }

    private static Map<Integer,Part> readParts(InputStream input,Set<Integer> selected,PartReader scratch)throws IOException{
        var parts=new HashMap<Integer,Part>();
        var reader=new com.google.gson.stream.JsonReader(new InputStreamReader(input,java.nio.charset.StandardCharsets.UTF_8));
        reader.beginObject();
        while(reader.hasNext()){
            if(!reader.nextName().equals("parts")){reader.skipValue();continue;}
            reader.beginArray();int i=0;
            while(reader.hasNext()){
                if(selected.contains(i))parts.put(i,scratch.read(reader));
                else reader.skipValue();
                i++;
            }
            reader.endArray();
        }
        reader.endObject();
        return parts;
    }

    private static final class Builder {
        final Source source;
        final Map<Object,Integer> imageIds=new HashMap<>();
        final List<Pixels> images=new ArrayList<>();
        final Vector3f lo=new Vector3f(Float.POSITIVE_INFINITY),hi=new Vector3f(Float.NEGATIVE_INFINITY);
        final List<Batch> batches=new ArrayList<>();
        final List<Part> parts=new ArrayList<>();
        int vertices,indices;
        final java.util.function.BooleanSupplier cancelled;
        final boolean pagesPrepared;
        Builder(Source source,java.util.function.BooleanSupplier cancelled,boolean pagesPrepared){
            this.source=source;this.cancelled=cancelled;this.pagesPrepared=pagesPrepared;
        }
        private Pixels read(String path)throws IOException{
            if(cancelled.getAsBoolean())throw new CancellationException();
            var img=source.textures.get(path);
            if(img==null)throw new IOException("Unprepared ornament image "+path);
            return img;
        }
        int texture(String path)throws IOException{
            Integer old=imageIds.get(path);if(old!=null)return old;
            var img=read(path);
            if(!pagesPrepared&&img.blocks!=null)img.blocks.prepareDisplay();
            imageIds.put(path,images.size());images.add(img);
            return images.size()-1;
        }
        int plate(Plate p)throws IOException{
            if(p==null)return -1;
            var first=p.images.getFirst();
            if(p.images.size()==1&&first.origin[0]==0&&first.origin[1]==0&&first.size[0]==p.width&&first.size[1]==p.height)
                return texture(first.path);
            var prepared=source.plates.get(p);
            if(prepared!=null){
                var cached=imageIds.get(p);
                if(cached!=null)return cached;
                if(!pagesPrepared)prepared.blocks.prepareDisplay();
                imageIds.put(p,images.size());
                images.add(prepared);
                return images.size()-1;
            }
            var pixels=ByteBuffer.allocateDirect(Math.multiplyExact(Math.multiplyExact(p.width,p.height),4)).order(ByteOrder.nativeOrder()).asIntBuffer();
            for(var region:p.images){
                var img=read(region.path);
                if(img.width!=region.size[0]||img.height!=region.size[1])throw new IOException(region.path);
                for(int y=0;y<img.height;y++){
                    var row=img.argb.duplicate();row.position(y*img.width).limit((y+1)*img.width);
                    var target=pixels.duplicate();target.position((region.origin[1]+y)*p.width+region.origin[0]);target.put(row);
                }
            }
            images.add(new Pixels(p.width,p.height,pixels));return images.size()-1;
        }
        void add(Piece piece,int[] dyes)throws IOException{
            int[] ids=dyes.clone();
            var plates=piece.plates;
            ids[0]=plate(plates.get("AlbedoPlate"));ids[1]=plate(plates.get("NormalPlate"));
            ids[2]=plate(plates.get("GStackPlate"));ids[8]=plate(plates.get("DyemapPlate"));
            if(cancelled.getAsBoolean())throw new CancellationException();
            for(var entry:piece.parts.entrySet()){
                var recipe=source.index.materials.get(entry.getValue());
                Part part=source.meshes.get(piece.mesh).get(entry.getKey());
                int count=part.count();
                if(recipe!=null)batches.add(new Batch(indices,count,recipe,ids));
                parts.add(part);
                vertices+=part.vertices.length/STRIDE;indices+=count;
            }
        }
        Cpu compile(List<Dye> dyes,List<Piece> pieces,EquipmentInspection.Layout layout)throws IOException{
            int[] ids=new int[11];Arrays.fill(ids,-1);
            var animation=new FrameOutputs();
            float[] fields=new float[63*4];int offset=0;
            for(int i=0;i<3;i++){
                var dye=dyes.get(i);
                animation.add(offset,dye.animation);
                ids[i+3]=texture(dye.diffuse);ids[i==0?6:i+8]=texture(dye.normal);
                for(String name:com.atlanticpho.destiny2mod.client.shader.NativeDyeFields.NAMES){
                    System.arraycopy(dye.fields.get(name),0,fields,offset,4);offset+=4;
                }
            }
            if(pieces.isEmpty()){
                return new Cpu(null,null,null,List.of(),images,ids,fields,animation);
            }
            for(var piece:pieces)add(piece,ids);
            float[] buf=new float[vertices*STRIDE];int offsetFloats=0;
            int[] elements=new int[indices];int cursor=0;
            for(var part:parts){
                int start=offsetFloats/STRIDE;
                lo.min(part.min);hi.max(part.max);
                System.arraycopy(part.vertices,0,buf,offsetFloats,part.vertices.length);
                offsetFloats+=part.vertices.length;
                cursor=part.append(start,elements,cursor);
            }
            var view=new GuiRenderResources.View("ornament",0,0,lo,hi,GuiRenderResources.View.inspection(lo,hi,0,0,layout),layout);
            return new Cpu(view,buf,elements,batches,images,ids,fields,animation);
        }
    }
    private static volatile Source version;
    private static int program,lut;
    private static final Map<String,Integer> locations=new HashMap<>();
    private static int uniform(String name){return locations.computeIfAbsent(name,k->glGetUniformLocation(program,k));}
    private static int compile(int id,int type,String text){
        int shader=glCreateShader(type);
        try{
            glShaderSource(shader,text);glCompileShader(shader);
            if(glGetShaderi(shader,GL_COMPILE_STATUS)==0)throw new IllegalStateException(glGetShaderInfoLog(shader));
            glAttachShader(id,shader);return shader;
        }finally{glDeleteShader(shader);}
    }
    private static void filter(int mode){
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,mode);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,mode);
    }
    static void install(Source source){
        if(version==source)return;
        int id=0,lookup=0,old=glGetInteger(GL_CURRENT_PROGRAM),texture=glGetInteger(GL_TEXTURE_BINDING_2D);
        try{
            if(source!=null){
                id=glCreateProgram();
                int vs=compile(id,GL_VERTEX_SHADER,source.vertex),fs=compile(id,GL_FRAGMENT_SHADER,source.fragment);
                glLinkProgram(id);
                if(glGetProgrami(id,GL_LINK_STATUS)==0)throw new IllegalStateException(glGetProgramInfoLog(id));
                glDetachShader(id,vs);glDetachShader(id,fs);
                glUseProgram(id);
                GuiRenderResources.perspectiveLights(id);
                for(int i=0;i<11;i++)glUniform1i(glGetUniformLocation(id,"Sampler"+i),i);
                lookup=glGenTextures();glBindTexture(GL_TEXTURE_2D,lookup);filter(GL_LINEAR);
                var pixels=ByteBuffer.allocateDirect(source.lookup.length).put(source.lookup).flip();
                glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA16F,source.width,source.height,0,GL_RGBA,GL_HALF_FLOAT,pixels);
            }
            if(program!=0)glDeleteProgram(program);
            if(lut!=0)glDeleteTextures(lut);
            version=source;program=id;lut=lookup;locations.clear();id=lookup=0;
        }finally{
            if(id!=0)glDeleteProgram(id);
            if(lookup!=0)glDeleteTextures(lookup);
            glUseProgram(old);glBindTexture(GL_TEXTURE_2D,texture);
        }
    }
    private static final class Resident implements AutoCloseable{
        final int vao,vbo,ebo;
        final int[] textures,dyeSlots;
        final List<Batch> batches;
        final float[] fields;
        final FrameOutputs animation;
        final GuiRenderResources.View view;
        int next;
        Resident(Cpu src){
            view=src.view;batches=src.batches;fields=src.fields;animation=src.animation;
            textures=new int[src.images.size()];dyeSlots=src.dyeSlots;
            if(view==null){vao=vbo=ebo=0;return;}
            vao=glGenVertexArrays();vbo=glGenBuffers();ebo=glGenBuffers();
            int prev=glGetInteger(GL_VERTEX_ARRAY_BINDING),buffer=glGetInteger(GL_ARRAY_BUFFER_BINDING);
            try{
                glBindVertexArray(vao);
                glBindBuffer(GL_ELEMENT_ARRAY_BUFFER,ebo);glBufferData(GL_ELEMENT_ARRAY_BUFFER,src.indices,GL_STATIC_DRAW);
                glBindBuffer(GL_ARRAY_BUFFER,vbo);glBufferData(GL_ARRAY_BUFFER,src.vertices,GL_STATIC_DRAW);
                int index=0,offset=0;
                for(int n:new int[]{3,3,4,2,2,2}){
                    glEnableVertexAttribArray(index);
                    glVertexAttribPointer(index++,n,GL_FLOAT,false,STRIDE*4,offset*4L);offset+=n;
                }
            }catch(RuntimeException e){close();throw e;}
            finally{glBindVertexArray(prev);glBindBuffer(GL_ARRAY_BUFFER,buffer);}
        }
        boolean upload(Cpu data){
            int prev=glGetInteger(GL_TEXTURE_BINDING_2D);
            try{
                var p=data.images.get(next);
                textures[next]=glGenTextures();glBindTexture(GL_TEXTURE_2D,textures[next]);filter(GL_LINEAR);
                if(p.blocks()!=null)p.blocks().uploadBound(true,false);
                else glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA8,p.width,p.height,0,GL_BGRA,GL_UNSIGNED_BYTE,p.argb.duplicate());
                data.images.set(next,null);
                return ++next==textures.length;
            }finally{glBindTexture(GL_TEXTURE_2D,prev);}
        }
        @Override public void close(){
            if(vao!=0){glDeleteBuffers(vbo);glDeleteBuffers(ebo);glDeleteVertexArrays(vao);}
            glDeleteTextures(textures);
        }
    }
    private volatile long modelVersion,dyeVersion;
    private Source owner;
    private long start;
    float seconds(){return (System.nanoTime()-start)*1e-9f;}
    private String requested;
    private boolean showing;
    private CompletableFuture<Cpu> task;
    private Cpu staging;
    private Resident pending,visible;
    // Only the alternatives attached to the currently inspected weapon can
    // be selected. Touch their pages in the existing background pool while
    // the user is looking at the detail panel, before any selection.
    private volatile long pageRevision;
    private java.lang.ref.WeakReference<Source> pageSource=new java.lang.ref.WeakReference<>(null);
    private String pageKey;
    private final Map<String,CompletableFuture<Void>> pages=new HashMap<>();

    void releaseChoices(){
        pageRevision++;
        pages.values().forEach(job->job.cancel(false));
        pages.clear();pageSource.clear();pageKey=null;
    }
    void prepareChoices(String gear,EquipmentInspection.Layout layout){
        Source source=version;
        if(source==pageSource.get()&&Objects.equals(pageKey,gear))return;
        releaseChoices();
        if(source==null||layout==null)return;
        pageSource=new java.lang.ref.WeakReference<>(source);pageKey=gear;
        var slots=layout.appearance().weapons().get(gear);
        if(slots==null)return;
        for(var slot:slots)if(!slot.flair()&&!slot.shader()){
            requestPages(source,slot.initial());
            for(String id:slot.choices())requestPages(source,id);
        }
    }
    private void requestPages(Source source,String id){
        if(id==null||pages.containsKey(id))return;
        var item=source.index.items.get(id);
        if(item==null)return;
        long revision=pageRevision;
        pages.put(id,CompletableFuture.runAsync(()->{
            var inputs=new HashSet<String>();
            for(var dye:item.dyes){inputs.add(dye.diffuse);inputs.add(dye.normal);}
            for(var piece:item.pieces)for(var plate:piece.plates.values())
                for(var image:plate.images)inputs.add(image.path);
            for(String path:inputs){
                if(revision!=pageRevision||source!=version)return;
                var map=source.textures.get(path).blocks;
                if(map!=null)map.prepareDisplay();
            }
        },net.minecraft.Util.backgroundExecutor()));
    }

    private String overrideId;
    private CompletableFuture<Cpu> recoloring;
    private Resident overlay,uploading;
    private Cpu dyes;
    void shader(String id){
        if(owner==null||!showing||Objects.equals(overrideId,id))return;
        clearShader();
        var base=owner.index.items.get(requested).dyes;
        var preset=owner.shaders.get(id);
        if(preset==null||base.stream().allMatch(Dye::locked))return;
        var selection=new ArrayList<>(preset);
        for(int i=0;i<base.size();i++)if(base.get(i).locked)selection.set(i,base.get(i));
        overrideId=id;
        var snapshot=owner;
        long token=dyeVersion;
        recoloring=CompletableFuture.supplyAsync(()->{
            try{return new Builder(snapshot,()->dyeVersion!=token,false).compile(selection,List.of(),null);}
            catch(IOException e){throw new UncheckedIOException(e);}
        },net.minecraft.Util.backgroundExecutor());
    }
    private void clearShader(){
        dyeVersion++;
        if(recoloring!=null)recoloring.cancel(false);
        if(overlay!=null)overlay.close();
        if(uploading!=null)uploading.close();
        overrideId=null;recoloring=null;overlay=uploading=null;dyes=null;
    }
    boolean shaderVisible(){return overlay!=null;}
    void select(String key,EquipmentInspection.Layout layout){
        if(owner==version&&requested!=null){
            if(key.equals(requested)){showing=!showing;return;}
            if(!version.index.items.containsKey(key)){showing=false;return;}
        }
        close();
        if(version==null||!version.index.items.containsKey(key))return;
        showing=true;requested=key;owner=version;
        Source snapshot=owner;
        long token=modelVersion;
        var ready=snapshot==pageSource.get()?pages.get(key):null;
        var start=ready==null?CompletableFuture.<Void>completedFuture(null):ready;
        task=start.thenApplyAsync(ignored->{
            try{var item=snapshot.index.items.get(key);return new Builder(snapshot,()->modelVersion!=token,ready!=null).compile(item.dyes,item.pieces,layout);}
            catch(IOException e){throw new UncheckedIOException(e);}
        },net.minecraft.Util.backgroundExecutor());
    }
    void tick(){
        if(owner!=version){if(owner!=null)close();return;}
        try{
            if(task!=null&&task.isDone()){
                staging=task.join();task=null;
                pending=new Resident(staging);
            }
            if(recoloring!=null&&recoloring.isDone()){
                dyes=recoloring.join();recoloring=null;uploading=new Resident(dyes);
            }
            if(pending==null&&uploading!=null&&uploading.upload(dyes)){
                overlay=uploading;uploading=null;dyes=null;
            }
            if(pending!=null&&pending.upload(staging)){
                visible=pending;pending=null;staging=null;start=System.nanoTime();
            }
        }catch(RuntimeException e){
            System.getLogger(InspectionOrnament.class.getName()).log(System.Logger.Level.ERROR,"Ornament "+requested,e);
            close();
        }
    }
    GuiRenderResources.View view(){return showing&&visible!=null&&owner==version?visible.view:null;}
    private static void bind(int unit,int texture){glActiveTexture(GL_TEXTURE0+unit);glBindTexture(GL_TEXTURE_2D,texture);}
    private final int[] bound=new int[11];
    private final float[] matrix=new float[16];
    void draw(Matrix4f projection,Matrix4f model,float seconds){
        var mesh=visible;
        int active=glGetInteger(GL_ACTIVE_TEXTURE),prev=glGetInteger(GL_CURRENT_PROGRAM),vao=glGetInteger(GL_VERTEX_ARRAY_BINDING);
        boolean depth=glIsEnabled(GL_DEPTH_TEST),mask=glGetBoolean(GL_DEPTH_WRITEMASK),blend=glIsEnabled(GL_BLEND),cull=glIsEnabled(GL_CULL_FACE);
        for(int i=0;i<bound.length;i++){glActiveTexture(GL_TEXTURE0+i);bound[i]=glGetInteger(GL_TEXTURE_BINDING_2D);}
        try{
            glEnable(GL_DEPTH_TEST);glDepthMask(true);glDisable(GL_BLEND);glDisable(GL_CULL_FACE);
            glUseProgram(program);glBindVertexArray(mesh.vao);
            glUniformMatrix4fv(uniform("projection"),false,projection.get(matrix));
            glUniformMatrix4fv(uniform("model"),false,model.get(matrix));
            var material=overlay==null?mesh:overlay;
            material.animation.update(seconds,material.fields);
            glUniform4fv(uniform("DyeFields[0]"),material.fields);bind(7,lut);
            int[] overrides=overlay==null?null:overlay.dyeSlots;
            int[] last=null;
            for(var batch:mesh.batches){
                if(last!=batch.textures){
                    last=batch.textures;
                    for(int i=0;i<last.length;i++){
                        if(overrides!=null&&overrides[i]>=0)bind(i,overlay.textures[overrides[i]]);
                        else if(last[i]>=0)bind(i,mesh.textures[last[i]]);
                    }
                }
                Recipe r=batch.recipe;
                glUniform1i(uniform("selection"),r.map?1:0);
                glUniform4f(uniform("decode"),r.decode[0],r.decode[1],r.power,r.gain);
                glDrawElements(GL_TRIANGLES,batch.count,GL_UNSIGNED_INT,batch.offset*4L);
            }
        }finally{
            for(int i=0;i<bound.length;i++)bind(i,bound[i]);
            glActiveTexture(active);glUseProgram(prev);glBindVertexArray(vao);glDepthMask(mask);
            if(!depth)glDisable(GL_DEPTH_TEST);if(blend)glEnable(GL_BLEND);if(cull)glEnable(GL_CULL_FACE);
        }
    }
    @Override public void close(){
        clearShader();
        modelVersion++;
        if(task!=null)task.cancel(false);
        if(pending!=null)pending.close();
        if(visible!=null)visible.close();
        owner=null;showing=false;requested=null;task=null;staging=null;pending=visible=null;
    }
}
