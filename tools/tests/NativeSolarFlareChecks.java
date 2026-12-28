package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;
import net.minecraft.server.packs.resources.Resource;

/** CPU-only source selection, scope layout, query ownership and retirement. */
public final class NativeSolarFlareChecks {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    static final class Backend implements NativeSolarOcclusionQueries.Backend {
        final HashSet<Integer> live=new HashSet<>();
        int draws,starts,ends,tests;
        public boolean reserve(int r,int i){check(live.add(r*256+i));return true;}
        public void release(int r,int i){check(live.remove(r*256+i));}
        public NativeSolarOcclusionQueries.Receipt poll(int r,int i){
            check(live.contains(r*256+i));
            return new NativeSolarOcclusionQueries.Receipt(true,0);
        }
        public void begin(int r,int i){check(live.contains(r*256+i));starts++;}
        public void end(int r,int i){ends++;}
        public void beginPredicate(int r,int i){check(live.contains(r*256+i));tests++;}
        public void endPredicate(){}
    }

    static void histories(boolean predicate){
        var backend=new Backend();
        var queries=new NativeSolarOcclusionQueries(backend,()->0,predicate);
        for(int frame=0;frame<4;frame++){
            queries.beginFrame(2,1280,720);
            for(int i=0;i<256;i++){
                queries.request(i,10);
                queries.drawQuery(i,()->{});
                queries.drawFlare(i,()->backend.draws++);
            }
        }
        check(backend.live.size()==512&&backend.starts==1024&&backend.ends==1024);
        check(backend.tests==(predicate?1024:0)&&backend.draws==(predicate?1024:512));
        for(int i=0;i<256;i+=2)queries.retireMcEffect(i);
        check(backend.live.size()==256);
        queries.releaseOriginal1F09e0();
        check(backend.live.isEmpty());
    }

    public static void main(String[] args)throws Exception{
        histories(true);histories(false);
        var scope=ByteBuffer.allocate(208).order(ByteOrder.LITTLE_ENDIAN);
        for(int i=0;i<52;i++)scope.putFloat(i*4,i+0.25f);
        var map=new HashMap<String,float[]>();
        var keys=new java.util.LinkedHashSet<String>();
        for(int i=0;i<52;i++)keys.add("69:"+i+":float");
        for(int i=0;i<13;i++)keys.add("69:"+i+":vec4");
        for(int i=0;i<10;i++)keys.add("69:"+i+":mat4");
        var progress=new HashMap<String,float[]>();
        for(var input:NativeSolarWork39Pass.scopeInputs(keys)){
            var lanes=new float[Math.max(4,input.lanes())];
            for(int i=0;i<lanes.length;i++)lanes[i]=scope.getFloat(input.offset()+(input.lanes()==1?0:4*i));
            map.put(input.key(),lanes);
            input.progress(0.75f,progress);
        }
        check(progress.size()==75);
        for(int i=0;i<52;i++){
            for(float value:progress.get("69:"+i+":float"))check(value==(i==21?0.75f:0));
            if(i<13)for(int k=0;k<4;k++)check(progress.get("69:"+i+":vec4")[k]==(4*i+k==21?0.75f:0));
            if(i<10)for(int k=0;k<16;k++)check(progress.get("69:"+i+":mat4")[k]==(4*i+k==21?0.75f:0));
        }
        check(map.size()==75);
        for(int i=0;i<52;i++){
            for(float lane:map.get("69:"+i+":float"))check(lane==i+0.25f);
            if(i<13)for(int lane=0;lane<4;lane++)check(map.get("69:"+i+":vec4")[lane]==4*i+lane+0.25f);
            if(i<10)for(int lane=0;lane<16;lane++)check(map.get("69:"+i+":mat4")[lane]==4*i+lane+0.25f);
        }
        Path root=Path.of(args[0]);
        var assets=NativeSolarSourceAssets.read(id->{
            var path=root.resolve(id.getNamespace()).resolve(id.getPath());
            return Files.isRegularFile(path)?Optional.of(new Resource(null,()->Files.newInputStream(path))):Optional.empty();
        });
        var s=assets.flareSources;
        check(s.base.elements().size()==3&&s.fists.elements().size()==2&&s.well.elements().size()==1);
        check(s.rifts.size()==2&&s.rifts.values().stream().allMatch(d->d.elements().size()==4));
        check(s.healing!=null&&s.warlock!=null);
        var groups=java.util.List.of(s.tripmine,s.hammer,s.proximity,s.hammerOfSol,s.maul);
        for(var group:groups){
            check(!group.isEmpty());
            for(var definition:group.values()){
                check(definition.parameters().size()==definition.elements().size()+1);
                for(var element:definition.elements()){
                    String tag=String.format("%08X",element.material());
                    check(assets.stage(tag,"Vertex").source().material().equals(tag));
                    check(assets.stage(tag,"Pixel").source().material().equals(tag));
                }
            }
        }
        System.out.println("PASS Work39 scope=75 histories=2 groups="+groups.stream().map(java.util.Map::size).toList());
    }
}
