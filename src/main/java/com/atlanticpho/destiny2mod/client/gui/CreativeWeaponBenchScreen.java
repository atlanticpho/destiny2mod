package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchMenu;
import com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchRequest;
import com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchState;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

/** Every visible choice comes from the current server-owned gun pool. */
public final class CreativeWeaponBenchScreen extends AbstractContainerScreen<CreativeWeaponBenchMenu> {
    private static final String[] COLUMNS={"barrel","magazine","trait1","trait2","origin"};
    private final List<List<String>> selected=new ArrayList<>();
    private final String[] active={"","","","",""};
    private CompoundTag state;
    private String notice="creative_bench.destiny2mod.insert_gun";
    private int column,page,tier=1,queryTicks;
    private boolean dirty,waiting,started;
    public CreativeWeaponBenchScreen(CreativeWeaponBenchMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);imageWidth=320;imageHeight=236;
        for(int i=0;i<5;i++)selected.add(new ArrayList<>());
    }
    private static Component text(String key){return Component.translatable("creative_bench.destiny2mod."+key);}
    public static void receive(CreativeWeaponBenchState packet){
        if(Minecraft.getInstance().screen instanceof CreativeWeaponBenchScreen screen&&screen.menu.containerId==packet.menuId()){
            var next=packet.data();
            boolean changed=screen.state==null||!next.getString("weapon").equals(screen.state.getString("weapon"))
                ||!next.getString("token").equals(screen.state.getString("token"))||next.getInt("revision")!=screen.state.getInt("revision");
            boolean refresh=screen.waiting||!next.equals(screen.state);
            if(refresh)screen.state=next;
            screen.waiting=false;
            if(changed){screen.tier=next.getInt("tier");screen.column=screen.page=0;screen.dirty=false;
                for(int i=0;i<5;i++){screen.selected.get(i).clear();screen.selected.get(i).addAll(strings(next,"column"+i));screen.active[i]=next.getString("active"+i);}}
            if(!next.getString("notice").isEmpty())screen.notice=next.getString("notice");
            else if(changed)screen.notice=next.getBoolean("ready")?"creative_bench.destiny2mod.original_pool":"creative_bench.destiny2mod.insert_gun";
            if(refresh)screen.rebuildWidgets();
        }
    }
    @Override protected void init(){
        super.init();
        if(!started){started=true;query();}
        boolean ready=state!=null&&state.getBoolean("ready");
        for(int value=1;value<=5;value++){int choice=value;
            var button=button(Component.literal("T"+value),62+(value-1)*49,29,44,18,()->{
                tier=choice;dirty=true;
                for(int i=0;i<5;i++){var values=selected.get(i);while(values.size()>limit(i))values.removeLast();if(!values.contains(active[i]))active[i]=values.isEmpty()?"":values.getFirst();}
                rebuildWidgets();
            });button.active=ready&&!waiting&&tier!=value;
        }
        for(int i=0;i<5;i++){int target=i;var button=button(text(COLUMNS[i]),8+i*61,52,59,18,()->{column=target;page=0;rebuildWidgets();});button.active=ready&&column!=i;}
        var choices=ready?state.getList("choices"+column,Tag.TAG_STRING):new ListTag();
        page=Math.clamp(page,0,Math.max(0,(choices.size()-1)/4));
        for(int row=0;row<4&&page*4+row<choices.size();row++){
            String id=choices.getString(page*4+row);int y=75+row*16;boolean candidate=selected.get(column).contains(id);
            var choose=button(text(candidate?"candidate_on":"candidate_off"),204,y,50,14,()->toggle(id));
            choose.active=!waiting;
            var activate=button(text(id.equals(active[column])?"active_on":"activate"),258,y,50,14,()->{active[column]=id;dirty=true;rebuildWidgets();});
            activate.active=!waiting&&candidate&&!id.equals(active[column]);
        }
        var previous=button(Component.literal("<"),8,138,24,15,()->{page--;rebuildWidgets();});previous.active=ready&&page>0;
        var next=button(Component.literal(">"),36,138,24,15,()->{page++;rebuildWidgets();});next.active=ready&&(page+1)*4<choices.size();
        var apply=button(text(waiting?"waiting":"apply"),184,138,124,15,this::apply);apply.active=ready&&!waiting&&dirty;
    }
    private Button button(Component label,int x,int y,int width,int height,Runnable action){return addRenderableWidget(Button.builder(label,b->action.run()).bounds(leftPos+x,topPos+y,width,height).build());}
    private int limit(int col){if(state==null||tier<1||tier>5)return 0;var values=state.getIntArray("limits"+col);return values.length==5?values[tier-1]:0;}
    private void toggle(String id){
        var values=selected.get(column);
        if(column<2||limit(column)==1){if(values.size()==1&&values.contains(id))return;values.clear();values.add(id);active[column]=id;}
        else if(values.contains(id)){if(values.size()==1)return;else{values.remove(id);if(id.equals(active[column]))active[column]=values.getFirst();}}
        else if(values.size()<limit(column)){values.add(id);if(active[column].isEmpty())active[column]=id;}
        else {notice="creative_bench.destiny2mod.invalid_candidates";return;}
        dirty=true;rebuildWidgets();
    }
    private void query(){var request=new CompoundTag();request.putInt("menu",menu.containerId);request.putInt("operation",0);PacketDistributor.sendToServer(new CreativeWeaponBenchRequest(request));}
    private void apply(){
        if(state==null||!state.getBoolean("ready")||waiting)return;
        var request=new CompoundTag();request.putInt("menu",menu.containerId);request.putInt("operation",1);
        request.putString("token",state.getString("token"));request.putString("weapon",state.getString("weapon"));
        request.putInt("revision",state.getInt("revision"));request.putInt("tier",tier);
        for(int i=0;i<5;i++){var values=new ListTag();for(var id:selected.get(i))values.add(StringTag.valueOf(id));request.put("column"+i,values);request.putString("active"+i,active[i]);}
        waiting=true;PacketDistributor.sendToServer(new CreativeWeaponBenchRequest(request));rebuildWidgets();
    }
    @Override protected void containerTick(){super.containerTick();if(++queryTicks%40==0&&!waiting)query();}
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        int x=leftPos,y=topPos;g.fill(x,y,x+imageWidth,y+imageHeight,0xff111c26);g.fill(x+1,y+1,x+imageWidth-1,y+imageHeight-1,0xff203342);
        g.fill(x+8,y+72,x+312,y+138,0xff101c28);
        for(int row=0;row<4;row++)g.fill(x+9,y+73+row*16,x+311,y+88+row*16,row%2==0?0xff172937:0xff1c303f);
        for(var slot:menu.slots){g.fill(x+slot.x-1,y+slot.y-1,x+slot.x+17,y+slot.y+17,0xff91c8c6);g.fill(x+slot.x,y+slot.y,x+slot.x+16,y+slot.y+16,0xff101b25);}
    }
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
        g.drawString(font,title,8,7,0xffd1f0e8,false);
        g.drawString(font,font.plainSubstrByWidth(Component.translatable(notice).getString(),150),160,7,0xffa6d6ce,false);
        if(state!=null&&state.getBoolean("ready")){
            g.drawString(font,font.plainSubstrByWidth(state.getString("name"),270),38,19,0xfff0eeee,false);
            var choices=state.getList("choices"+column,Tag.TAG_STRING);
            for(int row=0;row<4&&page*4+row<choices.size();row++){
                String id=choices.getString(page*4+row),name=state.getCompound("names").getString(id);if(name.isEmpty())name=id;
                g.drawString(font,font.plainSubstrByWidth(name,186),12,78+row*16,id.equals(active[column])?0xffffdd86:0xffd4e0e8,false);
            }
            g.drawString(font,Component.literal((page+1)+" / "+Math.max(1,(choices.size()+3)/4)),66,141,0xffbed0dc,false);
            g.drawString(font,Component.translatable("creative_bench.destiny2mod.candidate_count",selected.get(column).size(),limit(column)),111,141,0xffbed0dc,false);
        }
        g.drawString(font,font.plainSubstrByWidth(playerInventoryTitle.getString(),66),8,160,0xffbed0dc,false);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        super.render(g,mouseX,mouseY,partial);renderTooltip(g,mouseX,mouseY);
        if(isHovering(160,5,150,12,mouseX,mouseY))g.renderTooltip(font,font.split(Component.translatable(notice),240),mouseX,mouseY);
        if(state==null||!state.getBoolean("ready"))return;
        var choices=state.getList("choices"+column,Tag.TAG_STRING);
        for(int row=0;row<4&&page*4+row<choices.size();row++)if(isHovering(10,75+row*16,190,14,mouseX,mouseY)){
            String id=choices.getString(page*4+row),name=state.getCompound("names").getString(id),description=state.getCompound("descriptions").getString(id);
            g.renderTooltip(font,font.split(Component.literal(name+"\n"+id+"\n"+description),240),mouseX,mouseY);
        }
    }
    private static List<String> strings(CompoundTag tag,String key){var values=tag.getList(key,Tag.TAG_STRING);var result=new ArrayList<String>();for(int i=0;i<values.size();i++)result.add(values.getString(i));return result;}
}
