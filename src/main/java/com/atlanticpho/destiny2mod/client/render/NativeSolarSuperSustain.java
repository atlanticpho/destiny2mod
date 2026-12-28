package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Parallel, zero-delay Work6 and Work18 children under the original ability_state
 * range. Only these children have recovered inputs. The paid MC episode supplies
 * state 1 and the budget fraction. weapon_down targets ordinary equipment only. */
public final class NativeSolarSuperSustain implements AutoCloseable {
    record Source(ResourceLocation resource, NativeSolarSourceGroup.Range gate,
                  NativeSolarWork6.Definition sound, int equipmentWork) {}
    private static final int ENERGY=0x5033FF29, RELATION=0xE729F6E8;
    private static Map<Integer,Source> sources=Map.of();
    static void install(Map<Integer,Source> prepared){sources=prepared;}
    private static int hex(JsonObject row,String field){return Integer.parseUnsignedInt(row.get(field).getAsString(),16);}
    private static ByteBuffer bytes(JsonObject row,String field,int size)throws IOException {
        byte[] raw=HexFormat.of().parseHex(row.get(field).getAsString());
        if(raw.length!=size)throw new IOException("Wrong Solar source width "+field);
        return ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
    }
    static void prepare(ResourceLocation id,JsonObject profile,Map<Integer,Source> result)throws IOException {
        for(var item:profile.getAsJsonArray("works")){
            var row=item.getAsJsonObject();
            int sequence=hex(row,"sequence"),work=row.get("work").getAsInt(),parent=row.get("parent_group").getAsInt();
            var equipment=row.getAsJsonObject("equipment");
            var action=bytes(equipment,"original44",44);
            var sound=bytes(row,"original112",112);
            var group=bytes(row,"gate84",84);
            if(group.getInt(76)!=0x8B399753||group.get(28)!=6||group.getInt(80)!=0
                    ||action.getInt(28)!=18||action.getInt(32)!=255||action.getInt(36)!=0x13D833A4||action.getInt(40)!=1
                    ||sound.getInt(28)!=6||sound.getInt(32)!=255||sound.getLong(88)!=Long.parseUnsignedLong(row.get("hash64").getAsString(),16)
                    ||action.getInt(4)!=(parent<<16)||sound.getInt(4)!=(parent<<16)
                    ||action.getInt(8)!=16||sound.getInt(8)!=8||group.getInt(8)!=16)
                throw new IOException("Solar sustain gate, ownership or action changed");
            for(var record:List.of(group,sound,action))
                if(record.getLong(12)!=0||record.getLong(20)!=0)throw new IOException("Timed Solar child needs its own clock");
            var gate=new NativeSolarSourceGroup.Range(group.getFloat(64),group.getFloat(68));
            if(!gate.contains(1)||gate.contains(0))throw new IOException("Solar paid state outside authored range");
            var routes=row.getAsJsonArray("routes");
            var r=routes.get(0).getAsJsonObject();
            if(routes.size()!=1||r.get("kind").getAsInt()!=0)throw new IOException("Expected one owner route");
            var route=new NativeSolarWork6.Route(r.get("offset").getAsInt(),0,hex(r,"socket_name"));
            var parameters=new ArrayList<NativeSolarWork6.Parameter>();
            for(var p:row.getAsJsonArray("parameters")){
                var param=p.getAsJsonObject();
                parameters.add(new NativeSolarWork6.Parameter(param.get("offset").getAsInt(),hex(param,"name"),param.get("bound_input").getAsInt()));
            }
            if(parameters.size()!=2||parameters.getFirst().originalName()!=ENERGY||parameters.getLast().originalName()!=RELATION)
                throw new IOException("Unbound Solar sustain parameters");
            var def=new NativeSolarWork6.Definition(sequence,work,row.get("offset").getAsInt(),hex(row,"sound"),
                    hex(row,"entry_event"),hex(row,"companion_event"),List.of(route),parameters);
            if(def.companionEvent()==NativeSolarWork6.EMPTY_NAME||result.putIfAbsent(sequence,
                    new Source(id,gate,def,equipment.get("work").getAsInt()))!=null)
                throw new IOException("Missing stop event or repeated Solar sustain sequence");
        }
    }

    private final Source source;
    private final Entity owner;
    private final long cast,inventory;
    private NativeSolarMcAudioPlayback playback;
    private int handle=-1;
    private boolean ended,lowered;
    private float energy=Float.NaN,relation=Float.NaN;
    NativeSolarSuperSustain(Entity owner,long cast,long inventory,int sequence){
        this.owner=owner;this.cast=cast;this.inventory=inventory;this.source=Objects.requireNonNull(sources.get(sequence));
    }
    void frame(float relationship){
        if(!ended&&owner instanceof LivingEntity living){
            var state=NativeRoamingSuperClient.state(living);
            if(state!=null&&state.castId()==cast&&state.inventoryHash()==inventory&&state.maximum()>0&&state.consumesWeapons()){
                float fraction=(float)state.remaining()/state.maximum();
                lowered=source.gate().contains(1);
                if(lowered&&fraction>=0&&fraction<=1){
                    if(playback==null){
                        playback=new NativeSolarMcAudioPlayback(owner,cast^source.sound().workIndex(),source.resource(),owner::position);
                        var params=List.of(new NativeSolarWork6.ParameterValue(ENERGY,fraction),
                                new NativeSolarWork6.ParameterValue(RELATION,relationship));
                        handle=playback.startControlled(source.sound(),null,NativeSolarAudioParameters.ownedWork6(params,-1,null));
                    }else{
                        if(fraction!=energy)playback.parameter(handle,ENERGY,fraction);
                        if(relationship!=relation)playback.parameter(handle,RELATION,relationship);
                    }
                    energy=fraction;relation=relationship;
                }
            }
        }
        if(playback!=null)playback.frame(1f/60);
    }
    void end(){
        if(ended)return;
        ended=true;lowered=false;
        if(handle!=-1){playback.stop(handle,-1,4);handle=-1;}
    }
    boolean idle(){return playback==null||playback.idle();}
    @Override public void close(){end();if(playback!=null)playback.close();}
    public static boolean suppressesEquipment(LivingEntity actor){
        var sustain=current(actor);
        return sustain!=null&&sustain.lowered;
    }
    public static String diagnostic(LivingEntity actor){
        var s=current(actor);
        return s==null?"inactive":"W"+s.source.sound().workIndex()+"/W"+s.source.equipmentWork()
                +" energy="+s.energy+" relation="+s.relation+" handle="+s.handle;
    }
    private static NativeSolarSuperSustain current(LivingEntity actor){
        if(!(actor instanceof net.minecraft.world.entity.player.Player)||actor.isRemoved())return null;
        var state=NativeRoamingSuperClient.state(actor);
        if(state==null||!state.consumesWeapons())return null;
        NativeSolarSuperSustain sustain;
        if(state.inventoryHash()==com.atlanticpho.destiny2mod.network.DaybreakFxPacket.INVENTORY){
            var cast=NativeDaybreakFxPresentation.CASTS.get(new NativeSolarGrenadeOwner.Identity(actor.getId(),state.castId()));
            sustain=cast==null?null:cast.sustain;
        }else if(state.inventoryHash()==NativeHammerOfSolPresentation.INVENTORY_HASH){
            sustain=NativeHammerOfSolPresentation.sustain(actor.getId(),state.castId());
        }else return null;
        return sustain!=null&&sustain.owner==actor?sustain:null;
    }
}
