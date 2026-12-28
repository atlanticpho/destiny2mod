package com.atlanticpho.destiny2mod.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
import static com.atlanticpho.destiny2mod.client.gui.BackpackClientAccess.call;

/** Native optional-mod atlas regions and translations; no copied textures or replacement labels. */
record BackpackToolbarIcon(ResourceLocation texture,int u,int v,int size,List<Component> tooltip) {
    private static final Map<String,BackpackToolbarIcon> DEFINITIONS=new HashMap<>();
    private static final String CORE="net.p3pp3rf1y.sophisticatedcore.";
    static void prepare(boolean sophisticated,Object order){
        if(!sophisticated)return;
        for(int action=0;action<10;action++)for(int flags=0;flags<4;flags++)get(true,action,order,(flags&2)!=0,false,(flags&1)!=0);
    }
    void draw(GuiGraphics g,int x,int y){g.blit(texture,x+(18-size)/2,y+(18-size)/2,u,v,size,size,256,256);}
    static BackpackToolbarIcon get(boolean sophisticated,int action,Object order,boolean match,boolean selected,boolean shift){
        if(sophisticated){
            if(action==5||action==9){
                String base="gui.sophisticatedcore.settings."+(action==5?"memory":"no_sort");
                return atlas(true,action==5?128:32,action==5?32:80,16,List.of(
                    Component.translatable(base+".tooltip"),
                    Component.translatable(base+(selected?".tooltip_open_detail":".tooltip_detail"))));
            }
            String name=switch(action){case 0->"SORT";case 1->"SORT_BY";case 6->"MATCH_NBT";case 7->"SELECT_ALL_SLOTS";case 8->"UNSELECT_ALL_SLOTS";default->(action==4?"TRANSFER_TO_INVENTORY":"TRANSFER_TO_STORAGE")+(shift?"":"_FILTERED");};
            Object state=action==1?order:action==6?match:null;
            return DEFINITIONS.computeIfAbsent(name+":"+state,key->definition(name,state,action>=7));
        }
        String prefix="screen.travelersbackpack.";
        return switch(action){
            case 0,1->atlas(false,78,56,12,List.of(Component.translatable(prefix+"sort"),Component.translatable(prefix+"sort_shift"),Component.translatable(prefix+"sort_"+order.toString().toLowerCase(Locale.ROOT))));
            case 2->atlas(false,90,56,12,List.of(Component.translatable(prefix+"quick_stack"),Component.translatable(prefix+"quick_stack_shift")));
            case 3->atlas(false,102,56,12,List.of(Component.translatable(prefix+"transfer_to_backpack"),Component.translatable(prefix+"transfer_to_backpack_shift")));
            case 4->atlas(false,114,56,12,List.of(Component.translatable(prefix+"transfer_to_player")));
            case 5,9->atlas(false,action==5?78:60,selected?18:0,18,List.of(Component.translatable(prefix+(action==5?"memory":"unsortable"))));
            case 6->atlas(false,match?96:114,36,18,List.of(Component.translatable(prefix+(match?"filter_match_components":"filter_ignore_components"))));
            case 7->atlas(false,132,18,18,List.of(Component.translatable(prefix+"select_all")));
            default->atlas(false,132,36,18,List.of(Component.translatable(prefix+"remove_all")));
        };
    }
    @SuppressWarnings("unchecked") private static BackpackToolbarIcon definition(String name,Object state,boolean settings){
            Object definition=BackpackClientAccess.field(BackpackClientAccess.type(CORE+(settings?"settings.memory.MemorySettingsTab":"client.gui.controls.ButtonDefinitions")),name);
            Object data=state==null?definition:((Map<?,?>)call(definition,"getStateData")).get(state);
            Object texture=call(data,state==null?"getForegroundTexture":"getTexture");
            return new BackpackToolbarIcon((ResourceLocation)call(texture,"getTextureName"),number(texture,"getU"),number(texture,"getV"),number(texture,"getWidth"),(List<Component>)call(data,"getTooltip"));
    }
    private static int number(Object o,String method){return ((Number)call(o,method)).intValue();}
    private static BackpackToolbarIcon atlas(boolean sophisticated,int u,int v,int size,List<Component> tooltip){
        return new BackpackToolbarIcon(ResourceLocation.fromNamespaceAndPath(sophisticated?"sophisticatedcore":"travelersbackpack","textures/gui/icons.png"),u,v,size,tooltip);
    }
    Component description(){var result=Component.empty();for(var line:tooltip){if(!result.getString().isEmpty())result.append("\n");result.append(line);}return result;}
}
