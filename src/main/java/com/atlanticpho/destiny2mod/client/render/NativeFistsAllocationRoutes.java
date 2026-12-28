package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.*;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

/** Original routes split by selected group, so an unqueried named socket does
 * not preempt a different source Work. Arrays/order/flags/localSRT remain exact. */
final class NativeFistsAllocationRoutes {
    record Prepared(NativeSolarRoutes.Definition source,List<NativeSolarRoutes.Definition> selectors) {}
    static Prepared prepare(NativeSolarRoutes.Definition source){
        var selectors=new ArrayList<NativeSolarRoutes.Definition>(source.groups().size());
        for(int selector=0;selector<source.groups().size();selector++){
            // Keep the source group indexes and physical slots, while only
            // evaluating the selected group's descriptors.
            var group=source.groups().get(selector);
            var groups=List.of(new NativeSolarRoutes.Group(group.sourceOffset(),group.start(),group.count(),0,group.routeCount(),group.flags()));
            var routes=source.routes().subList(group.firstRoute(),group.firstRoute()+group.routeCount());
            selectors.add(new NativeSolarRoutes.Definition(source.sequence(),groups,routes,source.initialPoses(),source.initialFlags(),source.initialExternalPoses()));
        }
        return new Prepared(source,List.copyOf(selectors));
    }
    private static volatile Map<Integer,Prepared> SOURCES=Map.of();
    static void install(NativeSolarSourceAssets assets)throws IOException{
        var routes=new LinkedHashMap<Integer,Prepared>();
        for(String parameter:List.of("arc_fists_all_action_routes","arc_fists_surface_impact_routes"))
            for(var raw:assets.installationParameter(parameter).getAsJsonArray("sequences")){
                var source=NativeSolarRoutes.read(raw.getAsJsonObject());
                routes.put(source.sequence(),prepare(source));
            }
        var start=NativeSolarRoutes.read(assets.installationParameter("arc_fists_start_routes"));
        routes.put(start.sequence(),prepare(start));
        for(var raw:assets.installationParameter("arc_fists_model_linked_timeline").getAsJsonArray("sequences")){
            String tag=raw.getAsJsonObject().get("sequence").getAsString();
            int sequence=Integer.parseUnsignedInt(tag,16);
            routes.put(sequence,prepare(modelLinkedDefinition(sequence,assets.originalResource(tag))));
        }
        SOURCES=routes;
    }
    static void clear(){SOURCES=Map.of();}
    static Prepared installed(int sequence){return Objects.requireNonNull(SOURCES.get(sequence),"Actual Fists route definitions not installed");}
    static NativeSolarRoutes.Definition modelLinkedDefinition(int sequence,byte[] pinnedSource)throws IOException{
        var bytes=ByteBuffer.wrap(pinnedSource).order(ByteOrder.LITTLE_ENDIAN);
        int runtime=resource(bytes,16,0x80809479),definition=resource(bytes,24,0x80808179);
        var groups=new ArrayList<NativeSolarRoutes.Group>();
        for(int at:array(bytes,definition+0x230,6))groups.add(new NativeSolarRoutes.Group(at,
            unsigned(bytes,at),unsigned(bytes,at+1),unsigned(bytes,at+2),unsigned(bytes,at+3),
            Short.toUnsignedInt(bytes.getShort(at+4))));
        var routes=new ArrayList<NativeSolarRoutes.Route>();
        for(int at:array(bytes,definition+0x240,16))routes.add(new NativeSolarRoutes.Route(at,
            unsigned(bytes,at),unsigned(bytes,at+1),unsigned(bytes,at+2),
            Short.toUnsignedInt(bytes.getShort(at+4)),bytes.getInt(at+8),unsigned(bytes,at+12)));
        var poses=poses(bytes,array(bytes,runtime+0x290,32));
        var flags=new ArrayList<Integer>();
        for(int at:array(bytes,runtime+0x2A0,2))flags.add(Short.toUnsignedInt(bytes.getShort(at)));
        return new NativeSolarRoutes.Definition(sequence,groups,routes,poses,flags,
            poses(bytes,array(bytes,runtime+0x280,32)));
    }
    private static int unsigned(ByteBuffer bytes,int at){return Byte.toUnsignedInt(bytes.get(at));}
    private static int resource(ByteBuffer bytes,int at,int schema)throws IOException{
        long target=(long)at+bytes.getLong(at);
        if(target<4||target>bytes.limit()-4||bytes.getInt((int)target-4)!=schema)
            throw new IOException("Different original Fists route component schema");
        return (int)target;
    }
    private static int[] array(ByteBuffer bytes,int at,int stride)throws IOException{
        if(at<0||at>bytes.limit()-16)throw new IOException("Original Fists route array outside component");
        long count=Integer.toUnsignedLong(bytes.getInt(at));
        if(count==0)return new int[0];
        long first=(long)at+8+bytes.getLong(at+8)+16;
        if(first<0||first>bytes.limit()||count>(bytes.limit()-first)/stride)
            throw new IOException("Original Fists route array outside component");
        var offsets=new int[(int)count];
        for(int i=0;i<offsets.length;i++)offsets[i]=(int)(first+(long)i*stride);
        return offsets;
    }
    private static List<NativeSolarWork33.Pose> poses(ByteBuffer bytes,int[] offsets){
        var result=new ArrayList<NativeSolarWork33.Pose>(offsets.length);
        for(int at:offsets)
            result.add(new NativeSolarWork33.Pose(bytes.getFloat(at),bytes.getFloat(at+4),bytes.getFloat(at+8),bytes.getFloat(at+12),
                bytes.getFloat(at+16),bytes.getFloat(at+20),bytes.getFloat(at+24),bytes.getFloat(at+28)));
        return result;
    }
    private final NativeSolarRoutes.Definition source;private final NativeSolarRoutes.Inputs actual;
    private final List<NativeSolarRoutes.Definition> selectors;
    private final com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath math;
    private final Map<Integer,NativeSolarRoutes> selected=new LinkedHashMap<>();
    private final Map<Integer,NativeSolarWork33.Pose> actualExternal=new LinkedHashMap<>();
    NativeFistsAllocationRoutes(int sequence,NativeSolarRoutes.Inputs actualInputs,com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath actualMath){
        this(installed(sequence),actualInputs,actualMath);
    }
    NativeFistsAllocationRoutes(Prepared prepared,NativeSolarRoutes.Inputs actualInputs,com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath actualMath){
        source=prepared.source();selectors=prepared.selectors();
        actual=Objects.requireNonNull(actualInputs);
        math=Objects.requireNonNull(actualMath);
    }
    private NativeSolarRoutes route(int selector){
        return selected.computeIfAbsent(selector,index -> {
            var routes = new NativeSolarRoutes(selectors.get(index), actual, math);
            actualExternal.forEach(routes::storeOriginalExternalPose);
            return routes;
        });
    }
    List<NativeSolarWork33.Pose> poses(int selector){return route(selector).refreshed(0,0,25).stream().map(NativeSolarLightView.RoutedPose::pose).toList();}
    /** Current190D420 (original1912900) compacts Work4 physical arrays only
     *when routeFlags0 bit0 is set. A zero-result descriptor pose is not a
     *positive physical location; other route consumers retain their own rules. */
    List<NativeSolarWork33.Pose> particlePoses(int selector){return route(selector).refreshed(0,0,25).stream().filter(row->(row.flags0()&1)!=0).map(NativeSolarLightView.RoutedPose::pose).toList();}
    void publishOriginalExternal(int selector,NativeSolarWork33.Pose actualPose){actualExternal.put(selector,Objects.requireNonNull(actualPose));for(var r:selected.values())r.storeOriginalExternalPose(selector,actualPose);}
    NativeSolarRoutes.Definition original(){return source;}
}
