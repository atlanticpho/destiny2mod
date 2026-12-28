package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;

/** Parent parameter and launcher switch are different providers. A child shot
 * inherits the latter at creation, including before its first Work4 sample. */
final class SolarHellionChannels {
    record Source(float parent,float launcher){
        static Source read(JsonObject data)throws IOException{
            if(data==null||!"80C2FD7D".equals(data.get("parent").getAsString())
                ||!"11BEAB47".equals(data.get("parentKey").getAsString())||data.get("slot").getAsInt()!=52
                ||!"80C3CAF3".equals(data.get("source").getAsString())||data.get("selector").getAsInt()!=11
                ||!"42004c00".equals(data.get("program").getAsString()))
                throw new IOException("Unrecognized Hellion input provider");
            var constants=data.getAsJsonArray("constants");
            if(constants.size()!=4)throw new IOException("Invalid Hellion constant vector");
            float parent=data.get("parentValue").getAsFloat(),launcher=constants.get(0).getAsFloat();
            if(!Float.isFinite(parent)||!Float.isFinite(launcher))throw new IOException("Nonfinite Hellion input");
            return new Source(parent,launcher);
        }
    }
    private float parent,launcher;
    private boolean enabled;
    SolarHellionChannels(Source source){parent=source.parent();launcher=source.launcher();}
    // Only the owning parent and launcher provide these inputs. The ordinary
    // Rift / Dive creation rows carry neither an override nor a parameter event.
    void inputs(float parent,float launcher){
        if(!Float.isFinite(parent)||!Float.isFinite(launcher))throw new IllegalArgumentException("Hellion input");
        this.parent=parent;
        this.launcher=launcher;
    }
    void fire(){if(launcher>0)enabled=true;}
    void update(){if(launcher<=0)enabled=false;}
    float visibility(){return parent;}
    float shot(){return enabled?1:0;}
}
