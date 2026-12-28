package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.resource.manager.PreparedContent;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.server.packs.resources.ResourceMetadata;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL42;

/** Linear BC7 color surfaces. One level, like the SimpleTexture source.
 * Only the immutable BC payload may cross a pack generation. */
public final class ModelBlocks {
    public static boolean installed(net.minecraft.server.packs.resources.Resource resource){
        return "mod/destiny2mod".equals(resource.sourcePackId());
    }
    private static final PreparedContent<ModelBlocks> CONTENT=new PreparedContent<>();
    private static final int FORMAT=GL42.GL_COMPRESSED_RGBA_BPTC_UNORM;
    public final int width,height;
    private final int rows;
    private final BlockTransfer[] chunks;

    // The manifest belongs to this build. A pack may replace the logical PNG
    // (and/or its metadata) without knowing our content-addressed storage.
    private static final class Manifest { static final java.util.Map<String,Binding> INDEX=readIndex(); }

    private static java.util.Map<String,Binding> readIndex(){
        var index=new java.util.HashMap<String,Binding>();
        var stream=ModelBlocks.class.getResourceAsStream("/assets/destiny2mod/model_blocks/index.tsv");
        if(stream==null)throw new IllegalStateException("Missing model texture manifest");
        try(var lines=new java.io.BufferedReader(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8))){
            for(String line;(line=lines.readLine())!=null;){
                var f=line.split("\t");
                index.put(f[0],new Binding(f[1],f[2],f[3]));
            }
        }catch(IOException error){throw new java.io.UncheckedIOException(error);}
        return index;
    }
    static Binding binding(ResourceLocation id){
        return id.getNamespace().equals("destiny2mod")?Manifest.INDEX.get(id.getPath()):null;
    }
    public static boolean exists(ResourceManager manager,ResourceLocation id){
        if(manager.getResource(id).isPresent())return true;
        var binding=binding(id);
        return binding!=null&&manager.getResource(binding.file(false)).isPresent();
    }
    public static Binding builtIn(ResourceManager manager,ResourceLocation id){
        var binding=binding(id);
        return binding!=null&&manager.getResource(id).isEmpty()?binding:null;
    }
    public record Binding(String source,String output,String preview) {
        private ResourceLocation file(boolean small){
            return ResourceLocation.fromNamespaceAndPath("destiny2mod","model_blocks/"+(small?"preview/":"")+source+".dds");
        }
        public ModelBlocks prepare(ResourceManager resources)throws IOException{
            var resource=resources.getResourceOrThrow(file(false));
            if(installed(resource))return CONTENT.resolve(output,()->decode(resource));
            return decode(resource);
        }
        private static synchronized ModelBlocks decode(Resource resource)throws IOException{
            try(var stream=resource.open()){return new ModelBlocks(stream);}
        }
        public NativeImage redMask(ResourceManager resources)throws IOException{
            var location=file(false);
            NativeImage image=null;
            try(var input=new java.io.DataInputStream(resources.open(location))){
                var header=ByteBuffer.allocate(148).order(ByteOrder.LITTLE_ENDIAN);
                input.readFully(header.array());
                int w=header.getInt(16),h=header.getInt(12);
                if(w<=0||h<=0||w>16384||h>16384||header.getInt(20)!=w||header.getInt(128)!=61)
                    throw new IOException("Invalid R8 dimensions "+location);
                image=new NativeImage(w,h,false);
                int rows=Math.max(1,16384/w);
                byte[] pixels=new byte[w*Math.min(rows,h)];
                for(int y=0;y<h;y+=rows){
                    int end=Math.min(h,y+rows);
                    input.readFully(pixels,0,(end-y)*w);
                    for(int row=y,i=0;row<end;row++)
                        for(int x=0;x<w;x++)image.setPixelRGBA(x,row,pixels[i++]&255);
                }
                return image;
            }catch(IOException|RuntimeException|Error ex){
                if(image!=null)image.close();
                throw ex;
            }
        }
        /** Direct upload buffer, owned by the requesting texture until apply or close. */
        public ByteBuffer small(ResourceManager resources,int width,int height)throws IOException{
            var location=file(true);
            int size=Math.multiplyExact(Math.multiplyExact(width,height),4);
            ByteBuffer pixels=org.lwjgl.system.MemoryUtil.memAlloc(size);
            try(var stream=resources.open(location)){
                var header=ByteBuffer.wrap(stream.readNBytes(148)).order(ByteOrder.LITTLE_ENDIAN);
                if(header.remaining()!=148||header.getInt(0)!=0x20534444||header.getInt(4)!=124
                    ||header.getInt(84)!=0x30315844||header.getInt(128)!=28||header.getInt(132)!=3||header.getInt(136)!=0
                    ||header.getInt(140)!=1||header.getInt(28)!=1||header.getInt(12)!=height||header.getInt(16)!=width||header.getInt(20)!=4*width)
                    throw new IOException("Invalid model preview "+location);
                var channel=java.nio.channels.Channels.newChannel(stream);
                while(pixels.hasRemaining())if(channel.read(pixels)<0)throw new IOException("Truncated model preview "+location);
                return pixels.flip();
            }catch(IOException|RuntimeException|Error error){
                org.lwjgl.system.MemoryUtil.memFree(pixels);
                throw error;
            }
        }
    }
    public static TextureMetadataSection metadata(ResourceManager manager,ResourceLocation id,Resource image)throws IOException{
        try{
            if(image!=null)return image.metadata().getSection(TextureMetadataSection.SERIALIZER).orElse(null);
            var meta=manager.getResource(id.withSuffix(".mcmeta")).orElse(null);
            if(meta==null)return null;
            try(var in=meta.open()){
                return ResourceMetadata.fromJsonStream(in).getSection(TextureMetadataSection.SERIALIZER).orElse(null);
            }
        }catch(RuntimeException error){
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("Failed reading metadata of {}",id,error);
            return null;
        }
    }
    // Binding.decode serializes decodes. Prepared chunks never reference this transfer window.
    private static final class Transfer { static final byte[] WINDOW=new byte[PreparedTextureUploads.SLICE_BYTES]; }
    private ModelBlocks(InputStream stream) throws IOException {
        var in=ByteBuffer.wrap(stream.readNBytes(148)).order(ByteOrder.LITTLE_ENDIAN);
        if(in.remaining()!=148||in.getInt(0)!=0x20534444||in.getInt(4)!=124||in.getInt(84)!=0x30315844
            ||in.getInt(128)!=98||in.getInt(132)!=3||in.getInt(136)!=0||in.getInt(140)!=1||in.getInt(28)!=1)
            throw new IOException("Expected single-level linear BC7 DDS");
        width=in.getInt(16);height=in.getInt(12);
        if(width<=0||height<=0||width>16384||height>16384||((width|height)&3)!=0||in.getInt(20)!=width*height)
            throw new IOException("Invalid model BC7 dimensions");
        rows=Math.max(4,PreparedTextureUploads.rowsForSlice(width,1)&~3);
        chunks=new BlockTransfer[(height+rows-1)/rows];
        var window=Transfer.WINDOW;
        for(int i=0;i<chunks.length;i++){
            int length=Math.min(rows,height-i*rows)*width;
            if(stream.readNBytes(window,0,length)!=length)throw new IOException("Truncated model BC7 payload");
            chunks[i]=BlockTransfer.prepare(ByteBuffer.wrap(window,0,length),16);
        }
    }
    int storedBytes(){
        int total=0;
        for(var chunk:chunks)total+=chunk.storedBytes();
        return total;
    }
    // Define all rows before exposing level zero. Never retain the shared
    // transfer window across steps or use an RGBA intermediate.
    void allocate(int texture){
        GlStateManager._bindTexture(texture);
        GL13.nglCompressedTexImage2D(GL11.GL_TEXTURE_2D,0,FORMAT,width,height,0,width*height,0L);
    }
    int chunks(){return chunks.length;}
    int upload(int texture,int index){
        GlStateManager._bindTexture(texture);
        int y=index*rows,h=Math.min(height-y,rows);
        GL13.glCompressedTexSubImage2D(GL11.GL_TEXTURE_2D,0,0,y,width,h,FORMAT,chunks[index].forUpload());
        PreparedTextureUploads.recordTransfer(width*h);
        return width*h;
    }
    static void publish(int texture,boolean blur,boolean clamp){
        GlStateManager._bindTexture(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_BASE_LEVEL,0);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,0);
        int filter=blur?GL11.GL_LINEAR:GL11.GL_NEAREST,wrap=clamp?GL12.GL_CLAMP_TO_EDGE:GL11.GL_REPEAT;
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,wrap);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,wrap);
    }
    public void install(int texture,boolean blur,boolean clamp){
        try(var state=UploadState.blocks()){
            allocate(texture);
            for(int i=0;i<chunks.length;i++)upload(texture,i);
            publish(texture,blur,clamp);
        }
    }
}
