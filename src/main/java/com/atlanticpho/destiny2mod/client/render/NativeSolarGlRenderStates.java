package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GL40;
import org.lwjgl.opengl.GL46;

/** Device state source for52D190-selected current native descriptors.
 * Called only by the whole-skill gated device; no static GL initialization.
 */
final class NativeSolarGlRenderStates {
    // All current passes use the full single-sample target and unit blend factors.
    record SourceDynamic(int width,int height,boolean originalReverseDepth,int actualDepthViewFormat) {}
    private record Target(boolean enabled,int source,int destination,int sourceAlpha,int destinationAlpha,int operation,int alphaOperation,int mask) {}
    private record Blend(boolean coverage,Target[] targets) {}
    private record Face(int function,int fail,int depthFail,int pass) {}
    private record Depth(boolean enabled,boolean write,int function,int reverseFunction,boolean stencil,int readMask,int writeMask,Face front,Face back) {}
    private record Raster(int fill,int cull,int front,boolean clamp,boolean scissor,boolean multisample,boolean line,boolean biased,int units,float factor,float clampValue) {}
    /** Immutable source-generation descriptors. GL receives already decoded
     * enums; only the target dimensions and depth convention vary. */
    static final class Prepared {
        private final Blend[] blends;
        private final Depth[] depths;
        private final Raster[][] rasters;
        Prepared(JsonObject source){
            blends=new Blend[source.getAsJsonArray("blend_states").size()];
            depths=new Depth[source.getAsJsonObject("depth_stencil_states").size()];
            var tables=source.getAsJsonObject("tables");
            rasters=new Raster[i(tables.getAsJsonObject("raster"),"count")][i(tables.getAsJsonObject("depth_bias"),"count")];
            for(var rawBlend:source.getAsJsonArray("blend_states")){
                var b=rawBlend.getAsJsonObject();int index=i(b,"index");var targets=new Target[8];int slot=0;
                for(var raw:b.getAsJsonArray("targets")){
                    var t=raw.getAsJsonObject();targets[slot++]=new Target(i(t,"blend_enabled")!=0,
                        blendFactor(i(t,"source_blend")),blendFactor(i(t,"destination_blend")),
                        blendFactor(i(t,"source_alpha_blend")),blendFactor(i(t,"destination_alpha_blend")),
                        blendOperation(i(t,"blend_operation")),blendOperation(i(t,"alpha_blend_operation")),i(t,"write_mask"));
                }
                blends[index]=new Blend(b.get("alpha_to_coverage").getAsBoolean(),targets);
            }
            for(var entry:source.getAsJsonObject("depth_stencil_states").entrySet()){
                var d=entry.getValue().getAsJsonObject().getAsJsonObject("descriptor");
                depths[Integer.parseInt(entry.getKey())]=new Depth(i(d,"depth_enabled")!=0,i(d,"depth_write_mask")!=0,
                    comparison(i(d,"depth_function")),comparison(i(d,"reverse_depth_function")),i(d,"stencil_enabled")!=0,
                    i(d,"stencil_read_mask"),i(d,"stencil_write_mask"),face(d.getAsJsonObject("front")),face(d.getAsJsonObject("back")));
            }
            for(var raw:source.getAsJsonArray("raster_states")){
                var row=raw.getAsJsonObject();var r=row.getAsJsonObject("descriptor");int cull=switch(i(r,"cull_mode")){case 1->0;case 2->GL11.GL_FRONT;case 3->GL11.GL_BACK;default->throw new IllegalArgumentException("Unknown original cull mode");};
                int fill=switch(i(r,"fill_mode")){case 2->GL11.GL_LINE;case 3->GL11.GL_FILL;default->throw new IllegalArgumentException("Unknown original fill mode");};
                int units=i(r,"depth_bias"),clampBits=i(r,"depth_bias_clamp_bits"),factorBits=i(r,"slope_scaled_depth_bias_bits");
                rasters[i(row,"raster_index")][i(row,"depth_bias_index")]=new Raster(fill,cull,
                    i(r,"front_counter_clockwise")!=0?GL11.GL_CCW:GL11.GL_CW,i(r,"depth_clip_enabled")==0,
                    i(r,"scissor_enabled")!=0,i(r,"multisample_enabled")!=0,i(r,"antialiased_line_enabled")!=0,
                    (units|clampBits|factorBits)!=0,units,Float.intBitsToFloat(factorBits),Float.intBitsToFloat(clampBits));
            }
        }
        private static int i(JsonObject o,String name){return o.get(name).getAsInt();}
        private static Face face(JsonObject f){return new Face(comparison(i(f,"function")),stencil(i(f,"fail_op")),stencil(i(f,"depth_fail_op")),stencil(i(f,"pass_op")));}
    }

    private NativeSolarGlRenderStates() {}

    static void apply(Prepared tables,NativeSolarRenderStates.Indices selected,
                      SourceDynamic actual) {
        var blend=tables.blends[selected.blend()];
        toggle(GL13.GL_SAMPLE_ALPHA_TO_COVERAGE,blend.coverage());
        GL14.glBlendColor(1,1,1,1);
        for(int target=0;target<8;target++){
            var row=blend.targets()[target];
            if(row.enabled())GL30.glEnablei(GL11.GL_BLEND,target);else GL30.glDisablei(GL11.GL_BLEND,target);
            GL40.glBlendFuncSeparatei(target,row.source(),row.destination(),row.sourceAlpha(),row.destinationAlpha());
            GL40.glBlendEquationSeparatei(target,row.operation(),row.alphaOperation());
            int mask=row.mask();GL30.glColorMaski(target,(mask&1)!=0,(mask&2)!=0,(mask&4)!=0,(mask&8)!=0);
        }
        toggle(GL32.GL_SAMPLE_MASK,true);GL32.glSampleMaski(0,-1);
        var depth=tables.depths[selected.depthStencil()];
        toggle(GL11.GL_DEPTH_TEST,depth.enabled());GL11.glDepthMask(depth.write());
        GL11.glDepthFunc(actual.originalReverseDepth()?depth.reverseFunction():depth.function());
        toggle(GL11.GL_STENCIL_TEST,depth.stencil());
        face(GL11.GL_FRONT,depth.front(),depth);face(GL11.GL_BACK,depth.back(),depth);
        var raster=tables.rasters[selected.rasterizer()][selected.depthBias()];
        GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,raster.fill());toggle(GL11.GL_CULL_FACE,raster.cull()!=0);
        if(raster.cull()!=0)GL11.glCullFace(raster.cull());
        // MC basis already includes its final clip orientation; preserve the source winding.
        GL11.glFrontFace(raster.front());toggle(GL32.GL_DEPTH_CLAMP,raster.clamp());
        toggle(GL11.GL_SCISSOR_TEST,raster.scissor());
        GL11.glScissor(0,0,actual.width(),actual.height());
        toggle(GL13.GL_MULTISAMPLE,raster.multisample());toggle(GL11.GL_LINE_SMOOTH,raster.line());toggle(GL30.GL_FRAMEBUFFER_SRGB,false);
        toggle(GL11.GL_POLYGON_OFFSET_FILL,raster.biased());toggle(GL11.GL_POLYGON_OFFSET_LINE,raster.biased());
        if(raster.biased()){
            if(raster.units()!=0)throw new IllegalArgumentException("A nonzero source raster bias requires its MC precision adapter");
            if(raster.clampValue()!=0)GL46.glPolygonOffsetClamp(raster.factor(),0,raster.clampValue());
            else GL11.glPolygonOffset(raster.factor(),0);
        }
    }
    private static void face(int target,Face face,Depth depth){
        GL20.glStencilFuncSeparate(target,face.function(),0,depth.readMask());
        GL20.glStencilMaskSeparate(target,depth.writeMask());GL20.glStencilOpSeparate(target,face.fail(),face.depthFail(),face.pass());
    }

    private static int blendOperation(int source) { return switch(source) { case 1->GL14.GL_FUNC_ADD;case 2->GL14.GL_FUNC_SUBTRACT;
        case 3->GL14.GL_FUNC_REVERSE_SUBTRACT;case 4->GL14.GL_MIN;case 5->GL14.GL_MAX;default->throw new IllegalArgumentException("Unknown original blend operation"); }; }
    private static int blendFactor(int source) { return switch(source) {
        case 1->GL11.GL_ZERO;case 2->GL11.GL_ONE;case 3->GL11.GL_SRC_COLOR;case 4->GL11.GL_ONE_MINUS_SRC_COLOR;
        case 5->GL11.GL_SRC_ALPHA;case 6->GL11.GL_ONE_MINUS_SRC_ALPHA;case 7->GL11.GL_DST_ALPHA;case 8->GL11.GL_ONE_MINUS_DST_ALPHA;
        case 9->GL11.GL_DST_COLOR;case 10->GL11.GL_ONE_MINUS_DST_COLOR;case 11->GL11.GL_SRC_ALPHA_SATURATE;
        case 14->GL14.GL_CONSTANT_COLOR;case 15->GL14.GL_ONE_MINUS_CONSTANT_COLOR;
        case 16->GL33.GL_SRC1_COLOR;case 17->GL33.GL_ONE_MINUS_SRC1_COLOR;case 18->GL15.GL_SRC1_ALPHA;case 19->GL33.GL_ONE_MINUS_SRC1_ALPHA;
        default->throw new IllegalArgumentException("Unknown original blend factor"); }; }
    private static int comparison(int source) { return switch(source) { case 1->GL11.GL_NEVER;case 2->GL11.GL_LESS;
        case 3->GL11.GL_EQUAL;case 4->GL11.GL_LEQUAL;case 5->GL11.GL_GREATER;case 6->GL11.GL_NOTEQUAL;case 7->GL11.GL_GEQUAL;case 8->GL11.GL_ALWAYS;
        default->throw new IllegalArgumentException("Unknown original depth/stencil comparison"); }; }
    private static int stencil(int source) { return switch(source) { case 1->GL11.GL_KEEP;case 2->GL11.GL_ZERO;case 3->GL11.GL_REPLACE;
        case 4->GL11.GL_INCR;case 5->GL11.GL_DECR;case 6->GL11.GL_INVERT;case 7->GL14.GL_INCR_WRAP;case 8->GL14.GL_DECR_WRAP;
        default->throw new IllegalArgumentException("Unknown original stencil operation"); }; }
    private static void toggle(int capability,boolean enabled) { if(enabled)GL11.glEnable(capability);else GL11.glDisable(capability); }
}
