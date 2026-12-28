import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.network.GuardianLoadoutRequest;
import com.atlanticpho.destiny2mod.network.GuardianLoadoutStatePacket;
import com.atlanticpho.destiny2mod.network.SkillLoadoutPacket;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;

/** Persisted and wire identities stay unsigned and bounded, before server ownership validation. */
public final class GuardianLoadoutCodecChecks {
    private static int checks;
    private static void check(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
    private static void rejects(Runnable operation,String why){checks++;try{operation.run();}catch(IllegalArgumentException expected){return;}throw new AssertionError(why);}
    private static GuardianLoadoutStatePacket snapshot(GuardianLoadout current,String notice){
        var branches=new ArrayList<GuardianLoadoutStatePacket.Branch>();
        for(var element:GuardianElement.values()){
            var configuration=element==current.element()?current:GuardianLoadout.empty(current.guardianClass(),element);
            branches.add(new GuardianLoadoutStatePacket.Branch(configuration,new SkillLoadoutPacket(current.guardianClass().ordinal(),element.ordinal(),1,2,3,4)));
        }
        return new GuardianLoadoutStatePacket(current.element(),branches,notice);
    }
    public static void main(String[] args){
        check(GuardianSkillDefinitions.entries().size()==565,"all class/element options include Strand and Prismatic passives");
        for(var entry:GuardianSkillDefinitions.entries())check(GuardianSkillDefinitions.entry(entry.guardianClass(),entry.element(),entry.inventoryHash()).orElseThrow().equals(entry),"definition identity lookup");
        for(var kind:GuardianClass.values())for(var element:GuardianElement.values()){
            var aspects=GuardianSkillDefinitions.entries().stream().filter(e->e.guardianClass()==kind&&e.element()==element&&e.category().equals("aspect")).sorted(java.util.Comparator.comparingLong(GuardianSkillDefinitions.Entry::inventoryHash)).toList();
            var fragments=GuardianSkillDefinitions.entries().stream().filter(e->e.guardianClass()==kind&&e.element()==element&&e.category().equals("fragment")).sorted(java.util.Comparator.comparingLong(GuardianSkillDefinitions.Entry::inventoryHash)).toList();
            var empty=GuardianLoadout.empty(kind,element);check(GuardianSkillDefinitions.valid(empty),"empty configured branch is valid");
            check(aspects.size()>=2&&!fragments.isEmpty(),"every class/branch has real passive metadata");
            check(GuardianSkillDefinitions.capacity(empty)==0,"empty aspect slots provide no fragment capacity");
            var capacity=aspects.get(0).aspectCapacity()+aspects.get(1).aspectCapacity();
            var selected=new GuardianLoadout(kind,element,List.of(aspects.get(0).inventoryHash(),aspects.get(1).inventoryHash()),fragments.subList(0,capacity).stream().map(GuardianSkillDefinitions.Entry::inventoryHash).toList());
            check(GuardianSkillDefinitions.valid(selected)&&GuardianSkillDefinitions.cost(selected)==capacity
                    &&GuardianSkillDefinitions.capacity(selected)==capacity,"real Manifest capacity accepts an exactly full branch");
            var encoded=GuardianLoadout.CODEC.encodeStart(JsonOps.INSTANCE,selected).getOrThrow();
            check(GuardianLoadout.CODEC.parse(JsonOps.INSTANCE,encoded).getOrThrow().equals(selected),"saved configuration round trip");
            var packet=snapshot(selected,"配置已保存，效果尚未接入");var buffer=Unpooled.buffer();
            try{GuardianLoadoutStatePacket.STREAM_CODEC.encode(buffer,packet);check(GuardianLoadoutStatePacket.STREAM_CODEC.decode(buffer).equals(packet)&&!buffer.isReadable(),"owner state wire round trip consumes exactly its payload");}finally{buffer.release();}
            var tooMany=new ArrayList<>(selected.fragments());tooMany.add(fragments.get(capacity).inventoryHash());
            check(!GuardianSkillDefinitions.valid(new GuardianLoadout(kind,element,selected.aspects(),tooMany)),"model format does not bypass actual branch capacity");
            check(!GuardianSkillDefinitions.valid(new GuardianLoadout(kind,element,List.of(aspects.get(0).inventoryHash(),0L),selected.fragments())),
                    "removing an aspect rechecks the remaining fragment capacity");
            if(element==GuardianElement.STRAND||element==GuardianElement.PRISMATIC){
                check(aspects.stream().noneMatch(e->e.runtimeAvailable()||GuardianSkillDefinitions.runtimeAvailable(selected,"aspect",e.inventoryHash()))
                        &&fragments.stream().noneMatch(e->e.runtimeAvailable()||GuardianSkillDefinitions.runtimeAvailable(selected,"fragment",e.inventoryHash())),
                        "newly configured Strand and Prismatic passives remain unavailable as gameplay");
            }
        }
        var domain=new GuardianLoadout(GuardianClass.TITAN,GuardianElement.ARC,List.of(GuardianLoadout.MAX_INVENTORY_HASH,0L),List.of());var buffer=Unpooled.buffer();
        try{var packet=snapshot(domain,"");GuardianLoadoutStatePacket.STREAM_CODEC.encode(buffer,packet);check(GuardianLoadoutStatePacket.STREAM_CODEC.decode(buffer).equals(packet),"wire codec retains unsigned uint32 endpoint without int truncation");}finally{buffer.release();}
        for(long value:new long[]{-1,0,0xffff_ffffL,0x1_0000_0000L,Long.MAX_VALUE}){
            buffer=Unpooled.buffer();try{var request=new GuardianLoadoutRequest(GuardianLoadoutRequest.FRAGMENT,1,value);GuardianLoadoutRequest.STREAM_CODEC.encode(buffer,request);check(GuardianLoadoutRequest.STREAM_CODEC.decode(buffer).equals(request),"request codec preserves hostile values for server rejection, never clamps");}finally{buffer.release();}
        }
        for(int count:new int[]{-1,GuardianLoadout.MAX_FRAGMENTS+1,Integer.MAX_VALUE}){
            var malformed=Unpooled.buffer();try{ByteBufCodecs.VAR_INT.encode(malformed,0);ByteBufCodecs.VAR_INT.encode(malformed,0);ByteBufCodecs.VAR_INT.encode(malformed,0);ByteBufCodecs.VAR_LONG.encode(malformed,0L);ByteBufCodecs.VAR_LONG.encode(malformed,0L);ByteBufCodecs.VAR_INT.encode(malformed,count);rejects(()->GuardianLoadoutStatePacket.STREAM_CODEC.decode(malformed),"wire list length rejected before allocation/read");}finally{malformed.release();}
        }
        for(int[] identity:new int[][]{{-1,0},{GuardianClass.values().length,0},{0,-1},{0,GuardianElement.values().length}}){
            var malformed=Unpooled.buffer();try{ByteBufCodecs.VAR_INT.encode(malformed,0);ByteBufCodecs.VAR_INT.encode(malformed,identity[0]);ByteBufCodecs.VAR_INT.encode(malformed,identity[1]);rejects(()->GuardianLoadoutStatePacket.STREAM_CODEC.decode(malformed),"unsupported wire identity rejected before constructing enum");}finally{malformed.release();}
        }
        var state=snapshot(GuardianLoadout.empty(GuardianClass.WARLOCK,GuardianElement.SOLAR),"");
        check(state.active().configuration().element()==GuardianElement.SOLAR&&state.active().skills().superType()==1,
                "Equipped skills and branch are one atomic snapshot");
        var reordered=new ArrayList<>(state.branches());java.util.Collections.swap(reordered,0,1);
        rejects(()->new GuardianLoadoutStatePacket(state.equipped(),reordered,""),"Saved branch order cannot alias another element");
        rejects(()->new GuardianLoadoutStatePacket(state.equipped(),state.branches().subList(0,5),""),"Incomplete saved branch snapshot rejected");
        rejects(()->new GuardianLoadoutStatePacket.Branch(domain,new SkillLoadoutPacket(GuardianClass.HUNTER.ordinal(),0,0,0,0,0)),"Skills cannot cross class identity");
        rejects(()->new GuardianLoadout(GuardianClass.TITAN,GuardianElement.ARC,List.of(-1L,0L),List.of()),"negative stored hash rejected");
        rejects(()->new GuardianLoadout(GuardianClass.TITAN,GuardianElement.ARC,List.of(0x1_0000_0000L,0L),List.of()),"oversized stored hash rejected");
        rejects(()->new GuardianLoadout(GuardianClass.TITAN,GuardianElement.ARC,List.of(1L,1L),List.of()),"duplicate stored aspect rejected");
        rejects(()->new GuardianLoadout(GuardianClass.TITAN,GuardianElement.ARC,List.of(0L,0L),List.of(1L,1L)),"duplicate stored fragment rejected");
        check(GuardianElement.CODEC.parse(JsonOps.INSTANCE,new com.google.gson.JsonPrimitive("unregistered")).error().isPresent(),"unsupported branch never aliases Arc");
        System.out.println("PASS GuardianLoadoutCodecChecks: "+checks+" checks; 18 branches, real capacities, unsigned and hostile wire identities");
    }
}
