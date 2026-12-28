package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** A small per-draw stream on a privately owned geometry VAO. Instanced
 * attributes use instance zero for VertexBuffer's non-instanced drawElements.
 * Global generic attributes are never changed or queried. */
public final class SourceMeshDrawAttributes {
    private SourceMeshDrawAttributes() {}
    public static VertexFormat effectiveFormat(){return MeshShaders.entityVertexFormat();}

    public record Values(int light,int overlay,int rgba,IrisEntityVertexContext.Snapshot entity) {
        public static Values of(int light,int overlay,float red,float green,float blue,float alpha,
                                IrisEntityVertexContext.Snapshot entity) {
            return new Values(light,overlay,colourByte(red)|colourByte(green)<<8|colourByte(blue)<<16|colourByte(alpha)<<24,entity);
        }
        /** VertexConsumer float -> int, then BufferBuilder's byte store. */
        public static int colourByte(float value){return (int)(value*255.0f)&255;}
    }
    private enum Input { COLOUR,OVERLAY,LIGHT,ENTITY }
    private record Attribute(int location,VertexFormatElement element,int offset) {}

    private static List<Attribute> attributes(VertexFormat format){
        List<Attribute> attributes=new ArrayList<>();
        add(attributes,format,"Color",Input.COLOUR);
        add(attributes,format,"UV1",Input.OVERLAY);
        add(attributes,format,"UV2",Input.LIGHT);
        if(format.getElementMapping().containsKey("iris_Entity"))add(attributes,format,"iris_Entity",Input.ENTITY);
        return List.copyOf(attributes);
    }
    private static void add(List<Attribute> out,VertexFormat format,String name,Input input){
        var element=format.getElementMapping().get(name);
        if(element==null)throw new IllegalArgumentException("Resident mesh format has no "+name);
        boolean colour=input==Input.COLOUR;
        if(colour?element.type()!=VertexFormatElement.Type.UBYTE||element.count()!=4||element.usage()!=VertexFormatElement.Usage.COLOR
                :element.count()!=(input==Input.ENTITY?3:2)||element.usage()!=VertexFormatElement.Usage.UV
                 ||element.type()!=VertexFormatElement.Type.SHORT&&element.type()!=VertexFormatElement.Type.USHORT)
            throw new IllegalArgumentException("Unsupported resident attribute "+name+": "+element);
        int offset=out.isEmpty()?0:out.getLast().offset+out.getLast().element.byteSize();
        out.add(new Attribute(format.getElements().indexOf(element),element,offset));
    }

    /** Created with the uploaded geometry VAO bound. The actual element usage
     * chooses normalized Color versus integer UV/IDs, exactly as BufferBuilder.
     * This VAO owns the resulting pointers/divisors until its geometry closes. */
    public static final class Stream implements AutoCloseable {
        private final int colour,overlay,light,entity;
        private final boolean namedUpload;
        private final ByteBuffer contents;
        private int buffer;
        private boolean closed;
        private Values lastValues;
        private long uploads;
        public static boolean supported(){var c=GL.getCapabilities();return c.OpenGL33||c.GL_ARB_instanced_arrays;}
        public Stream(VertexFormat format){
            if(!supported())throw new IllegalStateException("Resident attributes need instanced-array support");
            var attributes=attributes(format);
            // attributes() validates the widths and orders the stream independently of VAO locations.
            colour=attributes.get(0).offset;
            overlay=attributes.get(1).offset;
            light=attributes.get(2).offset;
            entity=attributes.size()==4?attributes.get(3).offset:-1;
            var caps=GL.getCapabilities();
            namedUpload=caps.OpenGL45||caps.GL_ARB_direct_state_access;
            var last=attributes.getLast();int bytes=last.offset+last.element.byteSize();
            contents=MemoryUtil.memAlloc(bytes).order(ByteOrder.nativeOrder());
            int previous=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
            try {
                buffer=GL15.glGenBuffers();GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,buffer);GL15.glBufferData(GL15.GL_ARRAY_BUFFER,bytes,GL15.GL_STREAM_DRAW);
                for(var a:attributes){
                    a.element.setupBufferState(a.location,a.offset,bytes);GL20.glEnableVertexAttribArray(a.location);
                    if(GL.getCapabilities().OpenGL33)GL33.glVertexAttribDivisor(a.location,1);else ARBInstancedArrays.glVertexAttribDivisorARB(a.location,1);
                }
            }catch(RuntimeException|Error error){close();throw error;}
            finally{GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,previous);}
        }
        public int bytes(){return contents.capacity();}
        public long uploads(){return uploads;}
        public void update(Values values){
            if(buffer==0)throw new IllegalStateException("Closed resident draw attributes");
            var old=lastValues;
            var e=values.entity;
            if(old!=null&&values.rgba==old.rgba&&values.light==old.light&&values.overlay==old.overlay
                    &&(entity<0||e==old.entity||e!=null&&e.entity()==old.entity.entity()
                       &&e.blockEntity()==old.entity.blockEntity()&&e.item()==old.entity.item()))return;
            if(entity>=0){
                if(e==null)throw new IllegalArgumentException("Iris resident draw has no entity attributes");
                contents.putShort(entity,e.entity()).putShort(entity+2,e.blockEntity()).putShort(entity+4,e.item());
            }
            if(ByteOrder.nativeOrder()==ByteOrder.LITTLE_ENDIAN){
                contents.putInt(colour,values.rgba).putInt(overlay,values.overlay).putInt(light,values.light);
            }else{
                contents.putInt(colour,Integer.reverseBytes(values.rgba));
                contents.putInt(overlay,Integer.rotateLeft(values.overlay,16)).putInt(light,Integer.rotateLeft(values.light,16));
            }
            // Replace the store (including the data) so in-flight draws can finish with the old one.
            if(namedUpload){
                GL45.glNamedBufferData(buffer,contents,GL15.GL_STREAM_DRAW);
            }else{
                int previous=GL11.glGetInteger(GL31.GL_COPY_WRITE_BUFFER);
                try {
                    GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,buffer);
                    GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER,contents,GL15.GL_STREAM_DRAW);
                }finally{GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,previous);}
            }
            lastValues=values;uploads++;
        }
        @Override public void close(){if(!closed){closed=true;if(buffer!=0)GL15.glDeleteBuffers(buffer);buffer=0;lastValues=null;MemoryUtil.memFree(contents);}}
    }
}
