package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.util.*;
import net.minecraft.client.player.AbstractClientPlayer;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Paid Staff lifetime and original819D sockets. The shared held capture owns
 * the final prop transform consumed by both native mesh and socket effects. */
final class NativeArcStaffEnergySource {
    static final long INVENTORY=3769507633L;
    private record Lease(AbstractClientPlayer owner,long cast,NativeSkillCastClock clock) {}
    private static final Map<Integer,Lease> LEASES=new LinkedHashMap<>();
    private static final Quaternionf SOURCE_TO_MODEL=new Quaternionf(.5f,.5f,-.5f,.5f);
    private static final Quaternionf MC_TO_SOURCE=new Quaternionf().rotationX((float)(Math.PI*.5));
    private static ClientLevel world;

    private static void syncWorld() {
        var current=Minecraft.getInstance().level;
        if(world==current)return;
        LEASES.clear();
        world=current;
    }

    static void receive(AbstractClientPlayer owner,NativeArcAbilityAudioPacket packet) {
        syncWorld();
        if(!present(owner))return;
        long cast=GuardianActionIdentity.cast(packet.castId());
        boolean active=packet.phase()==NativeArcAbilityAudioPacket.START||packet.phase()==NativeArcAbilityAudioPacket.TRACKING;
        var previous=LEASES.get(owner.getId());
        if(previous!=null&&previous.owner()==owner&&(previous.cast()>cast||previous.cast()==cast&&active))return;
        var mc=Minecraft.getInstance();
        var clock=active?new NativeSkillCastClock(packet.serverTick(),packet.publishedTick(),
            NativeSkillClientClock.eventOrdinal(mc.getTimer().getGameTimeDeltaPartialTick(false))):null;
        LEASES.put(owner.getId(),new Lease(owner,cast,clock));
    }

    private static boolean present(AbstractClientPlayer owner) {
        return world!=null&&owner.level()==world&&world.getEntity(owner.getId())==owner
            &&owner.isAlive()&&!owner.isRemoved()&&!owner.isSpectator();
    }

    static long meshCast(AbstractClientPlayer owner){
        long aspect=ArcAspectView.staff(owner);
        return aspect!=0?aspect:paidCast(owner);
    }
    static long paidCast(AbstractClientPlayer owner) {
        var lease=LEASES.get(owner.getId());
        return lease!=null&&lease.owner()==owner&&lease.clock()!=null&&present(owner)
            &&world==Minecraft.getInstance().level?lease.cast():0;
    }
    static double ageTicks(AbstractClientPlayer owner,double ordinal) {
        return Objects.requireNonNull(LEASES.get(owner.getId()).clock()).elapsedTicks(ordinal);
    }

    static List<NativeSkillHeldSourceCapture.Held> currentHeld(){
        return NativeSkillHeldSourceCapture.current(NativeSkillMeshAssets.View.TP).stream()
            .filter(h->h.inventoryHash()==INVENTORY).toList();
    }
    static boolean currentHeld(NativeSkillHeldSourceCapture.Held held){
        if(held.level() instanceof ClientLevel level&&level.getEntity(held.ownerId()) instanceof AbstractClientPlayer player&&ArcAspectView.staff(player)==held.cast())
            return current(player,held.cast())==held;
        var lease=LEASES.get(held.ownerId());
        return lease!=null&&current(lease.owner(),held.cast())==held;
    }
    private static NativeSkillHeldSourceCapture.Held current(AbstractClientPlayer owner,long cast){
        var held=NativeSkillHeldSourceCapture.current(owner,INVENTORY,NativeSkillMeshAssets.View.TP);
        return held!=null&&held.cast()==cast?held:null;
    }
    static List<AbstractClientPlayer> owners() {
        syncWorld();
        ArrayList<AbstractClientPlayer> result=null;
        for(var it=LEASES.values().iterator();it.hasNext();){
            var lease=it.next();
            if(!present(lease.owner())){it.remove();continue;}
            if(lease.clock()==null)continue;
            if(result==null)result=new ArrayList<>();
            result.add(lease.owner());
        }
        return result==null?List.of():result;
    }
    static NativeSolarWork33.Pose socket(AbstractClientPlayer owner,long cast,int selector,NativeSolarMcSpace space){
        var draw=current(owner,cast);if(draw==null)return null;
        // Current245114 component80C38123: source819D rows1008/1056.
        float z=selector==2?-1.0869295597076416f:selector==3?1.0861108303070068f:Float.NaN;
        if(!Float.isFinite(z))throw new IllegalArgumentException("Unselected original Staff socket");
        float x=selector==2?.0032287761569023132f:.0032287617214024067f;
        float y=selector==2?1.1863931831612717e-5f:.0002262810303363949f;
        float localScale=.9999998807907104f;
        return socketPose(draw,space,x,y,z,localScale,new Quaternionf(.5000000596046448f,-.49999991059303284f,.5000000596046448f,.49999988079071045f));
    }
    static NativeSolarWork33.Pose socket(AbstractClientPlayer player,long cast,NativeSolarWork33.Pose local,NativeSolarMcSpace space){
        var draw=current(player,cast);
        return heldSocket(draw,local,space);
    }
    static NativeSolarWork33.Pose heldSocket(NativeSkillHeldSourceCapture.Held draw,NativeSolarWork33.Pose local,NativeSolarMcSpace space){
        if(draw==null)return null;
        var p=local.positionScale();var q=local.rotation();
        return socketPose(draw,space,p[0],p[1],p[2],p[3],new Quaternionf(q[0],q[1],q[2],q[3]));
    }
    private static NativeSolarWork33.Pose socketPose(NativeSkillHeldSourceCapture.Held draw,NativeSolarMcSpace space,
            float x,float y,float z,float localScale,Quaternionf local){
        // Mesh exporter/runtime basis C(x,y,z)=(y,-z,-x). Source lengths
        // become MC blocks exactly once, before the actual mesh world matrix.
        var point=draw.heldLocalBlocksToWorldRelative().transformPosition(new Vector3f(NativeSkillMetric.blocks(y),NativeSkillMetric.blocks(-z),NativeSkillMetric.blocks(-x)));
        var nativePoint=space.positionFromMc(draw.cameraOrigin().add(point.x,point.y,point.z));
        var q=new Quaternionf(MC_TO_SOURCE).mul(draw.heldLocalBlocksToWorldRelative().getUnnormalizedRotation(new Quaternionf()).normalize()).mul(SOURCE_TO_MODEL).mul(local).normalize();
        float scale=draw.heldLocalBlocksToWorldRelative().getScale(new Vector3f()).x*localScale;
        return new NativeSolarWork33.Pose(new float[]{q.x,q.y,q.z,q.w},new float[]{(float)nativePoint.x,(float)nativePoint.y,(float)nativePoint.z,scale});
    }

    private NativeArcStaffEnergySource(){}
}
