package com.atlanticpho.destiny2mod.client.tooltip;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.inventory.tooltip.ArmorTooltip;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;
import java.util.*;
public final class ClientArmorTooltip implements ClientTooltipComponent {
 private final List<Component> rows=new ArrayList<>();private Rarity rarity;private int tier;
 public ClientArmorTooltip(ArmorTooltip t){
  var s=t.stack();var d=s.get(ModDataComponents.ARMOR_DATA.get());rarity=s.getOrDefault(ModDataComponents.RARITY.get(),Rarity.COMMON);tier=d==null?1:d.tier();
  line(s.getHoverName().getString());line("★".repeat(tier)+"☆".repeat(5-tier)+"  Tier "+tier);
  if(d==null){line("无效护甲数据");return;}
  line((rarity==Rarity.COMMON?"普通":rarity==Rarity.EXOTIC?"异域":"传说")+" · "+d.guardianClass().label()+" · "+((D2ArmorPiece)s.getItem()).armorSlot().label+" · 光等 "+s.getOrDefault(ModDataComponents.LIGHT_LEVEL.get(),0));
  line(ArmorCatalog.label(d.setId())+" · "+d.archetype().label());
        var effective=d.effectiveStats();
        for(var stat:ArmorStat.DISPLAY_ORDER)line(stat.label()+"  "+effective.get(stat.ordinal())+"   （基础 "+d.baseStats().get(stat.ordinal())+"）");
  line("大师杰作 "+d.masterworkLevel()+"/5 · 模组能量 "+d.energyUsed()+"/"+d.energyCapacity());
  line("调谐："+switch(d.tuning().mode()){case "swap"->ArmorStat.values()[d.tuning().donor()].label()+" −5 → "+ArmorStat.values()[d.tuning().tunedStat()].label()+" +5";case "balance"->"最低三项 +1";default->"未调谐（需 Tier 5、大师杰作 5）";});
  if(d.exotic()&&"auto_loading_link".equals(d.exoticPerk())){line("自动装填链：持续为手持自动步枪/机枪补弹");line("消耗背包弹药；每 1.5 秒补充弹匣的 10%");line("击杀后 6 秒：伤害 +10%、散布 −20%");line("击杀生成少量弹药；空中散布 −15%");}
  else if(d.setId().equals("techsec")){line("2件 Wrecker：动能对护盾／造物伤害 +50%");line("4件 Concussive Rounds：动能击败强敌或破盾");line("释放 4 格致盲冲击（3 秒，间隔 1 秒）");}
  else {var set=com.atlanticpho.destiny2mod.perk.ArmorSetRegistry.get(d.setId());line(set==null?"套装：外观系列，无额外套装特性":"套装：2 件 / 4 件激活对应效果");}
  line("H → 护甲养成 · Tier 固定，升级不改变稀有度");
 }
 private void line(String s){rows.add(Component.literal(s));}
 public int getHeight(){return rows.size()*10+4;}
    private int width=-1;
    public int getWidth(Font f){
        if(width<0){
            int max=rows.isEmpty()?100:0;
            for(var row:rows)max=Math.max(max,f.width(row));
            width=max+8;
        }
        return width;
    }
 public void renderImage(Font f,int x,int y,GuiGraphics g){g.fill(x-3,y-3,x+getWidth(f)+3,y+20,ClientGunTooltip.headerColorFor(rarity));}
 public void renderText(Font f,int x,int y,Matrix4f pose,MultiBufferSource.BufferSource buffer){for(int i=0;i<rows.size();i++)f.drawInBatch8xOutline(rows.get(i).getVisualOrderText(),x,y+i*10,i==1?ClientGunTooltip.starColorFor(tier):i<2?0xffffffff:0xffd3dbe6,0,pose,buffer,15728880);}
}
