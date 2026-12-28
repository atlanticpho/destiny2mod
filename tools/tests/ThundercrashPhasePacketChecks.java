package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.ThundercrashRules;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.world.phys.Vec3;

/** Actual wire identity, late tracking and source branch contracts. */
public final class ThundercrashPhasePacketChecks {
    private static int checks;
    private static final UUID OWNER=UUID.fromString("235dbf4b-7bed-49be-bd38-71c9fcb0ce82");
    private static NativeThundercrashPhasePacket fact(int phase,int root,int body,long action,long start,long published){
        return new NativeThundercrashPhasePacket(17,OWNER,GuardianActionIdentity.of(81,700),action,phase+1,
            phase,root,body,500,start,published,new Vec3(4,64,-9),new Vec3(13,68,-19),new Vec3(.6,0,-.8));
    }
    private static void reject(Runnable action){try{action.run();throw new AssertionError("Invalid phase accepted");}catch(IllegalArgumentException expected){checks++;}}
    public static void main(String[] ignored){
        for(int root:new int[]{ThundercrashRules.GROUND_START_BODY,ThundercrashRules.AIR_START_BODY}){
            for(int phase=0;phase<=4;phase++){
                int body=phase==0?root:phase==1?18:ThundercrashRules.OTHER_CONTACT_BODY;
                var original=fact(phase,root,body,GuardianActionIdentity.of(81,700+phase),500+phase*16,500+phase*16);
                var tracked=original.published(900);var buffer=Unpooled.buffer();
                try{
                    NativeThundercrashPhasePacket.STREAM_CODEC.encode(buffer,tracked);
                    var decoded=NativeThundercrashPhasePacket.STREAM_CODEC.decode(buffer);
                    if(!decoded.equals(tracked)||buffer.isReadable()||decoded.rootStart()!=500||decoded.phaseStart()!=original.phaseStart()
                        ||!decoded.origin().equals(original.origin())||!decoded.point().equals(original.point()))throw new AssertionError("Tracking changed paid source frame/time");
                    checks++;
                }finally{buffer.release();}
            }
        }
        reject(()->fact(0,113,117,GuardianActionIdentity.of(81,700),500,500));
        reject(()->fact(1,113,113,GuardianActionIdentity.of(81,701),516,516));
        reject(()->fact(2,113,117,GuardianActionIdentity.of(81,702),532,532));
        reject(()->fact(2,113,120,GuardianActionIdentity.of(82,702),532,532));
        reject(()->fact(2,113,120,GuardianActionIdentity.of(81,702),499,532));
        reject(()->fact(2,113,120,GuardianActionIdentity.of(81,702),532,531));
        var contact=fact(2,113,120,GuardianActionIdentity.of(81,702),532,532);
        var hit=new NativeThundercrashPhasePacket.Hit(23,UUID.fromString("09ff18bc-8df6-4f19-bd87-338fe4492c5a"),new Vec3(14,68,-19),new net.minecraft.world.phys.AABB(13.5,68,-19.5,14.5,70,-18.5),true);
        var struck=new NativeThundercrashPhasePacket(contact.ownerId(),contact.ownerUuid(),contact.paidIdentity(),contact.actionIdentity(),contact.eventSequence(),contact.phase(),contact.rootBody(),contact.body(),contact.rootStart(),contact.phaseStart(),contact.publishedTick(),contact.origin(),contact.point(),contact.aim(),java.util.List.of(hit));
        var buffer=Unpooled.buffer();
        try{
            NativeThundercrashPhasePacket.STREAM_CODEC.encode(buffer,struck);
            if(!NativeThundercrashPhasePacket.STREAM_CODEC.decode(buffer).equals(struck)||buffer.isReadable())throw new AssertionError("Actual target identity/accepted hit lost on wire");
            if(!struck.published(900).hits().isEmpty())throw new AssertionError("Late tracking replays old damage responses");
            checks+=2;
        }finally{buffer.release();}
        System.out.println("ThundercrashPhasePacketChecks PASS "+checks);
    }
}
