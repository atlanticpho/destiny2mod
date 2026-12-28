package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.render.MeshRenderTypes;
import com.atlanticpho.destiny2mod.client.render.ResidentEntityShader;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.VertexBuffer;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL20;

/** Test-only, opt-in readback of the program used by the actual resident draw.
 * At most four cutout and four eyes draws, outside the measured 120-frame segment.
 * Never binds a program, uploads a uniform, changes matrices or queries in hot frames.
 */
public final class ResidentEntityUniformAudit {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.residentEntityUniformAudit");
    private static final int PER_SHADER=4;
    private record Bone(String name,Matrix4f pose,Matrix3f normal,float[] vertices){}
    private record Expected(VertexBuffer buffer,Bone bone,boolean emission,boolean preparedSkin,
                            Matrix4f enqueuedPose,Matrix3f enqueuedNormal){}
    private static final ArrayDeque<Bone> BONES=new ArrayDeque<>();
    private static final IdentityHashMap<Object,ArrayList<Expected>> QUEUED=new IdentityHashMap<>();
    private static final LinkedHashSet<String> RESERVED=new LinkedHashSet<>();
    private static final JsonArray SAMPLES=new JsonArray(),ERRORS=new JsonArray();
    private static int cutoutSamples,eyesSamples,uniformQueries,locationQueries;
    private static boolean fileFailed;
    private ResidentEntityUniformAudit(){}
    private static boolean observing(){return ENABLED&&!HeldWeaponPerfWitness.measuring()&&SAMPLES.size()<2*PER_SHADER;}

    public static void boneBegin(String name,Matrix4f pose,Matrix3f normal,float[] vertices){
        if(observing())BONES.push(new Bone(name==null?"<unnamed>":name,new Matrix4f(pose),new Matrix3f(normal),vertices));
    }
    public static void boneEnd(){
        // A final sample may exhaust the budget inside compile; still balance its scope.
        if(ENABLED&&!HeldWeaponPerfWitness.measuring()&&!BONES.isEmpty())BONES.pop();
    }
    public static void enqueue(Object owner,VertexBuffer buffer,RenderType type,Matrix4f pose,Matrix3f normal,boolean emission,boolean preparedSkin){
        if(!observing()||!MeshRenderTypes.residentSupported(type,emission))return;
        var bone=BONES.peek();if(bone==null)return;
        int collected=emission?eyesSamples:cutoutSamples;
        if(collected>=PER_SHADER)return;
        String prefix=emission?"eyes:":"cutout:";
        if(RESERVED.stream().filter(key->key.startsWith(prefix)).count()>=PER_SHADER)return;
        String key=prefix+bone.name;
        if(RESERVED.contains(key)||RESERVED.size()>=2*PER_SHADER)return;
        RESERVED.add(key);
        QUEUED.computeIfAbsent(owner,ignored->new ArrayList<>()).add(new Expected(buffer,bone,emission,preparedSkin,new Matrix4f(pose),new Matrix3f(normal)));
    }
    public static void afterDraw(Object owner,VertexBuffer buffer,ShaderInstance shader){
        if(!observing())return;
        var queue=QUEUED.get(owner);if(queue==null)return;
        Expected chosen=null;
        for(int i=0;i<queue.size();i++)if(queue.get(i).buffer==buffer){chosen=queue.remove(i);break;}
        if(queue.isEmpty())QUEUED.remove(owner);
        if(chosen==null)return;
        var sample=new JsonObject();sample.addProperty("bone",chosen.bone.name);
        sample.addProperty("phase",chosen.emission?"eyes":"cutout");
        sample.addProperty("prepared_gpu_skin",chosen.preparedSkin);
        sample.addProperty("queried_after_actual_drawWithShader",true);
        sample.addProperty("outside_measured_120_frames",!HeldWeaponPerfWitness.measuring());
        sample.addProperty("shader_class",shader==null?null:shader.getClass().getName());
        try{
            if(!(shader instanceof ResidentEntityShader))throw new IllegalStateException("Actual draw did not use ResidentEntityShader");
            sample.addProperty("shader_name",shader.getName());sample.addProperty("program",shader.getId());
            Matrix4f expectedPose=chosen.preparedSkin?new Matrix4f():chosen.bone.pose;
            Matrix3f expectedNormal=chosen.preparedSkin?new Matrix3f():chosen.bone.normal;
            float[] expectedPoseValues=expectedPose.get(new float[16]),expectedNormalValues=expectedNormal.get(new float[9]);
            sample.add("source_bone_pose",array(chosen.bone.pose.get(new float[16])));
            sample.add("source_bone_normal",array(chosen.bone.normal.get(new float[9])));
            sample.add("expected_gpu_MeshPose",array(expectedPoseValues));sample.add("expected_gpu_MeshNormal",array(expectedNormalValues));
            double enqueuePoseError=difference(expectedPoseValues,chosen.enqueuedPose.get(new float[16]));
            double enqueueNormalError=difference(expectedNormalValues,chosen.enqueuedNormal.get(new float[9]));
            sample.addProperty("enqueue_vs_source_pose_max_error",enqueuePoseError);sample.addProperty("enqueue_vs_source_normal_max_error",enqueueNormalError);
            require(enqueuePoseError<=1e-6&&enqueueNormalError<=1e-6,"Enqueued matrices differ from the source bone contract");
            float[] actualPose=uniform(shader,"MeshPose",16,false),actualNormal=uniform(shader,"MeshNormal",9,chosen.emission);
            sample.add("actual_gpu_MeshPose",array(actualPose));
            double poseError=difference(expectedPoseValues,actualPose);sample.addProperty("gpu_MeshPose_max_absolute_error",poseError);
            require(poseError<=1e-6,"GPU MeshPose differs from actual source bone input");
            if(actualNormal==null){sample.addProperty("MeshNormal_optimized_out_unused_by_eyes",true);}
            else{
                sample.add("actual_gpu_MeshNormal",array(actualNormal));
                double normalError=difference(expectedNormalValues,actualNormal);sample.addProperty("gpu_MeshNormal_max_absolute_error",normalError);
                require(normalError<=1e-6,"GPU MeshNormal differs from actual source bone input");
            }
            if(!chosen.emission&&!chosen.preparedSkin){
                float[] light0=uniform(shader,"Light0_Direction",3,false),light1=uniform(shader,"Light1_Direction",3,false);
                sample.add("actual_gpu_Light0_Direction",array(light0));sample.add("actual_gpu_Light1_Direction",array(light1));
                sample.add("actual_source_normal_diffuse_comparison",lighting(chosen.bone.vertices,expectedNormal,light0,light1));
            }
            sample.addProperty("status","PASS");
        }catch(RuntimeException failure){
            sample.addProperty("status","FAIL");sample.addProperty("error",failure.toString());ERRORS.add(failure.toString());
        }
        SAMPLES.add(sample);if(chosen.emission)eyesSamples++;else cutoutSamples++;
        write();
    }
    private static float[] uniform(ShaderInstance shader,String name,int count,boolean unusedAllowed){
        locationQueries++;int location=GL20.glGetUniformLocation(shader.getId(),name);
        if(location<0){if(unusedAllowed)return null;throw new IllegalStateException("Missing active GPU uniform "+name);}
        float[] values=new float[count];uniformQueries++;GL20.glGetUniformfv(shader.getId(),location,values);return values;
    }
    private static JsonObject lighting(float[] vertices,Matrix3f matrix,float[] light0,float[] light1){
        var result=new JsonObject();long count=0;double sumRaw=0,sumNormalized=0,maxRaw=0,maxNormalized=0;
        for(int offset=0;offset+7<vertices.length;offset+=8){
            double x=vertices[offset+5],y=vertices[offset+6],z=vertices[offset+7];
            double[] cpu=transform(matrix,x,y,z);for(int i=0;i<3;i++)cpu[i]=quantize(cpu[i]);
            double[] resident=transform(matrix,quantize(x),quantize(y),quantize(z));
            double cpuLight=light(cpu,light0,light1),rawLight=light(resident,light0,light1);
            double size=Math.sqrt(resident[0]*resident[0]+resident[1]*resident[1]+resident[2]*resident[2]);
            double normalizedLight=size>0?light(new double[]{resident[0]/size,resident[1]/size,resident[2]/size},light0,light1):rawLight;
            double rawError=Math.abs(rawLight-cpuLight),normalizedError=Math.abs(normalizedLight-cpuLight);
            maxRaw=Math.max(maxRaw,rawError);maxNormalized=Math.max(maxNormalized,normalizedError);sumRaw+=rawError;sumNormalized+=normalizedError;count++;
        }
        result.addProperty("source_unique_corner_vertices",count);
        result.addProperty("without_normalize_max_absolute_diffuse_error",maxRaw);result.addProperty("without_normalize_mean_absolute_diffuse_error",sumRaw/Math.max(1,count));
        result.addProperty("with_normalize_max_absolute_diffuse_error",maxNormalized);result.addProperty("with_normalize_mean_absolute_diffuse_error",sumNormalized/Math.max(1,count));
        result.addProperty("boundary","CPU lighting arithmetic using actual GPU light directions and the same source bone normal matrix. Source normals are SNORM8-quantized before the resident transform and after the reference CPU transform. This is not a fragment or screenshot comparison.");
        return result;
    }
    private static double[] transform(Matrix3f m,double x,double y,double z){return new double[]{m.m00()*x+m.m10()*y+m.m20()*z,m.m01()*x+m.m11()*y+m.m21()*z,m.m02()*x+m.m12()*y+m.m22()*z};}
    private static double quantize(double value){return (int)(Math.max(-1,Math.min(1,value))*127)/127.0;}
    private static double light(double[] normal,float[] a,float[] b){return Math.min(1,0.4+0.6*(Math.max(0,normal[0]*a[0]+normal[1]*a[1]+normal[2]*a[2])+Math.max(0,normal[0]*b[0]+normal[1]*b[1]+normal[2]*b[2])));}
    private static double difference(float[] a,float[] b){double maximum=0;for(int i=0;i<a.length;i++){double delta=Math.abs((double)a[i]-b[i]);if(!Double.isFinite(delta))return Double.POSITIVE_INFINITY;maximum=Math.max(maximum,delta);}return maximum;}
    private static JsonArray array(float[] values){var result=new JsonArray();for(float value:values){if(Float.isFinite(value))result.add(value);else result.add(Float.toString(value));}return result;}
    private static void require(boolean condition,String reason){if(!condition)throw new IllegalStateException(reason);}
    private static void write(){
        if(fileFailed)return;
        var result=new JsonObject();result.addProperty("schema",1);result.addProperty("status",ERRORS.isEmpty()?"PASS":"FAIL");
        result.addProperty("opt_in_property","destiny2mod.residentEntityUniformAudit");result.addProperty("outside_measured_120_frames",true);
        result.addProperty("maximum_actual_draw_samples",2*PER_SHADER);result.addProperty("cutout_samples",cutoutSamples);result.addProperty("eyes_samples",eyesSamples);
        result.addProperty("gpu_uniform_value_queries",uniformQueries);result.addProperty("gpu_uniform_location_queries",locationQueries);
        result.addProperty("diagnostic_sampling_complete",cutoutSamples==PER_SHADER&&eyesSamples==PER_SHADER);
        result.addProperty("production_render_state_changed",false);result.add("samples",SAMPLES.deepCopy());result.add("errors",ERRORS.deepCopy());
        String label=System.getProperty("destiny2mod.heldWeaponPerfLabel","current");
        require(label.matches("[a-zA-Z0-9_-]+"),"Unsafe output label");
        var output=Minecraft.getInstance().gameDirectory.toPath().resolve("held-weapon-perf-runtime").resolve(label).resolve("resident-entity-uniform-audit.json");
        try{Files.createDirectories(output.getParent());Files.writeString(output,new GsonBuilder().setPrettyPrinting().create().toJson(result)+"\n");}
        catch(IOException failure){fileFailed=true;throw new IllegalStateException("Cannot write resident uniform audit receipt",failure);}
    }
}
