package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.resource.manager.PreparedContent;
import java.io.IOException;
import java.io.Reader;
import net.minecraft.server.packs.resources.Resource;

/** Decode external documents directly. The installed archive owns immutable definitions. */
public final class PreparedJson<T> {
    @FunctionalInterface public interface Decoder<T> {
        T read(Reader input) throws IOException;
    }
    private final PreparedContent<T> content=new PreparedContent<>();
    private final Decoder<T> decoder;

    public PreparedJson(Decoder<T> decoder){this.decoder=decoder;}

    public T read(Resource resource,String id)throws IOException{
        if(com.atlanticpho.destiny2mod.client.render.ModelBlocks.installed(resource))
            return content.resolve(id,()->decode(resource));
        return decode(resource);
    }
    private T decode(Resource resource)throws IOException{
        try(var reader=resource.openAsReader()){return decoder.read(reader);}
    }
}
