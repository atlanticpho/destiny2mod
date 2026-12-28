package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.mojang.blaze3d.vertex.MeshData;
import com.google.gson.*;
import java.lang.reflect.*;
import java.nio.ByteOrder;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

/** Development-only observer. Matches the production queue to the actual
 * submitted vertex buffer; never replaces geometry, inputs, time or shaders. */
public final class SourceMaterialDeliveryWitness {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String,JsonObject> PHASES=new LinkedHashMap<>();
    private static final Map<String,Integer> PROBES=new HashMap<>();
    private static final Map<String,JsonObject> MASK_PHASES=new LinkedHashMap<>();
    private static final Map<String,Integer> MASK_PROBES=new HashMap<>();
    private static final Map<String,Method> ACCESSORS=new HashMap<>();
    private static Field queue;
    private static Method beginPixels,changedPixels;
    private static long matched,transitions,changed;
    private static float minimum=Float.POSITIVE_INFINITY,maximum=Float.NEGATIVE_INFINITY,maximumVertexDelta;
    private static float[] firstVertices;
    private static boolean adsSeen;
    private static int glErrors;
    private static Object pixelProbe;
    private static String probePhase;
    private static JsonObject probeRow;
    private static boolean maskProbe,maskAdsSeen;
    private static long maskDraws,maskPixels;
    private static float maskMinimum=Float.POSITIVE_INFINITY,maskMaximum=Float.NEGATIVE_INFINITY;

    private static boolean active(){return Boolean.getBoolean("destiny2mod.sourceMaterialDeliveryWitness");}
    private static Object value(Object record,String name)throws Exception{
        var method=ACCESSORS.get(name);
        if(method==null){method=record.getClass().getDeclaredMethod(name);method.setAccessible(true);ACCESSORS.put(name,method);}
        return method.invoke(record);
    }
    @SuppressWarnings("unchecked")
    public static void before(MeshData mesh){
        if(!active())return;
        try{
            if(queue==null){queue=NativeLensRenderer.class.getDeclaredField("QUEUE");queue.setAccessible(true);}
            for(Object draw:(List<?>)queue.get(null)){
                var layer=(NativeLensRenderer.Layer)value(draw,"layer");
                if(!Set.of("80CFBA18","80CF605B").contains(layer.material))continue;
                var vertices=(float[])value(draw,"vertices");var indices=(int[])value(draw,"indices");
                if(mesh.drawState().vertexCount()!=indices.length)continue;
                var pose=(Matrix4f)value(draw,"pose");var bytes=mesh.vertexBuffer().duplicate().order(ByteOrder.nativeOrder());
                int stride=mesh.drawState().format().getVertexSize();boolean same=true;
                for(int n=0;n<indices.length&&same;n++){
                    int k=indices[n]*8;var p=pose.transformPosition(new Vector3f(vertices[k]/16,vertices[k+1]/16,vertices[k+2]/16));
                    for(int axis=0;axis<3;axis++)same&=Math.abs(bytes.getFloat(n*stride+axis*4)-p.get(axis))<.00002f;
                }
                if(!same)continue;
                if("80CF605B".equals(layer.material)){
                    if(layer.gear_variant!=57)throw new AssertionError("Unexpected admitted source mask program");
                    var objects=(Map<String,float[]>)value(draw,"objects");
                    var direction=objects.get("50BC8D0A");if(direction==null)throw new AssertionError("Missing consumed original actor direction");
                    float aim=(float)value(draw,"aim")/1000f;
                    maskDraws++;maskMinimum=Math.min(maskMinimum,direction[0]);maskMaximum=Math.max(maskMaximum,direction[0]);maskAdsSeen|=aim>.95f;
                    String phase=aim>.99f?"ads":aim<.01f?(maskAdsSeen?"released":"hip"):"transition";
                    if("transition".equals(phase)||MASK_PROBES.getOrDefault(phase,0)>=3||MASK_PHASES.containsKey(phase)&&MASK_PHASES.get(phase).get("changed_hdr_rgb_pixels").getAsLong()>0)return;
                    MASK_PROBES.merge(phase,1,Integer::sum);
                    var row=new JsonObject();row.addProperty("aim",aim);row.add("actual_50BC8D0A",JSON.toJsonTree(direction));
                    row.addProperty("actual_submitted_vertices",mesh.drawState().vertexCount());row.addProperty("unique_source_vertices",vertices.length/8);
                    row.addProperty("queue_matches_actual_vertex_buffer",true);row.addProperty("world_draw",(boolean)value(draw,"world"));
                    MASK_PHASES.put(phase,row);armPixels(row,true);return;
                }
                if(layer.vertex_deformation==null||layer.object_scope==null)throw new AssertionError("BA18 submitted without source deformation/scope");
                var objects=(Map<String,float[]>)value(draw,"objects");
                float input=objects.get("64590948")[0],aim=(float)value(draw,"aim")/1000f;
                if(!Float.isFinite(input))throw new AssertionError("Nonfinite original reticle input");
                minimum=Math.min(minimum,input);maximum=Math.max(maximum,input);matched++;
                if(firstVertices==null)firstVertices=vertices.clone();
                for(int k=0;k<vertices.length;k+=8)for(int axis=0;axis<3;axis++)maximumVertexDelta=Math.max(maximumVertexDelta,Math.abs(vertices[k+axis]-firstVertices[k+axis]));
                adsSeen|=aim>.95f;
                String phase=aim>.99f&&input>.99f?"ads":aim<.01f&&input<.01f?(adsSeen?"released":"hip"):"transition";
                if("transition".equals(phase)){transitions++;return;}
                if(PROBES.getOrDefault(phase,0)>=3||PHASES.containsKey(phase)&&PHASES.get(phase).get("changed_hdr_rgb_pixels").getAsLong()>0)return;
                PROBES.merge(phase,1,Integer::sum);
                var row=new JsonObject();row.addProperty("aim",aim);row.addProperty("original_64590948",input);
                row.addProperty("actual_submitted_vertices",mesh.drawState().vertexCount());row.addProperty("unique_source_vertices",vertices.length/8);
                row.addProperty("queue_matches_actual_vertex_buffer",true);row.addProperty("world_draw",(boolean)value(draw,"world"));
                row.add("actual_source_vertices",JSON.toJsonTree(vertices));row.add("scope_bindings",JSON.toJsonTree(objects));
                PHASES.put(phase,row);probePhase=phase;armPixels(row,false);return;
            }
        }catch(Exception error){throw new IllegalStateException("Material submitted draw witness",error);}
    }
    private static void armPixels(JsonObject row,boolean mask)throws Exception{
        probeRow=row;maskProbe=mask;
        if(beginPixels==null){var type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeBowPixelProbe");beginPixels=type.getDeclaredMethod("begin");beginPixels.setAccessible(true);changedPixels=type.getDeclaredMethod("changedRgbPixels");changedPixels.setAccessible(true);}
        pixelProbe=beginPixels.invoke(null);
    }
    public static void after(){
        if(!active()||pixelProbe==null)return;
        try{long pixels=(long)changedPixels.invoke(pixelProbe);if(maskProbe)maskPixels+=pixels;else changed+=pixels;probeRow.addProperty("changed_hdr_rgb_pixels",pixels);
            while(GL11.glGetError()!=GL11.GL_NO_ERROR)glErrors++;
        }catch(Exception error){throw new IllegalStateException(error);}finally{pixelProbe=null;probePhase=null;}
    }
    public static void finish(JsonObject row){
        if(!active())return;
        try{
            var iris=Class.forName("net.irisshaders.iris.Iris");boolean enabled=(boolean)iris.getMethod("isPackInUseQuick").invoke(null);
            String pack=String.valueOf(iris.getMethod("getCurrentPackName").invoke(null));
            row.addProperty("actual_shaderpack_enabled",enabled);row.addProperty("actual_shaderpack_name",pack);
            if(!enabled||!pack.toLowerCase(Locale.ROOT).contains("photon"))throw new AssertionError("Expected actual Photon pipeline");
            if(row.get("weapon").getAsString().equals("weapon_3354242550")){
                var result=new JsonObject();result.addProperty("matched_production_draws",maskDraws);result.addProperty("changed_hdr_rgb_pixels",maskPixels);
                result.addProperty("actual_direction_x_min",maskMinimum);result.addProperty("actual_direction_x_max",maskMaximum);
                result.addProperty("injected_inputs",false);result.addProperty("gl_errors",glErrors);result.add("phases",JSON.toJsonTree(MASK_PHASES));
                result.addProperty("first_person_only",true);result.addProperty("third_person_multiplayer_validated",false);row.add("actual_605B_source_mask",result);
                Files.writeString(Minecraft.getInstance().gameDirectory.toPath().resolve("six-item-605b-draw-witness.json"),JSON.toJson(row));
                if(maskDraws==0||maskPixels==0||maskMaximum-maskMinimum<.00001f||glErrors!=0||!MASK_PHASES.keySet().containsAll(Set.of("hip","ads","released")))throw new AssertionError("Incomplete actual 605B source-mask lifecycle: "+result);
                return;
            }
            if(!row.get("weapon").getAsString().equals("weapon_4103414242"))return;
            var result=new JsonObject();result.addProperty("matched_production_draws",matched);result.addProperty("transition_draws",transitions);
            result.addProperty("original_input_minimum",minimum);result.addProperty("original_input_maximum",maximum);
            result.addProperty("maximum_actual_source_vertex_delta",maximumVertexDelta);result.addProperty("changed_hdr_rgb_pixels",changed);
            result.addProperty("gl_errors",glErrors);result.add("phases",JSON.toJsonTree(PHASES));
            result.addProperty("injected_inputs",false);result.addProperty("first_person_only",true);
            result.addProperty("third_person_multiplayer_validated",false);row.add("actual_BA18_deformation",result);
            Files.writeString(Minecraft.getInstance().gameDirectory.toPath().resolve("six-item-ba18-draw-witness.json"),JSON.toJson(row));
            if(matched==0||transitions==0||minimum>.01f||maximum<.99f||maximumVertexDelta<.001f||changed==0||glErrors!=0||!PHASES.keySet().containsAll(Set.of("hip","ads","released")))
                throw new AssertionError("Incomplete actual BA18 lifecycle: "+result);
        }catch(Exception error){throw new IllegalStateException(error);}
    }
}
