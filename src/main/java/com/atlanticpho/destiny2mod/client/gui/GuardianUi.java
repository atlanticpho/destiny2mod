package com.atlanticpho.destiny2mod.client.gui;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import java.util.List;
final class GuardianUi {
 static final ArmorSlot[] ORDER={ArmorSlot.HEAD,ArmorSlot.GAUNTLET,ArmorSlot.CHEST,ArmorSlot.LEGS,ArmorSlot.CLASS_ITEM};
 static void statIcon(GuiGraphics g,ArmorStat stat,int x,int y,int size){var path=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2mod","textures/gui/inspect/stats/"+stat.name().toLowerCase(java.util.Locale.ROOT)+".png");g.blit(path,x,y,size,size,0,0,48,48,48,48);}
 static void stats(GuiGraphics g,List<Integer> values,int x,int y){int row=0;for(var stat:ArmorStat.DISPLAY_ORDER){int n=values.get(stat.ordinal()),yy=y+row++*12;statIcon(g,stat,x+8,yy,10);g.fill(x+30,yy+2,x+101,yy+8,0x775b6169);g.fill(x+30,yy+2,x+30+Math.clamp(n,0,200)*71/200,yy+8,0xffe3e4e7);g.fill(x+65,yy+1,x+66,yy+9,0xffbbbbbd);InspectTheme.text(g,""+n,x+108,yy,InspectTheme.WHITE);}}
 static int rarityColor(ItemStack stack){return switch(stack.getOrDefault(ModDataComponents.RARITY.get(),Rarity.COMMON)){case COMMON->0xff6b747b;case UNCOMMON->0xff47764b;case RARE->0xff466c94;case LEGENDARY->0xff69507a;case EXOTIC->0xffc4ae49;};}
 static String setText(D2ArmorData d){return d==null?"":ArmorCatalog.label(d.setId());}
 private GuardianUi(){}
}
