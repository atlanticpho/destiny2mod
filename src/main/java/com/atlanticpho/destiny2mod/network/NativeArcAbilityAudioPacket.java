package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Paid MC ability lifetime; original sound Work selection is owned by its source profile. */
public record NativeArcAbilityAudioPacket(int ownerId,long castId,long inventoryHash,int phase,long serverTick,long publishedTick,
        float liftAppliedZ,float liftInputZ,Release release,int targetId,java.util.List<Integer> chainTargets,
        java.util.List<Integer> dischargeEdges,net.minecraft.world.phys.Vec3 dischargePoint,boolean stormAir)
        implements CustomPacketPayload {
    public NativeArcAbilityAudioPacket(int ownerId,long castId,long inventoryHash,int phase,long serverTick,long publishedTick,
                                      float liftAppliedZ,float liftInputZ,Release release,int targetId,java.util.List<Integer> chainTargets,
                                      java.util.List<Integer> dischargeEdges){
        this(ownerId,castId,inventoryHash,phase,serverTick,publishedTick,liftAppliedZ,liftInputZ,release,targetId,chainTargets,dischargeEdges,null);
    }
    public NativeArcAbilityAudioPacket(int ownerId,long castId,long inventoryHash,int phase,long serverTick,long publishedTick,
            float liftAppliedZ,float liftInputZ,Release release,int targetId,java.util.List<Integer> chainTargets,
            java.util.List<Integer> dischargeEdges,net.minecraft.world.phys.Vec3 dischargePoint){
        this(ownerId,castId,inventoryHash,phase,serverTick,publishedTick,liftAppliedZ,liftInputZ,release,targetId,chainTargets,dischargeEdges,dischargePoint,false);
    }
    public NativeArcAbilityAudioPacket withStormAir(boolean airborne){
        return new NativeArcAbilityAudioPacket(ownerId,castId,inventoryHash,phase,serverTick,publishedTick,liftAppliedZ,liftInputZ,
                release,targetId,chainTargets,dischargeEdges,dischargePoint,airborne);
    }
    private static final StreamCodec<ByteBuf,java.util.List<Integer>> INTEGERS =
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list());
    // Each paid Stormtrance tick can enter and exit discharge once.
    private static final StreamCodec<ByteBuf,java.util.List<Integer>> EDGES=ByteBufCodecs.VAR_INT.apply(
        ByteBufCodecs.list(2*com.atlanticpho.destiny2mod.ability.ArcClassAbilities.DURATION));
    public NativeArcAbilityAudioPacket(int ownerId,long castId,long inventoryHash,int phase,long serverTick,long publishedTick,
                                      float liftAppliedZ,float liftInputZ,Release release,int targetId,java.util.List<Integer> chainTargets){
        this(ownerId,castId,inventoryHash,phase,serverTick,publishedTick,liftAppliedZ,liftInputZ,release,targetId,chainTargets,java.util.List.of());
    }
    public NativeArcAbilityAudioPacket(int ownerId,long castId,long inventoryHash,int phase,long serverTick,long publishedTick,
                                      float liftAppliedZ,float liftInputZ,Release release,int targetId){
        this(ownerId,castId,inventoryHash,phase,serverTick,publishedTick,liftAppliedZ,liftInputZ,release,targetId,java.util.List.of());
    }
    public record Release(net.minecraft.world.phys.Vec3 origin,net.minecraft.world.phys.Vec3 direction,int chargeTicks){
        public Release{
            if(chargeTicks<0||chargeTicks>com.atlanticpho.destiny2mod.ability.ArcExpansionRules.THUNDER_CHARGE)
                throw new IllegalArgumentException("Thunderclap charge ticks out of range");
        }
    }
    public NativeArcAbilityAudioPacket(int ownerId,long castId,long inventoryHash,int phase,long serverTick,long publishedTick,float liftAppliedZ,float liftInputZ,Release release){
        this(ownerId,castId,inventoryHash,phase,serverTick,publishedTick,liftAppliedZ,liftInputZ,release,-1);
    }
    public NativeArcAbilityAudioPacket(int ownerId,long castId,long inventoryHash,int phase,long serverTick,long publishedTick,float liftAppliedZ,float liftInputZ){
        this(ownerId,castId,inventoryHash,phase,serverTick,publishedTick,liftAppliedZ,liftInputZ,null);
    }
    public NativeArcAbilityAudioPacket(int ownerId,long castId,long inventoryHash,int phase,long serverTick,long publishedTick){
        this(ownerId,castId,inventoryHash,phase,serverTick,publishedTick,0,0);
    }
    public NativeArcAbilityAudioPacket(int ownerId,long castId,long inventoryHash,int phase,long serverTick) {
        this(ownerId,castId,inventoryHash,phase,serverTick,serverTick);
    }
    public static final int START=0,END=1,STOP=2,TRACKING=3,LIFT_INPUT=4,COMMIT=5,RELEASE_ATTACK=6,SUSTAIN=7,DISCHARGE_ON=8,DISCHARGE_OFF=9,DISCHARGE_TARGET=10;
    public static final long STORMTRANCE=1081893460L;
    private static boolean thunderRelease(int phase){return phase==COMMIT||phase==RELEASE_ATTACK;}
    public static final Type<NativeArcAbilityAudioPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:native_arc_ability_audio"));
    public static final StreamCodec<ByteBuf,NativeArcAbilityAudioPacket> STREAM_CODEC=new StreamCodec<>() {
        public NativeArcAbilityAudioPacket decode(ByteBuf b){
            int owner=ByteBufCodecs.VAR_INT.decode(b);long cast=ByteBufCodecs.VAR_LONG.decode(b),inventory=ByteBufCodecs.VAR_LONG.decode(b);
            int phase=ByteBufCodecs.VAR_INT.decode(b);long start=ByteBufCodecs.VAR_LONG.decode(b),published=ByteBufCodecs.VAR_LONG.decode(b);
            return new NativeArcAbilityAudioPacket(owner,cast,inventory,phase,start,published,
                    lift(inventory)?b.readFloat():0,lift(inventory)?b.readFloat():0,thunderRelease(phase)?new Release(new net.minecraft.world.phys.Vec3(b.readDouble(),b.readDouble(),b.readDouble()),
                            new net.minecraft.world.phys.Vec3(b.readFloat(),b.readFloat(),b.readFloat()),b.readUnsignedByte()):null,phase==DISCHARGE_TARGET?ByteBufCodecs.VAR_INT.decode(b):-1,
                    phase==DISCHARGE_TARGET?INTEGERS.decode(b):java.util.List.of(),
                    phase==SUSTAIN?EDGES.decode(b):java.util.List.of(),
                    phase==DISCHARGE_TARGET&&b.readBoolean()?new net.minecraft.world.phys.Vec3(b.readDouble(),b.readDouble(),b.readDouble()):null,
                    phase==START&&inventory==STORMTRANCE&&b.readBoolean());}
        public void encode(ByteBuf b,NativeArcAbilityAudioPacket p){ByteBufCodecs.VAR_INT.encode(b,p.ownerId());
            ByteBufCodecs.VAR_LONG.encode(b,p.castId());ByteBufCodecs.VAR_LONG.encode(b,p.inventoryHash());
            ByteBufCodecs.VAR_INT.encode(b,p.phase());ByteBufCodecs.VAR_LONG.encode(b,p.serverTick());ByteBufCodecs.VAR_LONG.encode(b,p.publishedTick());
            if(lift(p.inventoryHash())){b.writeFloat(p.liftAppliedZ());b.writeFloat(p.liftInputZ());}
            if(p.phase()==DISCHARGE_TARGET){
                ByteBufCodecs.VAR_INT.encode(b,p.targetId());INTEGERS.encode(b,p.chainTargets());
                var point=p.dischargePoint();b.writeBoolean(point!=null);
                if(point!=null){b.writeDouble(point.x);b.writeDouble(point.y);b.writeDouble(point.z);}
            }
            if(p.phase()==START&&p.inventoryHash()==STORMTRANCE)b.writeBoolean(p.stormAir());
            if(p.phase()==SUSTAIN)EDGES.encode(b,p.dischargeEdges());
            if(p.release()!=null){
                var release=p.release();var origin=release.origin();var direction=release.direction();
                b.writeDouble(origin.x).writeDouble(origin.y).writeDouble(origin.z);
                b.writeFloat((float)direction.x).writeFloat((float)direction.y).writeFloat((float)direction.z);
                b.writeByte(release.chargeTicks());
            }}
    };
    public NativeArcAbilityAudioPacket {
        if(stormAir&&(phase!=START||inventoryHash!=STORMTRANCE))throw new IllegalArgumentException("Unexpected Stormtrance entry selector");
        if(dischargePoint!=null&&(phase!=DISCHARGE_TARGET||!Double.isFinite(dischargePoint.x)
                ||!Double.isFinite(dischargePoint.y)||!Double.isFinite(dischargePoint.z)))throw new IllegalArgumentException("Invalid Stormtrance hit point");
        chainTargets=java.util.List.copyOf(chainTargets);
        dischargeEdges=java.util.List.copyOf(dischargeEdges);
        if(!dischargeEdges.isEmpty()){
            if(phase!=SUSTAIN)throw new IllegalArgumentException("Discharge history without a Stormtrance sustain");
            int previous=0;
            for(int edge:dischargeEdges){
                if(edge<previous||edge>publishedTick-serverTick)throw new IllegalArgumentException("Invalid discharge edge time");
                previous=edge;
            }
        }
        if(phase!=DISCHARGE_TARGET&&!chainTargets.isEmpty())throw new IllegalArgumentException("Chain without a primary target");
        if((phase==DISCHARGE_TARGET?targetId<0:targetId!=-1)||ownerId<0||!GuardianActionIdentity.valid(castId)||phase<START||phase>DISCHARGE_TARGET||phase>=SUSTAIN&&inventoryHash!=STORMTRANCE||thunderRelease(phase)!=(release!=null)||thunderRelease(phase)&&inventoryHash!=2708585279L||phase==LIFT_INPUT&&!lift(inventoryHash)||!Float.isFinite(liftAppliedZ)||!Float.isFinite(liftInputZ)||phase==TRACKING&&!tracksPresentation(inventoryHash)||serverTick<0||publishedTick<serverTick
            ||(inventoryHash<95544328L||inventoryHash>95544331L)&&inventoryHash!=426473316L&&inventoryHash!=426473317L&&inventoryHash!=489583098L
                &&!(phase<=STOP&&voidSuper(inventoryHash))
                &&!(phase==START&&(inventoryHash==2816982784L||inventoryHash==2816982785L))
                && !airborne(inventoryHash)&&inventoryHash!=2716335211L&&inventoryHash!=1232050830L&&inventoryHash!=1232050831L&&inventoryHash!=119041299L&&inventoryHash!=119041298L&&inventoryHash!=1081893460L&&inventoryHash!=1081893461L&&inventoryHash!=2708585276L&&inventoryHash!=2708585277L&&inventoryHash!=2708585279L&&inventoryHash!=3769507633L&&inventoryHash!=com.atlanticpho.destiny2mod.ability.NativeHunterSuperAuthority.GATHERING_STORM
                && !(phase==START&&com.atlanticpho.destiny2mod.ability.NativeGrenadeAnimations.isArcGrenade(inventoryHash)))
            throw new IllegalArgumentException("Invalid paid Arc audio owner");
    }
    public static boolean voidSuper(long inventory){
        return inventory>=2722573681L&&inventory<=2722573683L
            ||inventory>=1656118680L&&inventory<=1656118682L
            ||inventory==4260353952L||inventory==4260353953L||inventory==4260353955L;
    }
    private static boolean lift(long inventory){return inventory==1698387812L||inventory==1698387814L||inventory==1698387815L;}
    private static boolean airborne(long inventory){
        return lift(inventory)||inventory==4154539168L||inventory==4154539169L||inventory==4154539171L;
    }
    public static boolean tracksPresentation(long inventoryHash){return airborne(inventoryHash)||inventoryHash==com.atlanticpho.destiny2mod.ability.NativeHunterSuperAuthority.GATHERING_STORM||inventoryHash==2708585279L||inventoryHash==3769507633L||inventoryHash==119041298L;}
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(NativeArcAbilityAudioPacket packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.NativeArcAbilityAudioClient.receive(packet);
    }
}
