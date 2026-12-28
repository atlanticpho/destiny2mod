package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.NativeWarlockGlidePhysics;
import com.atlanticpho.destiny2mod.ability.WarlockGlideBinding;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianGlidePhysicsPacket;
import io.netty.buffer.Unpooled;
import net.minecraft.world.phys.Vec3;

/** Finite command/codec checks. Does not create Minecraft or a client world. */
public final class WarlockGlideClientCheck {
    private static int checks;
    private static void require(boolean condition,String label){checks++;if(!condition)throw new AssertionError(label);}
    private static void same(Vec3 actual,Vec3 expected,String label){require(actual.distanceToSqr(expected)<1e-24,label+": "+actual+" != "+expected);}
    public static void main(String[] args){
        long id=GuardianActionIdentity.of(729,512),start=180,inventory=3686638442L;
        var committed=new GuardianGlidePhysicsPacket(id,start,inventory,81.25,new Vec3(.15,.01,-.2),.1125f,true,start);
        var buffer=Unpooled.buffer();
        try{
            GuardianGlidePhysicsPacket.STREAM_CODEC.encode(buffer,committed);
            var decoded=GuardianGlidePhysicsPacket.STREAM_CODEC.decode(buffer);
            require(decoded.equals(committed),"all eight fields codec round trip");
            require(buffer.readableBytes()==0,"codec consumes exact command");
        }finally{buffer.release();}
        require(NativeWarlockGlideClient.valid(committed),"supported real Solar command admitted");
        require(!NativeWarlockGlideClient.valid(new GuardianGlidePhysicsPacket(0,start,inventory,81.25,Vec3.ZERO,0,false,start)),"zero identity rejected");
        require(!NativeWarlockGlideClient.valid(new GuardianGlidePhysicsPacket(id,start,7,81.25,Vec3.ZERO,0,false,start)),"unsupported inventory rejected");
        require(!NativeWarlockGlideClient.valid(new GuardianGlidePhysicsPacket(id,start,inventory,81.25,new Vec3(Double.NaN,0,0),0,false,start)),"invalid command rejected");
        require(!NativeWarlockGlideClient.valid(new GuardianGlidePhysicsPacket(id,start,inventory,81.25,Vec3.ZERO,0,false,start-1)),"pre-start command rejected");

        var state=new NativeWarlockGlideClient.CommandState(committed);
        var first=state.advance(100,new Vec3(0,-.9,0),1,1,79,0,.08,null);
        same(first.velocity(),committed.velocity(),"already integrated server command moves unchanged");
        require(first.committed()&&first.firstCatch()&&first.gravityScale()==committed.gravityScale(),"fast-fall catch is a committed witness");
        require(state.advance(100,new Vec3(8,-2,8),-1,0,0,0,.08,null)==null,"repeated travel cannot advance or move twice");

        // Collision clipping or an independently accepted super can change the
        // current delta. The actual consumer must predict from that exact value.
        var external=new Vec3(.61,.27,-.43);
        var expected=WarlockGlideBinding.step(NativeWarlockGlidePhysics.parameters(inventory),null,external,-1,1,23,.4,first.gravityScale(),.08,false);
        var predicted=state.advance(101,external,-1,1,23,.4,.08,null);
        same(predicted.velocity(),expected.velocity(),"prediction preserves actual external momentum input");
        require(predicted.gravityScale()==expected.gravityScale()&&!predicted.committed()&&!predicted.firstCatch(),"prediction never repeats first catch");

        require(!state.offer(committed),"duplicate server command ignored");
        require(!state.offer(new GuardianGlidePhysicsPacket(id,start,inventory,81.25,Vec3.ZERO,0,false,start-1)),"older server command ignored");
        require(!state.offer(new GuardianGlidePhysicsPacket(GuardianActionIdentity.of(730,513),start,inventory,81.25,Vec3.ZERO,0,false,start+1)),"other cast cannot update this flight");
        require(!state.offer(new GuardianGlidePhysicsPacket(id,start,3686638443L,81.25,Vec3.ZERO,0,false,start+1)),"different selected style cannot rebind flight");

        var next=new GuardianGlidePhysicsPacket(id,start,inventory,81.25,new Vec3(-.12,-.03,.4),.15f,false,start+1);
        require(state.offer(next),"new server command accepted");
        require(state.advance(101,Vec3.ZERO,0,0,0,0,.08,null)==null,"new packet during consumed local tick waits");
        var second=state.advance(102,external,0,0,179,.5,.08,null);
        same(second.velocity(),next.velocity(),"new command consumed once without applying gravity again");
        require(second.committed()&&!second.firstCatch()&&second.serverTick()==start+1,"exact committed command provenance");

        // The shared binding and actual client consumer cover all admitted keys.
        for(long key:new long[]{3686638442L,3686638443L,3686638441L}){
            var packet=new GuardianGlidePhysicsPacket(id,start,key,81.25,new Vec3(.2,-.1,-.1),.1f,false,start);
            var consumer=new NativeWarlockGlideClient.CommandState(packet);
            var entered=consumer.advance(1,Vec3.ZERO,0,0,0,0,.08,null);
            for(int i=2;i<=9;i++){
                var input=new Vec3(.03*i,-.02*i,.04*i);
                var source=WarlockGlideBinding.step(NativeWarlockGlidePhysics.parameters(key),null,input,i%3-1,(i+1)%3-1,i*43,
                    .25*i,entered.gravityScale(),.08,false);
                entered=consumer.advance(i,input,i%3-1,(i+1)%3-1,i*43,.25*i,.08,null);
                same(entered.velocity(),source.velocity(),"key "+key+" prediction "+i);
                require(entered.gravityScale()==source.gravityScale()&&!entered.committed(),"key "+key+" source scale "+i);
            }
        }
        System.out.println("WarlockGlideClientCheck passed: "+checks+" finite command/codec assertions; no Minecraft instance or world created.");
    }
}
