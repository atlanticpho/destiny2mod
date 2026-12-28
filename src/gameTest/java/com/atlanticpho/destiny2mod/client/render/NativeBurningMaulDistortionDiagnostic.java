package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.lwjgl.opengl.*;

/** Opt-in actual Maul Work30/stage8 target readback; no replay or extra draw.
 * Readbacks stall this development run. Target contribution is distinct from
 * final-scene/reference-video acceptance, and RG/BA cancellation is not a hit. */
final class NativeBurningMaulDistortionDiagnostic {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.burningMaulDistortionProbe")
        &&Boolean.getBoolean("destiny2mod.burningMaulFullHarness");
    private static final Set<String> BINS=new LinkedHashSet<>();
    private static final List<JsonObject> SAMPLES=new ArrayList<>();
    private static final List<CompletableFuture<Void>> WRITES=new ArrayList<>();
    private static Probe active;
    static final class Probe {
        final JsonObject metadata;final byte[] pixels;final int width,height,texture;boolean bound;
        Probe(JsonObject row,byte[] before,int w,int h,int texture){metadata=row;pixels=before;width=w;height=h;this.texture=texture;}
    }
    record PixelStats(int changedRgbaPixels,int changedSignedPixels,int cancelOnlyPixels,int nonzeroAfterPixels,
                      int peakAbsoluteDeltaX,int peakAbsoluteDeltaY,int[] changedSignedBounds) {}
    static boolean enabled(){return ENABLED;}
    static List<JsonObject> diagnosticSamples(int owner,long cast){return SAMPLES.stream()
        .filter(r->r.get("owner").getAsInt()==owner&&r.get("cast").getAsLong()==cast).map(JsonObject::deepCopy).toList();}
    static void finishWrites(){for(var task:List.copyOf(WRITES))task.join();WRITES.clear();}
    static Probe before(AbstractClientPlayer player,String tag,Map<String,float[]> inputs,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target target,NativeSolarMcFrameTargets.Target radialDepth,
            NativeSolarMcFrameTargets.Target rasterDepth){
        if(!ENABLED||!tag.equals("80C36A7B"))return null;
        if(active!=null)throw new IllegalStateException("Nested actual Maul distortion probe");
        var overlays=NativeBurningMaulPresentation.bodyOverlays(player).stream()
            .filter(o->o.work()==30&&o.sourceStage()==8&&o.material().equals(tag)&&sameInputs(o.inputs(),inputs)).toList();
        if(overlays.size()!=1)throw new IllegalStateException("No unique same-cast actual Maul Work30 input snapshot");
        var overlay=overlays.getFirst();var cast=overlay.cast();float age=required(inputs,"44:0:float"),strength=required(inputs,"44:1:float");
        int bin=Math.clamp((int)Math.floor(age*8),0,7);String key=cast.id.owner()+"/"+cast.id.cast()+"/"+bin;
        if(BINS.contains(key)||BINS.size()>=128)return null;BINS.add(key);
        if(target.format()!=GL11.GL_RGBA8||target.width()!=Math.max(1,targets.width()>>>1)||target.height()!=Math.max(1,targets.height()>>>1))
            throw new IllegalStateException("Actual Maul RGBA8 half-resolution target differs");
        var row=new JsonObject();row.addProperty("event","actual_Maul_Work30_C36A7B_single_draw_signed_target_difference");
        row.addProperty("owner",cast.id.owner());row.addProperty("cast",cast.id.cast());row.addProperty("sequence","80C3B374");row.addProperty("work",30);row.addProperty("material",tag);row.addProperty("source_stage",8);
        row.addProperty("frame",NativeSolarFrameReceipt.pendingSerial());row.addProperty("pose_frame",GuardianPoseSockets.frame());row.addProperty("client_game_tick",player.level().getGameTime());
        row.addProperty("source_simulation_seconds",cast.simulationTime);row.addProperty("actual_super_elapsed_seconds",cast.simulationTime-cast.phases.getFirst().born);
        var clock=cast.phases.getFirst().materials.get(30);if(clock==null)throw new IllegalStateException("Actual Maul Work30 clock absent");row.addProperty("actual_Work_selected_duration_seconds",clock.selectedDuration);row.addProperty("actual_Work_remaining_source_ticks",clock.remainingTicks);
        row.addProperty("actual_Work44_age",age);row.addProperty("actual_Work44_strength",strength);row.addProperty("actual_age_bin",bin);
        row.addProperty("scene_width",targets.width());row.addProperty("scene_height",targets.height());row.addProperty("width",target.width());row.addProperty("height",target.height());
        row.add("actual_signed_target",texture(target));row.add("actual_PS_t4_scope3_15_radial_half_minmax",texture(radialDepth));
        row.add("actual_raster_depth",texture(rasterDepth));row.add("actual_radial_depth_source_MC_hardware_depth",texture(targets.hardwareDepth()));
        row.add("actual_MC_depth_projection",new Gson().toJsonTree(targets.depthProjection()));row.add("actual_supplied_source_inputs",new Gson().toJsonTree(inputs));
        row.addProperty("depth_transport","NativeSolarMcParticleDepth.halfMinMax actual RG16F source-radial min/max; original PS resinfo mip0 reads this real textureSize. Separate halfRaster is the actual depth test attachment.");
        row.addProperty("camera_type",Minecraft.getInstance().options.getCameraType().name());row.addProperty("actual_camera",Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().toString());
        active=new Probe(row,image(target),target.width(),target.height(),target.view().texture());return active;
    }
    /** Actual binder results, immediately before the unchanged production draw. */
    static void bound(String material,NativeSolarOwnedMaterialBindings.BoundStage vs,NativeSolarOwnedMaterialBindings.BoundStage ps){
        if(active==null||!ENABLED||!material.equals("80C36A7B"))return;
        for(var pair:List.of(Map.entry("Vertex",vs),Map.entry("Pixel",ps)))for(String key:List.of("C_cb0","C_cb1","C_cb12")){
            float[] values=pair.getValue().originalConstantBuffers().get(key);if(values!=null)active.metadata.add("actual_bound_"+pair.getKey()+"_"+key,new Gson().toJsonTree(values));
        }
        if(!ps.originalConstantBuffers().containsKey("C_cb0"))throw new IllegalStateException("Missing actual Maul PS C_cb0");
        NativeSolarOwnedMaterialBindings.ResourceBinding t4=null;
        for(var binding:ps.originalResourceBindOrder())if(binding.kind().equals("texture")&&binding.encodedStage()==1&&binding.slot()==4)t4=binding;
        if(t4==null)throw new IllegalStateException("Actual Maul PS t4 was not bound");
        Object backing=t4.sourceResource();if(backing instanceof NativeSolarOwnedMaterialBindings.SourceResourceView view)backing=view.originalBacking();
        if(!(backing instanceof NativeSolarMaterialGl.TextureView actual)||actual.texture()!=active.metadata.getAsJsonObject("actual_PS_t4_scope3_15_radial_half_minmax").get("texture").getAsInt())
            throw new IllegalStateException("Actual Maul PS t4 does not resolve to the measured radial min/max view");
        active.metadata.addProperty("actual_bound_PS_t4_texture",actual.texture());active.metadata.add("actual_bound_PS_t4_expression",t4.originalExpression());
        active.bound=true;
    }
    static void after(Probe probe,NativeSolarMcFrameTargets.Target target){
        if(probe==null)return;if(active!=probe||!probe.bound||probe.texture!=target.view().texture()
                ||probe.metadata.get("frame").getAsLong()!=NativeSolarFrameReceipt.pendingSerial()
                ||probe.metadata.get("pose_frame").getAsLong()!=GuardianPoseSockets.frame())throw new IllegalStateException("Maul draw readback identity/frame changed");
        byte[] after=image(target);var stats=analyse(probe.pixels,after,probe.width,probe.height);var row=probe.metadata.deepCopy();
        row.addProperty("actual_draw_returned",true);row.addProperty("actual_changed_RGBA8_pixels",stats.changedRgbaPixels());
        row.addProperty("actual_changed_decoded_signed_displacement_pixels",stats.changedSignedPixels());row.addProperty("RGBA_changed_but_signed_pair_cancelled_pixels",stats.cancelOnlyPixels());
        row.addProperty("actual_after_nonzero_decoded_signed_displacement_pixels",stats.nonzeroAfterPixels());
        row.addProperty("peak_absolute_signed_delta_x_UNORM8_steps",stats.peakAbsoluteDeltaX());row.addProperty("peak_absolute_signed_delta_y_UNORM8_steps",stats.peakAbsoluteDeltaY());
        row.add("actual_changed_signed_pixel_bounds_top_left",stats.changedSignedBounds()==null?JsonNull.INSTANCE:new Gson().toJsonTree(stats.changedSignedBounds()));
        row.addProperty("signed_decode","D.x=(R-B)/255; D.y=(G-A)/255. Contribution requires change in D; equal positive/negative pairs are counted separately as cancelled.");
        row.addProperty("actual_consumer_boundary","Current screen compositor later samples accumulated signed RGBA8. This brackets only this real Work30 draw, and does not assert final scene RGB change or reference-video/whole-skill acceptance.");
        row.addProperty("pixels_are_actual_RGBA8_readback",true);row.addProperty("no_additional_draw_or_source_change",true);
        String name="cast_"+row.get("cast").getAsLong()+"_frame_"+row.get("frame").getAsLong()+"_pose_"+row.get("pose_frame").getAsLong()+"_bin_"+row.get("actual_age_bin").getAsInt();
        Path folder=Minecraft.getInstance().gameDirectory.toPath().resolve("burning-maul-development-diagnostic")
            .resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve("distortion_pixels");
        Path beforePng=folder.resolve(name+"_before_channels.png"),afterPng=folder.resolve(name+"_after_channels.png"),deltaPng=folder.resolve(name+"_signed_delta.png");
        row.addProperty("actual_before_channels_png",beforePng.toString());row.addProperty("actual_after_channels_png",afterPng.toString());row.addProperty("actual_signed_delta_png",deltaPng.toString());
        row.addProperty("channels_png_layout","2x2 opaque grayscale panels: top-left R, top-right G, bottom-left B, bottom-right A; exact UNORM8 values, no gain.");
        row.addProperty("signed_delta_png_visualisation","Red=positive x, blue=negative x, green=absolute y; magnitude scaled by this sample peak only for diagnosis; exact integer steps remain in JSON.");
        SAMPLES.add(row.deepCopy());while(SAMPLES.size()>128)SAMPLES.removeFirst();
        WRITES.add(CompletableFuture.runAsync(()->{try{
            Files.createDirectories(folder);channelsPng(beforePng,probe.pixels,probe.width,probe.height);channelsPng(afterPng,after,probe.width,probe.height);
            signedDeltaPng(deltaPng,probe.pixels,after,probe.width,probe.height,Math.max(stats.peakAbsoluteDeltaX(),stats.peakAbsoluteDeltaY()));
            Files.writeString(folder.resolve(name+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(row)+"\n");
        }catch(IOException e){throw new UncheckedIOException(e);}}));
    }
    static void clearActive(Probe probe){if(probe!=null&&active==probe)active=null;}
    private static float required(Map<String,float[]> inputs,String key){var v=inputs.get(key);if(v==null||v.length<1||!Float.isFinite(v[0]))throw new IllegalStateException("Missing actual Maul input "+key);return v[0];}
    private static boolean sameInputs(Map<String,float[]> a,Map<String,float[]> b){return a.keySet().equals(b.keySet())&&a.entrySet().stream().allMatch(e->Arrays.equals(e.getValue(),b.get(e.getKey())));}
    static PixelStats analyse(byte[] before,byte[] after,int w,int h){
        if(w<1||h<1||before.length!=w*h*4||after.length!=before.length)throw new IllegalArgumentException("Exact RGBA8 pixels required");
        int changed=0,signed=0,cancelled=0,nonzero=0,peakX=0,peakY=0,minX=w,minY=h,maxX=-1,maxY=-1;
        for(int p=0;p<w*h;p++){
            int a=p*4,oldX=u(before,a)-u(before,a+2),oldY=u(before,a+1)-u(before,a+3),newX=u(after,a)-u(after,a+2),newY=u(after,a+1)-u(after,a+3);
            boolean rgba=false;for(int lane=0;lane<4;lane++)rgba|=before[a+lane]!=after[a+lane];if(rgba)changed++;
            int dx=newX-oldX,dy=newY-oldY;if(newX!=0||newY!=0)nonzero++;
            if(dx!=0||dy!=0){signed++;minX=Math.min(minX,p%w);maxX=Math.max(maxX,p%w);int topY=h-1-p/w;minY=Math.min(minY,topY);maxY=Math.max(maxY,topY);}
            else if(rgba)cancelled++;peakX=Math.max(peakX,Math.abs(dx));peakY=Math.max(peakY,Math.abs(dy));
        }
        return new PixelStats(changed,signed,cancelled,nonzero,peakX,peakY,maxX<0?null:new int[]{minX,minY,maxX,maxY});
    }
    private static int u(byte[] b,int p){return b[p]&255;}
    /** Preserve client pack/PBO, read framebuffer/read-buffer, active texture
     * and its binding. This path never changes a production target or sampler. */
    private static byte[] image(NativeSolarMcFrameTargets.Target target){
        int oldFbo=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldRead=GL11.glGetInteger(GL11.GL_READ_BUFFER),oldPbo=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        int[] names={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL12.GL_PACK_IMAGE_HEIGHT,GL11.GL_PACK_SKIP_PIXELS,GL11.GL_PACK_SKIP_ROWS,GL12.GL_PACK_SKIP_IMAGES,
            GL11.GL_PACK_SWAP_BYTES,GL11.GL_PACK_LSB_FIRST,GL42.GL_PACK_COMPRESSED_BLOCK_WIDTH,GL42.GL_PACK_COMPRESSED_BLOCK_HEIGHT,GL42.GL_PACK_COMPRESSED_BLOCK_DEPTH,GL42.GL_PACK_COMPRESSED_BLOCK_SIZE};
        int[] saved=new int[names.length];for(int i=0;i<names.length;i++)saved[i]=GL11.glGetInteger(names[i]);
        try{
            GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);for(int i=0;i<names.length;i++)GL11.glPixelStorei(names[i],i==0?1:0);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,target.framebuffer().framebuffer());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
            ByteBuffer bytes=ByteBuffer.allocateDirect(Math.multiplyExact(Math.multiplyExact(target.width(),target.height()),4));
            GL11.glReadPixels(0,0,target.width(),target.height(),GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,bytes);byte[] out=new byte[bytes.capacity()];bytes.get(out);return out;
        }finally{
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldFbo);GL11.glReadBuffer(oldRead);
            for(int i=0;i<names.length;i++)GL11.glPixelStorei(names[i],saved[i]);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,oldPbo);
        }
    }
    private static JsonObject texture(NativeSolarMcFrameTargets.Target target){
        int oldActive=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),oldTexture=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try{
            if(target.view().target()!=GL11.GL_TEXTURE_2D)throw new IllegalStateException("Actual 2D Maul input required");
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,target.view().texture());int w=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH),h=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT),format=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT);
            if(w!=target.width()||h!=target.height()||format!=target.format())throw new IllegalStateException("Actual GL texture descriptor differs from Maul target");
            var j=new JsonObject();j.addProperty("name",target.name());j.addProperty("texture",target.view().texture());j.addProperty("framebuffer",target.framebuffer().framebuffer());j.addProperty("width",w);j.addProperty("height",h);j.addProperty("actual_internal_format",format);j.addProperty("mip",0);j.addProperty("sourceYFlipped",target.view().sourceYFlipped());return j;
        }finally{GL11.glBindTexture(GL11.GL_TEXTURE_2D,oldTexture);GL13.glActiveTexture(oldActive);}
    }
    private static void channelsPng(Path file,byte[] bytes,int w,int h)throws IOException{
        try(var image=new NativeImage(w*2,h*2,false)){for(int lane=0;lane<4;lane++)for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int v=u(bytes,(y*w+x)*4+lane);image.setPixelRGBA(x+(lane%2)*w,h-1-y+(lane/2)*h,0xff000000|v<<16|v<<8|v);
        }image.writeToFile(file);}
    }
    private static void signedDeltaPng(Path file,byte[] before,byte[] after,int w,int h,int peak)throws IOException{
        try(var image=new NativeImage(w,h,false)){for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int at=(y*w+x)*4,dx=(u(after,at)-u(after,at+2))-(u(before,at)-u(before,at+2)),dy=(u(after,at+1)-u(after,at+3))-(u(before,at+1)-u(before,at+3));
            int red=peak==0?0:Math.max(dx,0)*255/peak,blue=peak==0?0:Math.max(-dx,0)*255/peak,green=peak==0?0:Math.abs(dy)*255/peak;
            image.setPixelRGBA(x,h-1-y,0xff000000|blue<<16|green<<8|red);
        }image.writeToFile(file);}
    }
    private NativeBurningMaulDistortionDiagnostic(){}
}
