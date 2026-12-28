package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.DeflaterOutputStream;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Opt-in feedback export of a successful real draw. No source clock,
 * expression, renderer or shader is evaluated again by this recorder. */
public final class NativeSolarDrawReplay {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.guardianFeedbackBatch")
        ||Boolean.getBoolean("destiny2mod.fistsBodyDrawReplay");
    private record Key(UUID owner,boolean firstPerson,String material) {}
    private static final Map<Key,Path> requests=new LinkedHashMap<>();
    private static Capture current;
    public static void request(UUID owner,boolean firstPerson,String material,Path directory){
        if(ENABLED)requests.put(new Key(owner,firstPerson,material),directory);
    }
    static final class Capture {
        final Key key;final Path directory;final ByteBuffer vertices;
        final NativeSolarMcFrameTargets targets;final NativeSolarMcFrameTargets.Target scene;
        final Capture previous;final int vertexStride;
        Batch batch;
        Capture(Key key,Path directory,ByteBuffer vertices,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,int vertexStride){
            if(vertexStride<=0||vertices.remaining()%vertexStride!=0)throw new IllegalArgumentException("Actual captured vertex layout differs");
            this.key=key;this.directory=directory;this.vertices=vertices.asReadOnlyBuffer();this.targets=targets;this.scene=scene;this.vertexStride=vertexStride;previous=current;
        }
    }
    static final class Batch {
        final Key key;final Path directory;final NativeSolarMcFrameTargets targets;final NativeSolarMcFrameTargets.Target scene;
        final java.util.List<Map<String,Object>> parts=new java.util.ArrayList<>();
        final java.util.Set<Integer> vertexStrides=new java.util.LinkedHashSet<>();
        Batch(Key key,Path path,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene){this.key=key;directory=path;this.targets=targets;this.scene=scene;}
    }
    static Batch beginBatch(UUID owner,boolean firstPerson,String material,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene){
        if(!ENABLED)return null;var key=new Key(owner,firstPerson,material);var path=requests.remove(key);
        return path==null?null:new Batch(key,path,targets,scene);
    }
    static Capture beginPart(Batch batch,int index,ByteBuffer vertices){
        return beginPart(batch,index,vertices,64);
    }
    static Capture beginPart(Batch batch,int index,ByteBuffer vertices,int vertexStride){
        if(batch==null)return null;var c=new Capture(batch.key,batch.directory.resolve(String.format("part-%03d",index)),vertices,batch.targets,batch.scene,vertexStride);
        c.batch=batch;return current=c;
    }
    static void endBatch(Batch batch,int vertices,int commands){
        if(batch==null)return;
        try{
            Files.createDirectories(batch.directory);var c=new Capture(batch.key,batch.directory,ByteBuffer.allocate(0),batch.targets,batch.scene,64);exportPixels(c);
            var meta=new LinkedHashMap<String,Object>();meta.put("schema",2);meta.put("material",batch.key.material());meta.put("owner",batch.key.owner().toString());meta.put("first_person",batch.key.firstPerson());
            meta.put("actual_pose_frame",GuardianPoseSockets.frame());meta.put("actual_receipt_serial",NativeSolarFrameReceipt.pendingSerial());meta.put("width",batch.scene.width());meta.put("height",batch.scene.height());
            meta.put("vertex_stride",batch.vertexStrides.size()==1?batch.vertexStrides.iterator().next():0);meta.put("vertex_strides",batch.vertexStrides);
            meta.put("per_part_vertex_stride",true);meta.put("vertex_count",vertices);meta.put("actual_draw_commands",commands);meta.put("parts",batch.parts);
            meta.put("actual_successful_draw",commands>0&&commands==batch.parts.size());meta.put("observer_evaluates_samples_advances_or_draws",false);
            meta.put("pixel_storage","zlib-compressed little-endian float32, OpenGL bottom-left rows; scene-after is after the last real part draw");
            Files.writeString(batch.directory.resolve("draw.json"),new GsonBuilder().setPrettyPrinting().create().toJson(meta)+"\n");
        }catch(IOException|RuntimeException e){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("[SolarDrawReplay] Actual batch export failed at {}",batch.directory,e);}
    }
    static Capture begin(UUID owner,boolean firstPerson,String material,ByteBuffer vertices,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene){
        if(!ENABLED)return null;var key=new Key(owner,firstPerson,material);var path=requests.remove(key);if(path==null)return null;
        return current=new Capture(key,path,vertices,targets,scene,64);
    }
    static void end(Capture capture){if(capture!=null)current=capture.previous;}
    static void submitted(String material,NativeSolarOwnedMaterialBindings.BoundStage vertex,NativeSolarOwnedMaterialBindings.BoundStage pixel){
        var c=current;if(c==null||!c.key.material().equals(material))return;
        try{
            Files.createDirectories(c.directory);
            var data=c.vertices.duplicate();byte[] bytes=new byte[data.remaining()];data.get(bytes);Files.write(c.directory.resolve("vertices.bin"),bytes);
            var meta=new LinkedHashMap<String,Object>();meta.put("schema",1);meta.put("material",material);meta.put("owner",c.key.owner().toString());meta.put("first_person",c.key.firstPerson());
            meta.put("actual_pose_frame",GuardianPoseSockets.frame());meta.put("actual_receipt_serial",NativeSolarFrameReceipt.pendingSerial());
            meta.put("width",c.scene.width());meta.put("height",c.scene.height());meta.put("vertex_stride",c.vertexStride);meta.put("vertex_count",bytes.length/c.vertexStride);
            meta.put("vertex_layout",c.vertexStride==80?"POSITION4,geometric_NORMAL4,TANGENT4,UV4,MC_SHADING_NORMAL4":"POSITION4,NORMAL4,TANGENT4,UV4");
            meta.put("actual_vertex_constant_buffers",vertex.originalConstantBuffers());meta.put("actual_pixel_constant_buffers",pixel.originalConstantBuffers());
            meta.put("pixel_storage","zlib-compressed little-endian float32, OpenGL bottom-left rows");
            if(c.batch==null)exportPixels(c);meta.put("actual_successful_draw",true);meta.put("observer_evaluates_samples_advances_or_draws",false);
            Files.writeString(c.directory.resolve("draw.json"),new GsonBuilder().setPrettyPrinting().create().toJson(meta)+"\n");
            if(c.batch!=null){c.batch.vertexStrides.add(c.vertexStride);c.batch.parts.add(Map.of("directory",c.directory.getFileName().toString(),"vertex_stride",c.vertexStride,"vertex_count",bytes.length/c.vertexStride,"actual_successful_draw",true));}
        }catch(IOException|RuntimeException e){
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("[SolarDrawReplay] Actual draw export failed at {}",c.directory,e);
        }
        current=c.previous;
    }
    private static void exportPixels(Capture c)throws IOException {
        int texture=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D),read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int pack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING),row=GL11.glGetInteger(GL11.GL_PACK_ROW_LENGTH);
        int skipRows=GL11.glGetInteger(GL11.GL_PACK_SKIP_ROWS),skipPixels=GL11.glGetInteger(GL11.GL_PACK_SKIP_PIXELS);
        int alignment=GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT);
        int swapBytes=GL11.glGetInteger(GL11.GL_PACK_SWAP_BYTES);
        int width=c.scene.width(),height=c.scene.height();var buffer=MemoryUtil.memAlloc(width*height*16);
        try{
            GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);GL11.glPixelStorei(GL11.GL_PACK_SWAP_BYTES,0);GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,4);GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,0);GL11.glPixelStorei(GL11.GL_PACK_SKIP_ROWS,0);GL11.glPixelStorei(GL11.GL_PACK_SKIP_PIXELS,0);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,c.scene.view().texture());GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_FLOAT,buffer);
            compressed(c.directory.resolve("scene-after.rgba32f.zlib"),buffer.duplicate());
            buffer.clear();GL11.glBindTexture(GL11.GL_TEXTURE_2D,c.targets.normals().view().texture());
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_FLOAT,buffer);
            compressed(c.directory.resolve("surface-normal.rgba32f.zlib"),buffer.duplicate());
            buffer.clear();buffer.limit(width*height*4);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,c.targets.framebuffer(java.util.List.of(c.scene),true).framebuffer());
            GL11.glReadPixels(0,0,width,height,GL11.GL_DEPTH_COMPONENT,GL11.GL_FLOAT,buffer);
            compressed(c.directory.resolve("depth.r32f.zlib"),buffer.duplicate());
        }finally{
            MemoryUtil.memFree(buffer);GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);
            GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pack);GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,row);GL11.glPixelStorei(GL11.GL_PACK_SKIP_ROWS,skipRows);GL11.glPixelStorei(GL11.GL_PACK_SKIP_PIXELS,skipPixels);
            GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,alignment);
            GL11.glPixelStorei(GL11.GL_PACK_SWAP_BYTES,swapBytes);
        }
    }
    private static void compressed(Path path,ByteBuffer data)throws IOException {
        try(var stream=new DeflaterOutputStream(Files.newOutputStream(path))){byte[] block=new byte[65536];while(data.hasRemaining()){int count=Math.min(block.length,data.remaining());data.get(block,0,count);stream.write(block,0,count);}}
    }
    private NativeSolarDrawReplay(){}
}
