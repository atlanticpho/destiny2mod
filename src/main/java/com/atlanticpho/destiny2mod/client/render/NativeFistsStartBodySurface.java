package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.util.Map;

/** Root startup compatibility adapter. Its actual MC paid owner is an explicit
 * root controlled-actor bridge; child wrappers do not use this resolver. */
final class NativeFistsStartBodySurface {
    static final int WORK=28,RESOURCE=0x80C2EA51;
    private final NativeFistsStartPresentation.Cast cast;
    private final NativeFistsBodyMaterialStack.Unit source;

    NativeFistsStartBodySurface(NativeFistsStartPresentation.Cast cast){
        this.cast=java.util.Objects.requireNonNull(cast);
        source=new NativeFistsBodyMaterialStack.Unit(cast.identity().cast(),NativeFistsBodyMaterialSources.definition(0x80C3D860,WORK));
    }
    void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float actualElapsed){
        if(work.index()!=WORK||work.kind()!=5)throw new IllegalArgumentException("Different original material Work callback");
        source.start(new NativeFistsBodyMaterialStack.Target(cast.owner,cast.owner,cast.space(),"MC-root-controlled-actor:"+cast.owner.getUUID(),"80C310AB/80C3D860 sourceEntity2C -> actual paid owner MC bridge",NativeFistsBodyMaterialStack.SourceOrigin.ROOT_CONTROLLED_ACTOR,false),clock);
    }
    void end(String reason){source.end(reason);}
    boolean active(){return source.active();}
    Map<String,Object> snapshot(){return source.snapshot();}
    NativeFistsBodyMaterialStack.Key actualTargetKey(){return source.actualTargetKey();}
}
