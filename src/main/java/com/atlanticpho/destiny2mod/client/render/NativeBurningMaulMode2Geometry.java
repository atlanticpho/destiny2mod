package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** W41-43 select the same authored geometry1 model through particle+40.
 * Read the actual model and both streams before admitting its source Works.
 * This does not substitute a quad, author vertices, or change the grip model. */
final class NativeBurningMaulMode2Geometry {
    static Map<String,String> bindings(NativeSolarSourceAssets assets)throws IOException {
        var geometry=assets.parameter("burning_maul_mode2_geometry");
        var mapping=geometry.getAsJsonObject("particle_models");
        var result=new LinkedHashMap<String,String>();
        mapping.entrySet().forEach(e->result.put(e.getKey(),e.getValue().getAsString()));
        return result;
    }
    private NativeBurningMaulMode2Geometry(){}
}
