package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.network.GuardianSuperCastPacket;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Read-only accepted identity for the super's HUD and camera during windup
 * or an instant cast. Released roaming forms retain their existing state. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeSuperCastContext {
    private record Accepted(GuardianSuperCastPacket packet,LivingEntity actor){}
    private static final Map<Integer,Accepted> ACCEPTED=new HashMap<>();
    private static Object level;
    private static void world(){var current=Minecraft.getInstance().level;if(level!=current){ACCEPTED.clear();level=current;}}
    public static void receive(GuardianSuperCastPacket packet){
        world();var current=Minecraft.getInstance().level;if(current==null)return;
        var prior=ACCEPTED.get(packet.entityId());
        if(prior!=null&&(packet.start()<prior.packet().start()
                ||packet.start()==prior.packet().start()&&packet.identity()<prior.packet().identity()))return;
        var entity=current.getEntity(packet.entityId());
        ACCEPTED.put(packet.entityId(),new Accepted(packet,entity instanceof LivingEntity actor?actor:null));
    }
    public static GuardianSuperCastPacket context(LivingEntity entity){
        world();var mc=Minecraft.getInstance();if(entity==null||mc.level==null||entity.level()!=mc.level||!entity.isAlive()||entity.isRemoved())return null;
        var accepted=ACCEPTED.get(entity.getId());if(accepted==null)return null;
        if(accepted.actor()!=null&&accepted.actor()!=entity){ACCEPTED.remove(entity.getId());return null;}
        var packet=accepted.packet();
        if(mc.level.getGameTime()-packet.start()>=packet.duration()){ACCEPTED.remove(entity.getId());return null;}
        var motion=GuardianActionClient.motion(entity);
        if(motion==null)return null;
        float elapsed=motion.elapsedTicks(entity.level().getGameTime(),mc.getTimer().getGameTimeDeltaPartialTick(false));
        return matches(packet,GuardianActionClient.actionKind(entity),GuardianActionClient.actionInstance(entity),motion.start(),motion.duration(),elapsed)?packet:null;
    }
    static boolean matches(GuardianSuperCastPacket packet,int action,long identity,long start,int duration,float actualElapsed){
        return packet.action()==action&&packet.identity()==identity&&packet.start()==start&&packet.duration()==duration
            &&Float.isFinite(actualElapsed)&&actualElapsed>=0&&actualElapsed<packet.duration();
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){ACCEPTED.clear();level=null;}
    @SubscribeEvent public static void leave(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(event.getLevel()==level)ACCEPTED.remove(event.getEntity().getId());
    }
    private NativeSuperCastContext(){}
    public static void releaseWorld(Object world){if(level==world){level=null;ACCEPTED.clear();}}
}
