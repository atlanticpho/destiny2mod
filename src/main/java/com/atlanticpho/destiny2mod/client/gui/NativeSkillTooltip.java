package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import java.util.*;

/** Resource-prepared original tooltip content and the native popup placement history. */
final class NativeSkillTooltip {
 private net.minecraft.client.Minecraft minecraft;
 private net.minecraft.client.gui.Font font;
 private GuardianClass menuClass;
 private GuardianElement menuElement;
 private int popupKind;
 void hide(){tooltipPlacement.hide();popupKind=0;}
 private void selectPopup(int kind){
  // DC9830 keeps DC5BE0 history only for the same popup instance/template.
  if(popupKind!=kind){tooltipPlacement.hide();popupKind=kind;}
 }
 static void pageImage(GuiGraphics g,String role,int x,int y,int width,int height){
  var sprite=GuardianSkillIcons.subclassPage(role);
  if(sprite==null)return;
  RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
  g.blitSprite(sprite,x,y,width,height);
  RenderSystem.disableBlend();
 }
 static void pageImage(GuiGraphics g,String role,int x,int y,int width,int height,int rgb,float alpha){
  RenderSystem.setShaderColor((rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f,alpha);
  pageImage(g,role,x,y,width,height);
  RenderSystem.setShaderColor(1,1,1,1);
 }
 /** MC SheetGlyphInfo.getTop uses baseline 7; the source UIText uses the resolved size. */
 static float nativeBaseline(String role){
  return nativeValue(GuardianSkillIcons.tooltipLayout().getAsJsonObject("fonts").getAsJsonObject(role),"first_baseline")-7;
 }
 private record TooltipLine(net.minecraft.util.FormattedCharSequence text,int x,int y,int color){}
 private record TooltipBlock(List<TooltipLine> lines,int height,net.minecraft.resources.ResourceLocation icon){}
 private GuardianSkillIcons.Tooltip tooltipSource;
 private GuardianSkillIcons.PageHeader branchHeader;
 private GuardianSkillIcons.Tooltip branchSuper,branchSource;
 private boolean preparedBranch;
 private com.google.gson.JsonObject familyDefinition,familyContent;
 private Component familyTitle;
 private List<net.minecraft.util.FormattedCharSequence> familyLines=List.of();
 private int familyHeight;
 private List<TooltipBlock> tooltipBlocks=List.of();
 private int tooltipHeight;
 private final NativeTooltipPlacement tooltipPlacement=new NativeTooltipPlacement();

 static float nativeValue(com.google.gson.JsonObject node,String key){return node.get(key).getAsFloat();}
 private static int sourceRgb(com.google.gson.JsonArray rgba){return rgba.get(0).getAsInt()<<16|rgba.get(1).getAsInt()<<8|rgba.get(2).getAsInt();}
 private int tooltipHeaderColor(GuardianSkillIcons.Tooltip source){
  var title=GuardianSkillIcons.tooltipLayout().getAsJsonObject("title");
  // 26,3 fields4/11 are produced by the item's ordered perk hashes (1975890 -> 86C5A0).
  // Keep the native enum: MC and API element ordinals have different meanings.
  if(source.nativeElement()!=0)return sourceRgb(title.getAsJsonObject("native_element_colours_rgba")
      .getAsJsonArray(Integer.toString(source.nativeElement())));
  return GuardianSkillIcons.pageHeader(menuClass,menuElement).imageRgb();
 }
 private static int nativeElement(GuardianElement element){
  return switch(element){case SOLAR->1;case ARC->2;case VOID->3;case STASIS->5;case STRAND->6;case PRISMATIC->0;};
 }
 private static int branchColor(GuardianElement element,com.google.gson.JsonObject branch,boolean glyph){
  if(element==GuardianElement.PRISMATIC)return sourceRgb(glyph?branch.getAsJsonObject("glyph").getAsJsonArray("prismatic_rgba")
      :branch.getAsJsonArray("prismatic_header_rgba"));
  var palette=glyph?branch.getAsJsonObject("glyph"):GuardianSkillIcons.tooltipLayout().getAsJsonObject("title");
  return sourceRgb(palette.getAsJsonObject("native_element_colours_rgba").getAsJsonArray(Integer.toString(nativeElement(element))));
 }
 /** Native action identities from 193D340/18645A0, bridged to actual MC input consumers. */
 private static net.minecraft.client.KeyMapping tooltipKey(int action){
  var minecraft=net.minecraft.client.Minecraft.getInstance();
  return switch(action){
   case 0x0f->AbilityClient.GRENADE;
   case 0x02->NativeIcarusDashClient.KEY;
   case 0x03->AbilityClient.KEY;
   case 0x15,0x24,0x2a->minecraft.options.keyAttack;
   case 0x10,0x25,0x2b,0x05->minecraft.options.keyUse;
   case 0x17->AbilityClient.MELEE;
   case 0x29->SuperClient.SUPER;
   default->throw new IllegalArgumentException("Unknown native tooltip action "+action);
  };
  
 }
 static Component inputGlyph(net.minecraft.client.KeyMapping key){
  int glyph=inputGlyphCode(key.getKey());
  return glyph==0?key.getTranslatedKeyMessage():Component.literal(Character.toString(glyph));
 }
 static int inputGlyphCode(com.mojang.blaze3d.platform.InputConstants.Key input){
  int code=input.getValue(),glyph=0;
  if(input.getType()==com.mojang.blaze3d.platform.InputConstants.Type.MOUSE&&code>=0&&code<5)glyph=0xeecd+code;
  else if(input.getType()==com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM){
   if(code>=32&&code<=126)glyph=0xee00+code;
   else glyph=switch(code){
    case 256->0xeeda;case 257->0xeea8;case 258->0xeea6;case 259->0xeea5;
    case 260->0xeeb6;case 261->0xeeb9;case 262->0xeeb5;case 263->0xeeb4;
    case 264->0xeeb3;case 265->0xeeb2;case 266->0xeeb8;case 267->0xeebb;
    case 268->0xeeb7;case 269->0xeeba;case 280->0xeea7;case 282->0xeebc;
    case 340->0xeea9;case 341->0xeeab;case 342->0xeead;case 343->0xeeac;
    case 344->0xeeaa;case 345->0xeeb1;case 346->0xeeae;case 347->0xeeaf;default->0;
   };
   if(code==32)glyph=0xeea1;
   if(code>=290&&code<=295)glyph=0xeed4+code-290;
   if(code>=296&&code<=301)glyph=0xeee0+code-296;
  }
  return glyph;
 }
 private Component tooltipSection(GuardianSkillIcons.TooltipSection section){
  var face=GuardianSkillIcons.tooltipFont(section.kind().equals("perk")?"perk_body":section.kind().equals("flavor")?"flavor":"body");
  return styledSection(section,face);
 }
 static Component styledSection(GuardianSkillIcons.TooltipSection section,net.minecraft.resources.ResourceLocation face){
  var result=Component.empty().withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(face));
  for(var run:section.runs()){
   var part=(run.inputAction()>=0?inputGlyph(tooltipKey(run.inputAction())):Component.literal(run.text())).copy();
   if(run.color()!=null)part.withStyle(style->style.withColor(run.color()));
   result.append(part);
  }
  return result;
 }
 /** Original Chinese break opportunities and punctuation rules; glyph advances remain MC's.
  * This runs only when the hovered content changes, keeping the original styled text intact. */
 static List<net.minecraft.util.FormattedCharSequence> tooltipLines(net.minecraft.client.gui.Font font,Component text,int width){
  var rules=GuardianSkillIcons.tooltipLayout().getAsJsonObject("line_breaking");
  String noStart=rules.get("no_start").getAsString(),noEnd=rules.get("no_end").getAsString();
  String blank=rules.get("zero_ink_characters").getAsString();
  var source=net.minecraft.network.chat.SubStringSource.create(text);
  String plain=source.getPlainText();
  float[] advances=new float[plain.length()];int[] cursor={0};
  net.minecraft.util.FormattedCharSequence.composite(source.substring(0,plain.length(),false)).accept((index,style,cp)->{
   if(cp!='\n')advances[cursor[0]]=font.getSplitter().stringWidth(net.minecraft.util.FormattedCharSequence.codepoint(cp,style));
   cursor[0]+=Character.charCount(cp);return true;
  });
  var lines=new ArrayList<net.minecraft.util.FormattedCharSequence>();
  for(int start=0;start<plain.length();){
   int end=start,lastBreak=-1;float advance=0;
   for(int at=start;at<plain.length();){
    int cp=plain.codePointAt(at),next=at+Character.charCount(cp);
    boolean whitespace=(cp=='\n'||blank.indexOf(cp)>=0)&&cp!=0xa0&&cp!=0x202f&&cp!=0x2060;
    if(!whitespace&&advance+advances[at]>width&&at>start){end=lastBreak>start?lastBreak:at;break;}
    advance+=advances[at];end=next;
    if(cp=='\n')break;
    if(cp>=0x2e80){
     int following=next<plain.length()?plain.codePointAt(next):0;
     if(cp!=0x2060&&noEnd.indexOf(cp)<0&&following!=0x2060&&noStart.indexOf(following)<0)lastBreak=next;
    }else if(whitespace||cp==0x2d||cp==0xad)lastBreak=next;
    at=next;
   }
   int visibleEnd=end;
   while(visibleEnd>start&&(plain.codePointBefore(visibleEnd)=='\n'||blank.indexOf(plain.codePointBefore(visibleEnd))>=0))
    visibleEnd-=Character.charCount(plain.codePointBefore(visibleEnd));
   lines.add(net.minecraft.util.FormattedCharSequence.composite(source.substring(start,visibleEnd-start,false)));
   start=end;
  }
  return lines;
 }
    private final java.util.IdentityHashMap<net.minecraft.client.KeyMapping,com.mojang.blaze3d.platform.InputConstants.Key> tooltipKeys=new java.util.IdentityHashMap<>();
    private boolean inputsUnchanged(){
        for(var binding:tooltipKeys.entrySet())if(binding.getKey().getKey()!=binding.getValue())return false;
        return true;
    }
    private void prepareTooltip(GuardianSkillIcons.Tooltip source,boolean branch){
        if(tooltipSource==source&&preparedBranch==branch&&inputsUnchanged())return;
        tooltipKeys.clear();
  var layout=GuardianSkillIcons.tooltipLayout();var body=layout.getAsJsonObject("body");
  int textWidth=Math.round(nativeValue(body,"text_width"));
  var blocks=new ArrayList<TooltipBlock>();
  int height=Math.round(nativeValue(layout.getAsJsonObject(branch?"branch":"title"),"height"));
  if(source.preview()!=null)height+=Math.round(nativeValue(layout.getAsJsonObject("preview"),"height"));
  for(var section:source.sections()){
   if(section.runs().isEmpty())continue;
            for(var run:section.runs())if(run.inputAction()>=0){
                var binding=tooltipKey(run.inputAction());tooltipKeys.put(binding,binding.getKey());
            }
   boolean perk=section.kind().equals("perk"),flavor=section.kind().equals("flavor");
   var role=perk?"perk_body":flavor?"flavor":"body";
   var geometry=layout.getAsJsonObject(perk?"perk":flavor?"flavor":"body");
   var metrics=layout.getAsJsonObject("fonts").getAsJsonObject(role);
   int advance=Math.round(nativeValue(metrics,"line_advance"));
   var wrapped=tooltipLines(font,tooltipSection(section),perk?Math.round(nativeValue(geometry,"text_width")):textWidth);
   var lines=new ArrayList<TooltipLine>();int lineY=Math.round(nativeValue(geometry,perk?"text_top":"text_top_adjust"));
   int lineX=Math.round(nativeValue(geometry,perk?"text_left":"left_padding"));
   int alpha=Math.round(nativeValue(flavor?geometry:body,"text_alpha")*255)<<24;
   for(var line:wrapped){lines.add(new TooltipLine(line,lineX,lineY+Math.round(nativeBaseline(role)),alpha|0xffffff));lineY+=advance;}
   int blockHeight=perk?Math.max(Math.round(nativeValue(geometry,"row_minimum_height")),lineY+Math.round(nativeValue(geometry,"body_bottom_padding")+nativeValue(geometry,"text_bottom_padding")))
       :Math.max(Math.round(nativeValue(geometry,"minimum_description_height")),lineY+Math.round(nativeValue(geometry,"bottom_padding")));
   blocks.add(new TooltipBlock(List.copyOf(lines),blockHeight,section.icon()));height+=blockHeight;
  }
  tooltipBlocks=List.copyOf(blocks);tooltipHeight=height;tooltipSource=source;preparedBranch=branch;
 }
 void render(GuiGraphics g,InspectTheme theme,int viewportWidth,int viewportHeight,float mouseX,float mouseY,
             GuardianClass kind,GuardianElement element,GuardianSkillIcons.Tooltip source){
  renderContent(g,theme,viewportWidth,viewportHeight,mouseX,mouseY,kind,element,source,false);
 }
 /** The item popup uses its branch's own flavor and perk records.
  * MC supplies the selected super identity; it does not substitute a skill popup or authored help text. */
 void renderBranch(GuiGraphics g,InspectTheme theme,int viewportWidth,int viewportHeight,float mouseX,float mouseY,
                   GuardianClass kind,GuardianElement element,long selectedSuperHash){
  var header=GuardianSkillIcons.pageHeader(kind,element);
  var selectedSuper=GuardianSkillIcons.tooltip(selectedSuperHash);
  if(header!=branchHeader||selectedSuper!=branchSuper){
   var sections=new ArrayList<GuardianSkillIcons.TooltipSection>();
   if(!header.description().isBlank())sections.add(new GuardianSkillIcons.TooltipSection("flavor","",header.description(),
       List.of(new GuardianSkillIcons.TooltipRun(header.description(),-1,null)),null));
   var perk=header.superPerks().get(selectedSuperHash);
   if(perk!=null)sections.add(perk);
   branchSource=new GuardianSkillIcons.Tooltip(header.title(),header.subtitle(),"",header.description(),List.copyOf(sections),
       selectedSuper==null?null:selectedSuper.preview(),0);
   branchHeader=header;branchSuper=selectedSuper;
  }
  renderContent(g,theme,viewportWidth,viewportHeight,mouseX,mouseY,kind,element,branchSource,true);
 }
 /** 80C0E330 is a family-switch help popup, with its own original template and text. */
 void renderFamily(GuiGraphics g,InspectTheme theme,int viewportWidth,int viewportHeight,float mouseX,float mouseY,boolean toPrismatic){
  minecraft=net.minecraft.client.Minecraft.getInstance();font=minecraft.font;
  selectPopup(3);
  var layout=GuardianSkillIcons.tooltipLayout();var family=layout.getAsJsonObject("family");
  var header=family.getAsJsonObject("header");var body=family.getAsJsonObject("body");
  var content=family.getAsJsonObject(toPrismatic?"to_prismatic":"to_elements");
  String titleRole=header.get("title_font_role").getAsString(),bodyRole=body.get("font_role").getAsString();
  int head=Math.round(nativeValue(header,"height")),advance=Math.round(nativeValue(layout.getAsJsonObject("fonts").getAsJsonObject(bodyRole),"line_advance"));
  if(familyDefinition!=family||familyContent!=content){
   familyTitle=Component.literal(content.get("title").getAsString()).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(GuardianSkillIcons.tooltipFont(titleRole)));
   var text=Component.literal(content.get("body").getAsString()).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(GuardianSkillIcons.tooltipFont(bodyRole)));
   familyLines=tooltipLines(font,text,Math.round(nativeValue(body,"text_width")));
   familyHeight=head+Math.max(Math.round(nativeValue(body,"minimum_description_height")),
       Math.round(nativeValue(body,"text_top_adjust")+familyLines.size()*advance+nativeValue(body,"bottom_padding")));
   familyDefinition=family;familyContent=content;
  }
  int width=Math.round(nativeValue(family,"width"));
  begin(g,theme,viewportWidth,viewportHeight,mouseX,mouseY,width,familyHeight);
  pageImage(g,"tooltip_solid",0,0,width,Math.round(nativeValue(header,"stripe_height")),sourceRgb(header.getAsJsonArray("stripe_rgba")),nativeValue(header,"stripe_alpha"));
  pageImage(g,"tooltip_solid",0,Math.round(nativeValue(header,"title_background_y")),width,Math.round(nativeValue(header,"title_background_height")),
      sourceRgb(header.getAsJsonArray("title_background_rgba")),nativeValue(header,"title_background_alpha"));
  pageImage(g,"tooltip_solid",0,Math.round(nativeValue(header,"bottom_background_y")),width,Math.round(nativeValue(header,"bottom_background_height")),
      sourceRgb(header.getAsJsonArray("bottom_background_rgba")),nativeValue(header,"bottom_background_alpha"));
  var box=header.getAsJsonObject("title_text_box");
  g.drawString(font,familyTitle,Math.round(nativeValue(box,"x")),Math.round(nativeValue(box,"y")+nativeBaseline(titleRole)),
      Math.round(nativeValue(header,"title_alpha")*255)<<24|0xffffff,false);
  pageImage(g,"tooltip_solid",0,head,width,familyHeight-head,sourceRgb(body.getAsJsonArray("constant_tint_rgba")),nativeValue(body,"alpha"));
  int y=head+Math.round(nativeValue(body,"text_top_adjust")+nativeBaseline(bodyRole));
  for(var line:familyLines){
   g.drawString(font,line,Math.round(nativeValue(body,"left_padding")),y,Math.round(nativeValue(body,"text_alpha")*255)<<24|0xffffff,false);y+=advance;
  }
  g.pose().popPose();
 }
 private void begin(GuiGraphics g,InspectTheme theme,int viewportWidth,int viewportHeight,float mouseX,float mouseY,int width,int height){
  begin(g,theme,viewportWidth,viewportHeight,mouseX,mouseY,width,height,tooltipPlacement,GuardianSkillIcons.tooltipPlacement());
 }
 static void begin(GuiGraphics g,InspectTheme theme,int viewportWidth,int viewportHeight,float mouseX,float mouseY,int width,int height,NativeTooltipPlacement placement,NativeTooltipPlacement.Rules rules){
  // Absolute viewport coordinates; translate back to the centred inspection canvas only for drawing.
  float viewportScale=3/theme.scale;
  placement.place(rules,mouseX*viewportScale,mouseY*viewportScale,
      viewportWidth*viewportScale,viewportHeight*viewportScale,width,height);
  g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);
  g.pose().translate(placement.x()-theme.ox*viewportScale,placement.y()-theme.oy*viewportScale,0);
 }
 private void renderContent(GuiGraphics g,InspectTheme theme,int viewportWidth,int viewportHeight,float mouseX,float mouseY,
             GuardianClass kind,GuardianElement element,GuardianSkillIcons.Tooltip source,boolean branch){
  minecraft=net.minecraft.client.Minecraft.getInstance();font=minecraft.font;
  menuClass=kind;menuElement=element;
  if(source==null){hide();return;}
  selectPopup(branch?2:1);
  prepareTooltip(source,branch);
  var layout=GuardianSkillIcons.tooltipLayout();var title=layout.getAsJsonObject(branch?"branch":"title");var body=layout.getAsJsonObject("body");
  int width=Math.round(nativeValue(layout,"width")),header=Math.round(nativeValue(title,"height"));
  begin(g,theme,viewportWidth,viewportHeight,mouseX,mouseY,width,tooltipHeight);
  pageImage(g,"tooltip_solid",0,0,width,header,branch?branchColor(element,title,false):tooltipHeaderColor(source),nativeValue(title,"alpha"));
  if(branch){
   var glyph=title.getAsJsonObject("glyph");
   sprite(g,GuardianSkillIcons.characterCards().tooltipGlyph(kind,element),Math.round(nativeValue(glyph,"x")),
       Math.round(nativeValue(glyph,"y")),Math.round(nativeValue(glyph,"width")),Math.round(nativeValue(glyph,"height")),branchColor(element,title,true),1);
  }
  var nameBox=title.getAsJsonObject("title_text_box");var typeBox=title.getAsJsonObject("subtitle_text_box");
  g.drawString(font,Component.literal(source.name()).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(GuardianSkillIcons.tooltipFont("title"))),
      Math.round(nativeValue(nameBox,"x")),Math.round(nativeValue(nameBox,"y")+nativeBaseline("title")),0xffffffff,false);
  g.drawString(font,Component.literal(source.type()).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(GuardianSkillIcons.tooltipFont("subtitle"))),
      Math.round(nativeValue(typeBox,"x")),Math.round(nativeValue(typeBox,"y")+nativeBaseline("subtitle")),Math.round(nativeValue(title,"subtitle_alpha")*255)<<24|0xffffff,false);
  int y=header;
  if(source.preview()!=null){
   int h=Math.round(nativeValue(layout.getAsJsonObject("preview"),"height"));
   RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();g.blitSprite(source.preview(),0,y,width,h);RenderSystem.disableBlend();y+=h;
   if(branch){
    var banner=title.getAsJsonObject("banner");
    int top=y-h,gradientY=Math.round(nativeValue(banner,"gradient_y"));
    sprite(g,GuardianSkillIcons.characterCards().decoration("tooltip_banner_gradient"),0,top+gradientY,width,h-gradientY,
        0,nativeValue(banner,"gradient_alpha"));
    String role=banner.get("font_role").getAsString();
    g.drawString(font,Component.literal(branchSuper.name()).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(GuardianSkillIcons.tooltipFont(role))),
        Math.round(nativeValue(banner,"label_x")),top+Math.round(nativeValue(banner,"label_y")+nativeBaseline(role)),
        Math.round(nativeValue(banner,"label_alpha")*255)<<24|0xffffff,false);
   }
  }
  pageImage(g,"tooltip_solid",0,y,width,tooltipHeight-y,sourceRgb(body.getAsJsonArray("constant_tint_rgba")),nativeValue(body,"alpha"));
  for(var block:tooltipBlocks){
   if(block.icon()!=null){
    var box=layout.getAsJsonObject("perk").getAsJsonObject("icon");
    RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
    g.blitSprite(block.icon(),Math.round(nativeValue(box,"x")),y+Math.round(nativeValue(box,"y")),Math.round(nativeValue(box,"width")),Math.round(nativeValue(box,"height")));
    RenderSystem.disableBlend();
   }
   for(var line:block.lines())g.drawString(font,line.text(),line.x(),y+line.y(),line.color(),false);
   y+=block.height();
  }
  g.pose().popPose();
 }
 private static void sprite(GuiGraphics g,net.minecraft.resources.ResourceLocation image,int x,int y,int w,int h,int rgb,float alpha){
  if(image==null)return;
  g.flush();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor((rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f,alpha);
  g.blitSprite(image,x,y,w,h);g.flush();RenderSystem.setShaderColor(1,1,1,1);RenderSystem.disableBlend();
 }
}
