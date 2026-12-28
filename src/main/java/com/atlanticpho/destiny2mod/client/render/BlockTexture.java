package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.List;
import org.lwjgl.opengl.*;
import com.mojang.blaze3d.platform.GlStateManager;

/** Immutable DDS payload. Direct buffers belong to the owning resource generation. */
public final class BlockTexture {
    public final int width,height,format,levels;
    private final ByteBuffer bytes;
    private final MappedByteBuffer inspectionPages;
    private final BlockTransfer[] levelsData;
    private final int stride;
    private final List<Tile> tiles;
    private final int length;
    private BlockTexture(int w,int h,int fmt,int count,ByteBuffer data,List<Tile> parts,boolean compact) throws IOException {
        tiles=parts;
        inspectionPages=data instanceof MappedByteBuffer map && map.isReadOnly() && parts.isEmpty()?map:null;
        width=w;height=h;format=fmt;levels=count;
        stride=fmt==72||fmt==80?8:16;
        length=data.remaining();
        if(compact && length>=65536){
            int large=0;
            while(large<levels&&levelBytes(large)>=16384)large++;
            levelsData=new BlockTransfer[large];
            int off=0;
            for(int l=0;l<large;l++){
                int n=levelBytes(l);
                levelsData[l]=BlockTransfer.prepare(data.slice(off,n),stride);
                off+=n;
            }
            // One allocation for all tiny mip levels, with no scatter work.
            bytes=ByteBuffer.allocateDirect(length-off).put(data.slice(off,length-off)).flip().asReadOnlyBuffer();
        }else{
            levelsData=null;
            bytes=(data.isDirect()?data:ByteBuffer.allocateDirect(length).put(data).flip())
                    .asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);
        }
    }
    public int size(){return length;}
    public int storedBytes(){
        if(levelsData==null)return length;
        int n=bytes.capacity();
        for(var level:levelsData)n+=level.storedBytes();
        return n;
    }
    private ByteBuffer uploadLevel(int level,int offset,int size){
        if(levelsData==null)return bytes.slice(offset,size);
        if(level<levelsData.length)return levelsData[level].forUpload();
        return bytes.slice(offset-(length-bytes.capacity()),size);
    }
    static int blocks(int n){return (n+3)/4;}
    private int levelBytes(int l){return stride*blocks(Math.max(1,width>>l))*blocks(Math.max(1,height>>l));}

    static BlockTexture nativeChain(int width,int height,int fmt,int count,byte[] payload)throws IOException{
        if(width<1||height<1||width>16384||height>16384||
            count<1||count>32-Integer.numberOfLeadingZeros(Math.max(width,height))||
            (fmt!=72&&fmt!=80&&fmt!=83&&fmt!=98&&fmt!=99))
            throw new IOException("Invalid raw BC layout");
        return new BlockTexture(width,height,fmt,count,ByteBuffer.wrap(payload),List.of(),false);
    }
    static BlockTexture maskChain(int width,int height,int format,int count,byte[] bytes)throws IOException{
        if((format!=80&&format!=83)||width<1||height<1||count!=32-Integer.numberOfLeadingZeros(Math.max(width,height)))
            throw new IOException("Invalid native mask chain");
        return nativeChain(width,height,format,count,bytes);
    }
    static BlockTexture bc1ColorLevel(int width,int height,ByteBuffer payload)throws IOException{
        return new BlockTexture(width,height,72,1,payload,List.of(),false);
    }
    // Stream into the same direct storage used for GL submission. The DDS
    // layout determines the size, so no whole-file heap array is required.
    static ByteBuffer payload(java.io.InputStream input,int size)throws IOException{
        var data=ByteBuffer.allocateDirect(size);
        var channel=java.nio.channels.Channels.newChannel(input);
        while(data.hasRemaining())if(channel.read(data)<0)throw new java.io.EOFException();
        return data.flip();
    }
    static BlockTexture read(java.io.InputStream input)throws IOException{
        var layout=header(ByteBuffer.wrap(input.readNBytes(148)));
        return layout.decode(payload(input,layout.length),false,false);
    }
    public static BlockTexture parse(byte[] b)throws IOException{return parse(b,false);}
    private static BlockTexture parse(byte[] b,boolean compact)throws IOException{
        return parse(b,compact,false);
    }

    // Only the async inspection builder can page in these ranges before
    // submission. Other clients (body, dye, Iris) require immediate access.
    public static BlockTexture inspection(byte[] data)throws IOException{
        return parse(data,false,true);
    }
    public void prepareDisplay(){
        if(inspectionPages!=null)inspectionPages.load();
        for(var tile:tiles)tile.map.prepareDisplay();
    }
    private static MappedByteBuffer snapshot(ByteBuffer payload)throws IOException{
        // One file per independent content lifetime. Files survive only via
        // the read-only mapping, including when an unchanged version reuses it.
        var path=Files.createTempFile("d2-inspect-",".bc");
        try(var file=FileChannel.open(path,StandardOpenOption.READ,StandardOpenOption.WRITE,
                StandardOpenOption.DELETE_ON_CLOSE)){
            int length=payload.remaining();
            while(payload.hasRemaining())file.write(payload);
            return file.map(FileChannel.MapMode.READ_ONLY,0,length);
        }catch(IOException|RuntimeException|Error e){
            try{Files.deleteIfExists(path);}catch(IOException cleanup){e.addSuppressed(cleanup);}
            throw e;
        }
    }
    private static BlockTexture parse(byte[] b,boolean compact,boolean inspection)throws IOException{
        return parse(ByteBuffer.wrap(b),compact,inspection);
    }

    // One reader per reload worker and catalog. The staging bytes never
    // escape: parse copies into owned BC buffers or inspection pages.
    public static final class Reader {
        private final byte[] header=new byte[148];
        private byte[] payload;
        private Header layout;
        public void read(java.io.InputStream input)throws IOException{
            if(input.readNBytes(header,0,header.length)!=header.length)throw new IOException("Truncated DDS");
            var next=header(ByteBuffer.wrap(header));
            // The checked dimensions determine the exact length before reading.
            // Reuse the largest workspace in this prepare lane, never copy its old contents.
            int length=next.length;
            if(payload==null||payload.length<length)payload=new byte[length];
            if(input.readNBytes(payload,0,length)!=length)
                throw new IOException("DDS chain size mismatch");
            layout=next;
        }
        public BlockTexture inspection()throws IOException{
            return layout.decode(ByteBuffer.wrap(payload,0,layout.length).slice(),false,true);
        }
        public BlockTexture prepared()throws IOException{
            return layout.decode(ByteBuffer.wrap(payload,0,layout.length).slice(),true,false);
        }
    }

    record Header(int w,int h,int fmt,int count,int length){
        BlockTexture decode(ByteBuffer data,boolean compact,boolean inspection)throws IOException{
            if(data.remaining()!=length)throw new IOException("DDS chain size mismatch");
            if(inspection&&length>=65536)data=snapshot(data);
            return new BlockTexture(w,h,fmt,count,data,List.of(),compact);
        }
    }
    static Header header(ByteBuffer in)throws IOException{
        in.order(ByteOrder.LITTLE_ENDIAN);
        if(in.limit()<148||in.getInt(0)!=0x20534444||in.getInt(4)!=124||in.getInt(84)!=0x30315844
            ||in.getInt(132)!=3||in.getInt(136)!=0||in.getInt(140)!=1)throw new IOException("Expected 2D DX10 DDS");
        int fmt=in.getInt(128),w=in.getInt(16),h=in.getInt(12),count=in.getInt(28);
        if(w<=0||h<=0||w>16384||h>16384||count<1||count>32-Integer.numberOfLeadingZeros(Math.max(w,h))
            ||(fmt!=72&&fmt!=80&&fmt!=98&&fmt!=99))throw new IOException("Invalid block level layout "+w+"x"+h+" format "+fmt);
        int size=0,stride=fmt==72||fmt==80?8:16;
        for(int i=0;i<count;i++)
            size+=stride*blocks(Math.max(1,w>>i))*blocks(Math.max(1,h>>i));
        return new Header(w,h,fmt,count,size);
    }
    private static BlockTexture parse(ByteBuffer in,boolean compact,boolean inspection)throws IOException{
        return header(in).decode(in.slice(148,in.limit()-148),compact,inspection);
    }
    public record Tile(BlockTexture map,int x,int y){}
    /** A generation shares blank BC storage by format and dimensions. All
     * actual tile payloads remain borrowed from that generation's DDS files. */
    public record Layout(int width,int height,int format){}
    public static BlockTexture plate(int w,int h,List<Tile> tiles,java.util.Map<Layout,ByteBuffer> blanks)throws IOException{
        int fmt=tiles.getFirst().map.format,levels=tiles.getFirst().map.levels;
        int stride=fmt==72||fmt==80?8:16;
        for(var tile:tiles){
            var m=tile.map;
            if(m.format!=fmt||tile.x<0||tile.y<0||tile.x+m.width>w||tile.y+m.height>h||
                ((tile.x|tile.y|m.width|m.height)&3)!=0)throw new IOException("Invalid plate tile");
            if(levels!=m.levels||((tile.x|tile.y|m.width|m.height)&((4<<(levels-1))-1))!=0)
                throw new IOException("Incompatible native plate mip layout");
        }
        if(w<1||h<1||w>16384||h>16384)throw new IOException("Invalid plate extent");
        ByteBuffer blank=blanks.computeIfAbsent(new Layout(w,h,fmt),k->{
            int length=stride*blocks(w)*blocks(h);
            var buffer=ByteBuffer.allocateDirect(length);
            for(int i=0;i<length;i+=stride){
                if(fmt==72)buffer.putInt(i+4,-1);else buffer.put(i,(byte)64);
            }
            return buffer;
        });
        return new BlockTexture(w,h,fmt,levels,blank,List.copyOf(tiles),false);
    }
    /** Textures previously sampled as linear RGBA8 stay linear. Shader code
     * performs the source color transfer where required. */
    public void upload(int texture,boolean blur,boolean clamp){
        GlStateManager._bindTexture(texture);
        uploadBound(blur,clamp);
    }
    public void uploadBound(boolean blur,boolean clamp){
        uploadBound(blur,clamp,false);
    }
    /** Only FX samplers explicitly authored for hardware sRGB request this view.
     * Existing model/plate shaders continue to perform their own color transfer. */
    void uploadBound(boolean blur,boolean clamp,boolean srgb){
        int internal=internalFormat(srgb);
        int off=0;
        for(int l=0;l<levels;l++){
            int size=levelBytes(l);
            GL13.glCompressedTexImage2D(GL11.GL_TEXTURE_2D,l,internal,Math.max(1,width>>l),Math.max(1,height>>l),0,uploadLevel(l,tiles.isEmpty()?off:0,size));
            off+=size;
        }
        PreparedTextureUploads.recordTransfer(off);
        for(var tile:tiles){
            int from=0;
            for(int l=0;l<levels;l++){
                int n=tile.map.levelBytes(l);
                GL13.glCompressedTexSubImage2D(GL11.GL_TEXTURE_2D,l,tile.x>>l,tile.y>>l,
                        tile.map.width>>l,tile.map.height>>l,internal,tile.map.uploadLevel(l,from,n));
                PreparedTextureUploads.recordTransfer(n);
                from+=n;
            }
        }
        sampling(0,blur,clamp);
    }
    private int internalFormat(boolean srgb){
        return switch(format){case 72->srgb?0x8C4D:0x83F1;case 80->0x8DBB;case 83->0x8DBD;default->srgb?0x8E8D:0x8E8C;};
    }
    /** A collection page is a single DDS. Publish its native tail immediately,
     * then expose each finer level only after its complete transfer. */
    public void uploadCollection(int texture,PreparedTextureUploads.Batch transfers){
        int offset=length;
        for(int level=levels-1;level>=0;level--){
            int size=levelBytes(level);
            offset-=size;
            if(level==levels-1){
                collectionLevel(texture,level,offset,size);
                sampling(level,false,false);
            }else{
                int target=level,start=offset;
                transfers.after(()->collectionLevel(texture,target,start,size));
            }
        }
    }
    private void collectionLevel(int texture,int level,int offset,int size){
        GlStateManager._bindTexture(texture);
        GL13.glCompressedTexImage2D(GL11.GL_TEXTURE_2D,level,internalFormat(false),Math.max(1,width>>level),Math.max(1,height>>level),0,uploadLevel(level,offset,size));
        PreparedTextureUploads.recordTransfer(size);
        if(level!=levels-1)GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_BASE_LEVEL,level);
    }
    private void sampling(int base,boolean blur,boolean clamp){
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_BASE_LEVEL,base);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,levels-1);
        int filter=blur?GL11.GL_LINEAR:GL11.GL_NEAREST,wrap=clamp?GL12.GL_CLAMP_TO_EDGE:GL11.GL_REPEAT;
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,levels>1?GL11.GL_LINEAR_MIPMAP_LINEAR:filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,wrap);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,wrap);
        if(format==80){
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL33.GL_TEXTURE_SWIZZLE_G,GL11.GL_RED);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL33.GL_TEXTURE_SWIZZLE_B,GL11.GL_RED);
        }
    }
    public ByteBuffer payload(){
        if(levelsData==null)return bytes.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);
        var copy=ByteBuffer.allocateDirect(length);
        for(int l=0;l<levelsData.length;l++){
            int n=levelBytes(l);
            levelsData[l].copyInto(copy.slice(copy.position(),n));
            copy.position(copy.position()+n);
        }
        copy.put(bytes.duplicate());
        return copy.flip().asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);
    }
}

