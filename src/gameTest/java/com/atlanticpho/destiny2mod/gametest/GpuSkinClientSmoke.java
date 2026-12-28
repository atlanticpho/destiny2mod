package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BonesItem;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.PolyMeshItem;
import com.atlanticpho.destiny2mod.client.render.SourceMeshSkinning;
import com.atlanticpho.destiny2mod.client.render.SourceSkinGpu;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager;
import com.atlanticpho.destiny2mod.mixin.client.VertexBufferAccessor;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Actual-driver numerical witness. All glGetBufferSubData calls belong to this
 * test; production skinning never reads vertex bytes back. CPU reference uses
 * SourceMeshSkinning.deform and the actual MC/Iris BufferBuilder, so Iris itself
 * supplies the reference packed normal, midpoint and tangent implementation. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GpuSkinClientSmoke {
    private static final String PACK="photon_v1.3a + Clrwl_1.0.5.zip";
    private static final String[] BOWS={"weapon_3260753130","weapon_720351794","weapon_814876685"};
    private static final JsonObject RECEIPT=new JsonObject();
    private static final JsonArray CASES=new JsonArray();
    private static final Map<Path,byte[]> CONFIG=new LinkedHashMap<>();
    private static final List<TestCase> TESTS=new ArrayList<>();
    private static Path output;
    private static boolean prepared,finished;
    private static int startup,index,glErrors,readbacks;
    private static long started,restBaseline,paletteBaseline,dispatchBaseline;
    private record TestCase(String name,Fixture mesh,int scenario,String clip,float time,boolean invertV) {}
    private static final class Bone extends BedrockPart {
        Bone(String name,BedrockPart parent){super(name);this.parent=parent;}
        void parent(BedrockPart parent){this.parent=parent;}
    }
    private static final class Fixture {
        final String weapon,bone;
        final List<BonesItem> metadata;
        final Map<String,Bone> rig;
        final Map<String,ObjectAnimation> animations;
        final PolyMeshItem.Skinning weights;
        final float[] vertices;
        final int[] indices,sourcePosition;
        final int[][] ids;
        final float[][] influences;
        final SourceMeshSkinning cpu;
        final SourceSkinGpu gpu;
        VertexBuffer output;
        Fixture(String weapon,String bone,List<BonesItem> metadata,Map<String,Bone> rig,Map<String,ObjectAnimation> animations,
                PolyMeshItem.Skinning weights,float[] vertices,int[] indices,int[] sourcePosition){
            this.weapon=weapon;this.bone=bone;this.metadata=metadata;this.rig=rig;this.animations=animations;
            this.weights=weights;this.vertices=vertices;this.indices=indices;this.sourcePosition=sourcePosition;
            ids=new int[weights.weights.size()][];influences=new float[ids.length][];
            for(int i=0;i<ids.length;i++){
                var row=weights.weights.get(i);ids[i]=new int[row.size()];influences[i]=new float[row.size()];
                for(int j=0;j<row.size();j++){ids[i][j]=row.get(j).get(0).intValue();influences[i][j]=row.get(j).get(1);}
            }
            cpu=new SourceMeshSkinning(weights,ids.length,Arrays.stream(sourcePosition).boxed().toList());cpu.bind(bone,rig::get);
            gpu=cpu.createGpu(vertices,indices);
        }
        void close(){gpu.close();if(output!=null)output.close();}
    }
    private record Bytes(VertexFormat format,byte[] data) {}
    /** Force nonzero, distinct ranges so a restore-to-zero implementation cannot
     * accidentally pass the actual-driver restoration witness. */
    private static final class SsboSentinels implements AutoCloseable {
        final int generic=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING);
        final int[] old=new int[4],buffers=new int[4];final long[] starts=new long[4],sizes=new long[4];
        SsboSentinels(){
            int alignment=Math.max(16,GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_OFFSET_ALIGNMENT));
            for(int i=0;i<4;i++){old[i]=GL30.glGetIntegeri(GL43.GL_SHADER_STORAGE_BUFFER_BINDING,i);starts[i]=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_START,i);sizes[i]=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_SIZE,i);}
            for(int i=0;i<4;i++){buffers[i]=GL15.glGenBuffers();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,buffers[i]);GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER,(long)alignment*8,GL15.GL_DYNAMIC_DRAW);GL30.glBindBufferRange(GL43.GL_SHADER_STORAGE_BUFFER,i,buffers[i],(long)alignment*(i+1),(long)alignment*2);}
            GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,buffers[0]);
        }
        public void close(){
            for(int i=0;i<4;i++){if(old[i]!=0&&sizes[i]>0)GL30.glBindBufferRange(GL43.GL_SHADER_STORAGE_BUFFER,i,old[i],starts[i],sizes[i]);else GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,i,old[i]);}
            GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,generic);for(int buffer:buffers)if(buffer!=0)GL15.glDeleteBuffers(buffer);
        }
    }
    private GpuSkinClientSmoke(){}
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.gpuSkinClientSmoke");}
    private static boolean iris(){return Boolean.getBoolean("destiny2mod.gpuSkinSmokeIris");}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("GPU skin fixture: "+why);}
    private static Object callStatic(String type,String name)throws Exception{return Class.forName(type).getMethod(name).invoke(null);}
    private static void call(Object owner,String name,Class<?> type,Object value)throws Exception{var m=owner.getClass().getMethod(name,type);m.setAccessible(true);m.invoke(owner,value);}
    private static String sha(byte[] value)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value));}
    private static void configure(Minecraft mc)throws Exception{
        Path game=mc.gameDirectory.toPath().toRealPath();check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/fallen-client-smoke").toRealPath()),"disposable directory only");
        String label=System.getProperty("destiny2mod.gpuSkinLabel",iris()?"photon":"vanilla");check(label.matches("[a-zA-Z0-9_-]+"),"bounded label");
        output=game.resolve("gpu-skin-runtime/"+label);Files.createDirectories(output);
        Object config;
        try{config=callStatic("net.irisshaders.iris.Iris","getIrisConfig");}catch(ClassNotFoundException absent){check(!iris(),"Iris present");return;}
        var field=config.getClass().getDeclaredField("propertiesPath");field.setAccessible(true);Path path=((Path)field.get(config)).toRealPath();
        check(path.equals(game.resolve("config/iris.properties").toRealPath()),"developer Iris config");CONFIG.put(path,Files.readAllBytes(path));
        if(iris()){
            Path user=Path.of("E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/shaderpacks");byte[] pack=Files.readAllBytes(user.resolve(PACK));
            Files.createDirectories(game.resolve("shaderpacks"));Files.write(game.resolve("shaderpacks/"+PACK),pack);
            RECEIPT.addProperty("actual_shaderpack",PACK);RECEIPT.addProperty("actual_shaderpack_sha256",sha(pack));
            Path settings=game.resolve("shaderpacks/"+PACK+".txt");CONFIG.put(settings,Files.exists(settings)?Files.readAllBytes(settings):null);
            var properties=new Properties();if(Files.isRegularFile(user.resolve(PACK+".txt")))properties.load(new ByteArrayInputStream(Files.readAllBytes(user.resolve(PACK+".txt"))));
            for(String option:new String[]{"TAA","NORMAL_MAPPING","SPECULAR_MAPPING","POM"})properties.setProperty(option,"true");
            var bytes=new ByteArrayOutputStream();properties.store(bytes,"Disposable GPU skin witness, user configuration read-only");Files.write(settings,bytes.toByteArray());
            RECEIPT.add("actual_shaderpack_options",new Gson().toJsonTree(properties));call(config,"setShaderPackName",String.class,PACK);
        }
        call(config,"setShadersEnabled",boolean.class,iris());config.getClass().getMethod("save").invoke(config);callStatic("net.irisshaders.iris.Iris","reload");
        check(MeshShaders.isIrisShaderPackInUse()==iris(),"requested pipeline active");
        if(iris())check(!(boolean)callStatic("net.irisshaders.iris.Iris","isFallback"),"Photon not fallback");
    }
    private static void restore()throws Exception{
        for(var entry:CONFIG.entrySet())if(entry.getValue()==null)Files.deleteIfExists(entry.getKey());else Files.write(entry.getKey(),entry.getValue());
        if(!CONFIG.isEmpty())callStatic("net.irisshaders.iris.Iris","reload");
        for(var entry:CONFIG.entrySet()){
            if(entry.getValue()==null)Files.deleteIfExists(entry.getKey());else Files.write(entry.getKey(),entry.getValue());
            check(entry.getValue()==null?!Files.exists(entry.getKey()):Arrays.equals(entry.getValue(),Files.readAllBytes(entry.getKey())),"exact configuration restore");
        }
        RECEIPT.addProperty("disposable_configuration_restored_exactly",true);
    }
    private static Map<String,Bone> rig(List<BonesItem> rows){
        var rig=new LinkedHashMap<String,Bone>();for(var row:rows)rig.put(row.getName(),new Bone(row.getName(),null));
        for(var row:rows)rig.get(row.getName()).parent(rig.get(row.getParent()));reset(rows,rig);return rig;
    }
    private static void reset(List<BonesItem> rows,Map<String,Bone> rig){
        var metadata=new HashMap<String,BonesItem>();for(var row:rows)metadata.put(row.getName(),row);
        for(var row:rows){
            var b=rig.get(row.getName());var p=row.getPivot();var parent=metadata.get(row.getParent());var pp=parent==null?null:parent.getPivot();
            b.setPos(p.get(0)-(pp==null?0:pp.get(0)),(pp==null?24:pp.get(1))-p.get(1),p.get(2)-(pp==null?0:pp.get(2)));
            var rotation=row.getRotation();b.xRot=rotation==null?0:(float)Math.toRadians(rotation.get(0));b.yRot=rotation==null?0:(float)Math.toRadians(rotation.get(1));b.zRot=rotation==null?0:(float)Math.toRadians(rotation.get(2));
            b.offsetX=b.offsetY=b.offsetZ=0;b.xScale=b.yScale=b.zScale=1;b.additionalQuaternion.identity();
        }
    }
    private static Fixture mesh(String weapon,List<BonesItem> rows,Map<String,Bone> rig,Map<String,ObjectAnimation> animations,BonesItem row){
        var mesh=row.getPolyMesh();var dedup=new LinkedHashMap<List<Integer>,Integer>();var vertices=new ArrayList<float[]>();var source=new ArrayList<Integer>();var indices=new ArrayList<Integer>();
        for(var poly:mesh.getPolys()){
            var corners=new ArrayList<Integer>();
            for(var c:poly){
                var key=List.of(c.get(0),c.get(1),c.get(2));Integer id=dedup.get(key);
                if(id==null){
                    var p=mesh.getPositions().get(c.get(0));var n=mesh.getNormals().get(c.get(1));var uv=mesh.getUvs().get(c.get(2));var pivot=row.getPivot();
                    check(pivot.get(0)==0&&pivot.get(1)==0&&pivot.get(2)==0,"neutral weighted host");
                    id=vertices.size();vertices.add(new float[]{p.get(0),-p.get(1),p.get(2),uv.get(0),uv.get(1),n.get(0),-n.get(1),n.get(2)});source.add(c.get(0));dedup.put(key,id);
                }
                if(corners.isEmpty()||!corners.getLast().equals(id))corners.add(id);
            }
            if(corners.size()>1&&corners.getFirst().equals(corners.getLast()))corners.removeLast();
            if(corners.size()<3||new HashSet<>(corners).size()!=corners.size())continue;
            for(int i=1;i+1<corners.size();i++){indices.add(corners.getFirst());indices.add(corners.get(i));indices.add(corners.get(i+1));}
        }
        float[] data=new float[vertices.size()*8];for(int i=0;i<vertices.size();i++)System.arraycopy(vertices.get(i),0,data,i*8,8);
        return new Fixture(weapon,row.getName(),rows,rig,animations,mesh.getSkinning(),data,indices.stream().mapToInt(Integer::intValue).toArray(),source.stream().mapToInt(Integer::intValue).toArray());
    }
    private static List<Float> inverse(float x,float y,float z){return List.of(1f,0f,0f,0f,0f,1f,0f,0f,0f,0f,1f,0f,-x,-y,-z,1f);}
    private static Fixture synthetic(boolean odd){
        var root=new Bone("root",null);root.setPos(0,24,0);var rig=new LinkedHashMap<String,Bone>();rig.put("root",root);
        var skin=new PolyMeshItem.Skinning();skin.schema=1;skin.space="json_model_pixels";skin.bind_axes="flat_object_bind_axes";skin.bones=new ArrayList<>();skin.inverse_bind=new ArrayList<>();
        for(int i=0;i<16;i++){String name="joint"+i;var bone=new Bone(name,root);bone.setPos(i,0,0);rig.put(name,bone);skin.bones.add(name);skin.inverse_bind.add(inverse(i,0,0));}
        var sixteen=new ArrayList<List<Float>>();for(int i=0;i<16;i++)sixteen.add(List.of((float)i,1f/16));
        skin.weights=List.of(List.of(List.of(0f,1f)),List.of(List.of(0f,.25f),List.of(1f,.75f)),sixteen);
        float[] vertices={-8,-6,2,0,0,.3f,.4f,.8660254f, 10,-6,3,1,0,-.9f,.1f,.42426407f, 0,11,5,.3f,1,0,1,0, -8,-6,2,1,1,.3f,.4f,.8660254f};
        return new Fixture("synthetic","root",List.of(),rig,Map.of(),skin,vertices,odd?new int[]{0,1,2}:new int[]{0,1,2,3,2,1},new int[]{0,1,2,0});
    }
    private static void prepare(Minecraft mc)throws Exception{
        check(SourceSkinGpu.supported(),"actual GL 4.3 GPU compute available");
        var synthetic=synthetic(false);TESTS.add(new TestCase("synthetic-bind",synthetic,0,null,0,false));
        TESTS.add(new TestCase("synthetic-mixed-nonuniform",synthetic,1,null,0,false));TESTS.add(new TestCase("synthetic-root-cancellation",synthetic,2,null,0,false));
        TESTS.add(new TestCase("synthetic-sixteen-influences-and-UV-split",synthetic,3,null,0,true));
        TESTS.add(new TestCase("synthetic-odd-triangle-and-vflip",synthetic(true),3,null,0,true));
        var sourceHashes=new JsonObject();
        for(String weapon:BOWS){
            byte[] bytes;try(var in=mc.getResourceManager().open(ResourceLocation.fromNamespaceAndPath("destiny2_gunpack","geo_models/gun/"+weapon+"_geo.json"))){bytes=in.readAllBytes();}
            sourceHashes.addProperty(weapon+"_geo.json",sha(bytes));var model=ClientAssetsManager.GSON.fromJson(new String(bytes,java.nio.charset.StandardCharsets.UTF_8),BedrockModelPOJO.class);
            var rows=model.getGeometryModelNew().getBones();var actual=rig(rows);var file=ClientAssetsManager.INSTANCE.getBedrockAnimations(ResourceLocation.fromNamespaceAndPath("destiny2_gunpack",weapon));
            check(file!=null,"current display animation exists "+weapon);var animations=new LinkedHashMap<String,ObjectAnimation>();for(var animation:file)animations.put(animation.name,new ObjectAnimation(animation));
            check(animations.containsKey("draw")&&animations.containsKey("shoot"),"actual bow draw/shoot clip names present before executing witnesses");
            for(var row:rows)if(row.getPolyMesh()!=null&&row.getPolyMesh().getSkinning()!=null){
                var fixture=mesh(weapon,rows,actual,animations,row);
                TESTS.add(new TestCase(weapon+"/"+row.getName()+"/bind",fixture,0,null,0,false));
                TESTS.add(new TestCase(weapon+"/"+row.getName()+"/draw@0.35",fixture,4,"draw",.35f,false));
                TESTS.add(new TestCase(weapon+"/"+row.getName()+"/shoot@0.15",fixture,4,"shoot",.15f,false));
                TESTS.add(new TestCase(weapon+"/"+row.getName()+"/draw@0.65-vflip",fixture,4,"draw",.65f,true));
            }
        }
        RECEIPT.add("actual_current_source_model_sha256",sourceHashes);RECEIPT.addProperty("actual_gpu_vendor",GL11.glGetString(GL11.GL_VENDOR));RECEIPT.addProperty("actual_gpu_renderer",GL11.glGetString(GL11.GL_RENDERER));RECEIPT.addProperty("actual_gl_version",GL11.glGetString(GL11.GL_VERSION));
        restBaseline=SourceSkinGpu.restUploads;paletteBaseline=SourceSkinGpu.paletteUploads;dispatchBaseline=SourceSkinGpu.dispatches;
    }
    private static void pose(TestCase test)throws Exception{
        Fixture f=test.mesh;
        if(f.weapon.equals("synthetic")){
            var root=f.rig.get("root");root.offsetX=root.offsetY=root.offsetZ=0;root.xRot=root.yRot=root.zRot=0;root.xScale=root.yScale=root.zScale=1;
            for(int i=0;i<16;i++){var b=f.rig.get("joint"+i);b.offsetX=b.offsetY=b.offsetZ=0;b.xRot=b.yRot=b.zRot=0;b.xScale=b.yScale=b.zScale=1;}
            if(test.scenario>0){for(int i=0;i<16;i++){var b=f.rig.get("joint"+i);b.offsetX=.013f*i;b.offsetY=-.007f*i;b.zRot=.017f*i;b.xRot=-.009f*i;b.xScale=1+.01f*i;b.yScale=1-.007f*i;b.zScale=1+.005f*i;}}
            if(test.scenario==2){
                float[] before=new float[f.vertices.length],after=new float[f.vertices.length];f.cpu.deform(f.vertices,before);root.offsetX=1.17f;root.offsetY=-.35f;root.zRot=.73f;root.yRot=-.21f;root.xScale=root.yScale=root.zScale=1.4f;f.cpu.deform(f.vertices,after);
                double max=0;for(int i=0;i<before.length;i++)max=Math.max(max,Math.abs(before[i]-after[i]));check(max<2e-4,"CPU root cancellation invariant "+max);
            }
        }else{
            reset(f.metadata,f.rig);
            if(test.clip!=null){
                var animation=f.animations.get(test.clip);check(animation!=null,"actual source clip "+test.clip);
                var sampler=com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel.class.getDeclaredMethod("getBaseResult",float.class);sampler.setAccessible(true);
                for(var entry:animation.getChannels().entrySet()){
                    var b=f.rig.get(entry.getKey());if(b==null)continue;
                    for(var channel:entry.getValue()){
                        var value=(float[])sampler.invoke(channel,test.time);
                        switch(channel.type){
                            case TRANSLATION->{b.offsetX=value[0];b.offsetY=-value[1];b.offsetZ=value[2];}
                            case ROTATION->{if(value.length==4)b.additionalQuaternion.set(value[0],value[1],value[2],value[3]);else com.atlanticpho.destiny2mod.util.math.MathUtil.toQuaternion(value[0],value[1],value[2],b.additionalQuaternion);}
                            case SCALE->{b.xScale=value[0];b.yScale=value[1];b.zScale=value[2];}
                        }
                    }
                }
            }
        }
    }
    private static Bytes reference(Fixture mesh,float[] geometry,Matrix4f pose,Matrix3f normal,boolean invert,VertexBuffer upload){
        try(var memory=new ByteBufferBuilder(Math.max(256,mesh.indices.length*64))){
            var builder=new BufferBuilder(memory,VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.NEW_ENTITY);
            for(int index:mesh.indices){
                int o=index*8;var p=new Vector3f(geometry[o]/16,geometry[o+1]/16,geometry[o+2]/16);pose.transformPosition(p);
                var n=new Vector3f(geometry[o+5],geometry[o+6],geometry[o+7]);normal.transform(n);
                builder.addVertex(p.x,p.y,p.z).setColor(.31f,.58f,.83f,.73f).setUv(mesh.vertices[o+3],invert?1-mesh.vertices[o+4]:mesh.vertices[o+4])
                    .setOverlay(0x120034).setLight(0x7000c0).setNormal(n.x,n.y,n.z);
            }
            try(var data=builder.buildOrThrow()){
                byte[] bytes=new byte[data.vertexBuffer().remaining()];data.vertexBuffer().duplicate().get(bytes);
                if(upload!=null){upload.bind();try{upload.upload(data);}finally{VertexBuffer.unbind();}}
                return new Bytes(data.drawState().format(),bytes);
            }
        }
    }
    private static byte[] read(VertexBuffer buffer,int size){
        int previous=GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER);var bytes=MemoryUtil.memAlloc(size);
        try{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,((VertexBufferAccessor)buffer).destiny2mod$vertexBufferId());GL15.glGetBufferSubData(GL31.GL_COPY_READ_BUFFER,0,bytes);byte[] result=new byte[size];bytes.get(result);readbacks++;return result;}
        finally{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,previous);MemoryUtil.memFree(bytes);}
    }
    private static double angle(byte[] a,byte[] b,int offset){
        double dot=0,aa=0,bb=0;for(int c=0;c<3;c++){double x=a[offset+c],y=b[offset+c];dot+=x*y;aa+=x*x;bb+=y*y;}
        if(aa==0||bb==0)return aa==bb?0:180;
        return Math.toDegrees(Math.acos(Math.clamp(dot/Math.sqrt(aa*bb),-1d,1d)));
    }
    private static JsonObject compare(Bytes reference,byte[] actual,int corners){
        var format=reference.format;int stride=format.getVertexSize();var map=format.getElementMapping();int position=format.getOffset(map.get("Position")),normal=format.getOffset(map.get("Normal")),uv=format.getOffset(map.get("UV0"));
        int mid=map.containsKey("mc_midTexCoord")?format.getOffset(map.get("mc_midTexCoord")):-1,tangent=map.containsKey("at_tangent")?format.getOffset(map.get("at_tangent")):-1;
        boolean[] mutable=new boolean[stride],attribute=new boolean[stride];for(var element:map.values()){int offset=format.getOffset(element);for(int c=0;c<element.byteSize();c++)attribute[offset+c]=true;}
        for(int c=0;c<12;c++)mutable[position+c]=true;for(int c=0;c<3;c++)mutable[normal+c]=true;for(int c=0;c<8;c++)mutable[uv+c]=true;
        if(mid>=0){for(int c=0;c<8;c++)mutable[mid+c]=true;for(int c=0;c<4;c++)mutable[tangent+c]=true;}
        var expected=ByteBuffer.wrap(reference.data).order(ByteOrder.nativeOrder());var got=ByteBuffer.wrap(actual).order(ByteOrder.nativeOrder());
        double maxPosition=0,maxUv=0,maxMid=0,maxNormalAngle=0,maxTangentAngle=0;int normalDelta=0,tangentDelta=0,immutableMismatch=0,handedness=0,validUvHandedness=0;
        for(int i=0;i<corners;i++){
            int base=i*stride;
            for(int c=0;c<3;c++){float e=expected.getFloat(base+position+c*4),g=got.getFloat(base+position+c*4);check(Float.isFinite(g),"finite GPU position");maxPosition=Math.max(maxPosition,Math.abs((double)e-g));normalDelta=Math.max(normalDelta,Math.abs(reference.data[base+normal+c]-actual[base+normal+c]));}
            maxNormalAngle=Math.max(maxNormalAngle,angle(reference.data,actual,base+normal));
            for(int c=0;c<2;c++)maxUv=Math.max(maxUv,Math.abs((double)expected.getFloat(base+uv+c*4)-got.getFloat(base+uv+c*4)));
            for(int c=0;c<stride;c++)if(attribute[c]&&!mutable[c]&&reference.data[base+c]!=actual[base+c])immutableMismatch++;
            if(mid>=0){
                for(int c=0;c<2;c++)maxMid=Math.max(maxMid,Math.abs((double)expected.getFloat(base+mid+c*4)-got.getFloat(base+mid+c*4)));
                for(int c=0;c<3;c++)tangentDelta=Math.max(tangentDelta,Math.abs(reference.data[base+tangent+c]-actual[base+tangent+c]));
                maxTangentAngle=Math.max(maxTangentAngle,angle(reference.data,actual,base+tangent));
                if(reference.data[base+tangent+3]!=actual[base+tangent+3]){
                    handedness++;int tri=(i/3)*3*stride;float u0=expected.getFloat(tri+uv),v0=expected.getFloat(tri+uv+4),u1=expected.getFloat(tri+stride+uv),v1=expected.getFloat(tri+stride+uv+4),u2=expected.getFloat(tri+2*stride+uv),v2=expected.getFloat(tri+2*stride+uv+4);
                    if((u1-u0)*(v2-v0)-(u2-u0)*(v1-v0)!=0)validUvHandedness++;
                }
            }
        }
        var result=new JsonObject();result.addProperty("actual_vertex_stride",stride);result.addProperty("actual_corners",corners);result.addProperty("position_absolute_error_max",maxPosition);result.addProperty("packed_normal_component_error_max",normalDelta);result.addProperty("normal_direction_error_degrees_max",maxNormalAngle);result.addProperty("uv_absolute_error_max",maxUv);result.addProperty("midpoint_absolute_error_max",maxMid);result.addProperty("packed_tangent_component_error_max",tangentDelta);result.addProperty("tangent_direction_error_degrees_max",maxTangentAngle);result.addProperty("tangent_handedness_mismatches",handedness);result.addProperty("nondegenerate_uv_handedness_mismatches",validUvHandedness);result.addProperty("immutable_attribute_byte_mismatches",immutableMismatch);result.addProperty("actual_Iris_tangent_reference",mid>=0);
        check(stride==(iris()?54:36),"actual requested standard/entity vertex ABI "+stride);check(maxPosition<.00005,"GPU positions equal CPU within float rounding "+maxPosition);check(normalDelta<=1,"packed normal at most one quantization unit "+normalDelta);check(maxNormalAngle<1.2,"normal direction limit "+maxNormalAngle);check(maxUv==0&&maxMid<.000001,"UV/midpoint contract");check(immutableMismatch==0,"color/light/overlay/entity attributes unchanged");check(validUvHandedness==0,"nondegenerate tangent handedness");check(maxTangentAngle<2.5,"tangent direction limit "+maxTangentAngle);
        return result;
    }
    private static JsonObject run(TestCase test)throws Exception{
        pose(test);Fixture f=test.mesh;float[] deformed=new float[f.vertices.length];f.cpu.deform(f.vertices,deformed);
        var pose=new Matrix4f().translation(.17f,-.31f,.54f).rotateXYZ(.23f,-.19f,.41f).scale(test.scenario==0?1:1.13f,test.scenario==0?1:.86f,test.scenario==0?1:1.07f);
        var normal=new Matrix3f(pose).invert().transpose();var expected=reference(f,deformed,pose,normal,test.invertV,null);
        boolean cold=f.output==null;if(cold){f.output=new VertexBuffer(VertexBuffer.Usage.STATIC);reference(f,f.vertices,new Matrix4f(),new Matrix3f(),false,f.output);}
        long rest=SourceSkinGpu.restUploads,palettes=SourceSkinGpu.paletteUploads,dispatches=SourceSkinGpu.dispatches;check(f.gpu.compatible(f.output),"GPU admits actual vertex format");
        try(var sentinels=f.weapon.equals("synthetic")?new SsboSentinels():null){
            int previousProgram=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM),generic=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING);int[] old=new int[4];long[] starts=new long[4],sizes=new long[4];
            for(int i=0;i<4;i++){old[i]=GL30.glGetIntegeri(GL43.GL_SHADER_STORAGE_BUFFER_BINDING,i);starts[i]=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_START,i);sizes[i]=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_SIZE,i);}
            f.gpu.update(f.output,f.cpu.captureGpuPalette(),pose,normal,test.invertV);
            check(GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)==previousProgram&&GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING)==generic,"GL program/generic SSBO restored");
            for(int i=0;i<4;i++)check(GL30.glGetIntegeri(GL43.GL_SHADER_STORAGE_BUFFER_BINDING,i)==old[i]&&GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_START,i)==starts[i]&&GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_SIZE,i)==sizes[i],"indexed SSBO range "+i+" restored");
        }
        var result=compare(expected,read(f.output,expected.data.length),f.indices.length);result.addProperty("name",test.name);result.addProperty("weapon",f.weapon);result.addProperty("source_mesh",f.bone);result.addProperty("source_positions",f.weights.weights.size());result.addProperty("source_palette_bones",f.weights.bones.size());result.addProperty("actual_gpu_dispatches",SourceSkinGpu.dispatches-dispatches);result.addProperty("actual_palette_uploads",SourceSkinGpu.paletteUploads-palettes);result.addProperty("actual_rest_uploads",SourceSkinGpu.restUploads-rest);result.addProperty("cold_output",cold);result.addProperty("state_restoration_verified",true);result.addProperty("nonzero_range_sentinels_used",f.weapon.equals("synthetic"));result.addProperty("status","PASS");
        check(SourceSkinGpu.dispatches==dispatches+1&&SourceSkinGpu.paletteUploads==palettes+1,"one actual compute/palette per pose");check(cold||SourceSkinGpu.restUploads==rest,"no rest reupload for animated pose");return result;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)public static void tick(ClientTickEvent.Post event){
        if(!enabled()||finished)return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(output==null)output=mc.gameDirectory.toPath().resolve("gpu-skin-runtime/error");
        try{
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null){check(++startup<2400,"startup deadline");return;}
            if(!prepared){configure(mc);prepare(mc);prepared=true;started=System.nanoTime();mc.setScreen(null);}
            check(System.nanoTime()-started<180_000_000_000L,"three minute numeric witness deadline");
        }catch(Throwable error){finish(mc,"FAIL",error);}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)public static void frame(RenderFrameEvent.Post event){
        if(!enabled()||finished||!prepared)return;var mc=Minecraft.getInstance();
        try{
            var result=run(TESTS.get(index));CASES.add(result);Destiny2Mod.LOGGER.info("[GpuSkinWitness] PASS {}",TESTS.get(index).name);index++;
            for(int error;(error=GL11.glGetError())!=GL11.GL_NO_ERROR;)glErrors++;
            check(glErrors==0,"no GL errors");if(index==TESTS.size())finish(mc,"PASS",null);
        }catch(Throwable error){finish(mc,"FAIL",error);}
    }
    private static void finish(Minecraft mc,String status,Throwable error){
        finished=true;if(error!=null){RECEIPT.addProperty("failure",error.toString());Destiny2Mod.LOGGER.error("[GpuSkinWitness] FAIL",error);}
        try{var unique=Collections.newSetFromMap(new IdentityHashMap<Fixture,Boolean>());for(var test:TESTS)if(unique.add(test.mesh))test.mesh.close();restore();}catch(Throwable failure){status="FAIL";RECEIPT.addProperty("cleanup_failure",failure.toString());}
        RECEIPT.addProperty("schema","actual_gpu_skin_vertex_contract_v1");RECEIPT.addProperty("status",status);RECEIPT.addProperty("actual_shaderpack_enabled",iris());RECEIPT.addProperty("gl_errors",glErrors);RECEIPT.addProperty("actual_test_only_vertex_readbacks",readbacks);RECEIPT.addProperty("production_vertex_readback_counter",SourceSkinGpu.verticesReadbacks);RECEIPT.addProperty("actual_rest_uploads",SourceSkinGpu.restUploads-restBaseline);RECEIPT.addProperty("actual_palette_uploads",SourceSkinGpu.paletteUploads-paletteBaseline);RECEIPT.addProperty("actual_compute_dispatches",SourceSkinGpu.dispatches-dispatchBaseline);RECEIPT.addProperty("planned_cases",TESTS.size());RECEIPT.add("cases",CASES);RECEIPT.addProperty("user_configuration_modified",false);RECEIPT.addProperty("TAA_disabled_to_hide_defect",false);RECEIPT.addProperty("old_export_used",false);RECEIPT.addProperty("boundary","Actual GL compute output compared with current CPU deform plus MC/Iris BufferBuilder; tests use GPU readback deliberately. This does not claim final pixels, full action-state playback, FPS or ghosting equivalence.");
        try{Files.createDirectories(output);Files.writeString(output.resolve("acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(RECEIPT));}catch(Throwable write){Destiny2Mod.LOGGER.error("[GpuSkinWitness] receipt",write);}Destiny2Mod.LOGGER.info("[GpuSkinWitness] {} cases={}",status,CASES.size());mc.stop();
    }
}
