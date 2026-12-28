package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import java.io.*;
import java.util.*;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Reload-scoped compressed records. Decode only when a consumer requests one. */
final class SkillInputBundle implements ResourceProvider {
    private static final ResourceLocation ARCHIVE=ResourceLocation.parse("destiny2mod:skill_inputs/v2.bin");
    private static final String ROOT="native_skills/";
    private static final int MAX_ENTRY=16<<20;
    private final ResourceProvider origin;
    final boolean bundled;
    private Map<ResourceLocation,Entry> entries;

    private SkillInputBundle(ResourceProvider origin,boolean bundled,Map<ResourceLocation,Entry> entries){
        this.bundled=bundled;
        this.origin=origin;
        this.entries=entries;
    }

    private record Entry(int length,byte[] payload){
        byte[] bytes()throws IOException {
            if(length==payload.length)return payload; // read-only resource bytes, shared by archive aliases
            var data=new byte[length];
            var z=new Inflater();
            try{
                z.setInput(payload);
                if(z.inflate(data)!=length || !z.finished())throw new IOException("Incomplete skill record");
                return data;
            }catch(DataFormatException e){
                throw new IOException("Corrupt skill record",e);
            }finally{z.end();}
        }
    }

    static ResourceProvider open(ResourceProvider provider)throws IOException {
        var archive=provider.getResource(ARCHIVE);
        if(archive.isEmpty())return provider; // Unpacked authoring and test packs.
        long start=System.nanoTime();
        Map<ResourceLocation,Entry> entries;
        int payloadCount;
        long stored=0;
        try(var in=new DataInputStream(new BufferedInputStream(archive.get().open(),131072))){
            if(in.readInt()!=0x44325302)throw new IOException("Invalid skill archive version");
            int count=in.readInt();
            if(count<1||count>262144)throw new IOException("Invalid skill record count");
            entries=HashMap.newHashMap(count);
            var payloads=new ArrayList<Entry>(count);
            for(int i=0;i<count;i++){
                var id=ResourceLocation.fromNamespaceAndPath("destiny2mod",ROOT+in.readUTF());
                int index=in.readInt();
                if(index<0||index>payloads.size())throw new IOException("Invalid skill reference "+id);
                if(index==payloads.size()){
                    int length=in.readInt(),size=in.readInt();
                    if(length<0||length>MAX_ENTRY||size<0||size>length||(stored+=size)>(256L<<20))
                        throw new IOException("Invalid skill payload size "+id);
                    byte[] data=new byte[size];
                    in.readFully(data);
                    payloads.add(new Entry(length,data));
                }
                entries.put(id,payloads.get(index));
            }
            payloadCount=payloads.size();
        }
        // A packed install has no loose overrides. For overlay packs, resolve
        // only requested records through MC, never enumerate the skill tree.
        boolean bundled="mod/destiny2mod".equals(archive.get().sourcePackId())
                && provider instanceof net.minecraft.server.packs.resources.ResourceManager manager
                && manager.listPacks().noneMatch(p->!p.packId().equals("mod/destiny2mod")
                    &&p.getNamespaces(net.minecraft.server.packs.PackType.CLIENT_RESOURCES).contains("destiny2mod"));
        Destiny2Mod.LOGGER.debug("[SkillBundle] paths={} payloads={} stored={} bundled={} prepareMs={}",
                entries.size(),payloadCount,stored,bundled,(System.nanoTime()-start)/1_000_000);
        return new SkillInputBundle(provider,bundled,entries);
    }

    byte[] read(ResourceLocation id)throws IOException {
        var entry=entries.get(id);
        if(entry==null)return null;
        if(!bundled){
            var loose=origin.getResource(id);
            if(loose.isPresent())try(var in=loose.get().open()){return in.readAllBytes();}
        }
        return entry.bytes();
    }

    void release(){entries=Map.of();}

    @Override public Optional<Resource> getResource(ResourceLocation id){
        return origin.getResource(id);
    }
}
