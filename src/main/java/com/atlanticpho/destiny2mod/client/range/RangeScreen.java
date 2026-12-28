package com.atlanticpho.destiny2mod.client.range;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import com.atlanticpho.destiny2mod.range.RangePacket;

/** Registry-backed selection with searchable names/namespace IDs. Values are always echoed by the server. */
public final class RangeScreen extends Screen {
    private CompoundTag data;
    private final List<String> catalog=new ArrayList<>();
    private List<String> filtered=List.of();
    private EditBox search;
    private String query="";
    private int page,left,top;
    private final List<Button> rows=new ArrayList<>();
    private Button ai,attack,movement,immortal,previous,next,spawn,wave;
    public RangeScreen(CompoundTag n){super(Component.literal("VANGUARD // 靶场"));data=n;for(var t:n.getList("Catalog",Tag.TAG_STRING))catalog.add(t.getAsString());}
    public static void receive(CompoundTag n,boolean open){var mc=Minecraft.getInstance();if(open)mc.setScreen(new RangeScreen(n));else if(mc.screen instanceof RangeScreen s){s.data=n;s.refresh();}}
    @Override protected void init(){
        left=(width-470)/2;top=(height-280)/2;rows.clear();
        search=addRenderableWidget(new EditBox(font,left+16,top+50,225,20,Component.literal("搜索实体")));search.setMaxLength(128);search.setValue(query);search.setHint(Component.literal("搜索名称 / modid:entity"));search.setResponder(value->{query=value;page=0;filter();});
        for(int i=0;i<6;i++){final int row=i;rows.add(addRenderableWidget(Button.builder(Component.empty(),b->{int index=page*6+row;if(index<filtered.size())PacketDistributor.sendToServer(new RangePacket.Action(11,filtered.get(index)));}).bounds(left+16,top+77+i*22,225,20).build()));}
        previous=addRenderableWidget(Button.builder(Component.literal("上一页"),b->{page=Math.max(0,page-1);refresh();}).bounds(left+16,top+213,70,20).build());
        next=addRenderableWidget(Button.builder(Component.literal("下一页"),b->{page++;refresh();}).bounds(left+171,top+213,70,20).build());
        spawn=button("生成单体",2,260,82,90);wave=button("生成 5 个",3,356,82,98);
        ai=button("",4,260,107,194);attack=button("",5,260,129,194);movement=button("",12,260,151,194);immortal=button("",6,260,173,194);
        button("重置计数",7,260,197,90);button("清除目标",8,356,197,98);
        button("补给",9,260,224,90);button("离开靶场",10,356,224,98);
        addRenderableWidget(Button.builder(Component.literal("关闭"),b->onClose()).bounds(left+386,top+10,68,20).build());filter();
    }
    private Button button(String label,int op,int x,int y,int w){return addRenderableWidget(Button.builder(Component.literal(label),b->{PacketDistributor.sendToServer(new RangePacket.Action(op));if(op==10)onClose();}).bounds(left+x,top+y,w,20).build());}
    private static String name(String id){var key=ResourceLocation.tryParse(id);return key!=null&&BuiltInRegistries.ENTITY_TYPE.containsKey(key)?BuiltInRegistries.ENTITY_TYPE.get(key).getDescription().getString():id;}
    private void filter(){String q=query.toLowerCase(Locale.ROOT);filtered=catalog.stream().filter(id->id.toLowerCase(Locale.ROOT).contains(q)||name(id).toLowerCase(Locale.ROOT).contains(q)).toList();refresh();}
    private void refresh(){
        if(ai==null)return;page=Math.clamp(page,0,Math.max(0,(filtered.size()-1)/6));
        for(int i=0;i<rows.size();i++){int index=page*6+i;var b=rows.get(i);b.active=index<filtered.size();String label=index<filtered.size()?filtered.get(index):"";b.setMessage(Component.literal((label.equals(data.getString("Selection"))?"▶ ":"")+name(label)));b.setTooltip(label.isEmpty()?null:Tooltip.create(Component.literal(label)));}
        previous.active=page>0;next.active=(page+1)*6<filtered.size();spawn.active=wave.active=data.getInt("Count")<15&&!catalog.isEmpty();
        ai.setMessage(Component.literal("AI 行为："+(data.getBoolean("AI")?"开启":"关闭 / 固定")));attack.setMessage(Component.literal("允许攻击："+(data.getBoolean("Attack")?"开启":"关闭")));movement.setMessage(Component.literal("允许移动："+(data.getBoolean("Movement")?"开启":"关闭 / 原地")));movement.setTooltip(Tooltip.create(Component.literal("允许攻击开启、允许移动关闭：保持 AI 和攻击，仅固定位置。AI 关闭时始终固定。")));immortal.setMessage(Component.literal("受伤后恢复生命："+(data.getBoolean("Immortal")?"开启":"关闭")));
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        g.fill(0,0,width,height,0xC0080D15);g.fill(left,top,left+470,top+280,0xF014202D);g.fill(left,top,left+470,top+3,0xFF8CD6E5);g.fill(left+250,top+42,left+251,top+248,0xFF425564);
        g.drawString(font,"VANGUARD  /  武器试验场",left+16,top+15,0xFFE6EDF4,false);
        g.drawString(font,"敌对实体注册表 · "+catalog.size()+" 种",left+16,top+35,0xFF99B2C2,false);
        g.drawString(font,"场内 "+data.getInt("Count")+" / 15   ·   共享控制",left+260,top+43,0xFF99B2C2,false);
        String selected=name(data.getString("Selection"));g.drawString(font,font.plainSubstrByWidth(selected,194),left+260,top+63,0xFFF5CE83,false);
        g.drawCenteredString(font,(page+1)+" / "+Math.max(1,(filtered.size()+5)/6),left+128,top+220,0xFF99B2C2);
        g.drawString(font,String.format(Locale.ROOT,"总伤害 %.1f   DPS %.1f   最后一击 %.1f",data.getDouble("Damage"),data.getDouble("DPS"),data.getDouble("Last")),left+16,top+250,0xFF9EE9DA,false);
        g.drawString(font,"结算生命伤害含过量伤害 · 5 秒无命中计时冻结 · 无掉落/经验/进度",left+16,top+265,0xFF94A5B5,false);
        super.render(g,mx,my,dt);
    }
    @Override public void renderBackground(GuiGraphics g,int mouseX,int mouseY,float delta){}
    @Override public boolean isPauseScreen(){return false;}
}
