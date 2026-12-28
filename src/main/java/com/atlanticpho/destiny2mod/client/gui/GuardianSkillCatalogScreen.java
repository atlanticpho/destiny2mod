package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.GuardianElementStyle;
import com.atlanticpho.destiny2mod.client.GuardianSkillIcons;
import com.atlanticpho.destiny2mod.client.AbilityClient;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import com.atlanticpho.destiny2mod.client.sanctuary.IkoraLearningClient;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

/** Preview every branch and edit only the server-confirmed owner's configuration. */
public final class GuardianSkillCatalogScreen extends Screen implements GuardianMenuSession.Child {
    @Override public Screen parent(){return parent;}
    private record Entry(long hash,String name,String description,boolean available,
                         List<NativeSequenceAnimations.Binding> actions) {}
    private static final String[] CLASSES={"titan","hunter","warlock"},CLASS_NAMES={"泰坦","猎人","术士"};
    private static final String[] CATEGORIES={"super","class","movement","melee","grenade","aspect","fragment"};
    private static final String[] CATEGORY_NAMES={"超能","职业技能","移动","近战","手雷","星相","碎片"};
    private final Screen parent;
    private List<Entry> entries=List.of();
    private String kind="titan",category="super";
    private GuardianElement element=GuardianElement.ARC;
    private int scroll;
    private Entry selected;
    private int actionChoice;
    private boolean loaded;
    private Button firstAspect,secondAspect,fragment,previousAction,nextAction,playAction;

    public GuardianSkillCatalogScreen(Screen parent){this(parent,"super");}
    public GuardianSkillCatalogScreen(Screen parent,String category){super(Component.literal("元素技能配置"));this.parent=parent;this.category=category;}
    @Override protected void init(){
        if(!loaded){
            loaded=true;
            if(minecraft.player!=null){kind=minecraft.player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).name().toLowerCase(java.util.Locale.ROOT);element=GuardianSkillClient.element();GuardianSkillClient.query();}
            reset();
        }
        var elements=GuardianElement.values();
        int w=(width-32)/elements.length;
        for(int i=0;i<elements.length;i++){
            var branch=elements[i];
            addRenderableWidget(Button.builder(Component.literal(branch.label()),b->{element=branch;reset();})
                    .bounds(16+i*w,32,w-3,20).build());
        }
        for(int i=0;i<3;i++){String id=CLASSES[i];addRenderableWidget(Button.builder(Component.literal(CLASS_NAMES[i]),b->{kind=id;reset();}).bounds(16+i*80,57,76,20).build());}
        w=(width-32)/7;
        for(int i=0;i<7;i++){String id=CATEGORIES[i];addRenderableWidget(Button.builder(Component.literal(CATEGORY_NAMES[i]),b->{category=id;reset();}).bounds(16+i*w,82,w-3,20).build());}
        int split=Math.max(170,width*45/100),buttonWidth=Math.max(40,(width-split-24)/2);
        firstAspect=addRenderableWidget(Button.builder(Component.literal("配置至星相1"),b->aspect(0)).bounds(split+8,height-76,buttonWidth,20).build());
        secondAspect=addRenderableWidget(Button.builder(Component.literal("配置至星相2"),b->aspect(1)).bounds(split+12+buttonWidth,height-76,buttonWidth,20).build());
        fragment=addRenderableWidget(Button.builder(Component.literal("配置碎片"),b->{if(selected!=null){var state=GuardianSkillClient.elementalLoadout;boolean equipped=state!=null&&state.fragments().contains(selected.hash);NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.FRAGMENT,equipped?0:1,selected.hash));}}).bounds(split+8,height-76,Math.max(60,width-split-24),20).build());
        previousAction=addRenderableWidget(Button.builder(Component.literal("<"),b->stepAction(-1)).bounds(split+8,height-104,24,20).build());
        nextAction=addRenderableWidget(Button.builder(Component.literal(">"),b->stepAction(1)).bounds(width-40,height-104,24,20).build());
        playAction=addRenderableWidget(Button.builder(Component.literal("播放身体动作"),b->{
            var actions=sourceActions();if(actions.isEmpty())return;
            var action=actions.get(Math.clamp(actionChoice,0,actions.size()-1));
            var owner=GuardianClass.valueOf(kind.toUpperCase(java.util.Locale.ROOT));
            NetworkHandler.sendToServer(new SkillSelectionPacket(owner,element,8,action.index()));minecraft.setScreen(null);
        }).bounds(split+36,height-104,Math.max(40,width-split-80),20).build());
        playAction.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("原版阶段待确认；此入口仅播放动作")));
        addRenderableWidget(Button.builder(Component.literal("返回技能配置"),b->onClose()).bounds(width-122,height-25,106,20).build());
    }
    private void aspect(int slot){if(selected!=null){var state=GuardianSkillClient.elementalLoadout;long hash=state!=null&&state.aspects().get(slot)==selected.hash?0:selected.hash;NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ASPECT,slot,hash));}}
    private void reset(){
        scroll=detailOffset=0;selected=null;actionChoice=0;
        var owner=GuardianClass.valueOf(kind.toUpperCase(java.util.Locale.ROOT));
        if(element.previewOnly()&&GuardianBranchPreview.SLOTS.contains(category)){
            entries=GuardianBranchPreview.options(owner,element,GuardianBranchPreview.SLOTS.indexOf(category)).stream()
                    .map(item->new Entry(item.inventoryHash(),item.name(),"可在技能页配置显示，技能效果待接入。",false,List.of())).toList();
        }else{
            var branch=GuardianLoadout.empty(owner,element);
            entries=GuardianSkillDefinitions.entries().stream()
                    .filter(item->item.guardianClass()==owner&&item.element()==element&&item.category().equals(category))
                    .sorted(java.util.Comparator.comparingLong(GuardianSkillDefinitions.Entry::inventoryHash))
                    .map(item->new Entry(item.inventoryHash(),item.nameZh(),item.descriptionZh().replaceAll("<[^>]*>",""),
                            GuardianSkillDefinitions.runtimeAvailable(branch,category,item.inventoryHash()),
                            NativeSequenceAnimations.bindings(owner,element,category,item.inventoryHash()))).toList();
        }
    }
    private List<NativeSequenceAnimations.Binding> sourceActions(){
        return selected==null?List.of():selected.actions;
    }
    private void stepAction(int step){var actions=sourceActions();if(!actions.isEmpty())actionChoice=Math.floorMod(actionChoice+step,actions.size());}
    
    private int detailOffset,detailLimit;
    private int capacity(){return Math.max(1,(height-150)/22);}
    private boolean ownerClass(){return minecraft.player!=null&&kind.equals(minecraft.player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).name().toLowerCase(java.util.Locale.ROOT));}
    private IkoraLearningClient.Status learning(Entry entry){return entry==null?null:IkoraLearningClient.status(kind,element,category,entry.hash);}
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial){}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        var style=GuardianElementStyle.of(element);
        g.fillGradient(0,0,width,height,0xff101b26,0xff202831);
        style.drawIcon(g,16,9,16);
        g.drawString(font,"元素技能配置",39,13,style.color());
        var state=GuardianSkillClient.elementalLoadout;
        boolean own=ownerClass()&&state!=null&&state.guardianClass()==minecraft.player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        boolean current=own&&state.element()==element;
        boolean usesLearning=own&&(!element.previewOnly()||category.equals("aspect")||category.equals("fragment"));
        g.fill(16+element.ordinal()*((width-32)/GuardianElement.values().length),52,13+(element.ordinal()+1)*((width-32)/GuardianElement.values().length),54,style.color());
        g.drawString(font,CLASS_NAMES[java.util.Arrays.asList(CLASSES).indexOf(kind)]+" · "+element.label()+" · "+CATEGORY_NAMES[java.util.Arrays.asList(CATEGORIES).indexOf(category)],16,110,0xffc3e0e7);
        var list=entries;int split=Math.max(170,width*45/100),rows=capacity();
        if(selected==null&&!list.isEmpty())selected=list.get(Math.min(scroll,list.size()-1));
        for(int i=0;i<rows&&i+scroll<list.size();i++){
            var entry=list.get(i+scroll);int y=126+i*22;boolean hover=mx>=16&&mx<split-8&&my>=y&&my<y+21;
            g.fill(16,y,split-8,y+21,entry==selected?0xff447481:hover?0xff315461:0xff1d3542);
            String icon=GuardianSkillIcons.icon(entry.hash);
            if(!icon.isEmpty())AbilityClient.icon(g,icon,19,y+2,17);
            int labelX=icon.isEmpty()?22:40;
            g.drawString(font,font.plainSubstrByWidth(entry.name,Math.max(15,split-86-labelX)),labelX,y+6,0xfff3fbff);
            boolean configured=current&&(state.aspects().contains(entry.hash)||state.fragments().contains(entry.hash));
            boolean source=!entry.actions.isEmpty();
            var entitlement=learning(entry);
            String label=configured?"已配置":usesLearning
                ?entitlement==null?"待同步":entitlement.learned()?"已学习":entitlement.available()?"未学习":"未开放"
                :entry.available?"已有适配":source?"已接动作":"尚未实现";
            g.drawString(font,label,split-82,y+6,configured?0xffffd791:entitlement!=null&&entitlement.learned()?0xffa9e0bd:0xffa9b7c2);
        }
        if(list.isEmpty())g.drawString(font,"此栏尚无已接入的配置",22,132,0xffd5e3e8);
        firstAspect.visible=secondAspect.visible=selected!=null&&category.equals("aspect");fragment.visible=selected!=null&&category.equals("fragment");
        var entitlement=learning(selected);
        boolean learned=entitlement!=null&&entitlement.learned();
        firstAspect.active=current&&(learned||selected!=null&&state.aspects().get(0)==selected.hash);
        secondAspect.active=current&&(learned||selected!=null&&state.aspects().get(1)==selected.hash);
        fragment.active=current&&(learned||selected!=null&&state.fragments().contains(selected.hash));
        var actions=sourceActions();boolean hasActions=!actions.isEmpty();
        previousAction.visible=nextAction.visible=playAction.visible=hasActions;
        previousAction.active=nextAction.active=hasActions&&actions.size()>1;playAction.active=hasActions&&current;
        if(hasActions){actionChoice=Math.clamp(actionChoice,0,actions.size()-1);playAction.setMessage(Component.literal("播放身体动作 "+(actionChoice+1)+"/"+actions.size()));}
        if(selected!=null){
            if(firstAspect.visible){firstAspect.setMessage(Component.literal(current&&state.aspects().get(0)==selected.hash?"卸下星相1":"配置至星相1"));secondAspect.setMessage(Component.literal(current&&state.aspects().get(1)==selected.hash?"卸下星相2":"配置至星相2"));}
            if(fragment.visible)fragment.setMessage(Component.literal(current&&state.fragments().contains(selected.hash)?"卸下碎片":"配置碎片"));
            int top=height<300?104:124;
            int bottom=height-(hasActions?108:84);
            int textWidth=Math.max(40,width-split-32);
            var description=font.split(Component.literal(selected.name+"\n"+selected.description),textWidth);
            detailLimit=Math.max(0,description.size()*font.lineHeight-(bottom-top));
            detailOffset=Math.min(detailOffset,detailLimit);
            g.enableScissor(split,top,width-16,bottom);
            try{
                for(int i=detailOffset/font.lineHeight;i<description.size();i++){
                    int y=top+i*font.lineHeight-detailOffset;if(y>=bottom)break;
                    g.drawString(font,description.get(i),split+8,y,i==0?0xffeefaff:0xffc6dae3,false);
                }
            }finally{g.disableScissor();}

            String learningNotice="";
            if(usesLearning){
                learningNotice=entitlement==null?"等待服务端学习记录":entitlement.learned()
                    ?entitlement.available()?"已学习；在技能页配置":"已学习；"+entitlement.condition().replaceFirst("^已学习；?","")
                    :entitlement.available()?"前往艾寇拉学习 · "+entitlement.price()+" 微光":entitlement.condition();
            }else if(category.equals("aspect")||category.equals("fragment")){
                learningNotice=selected.hash==NativeIcarusDashProfile.INVENTORY&&selected.available?"非超能状态空中闪身可用；额外效果待接入":"被动效果尚未接入";
            }
            g.drawWordWrap(font,Component.literal(learningNotice),split+8,height-48,Math.max(40,width-split-24),0xffffd791);
        }
        String status=state==null?"等待服务端配置":state.element().label()+" · 碎片 "+GuardianSkillDefinitions.cost(state)+"/"+GuardianSkillDefinitions.capacity(state);
        if(!GuardianSkillClient.notice().isEmpty())status=GuardianSkillClient.notice();
        g.drawString(font,font.plainSubstrByWidth(status,Math.max(20,width-148)),16,height-20,0xffb9cbd5);super.render(g,mx,my,partial);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(super.mouseClicked(x,y,button))return true;
        if(button==0&&x>=16&&x<Math.max(170,width*45/100)-8&&y>=126){int index=scroll+(int)(y-126)/22;var list=entries;if(index<list.size()&&index<scroll+capacity()){selected=list.get(index);detailOffset=actionChoice=0;return true;}}
        return false;
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){if(x>=Math.max(170,width*45/100)&&selected!=null&&detailLimit>0){detailOffset=Math.clamp(detailOffset-(int)Math.signum(dy)*font.lineHeight,0,detailLimit);return true;}scroll=Math.clamp(scroll-(int)Math.signum(dy),0,Math.max(0,entries.size()-capacity()));return true;}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
