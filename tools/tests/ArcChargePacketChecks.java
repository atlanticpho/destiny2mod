import com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket;
import com.atlanticpho.destiny2mod.network.ArcAbilityStatePacket;
import com.atlanticpho.destiny2mod.network.BallLightningWavePacket;
import com.atlanticpho.destiny2mod.network.ChaosReachBeamStartPacket;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
public class ArcChargePacketChecks {
    public static void main(String[] args){
        for(int phase:new int[]{NativeArcAbilityAudioPacket.SUSTAIN,NativeArcAbilityAudioPacket.DISCHARGE_ON,NativeArcAbilityAudioPacket.DISCHARGE_OFF}){
            var packet=new com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket(71,
                    com.atlanticpho.destiny2mod.network.GuardianActionIdentity.of(1,2),1081893460L,phase,100,125);
            var buffer=Unpooled.buffer();
            try{
                com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.STREAM_CODEC.encode(buffer,packet);
                if(!packet.equals(com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.STREAM_CODEC.decode(buffer))||buffer.isReadable())
                    throw new AssertionError("Storm phase/parent-state publication lost its cast or clock");
            }finally{buffer.release();}
        }
        for(int melee=0;melee<3;melee++)for(int progress=0;progress<=30;progress++)for(boolean ready:new boolean[]{false,true}){
            var packet=new ArcAbilityStatePacket(899,200,0,ready,2,melee,progress);
            var buffer=Unpooled.buffer();
            try{ArcAbilityStatePacket.STREAM_CODEC.encode(buffer,packet);
                if(!packet.equals(ArcAbilityStatePacket.STREAM_CODEC.decode(buffer))||buffer.isReadable())throw new AssertionError("Charge/loadout packet corrupted");
            }finally{buffer.release();}
        }
        for(int phase:new int[]{com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.COMMIT,
                com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.RELEASE_ATTACK})for(int held:new int[]{0,12,40}){
            var release=new com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.Release(
                    new Vec3(34.5,70.25,-82),new Vec3(0,0,-1),held);
            var packet=new com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket(71,
                    com.atlanticpho.destiny2mod.network.GuardianActionIdentity.of(1,2),2708585279L,
                    phase,100,100+held,0,0,release);
            var buffer=Unpooled.buffer();
            try{
                com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.STREAM_CODEC.encode(buffer,packet);
                if(!packet.equals(com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.STREAM_CODEC.decode(buffer))||buffer.isReadable())
                    throw new AssertionError("Thunderclap release lost the accepted clock or transform");
            }finally{buffer.release();}
        }
        long stormCast=com.atlanticpho.destiny2mod.network.GuardianActionIdentity.of(3,4);
        for(int targetId : new int[]{21,781,-1}){
            int phase=targetId<0?NativeArcAbilityAudioPacket.DISCHARGE_ON:NativeArcAbilityAudioPacket.DISCHARGE_TARGET;
            var packet=new NativeArcAbilityAudioPacket(71,stormCast,NativeArcAbilityAudioPacket.STORMTRANCE,phase,90,90,0,0,null,targetId,targetId<0?java.util.List.of():java.util.List.of(445,607));
            var buffer=Unpooled.buffer();
            try{
                NativeArcAbilityAudioPacket.STREAM_CODEC.encode(buffer,packet);
                if(!packet.equals(NativeArcAbilityAudioPacket.STREAM_CODEC.decode(buffer))||buffer.isReadable())
                    throw new AssertionError("Storm target identity lost during discharge");
            }finally{buffer.release();}
        }
        var owner=new UUID(1,2);
        var projectile=new UUID(3,4);
        for(int wave=BallLightningWavePacket.FIELD_CANCELLED;wave<=3;wave++){
            for(boolean last:new boolean[]{false,true}){
                var packet=new BallLightningWavePacket(140,owner,9182,projectile,new Vec3(12,70,-4),
                        new Vec3(0,0,1),wave,last);
                var buffer=new FriendlyByteBuf(Unpooled.buffer());
                try{
                    BallLightningWavePacket.STREAM_CODEC.encode(buffer,packet);
                    if(!packet.equals(BallLightningWavePacket.STREAM_CODEC.decode(buffer))||buffer.isReadable())
                        throw new AssertionError("Ball Lightning lost its cast, world anchor, wave or terminal edge");
                }finally{buffer.release();}
            }
        }
        for(boolean child:new boolean[]{false,true}){
            var history=new java.util.ArrayList<Long>(java.util.List.of(100L,105L));
            var packet=new ChaosReachBeamStartPacket(140,9182,100,107,new Vec3(12,70,-4),new Vec3(3,4,-8),child,.63f,history);
            history.add(110L);
            if(packet.damageTicks().size()!=2)throw new AssertionError("Beam publication retained mutable server history");
            var buffer=new FriendlyByteBuf(Unpooled.buffer());
            try{
                ChaosReachBeamStartPacket.STREAM_CODEC.encode(buffer,packet);
                if(!packet.equals(ChaosReachBeamStartPacket.STREAM_CODEC.decode(buffer))||buffer.isReadable())
                    throw new AssertionError("Continuous beam geometry lost its start clock or repeated the delayed child birth");
            }finally{buffer.release();}
        }
        System.out.println("PASS: charge, release, Ball Lightning and continuous Chaos beam packet round trips");
    }
}
