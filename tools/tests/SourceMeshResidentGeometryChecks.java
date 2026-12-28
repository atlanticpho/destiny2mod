package com.atlanticpho.destiny2mod.client.bedrock.tacz;
import com.atlanticpho.destiny2mod.client.render.ResidentEntityMesh;

import com.atlanticpho.destiny2mod.client.render.IrisEntityVertexContext;
import com.atlanticpho.destiny2mod.client.render.SourceMeshDrawAttributes;
import com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Hidden GL fixture of the production cache and attribute stream. This is not
 * a Minecraft/Iris client run, visual acceptance or a GPU-stall measurement. */
public final class SourceMeshResidentGeometryChecks {
    private static int checks,externalVao;
    private static void check(boolean value,String detail){checks++;if(!value)throw new AssertionError(detail);}
    private static int slot(VertexFormat format,String name){return format.getElements().indexOf(format.getElementMapping().get(name));}
    private static int compile(int type,String source){
        int shader=GL20.glCreateShader(type);GL20.glShaderSource(shader,source);GL20.glCompileShader(shader);
        if(GL20.glGetShaderi(shader,GL20.GL_COMPILE_STATUS)==0)throw new AssertionError(GL20.glGetShaderInfoLog(shader));return shader;
    }
    private static int program(VertexFormat format,boolean iris){
        String prefix=iris?"iris_":"";
        String source="#version 330 core\nin vec3 "+prefix+"Position; in vec4 "+prefix+"Color; in ivec2 "+prefix+"UV1; in ivec2 "+prefix+"UV2;\n"
            +(iris?"in ivec3 iris_Entity; out ivec3 CapturedEntity;\n":"")
            +"out vec4 CapturedColour; out ivec2 CapturedOverlay; out ivec2 CapturedLight;\n"
            +"void main(){gl_Position=vec4("+prefix+"Position,1);CapturedColour="+prefix+"Color;CapturedOverlay="+prefix+"UV1;CapturedLight="+prefix+"UV2;"
            +(iris?"CapturedEntity=iris_Entity;":"")+"}\n";
        int shader=compile(GL20.GL_VERTEX_SHADER,source),program=GL20.glCreateProgram();
        try {
            GL20.glAttachShader(program,shader);
            for(var entry:format.getElementMapping().entrySet()){
                String name=entry.getKey();String linked=iris&&List.of("Position","Color","Normal","UV0","UV1","UV2").contains(name)?"iris_"+name:name;
                GL20.glBindAttribLocation(program,slot(format,name),linked);
            }
            var captured=new ArrayList<CharSequence>(List.of("CapturedColour","CapturedOverlay","CapturedLight"));if(iris)captured.add("CapturedEntity");
            GL30.glTransformFeedbackVaryings(program,captured.toArray(CharSequence[]::new),GL30.GL_INTERLEAVED_ATTRIBS);
            GL20.glLinkProgram(program);check(GL20.glGetProgrami(program,GL20.GL_LINK_STATUS)!=0,"Fixture link: "+GL20.glGetProgramInfoLog(program));return program;
        }finally{GL20.glDeleteShader(shader);}
    }
    private static void host(VertexFormat format,boolean iris){
        GL20.glVertexAttrib4f(slot(format,"Color"),.125f,.25f,.5f,.75f);
        // Deliberately different generic types from the enabled array inputs.
        GL20.glVertexAttrib4f(slot(format,"UV1"),-.125f,.25f,.5f,.75f);
        GL30.glVertexAttribI4ui(slot(format,"UV2"),-1,12345678,17,18);
        if(iris)GL20.glVertexAttrib4f(slot(format,"iris_Entity"),.625f,.125f,-.25f,.75f);
    }
    private static void restored(VertexFormat format,boolean iris){
        float[] color=new float[4];int[] lanes=new int[4];
        GL20.glGetVertexAttribfv(slot(format,"Color"),GL20.GL_CURRENT_VERTEX_ATTRIB,color);
        check(java.util.Arrays.equals(color,new float[]{.125f,.25f,.5f,.75f}),"Host generic colour restored");
        GL20.glGetVertexAttribfv(slot(format,"UV1"),GL20.GL_CURRENT_VERTEX_ATTRIB,color);
        check(java.util.Arrays.equals(color,new float[]{-.125f,.25f,.5f,.75f}),"Host float generic overlay is untouched");
        GL30.glGetVertexAttribIuiv(slot(format,"UV2"),GL20.GL_CURRENT_VERTEX_ATTRIB,lanes);
        check(java.util.Arrays.equals(lanes,new int[]{-1,12345678,17,18}),"Host unsigned generic light is untouched");
        if(iris){GL20.glGetVertexAttribfv(slot(format,"iris_Entity"),GL20.GL_CURRENT_VERTEX_ATTRIB,color);check(java.util.Arrays.equals(color,new float[]{.625f,.125f,-.25f,.75f}),"Host float generic Iris IDs are untouched");}
        for(String name:iris?List.of("Color","UV1","UV2","iris_Entity"):List.of("Color","UV1","UV2"))
            check(GL20.glGetVertexAttribi(slot(format,name),GL20.GL_VERTEX_ATTRIB_ARRAY_ENABLED)!=0,"Owned VAO array restored "+name);
    }
    private static void feedback(int program,int output,VertexFormat format,boolean iris,SourceMeshDrawAttributes.Stream stream,
                                 SourceMeshDrawAttributes.Values values,Runnable draw){
        int stride=iris?44:32;
        GL20.glUseProgram(program);GL30.glBindBufferBase(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,0,output);
        host(format,iris);GL11.glEnable(GL30.GL_RASTERIZER_DISCARD);
        int ownedVao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        try {
            GL30.glBindVertexArray(externalVao);
            GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,output);
            stream.update(values);
            check(GL11.glGetInteger(GL31.GL_COPY_WRITE_BUFFER)==output,"Host copy-write binding survives the draw-record update");
            check(GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING)==externalVao,"Update does not bind or modify the external VAO");
            GL30.glBindVertexArray(ownedVao);
            GL30.glBeginTransformFeedback(GL11.GL_TRIANGLES);try{draw.run();}finally{GL30.glEndTransformFeedback();}
        }finally{GL11.glDisable(GL30.GL_RASTERIZER_DISCARD);}
        restored(format,iris);
        GL30.glBindVertexArray(externalVao);
        for(String name:iris?List.of("Color","UV1","UV2","iris_Entity"):List.of("Color","UV1","UV2")){
            check(GL20.glGetVertexAttribi(slot(format,name),GL20.GL_VERTEX_ATTRIB_ARRAY_ENABLED)==0,"External VAO array enable stays unchanged");
            check(GL20.glGetVertexAttribi(slot(format,name),GL33.GL_VERTEX_ATTRIB_ARRAY_DIVISOR)==0,"External VAO divisor stays unchanged");
        }
        GL30.glBindVertexArray(ownedVao);
        ByteBuffer actual=MemoryUtil.memAlloc(stride*3).order(ByteOrder.nativeOrder());
        try {
            GL15.glBindBuffer(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,output);GL15.glGetBufferSubData(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,0,actual);
            for(int vertex=0;vertex<3;vertex++){
                int offset=vertex*stride;
                for(int lane=0;lane<4;lane++)check(Math.abs(actual.getFloat(offset+lane*4)-(values.rgba()>>>(lane*8)&255)/255f)<=1e-7f,"GPU colour uses original byte quantization");
                check(actual.getInt(offset+16)==(short)values.overlay()&&actual.getInt(offset+20)==(short)(values.overlay()>>>16),"GPU overlay signed-short lanes");
                check(actual.getInt(offset+24)==(short)values.light()&&actual.getInt(offset+28)==(short)(values.light()>>>16),"GPU light signed-short lanes");
                if(iris){var e=values.entity();check(actual.getInt(offset+32)==(e.entity()&65535)&&actual.getInt(offset+36)==(e.blockEntity()&65535)&&actual.getInt(offset+40)==(e.item()&65535),"GPU Iris unsigned-short IDs");}
            }
        }finally{MemoryUtil.memFree(actual);}
    }
    private static int output(){int buffer=GL15.glGenBuffers();GL15.glBindBuffer(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,buffer);GL15.glBufferData(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,132L,GL15.GL_DYNAMIC_READ);return buffer;}
    private static final float[] TRIANGLE={0,0,0,0,0,0,0,1, 16,0,0,1,0,0,0,1, 0,16,0,0,1,0,0,1};
    // Run the production offer and drain without bringing up a Minecraft window.
    private static void uploadFrame()throws Exception{
        var field=com.atlanticpho.destiny2mod.client.render.RenderUploads.class.getDeclaredField("BUDGET");
        field.setAccessible(true);
        var budget=field.get(null);
        var drain=budget.getClass().getDeclaredMethod("drain",int.class);
        drain.setAccessible(true);
        com.atlanticpho.destiny2mod.client.render.RenderUploads.begin(null);
        ResidentEntityMesh.frame(null);
        drain.invoke(budget,60);
    }

    private static void geometry()throws Exception{
        var format=DefaultVertexFormat.NEW_ENTITY;long uploads=SourceSwordMeshRender.uploadedMeshes;
        try(var retired=new ResidentEntityMesh(TRIANGLE,new int[]{0,1,2})){
            retired.request(format,false);
            retired.stage(format,false).join();
        }
        uploadFrame();
        check(SourceSwordMeshRender.uploadedMeshes==uploads,"Closed owners cannot publish a pending upload");
        try(var cache=new ResidentEntityMesh(TRIANGLE,new int[]{0,1,2})){
            check(cache.request(format,false)==null,"A miss must never upload in draw");
            cache.stage(format,false).join();
            check(cache.request(format,false)==null,"Finished packing must still wait for upload admission");
            long before=com.atlanticpho.destiny2mod.client.render.RenderUploads.submitted();
            uploadFrame();
            var first=cache.request(format,false);
            check(first!=null,"Frame admission must publish a ready mesh");
            check(cache.request(format,false)==first,"Model and item share the admitted buffer");
            check(com.atlanticpho.destiny2mod.client.render.RenderUploads.submitted()-before==3L*format.getVertexSize(),"Actual VBO bytes charged once");
            int program=program(format,false),output=output();
            try {


                for(int i=0;i<257;i++){
                    var buffer=cache.prepare(format,false);check(buffer==first,"Dynamic state never replaces geometry");buffer.vertices().bind();
                    var values=SourceMeshDrawAttributes.Values.of(i*17231971,~(i*736787),i*.004f,-i*.001f,(i&7)*.2f,(i%5)*.25f,null);
                    feedback(program,output,format,false,buffer.attributes(),values,buffer.vertices()::draw);
                }
                check(SourceSwordMeshRender.uploadedMeshes==uploads+1,"257 light/overlay/RGBA states upload one geometry");
                var inverted=cache.prepare(format,true);check(inverted!=first,"UV inversion is a distinct geometry");
                check(SourceSwordMeshRender.uploadedMeshes==uploads+2,"UV variant uploads once");
                try(var other=new ResidentEntityMesh(TRIANGLE,new int[]{0,1,2})){
                    check(other.prepare(format,false)!=first,"Different mesh caches never share writable outputs");
                }
                check(!ResidentEntityMesh.residentDebug(1)&&!ResidentEntityMesh.residentDebug(2)&&ResidentEntityMesh.residentDebug(0),"Per-vertex debug colours keep streaming admission");
                check(SourceMeshDrawAttributes.effectiveFormat()==format,"No-Iris effective format is the actual vanilla object");
            }finally{VertexBuffer.unbind();GL20.glUseProgram(0);GL20.glDeleteProgram(program);GL15.glDeleteBuffers(output);}
        }
        try(var reloaded=new ResidentEntityMesh(TRIANGLE,new int[]{0,1,2})){
            reloaded.prepare(format,false);check(SourceSwordMeshRender.uploadedMeshes==uploads+4,"A fresh resource cache owns a fresh upload");
        }
    }
    /** The exact extended element names/types captured from installed Iris 1.8.14.
     * Raw-JVM GLFW has no Mixin launcher, so this checks the real integer GL ABI
     * independently; the subsequent shared client run checks Iris integration. */
    private static void irisAbi(){
        var entity=VertexFormatElement.register(VertexFormatElement.findNextId(),3,VertexFormatElement.Type.USHORT,VertexFormatElement.Usage.UV,3);
        var builder=VertexFormat.builder();for(var entry:DefaultVertexFormat.NEW_ENTITY.getElementMapping().entrySet())builder.add(entry.getKey(),entry.getValue());
        var format=builder.add("iris_Entity",entity).build();int program=program(format,true),output=output();
        int vao=GL30.glGenVertexArrays(),buffer=GL15.glGenBuffers();
        try {
            GL30.glBindVertexArray(vao);GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,buffer);GL15.glBufferData(GL15.GL_ARRAY_BUFFER,(long)format.getVertexSize()*3,GL15.GL_STATIC_DRAW);format.setupBufferState();

            var values=SourceMeshDrawAttributes.Values.of(0x8000ffff,0xffff8000,1.1f,-.1f,Float.NaN,.5f,new IrisEntityVertexContext.Snapshot((short)-1,(short)32768,(short)123));
            try(var stream=new SourceMeshDrawAttributes.Stream(format)){
                check(stream.bytes()==4+4+4+6,"Dynamic stream size follows actual element byte sizes");
                host(format,true);int previousCopy=GL11.glGetInteger(GL31.GL_COPY_WRITE_BUFFER);
                boolean failed=false;try{stream.update(SourceMeshDrawAttributes.Values.of(0,0,1,1,1,1,null));}catch(IllegalArgumentException expected){failed=true;}
                check(failed,"Missing Iris instance facts fail before GPU update");check(GL11.glGetInteger(GL31.GL_COPY_WRITE_BUFFER)==previousCopy,"Rejected draw leaves host buffer binding unchanged");restored(format,true);
                Runnable draw=()->GL11.glDrawArrays(GL11.GL_TRIANGLES,0,3);
                feedback(program,output,format,true,stream,values,draw);
                check(stream.uploads()==1,"First complete record submits once");
                for(int repeat=0;repeat<16;repeat++)feedback(program,output,format,true,stream,
                    new SourceMeshDrawAttributes.Values(values.light(),values.overlay(),values.rgba(),
                        new IrisEntityVertexContext.Snapshot(values.entity().entity(),values.entity().blockEntity(),values.entity().item())),draw);
                check(stream.uploads()==1,"Equal immutable records do not resubmit warm attributes");
                var changes=List.of(
                    new SourceMeshDrawAttributes.Values(values.light(),values.overlay(),values.rgba()^0x01000000,values.entity()),
                    new SourceMeshDrawAttributes.Values(values.light()^0x00010000,values.overlay(),values.rgba(),values.entity()),
                    new SourceMeshDrawAttributes.Values(values.light(),values.overlay()^0x00010000,values.rgba(),values.entity()),
                    new SourceMeshDrawAttributes.Values(values.light(),values.overlay(),values.rgba(),new IrisEntityVertexContext.Snapshot((short)17,values.entity().blockEntity(),values.entity().item())),
                    new SourceMeshDrawAttributes.Values(values.light(),values.overlay(),values.rgba(),new IrisEntityVertexContext.Snapshot(values.entity().entity(),(short)18,values.entity().item())),
                    new SourceMeshDrawAttributes.Values(values.light(),values.overlay(),values.rgba(),new IrisEntityVertexContext.Snapshot(values.entity().entity(),values.entity().blockEntity(),(short)19)));
                for(var changed:changes){
                    long before=stream.uploads();
                    feedback(program,output,format,true,stream,changed,draw);
                    check(stream.uploads()==before+1,"Alpha/light/overlay/owner/context fact change submits a new record");
                    feedback(program,output,format,true,stream,changed,draw);
                    check(stream.uploads()==before+1,"Repeated changed record is also reused");
                    feedback(program,output,format,true,stream,values,draw);
                    check(stream.uploads()==before+2,"same -> changed -> same restores the actual GPU record");
                }
                stream.close();boolean closedRejected=false;try{stream.update(values);}catch(IllegalStateException expected){closedRejected=true;}
                check(closedRejected,"A closed stream cannot reuse even its last equal record");
            }
        }finally{GL30.glBindVertexArray(0);GL20.glUseProgram(0);GL30.glDeleteVertexArrays(vao);GL15.glDeleteBuffers(buffer);GL15.glDeleteBuffers(output);GL20.glDeleteProgram(program);}
    }
    public static void main(String[] args)throws Exception {
        check(GLFW.glfwInit(),"GLFW init");GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);long window=GLFW.glfwCreateWindow(32,32,"Source mesh fixture",0,0);check(window!=0,"Hidden GL context");
        try {
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();RenderSystem.initRenderThread();
            externalVao=GL30.glGenVertexArrays();geometry();irisAbi();check(GL11.glGetError()==GL11.GL_NO_ERROR,"No GL errors");
            String report="{\"status\":\"PASS\",\"checks\":"+checks+",\"dynamic_state_draws\":257,\"actual_client_run\":false,\"actual_iris_pipeline_run\":false,\"gpu_stall_improvement_measured\":false}";
            if(args.length>0)Files.writeString(Path.of(args[0]),report);System.out.println(report);
        }finally{if(externalVao!=0)GL30.glDeleteVertexArrays(externalVao);GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
