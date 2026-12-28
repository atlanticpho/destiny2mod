package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;

/** Executes the production route cache and Golden's production absent-sample
 * adapter on the full exported tables. Controlled poses represent publication
 * availability, not a client render or native joint-animation acceptance. */
public final class GoldenActivationRouteReadinessCheck {
    private static JsonObject read(Path source,String name)throws IOException {
        if(Files.isDirectory(source))return JsonParser.parseString(Files.readString(source.resolve(name))).getAsJsonObject();
        String path="assets/destiny2mod/native_skills/hunter_golden/activation_source/parameter/"+name;
        try(var jar=new ZipFile(source.toFile())){
            var entry=jar.getEntry(path);if(entry==null)throw new IOException("Candidate JAR missing "+path);
            try(var stream=jar.getInputStream(entry)){return JsonParser.parseString(new String(stream.readAllBytes(),StandardCharsets.UTF_8)).getAsJsonObject();}
        }
    }
    private static NativeSolarWork33.Pose pose(float marker){return new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{marker,marker+1,marker+2,1});}
    private static List<NativeSolarWork33.Pose> poses(JsonArray rows){var out=new ArrayList<NativeSolarWork33.Pose>();for(var value:rows){var row=value.getAsJsonArray();float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat((int)row.get(i).getAsLong());p[i]=Float.intBitsToFloat((int)row.get(i+4).getAsLong());}out.add(new NativeSolarWork33.Pose(q,p));}return out;}
    private static NativeSolarRoutes.Definition definition(JsonObject source){
        var groups=new ArrayList<NativeSolarRoutes.Group>();for(var v:source.getAsJsonArray("groups")){var r=v.getAsJsonObject();var f=r.getAsJsonArray("fields");groups.add(new NativeSolarRoutes.Group(r.get("offset").getAsInt(),f.get(0).getAsInt(),f.get(1).getAsInt(),f.get(2).getAsInt(),f.get(3).getAsInt(),f.get(4).getAsInt()));}
        var routes=new ArrayList<NativeSolarRoutes.Route>();for(var v:source.getAsJsonArray("routes")){var r=v.getAsJsonObject();routes.add(new NativeSolarRoutes.Route(r.get("offset").getAsInt(),r.get("kind").getAsInt(),r.get("start").getAsInt(),r.get("count").getAsInt(),r.get("flags").getAsInt(),Integer.parseUnsignedInt(r.get("name").getAsString(),16),r.get("actor").getAsInt()));}
        var flags=new ArrayList<Integer>();for(var value:source.getAsJsonArray("flags"))flags.add(value.getAsInt());
        return new NativeSolarRoutes.Definition(Integer.parseUnsignedInt(source.get("sequence").getAsString(),16),groups,routes,poses(source.getAsJsonArray("poses")),flags,poses(source.getAsJsonArray("external")));
    }
    private static final class Publication implements NativeSolarRoutes.Inputs {
        int revision;boolean chest,hand;NativeSolarWork33.Pose owner=pose(10),body=pose(30),right=pose(50);
        @Override public NativeSolarWork33.Pose ownerPose(){return owner;}
        @Override public int entityPoseRevision48(){return revision;}
        @Override public float[] actorAttachmentPosition(){return null;}
        @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return new NativeSolarRoutes.Socket(){
            @Override public boolean componentPresent(){return true;}
            @Override public boolean descriptorPresent(){return selector==0&&(name==0x973771A3||name==0x6DFE676D||name==0xBB30B1A8);}
            @Override public NativeSolarRoutes.SocketSample sample(int capacity,int sourceMode){
                boolean published=name==0x973771A3||name==0x6DFE676D&&chest||name==0xBB30B1A8&&hand;
                if(!descriptorPresent()||!published||capacity==0)return NativeHunterGoldenActivationPresentation.socketSample(owner,List.of());
                var local=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream().filter(r->r.name28()==name&&r.condition20()==0).findFirst().orElseThrow().local();
                return NativeHunterGoldenActivationPresentation.socketSample(owner,List.of(NativeSolarSocketMath.compose(name==0x973771A3?owner:name==0x6DFE676D?body:right,local)));
            }
        };}
    }
    public static void main(String[] args)throws Exception {
        var root=Path.of(args[0]);var math=new NativeSolarFloatMath(Path.of(args[1]));
        var source=read(root,"routes.json");
        var admission=read(root,"admission.json");
        var emitters=read(root,"emitters.json");
        int queries=0,workCases=0;
        for(var value:source.getAsJsonArray("sequences")){
            var row=value.getAsJsonObject();String tag=row.get("sequence").getAsString();var def=definition(row);
            if(def.groups().size()!=10||def.routes().size()!=10)throw new AssertionError("Actual original route inventory changed");
            var workSelectors=new LinkedHashMap<Integer,Set<Integer>>();
            for(var entry:admission.getAsJsonArray("admitted")){var a=entry.getAsJsonObject();if(a.get("sequence").getAsString().equals(tag))workSelectors.put(a.get("work").getAsInt(),new LinkedHashSet<>());}
            for(var entry:emitters.getAsJsonArray("works")){var e=entry.getAsJsonObject();int index=e.get("work_index").getAsInt();if(!e.get("sequence").getAsString().equals(tag)||!workSelectors.containsKey(index))continue;for(var p:e.getAsJsonArray("particles"))for(var s:p.getAsJsonObject().getAsJsonArray("selectors"))workSelectors.get(index).add(s.getAsInt());}
            if(workSelectors.size()!=30)throw new AssertionError("Admitted original Work inventory changed "+workSelectors.size());
            for(var entry:Map.of(3,Set.of(2,3),5,Set.of(2),7,Set.of(2),27,Set.of(4,5,3),34,Set.of(1),37,Set.of(1)).entrySet())
                if(!entry.getValue().equals(workSelectors.get(entry.getKey())))throw new AssertionError("Original Golden particle selectors changed "+entry.getKey());
            for(int index:new int[]{2,10,13,14,15,16,17,18,19})if(!Set.of(2,index==2||index==10||index==17?3:1).equals(workSelectors.get(index)))throw new AssertionError("Remaining Golden original selectors changed "+index);
            for(String view:List.of("FIRST_PERSON","THIRD_PERSON")){
                var input=new Publication();var cache=new NativeSolarRoutes(def,input,math);
                // Reuse this cache through missing -> ready -> missing. Every
                // combination is exercised for both views; no all-ready-only
                // assumption can conceal an absent frame or retained bit0.
                boolean[][] frames={{false,false},{true,false},{true,true},{false,true},{false,false},{false,true},{true,true},{false,false}};
                for(int frame=0;frame<frames.length;frame++){
                    input.revision++;input.chest=frames[frame][0];input.hand=frames[frame][1];input.owner=pose(10+frame);
                    boolean[] expected={true,input.chest,input.hand,true,true,true,input.chest,true,input.hand,false};
                    var valid=new HashMap<Integer,Boolean>();
                    for(int selector=0;selector<10;selector++)for(int mode=0;mode<=1;mode++){
                        var result=cache.refreshed(selector,mode,25);queries++;
                        boolean ready=result.stream().anyMatch(p->(p.flags0()&1)!=0&&p.pose()!=null);
                        if(ready!=expected[selector])throw new AssertionError(tag+" "+view+" frame="+frame+" selector="+selector+" mode="+mode+" invalid publication became ready/stayed cached");
                        if(!expected[selector]&&result.stream().anyMatch(p->(p.flags0()&1)!=0))throw new AssertionError("Missing socket retained valid bit");
                        if(mode==0)valid.put(selector,ready);
                    }
                    for(var work:workSelectors.entrySet()){
                        boolean ready=work.getValue().stream().allMatch(s->valid.getOrDefault(s,false));workCases++;
                        if(!input.hand&&work.getValue().contains(2)&&ready)throw new AssertionError("Missing hand Work admitted");
                        if(!input.chest&&work.getValue().contains(1)&&ready)throw new AssertionError("Missing chest Work admitted");
                        if(!input.chest&&input.hand&&work.getValue().contains(2)&&!work.getValue().contains(1)&&!ready)throw new AssertionError("Missing unrelated chest blocks ready hand Work");
                    }
                    if(cache.refreshed(9,0,25).stream().anyMatch(p->(p.flags0()&1)!=0))throw new AssertionError("Unknown CD887E07 was admitted");
                    if(!valid.get(0))throw new AssertionError("Unrelated missing socket blocks actual root");
                }
                System.out.println(tag+" "+view+" full_original_groups=10 routes=10 frames=8 ready_then_missing_bit0_cleared=true unknown_CD887E07_unadmitted=true independent_selectors=true");
            }
        }
        System.out.println("PASS_production_route_reader_and_absent_sample_adapter queries="+queries+" admitted_work_selector_cases="+workCases+" MC_run=false visual_acceptance=false");
    }
}
