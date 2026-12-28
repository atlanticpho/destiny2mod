import com.atlanticpho.destiny2mod.network.ChainLightningPathPacket;
import com.atlanticpho.destiny2mod.network.ChainLightningPathRules;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Exercises the actual payload codec without a game, connection, renderer or Minecraft bootstrap. */
public final class ChainLightningPathPacketChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void point(ByteBuf buffer,Vec3 point){buffer.writeDouble(point.x);buffer.writeDouble(point.y);buffer.writeDouble(point.z);}
    private static ByteBuf raw(int caster,long tick,Vec3 origin,int count,List<Vec3> points) {
        var buffer=Unpooled.buffer();
        ByteBufCodecs.VAR_INT.encode(buffer,caster);ByteBufCodecs.VAR_LONG.encode(buffer,tick);
        point(buffer,origin);ByteBufCodecs.VAR_INT.encode(buffer,count);for(var p:points)point(buffer,p);
        return buffer;
    }
    private static void rejected(ByteBuf buffer,String message) {
        try {
            try{ChainLightningPathPacket.STREAM_CODEC.decode(buffer);throw new AssertionError("Accepted "+message);}
            catch(DecoderException expected){checks++;}
        }finally{buffer.release();}
    }
    private static void rejectedConstruction(int caster,long time,Vec3 origin,List<Vec3> points,String message) {
        try{new ChainLightningPathPacket(caster,time,origin,points);throw new AssertionError("Constructed "+message);}
        catch(IllegalArgumentException expected){checks++;}
    }

    public static void main(String[] args) {
        for(int count=1;count<=5;count++)for(int caster:new int[]{0,128,Integer.MAX_VALUE})for(long tick:new long[]{0,512,Long.MAX_VALUE}) {
            var origin=new Vec3(13.25,71.5,-92.125);var hits=new ArrayList<Vec3>();
            for(int i=0;i<count;i++)hits.add(origin.add(3+5*i,0,0));
            var packet=new ChainLightningPathPacket(caster,tick,origin,hits);var buffer=Unpooled.buffer();
            try {
                ChainLightningPathPacket.STREAM_CODEC.encode(buffer,packet);
                int payloadBytes=buffer.readableBytes();
                check(payloadBytes<=160,"payload remains bounded to at most 160 bytes");
                buffer.writeInt(0x1234abcd);
                var decoded=ChainLightningPathPacket.STREAM_CODEC.decode(buffer);
                check(decoded.equals(packet),"codec preserves caster, release time, origin and hit order");
                check(decoded.duration()==10,"visual lifetime is fixed at ten ticks");
                check(buffer.readInt()==0x1234abcd&&!buffer.isReadable(),"codec consumes only its own fields");
            }finally{buffer.release();}
        }

        UUID casterId=UUID.fromString("00000000-0000-0000-0000-000000000011");
        UUID recipientId=UUID.fromString("00000000-0000-0000-0000-000000000022");
        for(boolean primary:new boolean[]{true,false}){
            var hit=new com.atlanticpho.destiny2mod.network.ChainLightningHitPacket(1,casterId,1234,2,recipientId,
                    primary?Vec3.ZERO:new Vec3(2,4,6),new Vec3(8,4,6),primary);
            var buffer=new net.minecraft.network.FriendlyByteBuf(Unpooled.buffer());
            try{
                var codec=com.atlanticpho.destiny2mod.network.ChainLightningHitPacket.STREAM_CODEC;
                codec.encode(buffer,hit);
                check(codec.decode(buffer).equals(hit)&&!buffer.isReadable(),"Paid identity, recipient, branch origin, impact position and phase survive transport");
            }finally{buffer.release();}
        }
        var mutable=new ArrayList<>(List.of(new Vec3(2,0,0),new Vec3(6,0,0)));
        var packet=new ChainLightningPathPacket(42,100,Vec3.ZERO,mutable);
        mutable.set(0,new Vec3(5,5,5));mutable.clear();
        check(packet.hitPoints().equals(List.of(new Vec3(2,0,0),new Vec3(6,0,0))),"constructor snapshots caller's mutable list");
        try{packet.hitPoints().add(Vec3.ZERO);throw new AssertionError("hit list is mutable");}catch(UnsupportedOperationException expected){checks++;}

        for(int count:new int[]{0,-1,6,Integer.MAX_VALUE}) {
            var buffer=raw(1,100,Vec3.ZERO,count,List.of());int headerLength=buffer.readableBytes();buffer.writeInt(0x12345678);
            try {
                try{ChainLightningPathPacket.STREAM_CODEC.decode(buffer);throw new AssertionError("Accepted unbounded count");}
                catch(DecoderException expected){checks++;}
                check(buffer.readerIndex()==headerLength,"invalid count rejected before reading point data");
            }finally{buffer.release();}
        }
        for(double coordinate:new double[]{Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY,30_000_001,-30_000_001}) {
            for(var point:List.of(new Vec3(coordinate,0,0),new Vec3(0,coordinate,0),new Vec3(0,0,coordinate))) {
                rejected(raw(1,100,Vec3.ZERO,1,List.of(point)),"nonfinite/world-bound hit");
                rejected(raw(1,100,point,1,List.of(Vec3.ZERO)),"nonfinite/world-bound origin");
            }
        }
        rejected(raw(1,100,Vec3.ZERO,1,List.of(new Vec3(8.01,0,0))),"first hit beyond origin bound");
        rejected(raw(1,100,Vec3.ZERO,2,List.of(Vec3.ZERO,new Vec3(6.11,0,0))),"secondary beyond adjacent bound");
        rejected(raw(-1,100,Vec3.ZERO,1,List.of(Vec3.ZERO)),"negative caster ID");
        rejected(raw(1,-1,Vec3.ZERO,1,List.of(Vec3.ZERO)),"negative release tick");
        check(ChainLightningPathRules.valid(1,0,Vec3.ZERO,List.of(new Vec3(8,0,0))),"first-hit distance boundary accepted");
        check(ChainLightningPathRules.valid(1,0,Vec3.ZERO,List.of(Vec3.ZERO,new Vec3(6.1,0,0))),"adjacent distance boundary accepted");
        check(ChainLightningPathRules.valid(1,0,new Vec3(30_000_000,30_000_000,-30_000_000),List.of(new Vec3(30_000_000,30_000_000,-30_000_000))),"world boundary finite values accepted");

        rejectedConstruction(1,0,Vec3.ZERO,List.of(),"empty path");
        rejectedConstruction(1,0,Vec3.ZERO,Collections.nCopies(6,Vec3.ZERO),"oversized path");
        rejectedConstruction(1,0,null,List.of(Vec3.ZERO),"null origin");
        rejectedConstruction(1,0,Vec3.ZERO,null,"null hit list");
        rejectedConstruction(1,0,Vec3.ZERO,Arrays.asList((Vec3)null),"null hit");

        var complete=Unpooled.buffer();
        byte[] bytes;
        try {
            var maximum=new ChainLightningPathPacket(Integer.MAX_VALUE,Long.MAX_VALUE,Vec3.ZERO,List.of(new Vec3(2,0,0),new Vec3(7,0,0),new Vec3(12,0,0),new Vec3(17,0,0),new Vec3(22,0,0)));
            ChainLightningPathPacket.STREAM_CODEC.encode(complete,maximum);
            bytes=new byte[complete.readableBytes()];complete.readBytes(bytes);
        }finally{complete.release();}
        for(int length=0;length<bytes.length;length++)rejected(Unpooled.wrappedBuffer(Arrays.copyOf(bytes,length)),"truncated payload at byte "+length);
        System.out.println("PASS ChainLightningPathPacketChecks: "+checks+" checks; actual codec, bounded path, immutable copy and every truncation boundary");
    }
}
