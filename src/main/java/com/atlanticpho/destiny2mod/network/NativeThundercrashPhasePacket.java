package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.ThundercrashRules;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Accepted paid lifetime and actual collision location. Neither animation
 * visibility nor an audio instance owns a Thundercrash phase transition. */
public record NativeThundercrashPhasePacket(int ownerId,UUID ownerUuid,long paidIdentity,
        long actionIdentity,long eventSequence,int phase,int rootBody,int body,
        long rootStart,long phaseStart,long publishedTick,Vec3 origin,Vec3 point,Vec3 aim,List<Hit> hits)
        implements CustomPacketPayload {
    public record Hit(int targetId,UUID targetUuid,Vec3 point,AABB bounds,boolean damageAccepted){
        public Hit{if(targetId<0||targetUuid==null||!finite(point)||bounds==null
            ||!finite(bounds.minX,bounds.minY,bounds.minZ)||!finite(bounds.maxX,bounds.maxY,bounds.maxZ))
            throw new IllegalArgumentException("Invalid actual Thundercrash contact");}
    }
    public NativeThundercrashPhasePacket(int ownerId,UUID ownerUuid,long paidIdentity,long actionIdentity,long eventSequence,
            int phase,int rootBody,int body,long rootStart,long phaseStart,long publishedTick,Vec3 origin,Vec3 point,Vec3 aim){
        this(ownerId,ownerUuid,paidIdentity,actionIdentity,eventSequence,phase,rootBody,body,rootStart,phaseStart,publishedTick,origin,point,aim,List.of());
    }
    public static final int START=0,FLIGHT=1,CONTACT=2,END=3,STOP=4;
    public static final Type<NativeThundercrashPhasePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:thundercrash_phase"));
    public static final StreamCodec<ByteBuf,NativeThundercrashPhasePacket> STREAM_CODEC=new StreamCodec<>(){
        public NativeThundercrashPhasePacket decode(ByteBuf b){
            int owner=b.readInt();var uuid=new UUID(b.readLong(),b.readLong());
            long paid=b.readLong(),action=b.readLong(),event=b.readLong();int phase=b.readInt(),root=b.readInt(),body=b.readInt();
            long start=b.readLong(),phaseStart=b.readLong(),published=b.readLong();var origin=vec(b);var point=vec(b);var aim=vec(b);
            int count=b.readInt();if(count<0||count>b.readableBytes()/93)throw new IllegalArgumentException("Truncated actual contact rows");
            var hits=new ArrayList<Hit>(count);
            for(int i=0;i<count;i++)hits.add(new Hit(b.readInt(),new UUID(b.readLong(),b.readLong()),vec(b),new AABB(vec(b),vec(b)),b.readBoolean()));
            return new NativeThundercrashPhasePacket(owner,uuid,paid,action,event,phase,root,body,start,phaseStart,published,origin,point,aim,hits);
        }
        public void encode(ByteBuf b,NativeThundercrashPhasePacket p){b.writeInt(p.ownerId());b.writeLong(p.ownerUuid().getMostSignificantBits());b.writeLong(p.ownerUuid().getLeastSignificantBits());b.writeLong(p.paidIdentity());b.writeLong(p.actionIdentity());b.writeLong(p.eventSequence());b.writeInt(p.phase());b.writeInt(p.rootBody());b.writeInt(p.body());b.writeLong(p.rootStart());b.writeLong(p.phaseStart());b.writeLong(p.publishedTick());vec(b,p.origin());vec(b,p.point());vec(b,p.aim());b.writeInt(p.hits().size());for(var hit:p.hits()){b.writeInt(hit.targetId());b.writeLong(hit.targetUuid().getMostSignificantBits());b.writeLong(hit.targetUuid().getLeastSignificantBits());vec(b,hit.point());var bounds=hit.bounds();b.writeDouble(bounds.minX).writeDouble(bounds.minY).writeDouble(bounds.minZ);b.writeDouble(bounds.maxX).writeDouble(bounds.maxY).writeDouble(bounds.maxZ);b.writeBoolean(hit.damageAccepted());}}
        private Vec3 vec(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void vec(ByteBuf b,Vec3 v){b.writeDouble(v.x);b.writeDouble(v.y);b.writeDouble(v.z);}
    };
    public NativeThundercrashPhasePacket {
        hits=List.copyOf(hits);
        if(ownerId<0||ownerUuid==null||!GuardianActionIdentity.valid(paidIdentity)||!GuardianActionIdentity.valid(actionIdentity)
                ||GuardianActionIdentity.cast(paidIdentity)!=GuardianActionIdentity.cast(actionIdentity)||eventSequence<1
                ||phase<START||phase>STOP||!ThundercrashRules.body(17,rootBody)
                ||phase==START&&body!=rootBody||phase==FLIGHT&&body!=18||phase==CONTACT&&!ThundercrashRules.body(19,body)
                ||rootStart<0||phaseStart<rootStart||publishedTick<phaseStart||!finite(origin)||!finite(point)||!finite(aim))
            throw new IllegalArgumentException("Invalid accepted Thundercrash phase");
    }
    private static boolean finite(Vec3 v){return v!=null&&finite(v.x,v.y,v.z);}
    private static boolean finite(double x,double y,double z){return Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z);}
    public NativeThundercrashPhasePacket published(long tick){return new NativeThundercrashPhasePacket(ownerId,ownerUuid,paidIdentity,actionIdentity,eventSequence,phase,rootBody,body,rootStart,phaseStart,tick,origin,point,aim,List.of());}
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(NativeThundercrashPhasePacket packet,IPayloadContext context){com.atlanticpho.destiny2mod.client.render.NativeThundercrashStartPresentation.receivePhase(packet);}
}
