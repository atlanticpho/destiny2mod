package com.atlanticpho.destiny2mod.resource.manager;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.*;
import java.nio.charset.StandardCharsets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/** Versioned, lossless arrays produced by tools/PackClientArrays. Only used during reload. */
public final class ClientArrayInput extends DataInputStream {
    public record Source(Resource resource,boolean binary) {}

    public static Source resolve(ResourceManager manager,ResourceLocation logical)throws IOException {
        var override=manager.getResource(logical);
        if(override.isPresent())return new Source(override.get(),false);
        var packed=logical.withPath(p->p.substring(0,p.length()-5)+".d2b");
        return new Source(manager.getResourceOrThrow(packed),true);
    }

    public ClientArrayInput(InputStream stream,int format)throws IOException {
        super(new BufferedInputStream(stream,16384));
        if(readInt()!=format)throw new IOException("Incorrect client array format");
    }

    public int count(int limit)throws IOException {
        int value=readInt();
        if(value<0||value>limit)throw new IOException("Invalid array length "+value);
        return value;
    }

    public JsonObject metadata()throws IOException {
        byte[] raw=new byte[count(4<<20)];
        readFully(raw);
        return JsonParser.parseString(new String(raw,StandardCharsets.UTF_8)).getAsJsonObject();
    }

    public float scalar()throws IOException {
        float value=readFloat();
        if(!Float.isFinite(value))throw new IOException("Nonfinite client array element");
        return value;
    }

    public float[] floats(boolean optional)throws IOException {
        int n=readInt();
        if(optional&&n==-1)return null;
        if(n<0||n>1<<23)throw new IOException("Invalid vertex count");
        var result=new float[n];
        for(int i=0;i<n;i++)result[i]=readFloat();
        return result;
    }

    public int[] cells()throws IOException {
        int n=readInt();
        if(n==-1)return null;
        if(n<0||n>1<<22)throw new IOException("Invalid cell count");
        var result=new int[n];
        for(int i=0;i<n;i++)result[i]=readInt();
        return result;
    }

    public void end()throws IOException {
        if(read()!=-1)throw new IOException("Trailing client array data");
    }
}
