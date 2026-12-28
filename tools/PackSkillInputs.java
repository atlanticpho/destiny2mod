import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Deterministic input archive. Each payload is independent so preparing one
 * program doesn't allocate the unpacked bytes of any other program. */
public final class PackSkillInputs {
    public static void main(String[] args)throws Exception {
        Path source=Path.of(args[0]).toRealPath();
        List<String> paths=Files.readAllLines(Path.of(args[1]));
        Path target=Path.of(args[2]);
        Files.createDirectories(target.getParent());
        // Assign pool slots directly from the input bytes. No digest in the file.
        Map<byte[],Integer> indices=new TreeMap<>(Arrays::compareUnsigned);
        // The archive is itself compressed by the jar. Alias slots use that
        // single layer so every referring path can read the very same byte[].
        var pool=new ArrayList<byte[]>(paths.size());
        var shared=new BitSet();
        int[] slots=new int[paths.size()];
        long bytes=0;
        for(int i=0;i<paths.size();i++){
            String name=paths.get(i);
            Path path=source.resolve(name).normalize();
            if(!path.startsWith(source)||name.isBlank())throw new IOException("Invalid skill input "+name);
            byte[] raw=Files.readAllBytes(path);
            bytes+=raw.length;
            int next=pool.size();
            Integer first=indices.putIfAbsent(raw,next);
            if(first==null){
                pool.add(raw);
                slots[i]=next;
            }else{
                slots[i]=first;
                shared.set(first);
            }
        }
        var deflater=new Deflater(Deflater.BEST_SPEED);
        try(var out=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(target),131072))){
            out.writeInt(0x44325302);
            out.writeInt(paths.size());
            var compressed=new ByteArrayOutputStream();
            int emitted=0;
            for(int i=0;i<slots.length;i++){
                int slot=slots[i];
                out.writeUTF(paths.get(i));
                out.writeInt(slot);
                if(slot<emitted)continue;
                byte[] raw=pool.get(emitted++);
                out.writeInt(raw.length);
                compressed.reset();
                if(!shared.get(slot)&&raw.length>128){
                    deflater.reset();
                    var zip=new DeflaterOutputStream(compressed,deflater);
                    zip.write(raw);
                    zip.finish();
                }
                if(compressed.size()>0&&compressed.size()<raw.length){
                    out.writeInt(compressed.size());
                    compressed.writeTo(out);
                }else{
                    out.writeInt(raw.length);
                    out.write(raw);
                }
            }
        }finally{deflater.end();}
        System.out.printf("Skill inputs: %d paths, %d unique, %d -> %d bytes%n",
                paths.size(),indices.size(),bytes,Files.size(target));
    }
}
