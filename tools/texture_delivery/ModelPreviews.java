import java.io.*;
import java.nio.*;
import java.nio.file.*;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBImageResize;
import org.lwjgl.system.MemoryUtil;

/** Build the exact one-step NativeImage.resizeSubRectTo preview offline.
 * Full resolution remains in the independent BC7 surface. */
class ModelPreviews {
    public static void main(String[] args) throws IOException {
        for (String row : Files.readAllLines(Path.of(args[0]))) {
            String[] fields = row.split("\t");
            int[] x={0}, y={0}, channels={0};
            byte[] bytes = Files.readAllBytes(Path.of(fields[0]));
            ByteBuffer input = MemoryUtil.memAlloc(bytes.length);
            ByteBuffer source;
            try {
                source=STBImage.stbi_load_from_memory(input.put(bytes).flip(),x,y,channels,4);
            } finally { MemoryUtil.memFree(input); }
            if(source==null) throw new IOException(fields[0]);
            int w=x[0], h=y[0];
            while(Math.max(w,h)>256){w=Math.max(1,w>>1);h=Math.max(1,h>>1);}
            ByteBuffer small=MemoryUtil.memAlloc(w*h*4);
            try {
                if(!STBImageResize.stbir_resize_uint8(source,x[0],y[0],0,small,w,h,0,4))
                    throw new IOException(fields[0]);
                ByteBuffer dds=ByteBuffer.allocate(148+w*h*4).order(ByteOrder.LITTLE_ENDIAN);
                dds.putInt(0x20534444).putInt(124).putInt(0x100f).putInt(h).putInt(w).putInt(w*4);
                dds.putInt(28,1).position(76).putInt(32).putInt(4).putInt(0x30315844);
                dds.putInt(108,0x1000).position(128).putInt(28).putInt(3).putInt(0).putInt(1).putInt(0);
                Files.write(Path.of(fields[1]),dds.put(small).array());
            } finally {
                MemoryUtil.memFree(small);
                STBImage.stbi_image_free(source);
            }
        }
    }
}
