package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.List;

/** Geometry in 1080p UI units. Both hit testing and rendering consume the same grid.
 */
final class EquipmentModOverview {
    static final int LEFT=132, TOP=248, FIRST=364, PITCH=105, SIZE=96, GRID=339, CHOICES=TOP+PITCH;
    private NativeItemTooltip.Prepared bound;
    private NativeSubclassTransitions.Instance expand,outline;
    private int sx,sy,opacity,edgeSize,edgeOpacity,owner=-1,index=-1;
    private float scaleX,scaleY,alpha;
    private NativeSubclassTransitions.Instance rows;
    private int rowOpacity,iconOpacity,armWidth,linkWidth,focusWidth,focusOpacity;

    // Instances belong to this screen. Rebinding a different grid starts its
    // own sequence. The pointer uses the inverse of the displayed transform.
    void update(int selected,int socket,double clock){
        var prepared=GuiRenderResources.itemTooltips();
        if(bound!=prepared){
            var row=prepared.motions().get("rail");
            rows=row.instance();
            rowOpacity=row.index(108,NativeSubclassTransitions.ALPHA);
            iconOpacity=row.index(119,NativeSubclassTransitions.ALPHA);
            armWidth=row.index(122,NativeSubclassTransitions.WIDTH);
            linkWidth=row.index(130,NativeSubclassTransitions.WIDTH);
            focusWidth=row.index(134,NativeSubclassTransitions.WIDTH);
            focusOpacity=row.index(134,NativeSubclassTransitions.ALPHA);
        }
        rows.update(true,clock);
        updateGrid(selected,socket,clock);
    }

    void updateGrid(int selected,int socket,double clock){
        var prepared=GuiRenderResources.itemTooltips();
        if(bound!=prepared||selected!=owner||socket!=index){
            bound=prepared;owner=selected;index=socket;skip=0;
            var grid=prepared.motions().get("grid");
            var focus=prepared.motions().get("select");
            expand=grid.instance();outline=focus.instance();
            sx=grid.index(326,NativeSubclassTransitions.SCALE_X);
            sy=grid.index(326,NativeSubclassTransitions.SCALE_Y);
            opacity=grid.index(326,NativeSubclassTransitions.ALPHA);
            edgeSize=focus.index(325,NativeSubclassTransitions.WIDTH);
            edgeOpacity=focus.index(325,NativeSubclassTransitions.ALPHA);
        }
        expand.update(selected>=0,clock);
        outline.update(selected>=0,clock);
        scaleX=expand.value(sx);scaleY=expand.value(sy);alpha=expand.value(opacity);
    }

    private static boolean inside(int x,int y,int left,int top,int size){
        return x>=left&&x<left+size&&y>=top&&y<top+size;
    }
    static int tab(int x,int y){
        if(y<68||y>=124)return -1;
        return x>=1612&&x<1676?0:x>=1676&&x<1740?1:-1;
    }
    static int row(int x,int y,int count,boolean overview){
        if(y<FIRST)return -1;
        int i=(y-FIRST)/PITCH,top=FIRST+i*PITCH;
        return i<count&&(inside(x,y,LEFT,top,SIZE)||overview&&overviewCell(x,y,top)>=0)?i:-1;
    }
    static int overviewCell(int x,int y,int top){
        var layout=GuiRenderResources.inspection();
        int size=layout.overviewSize(),pitch=layout.overviewPitch();
        if(x<GRID)return -1;
        int i=(x-GRID)/pitch;
        return i<ArmorMod.COUNT&&inside(x,y,GRID+i*pitch,top+(SIZE-size)/2,size)?i:-1;
    }
    private static void overviewRow(GuiGraphics g,D2ArmorData data,int top,float alpha){
        var layout=GuiRenderResources.inspection();
        int size=layout.overviewSize(),y=top+(SIZE-size)/2;
        var edge=GuiRenderResources.gearSprite("layer/overview_slot");
        for(int i=0;i<ArmorMod.COUNT;i++){
            int x=GRID+i*layout.overviewPitch();
            var mod=ArmorMod.installed(data,i);
            if(mod!=null){
                var texture=layout.compactIcons().get(Long.toString(mod.hash));
                if(texture!=null)image(g,GuiRenderResources.gearSprite(texture),x,y,size,alpha);
            }
            image(g,edge,x,y,size,alpha*layout.overviewAlpha());
        }
    }
    // E327:142-151 belongs to the equipment cell, not the expanded plug grid.
    private static void budget(GuiGraphics g,D2ArmorData data,int top,float alpha){
        if(alpha<=0)return;
        var r=GuiRenderResources.inspection().rail();
        int right=LEFT+SIZE-r.budgetRight(),bottom=top+SIZE-r.budgetBottom();
        sprite(g,GuiRenderResources.gearSprite("layer/rail_budget"),right-r.budgetWidth(),bottom-r.budgetHeight(),
                r.budgetWidth(),r.budgetHeight(),0,0,0,alpha*r.budgetAlpha());
        var font=Minecraft.getInstance().font;
        var style=GuiRenderResources.characterOptions().information().statText();
        var label=style.text(data.energyUsed()+"/"+data.energyCapacity());
        g.drawString(font,label,right-r.textRight()-font.width(label),bottom-7,(Math.max(4,Math.round(alpha*255))<<24)|0xffffff,false);
    }
    static void backdrop(GuiGraphics g){
        for(var layer:GuiRenderResources.inspection().overviewBackdrop())
            image(g,GuiRenderResources.gearSprite(layer.sprite()),layer.x(),layer.y(),layer.size(),layer.alpha());
    }
    static boolean home(int x,int y){return inside(x,y,LEFT,TOP,SIZE);}
    static int cell(int x,int y,int left,int top,int count){
        if(x<left)return -1;
        int col=(x-left)/PITCH;
        return col<count&&inside(x,y,left+col*PITCH,top,SIZE)?col:-1;
    }
    static void image(GuiGraphics g,ResourceLocation sprite,int x,int y,int size,float alpha){
        sprite(g,sprite,x,y,size,size,1,1,1,alpha);
    }
    static void sprite(GuiGraphics g,ResourceLocation sprite,int x,int y,int width,int height,float r,float green,float b,float alpha){
        if(sprite==null||alpha<=0||width<=0||height<=0)return;
        g.flush();
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(r,green,b,alpha);
        g.blitSprite(sprite,x,y,width,height);g.flush();
        RenderSystem.setShaderColor(1,1,1,1);RenderSystem.disableBlend();
    }
    static void caption(GuiGraphics g,String value,int x,int y,float scale){
        var style=GuiRenderResources.characterOptions().information().statText();
        g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(scale,scale,1);
        g.drawString(Minecraft.getInstance().font,Component.literal(value).withStyle(style.style()),0,Math.round(style.size()-7),0xffffffff,false);
        g.pose().popPose();
    }
    // F693 imports F68E:50. The full InventoryItem icon is the image for
    // this socket, including the empty plug. A stat glyph cannot replace it.
    // Draw the actual localized plug name where the supplied atlas has no glyph.
    static ResourceLocation plug(long hash){
        var layout=GuiRenderResources.inspection();
        var key=Long.toString(hash);String id=layout.armorIcons().get(key);
        var source=layout.plugs().get(key);
        if(id==null&&source!=null)id=source.sprite();
        return id==null?null:GuiRenderResources.gearSprite("layer/"+id);
    }
    // Keep drawing, hover, tooltip and transaction indices on exactly the same source entries.
    private EquipmentInspection.Layout version;
    private final java.util.EnumMap<ArmorSlot,List<List<ArmorMod>>> visible=new java.util.EnumMap<>(ArmorSlot.class);
    List<ArmorMod> choices(ArmorSlot part,int socket){
        var current=GuiRenderResources.inspection();
        if(current!=version){version=current;visible.clear();}
        return visible.computeIfAbsent(part,key->java.util.stream.IntStream.range(0,ArmorMod.COUNT)
                .mapToObj(s->ArmorMod.choices(key,s).stream().filter(m->plug(m.hash)!=null).toList())
                .toList()).get(socket);
    }
    private static void cost(GuiGraphics g,ArmorMod mod,int x,int y,float opacity){
        energyCost(g,mod.cost,x,y,opacity);
    }
    static void energyCost(GuiGraphics g,int energy,int x,int y,float opacity){
        var grid=GuiRenderResources.inspection().grid();
        var st=GuiRenderResources.characterOptions().information().statText();
        var value=st.text(Integer.toString(energy));
        var font=Minecraft.getInstance().font;
        g.drawString(font,value,x+grid.costRight()-font.width(value),y+grid.costTop()+Math.round(st.size()-7),(Math.max(4,Math.round(255*opacity))<<24)|0xffffff,false);
    }
    void selected(GuiGraphics g,int x,int y){
        var grid=GuiRenderResources.inspection().grid();
        float a=outline.value(edgeOpacity);
        if(a<=0)return;
        int size=Math.round(outline.value(edgeSize)*1080),inset=(size-SIZE)/2;
        outline(g,x-inset,y-inset,size,grid.stroke(),a);
    }
    private static void outline(GuiGraphics g,int x,int y,int size,int t,float a){
        var edge=GuiRenderResources.gearSprite("layer/energy");
        if(edge==null)return;
        g.flush();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor(1,1,1,a);
        g.blitSprite(edge,x,y,size,t);g.blitSprite(edge,x,y+size-t,size,t);
        g.blitSprite(edge,x,y+t,t,size-2*t);g.blitSprite(edge,x+size-t,y+t,t,size-2*t);
        g.flush();RenderSystem.setShaderColor(1,1,1,1);RenderSystem.disableBlend();
    }
    static void socketRow(GuiGraphics g,EquipmentInspection.ArmorProfile profile,D2ArmorData data,int left,int y,int pitch,int size){
        for(int i=0;i<profile.count(data);i++){
            int x=left+i*pitch,index=profile.index(data,i);
            image(g,plug(profile.image(data,i)),x,y,size,1);
            if(index<0||index>=ArmorMod.COUNT)continue;
            var mod=ArmorMod.installed(data,index);
            if(mod!=null){
                cost(g,mod,x,y,1);
            }
        }
        if(profile.modern()&&data.masterworkLevel()>0){
            var rank=GuiRenderResources.inspection().rankIcons().get(data.masterworkLevel());
            image(g,GuiRenderResources.gearSprite("layer/"+rank),left,y,size,1);
        }
    }
    long hoveredPlug(ItemStack item,int x,int y,int socket,boolean overview,int top){
        var profile=EquipmentInspection.profile(item);
        var data=item.get(ModDataComponents.ARMOR_DATA.get());
        if(profile==null||!profile.modern()||data==null||!(item.getItem() instanceof D2ArmorPiece piece))return 0;
        if(overview){
            int hit=overviewCell(x,y,top);
            if(hit<0)return 0;
            return profile.image(data,profile.offset(data)+hit);
        }
        int col=cell(x,y,GRID,TOP,profile.count(data));
        if(col>=0)return profile.image(data,col);
        var options=choices(piece.armorSlot(),socket);
        int choice=choice(x,y,options.size()+1);
        if(choice<0)return 0;
        return choice==0?profile.sockets().get(socket):options.get(choice-1).hash;
    }
    int choicesRight(){
        return GRID+Math.round(((columns()-1)*PITCH+SIZE)*scaleX);
    }
    int displayedChoice(int selected,int socket,int x,int y,int count){
        if(owner!=selected||index!=socket||bound!=GuiRenderResources.itemTooltips())return -1;
        return choice(x,y,count);
    }
    private int skip;
    boolean scroll(int count,double amount){
        int limit=Math.max(0,(count+columns()-1)/columns()-GuiRenderResources.inspection().grid().rows());
        int next=Math.clamp(skip/columns()-(int)Math.signum(amount),0,limit)*columns();
        if(next==skip)return false;
        skip=next;return true;
    }
    int skip(){return skip;}
    int choice(int x,int y,int count){
        int local=gridChoice(x,y,count-skip,GRID,CHOICES,columns(),GuiRenderResources.inspection().grid().rows(),PITCH);
        return local<0?-1:skip+local;
    }
    int gridChoice(int x,int y,int count,int left,int top,int cols,int rows,int pitch){
        if(scaleX<=0||scaleY<=0||alpha<=0||x<left||y<top)return -1;
        int u=(int)((x-left)/scaleX),v=(int)((y-top)/scaleY);
        int col=u/pitch,row=v/pitch;
        if(col>=cols||row>=rows||u%pitch>=SIZE||v%pitch>=SIZE)return -1;
        int hit=row*cols+col;
        return hit<count?hit:-1;
    }
    boolean beginGrid(GuiGraphics g,int left,int top,int cols,int rows,int pitch){
        if(alpha<=0||scaleX<=0||scaleY<=0)return false;
        g.pose().pushPose();g.pose().translate(left,top,0);
        g.pose().scale(scaleX,scaleY,1);g.pose().translate(-left,-top,0);
        var tile=GuiRenderResources.gearSprite("layer/choice_grid");
        var grid=GuiRenderResources.inspection().grid();
            float opacity=grid.alpha()*alpha;
            if(tile!=null&&opacity>0&&grid.tile()>0){
                g.flush();
                RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
                RenderSystem.setShaderColor(1,1,1,opacity);
                try{
                    for(int row=0;row<rows;row++)for(int col=0;col<cols;col++)
                        g.blitSprite(tile,left+col*pitch,top+row*pitch,grid.tile(),grid.tile());
                    g.flush();
                }finally{RenderSystem.setShaderColor(1,1,1,1);RenderSystem.disableBlend();}
            }
        return true;
    }
    float opacity(){return alpha;}
    // 80C0E327. The home cell is index zero. The other rows bind by slot
    // index even when the corresponding equipment stack is empty.
    private void rail(GuiGraphics g,boolean armor,int selected,List<ItemStack> slots){
        int count=slots.size();
        var r=GuiRenderResources.inspection().rail();
        var white=GuiRenderResources.gearSprite("layer/energy");
        int arm=Math.round(rows.value(armWidth)*1080),link=Math.round(rows.value(linkWidth)*1080);
        float opacity=rows.value(rowOpacity),line=opacity*r.alpha();
        boolean overview=selected<0;
        if(overview&&count>0){
            int span=r.lead()+r.pitch()*(count-1)+r.stroke();
            sprite(g,white,LEFT+r.spine(),TOP+r.armY(),r.stroke(),span,1,1,1,line);
        }
        for(int i=-1;i<count;i++){
            int top=i<0?TOP:FIRST+i*r.pitch();
            int y=top+r.armY();
            if(overview||selected==i)
                sprite(g,white,LEFT+r.left()+r.armX(),y,arm,r.stroke(),1,1,1,line);
            if(i<0)continue;
            if(armor&&(overview||selected==i))
                image(g,GuiRenderResources.gearSprite(r.icons().get(i)),LEFT+r.left()+SIZE-r.iconRight()-r.side(),
                        top+(SIZE-r.side())/2,r.side(),rows.value(iconOpacity)*opacity);
            if(overview&&!slots.get(i).isEmpty())sprite(g,white,LEFT+r.joint(),y,link,r.stroke(),1,1,1,line);
        }
    }
    private static int columns(){
        return GuiRenderResources.inspection().grid().columns();
    }
    boolean standalone;
    void draw(GuiGraphics g,List<ItemStack> slots,boolean armor,int selected,String section,int x,int y,
                     int socket){
        var gear=GuiRenderResources.gearSprite("layer/customize");
        image(g,gear,132,68,54,1);caption(g,NativeCharacterOptions.label("mods"),210,70,1.55f);
        if(!standalone){caption(g,"A",1570,81,1);caption(g,"护甲",1620,81,1);caption(g,"武器",1684,81,1);caption(g,"D",1760,81,1);}
        caption(g,"自定义 // "+section,LEFT,194,1);
        rail(g,armor,selected,slots);
        var rail=GuiRenderResources.inspection().rail();
        int gap=(SIZE-rail.home())/2;
        image(g,gear,LEFT+gap,TOP+gap,rail.home(),rows.value(rowOpacity));
        int highlight=selected<0?TOP:FIRST+selected*PITCH;
        int span=Math.round(rows.value(focusWidth)*1080),inset=(SIZE-span)/2;
        float border=rows.value(focusOpacity)*rows.value(rowOpacity);
        if(selected<0)sprite(g,GuiRenderResources.gearSprite("layer/energy"),LEFT,TOP,SIZE,SIZE,1,1,1,border*rail.focusFill());
        if(span>2*rail.stroke()&&border>0)
            outline(g,LEFT+inset,highlight+inset,span,rail.stroke(),border);
        for(int i=0;i<slots.size();i++){
            int top=FIRST+PITCH*i;var stack=slots.get(i);
            if(stack.isEmpty())continue;
            image(g,InspectTheme.gearIcon(stack),LEFT,top,SIZE,rows.value(rowOpacity));
            if(!armor||!(stack.getItem() instanceof D2ArmorPiece))continue;
            var data=stack.get(ModDataComponents.ARMOR_DATA.get());
            var profile=EquipmentInspection.profile(stack);
            if(data==null||profile==null||!profile.modern())continue;
            float fade=rows.value(rowOpacity);
            budget(g,data,top,fade);
            if(selected<0)overviewRow(g,data,top,fade);
        }
        if(!armor||selected<0)return;
        var item=slots.get(selected);
        if(!(item.getItem() instanceof D2ArmorPiece piece))return;
        var owner=piece.armorSlot();
        var data=item.get(ModDataComponents.ARMOR_DATA.get());
        if(data==null)return;
        var profile=EquipmentInspection.profile(item);
        if(profile==null||profile.sockets().isEmpty())return;
        socketRow(g,profile,data,GRID,TOP,PITCH,SIZE);
        if(!profile.modern())return;
        caption(g,data.energyUsed()+" / "+data.energyCapacity(),GRID+profile.count(data)*PITCH,TOP,1);
        var options=choices(owner,socket);
        int columns=columns();
        selected(g,GRID+(profile.offset(data)+socket)*PITCH,TOP);
        int rows=GuiRenderResources.inspection().grid().rows();
        if(!beginGrid(g,GRID,CHOICES,columns,rows,PITCH))return;
        if(skip==0)image(g,plug(profile.sockets().get(socket)),GRID,CHOICES,SIZE,alpha);
        for(int i=skip==0?1:0;i+skip<=options.size()&&i<columns*rows;i++){
            var mod=options.get(i+skip-1);
            int left=GRID+i%columns*PITCH,top=CHOICES+i/columns*PITCH;
            var glyph=plug(mod.hash);
            image(g,glyph,left,top,SIZE,alpha);
            cost(g,mod,left,top,alpha);
        }
        g.pose().popPose();
    }
    static void power(GuiGraphics g,int level){
        var font=Minecraft.getInstance().font;
        var info=GuiRenderResources.characterOptions().information();
        var power=info.powerText().text(Integer.toString(level));
        caption(g,"能量",1108,763,1);
        g.drawString(font,power,1154-font.width(power),792+Math.round(info.powerText().size()-7),0xffe7d566,false);
        NativeSkillTooltip.pageImage(g,"tooltip_solid",1190,770,2,184,0xffffff,.5f);
    }
    static void totals(GuiGraphics g,List<Integer> totals,int x,int y){
        var layout=GuiRenderResources.inspection();var bar=layout.bar();
        var font=Minecraft.getInstance().font;
        var style=GuiRenderResources.characterOptions().information().statText();
        int baseline=Math.round(style.size()-7);
        for(var stat:ArmorStat.DISPLAY_ORDER){
            int value=totals.get(stat.ordinal());
            var label=Component.literal(stat.label()).withStyle(style.style());
            g.drawString(font,label,x+layout.label()-font.width(label),y+baseline,0xffeeeeee,false);
            int left=x+bar[0],top=y+bar[1];
            NativeSkillTooltip.pageImage(g,"tooltip_solid",left,top,bar[2],bar[3],0xffffff,.2f);
            int width=Math.round(bar[2]*Math.clamp(value/200f,0,1));
            if(width>0)NativeSkillTooltip.pageImage(g,"tooltip_solid",left,top,width,bar[3],0xffffff,.9f);
            NativeSkillTooltip.pageImage(g,"tooltip_solid",left+bar[2]/2,top,2,bar[3],0xffffff,.55f);
            caption(g,Integer.toString(value),x+layout.number(),y,1);y+=layout.row();
        }
    }
}
