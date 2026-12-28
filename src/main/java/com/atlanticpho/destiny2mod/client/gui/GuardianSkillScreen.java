package com.atlanticpho.destiny2mod.client.gui;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.sanctuary.IkoraLearningClient;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import java.util.*;
import static com.atlanticpho.destiny2mod.client.gui.NativeSkillTooltip.*;
/** Edits the five loadout slots and displays the server-confirmed elemental branch. */
public final class GuardianSkillScreen extends Screen implements GuardianMenuSession.Child {
 @Override public Screen parent(){return parent;}
 public record Choice(String icon,String title,String detail,GuardianElement hudElement,long inventoryHash){
  public Choice(String icon,String title,String detail){this(icon,title,detail,null,0);}
  public Choice(String icon,String title,String detail,GuardianElement hudElement){this(icon,title,detail,hudElement,0);}
 }
 private static final Choice EMPTY_CHOICE=new Choice("","","");
 private static int selected(SkillLoadoutPacket p,int slot){
  if(p==null)return 0;
  return switch(slot){
   case 0->p.superType();case 1->p.classAbility();case 2->p.jump();case 3->p.melee();default->p.grenade();
  };
 }
 private record Tile(int slot,int choice,int x,int y,int size,Choice data){}
 // F815 fixed-position row144 and F812/8, before animated F812/9 translation/scale.
 // Coordinates retain the original centred 1920x1080 layout.
 private static final float[][] SUPER_ORIGINS={{199.5f,557},{289.5f,647},{379.5f,557},{109.5f,557},{469.5f,557}};
 private NativeSubclassTransitions.Layout superDefinition;
 private NativeSubclassTransitions.Instance superMotion,superFade;
 private final int[][] superProperties=new int[5][4];
 private int superParentAlpha,superIconAlpha,superMarkerAlpha;
 private NativeSubclassTransitions.Layout socketDefinition;
 private final NativeSubclassTransitions.Instance[] socketMotion=new NativeSubclassTransitions.Instance[13];
 private final int[] socketPages=new int[13];
 private int socketAlpha,socketScaleX,socketScaleY,socketUnderline;
 private final List<Tile> tiles=new ArrayList<>();private int expanded=-1;private InspectTheme theme;
 private GuardianLoadout shownLoadout;
 private List<Integer> displayedStats;
 private GuardianClass menuClass;
 private GuardianElement menuElement;
 private List<GuardianSkillDefinitions.Entry> aspects=List.of(),fragments=List.of();
 private int trayLeft,trayTop,trayWidth,trayHeight;
 private int selectionPage,selectionPages=1;
 private List<GuardianSkillDefinitions.Entry> passiveOptions(int slot){return slot<7?aspects:fragments;}
 private IkoraLearningClient.Status learning(Tile tile){
  if(tile.slot>=13||tile.choice<0||menuElement.previewOnly()&&tile.slot<5)return null;
  return tile.slot<5?IkoraLearningClient.choice(menuClass.getSerializedName(),menuElement,tile.slot,tile.choice)
      :IkoraLearningClient.status(menuClass.getSerializedName(),menuElement,tile.slot<7?"aspect":"fragment",
          passiveOptions(tile.slot).get(tile.choice).inventoryHash());
 }
 private static List<GuardianSkillDefinitions.Entry> definitions(GuardianClass kind,GuardianElement element,String category){
  return GuardianSkillDefinitions.entries().stream().filter(e->e.guardianClass()==kind&&e.element()==element&&e.category().equals(category))
      .sorted(Comparator.comparingLong(GuardianSkillDefinitions.Entry::inventoryHash)).toList();
 }
 private static boolean inside(int x,int y,int left,int top,int width,int height){
  return x>=left&&x<left+width&&y>=top&&y<top+height;
 }
 private static boolean contains(Tile tile,int x,int y){
  if(!inside(x,y,tile.x,tile.y,tile.size,tile.size))return false;
  return tile.slot!=0||Math.abs(2*x-2*tile.x-tile.size)+Math.abs(2*y-2*tile.y-tile.size)<=tile.size;
 }
 private static long passiveSelection(GuardianLoadout state,int slot){
  if(state==null)return 0;
  if(slot<7)return state.aspects().get(slot-5);
  return slot-7<state.fragments().size()?state.fragments().get(slot-7):0;
 }

 private boolean requestedState;
 static Component branchTitle(GuardianClass kind,GuardianElement element){return Component.literal(GuardianSkillIcons.pageHeader(kind,element).title());}
 private final GuardianElement inspected;
 private net.minecraft.client.gui.components.Button equip;
 private final Screen parent;
 private NativeSubclassScene.Display nativeScene=new NativeSubclassScene.Display();
 public GuardianSkillScreen(){this(null);}
 public GuardianSkillScreen(Screen parent){this(parent,null);}
 public GuardianSkillScreen(Screen parent,GuardianElement inspected){super(Component.literal("守护者技能"));this.parent=parent;this.inspected=inspected;}
 @Override protected void init(){
  if(nativeScene==null)nativeScene=new NativeSubclassScene.Display();
  if(!requestedState){GuardianSkillClient.query();requestedState=true;}
  theme=new InspectTheme(width,height);
  displayedStats=com.atlanticpho.destiny2mod.armor.ArmorEquipment.stats(minecraft.player);
  NativeGuiBackdrop.prepare();
  NativeSubclassScene.prepareViewport();
  if(inspected!=null){
   equip=addRenderableWidget(theme.button(inspected==GuardianElement.PRISMATIC?"装备棱镜配装":"装备此分支",22,70,83,17,b->
       NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,inspected.ordinal()))));
  }
 }
 @Override public void tick(){
  if(nativeScene!=null&&nativeScene.exitComplete(System.nanoTime())){minecraft.setScreen(parent);return;}
  displayedStats=com.atlanticpho.destiny2mod.armor.ArmorEquipment.stats(minecraft.player);
 }
 @Override public void onClose(){nativeScene.requestExit(System.nanoTime());}
 @Override public void removed(){nativeScene.close();nativeScene=null;super.removed();}
 public static Choice[] choices(int slot,GuardianClass kind){
  boolean t=kind==GuardianClass.TITAN,h=kind==GuardianClass.HUNTER;
  return switch(slot){
   case 0->t?new Choice[]{new Choice("fists_of_havoc","浩劫之拳",""),new Choice("thundercrash","雷霆冲击","")}:h?new Choice[]{new Choice("arc_staff","电弧法杖","")}:new Choice[]{new Choice("stormtrance","雷霆万钧","")};
   case 1->t?new Choice[]{new Choice("towering_barricade","巍峨屏障",""),new Choice("rally_barricade","集结屏障",""),new Choice("thruster","推进器","")}:h?new Choice[]{new Choice("marksman_dodge","神射手闪身",""),new Choice("gambler_dodge","赌徒闪身","")}:new Choice[]{new Choice("healing_rift","治愈裂痕",""),new Choice("empowering_rift","强能裂痕","")};
   case 2->t?new Choice[]{new Choice("catapult_lift","弹射跃升","")}:h?new Choice[]{new Choice("high_jump","二段跳",""),new Choice("strafe_jump","二段控制",""),new Choice("triple_jump","三段跳",""),new Choice("blink","瞬移","")}:new Choice[]{new Choice("burst_glide","爆发滑翔","")};
   case 3->t?new Choice[]{new Choice("seismic_strike","地震打击",""),new Choice("thunderclap","雷霆一击",""),new Choice("ballistic_slam","弹道猛击","")}:h?new Choice[]{new Choice("combination_blow","组合打击","")}:new Choice[]{new Choice("ball_lightning","球形闪电",""),new Choice("chain_lightning","连锁闪电","")};
   default->h?new Choice[]{new Choice("pulse_grenade","脉冲手雷",""),new Choice("flashbang_grenade","闪光手雷",""),new Choice("lightning_grenade","闪电手雷",""),new Choice("storm_grenade","风暴手雷",""),new Choice("skip_grenade","弹跳手雷","")}:new Choice[]{new Choice("pulse_grenade","脉冲手雷",""),new Choice("flashbang_grenade","闪光手雷",""),new Choice("lightning_grenade","闪电手雷",""),new Choice("storm_grenade","风暴手雷","")};
  };
 }
 public static Choice[] choices(int slot,GuardianClass kind,GuardianElement element){
  var choices=choices(slot,kind,element,GuardianSkillIcons::icon);
  for(int i=0;i<choices.length;i++)choices[i]=GuardianSkillIcons.describeChoice(choices[i]);
  return choices;
 }
 public static Choice[] choices(int slot,GuardianClass kind,GuardianElement element,java.util.function.LongFunction<String> iconOf){
  if(element.previewOnly())return GuardianBranchPreview.options(kind,element,slot).stream()
      .map(o->new Choice(iconOf.apply(o.inventoryHash()),o.name(),"",o.hudElement(),o.inventoryHash())).toArray(Choice[]::new);
  if(slot==2)return GuardianMobility.options(kind,element).stream()
      .map(o->new Choice(iconOf.apply(o.inventoryHash()),o.title(),"",null,o.inventoryHash())).toArray(Choice[]::new);
  if(slot==1){
   var classes=NativeClassAnimations.options(kind,element);
   if(!classes.isEmpty()){
    var selected=new Choice[classes.size()];
    for(int i=0;i<selected.length;i++){
     var option=classes.get(i);
     if(option.entry()==null)selected[i]=legacyChoice(kind,element,slot,option.title(),iconOf);
     else selected[i]=new Choice(iconOf.apply(option.entry().inventoryHash()),option.title(),"",null,option.entry().inventoryHash());
    }
    return selected;
   }
  }else if(slot==4){
   var grenades=NativeGrenadeAnimations.options(kind,element);
   if(!grenades.isEmpty())return grenades.stream()
    .map(e->new Choice(iconOf.apply(e.inventoryHash()),e.nameZh(),"",null,e.inventoryHash())).toArray(Choice[]::new);
  }else if(slot==3){
   var imported=NativeMeleeAnimations.options(kind,element);
   if(!imported.isEmpty())return imported.stream()
    .map(e->new Choice(iconOf.apply(e.inventoryHash()),e.title(),"",null,e.inventoryHash())).toArray(Choice[]::new);
  }else if(slot==0){
   var supers=NativeSuperAnimations.options(kind,element);
   if(!supers.isEmpty()){
    var legacy=NativeSuperAnimations.offset(kind,element)>0?legacyChoices(slot,kind,element,iconOf):null;
    int at=legacy==null?0:legacy.length;
    var all=new Choice[at+supers.size()];
    if(legacy!=null)System.arraycopy(legacy,0,all,0,at);
    for(var entry:supers)all[at++]=new Choice(iconOf.apply(entry.inventoryHash()),entry.title(),"",null,entry.inventoryHash());
    return all;
   }
  }
  if(element==GuardianElement.ARC||kind==GuardianClass.HUNTER&&slot==1)return legacyChoices(slot,kind,element,iconOf);
  return new Choice[0];
 }
 private static Choice[] legacyChoices(int slot,GuardianClass kind,GuardianElement element,java.util.function.LongFunction<String> iconOf){
  var choices=choices(slot,kind);
  for(int i=0;i<choices.length;i++){
   var choice=choices[i];
   String name=choice.title().equals("神射手闪身")?"射手闪身":choice.title();
   choices[i]=legacyChoice(kind,element,slot,name,iconOf);
  }
  return choices;
 }
 private static Choice legacyChoice(GuardianClass kind,GuardianElement element,int slot,String name,java.util.function.LongFunction<String> iconOf){
  long hash=0;
  for(var e:GuardianSkillDefinitions.entries()){
   if(e.guardianClass()==kind&&e.element()==element&&e.category().equals(GuardianBranchPreview.SLOTS.get(slot))&&e.nameZh().equals(name)){
    hash=e.inventoryHash();break;
   }
  }
  return new Choice(iconOf.apply(hash),name,"",null,hash);
 }
 private static void nativeText(GuiGraphics g,String text,String role,float x,float y,int color){
  var face=GuardianSkillIcons.tooltipFont(role);
  if(face==null)return;
  g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);
  g.drawString(net.minecraft.client.Minecraft.getInstance().font,
      Component.literal(text).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(face)),Math.round(x),Math.round(y+nativeBaseline(role)),color,false);
  g.pose().popPose();
 }
 private static void superFrame(GuiGraphics g,int cx,int cy){
  // Native 1541/1542/1543 quadrant mirrors are baked into the resource version, not GUI transforms.
  g.pose().pushPose();g.pose().translate(cx,cy,0);g.pose().scale(1/3f,1/3f,1);
  // 80A9F815 local128 owns the frame opacity. Its 39DB230C settled value is .1;
  // local130's own opacity1 must not discard that parent multiplier.
  pageImage(g,"super_frame",-202,-202,404,404,0xffffff,.1f);
  g.pose().popPose();
 }
 private void prepareSuperMotion(){
  var definition=GuardianSkillIcons.transition("80A9F815");
  if(superDefinition==definition)return;
  superDefinition=definition;superMotion=definition.instance();
  var item=GuardianSkillIcons.transition("80A9F812");superFade=item.instance();
  for(int i=0;i<superProperties.length;i++){
   int node=19+21*i;
   superProperties[i][0]=definition.index(node,NativeSubclassTransitions.X);
   superProperties[i][1]=definition.index(node,NativeSubclassTransitions.Y);
   superProperties[i][2]=definition.index(node,NativeSubclassTransitions.SCALE_X);
   superProperties[i][3]=definition.index(node,NativeSubclassTransitions.SCALE_Y);
  }
  superParentAlpha=definition.index(142,NativeSubclassTransitions.ALPHA);
  superIconAlpha=item.index(15,NativeSubclassTransitions.ALPHA);
  superMarkerAlpha=item.index(19,NativeSubclassTransitions.ALPHA);
 }
 private void superChoices(GuiGraphics g,Choice[] choices,int selected,int mouseX,int mouseY){
  prepareSuperMotion();
  // MC adapter: the visible menu supplies its monotonic millisecond clock. Source
  // B46400 stores delta*1000; the original game's global pause gates are not imported.
  double now=net.minecraft.Util.getMillis();
  superMotion.update(expanded==0,now);superFade.update(expanded==0,now);
  float parentAlpha=superMotion.value(superParentAlpha);
  for(int i=0;i<choices.length&&i<SUPER_ORIGINS.length;i++){
   var slots=superProperties[i];float sx=superMotion.value(slots[2]),sy=superMotion.value(slots[3]);
   float cx=SUPER_ORIGINS[i][0]+1080*superMotion.value(slots[0]);
   float cy=SUPER_ORIGINS[i][1]+1080*superMotion.value(slots[1]);
   float alpha=parentAlpha*superFade.value(superIconAlpha);
   if(alpha>0){
    int size=Math.round(180*sx/3);
    var option=new Tile(0,i,Math.round((cx-90*sx)/3),Math.round((cy-90*sy)/3),size,choices[i]);
    superTile(g,option,selected==i,expanded==0&&contains(option,mouseX,mouseY),alpha);
    if(expanded==0)tiles.add(option);
   }
   float markerAlpha=parentAlpha*superFade.value(superMarkerAlpha);
   if(markerAlpha>0){
    // F812/18 is a 127px square rotated45; its geometric centre differs from
    // the180px icon centre by127/sqrt(2)-90 before the animated parent scale.
    g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);
    g.pose().translate(cx,cy+(127/Math.sqrt(2)-90)*sy,0);
    g.pose().scale(sx,sy,1);g.pose().mulPose(Axis.ZP.rotationDegrees(45));
    g.pose().translate(-63.5f,-63.5f,0);pageImage(g,"tooltip_solid",0,0,127,127,0xffffff,markerAlpha);g.pose().popPose();
   }
  }
 }
 private static void pageSkill(GuiGraphics g,Choice choice,int x,int y,int size,boolean elementBadge){
  pageSkill(g,choice,x,y,size,elementBadge,1);
 }
 private static void pageSkill(GuiGraphics g,Choice choice,int x,int y,int size,boolean elementBadge,float alpha){
  if(elementBadge)RenderSystem.setShaderColor(1,1,1,alpha);
  AbilityClient.icon(g,choice.icon(),x,y,size);
  if(elementBadge&&choice.hudElement()!=null){
   int badge=Math.round(size*50/96f);
   pageImage(g,"element_"+choice.hudElement().getSerializedName(),x,y,badge,badge,0xffffff,alpha);
  }
  if(elementBadge)RenderSystem.setShaderColor(1,1,1,1);
 }
 private void superTile(GuiGraphics g,Tile tile,boolean selected,boolean hover){
  superTile(g,tile,selected,hover,1);
 }
 private void superTile(GuiGraphics g,Tile tile,boolean selected,boolean hover,float alpha){
   boolean unavailable=false;
   if(tile.choice>=0&&!menuElement.previewOnly()){
    var status=learning(tile);unavailable=status==null||!status.learned();
   }
   // 80A9F812/21 supplies the disabled tint; this template has no central lock bitmap.
   float tint=unavailable?138/255f:1;
   RenderSystem.setShaderColor(tint,tint,tint,alpha);
  pageSkill(g,tile.data,tile.x,tile.y,tile.size,false);
   RenderSystem.setShaderColor(1,1,1,1);
   if(tile.choice>=0||selected||hover){
    int shade=unavailable?0x8a8a8a:0xffffff;
    int side=tile.choice<0?240:127;float scale=tile.size/(tile.choice<0?340f:180f);
    g.pose().pushPose();g.pose().translate(tile.x+tile.size*.5f,tile.y+tile.size*.5f,0);
    g.pose().scale(scale,scale,1);g.pose().mulPose(Axis.ZP.rotationDegrees(45));
    g.pose().translate(-side*.5f,-side*.5f,0);
    // Expanded choice17 is the original always-visible 3px frame, independently of focus.
    if(tile.choice>=0)pageFrame(g,side,side,3,alpha,shade);
    if(selected||hover){
     pageImage(g,"tooltip_solid",0,0,side,side,shade,.23f*alpha);
     pageFrame(g,side,side,1,alpha,shade);
     g.pose().translate(-4,-4,0);pageFrame(g,side+8,side+8,2,.8f*alpha,shade);g.pose().translate(4,4,0);
    }
    g.pose().popPose();
  }
 }
  /** D6AF778D87CC706A / 82D010 emits eight edge/corner quads. All three source
   * textures are 80A9F497, so adjoining white pieces can be submitted as four strips. */
  private static void pageFrame(GuiGraphics g,int width,int height,int border,float alpha){pageFrame(g,width,height,border,alpha,0xffffff);}
  private static void pageFrame(GuiGraphics g,int width,int height,int border,float alpha,int rgb){
   pageImage(g,"tooltip_solid",0,0,width,border,rgb,alpha);
   pageImage(g,"tooltip_solid",0,height-border,width,border,rgb,alpha);
   pageImage(g,"tooltip_solid",0,border,border,height-2*border,rgb,alpha);
   pageImage(g,"tooltip_solid",width-border,border,border,height-2*border,rgb,alpha);
  }
 /** 80A9F816/284..289: the caller supplies the native expression's resulting mark count. */
 private static void candidateMarks(GuiGraphics g,int x,int y,int markCount,int columns){
  g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(1/3f,1/3f,1);
  // Source2568 admits two rows of the Source2565 column count.
  for(int i=0;i<Math.min(markCount,columns*2);i++)
   pageImage(g,"tooltip_solid",2+(i%columns)*12,108+(i/columns)*12,10,10,0xffffff,.25f);
  g.pose().popPose();
 }
 private void tile(GuiGraphics g,Tile tile,boolean selected,boolean hover){
  tile(g,tile,selected,hover,1,true);
 }
 private void tile(GuiGraphics g,Tile tile,boolean selected,boolean hover,float alpha,boolean interactive){
   // 80C0E4A3 adds this .4 layer behind the equipped slot, not behind tray choices.
   if(tile.choice<0)pageImage(g,"slot_glow",tile.x,tile.y,tile.size,tile.size,0xffffff,.4f*alpha);
   if(tile.data!=null)pageSkill(g,tile.data,tile.x,tile.y,tile.size,true,alpha);
   g.pose().pushPose();g.pose().translate(tile.x,tile.y,0);g.pose().scale(tile.size/96f,tile.size/96f,1);
   // 80A9F4CA focus terminal values, overridden by 80A9F68E/5 to a 3px inner frame.
   if(selected||hover){
    pageImage(g,"tooltip_solid",0,0,96,96,0xffffff,.23f*alpha);
    pageFrame(g,96,96,3,alpha);g.pose().translate(-4,-4,0);pageFrame(g,104,104,2,.8f*alpha);g.pose().translate(4,4,0);
   }
  if(tile.choice>=0&&(!menuElement.previewOnly()||tile.slot>=5)){
   var status=learning(tile);
   if(status==null||!status.learned()){
     // Original item_widget/60..65: the locked mask is inset 3px; lock is right3/bottom5.
     // MOD learning ownership supplies the disabled state; its artwork and geometry are native.
     pageImage(g,"locked_mask",3,3,90,90,0x000000,.9f*alpha);
     pageImage(g,"lock",69,67,24,24,0xffffff,alpha);
   }
  }
   g.pose().popPose();
  if(interactive)tiles.add(tile);
 }
 private void socketTrays(GuiGraphics g,GuardianLoadout configuration,SkillLoadoutPacket skills,int mouseX,int mouseY){
  var definition=GuardianSkillIcons.transition("80A9F816");
  if(socketDefinition!=definition){
   socketDefinition=definition;Arrays.fill(socketMotion,null);Arrays.fill(socketPages,0);
   socketAlpha=definition.index(297,NativeSubclassTransitions.ALPHA);
   socketScaleX=definition.index(297,NativeSubclassTransitions.SCALE_X);
   socketScaleY=definition.index(297,NativeSubclassTransitions.SCALE_Y);
   socketUnderline=definition.index(292,NativeSubclassTransitions.ALPHA);
  }
  int baseCount=tiles.size();double now=net.minecraft.Util.getMillis();
  for(int b=0;b<baseCount;b++){
   var base=tiles.get(b);int slot=base.slot;if(slot<=0||slot>=13||base.choice>=0)continue;
   var motion=socketMotion[slot];if(motion==null)socketMotion[slot]=motion=definition.instance();
   boolean active=expanded==slot;motion.update(active,now);
   float underline=motion.value(socketUnderline);
   if(underline>0){g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);pageImage(g,"tooltip_solid",base.x*3,base.y*3+103,96,6,0xffffff,underline);g.pose().popPose();}
   if(!active&&!motion.running())continue;
   float alpha=motion.value(socketAlpha),sx=motion.value(socketScaleX),sy=motion.value(socketScaleY);
   if(alpha<=0||sx<=0||sy<=0)continue;
   var options=slot<5?GuardianSkillIcons.choices(menuClass,menuElement,slot):null;
   var passive=slot<5?List.<GuardianSkillDefinitions.Entry>of():passiveOptions(slot);
   int count=options==null?passive.size():options.length,columns=slot<7?4:7,pageSize=columns*2;
   int pages=Math.max(1,(count+pageSize-1)/pageSize);
   if(active)socketPages[slot]=Math.clamp(selectionPage,0,pages-1);
   int pageIndex=Math.min(socketPages[slot],pages-1);
   // F816/297 pivot(0,96), position(-210,11); child315+319 starts at(0,105).
   float originX=base.x-70,originY=base.y+107/3f;
   float trayY=originY+3*sy;
   NativeGuiBackdrop.draw(g,originX,trayY,(slot<5?410:slot<7?411:726)/3f*sx,67*sy);
   for(int i=pageIndex*pageSize;i<Math.min(count,(pageIndex+1)*pageSize);i++){
    int n=i-pageIndex*pageSize;
    int left=Math.round(originX+n%columns*35*sx),top=Math.round(trayY+n/columns*35*sy),size=Math.round(32*sx);
    var entry=options==null?passive.get(i):null;
    var data=entry==null?options[i]:GuardianSkillIcons.passive(entry.inventoryHash());
    boolean chosen=entry==null?selected(skills,slot)==i:entry.inventoryHash()==passiveSelection(configuration,slot);
    var candidate=new Tile(slot,i,left,top,size,data);
    tile(g,candidate,chosen,active&&contains(candidate,mouseX,mouseY),alpha,active);
    pageImage(g,"choice_frame",left,top,Math.round(35*sx),Math.round(35*sy),0xffffff,.3f*alpha);
   }
   if(pages>1){
    g.pose().pushPose();g.pose().translate(originX,originY,0);g.pose().scale(sx/3f,sy/3f,1);
    int parentWidth=slot<7?524:837;
    for(int i=0;i<pages;i++)pageImage(g,"tooltip_solid",-57+(parentWidth-pages*35)/2+i*35,216,30,3,0xffffff,(i==pageIndex?1:.3f)*alpha);
    g.pose().popPose();
   }
  }
 }
 private void section(GuiGraphics g,String key,int x,int y,int width){
  nativeText(g,GuardianSkillIcons.pageLabel(key),"category",x,y-2,0xffffffff);
  g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);
  pageImage(g,"tooltip_solid",x,y+34,width,3,0xffffff,.5f);g.pose().popPose();
 }
 private final NativeSkillTooltip tooltip=new NativeSkillTooltip();
 @Override public void render(GuiGraphics g,int mx,int my,float partial){
  shownLoadout=GuardianSkillClient.elementalLoadout;
  var kind=shownLoadout==null?minecraft.player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()):shownLoadout.guardianClass();
  var branch=inspected==null?GuardianSkillClient.element():inspected;
  boolean equipped=shownLoadout!=null&&shownLoadout.element()==branch;
  if(equip!=null)equip.visible=!equipped;
  var saved=GuardianSkillClient.branch(kind,branch);
  var p=saved==null?null:saved.skills();
  var configuration=saved==null?null:saved.configuration();
  if(menuClass!=kind||menuElement!=branch){
   menuClass=kind;menuElement=branch;expanded=-1;selectionPage=0;
   superDefinition=null;
   socketDefinition=null;
   aspects=definitions(kind,branch,"aspect");fragments=definitions(kind,branch,"fragment");
  }
  var header=GuardianSkillIcons.pageHeader(kind,branch);
  g.fill(0,0,width,height,0xff0d1017);theme.push(g);
  // 2112/2113 select by item.subclass.prism; the ordinary image is not the purple branch image.
  pageImage(g,branch==GuardianElement.PRISMATIC?"background":"background_regular",0,0,640,360,
      branch==GuardianElement.PRISMATIC?0xffffff:header.imageRgb(),1);
  long sceneNow=System.nanoTime();nativeScene.select(kind,branch,sceneNow);nativeScene.draw(g,width,height,mx,my,sceneNow);
  // 80C0E4A3: the centred 1920x1080 canvas, 2122 inset, then native layout margins.
  g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);
  pageImage(g,"grid",-821,98,2222,690,0xffffff,.3f);g.pose().popPose();
  int x=(int)((mx-theme.ox)/theme.scale),y=(int)((my-theme.oy)/theme.scale);tiles.clear();
  // 80C0E4A3/2135: title opacity517=.9; its local font-size1056=66 overrides the style default.
  // 2130 horizontal stack: card107 + margin16, centred in its 160px row.
  var cards=GuardianSkillIcons.characterCards();
  g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);g.pose().translate(47,69.5,0);
  RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
  if(branch==GuardianElement.PRISMATIC)g.blitSprite(cards.prismBackground(),0,0,107,107);
  g.blitSprite(cards.face(kind,branch),0,0,107,107);
  RenderSystem.disableBlend();g.pose().popPose();
  nativeText(g,header.title(),"page_title",170,66,0xe6ffffff);
  nativeText(g,header.subtitle(),"subtitle",170,144,0x80ffffff);
  // 2145 is a bottom-to-top stack. The fifth category replaces its 113px spacer with 195px.
  int branchExtra=branch==GuardianElement.PRISMATIC?82:0;
  int activeHeaderY=289+branchExtra,fragmentHeaderY=532+branchExtra;
  int activeX=Math.round(572/3f),aspectX=Math.round(1097/3f);
  int activeY=Math.round((activeHeaderY+47)/3f),fragmentY=Math.round((fragmentHeaderY+47)/3f);
  int superCenterX=Math.round(289.5f/3),superCenterY=Math.round(384.5f/3);
  var supers=GuardianSkillIcons.choices(kind,branch,0);
  Choice superChoice=supers.length==0?EMPTY_CHOICE:supers[Math.clamp(selected(p,0),0,supers.length-1)];
  superFrame(g,superCenterX,superCenterY);
  var superTile=new Tile(0,-1,Math.round(119.5f/3),Math.round(214.5f/3),Math.round(340/3f),superChoice);
  superTile(g,superTile,false,contains(superTile,x,y));
  tiles.add(superTile);
  // Source header 80A9F7F2: 22px font, 51px box, baseline top -2; white 1x1 bitmap at y34, h3.
  section(g,"abilities",572,activeHeaderY,410);
  section(g,"aspects",1097,activeHeaderY,201);
  section(g,"fragments",572,fragmentHeaderY,726);
  if(branch==GuardianElement.PRISMATIC)section(g,"transcendence",572,176,201);
  // Original viewport backplates stretch with the equipped category, including the navigation row.
  NativeGuiBackdrop.draw(g,572/3f,(activeHeaderY+47)/3f,410/3f,48);
  NativeGuiBackdrop.draw(g,1097/3f,(activeHeaderY+47)/3f,201/3f,48);
  // Fragment viewport456 follows header198's arranged726px width, not transcendence1178:1025.
  NativeGuiBackdrop.draw(g,572/3f,(fragmentHeaderY+47)/3f,726/3f,48);
  if(branch==GuardianElement.PRISMATIC)NativeGuiBackdrop.draw(g,572/3f,223/3f,201/3f,32);
  g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);
  pageImage(g,"tooltip_solid",572,activeHeaderY+47,410,144,0,.3f);
  pageImage(g,"tooltip_solid",1097,activeHeaderY+47,201,144,0,.3f);
  pageImage(g,"tooltip_solid",572,fragmentHeaderY+47,726,144,0,.3f);
  if(branch==GuardianElement.PRISMATIC)pageImage(g,"tooltip_solid",572,223,201,96,0,.3f);
  g.pose().popPose();
  for(int slot=1;slot<5;slot++){
   var options=GuardianSkillIcons.choices(kind,branch,slot);
   var choice=options.length==0?EMPTY_CHOICE:
       options[Math.clamp(selected(p,slot),0,options.length-1)];
   var t=new Tile(slot,-1,activeX+(slot-1)*35,activeY,32,choice);
   tile(g,t,expanded==slot,contains(t,x,y));
   candidateMarks(g,t.x,t.y,options.length,8);
  }
  for(int i=0;i<2;i++){long hash=configuration==null?0:configuration.aspects().get(i);var data=hash==0?GuardianSkillIcons.emptyChoice(kind,branch,false):GuardianSkillIcons.passive(hash);var t=new Tile(5+i,-1,aspectX+i*35,activeY,32,data);tile(g,t,expanded==t.slot,contains(t,x,y));}
  // Source2170 admits aspect socket index0; source1123 subtracts its empty plug.
  // The active row797 instead forwards its full candidate count without subtraction.
  candidateMarks(g,aspectX,activeY,aspects.size(),16);
  int fragmentCapacity=configuration==null?0:GuardianSkillDefinitions.capacity(configuration),fragmentCount=configuration==null?0:configuration.fragments().size();
  // Native465 consumes the fragment category's dynamic socket collection. MC's validated aspect capacity supplies
  // its admitted fragment slots; unused storage entries are not extra locked UI slots.
  for(int i=0;i<fragmentCapacity;i++){long hash=i>=fragmentCount?0:configuration.fragments().get(i);var data=hash==0?GuardianSkillIcons.emptyChoice(kind,branch,true):GuardianSkillIcons.passive(hash);var t=new Tile(7+i,-1,activeX+i*35,fragmentY,32,data);tile(g,t,expanded==t.slot,contains(t,x,y));}
  // Source2151 limits fragment navigation to socket0; source471 excludes the empty plug.
  if(fragmentCapacity>0)candidateMarks(g,activeX,fragmentY,fragments.size(),24);
  var displayChoices=GuardianSkillIcons.displayChoices(kind,branch);
  for(int i=0;i<displayChoices.length;i++){
   var t=new Tile(13+i,-1,activeX+i*35,Math.round(223/3f),32,displayChoices[i]);
   tile(g,t,false,contains(t,x,y));
  }
  Tile base=null;
  boolean overPreviousTray=expanded>=0&&inside(x,y,trayLeft,trayTop,trayWidth,trayHeight);
  trayWidth=trayHeight=0;
  if(!overPreviousTray)for(var tile:tiles){
   if(tile.slot<13&&contains(tile,x,y)){if(expanded!=tile.slot)selectionPage=0;expanded=tile.slot;break;}
  }
  for(var tile:tiles)if(tile.slot==expanded){base=tile;break;}
  if(base!=null&&expanded==0){
   // The native super selector has five authored diamond positions, separate from the ordinary socket grid.
   // Server choice indices remain stable. The fully admitted Prismatic Hunter order
   // matches the source initial-item priority + PlugItems index; other native state priorities are not imported.
   selectionPages=1;
   trayLeft=Math.round(3.5f/3);trayTop=Math.round(407/3f);trayWidth=Math.round(572/3f);trayHeight=126;
   boolean traversing=contains(base,x,y)||inside(x,y,trayLeft,base.y+base.size/2,trayWidth,trayTop+trayHeight-base.y-base.size/2);
   if(!traversing){expanded=-1;trayWidth=trayHeight=0;}
  }else if(base!=null){
   var options=expanded<5?GuardianSkillIcons.choices(kind,branch,expanded):null;
   var passive=expanded<5?List.<GuardianSkillDefinitions.Entry>of():passiveOptions(expanded);
   int count=options==null?passive.size():options.length;
   if(expanded>=7&&configuration!=null&&expanded-7>=fragmentCapacity)count=0;
   int columns=expanded<7?4:7,rows=2,step=35,pageSize=columns*rows;
   selectionPages=Math.max(1,(count+pageSize-1)/pageSize);
   selectionPage=Math.clamp(selectionPage,0,selectionPages-1);
   // Native socket-menu 297 -> 315 -> 319: -210px x, (11+105)px y, 105px cells.
   int bx=base.x-70,by=base.y+Math.round(116/3f);
   int top=Math.min(by,base.y),bottom=Math.max(by+rows*step,base.y+base.size);
   boolean traversing=inside(x,y,Math.min(base.x,bx)-2,top-2,
       Math.max(base.x+base.size,bx+columns*step)-Math.min(base.x,bx)+4,bottom-top+4);
   if(!traversing)expanded=-1;
   else if(count>0){
    trayLeft=bx-2;trayTop=by-2;trayWidth=columns*step+2;trayHeight=rows*step+2;
   }
  }
  socketTrays(g,configuration,p,x,y);
  superChoices(g,supers,p==null?-1:selected(p,0),x,y);
  // 2224/2226 autoheight204 (six32px rows +12px spacer), bottom inset−20.
  // Plain transform parents preserve1307 x217 and1334 x263; they do not centre these children.
  int statRow=0;
  for(var stat:com.atlanticpho.destiny2mod.armor.ArmorStat.DISPLAY_ORDER){
   int statY=788+statRow*32;
   g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);
   RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor(1,1,1,.6f);
   GuardianUi.statIcon(g,stat,252,statY,30);
   RenderSystem.setShaderColor(1,1,1,1);RenderSystem.disableBlend();g.pose().popPose();
   nativeText(g,Integer.toString(displayedStats.get(stat.ordinal())),"stat",298,statY+1,0x66ffffff);
   statRow++;
  }
  Tile hover=null;for(var t:tiles)if(contains(t,x,y))hover=t;
  if(hover!=null&&hover.data!=null)tooltip.render(g,theme,width,height,mx,my,menuClass,menuElement,GuardianSkillIcons.tooltip(hover.data.inventoryHash()));
  else tooltip.hide();
  theme.pop(g);super.render(g,mx,my,partial);
 }
 @Override public boolean mouseClicked(double mx,double my,int button){
  if(super.mouseClicked(mx,my,button))return true;
  if(button!=0||theme==null||shownLoadout==null)return false;
  int x=(int)((mx-theme.ox)/theme.scale),y=(int)((my-theme.oy)/theme.scale);
  for(int i=tiles.size()-1;i>=0;i--){
   var t=tiles.get(i);
   if(!contains(t,x,y))continue;
   if(t.slot>=13)return true;
   if(t.choice<0){if(expanded!=t.slot)selectionPage=0;expanded=t.slot;return true;}
   if(menuElement!=shownLoadout.element()||!shownLoadout.equals(GuardianSkillClient.elementalLoadout))return true;
   if(!menuElement.previewOnly()||t.slot>=5){
    var status=learning(t);
    boolean removing=t.slot>=5&&passiveSelection(shownLoadout,t.slot)==passiveOptions(t.slot).get(t.choice).inventoryHash();
    if(!removing&&(status==null||!status.learned()))return true;
   }
   if(t.slot<5)NetworkHandler.sendToServer(new SkillSelectionPacket(shownLoadout,t.slot,t.choice));
   else{
    long hash=passiveOptions(t.slot).get(t.choice).inventoryHash();
    long selected=passiveSelection(shownLoadout,t.slot);
    if(t.slot<7)NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ASPECT,t.slot-5,selected==hash?0:hash));
    else if(hash==selected)NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.FRAGMENT,0,hash));
    else NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.FRAGMENT_SLOT,t.slot-7,hash));
   }
   return true;
  }
  expanded=-1;return true;
 }
 @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical){
  if(theme==null||expanded<=0||selectionPages<=1)return false;
  int x=(int)((mx-theme.ox)/theme.scale),y=(int)((my-theme.oy)/theme.scale);
  if(!inside(x,y,trayLeft,trayTop,trayWidth,trayHeight))return false;
  selectionPage=Math.clamp(selectionPage-(int)Math.signum(vertical),0,selectionPages-1);
  return true;
 }
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial){}
 @Override public boolean isPauseScreen(){return false;}
}
