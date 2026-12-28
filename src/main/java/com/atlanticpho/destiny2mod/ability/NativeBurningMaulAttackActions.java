package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;

/** Original CDC840 selects on the actor's 6629 support classification.
 * The MC adapter samples the server-accepted ground state at the request.
 * The last movement packet may have had no vertical displacement. */
public final class NativeBurningMaulAttackActions {
    public record Attack(long parent,long identity,long start,int action,int duration,boolean secondary,String request,boolean upwardContact,int sourceArray) {}
    private static final Map<ServerPlayer,Attack> ACTIVE=new WeakHashMap<>();

    public static boolean busy(ServerPlayer owner){
        var a=ACTIVE.get(owner);return a!=null&&owner.level().getGameTime()<a.start()+a.duration();
    }
    public static GuardianActionPacket begin(ServerPlayer owner,long parent,boolean secondary){
        var state=NativeRoamingSupers.trackingState(owner);
        if(state==null||state.inventoryHash()!=2747500760L||state.castIdentity()!=parent||busy(owner))return null;
        boolean contact=owner.onGround();
        var route=NativeBurningMaulAttackSource.select(contact,secondary);
        int action=route.action();
        String request=route.requestName();
        var packet=GuardianActionAuthority.begin(owner,GuardianActionAuthority.Channel.HUNTER_THROW,action,
            owner.level().getGameTime(),route.duration(),0,0,owner.getYRot());
        if(packet==null)return null;
        var attack=new Attack(parent,packet.instance(),packet.start(),action,packet.duration(),secondary,request,contact,route.sourceArray());
        ACTIVE.put(owner,attack);
        // Selected20E3+D8 creates its actor at attack begin. Its B2E530
        // transform follows actual owner root/aim; no hand-frame substitute.
        if(action==183||action==185)NativeBurningMaulEvents.actor(owner,attack,
            com.atlanticpho.destiny2mod.network.BurningMaulActorPacket.START,
            action==183?0x80C2F312:0x80C2F32B,0,owner.position(),owner.getLookAngle(),new net.minecraft.world.phys.Vec3(0,1,0));
        NativeBurningMaulHitActions.begin(owner,attack);

        GuardianActionAuthority.send(owner,packet);return packet;
    }

    public static void ended(ServerPlayer owner,long parent){
        var attack=ACTIVE.get(owner);if(attack==null||attack.parent()!=parent)return;
        ACTIVE.remove(owner);
        NativeBurningMaulHitActions.ended(owner,parent);
        var packet=GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(packet!=null&&packet.instance()==attack.identity())GuardianActionAuthority.stop(owner,GuardianActionAuthority.Channel.HUNTER_THROW,packet);
    }
    private NativeBurningMaulAttackActions(){}
}
