package com.atlanticpho.destiny2mod.client.effects;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Server event lifecycle only. Source-specific consumers may read an immutable
 * accepted-event snapshot; this class never draws substitute skill effects.
 * Original skill mesh/texture renderers are independent of this FX admission. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class GuardianElementEffects {
    private static final int LIMIT=256;
    private static final Set<String> PHASES=Set.copyOf(com.atlanticpho.destiny2mod.network.GuardianElementEffectPacket.PHASES);
    private record Identity(int owner,long event,String family) {}
    private record Seen(long serverTick,long until,boolean terminal) {}
    private record Effect(long hash,GuardianElement element,String phase,Vec3 position,Vec3 direction,float radius,
        long serverStart,long serverEnd,long until,boolean trackingReplay) {}
    /** Identity and original server deadline, after validation and deduplication.
     * Vec3 is immutable. Consumers cannot mutate the lifecycle through this view. */
    public record NativeEvent(int ownerId,long eventId,String family,long inventoryHash,GuardianElement element,
        String phase,Vec3 position,Vec3 direction,float radius,long serverStart,long serverEnd,boolean trackingReplay) {
        public NativeEvent(int ownerId,long eventId,String family,long inventoryHash,GuardianElement element,
                String phase,Vec3 position,Vec3 direction,float radius,long serverStart,long serverEnd){
            this(ownerId,eventId,family,inventoryHash,element,phase,position,direction,radius,serverStart,serverEnd,false);
        }
    }
    private static final LinkedHashMap<Identity,Effect> ACTIVE=new LinkedHashMap<>();
    private static final LinkedHashMap<Identity,Seen> SEEN=new LinkedHashMap<>();
    private static ClientLevel level;
    private static long accepted,duplicates,rejected;
    /** No property, config or old debug command can enable substitute VFX.
     * Replacing this admission requires an actual owned emitter/material route. */
    public static boolean authoredSkillEffectsAllowed(){return false;}
    public static boolean nativeSkillEmittersAdmitted(){return false;}
    private static void sync(){
        var current=Minecraft.getInstance().level;
        if(current!=level){level=current;ACTIVE.clear();SEEN.clear();accepted=duplicates=rejected=0;}
    }
    private static boolean point(Vec3 p){return p!=null&&Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z)
        &&Math.abs(p.x)<=30_000_000&&Math.abs(p.y)<=30_000_000&&Math.abs(p.z)<=30_000_000;}
    private static <T> void put(LinkedHashMap<Identity,T> map,Identity key,T value){
        if(!map.containsKey(key)&&map.size()>=LIMIT)map.remove(map.keySet().iterator().next());map.put(key,value);
    }
    /** Client-main-thread packet receiver. Stop-before-start is terminal for
     * the same identity, and tracking replays retain the server deadline. */
    public static void receive(int ownerId,long inventoryHash,GuardianElement element,String phase,Vec3 position,
        Vec3 direction,float radius,int durationTicks,long eventId,long serverTick){
        receive(ownerId,inventoryHash,element,phase,position,direction,radius,durationTicks,eventId,serverTick,false);
    }
    public static void receive(int ownerId,long inventoryHash,GuardianElement element,String phase,Vec3 position,
        Vec3 direction,float radius,int durationTicks,long eventId,long serverTick,boolean trackingReplay){
        sync();if(level==null)return;
        if(ownerId<0||inventoryHash<=0||inventoryHash>0xffffffffL||element==null||phase==null||!PHASES.contains(phase)
            ||!point(position)||!point(direction)||!Float.isFinite(radius)||radius<0||radius>16
            ||durationTicks<0||durationTicks>1200||eventId<=0||serverTick<0
            ||("beam".equals(phase)?position.distanceToSqr(direction)>128*128:direction.lengthSqr()>16*16)){rejected++;return;}
        String family=family(phase);
        var key=new Identity(ownerId,eventId,family);var old=SEEN.get(key);boolean stop=phase.endsWith("_stop");
        // A same-tick stop must win over its start (e.g. immediate cancellation).
        if(old!=null&&(old.terminal()||(stop?serverTick<old.serverTick():serverTick<=old.serverTick()))){duplicates++;return;}
        long now=level.getGameTime();
        if(serverTick>now&&serverTick-now>1200){rejected++;return;}
        put(SEEN,key,new Seen(serverTick,now+1240,stop));
        if(element==GuardianElement.STASIS&&inventoryHash==2625980631L&&(phase.equals("impact")||phase.equals("impact_child"))){
            if(!trackingReplay)com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.sickleImpact(
                    level.getEntity(ownerId),eventId,position,direction,serverTick,phase.equals("impact_child"));
            accepted++;return;
        }
        if(element==GuardianElement.STASIS&&inventoryHash==2625980631L&&phase.startsWith("field_")){
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.squall(
                level.getEntity(ownerId),eventId,position,direction,serverTick,durationTicks,stop,trackingReplay||phase.equals("field_actor"));
            accepted++;return;
        }
        if(element==GuardianElement.STASIS&&inventoryHash==2642597904L&&(phase.equals("field_actor")||stop)){
            com.atlanticpho.destiny2mod.client.render.StasisWorldActors.watcher(
                level,ownerId,eventId,position,direction,serverTick,durationTicks,stop,trackingReplay);
            accepted++;return;
        }
        if(element==GuardianElement.STASIS&&inventoryHash==3683904166L){
            int sequence=switch(phase){
                case "wrath_prepare" -> 0x80C3196D;
                case "impact" -> 0x80C3197D;
                case "wrath_hit" -> 0x80C31FC2;
                case "impact_child" -> 0x80C319D6;
                default -> 0;
            };
            if(sequence!=0){
                if(!trackingReplay)com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.wrath(
                        level.getEntity(ownerId),eventId,position,direction,serverTick,sequence);
                accepted++;return;
            }
        }
        if(element==GuardianElement.STASIS&&inventoryHash==1399218L&&(phase.startsWith("splinter_")
                ||phase.equals("impact")||phase.equals("impact_winter"))){
            boolean contact=phase.equals("splinter_contact")||phase.equals("splinter_stick");
            boolean attached=phase.equals("splinter_stick")||phase.startsWith("splinter_attached");
            if(!trackingReplay)com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.stasisEvent(
                    level.getEntity(ownerId),inventoryHash,eventId,position,direction,serverTick,
                    contact?0x80C3D2CC:phase.startsWith("splinter_crystal")?0x80C3D4AF:0x80C3D31C,phase.endsWith("_winter"),attached,(int)radius);
            accepted++;return;
        }
        if(element==GuardianElement.STASIS&&(phase.equals("impact")||phase.equals("impact_child"))){
            boolean alternate=phase.equals("impact_child");
            int seq=switch((int)inventoryHash){
                // 316D2 attack row +216 -> 39842 / 31761. The delayed payload
                // has a separate lifetime and must not replay this contact sequence.
                case 2028772231 -> alternate?0:0x80C31761;
                case 1399218 -> 0x80C3D478;
                case (int)2642597904L -> alternate?0x80C31B60:0x80C31B45;
                case 2021620139 -> alternate?(radius>0?0x80C31691:0x80C3168F):(radius>0?0x80C31696:0x80C31693);
                default -> 0;
            };
            if(seq!=0){
                if(!trackingReplay)com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.stasisEvent(
                    level.getEntity(ownerId),inventoryHash,eventId,position,direction,serverTick,seq,false,false);
                accepted++;return;
            }
        }
        if(element==GuardianElement.STASIS&&((inventoryHash==2934767477L||inventoryHash==2934767476L
                ||inventoryHash==668903197L)&&phase.equals("impact")||inventoryHash==668903197L&&phase.equals("impact_child"))){
            if(!trackingReplay)com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.stasisWave(
                level.getEntity(ownerId),inventoryHash,eventId,position,direction,serverTick,phase.equals("impact_child"));
            accepted++;return;
        }
        if(element==GuardianElement.STASIS&&(inventoryHash==3866705246L||inventoryHash==2031919264L)
                &&(phase.equals("field_actor")||phase.equals("field_stop")||inventoryHash==3866705246L&&(phase.equals("impact")||phase.equals("field_charged")))){
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.stasisPickup(
                level.getEntity(ownerId),inventoryHash,eventId,position,direction,serverTick,durationTicks,phase.equals("impact"),phase.equals("field_charged"),stop,trackingReplay);
            accepted++;return;
        }
        if(element==GuardianElement.STASIS&&inventoryHash==668903196L&&phase.equals("impact")){
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.iceflareImpact(
                level.getEntity(ownerId),eventId,position,direction,serverTick);
            accepted++;return;
        }
        if(element==GuardianElement.STASIS&&(inventoryHash==1341767667L||inventoryHash==2934767476L)
                &&(phase.equals("field_actor")||phase.equals("field_stop"))){
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.stasisAspect(
                level.getEntity(ownerId),inventoryHash,eventId,serverTick,durationTicks,stop,trackingReplay);
            accepted++;return;
        }
        if(element==GuardianElement.STASIS&&inventoryHash==1399216L&&family.equals("field")){
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.stasisField(
                level.getEntity(ownerId),eventId,position,serverTick,durationTicks,phase.equals("field_charged"),stop,trackingReplay);
            accepted++;return;
        }
        if(element==GuardianElement.VOID&&(stop||serverTick-now<=1200))
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.voidEvent(
                new NativeEvent(ownerId,eventId,family,inventoryHash,element,phase,position,direction,radius,serverTick,serverTick+durationTicks,trackingReplay));
        if(element==GuardianElement.SOLAR&&inventoryHash==com.atlanticpho.destiny2mod.ability.SolarPassives.GAMBLE
                &&("impact".equals(phase)||"impact_child".equals(phase))){
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.gamble(
                    level.getEntity(ownerId),inventoryHash,eventId,position,serverTick,"impact_child".equals(phase));
            return;
        }
        if(element==GuardianElement.SOLAR&&inventoryHash==com.atlanticpho.destiny2mod.ability.SolarPassives.SOL
                &&("field_start".equals(phase)||"field_stop".equals(phase))){
            if(!stop&&serverTick+durationTicks<=now){rejected++;return;}
            var owner=level.getEntity(ownerId);
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.sunspot(
                owner,inventoryHash,eventId,position,serverTick,durationTicks,stop);
            com.atlanticpho.destiny2mod.client.render.NativeArcSkillAudio.sunspot(
                inventoryHash,owner,eventId,position,serverTick,durationTicks,stop);
            accepted++;return;
        }
        if(element==GuardianElement.SOLAR&&inventoryHash==com.atlanticpho.destiny2mod.ability.SolarPassives.HELLION
                &&("field_start".equals(phase)||"field_stop".equals(phase)||"impact_child".equals(phase))){
            if(!stop&&(serverTick-now>1200||phase.equals("field_start")&&serverTick+durationTicks<=now)){rejected++;return;}
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.hellion(
                inventoryHash,level.getEntity(ownerId),eventId,phase,position,serverTick,durationTicks,trackingReplay);
            com.atlanticpho.destiny2mod.client.render.NativeArcSkillAudio.hellion(
                inventoryHash,level.getEntity(ownerId),eventId,phase,serverTick,durationTicks,trackingReplay);
            accepted++;return;
        }
        if(element==GuardianElement.SOLAR&&("field_start".equals(phase)||"field_stop".equals(phase)||"impact_child".equals(phase)||"impact".equals(phase))
                &&(inventoryHash==1051276351L||inventoryHash==362132289L||inventoryHash==362132290L)){
            if(!stop&&(serverTick-now>1200||phase.equals("field_start")&&serverTick+durationTicks<=now)){rejected++;return;}
            if(phase.startsWith("field_"))com.atlanticpho.destiny2mod.client.render.NativeArcSkillAudio.firesprite(
                inventoryHash,level.getEntity(ownerId),eventId,position,serverTick,durationTicks,stop,trackingReplay);
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.firesprite(
                level.getEntity(ownerId),inventoryHash,eventId,position,phase,serverTick,durationTicks);
            accepted++;return;
        }
        if(stop){ACTIVE.remove(key);accepted++;return;}
        // A server tick may be just ahead of this client's clock. Retain the
        // actual server end, including that future start, rather than expiring
        // a one-tick impact exactly when its source particle should be born.
        // Golden's original source Works/tails outlive this short generic
        // transport window. Forward the admitted event before its ACTIVE TTL
        // check; the dedicated consumer owns source time and de-duplication.
        if((inventoryHash==375052468L||inventoryHash==375052469L)
                &&("beam".equals(phase)||"impact".equals(phase)))
            com.atlanticpho.destiny2mod.client.render.NativeGoldenProjectilePresentation.receive(
                new NativeEvent(ownerId,eventId,family,inventoryHash,element,phase,position,direction,radius,serverTick,serverTick+durationTicks,trackingReplay));
        if(element==GuardianElement.SOLAR&&"impact".equals(phase))
            com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime.acceptedImpact(
                new NativeEvent(ownerId,eventId,family,inventoryHash,element,phase,position,direction,radius,serverTick,serverTick+durationTicks,trackingReplay));
        long remaining=durationTicks-(now-serverTick);
        if(remaining<=0){rejected++;return;}
        put(ACTIVE,key,new Effect(inventoryHash,element,phase,position,direction,radius,
            serverTick,serverTick+durationTicks,now+remaining,trackingReplay));accepted++;
    }
    /** Client-main-thread snapshot for explicitly admitted source profiles.
     * Stops are removed by receive; expiry is checked here as well as at tick,
     * so a draw consumer cannot revive a stale event or restart its deadline. */
    private static String family(String phase){return phase.startsWith("field_")?"field":phase.startsWith("super_")?"super":phase.startsWith("impact")?"impact":phase;}
    /** Source consumers retain an impact after its transport window expires.
     * A terminal with the same identity can still retire that source birth. */
    public static boolean nativeEventStopped(int ownerId,long eventId,String phase){
        sync();var seen=SEEN.get(new Identity(ownerId,eventId,family(phase)));return seen!=null&&seen.terminal();
    }
    public static boolean nativeEventLive(NativeEvent event){
        sync();
        if(level==null)return false;
        var key=new Identity(event.ownerId(),event.eventId(),event.family());
        var active=ACTIVE.get(key);
        if(active==null||level.getGameTime()>=active.until()||active.serverStart()!=event.serverStart()
                ||active.hash()!=event.inventoryHash()||active.element()!=event.element()||!active.phase().equals(event.phase()))return false;
        var seen=SEEN.get(key);
        return seen==null||!seen.terminal();
    }
    public static List<NativeEvent> nativeEvents(){return nativeEvents(0,false);}
    public static List<NativeEvent> nativeEvents(long inventoryHash){return nativeEvents(inventoryHash,true);}
    private static List<NativeEvent> nativeEvents(long inventoryHash,boolean selected){
        sync();if(level==null)return List.of();long now=level.getGameTime();
        ACTIVE.values().removeIf(e->now>=e.until());
        List<NativeEvent> result=null;
        for(var entry:ACTIVE.entrySet()){
            var key=entry.getKey();var e=entry.getValue();
            if(selected&&e.hash()!=inventoryHash)continue;
            if(result==null)result=new ArrayList<>();
            result.add(new NativeEvent(key.owner(),key.event(),key.family(),e.hash(),e.element(),e.phase(),
                e.position(),e.direction(),e.radius(),e.serverStart(),e.serverEnd(),e.trackingReplay()));
        }
        return result==null?List.of():List.copyOf(result);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){
        sync();if(level==null)return;long now=level.getGameTime();
        ACTIVE.values().removeIf(e->now>=e.until());SEEN.values().removeIf(s->now>=s.until());
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){
        ACTIVE.clear();SEEN.clear();level=null;
    }
    public static Map<String,Long> snapshot(){
        sync();return Map.of("active",(long)ACTIVE.size(),"dedup_tombstones",(long)SEEN.size(),
            "accepted",accepted,"duplicates",duplicates,"rejected",rejected,"native_fx_draws",0L,"substitute_fx_draws",0L);
    }
    private GuardianElementEffects(){}
}
