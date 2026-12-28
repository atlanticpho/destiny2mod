package com.atlanticpho.destiny2mod.armor;
import java.util.*;
/** Pure, shared pricing and transition rules; Minecraft balance, not Bungie prices. */
public final class ArmorGrowth {
 public static final int QUERY=0,UPGRADE=1,MOD=2,REMOVE=3,SWAP=4,BALANCE=5,UNTUNE=6,SOCKET=7;
 public record Quote(D2ArmorData next,int glimmer,int cores,int prisms,int alloys,String notice){public boolean allowed(){return next!=null;}public String cost(){return glimmer+" 微光 / "+cores+" 核心 / "+prisms+" 棱镜 / "+alloys+" 合金";}}
 private static Quote no(String s){return new Quote(null,0,0,0,0,s);}
 public static Quote quote(D2ArmorData d,int op,int arg,int donor){
  return quote(d,op,arg,donor,null);
 }
 public static Quote quote(D2ArmorData d,int op,int arg,int donor,ArmorSlot owner){
  if(d==null||!d.valid())return no("护甲数据无效");
  if(op==SOCKET){
   int socket=donor;
   var mod=ArmorMod.byKey(arg);
   if(arg!=0&&!d.hasPartSockets())return no("此护甲没有可更换的模组槽");
   if(owner==null||!d.fits(owner)||socket<0||socket>=ArmorMod.COUNT||
       arg!=0&&(mod==null||!mod.fits(owner,socket)))return no("模组与槽位不符");
   var next=d.withSocket(socket,mod);
   if(owner==ArmorSlot.CLASS_ITEM&&mod!=null){
    int consumers=0;
    for(var key:next.partMods()){
     var x=ArmorMod.byKey(key);
     if(x!=null&&(x.family.equals("FINISHER")||x==ArmorMod.EMPOWERED_FINISH))consumers++;
    }
    if(consumers>1)return no("终结技充能模组冲突");
   }
   if(mod==ArmorMod.DYNAMO&&ArmorModRules.copies(next,mod)>2)return no("充沛仅支持两层");
   if(next.equals(d))return no(mod==null?"模组槽为空":"此模组已安装");
   if(next.energyUsed()>next.energyCapacity())return no("模组能量不足");
   if(!next.valid())return no("无效配置");
   var tune=next.tuning();
   if(tune.mode().equals("swap")&&next.withGrowth(next.masterworkLevel(),next.modStats(),
      new D2ArmorData.Tuning(0,"none",-1)).effectiveStats().get(tune.donor())<5)return no("转出属性不足 5，请先取消调谐");
   return new Quote(next,0,0,0,0,"可应用");
  }
  var mods=new ArrayList<>(d.modStats());var tuning=d.tuning();int level=d.masterworkLevel(),g=0,c=0,p=0,a=0;
  switch(op){
   case UPGRADE->{if(level==5)return no("已达大师杰作上限");level++;g=500*level;c=level;p=level>=3?1:0;a=level==5?1:0;}
   case MOD,REMOVE->{return no("请从护甲模组槽位操作");}
   case SWAP->{if(arg!=d.tuning().tunedStat())return no("此护甲固定调谐属性为 "+ArmorStat.values()[d.tuning().tunedStat()].label());if(arg<0||arg>5||donor<0||donor>5||arg==donor)return no("选择不同的转出与转入属性");tuning=new D2ArmorData.Tuning(arg,"swap",donor);g=1000;p=1;}
   case BALANCE->{tuning=new D2ArmorData.Tuning(d.tuning().tunedStat(),"balance",-1);g=1000;p=1;}
   case UNTUNE->{if(tuning.mode().equals("none"))return no("尚未调谐");tuning=new D2ArmorData.Tuning(tuning.tunedStat(),"none",-1);}
   default->{return no("未知操作");}
  }
  if((op==SWAP||op==BALANCE)&&(d.tier()!=5||level!=5))return no("调谐需要 Tier 5、大师杰作 5");
  if(tuning.mode().equals("swap")){
   var untuned=d.withGrowth(level,mods,new D2ArmorData.Tuning(0,"none",-1));
   if(untuned.effectiveStats().get(tuning.donor())<5)return no("转出属性不足 5，请先取消调谐");
  }
  var next=d.withGrowth(level,mods,tuning);if(next.equals(d))return no("当前已是此配置");if(next.energyUsed()>next.energyCapacity())return no("模组能量不足");if(!next.valid())return no("无效配置");
  return new Quote(next,g,c,p,a,"可应用");
 }
}
