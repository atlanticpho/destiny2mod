package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponElement;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.atlanticpho.destiny2mod.workshop.WeaponMods;
import com.mojang.blaze3d.systems.RenderSystem;

/**
 * Stack data and decoded controls for the independent details_screen.
 * The MC model uses its FIXED basis and the visible part of camera node 26.
 */
final class EquipmentInspection {
    record Optics(float[] actor,float filmWidth,float focalLength,float near,float far) {
        Optics {
            if(actor.length!=16||!(filmWidth>0&&focalLength>0&&near>0&&far>near))
                throw new IllegalArgumentException("Invalid inspection optics");
        }
        NativeSubclassScene.Camera camera(){
            return new NativeSubclassScene.Camera(new org.joml.Matrix4f().set(actor),filmWidth,focalLength,near,far,0,0);
        }
    }
    record Plug(String kind,String stat,String name,String english,String description,String sprite){}
    record ArmorProfile(List<Long> sockets,List<Long> traits){
        ArmorProfile{
            sockets=List.copyOf(sockets);traits=List.copyOf(traits);
            if(!sockets.isEmpty()&&sockets.size()!=1&&sockets.size()!=ArmorMod.COUNT+2)
                throw new IllegalArgumentException("Unsupported armor socket layout "+sockets);
        }
        boolean modern(){return sockets.size()==ArmorMod.COUNT+2;}
        int offset(D2ArmorData data){return data.tier()==5?2:1;}
        int count(D2ArmorData data){return modern()?offset(data)+ArmorMod.COUNT:sockets.size();}
        int index(D2ArmorData data,int col){
            if(col<0||col>=count(data)||!modern())return -1;
            if(col==0)return ArmorMod.COUNT;
            if(col<offset(data))return ArmorMod.COUNT+1;
            return col-offset(data);
        }
        long image(D2ArmorData data,int col){
            if(!modern())return sockets.get(col);
            int index=index(data,col);
            if(index==ArmorMod.COUNT)return sockets.get(index);
            if(index==ArmorMod.COUNT+1){
                var t=data.tuning();
                if(t.mode().equals("none"))return sockets.get(index);
                String key=t.mode().equals("balance")?"balance":ArmorStat.values()[t.donor()].name()+">"+ArmorStat.values()[t.tunedStat()].name();
                return GuiRenderResources.inspection().tuningIcons.get(key);
            }
            var mod=ArmorMod.installed(data,index);
            return mod==null?sockets.get(index):mod.hash;
        }
    }
    static ArmorProfile profile(ItemStack item){
        var profiles=GuiRenderResources.inspection().armorProfiles;
        var exact=profiles.get(InspectTheme.gearKey(item));
        var data=item.get(ModDataComponents.ARMOR_DATA.get());
        if(data==null||!data.hasPartSockets()||!(item.getItem() instanceof D2ArmorPiece piece)||exact!=null&&exact.modern())return exact;
        var layout=profiles.get("armor/techsec/"+data.guardianClass().getSerializedName()+"/"+piece.armorSlot().suffix);
        if(layout==null||exact==null)return layout;
        return new ArmorProfile(layout.sockets(),exact.traits());
    }
    record PlugCost(String en,String zh,int iconSize,String texture,String stat,String sprite,float alpha,int amountX,int amountY,int labelGap,int height,int textColor,
                    int perkX,int perkY,int perkSize,int textX,int textY,int textWidth,int rowHeight,
                    float rowAlpha,float rankAlpha,float actionAlpha){}
    record PerkStyle(float[] color,float rim,int overlay){}
    record Rail(List<String> icons,int left,int side,int iconRight,int armX,int armY,int joint,int spine,
                int stroke,float alpha,int lead,int pitch,int home,int budgetWidth,int budgetHeight,
                int budgetRight,int budgetBottom,int textRight,float budgetAlpha,float focusFill){
        Rail { icons=List.copyOf(icons); }
    }
    record TierStyle(String four,String five,String pip,String highPip,float[] normal,float[] legend,float[] gold,
                     int size,int inset,int step,int right,int top){}
    record OverviewLayer(String sprite,int x,int y,int size,float alpha){}
    record Grid(int rows,int columns,int tile,float alpha,int focusSize,int stroke,int costRight,int costTop){}
    record CardCell(int step,int height,int diameter,int glyph,int ammoOffset,float[] color,float fillAlpha,float rimAlpha,float offAlpha){}
    record Budget(int width,int height,int gap,int stroke,int slotsY,float[] color,int[] counts){}
    record Layout(Optics optics,Optics overviewOptics,NativeTooltipPlacement.Rules overviewPopup,NativeTooltipPlacement.Rules characterPopup,NativeTooltipPlacement.Rules detailPopup,
                  int[] content,int[] camera,float resolution_scale,int[] title,int[] subtitle,
                  int icon,int header,int flavor,int left,int group,int socket,int glyph,int choiceWidth,
                  int[] backdrop,int fade,float shade,String edge,int[] sectionTitle,int[] sectionRule,float sectionAlpha,float ruleAlpha,
                  int inset,int row,int[] stats,int[] bar,int number,int label,int power,int powerHeight,
                  PerkStyle perkStyle,Grid grid,List<OverviewLayer> overviewBackdrop,Rail rail,TierStyle tierStyle,PlugCost plugCost,CardCell cardCell,Budget budget,int columnPitch,int ring,int focus,int fillSize,int overviewSize,float overviewAlpha,int overviewPitch,int overviewWidth,int labelIcon,int ammoWidth,int ammoHeight,Map<String,String> armorIcons,Map<String,String> compactIcons,Map<Integer,String> rankIcons,Map<String,ArmorProfile> armorProfiles,Map<String,Long> tuningIcons,Appearance appearance,Archetypes archetypes,Map<Long,NativeItemTooltip.Words> weaponTypes,Map<String,Plug> plugs,Map<String,List<String>> visible){
        Layout {
            if(grid.rows<=0||grid.columns<=0||grid.tile!=columnPitch||budget==null||budget.color.length!=4||budget.height<=2*budget.stroke||
                    budget.width<=budget.gap||armorIcons==null||overviewSize<=0||overviewPitch<overviewSize)
                throw new IllegalArgumentException("Invalid armor control dimensions");
            if(overviewOptics==null||overviewPopup==null||characterPopup==null||detailPopup==null)throw new IllegalArgumentException("Missing equipment popup owner");
            overviewBackdrop=List.copyOf(overviewBackdrop);
            weaponTypes=Map.copyOf(weaponTypes);
            if(rail.icons.size()!=ArmorSlot.values().length||tierStyle.step<=0||tierStyle.size<=0)
                throw new IllegalArgumentException("Invalid inspection row controls");
            armorIcons=Map.copyOf(armorIcons);
            compactIcons.replaceAll((key,texture)->"layer/"+texture);
            compactIcons=Map.copyOf(compactIcons);rankIcons=Map.copyOf(rankIcons);
            armorProfiles=Map.copyOf(armorProfiles);tuningIcons=Map.copyOf(tuningIcons);
            for(int[] rect:new int[][]{content,camera,title,subtitle,stats,bar,backdrop,sectionTitle,sectionRule})
                if(rect==null||rect.length!=4||rect[2]<=0||rect[3]<=0)
                    throw new IllegalArgumentException("Invalid details_screen rectangle");
            for(var ids:visible.values())for(String key:ids)
                if(!plugs.containsKey(key))throw new IllegalArgumentException("Unknown inventory plug "+key);
            if(columnPitch<socket||ring<glyph||focus<ring||focus>socket||optics==null||choiceWidth<socket||fade<=0||fade>backdrop[2]||row<=0||socket<=0||glyph<=0||glyph>socket||resolution_scale<=0||content[2]<=left)
                throw new IllegalArgumentException("Invalid details_screen dimensions");
        }
        // 80C0E4B1: node 26 is behind the controls.
        // The scene and the text panel are siblings. Clip the overscan to
        // the page, without moving its optical center to the visible crop.
        int appearanceCanvasWidth(){return content[0]*2+content[2];}
        int appearanceCanvasHeight(){return content[1]*2+content[3];}
        int x0(){return Math.max(0,camera[0])/3;}
        int x1(){return Math.min(1920,camera[0]+camera[2])/3;}
        int y0(){return Math.max(0,camera[1])/3;}
        int y1(){return Math.min(1080,camera[1]+camera[3])/3;}
        int orbitLeft(){return Math.max(x0(),(content[0]+left)/3);}
        float centerX(){return (camera[0]+camera[2]*.5f)/3;}
        float centerY(){return (camera[1]+camera[3]*.5f)/3;}
        float halfWidth(){return camera[2]/6f;}
        float halfHeight(){return camera[3]/6f;}
    }
    private final Layout layout=GuiRenderResources.inspection();
    enum Stat {
        IMPACT("冲击"), BLAST_RADIUS("爆炸半径"), RANGE("射程"), VELOCITY("弹速"),
        STABILITY("稳定性"), HANDLING("操作性"), RELOAD("填装速度"), AIM_ASSISTANCE("瞄准辅助"),
        ZOOM("变焦"), AIRBORNE_EFFECTIVENESS("空中效率"), RECOIL_DIRECTION("弹道方向"),
        CHARGE_TIME_MS("充能时间"), DRAW_TIME_MS("拉弓时间"), RPM("每分钟发射数"), MAGAZINE("弹匣");

        final String zh,key;
        Stat(String label){zh=label;key=name().toLowerCase(java.util.Locale.ROOT);}
        boolean popup(){return this!=AIM_ASSISTANCE&&this!=ZOOM&&this!=AIRBORNE_EFFECTIVENESS&&this!=RECOIL_DIRECTION;}
        boolean bar(){return ordinal()<=RECOIL_DIRECTION.ordinal();}
    }
    record Row(Stat stat,Component label,int value,Component text){}
    List<Row> stats(){return rows;}
    Integer statValue(Stat stat){
        for(var row:rows)if(row.stat==stat)return row.value;
        return null;
    }
    record Socket(GuiRenderResources.PerkImage image,Component name,List<FormattedCharSequence> description,
                  NativeItemTooltip.Words type){
        Socket(GuiRenderResources.PerkImage image,Component name,List<FormattedCharSequence> description){
            this(image,name,description,null);
        }
        void icon(GuiGraphics g,int x,int y,int size){
            if(image!=null)image.draw(g,x,y,size);
        }
    }
    private final Style style;
    private final boolean zh;
    private final int baseline;
    private final ResourceLocation edge=GuiRenderResources.icon(layout.edge);
    void backdrop(GuiGraphics g,boolean armor){
        int[] rect=layout.backdrop;
        int x=layout.stats[0]+layout.power/2+rect[0],y=layout.stats[1]+rect[1]+(armor?layout.row*4:0);
        if(edge!=null){
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(0,0,0,layout.shade);
            g.blitSprite(edge,x,y,layout.fade,rect[3]-(armor?layout.row*4:0));
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1,1,1,1);
            com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        }
        NativeSkillTooltip.pageImage(g,"tooltip_solid",x+layout.fade,y,rect[2]-layout.fade-layout.power/2,rect[3]-(armor?layout.row*4:0),0,layout.shade);
    }
    void power(GuiGraphics g,boolean armor){
        int x=layout.stats[0]+layout.power/2-layout.row,y=layout.stats[1]+(armor?layout.row*4:0);
        label(g,powerLabel,x+layout.powerHeight(),y);
        if(!armor)energyIcon(g,x+layout.row,y+layout.row,layout.powerHeight-layout.row,1);
        int split=layout.stats[0];
        NativeSkillTooltip.pageImage(g,"tooltip_solid",split,y,2,layout.stats[3]-(armor?layout.row*5:0),0xffffff,.46f);
    }
    boolean energyIcon(GuiGraphics g,int x,int y,int size,float alpha){
        if(elementGlyph==null)return false;
        int color=powerColor();
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        layer(g,elementGlyph,x+size/2,y+size/2,size,(color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,alpha);
        RenderSystem.disableBlend();
        return true;
    }
    private final List<Row> rows=new ArrayList<>();
    private final List<Socket> traits=new ArrayList<>(),mods=new ArrayList<>();
    // Snapshot indices are sent unchanged. Missing presentation data must
    // never renumber candidates in the synchronized component.
    private record Column(int id,int index,int selected,Socket[] entries){}
    private final List<Column> columns=new ArrayList<>();
    private int alternateRows,modRow=-1;
    private boolean hasModule;
    private Component progression,tracker,defeats,ammo;
    private final ResourceLocation energyTile=GuiRenderResources.gearSprite("layer/energy");
    private ArmorProfile armorProfile;
    private D2ArmorData pieceData;
    record Archetype(NativeItemTooltip.Words name,String texture,String sprite){}
    record Archetypes(int side,int captionX,Map<String,Archetype> entries){
        Archetypes {entries=Map.copyOf(entries);}
    }
    private Archetype family;
    private ResourceLocation familyGlyph;
    String archetypeName(){return family.name.text(zh);}
    int archetypeGlyph(GuiGraphics g,int x,int y,int height,float alpha){
        if(familyGlyph==null)return 0;
        var spec=layout.archetypes;
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        tint(g,alpha);
        g.blitSprite(familyGlyph,x,y+(height-spec.side)/2,spec.side,spec.side);
        tint(g,1);RenderSystem.disableBlend();
        return spec.captionX;
    }
    private ResourceLocation ammoGlyph;
    private int armorRow=-1;
    long armorPlug(int x,int y){
        if(armorRow<0||armorProfile==null)return 0;
        int col=EquipmentModOverview.cell(x-layout.content[0],y-layout.content[1],0,armorRow,armorProfile.count(pieceData));
        return col<0?0:armorProfile.image(pieceData,col);
    }
    boolean weaponModAt(int x,int y){
        return !showAppearance&&hasModule&&modRow>=0&&x>=layout.content[0]&&x<layout.content[0]+layout.socket
            &&y>=layout.content[1]+modRow&&y<layout.content[1]+modRow+layout.socket;
    }
    int armorSocket(int x,int y){
        if(armorRow<0||armorProfile==null)return -1;
        int col=EquipmentModOverview.cell(x-layout.content[0],y-layout.content[1],0,armorRow,armorProfile.count(pieceData));
        return armorProfile.index(pieceData,col);
    }
    int ammoGlyph(GuiGraphics g,int x,int y,int height,float alpha){
        if(ammoGlyph==null)return 0;
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        tint(g,alpha);g.blitSprite(ammoGlyph,x,y+(height-layout.ammoHeight)/2,layout.ammoWidth,layout.ammoHeight);tint(g,1);
        RenderSystem.disableBlend();
        return layout.cardCell.ammoOffset;
    }
    int powerColor(){return element==null?0xffffffff:element.color;}
    Component ammo(){return ammo;}
    private Socket masterwork,catalyst,emptyModule,enhancer;
    private Socket trackingIcon;
    private final ResourceLocation fill=GuiRenderResources.gearSprite("layer/fill"),
            rim=GuiRenderResources.gearSprite("layer/rim"),focus=GuiRenderResources.gearSprite("layer/focus");
    private ResourceLocation elementGlyph;
    private final int popupWidth;
    private final int popupInset;
    private int firstRow=-1,mouseX,mouseY;
    private Column opened;
    private int hovered=-1;
    private final NativeSubclassTransitions.Layout perkMotion;
    private final int focusAlpha,overlayAlpha,focusScaleX,focusScaleY,equippedAlpha;
    private final NativeSubclassTransitions.Instance equippedMotion;
    private final java.util.IdentityHashMap<Socket,NativeSubclassTransitions.Instance> highlights=new java.util.IdentityHashMap<>();
    private final Socket intrinsic;
    private final WeaponElement element;
    private final Component traitsLabel,modsLabel,intrinsicLabel,powerLabel;
    private final Component setLabel;
    private Component text(String s){return Component.literal(s).withStyle(style);}
    EquipmentInspection(ItemStack stack,NativeItemTooltip.Prepared assets,boolean chinese){
        appearanceSlots=layout.appearance.weapons.getOrDefault(InspectTheme.gearKey(stack),List.of());
        perkMotion=assets.motions().get("perk");
        focusAlpha=perkMotion.index(15,NativeSubclassTransitions.ALPHA);
        overlayAlpha=perkMotion.index(16,NativeSubclassTransitions.ALPHA);
        focusScaleX=perkMotion.index(13,NativeSubclassTransitions.SCALE_X);
        focusScaleY=perkMotion.index(13,NativeSubclassTransitions.SCALE_Y);
        var active=assets.motions().get("equipped");
        equippedAlpha=active.index(7,NativeSubclassTransitions.ALPHA);
        equippedMotion=active.instance();
        popupWidth=Math.round(assets.layout().width());popupInset=assets.equipment().power_x();
        style=assets.layout().description().style();
        zh=chinese;baseline=Math.round(assets.layout().description().baseline()-7);
        traitsLabel=text(zh?"武器特性":"Weapon Perks");
        modsLabel=text(zh?"武器模组":"Weapon Mods");
        intrinsicLabel=text(zh?"固有特性":"Intrinsic Traits");
        powerLabel=text(zh?"能量":"Power");
        var armor=stack.get(ModDataComponents.ARMOR_DATA.get());
        if(armor!=null){
            element=null;pieceData=armor;
            family=layout.archetypes.entries.get(armor.archetype().getSerializedName());
            if(family.sprite!=null)familyGlyph=GuiRenderResources.gearSprite(family.sprite);
            armorProfile=profile(stack);
            var trait=assets.items().get("plug/1667892711");
            if(trait!=null&&armor.exotic()&&"auto_loading_link".equals(armor.exoticPerk())&&armorProfile!=null&&armorProfile.traits.contains(1667892711L)){
                var sprite=EquipmentModOverview.plug(1667892711L);
                var lines=NativeSkillTooltip.tooltipLines(Minecraft.getInstance().font,
                        text(trait.description().text(zh)),layout.left-layout.inset);
                intrinsic=new Socket(GuiRenderResources.PerkImage.sprite(sprite),
                        text(trait.name().text(zh)),lines);
            }else intrinsic=null;
            setLabel=text(zh?"护甲模组":"Armor Mods");
            progression=text((zh?"能量："+armor.energyUsed():"Energy: "+armor.energyUsed())+"/"+armor.energyCapacity());
            // The armor workshop owns a specific tuned stat even before the
            // player chooses a swap. Show that identity, never a fabricated mod.
            return;
        }
        setLabel=null;
        element=GunDataAccess.element(stack);
        var type=GunDataAccess.ammoType(stack);
        if(type!=null)ammoGlyph=GuiRenderResources.gearSprite("layer/"+type.name().toLowerCase(java.util.Locale.ROOT));
        if(type!=null)ammo=text(switch(type){
            case PRIMARY -> zh?"主武器":"Primary";
            case SPECIAL -> zh?"特殊武器":"Special";
            case HEAVY -> zh?"重武器":"Heavy";
        });
        if(element!=null&&element!=WeaponElement.KINETIC){
            elementGlyph=GuiRenderResources.gearSprite("layer/"+element.name().toLowerCase(java.util.Locale.ROOT));
        }
        GunDataAccess.gunData(stack).ifPresent(data->{
            var stats=data.getSourceStats();
            for(var stat:Stat.values()){
                Integer value=stats.get(stat.key);
                if(value!=null)rows.add(new Row(stat,text(zh?stat.zh:stat.key.replace('_',' ')),value,text(Integer.toString(value))));
            }
        });
        var perks=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if(perks==null){intrinsic=null;return;}
        intrinsic=socket(perks.archetype(),false,layout.left-layout.inset);
        for(var id:new ResourceLocation[]{perks.barrel(),perks.magazine()}){
            var socket=socket(id,false);
            if(socket!=null)traits.add(socket);
        }
        column(1,perks.trait1(),perks.trait1Selected());
        column(2,perks.trait2(),perks.trait2Selected());
        column(3,perks.originTrait(),perks.originSelected());
        var quality=text((zh?"大师之作 ":"Masterwork ")+perks.masterworkTier()
                +"   "+(zh?perks.masterworkStat().label():perks.masterworkStat().name()));
        if(perks.masterworkTier()>0)progression=quality;
        for(String key:layout.visible.getOrDefault(InspectTheme.gearKey(stack),List.of())){
            var plug=layout.plugs.get(key);
            switch(plug.kind){
                case "mod" -> emptyModule=plug(key,plug);
                case "masterwork" -> {
                    if(perks.masterworkTier()>0)progression=quality;
                    // The source default is often tier 1. Its icon is valid
                    // only for the corresponding stat. Use the stack's level.
                    if(plug.stat.equals(perks.masterworkStat().getSerializedName()))
                        masterwork=new Socket(plug(key,plug).image,quality,List.of());
                }
                case "catalyst" -> {
                    var source=plug(key,plug);
                    var installed=com.atlanticpho.destiny2mod.workshop.Catalyst.installed(stack);
                    Component title=installed?source.name:text(zh?"空催化插槽":"Empty Catalyst Socket");
                    var lines=installed?NativeSkillTooltip.tooltipLines(Minecraft.getInstance().font,text(
                            com.atlanticpho.destiny2mod.workshop.Catalyst.progress(stack)+" / "+
                            com.atlanticpho.destiny2mod.workshop.Catalyst.goal(stack)),layout.left-layout.inset)
                            :List.<FormattedCharSequence>of();
                    catalyst=new Socket(source.image,title,lines,source.type);
                }
                case "tracker" -> {
                    trackingIcon=plug(key,plug);
                    // The MC component records total defeats, not a PvP/PvE breakdown.
                    tracker=text(zh?"已击败敌人":"Enemies Defeated");
                    defeats=text(Integer.toString(perks.masterworkKills()));
                }
                case "enhancer" -> enhancer=plug(key,plug);
            }
        }
        if(WeaponMods.hasGeneralSlot(stack)){
            if(emptyModule==null&&layout.plugs().containsKey("2323986101"))
                emptyModule=plug("2323986101",layout.plugs().get("2323986101"));
            module(stack,emptyModule);
            hasModule=!mods.isEmpty();
            // One source socket. Adept is an insertion restriction, not an extra slot.
        }
        if(masterwork!=null)mods.add(masterwork);
        if(catalyst!=null)mods.add(catalyst);
        if(enhancer!=null)mods.add(enhancer);
    }
    private Socket plug(String key,Plug source){
        var sprite=source.sprite==null?null:GuiRenderResources.gearSprite("layer/"+source.sprite);
        var image=GuiRenderResources.PerkImage.sprite(sprite);
        return new Socket(image,text(zh?source.name:source.english),
                !zh||source.description.isEmpty()?List.of():NativeSkillTooltip.tooltipLines(Minecraft.getInstance().font,
                        text(source.description),popupWidth-2*popupInset),layout.weaponTypes.get(Long.parseLong(key)));
    }
    void overview(GuiGraphics g,int left,int y,int mouseX,int mouseY){
        int pitch=layout.columnPitch;
        for(int i=0;i<mods.size();i++){
            int x=left+i*pitch;
            mods.get(i).icon(g,x,y,layout.socket);
        }
    }
    boolean overviewHit(int left,int y,int mouseX,int mouseY){
        return EquipmentModOverview.cell(mouseX,mouseY,left,y,mods.size())>=0;
    }
    private void module(ItemStack stack,Socket empty){
        var def=WeaponMods.current(stack);
        if(def==null){if(empty!=null)mods.add(empty);return;}
        var sprite=EquipmentModOverview.plug(def.hash());
        if(sprite!=null)mods.add(new Socket(GuiRenderResources.PerkImage.sprite(sprite),text(zh?def.label():def.english()),
                Minecraft.getInstance().font.split(text(def.description()),popupWidth-2*layout.row)));
    }
    private void column(int id,List<ResourceLocation> ids,int selected){
        if(ids.isEmpty())return;
        var entries=new Socket[ids.size()];
        for(int i=0;i<entries.length;i++)entries[i]=socket(ids.get(i),false);
        if(selected<0||selected>=entries.length||entries[selected]==null)return;
        alternateRows=Math.max(alternateRows,entries.length-1);
        columns.add(new Column(id,traits.size(),selected,entries));
        traits.add(entries[selected]);
    }
    private double frameMillis;
    double frameMillis(){return frameMillis;}
    void pointer(int x,int y,double clock){
        mouseX=x-layout.content[0];mouseY=y-layout.content[1];frameMillis=clock;
        equippedMotion.update(true,clock);
    }
    // A column owns its original component indices. Removing the equipped
    // choice from the rows below it must never shift the server selection.
    private static int choiceIndex(Column c,int row){
        return row<c.selected?row:row+1;
    }
    private int candidate(Column c,int x,int y){
        int local=x-c.index*layout.columnPitch,row=y-firstRow-layout.socket;
        if(local<0||local>=layout.columnPitch||row<0)return -1;
        int index=choiceIndex(c,row/layout.socket);
        return index<c.entries.length&&c.entries[index]!=null?index:-1;
    }
    private void selectHover(){
        opened=null;hovered=-1;
        if(mouseY<firstRow||mouseX<0)return;
        for(var c:columns)if(c.index==mouseX/layout.columnPitch){
            hovered=candidate(c,mouseX,mouseY);
            if(mouseY<firstRow+layout.socket||hovered>=0)opened=c;
            return;
        }
    }
    boolean choose(int x,int y,String source){
        if(opened==null||opened.entries.length<=1||source==null)return false;
        int i=candidate(opened,x-layout.content[0],y-layout.content[1]);
        if(i<0||opened.entries[i].image()==null)return false;
        if(i!=opened.selected&&ArmoryClient.ready())
            ArmoryClient.action("perk:"+opened.id+":"+opened.selected+":"+i,source);
        opened=null;
        return true;
    }
    private Socket socket(ResourceLocation id,boolean mod){
        return socket(id,mod,popupWidth-2*layout.row);
    }
    private Socket socket(ResourceLocation id,boolean mod,int width){
        if(id==null)return null;
        var def=mod?null:WeaponPerkRegistry.getPerk(id.getPath());
        var icon=GuiRenderResources.perkImage(id,mod,def);
        if(icon==null&&def==null)return null;
        var name=def==null?null:text(def.name());
        var lines=def==null||def.description()==null?List.<FormattedCharSequence>of():
                NativeSkillTooltip.tooltipLines(Minecraft.getInstance().font,text(def.description()),width);
        var type=def==null||def.inventory_hash()==null?null:layout.weaponTypes.get(def.inventory_hash());
        return new Socket(icon,name,lines,type);
    }
    private void label(GuiGraphics g,Component title,int x,int y){
        g.drawString(Minecraft.getInstance().font,title,x,y+baseline,0xffeeeeee,false);
    }
    private void group(GuiGraphics g,Component title,int y){
        var t=layout.sectionTitle;var line=layout.sectionRule;
        g.drawString(Minecraft.getInstance().font,title,t[0],y+baseline,
                (Math.round(layout.sectionAlpha*255)<<24)|0xffffff,false);
        NativeSkillTooltip.pageImage(g,"tooltip_solid",line[0],y+t[3],Math.min(layout.choiceWidth,line[2]),line[3],
                0xffffff,layout.sectionAlpha*layout.ruleAlpha);
    }
    private int sockets(GuiGraphics g,Component title,List<Socket> sockets,int y){
        if(sockets.isEmpty())return y;
        group(g,title,y);
        y+=layout.group;
        if(sockets==mods)overview(g,0,y,mouseX,mouseY);
        else for(int col=0;col<sockets.size();col++)cell(g,sockets.get(col),col,y,true);
        return y+layout.socket;
    }
    private static void layer(GuiGraphics g,ResourceLocation sprite,int x,int y,int size,float r,float green,float blue,float alpha){
        if(sprite==null)return;
        g.flush();RenderSystem.setShaderColor(r,green,blue,alpha);
        g.blitSprite(sprite,x-size/2,y-size/2,size,size);g.flush();
        RenderSystem.setShaderColor(1,1,1,1);
    }
    // details_screen → 80A9F66F: 105-wide columns, 96-high rows. The selected
    // state comes from the synchronized MC component, never the pointer.
    private void cell(GuiGraphics g,Socket socket,int col,int y,boolean selected){
        int x=col*layout.columnPitch,cx=x+layout.columnPitch/2,cy=y+layout.socket/2;
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        var style=layout.perkStyle;
        double clock=frameMillis;
        if(selected){
            layer(g,fill,cx,cy,layout.fillSize,style.color[0],style.color[1],style.color[2],equippedMotion.value(equippedAlpha));
        }
        layer(g,rim,cx,cy,layout.ring,1,1,1,style.rim);
        socket.icon(g,cx-layout.glyph/2,cy-layout.glyph/2,layout.glyph);
        boolean inside=mouseX>=x&&mouseX<x+layout.columnPitch&&mouseY>=y&&mouseY<y+layout.socket;
        var highlight=highlights.get(socket);
        if(inside&&highlight==null){highlight=perkMotion.instance();highlights.put(socket,highlight);}
        if(highlight!=null){
            highlight.update(inside,clock);
            float a=highlight.value(focusAlpha);
            if(a>0){
                g.pose().pushPose();
                g.pose().translate(cx,cy,0);
                g.pose().scale(highlight.value(focusScaleX),highlight.value(focusScaleY),1);
                layer(g,focus,0,0,layout.focus,1,1,1,a);
                layer(g,fill,0,0,style.overlay,1,1,1,highlight.value(overlayAlpha));
                g.pose().popPose();
            }
        }
        RenderSystem.disableBlend();
    }
    // CUI F693 289→294/295→297. Round the absolute boundaries once,
    // so that the eleventh segment ends at the same edge as the tenth.
    private void energy(GuiGraphics g,int y){
        var b=layout.budget;
        int capacity=pieceData.energyCapacity(),used=pieceData.energyUsed();
        float step=(b.width+b.gap)/(float)capacity;
        int h=b.height,t=b.stroke;
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        g.flush();
        RenderSystem.setShaderColor(b.color[0],b.color[1],b.color[2],b.color[3]);
        for(int i=0;i<capacity;i++){
            int x=Math.round(i*step),w=Math.round((i+1)*step)-b.gap-x;
            if(i<used)g.blitSprite(energyTile,x,y,w,h);
            else{
                g.blitSprite(energyTile,x,y,w,t);
                g.blitSprite(energyTile,x,y+h-t,w,t);
                g.blitSprite(energyTile,x,y+t,t,h-2*t);
                g.blitSprite(energyTile,x+w-t,y+t,t,h-2*t);
            }
        }
        g.flush();RenderSystem.setShaderColor(1,1,1,1);RenderSystem.disableBlend();
    }
    void armor(GuiGraphics g,int y){
        if(armorProfile==null||armorProfile.sockets.isEmpty())return;
        group(g,setLabel,y);
        if(armorProfile.modern())label(g,progression,layout.budget.width-Minecraft.getInstance().font.width(progression),y);
        y+=layout.group;
        if(armorProfile.modern()&&energyTile!=null)energy(g,y);
        armorRow=y+layout.budget.slotsY;
        EquipmentModOverview.socketRow(g,armorProfile,pieceData,0,armorRow,layout.columnPitch,layout.socket);
        int below=armorRow+layout.socket+layout.row;
        intrinsic(g,below+2*layout.row);
    }
    private void alternatives(GuiGraphics g,int y){
        for(var c:columns)for(int row=0;row<c.entries.length-1;row++){
            var socket=c.entries[choiceIndex(c,row)];
            if(socket!=null)cell(g,socket,c.index,y+row*layout.socket,false);
        }
    }
    private void status(GuiGraphics g,int x,int y){
        if(progression!=null){
            if(masterwork!=null)masterwork.icon(g,x,y,layout.row);
            label(g,progression,masterwork==null?x:x+layout.row,y);
            y+=layout.row;
        }
        if(catalyst!=null){
            catalyst.icon(g,x,y,layout.row);
            label(g,catalyst.name,x+layout.row,y);
            y+=layout.row;
        }
        if(tracker!=null){
            trackingIcon.icon(g,x,y,layout.row);
            label(g,tracker.copy().append("  ").append(defeats),x+layout.row,y);
        }
    }
    int trackerHeight(){return tracker==null?0:layout.group;}
    private static void tint(GuiGraphics g,float alpha){
        g.flush();RenderSystem.setShaderColor(1,1,1,alpha);
    }
    void tracker(GuiGraphics g,int x,int y,int width,float alpha){
        if(tracker==null)return;
        tint(g,alpha);trackingIcon.icon(g,x,y,layout.row);
        label(g,tracker,x+layout.row+4,y);
        label(g,defeats,width-x-Minecraft.getInstance().font.width(defeats),y);tint(g,1);
    }
    int summaryHeight(){
        return (intrinsic!=null?layout.cardCell.height:0)+(traits.isEmpty()?0:layout.cardCell.height*(alternateRows+1));
    }
    void summary(GuiGraphics g,int x,int y,float alpha){
        var card=layout.cardCell;
        int margin=(card.height-card.glyph)/2;
        if(intrinsic!=null){
            tint(g,alpha);intrinsic.icon(g,x+margin,y+margin,card.glyph);
            if(intrinsic.name!=null)label(g,intrinsic.name,x+card.step,y+(card.height-layout.row)/2);
            tint(g,1);y+=card.height;
        }
        if(traits.isEmpty())return;
        var background=GuiRenderResources.gearSprite("layer/card_fill");
        var border=GuiRenderResources.gearSprite("layer/card_rim");
        int cy=y+card.height/2;
        for(int i=0;i<traits.size();i++){
            int cx=x+i*card.step+card.step/2;
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
            layer(g,border,cx,cy,card.diameter,1,1,1,card.rimAlpha*alpha);
            layer(g,background,cx,cy,card.diameter,card.color[0],card.color[1],card.color[2],card.fillAlpha*alpha);
            RenderSystem.disableBlend();
            tint(g,alpha);traits.get(i).icon(g,cx-card.glyph/2,cy-card.glyph/2,card.glyph);
        }
        if(!mods.isEmpty()&&x+(traits.size()+1)*card.step<=popupWidth){
            int left=x+traits.size()*card.step+(card.step-card.glyph)/2;
            mods.getFirst().icon(g,left,y+margin,card.glyph);
        }
        if(alternateRows==0){tint(g,1);return;}
        tint(g,alpha*card.offAlpha);
        for(var c:columns)for(int row=0;row<c.entries.length-1;row++){
            var socket=c.entries[choiceIndex(c,row)];
            if(socket!=null)socket.icon(g,x+c.index*card.step+(card.step-card.glyph)/2,
                    y+(row+1)*card.height+margin,card.glyph);
        }
        g.flush();RenderSystem.setShaderColor(1,1,1,1);
    }
    // E4B1/99 is the page selector. Choices come from the inspected
    // instance's own source_sockets, not every preset in the resource pack.
    record AppearanceItem(String id, NativeItemTooltip.Words name, NativeItemTooltip.Words type,
                          NativeItemTooltip.Words description, String sprite){}
    record AppearanceSlot(int index,boolean shader,boolean flair,String initial,List<String> choices){}
    record Appearance(NativeItemTooltip.Words title,NativeItemTooltip.Words section,
                      int rowY,int dropY,int pitch,int rows,int cols,int labelWidth,int labelHeight,float alpha,int bottom,int hitHeight,
                      Map<String,AppearanceItem> entries,Map<String,List<AppearanceSlot>> weapons){}
    private final List<AppearanceSlot> appearanceSlots;
    private final List<List<Socket>> appearanceItems=new ArrayList<>();
    private final List<AppearanceItem> dyes=new ArrayList<>();
    private final EquipmentModOverview cosmeticGrid=new EquipmentModOverview();
    private int socketY=-1,activeSlot=-1,appliedDye;
    private Component appearanceSection;
    private boolean showAppearance;
    private Socket hoverAppearance;
    private Component pageTitle;
    boolean hasAppearance(){return !appearanceSlots.isEmpty();}
    boolean appearanceTab(int x,int y){
        var a=layout.appearance;
        return hasAppearance()&&Math.abs(x-layout.appearanceCanvasWidth()/2)<a.labelWidth/2
                &&y>=layout.appearanceCanvasHeight()-a.hitHeight&&y<layout.appearanceCanvasHeight();
    }
    private Socket cosmetic(AppearanceItem entry){
        var lines=NativeSkillTooltip.tooltipLines(Minecraft.getInstance().font,
                text(entry.description.text(zh)),popupWidth-2*popupInset);
        var sprite=entry.sprite.startsWith("layer/")?GuiRenderResources.gearSprite(entry.sprite):ResourceLocation.parse(entry.sprite);
        var image=GuiRenderResources.PerkImage.sprite(sprite);
        return new Socket(image,text(entry.name.text(zh)),lines,entry.type);
    }
    private String appliedShader;
    private boolean canApplyShader;
    void appearance(boolean next,String applied,boolean canApply){
        appliedShader=applied;canApplyShader=canApply;
        showAppearance=next&&hasAppearance();
        opened=null;hovered=-1;hoverAppearance=null;
        if(!showAppearance){
            if(activeSlot>=0)cosmeticGrid.updateGrid(-1,-1,frameMillis);
            activeSlot=-1;socketY=-1;
            return;
        }
        if(!appearanceItems.isEmpty())return;
        appearanceSection=text(layout.appearance.section.text(zh));
        for(var slot:appearanceSlots){
            var initial=layout.appearance.entries.get(slot.initial);
            List<Socket> cells=new ArrayList<>(slot.choices.size()+1);
            cells.add(cosmetic(initial));
            if(slot.shader)dyes.add(initial);
            for(String key:slot.choices){
                var entry=layout.appearance.entries.get(key);
                cells.add(cosmetic(entry));
                if(slot.shader)dyes.add(entry);
            }
            appearanceItems.add(List.copyOf(cells));
        }
    }
    private int choiceAt(int x,int y){
        if(activeSlot<0)return -1;
        var a=layout.appearance;
        return cosmeticGrid.gridChoice(x,y,appearanceItems.get(activeSlot).size(),
                activeSlot*a.pitch,socketY+a.dropY,a.cols,a.rows,a.pitch);
    }
    private int dyeAt(int x,int y){
        if(!showAppearance||activeSlot<0||!appearanceSlots.get(activeSlot).shader)return -1;
        return choiceAt(x,y);
    }
    String ornamentAt(int x,int y){
        if(!showAppearance||activeSlot<0)return null;
        var slot=appearanceSlots.get(activeSlot);
        if(slot.shader||slot.flair)return null;
        int index=choiceAt(x-layout.content[0],y-layout.content[1]);
        return index<0?null:index==0?slot.initial:slot.choices.get(index-1);
    }
    String shaderAt(int x,int y){
        int index=dyeAt(x-layout.content[0],y-layout.content[1]);
        return index<0?null:dyes.get(index).id;
    }
    void navigation(GuiGraphics g){
        if(!hasAppearance()||showAppearance)return;
        if(pageTitle==null)pageTitle=text(layout.appearance.title.text(zh));
        var font=Minecraft.getInstance().font;
        var a=layout.appearance;
        int x=(layout.appearanceCanvasWidth()-font.width(pageTitle))/2-layout.content[0];
        int y=layout.appearanceCanvasHeight()-layout.content[1]-a.bottom-a.labelHeight;
        g.drawString(font,pageTitle,x,y+baseline,Math.round(a.alpha*255)<<24|0xffffff,false);
    }
    void drawAppearance(GuiGraphics g,int top){
        var a=layout.appearance;
        group(g,appearanceSection,top);
        socketY=top+a.rowY;
        appliedDye=0;
        for(int i=1;i<dyes.size();i++)if(dyes.get(i).id.equals(appliedShader))appliedDye=i;
        int hoveredSlot=EquipmentModOverview.cell(mouseX,mouseY,0,socketY,appearanceSlots.size());
        int next=hoveredSlot;
        if(next<0&&activeSlot>=0){
            int u=mouseX-activeSlot*a.pitch,v=mouseY-socketY;
            // Keep ownership while traversing the gutter between socket and grid.
            if(v>=0&&v<a.dropY+a.rows*a.pitch&&u>=0&&u<(v<a.dropY?a.pitch:a.cols*a.pitch))
                next=activeSlot;
        }
        if(next>=0||activeSlot>=0)cosmeticGrid.updateGrid(next,next,frameMillis);
        activeSlot=next;
        hoverAppearance=null;
        for(int i=0;i<appearanceSlots.size();i++){
            var current=appearanceItems.get(i).get(appearanceSlots.get(i).shader?appliedDye:0);
            current.icon(g,i*a.pitch,socketY,layout.socket);
            if(hoveredSlot==i)hoverAppearance=current;
        }
        if(activeSlot<0)return;
        int x=activeSlot*a.pitch,y=socketY+a.dropY;
        cosmeticGrid.selected(g,x,socketY);
        if(!cosmeticGrid.beginGrid(g,x,y,a.cols,a.rows,a.pitch))return;
        var cells=appearanceItems.get(activeSlot);
        for(int i=0;i<cells.size();i++){
            var item=cells.get(i);
            EquipmentModOverview.image(g,item.image==null?null:item.image.id(),x+i%a.cols*a.pitch,y+i/a.cols*a.pitch,
                    layout.socket,cosmeticGrid.opacity());
        }
        g.pose().popPose();
        int selected=choiceAt(mouseX,mouseY);
        if(selected>=0)hoverAppearance=cells.get(selected);
    }
    Socket hoveredSocket(){
        if(showAppearance)return hoverAppearance;
        Socket slot=null;
        if(opened!=null)slot=opened.entries[hovered<0?opened.selected:hovered];
        else if(mouseX>=0){
            int col=mouseX/layout.columnPitch;
            if(col<traits.size()&&mouseY>=firstRow&&mouseY<firstRow+layout.socket)slot=traits.get(col);
            if(col<mods.size()&&mouseY>=modRow&&mouseY<modRow+layout.socket)slot=mods.get(col);
        }
        return slot;
    }
    boolean hoveredDye(){return dyeAt(mouseX,mouseY)>=0;}
    boolean hoveredOrnament(){
        if(!showAppearance||activeSlot<0)return false;
        var slot=appearanceSlots.get(activeSlot);
        return !slot.shader&&!slot.flair&&choiceAt(mouseX,mouseY)>=0;
    }
    boolean hasAlternative(){
        if(showAppearance){
            int index=dyeAt(mouseX,mouseY);
            return canApplyShader&&index>=0&&!dyes.get(index).id.equals(appliedShader);
        }
        return opened!=null&&hovered>=0&&hovered!=opened.selected&&opened.entries[hovered].image()!=null;
    }
    private void intrinsic(GuiGraphics g,int y){
        var font=Minecraft.getInstance().font;
        Socket selected=intrinsic;
        if(selected!=null){
            group(g,intrinsicLabel,y);
            y+=layout.group;
            selected.icon(g,0,y,layout.socket);
            if(selected.name!=null)label(g,selected.name,layout.inset,y);
            int lineY=y+layout.row;
            for(var line:selected.description){
                g.drawString(font,line,layout.inset,lineY+baseline,0xffeeeeee,false);
                lineY+=layout.row;
            }
        }
    }
    void weapon(GuiGraphics g,NativeItemTooltip.EquipmentRows r,int y){
        var font=Minecraft.getInstance().font;
        firstRow=y+layout.group;
        selectHover();
        y=sockets(g,traitsLabel,traits,y);
        alternatives(g,y);
        y+=alternateRows*layout.socket;
        modRow=y+layout.group;
        y=sockets(g,modsLabel,mods,y);
        intrinsic(g,y);
        g.pose().pushPose();g.pose().translate(layout.stats[0],layout.stats[1],0);
        status(g,layout.power/2-layout.row,layout.powerHeight+layout.row);
        int top=Math.min(0,layout.stats[3]-rows.size()*layout.row);
        var bar=layout.bar;
        for(var row:rows){
            label(g,row.label,layout.label-font.width(row.label),top);
            if(row.stat.bar()){
                NativeSkillTooltip.pageImage(g,"tooltip_solid",bar[0],top+bar[1],bar[2],bar[3],0xffffff,r.track_alpha());
                int width=Math.round(bar[2]*Math.clamp(row.value/(float)r.weapon_range(),0,1));
                if(width>0)NativeSkillTooltip.pageImage(g,"tooltip_solid",bar[0],top+bar[1],width,bar[3],0xffffff,r.value_alpha());
            }
            label(g,row.text,row.stat.bar()?layout.number:bar[0],top);
            top+=layout.row;
        }
        g.pose().popPose();

    }
}
