package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import net.minecraft.client.Minecraft;

/** The packaged, source-built x64 math library. It is loaded once per process,
 * after complete-skill admission, and survives ordinary resource reloads.
 * Executable bytes come from this mod's classpath, never a resource pack.
 */
final class NativeSolarMcNativeLibrary {
    private static final String ROOT="/assets/destiny2mod/native_skills/solar_math/windows-x86_64/";
    private static NativeSolarFloatMath loaded;
    static synchronized NativeSolarFloatMath load() throws IOException {
        if(loaded!=null)return loaded;
        String os=System.getProperty("os.name","").toLowerCase(Locale.ROOT);
        String arch=System.getProperty("os.arch","").toLowerCase(Locale.ROOT);
        if(!os.startsWith("windows")||!(arch.equals("amd64")||arch.equals("x86_64")))
            throw new IOException("The retained Solar math backend requires Windows x64");
        byte[] bytes=resource("destiny2_solar_math.dll");
        String expected=new String(resource("destiny2_solar_math.sha256"),StandardCharsets.US_ASCII).trim();
        String actual=digest(bytes);
        if(!expected.matches("[0-9a-f]{64}")||!expected.equals(actual))
            throw new IOException("Packaged Solar native math digest differs");
        Path directory=Minecraft.getInstance().gameDirectory.toPath().toAbsolutePath()
                .resolve(".destiny2mod/native/solar_math").resolve(actual);
        Files.createDirectories(directory);
        Path library=directory.resolve("destiny2_solar_math.dll");
        if(!Files.isRegularFile(library)||!digest(Files.readAllBytes(library)).equals(actual)) {
            Path temporary=Files.createTempFile(directory,"source-",".dll");
            try {Files.write(temporary,bytes);Files.move(temporary,library,StandardCopyOption.REPLACE_EXISTING);}
            finally {Files.deleteIfExists(temporary);}
        }
        loaded=new NativeSolarFloatMath(library);
        return loaded;
    }
    private static byte[] resource(String name) throws IOException {
        try(var stream=NativeSolarMcNativeLibrary.class.getResourceAsStream(ROOT+name)) {
            if(stream==null)throw new IOException("Packaged Solar native math asset is absent: "+name);
            return stream.readAllBytes();
        }
    }
    private static String digest(byte[] bytes) throws IOException {
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
        catch(NoSuchAlgorithmException error){throw new IOException("SHA-256 is unavailable",error);}
    }
    private NativeSolarMcNativeLibrary(){}
}
