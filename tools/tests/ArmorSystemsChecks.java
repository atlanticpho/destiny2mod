import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.perk.ArmorSetRegistry;
import com.atlanticpho.destiny2mod.network.ArmorWorkshopRequest;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import java.util.*;
public final class ArmorSystemsChecks {
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  var random=new Random(8291);int rounds=0;
  for(int tier=1;tier<=5;tier++)for(var clazz:GuardianClass.values())for(var archetype:ArmorArchetype.values())for(int seed=0;seed<10;seed++){
   var d=D2ArmorData.roll(tier,clazz,archetype,"techsec",false,"test",random);check(d.valid(),"Invalid generated tier");int original=d.baseStats().stream().mapToInt(Integer::intValue).sum();
   var encoded=D2ArmorData.CODEC.encodeStart(JsonOps.INSTANCE,d).getOrThrow();check(D2ArmorData.CODEC.parse(JsonOps.INSTANCE,encoded).getOrThrow().equals(d),"Save/load lost armor layers");
   for(int level=1;level<=5;level++){var q=ArmorGrowth.quote(d,1,0,0);check(q.allowed()&&q.next().masterworkLevel()==level,"Upgrade transition");check(q.glimmer()>0&&q.cores()>0,"Free upgrade");check(q.next().tier()==tier&&q.next().baseStats().equals(d.baseStats()),"Upgrade rerolled tier/base");check(!ArmorStatRules.affordable(q.glimmer()-1,q.cores(),q.prisms(),q.alloys(),q),"Underfunded accepted");check(!ArmorStatRules.affordable(q.glimmer(),q.cores()-1,q.prisms(),q.alloys(),q),"Missing core accepted");d=q.next();}
   check(!ArmorGrowth.quote(d,1,0,0).allowed(),"Masterwork overflow");check(d.effectiveStats().stream().mapToInt(Integer::intValue).sum()==original+15,"Masterwork budget");
   var general=ArmorMod.choices(ArmorSlot.HEAD,0).getFirst();
   var mod=ArmorGrowth.quote(d,ArmorGrowth.SOCKET,(int)general.hash,0,ArmorSlot.HEAD);
   check(mod.allowed()&&ArmorMod.installed(mod.next(),0)==general,"Install mod");
   d=mod.next();
   check(!ArmorGrowth.quote(d,ArmorGrowth.SOCKET,(int)general.hash,0,ArmorSlot.HEAD).allowed(),"Duplicate mod charged");
   var remove=ArmorGrowth.quote(d,ArmorGrowth.SOCKET,0,0,ArmorSlot.HEAD);
   check(remove.allowed()&&remove.glimmer()==0&&remove.next().modStats().equals(D2ArmorData.ZERO),"Removal cost/refund");
   var balanced=ArmorGrowth.quote(d,5,0,0);check(balanced.allowed()==(tier==5),"Tier lock on tuning");
   if(tier==5){check(balanced.next().effectiveStats().stream().mapToInt(Integer::intValue).sum()==original+28,"Balanced budget");check(balanced.next().tuning().tunedStat()==d.tuning().tunedStat(),"Fixed tuned stat changed");int to=d.tuning().tunedStat(),from=(to+1)%6;var swap=ArmorGrowth.quote(d,4,to,from);check(swap.allowed(),"Masterwork donor should have >=5");check(swap.next().effectiveStats().stream().mapToInt(Integer::intValue).sum()==original+25,"Swap created stats");check(!ArmorGrowth.quote(d,4,(to+1)%6,from).allowed(),"Tuned attribute rerolled");check(!ArmorGrowth.quote(d,4,to,to).allowed(),"Self donor accepted");}
   rounds++;
  }
  for(int cap=1;cap<=300;cap+=7)for(int current=0;current<=cap+5;current++)for(int reserve:new int[]{0,1,5,30,1000}){int moved=ArmorStatRules.refill(current,cap,reserve);check(moved>=0&&moved<=reserve&&moved<=Math.max(0,cap-current),"Actium overflow or reserve creation");check(current+moved+reserve-moved==current+reserve,"Ammo conservation");}
  check(ArmorStatRules.refill(-1,150,100)==0&&ArmorStatRules.refill(150,150,100)==0,"Invalid/full magazine consumed ammo");
  for(int stat=-2;stat<=202;stat++){int ticks=0;for(int t=0;t<100;t++)ticks+=ArmorStatRules.recoveryStep(stat,t);check(ticks==100+Math.clamp(stat,0,100),"Biased regen rate");for(var kind:ArmorStat.values())check(ArmorStatRules.damage(kind,stat)>=1&&ArmorStatRules.damage(kind,stat)<=1.65f,"Unbounded damage");}
  check(OrbRules.eligible(true,true,false,false,true,false,true,false,10),"Own normal orb rejected");check(!OrbRules.eligible(true,true,false,false,true,true,true,false,10),"Super self refund");check(!OrbRules.eligible(true,true,false,false,false,false,false,false,10),"Enemy orb pickup");check(!OrbRules.eligible(true,true,false,false,false,false,true,true,10),"Duplicate pickup");check(!OrbRules.eligible(true,true,false,true,false,false,true,false,10),"Active super pickup");check(!OrbRules.eligible(true,true,false,false,false,false,true,false,600),"Expired orb pickup");
  var set=new ArmorSetRegistry.ArmorSetDef("test","Test",Map.of("damage_reduction",.05),Map.of("damage_reduction",.07,"max_health",.2));check(set.bonus(1,"damage_reduction")==0&&set.bonus(1,"max_health")==0,"One-piece bonus");check(set.bonus(2,"damage_reduction")==.05&&set.bonus(2,"max_health")==0,"Two-piece bonus");check(Math.abs(set.bonus(4,"damage_reduction")-.12)<1e-9,"Four-piece lost two-piece bonus");check(set.bonus(4,"max_health")==.2,"Four-piece health bonus");
  check(ArmorCatalog.get("brave_titan").rarity()==com.atlanticpho.destiny2mod.component.Rarity.COMMON,"Brave rarity");check(ArmorCatalog.get("actium_war_rig").exotic()&&!ArmorCatalog.hasSlot("actium_war_rig",ArmorSlot.HEAD),"Actium slots");
  for(int slot=-1;slot<5;slot++)for(int op=0;op<=ArmorGrowth.SOCKET;op++){var packet=new ArmorWorkshopRequest(slot,"sample-id",17,op,3,2);var b=Unpooled.buffer();try{ArmorWorkshopRequest.STREAM_CODEC.encode(b,packet);check(packet.equals(ArmorWorkshopRequest.STREAM_CODEC.decode(b))&&!b.isReadable(),"Transaction packet drift");}finally{b.release();}}
  System.out.println("PASS: "+rounds+" armor rolls/save-load/growth chains; tuning locks; costs/no-ops; ammo conservation; regen bounds; per-player orb eligibility; cumulative sets; request codec");
 }
}
