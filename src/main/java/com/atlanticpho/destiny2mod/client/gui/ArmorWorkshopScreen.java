package com.atlanticpho.destiny2mod.client.gui;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public final class ArmorWorkshopScreen extends Screen implements GuardianMenuSession.Child {
 private final NativeCharacterOptions.Card card=new NativeCharacterOptions.Card();
 @Override public Screen parent(){return parent;}
 private boolean enchantments;private int enchantPage;
 private final Screen parent;private final int slot;private ArmorWorkshopState state;private int stat,donor=1,op=1;private boolean pending=true;private InspectTheme theme;private final NativeCharacterScene.ItemPreview preview=new NativeCharacterScene.ItemPreview();
 public ArmorWorkshopScreen(Screen parent,int slot){super(Component.literal("护甲养成"));this.parent=parent;this.slot=slot;NetworkHandler.sendToServer(new ArmorWorkshopRequest(slot,"",0,0,0,0));}
 public ArmorWorkshopScreen(Screen parent,int slot,int operation){this(parent,slot);op=operation;}
 public ArmorWorkshopScreen(Screen parent,int slot,int operation,ArmorStat target){this(parent,slot,operation);stat=target.ordinal();}
 public static void receive(ArmorWorkshopState s){if(Minecraft.getInstance().screen instanceof ArmorModsScreen mods){mods.receive(s);return;}if(Minecraft.getInstance().screen instanceof ArmorWorkshopScreen w&&w.slot==s.slot()){w.state=s;w.pending=false;if(w.op==4&&s.stack().get(ModDataComponents.ARMOR_DATA.get())!=null)w.stat=s.stack().get(ModDataComponents.ARMOR_DATA.get()).tuning().tunedStat();w.rebuildWidgets();}}
 private ArmorGrowth.Quote quote;
    private final java.util.List<net.minecraft.util.FormattedCharSequence> enchantRows=new java.util.ArrayList<>(7);
    @Override protected void init(){
        enchantRows.clear();
  NativeSubclassScene.prepareViewport();
  if(state!=null)com.atlanticpho.destiny2mod.client.render.armor.ArmorArtAssets.prepareDisplay(
      com.atlanticpho.destiny2mod.client.render.armor.ArmorPlayerLayer.art(minecraft.player,state.stack()));
  theme=new InspectTheme(width,height);
  addRenderableWidget(theme.button(enchantments?"装备模组":"附魔",236,70,52,16,b->{enchantments=!enchantments;enchantPage=0;rebuildWidgets();}));
        if(enchantments){
            if(state!=null){
                var entries=new java.util.ArrayList<>(state.stack().getTagEnchantments().entrySet());
                entries.sort(java.util.Comparator.comparing(e->e.getKey().unwrapKey().map(k->k.location().toString()).orElse("")));
                enchantPage=Math.min(enchantPage,Math.max(0,(entries.size()-1)/7));
                for(int i=enchantPage*7;i<Math.min(entries.size(),(enchantPage+1)*7);i++){
                    var entry=entries.get(i);
                    var label=net.minecraft.world.item.enchantment.Enchantment.getFullname(entry.getKey(),entry.getIntValue());
                    enchantRows.add(font.split(label,240).getFirst());
                }
            }
   addRenderableWidget(theme.button("上一页",48,285,58,20,b->{enchantPage=Math.max(0,enchantPage-1);rebuildWidgets();}));
   var next=addRenderableWidget(theme.button("下一页",116,285,58,20,b->{enchantPage++;rebuildWidgets();}));
   next.active=state!=null&&(enchantPage+1)*7<state.stack().getTagEnchantments().size();
   addRenderableWidget(theme.button("Esc 返回",568,342,66,17,b->onClose()));return;
  }
  String[] labels={"升级","属性模组","拆除模组","定向调谐","均衡调谐","取消调谐"};for(int i=0;i<6;i++){final int n=i+1;addRenderableWidget(theme.button((op==n?"● ":"")+labels[i],48+i*40,137,37,30,b->select(n)));}
  addRenderableWidget(theme.button("目标："+ArmorStat.values()[stat].label(),48,190,111,20,b->{if(op!=4)stat=(stat+1)%6;rebuildWidgets();}));addRenderableWidget(theme.button("转出："+ArmorStat.values()[donor].label(),165,190,111,20,b->{donor=(donor+1)%6;rebuildWidgets();}));
  var q=quote=quote();var apply=addRenderableWidget(theme.button(pending?"处理中…":"支付并应用",188,287,100,23,b->apply()));apply.active=!pending&&q!=null&&q.allowed()&&state.glimmer()>=q.glimmer()&&state.cores()>=q.cores()&&state.prisms()>=q.prisms()&&state.alloys()>=q.alloys()&&(op!=1||state.station());addRenderableWidget(theme.button("Esc 返回",568,342,66,17,b->onClose()));
 }
 private ArmorGrowth.Quote quote(){return state==null?null:ArmorGrowth.quote(state.stack().get(ModDataComponents.ARMOR_DATA.get()),op,stat,donor);}
 private void select(int n){op=n;if(n==4&&state!=null&&state.stack().get(ModDataComponents.ARMOR_DATA.get())!=null)stat=state.stack().get(ModDataComponents.ARMOR_DATA.get()).tuning().tunedStat();rebuildWidgets();}
 private void apply(){if(state==null||pending)return;pending=true;NetworkHandler.sendToServer(new ArmorWorkshopRequest(slot,ArmorWorkshop.identity(state.stack()),state.stack().getOrDefault(ModDataComponents.WORKSHOP_REVISION.get(),0),op,stat,donor));rebuildWidgets();}
 @Override public void removed(){preview.close();super.removed();}
    @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public boolean isPauseScreen(){return false;}
 @Override public void renderBackground(GuiGraphics g,int x,int y,float d){}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){NativeCharacterOptions.drawBackdrop(g,width,height);theme.push(g);
  if(state!=null){var stack=state.stack();var data=stack.get(ModDataComponents.ARMOR_DATA.get());int accent=GuardianUi.rarityColor(stack);g.fill(0,13,640,16,accent);ArmorSlot focus=slot>=0?ArmorSlot.values()[slot]:stack.getItem() instanceof D2ArmorPiece piece?piece.armorSlot():null;preview.draw(g,stack,463);NativeCharacterOptions.control(g,15,70,298,266,false,false);card.draw(g,stack,48,34,32,false,System.nanoTime()*1e-6);InspectTheme.heading(g,stack.getHoverName().getString(),89,34,2,460);InspectTheme.text(g,(focus==null?"护甲":focus.label)+"  |  Tier "+(data==null?"—":data.tier()),89,61,InspectTheme.MUTED);
        if(enchantments){
            InspectTheme.section(g,"MC \u9644\u9b54",48,113,240);
            if(enchantRows.isEmpty())InspectTheme.text(g,"\u5c1a\u672a\u9644\u9b54",48,142,InspectTheme.MUTED);
            for(int i=0;i<enchantRows.size();i++)g.drawString(font,enchantRows.get(i),48,139+i*18,InspectTheme.WHITE,false);
            InspectTheme.text(g,"\u7b2c "+(enchantPage+1)+" / "+Math.max(1,(stack.getTagEnchantments().size()+6)/7)+" \u9875",200,291,InspectTheme.MUTED);
    g.drawWordWrap(font,InspectTheme.face("附魔保留 MC 数据与原有效果；此页查看已附魔内容。",false),48,315,240,InspectTheme.MUTED);
    theme.pop(g);super.render(g,mx,my,dt);return;
   }
   InspectTheme.section(g,"护甲模组",48,113,240);if(data!=null){for(int i=0;i<5;i++){g.renderOutline(48+i*48,128,46,4,0xffb3b4ba);if(i<data.masterworkLevel())g.fill(49+i*48,129,93+i*48,131,InspectTheme.GOLD);}InspectTheme.text(g,"大师杰作 "+data.masterworkLevel()+" / 5",202,114,InspectTheme.MUTED);InspectTheme.section(g,GuardianUi.setText(data),48,222,240);String set=data.exotic()?"异域特性："+data.exoticPerk():data.setId().equals("techsec")?"2 件：Wrecker   ·   4 件：Concussive Rounds":"职业护甲 · 属性模组与调谐影响配装六维";g.drawWordWrap(font,InspectTheme.face(set,false),48,241,240,InspectTheme.MUTED);g.fill(396,252,625,334,0xb0151c24);GuardianUi.stats(g,data.effectiveStats(),459,258);InspectTheme.heading(g,""+stack.getOrDefault(ModDataComponents.LIGHT_LEVEL.get(),0),363,266,2.4f,83);InspectTheme.text(g,"能量",374,241,InspectTheme.MUTED);}
   var q=quote;g.drawWordWrap(font,InspectTheme.face(q==null?"":q.allowed()?"费用："+q.cost():q.notice(),false),48,267,235,InspectTheme.GOLD);InspectTheme.text(g,"持有："+state.glimmer()+" 微光  /  "+state.cores()+" 核心  /  "+state.prisms()+" 棱镜  /  "+state.alloys()+" 合金",48,91,InspectTheme.MUTED);InspectTheme.text(g,op==1&&!state.station()?"升级需靠近锻造台":"拆除免费，不返还材料",48,295,InspectTheme.MUTED);g.drawWordWrap(font,InspectTheme.face(state.notice(),false),48,315,245,0xffa9d3df);
  }else InspectTheme.text(g,"读取装备…",48,80,InspectTheme.WHITE);theme.pop(g);super.render(g,mx,my,dt);
 }
}
