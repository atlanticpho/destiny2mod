import com.atlanticpho.destiny2mod.ability.NativeBladeRootMotion;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.google.gson.JsonParser;
import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Finite source codec / current MC injection compatibility, never a client. */
public final class BladeRootMotionCheck {
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception {
        var data=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();int checked=0;
        float max=0;for(var item:data.getAsJsonArray("cases")){
            var row=item.getAsJsonArray();float frame=row.get(0).getAsFloat(),expected=row.get(1).getAsFloat();
            float error=Math.abs(NativeBladeRootMotion.sourceZAtFrame(frame)-expected);max=Math.max(max,error);
            require(error<=2e-7,"Original continuous8B42 differs at "+frame);checked++;
        }
        var clip=GuardianMotionClips.parse(JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject());
        float clockError=0;for(int i=0;i<=640;i++){
            float elapsed=i/16f;var body=GuardianActionPlayback.sample(GuardianActionPlayback.Mode.SOURCE_ONCE,clip,elapsed,40,false);
            float frame=body.time()*1.5f,error=Math.abs(frame-NativeBladeRootMotion.sourceFrame(elapsed));clockError=Math.max(clockError,error);
            require(error<8e-6,"Actual SOURCE_ONCE body and actor root clocks differ");
        }
        double anchor=64,elapsed=17.7294975*40/59,height=NativeBladeRootMotion.height(elapsed);
        var late=new NativeBladeRootMotion.Cursor(12345,1000,anchor);
        require(Math.abs(late.consume(20,elapsed,anchor+height).wantedDy())<1e-12,"Late packet raised an already raised actor twice");
        require(late.consume(20,elapsed,anchor+height)==null,"Repeated local tick moved twice");
        require(late.consume(21,elapsed-1,anchor+height)==null,"Backward time moved actor");
        var blocked=new NativeBladeRootMotion.Cursor(12346,1000,anchor);var first=blocked.consume(10,4,anchor);
        var next=blocked.consume(11,5,anchor);require(Math.abs(next.wantedDy()-(NativeBladeRootMotion.height(5)-NativeBladeRootMotion.height(4)))<1e-12,"Collision accumulated blocked lift");
        var end=new NativeBladeRootMotion.Cursor(12347,1000,anchor);
        require(end.consume(40,40,anchor)!=null&&end.consume(41,41,anchor)==null,"SOURCE_ONCE gained motion after end");
        var packet=read("net/minecraft/server/network/ServerGamePacketListenerImpl.class");var method=packet.methods.stream().filter(m->m.name.equals("handleMovePlayer")).findFirst().orElseThrow();
        int y=0,ground=0,invalidAt=-1,secondYAt=-1,index=0;
        for(var ins:method.instructions){
            if(ins instanceof MethodInsnNode call){
                if(call.owner.equals("net/minecraft/network/protocol/game/ServerboundMovePlayerPacket")&&call.name.equals("getY")){if(++y==2)secondYAt=index;}
                if(call.owner.equals("net/minecraft/network/protocol/game/ServerboundMovePlayerPacket")&&call.name.equals("isOnGround"))ground++;
                if(call.name.equals("containsInvalidValues"))invalidAt=index;
            }index++;
        }
        require(y==2&&ground==5&&invalidAt>=0&&secondYAt>invalidAt,"Current packet hook ABI changed y="+y+" ground="+ground+" invalidAt="+invalidAt+" secondYAt="+secondYAt);
        var living=read("net/minecraft/world/entity/LivingEntity.class");var helper=living.methods.stream().filter(m->m.name.equals("handleRelativeFrictionAndCalculateMovement")).findFirst().orElseThrow();
        int moves=0;for(var ins:helper.instructions)if(ins instanceof MethodInsnNode call&&call.name.equals("move")){
            require(call.owner.equals("net/minecraft/world/entity/LivingEntity")&&call.desc.equals("(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"),"Current local move owner changed");moves++;
        }
        require(moves==1,"Current standard travel no longer has one actual move");
        for(String name:new String[]{"com/atlanticpho/destiny2mod/ability/NativeBladeRootMotionServer.class","com/atlanticpho/destiny2mod/client/NativeBladeRootMotionClient.class"})
            for(var m:read(name).methods)for(var ins:m.instructions)if(ins instanceof MethodInsnNode call)require(!call.name.equals("setNoGravity")&&!call.name.equals("teleport"),"Adapter changed gravity state or teleported");
        System.out.println("PASS original_codec_cases="+checked+" max_source_error="+max+" body_clock_cases=641 max_frame_error="+clockError
            +" photo_frame_height_blocks="+height+" late_replay_no_double_lift=true blocked_delta_not_replayed=true duplicate_tick_and_backwards_rejected=true"
            +" after_END_no_step=true actual_packet_getY=2 invalid_validation_untouched=true actual_ground_reads=5 actual_standard_move=1 no_gravity_flag_or_teleport=true MC=false visual=false");
    }
    private static ClassNode read(String name)throws Exception {try(var in=BladeRootMotionCheck.class.getClassLoader().getResourceAsStream(name)){require(in!=null,"Missing actual class "+name);var node=new ClassNode();new ClassReader(in).accept(node,0);return node;}}
}
