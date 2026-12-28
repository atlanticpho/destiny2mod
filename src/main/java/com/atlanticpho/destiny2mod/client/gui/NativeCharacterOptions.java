package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.menu.ArmoryService;
import com.google.gson.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.menu.GuardianNamecards;
import org.joml.Matrix4f;
import java.io.IOException;
import java.util.Map;
import java.util.HashMap;

/** Paint from item_widget 80A9F583. Source pixels live in the GUI atlas; a
 * displayed card owns only its captured hover transition. Inventory values
 * remain MC inputs, not a claim to implement the original inventory service. */
final class NativeCharacterOptions {
    record Quad(ResourceLocation sprite,float[] rect,float[] uv) {}
    record Prepared(Quad[] shadow,int shadowColour,ResourceLocation white,float frameWidth,int frameColour,
                    float labelWidth,float labelHeight,float labelRight,float labelBottom,float sourceCard,TextDefinition labelText,
                    ResourceLocation lock,float lockWidth,float lockHeight,float lockTop,float lockRight,
                    NativeSubclassTransitions.Layout labelMotion,int[] grey,int[] gold,NavigationDefinition navigation,Backdrop backdrop,
                    Map<String,IconCard> optionCards,GridDefinition grid,ExchangeDefinition exchange,EquipmentLayout equipment,InformationDefinition information) {}
    record EquipmentLayout(float weaponX,float weaponY,float weaponPitch,float armorX,float armorY,float armorPitch,
                           float ghostX,float ghostY,float card,int armorCount) {
        // FE36 has five armor slots. MC boots have a separate owner and
        // need an additional target only while equipped or selectable.
        int visibleArmor(boolean bootsEquipped,boolean bootsAvailable){
            return armorCount+(bootsEquipped||bootsAvailable?1:0);
        }
        int x(int slot){return Math.round(slot<3?weaponX:armorX);}
        int y(int slot){return Math.round(slot<3?weaponY+slot*weaponPitch:armorY+(slot-3)*armorPitch);}
    }
    private static EquipmentLayout equipment(ResourceManager manager)throws IOException{
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/equipment_layout.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var data=JsonParser.parseReader(reader).getAsJsonObject();var weapon=data.getAsJsonObject("weapons");
            var armor=data.getAsJsonObject("armor");var ghost=data.getAsJsonObject("ghost");
            float scale=360/NativeSubclassScene.positive(data.getAsJsonArray("canvas").get(1));
            int armorCount=armor.get("count").getAsInt();
            if(armorCount!=GuardianUi.ORDER.length||weapon.get("count").getAsInt()!=3)
                throw new IOException("Character layout and equipment mappings disagree");
            return new EquipmentLayout(number(weapon,"x")*scale,number(weapon,"y")*scale,number(weapon,"pitch")*scale,
                    number(armor,"x")*scale,number(armor,"y")*scale,number(armor,"pitch")*scale,
                    number(ghost,"x")*scale,number(ghost,"y")*scale,number(data,"card")*scale,armorCount);
        }
    }
    record IconCard(ResourceLocation primary,ResourceLocation background) {}
    record ExchangeDefinition(NativeSubclassTransitions.Layout motion,ResourceLocation mask,float extent,
                              float[] maskRange,float maskAlphaFloor,int image,int frame,int children,int height,int y,int alpha) {}
    private static ShaderInstance maskShader;
    static void registerMaskShader(net.neoforged.neoforge.client.event.RegisterShadersEvent event)throws IOException{
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.withDefaultNamespace("d2_native_cui_item_mask"),DefaultVertexFormat.POSITION_TEX_COLOR),value->maskShader=value);
    }

    private static ExchangeDefinition exchange(ResourceManager manager)throws IOException{
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/equipment_change.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var data=JsonParser.parseReader(reader).getAsJsonObject();var material=data.getAsJsonObject("material");
            var motion=NativeSubclassTransitions.prepare(data).get("exchange");var cb=material.getAsJsonArray("cb0");
            return new ExchangeDefinition(motion,ResourceLocation.parse(material.get("mask").getAsString()),number(material,"source_extent"),
                    vector(cb.get(2).getAsJsonArray()),cb.get(1).getAsJsonArray().get(2).getAsFloat(),
                    motion.index(59,0x1A05B00662717427L),motion.index(59,0x6EEC1ED96AAFB719L),motion.index(60,NativeSubclassTransitions.ALPHA),
                    motion.index(88,NativeSubclassTransitions.HEIGHT),motion.index(88,NativeSubclassTransitions.Y),motion.index(88,NativeSubclassTransitions.ALPHA));
        }
    }
    record GridDefinition(int columns,float cell,float card,float extent,float leftX,float leftPivot,
                          float rightX,float rightPivot,boolean leftReverse,boolean rightReverse,float hitPadding,ResourceLocation tile,int colour,
                          NativeSubclassTransitions.Layout motion,int scaleX,int scaleY,int miniAlpha,int visible) {
        int capacity(){long cells=(long)columns*columns;return columns>0&&cells<=Integer.MAX_VALUE?(int)cells:0;}
        int lastPage(int count){return capacity()>0&&count>0?(count-1)/capacity():0;}
    }

    record Header(float height,int colour,float identityX,float identityY,float emblemSize,
                  float nameX,float nameHeight,float nameWidth,int nameColour,Style nameFont,float nameSize,
                  float accentWidth,float accentHeight,int accentColour,int shadow,float shadowX,float shadowY,float[] emblemUV) {}
    record Footer(float height,float tintTop,int tint,float right,float rowTop,float textTop,float textHeight,
                  float gap,int colour) {}
    record SideControl(int x,int y,int size,int keySize,ResourceLocation rail,int railWidth,int railHeight,
                       float railAlpha,NativeSubclassTransitions.Layout hover,int opacity) {
        boolean contains(int mx,int my){
            return mx*3>=x-size&&mx*3<x+size&&my*3>=y&&my*3<y+size;
        }
    }
    record Label(String english,String chinese) {}

    record NavigationDefinition(NativeSubclassTransitions.Layout hover,NativeSubclassTransitions.Layout selection,
                                int hoverAlpha,int textAlpha,int underlineScale,ResourceLocation white,
                                float cellWidth,float cellHeight,float textHeight,float padding,
                                float underlineY,float underlineWidth,float underlineHeight,int underlineColour,
                                Header header,Footer footer,SideControl side,Map<String,Label> labels,Style textFont,float textSize,
                                Style inputFont,float inputSize,float inputWidth,float inputHeight) {}

    private static NavigationDefinition navigation(ResourceManager manager)throws IOException{
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/navigation.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var data=JsonParser.parseReader(reader).getAsJsonObject();var geometry=data.getAsJsonObject("geometry");
            var layouts=NativeSubclassTransitions.prepare(data);var hover=layouts.get("hover");var selection=layouts.get("selection");
            float[] rgba=vector(geometry.getAsJsonArray("underline_colour"));rgba[3]*=number(geometry,"underline_alpha");
            var h=data.getAsJsonObject("header");
            var fonts=data.getAsJsonObject("fonts");var name=fonts.getAsJsonObject("name");var tab=fonts.getAsJsonObject("tab");var input=fonts.getAsJsonObject("input");
            var accent=h.getAsJsonArray("accent");var offset=h.getAsJsonArray("name_offset");
            var header=new Header(number(h,"height")*360,colour(vector(h.getAsJsonArray("colour"))),
                    number(h,"identity_left")*360,number(h,"identity_top")*360,number(h,"emblem_size")*360,
                    number(h,"name_left")*360,number(h,"name_height")*360,number(h,"name_width")*360,channel(number(h,"name_alpha"))<<24|0xffffff,
                    Style.EMPTY.withFont(ResourceLocation.parse(name.get("font").getAsString())),number(name,"size"),
                    NativeSubclassScene.positive(accent.get(0))/3,NativeSubclassScene.positive(accent.get(1))/3,
                    alpha(0xffffffff,number(h,"accent_alpha")),colour(vector(h.getAsJsonArray("name_shadow"))),
                    NativeSubclassScene.finite(offset.get(0)),NativeSubclassScene.finite(offset.get(1)),
                    emblemClip(number(h,"emblem_size")*1080));
            var f=data.getAsJsonObject("footer");
            var footer=new Footer(number(f,"height"),number(f,"underlay_top"),
                    alpha(colour(vector(f.getAsJsonArray("tint"))),number(f,"alpha")),number(f,"right"),
                    number(f,"row_top"),number(f,"text_top"),number(f,"text_height"),number(f,"gap"),
                    colour(vector(f.getAsJsonArray("colour"))));
            var side=data.getAsJsonObject("side");var edge=layouts.get("sideHover");
            var control=new SideControl(side.get("left").getAsInt(),side.get("top").getAsInt(),side.get("size").getAsInt(),
                    side.get("key_size").getAsInt(),ResourceLocation.parse(side.get("rail").getAsString()),
                    side.get("rail_width").getAsInt(),side.get("rail_height").getAsInt(),number(side,"rail_alpha"),
                    edge,edge.index(3,NativeSubclassTransitions.ALPHA));
            var labels=new HashMap<String,Label>();
            for(var entry:data.getAsJsonObject("labels").entrySet()){
                var row=entry.getValue().getAsJsonObject();labels.put(entry.getKey(),new Label(row.get("en").getAsString(),row.get("zh").getAsString()));
            }
            for(var kind:GuardianClass.values())if(!labels.containsKey(kind.getSerializedName()))
                throw new IOException("Missing profile class "+kind);
            for(var element:GuardianElement.values())if(!labels.containsKey(element.getSerializedName()))
                throw new IOException("Missing profile element "+element);
            for(String key:java.util.List.of("vault","vaultToggle","equipToggle","stats","dismiss","mods","experience"))
                if(!labels.containsKey(key))throw new IOException("Missing character action "+key);
            return new NavigationDefinition(hover,selection,hover.index(87,NativeSubclassTransitions.ALPHA),
                    selection.index(86,NativeSubclassTransitions.ALPHA),selection.index(89,NativeSubclassTransitions.SCALE_Y),
                    ResourceLocation.parse(data.get("sprite").getAsString()),number(geometry,"cell_width")*360,
                    number(geometry,"cell_height")*360,number(geometry,"text_height")*360,number(geometry,"side_padding")*360,
                    number(geometry,"underline_y")*360,number(geometry,"underline_width")*360,number(geometry,"underline_height")*360,colour(rgba),header,footer,control,Map.copyOf(labels),
                    Style.EMPTY.withFont(ResourceLocation.parse(tab.get("font").getAsString())),number(tab,"size"),
                    Style.EMPTY.withFont(ResourceLocation.parse(input.get("font").getAsString())),number(input,"size"),number(geometry,"input_width")*360,number(geometry,"input_height")*360);
        }
    }

    record Backdrop(Quad[] page,Quad[] character) {}
    private static Backdrop backdrop(ResourceManager manager)throws IOException{
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/backdrop.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var document=JsonParser.parseReader(reader).getAsJsonObject();
            return new Backdrop(layers(document,"quads"),layers(document,"character_mask"));
        }
    }
    private static Quad[] layers(JsonObject document,String key){
        var rows=document.getAsJsonArray(key);
        var result=new Quad[rows.size()];
        for(int i=0;i<result.length;i++){
            var row=rows.get(i).getAsJsonObject();
            var rect=vector(row.getAsJsonArray("xyxy"));
            for(int j=0;j<4;j++)rect[j]*=360;
            result[i]=new Quad(ResourceLocation.parse(row.get("sprite").getAsString()),rect,vector(row.getAsJsonArray("uv")));
        }
        return result;
    }

    private static Map<String,IconCard> optionCards(ResourceManager manager)throws IOException{
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/option_cards.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var result=new HashMap<String,IconCard>();
            for(var entry:JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("cards").entrySet()){
                var row=entry.getValue().getAsJsonObject();result.put(entry.getKey(),new IconCard(
                        ResourceLocation.parse(row.get("primary").getAsString()),
                        row.has("background")?ResourceLocation.parse(row.get("background").getAsString()):null));
            }
            return Map.copyOf(result);
        }
    }

    private static GridDefinition grid(ResourceManager manager)throws IOException{
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/equipment_grid.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var data=JsonParser.parseReader(reader).getAsJsonObject();var row=data.getAsJsonObject("geometry");
            var motion=NativeSubclassTransitions.prepare(data).get("expansion");
            var rgba=vector(row.getAsJsonArray("colour"));rgba[3]*=number(row,"alpha");
            return new GridDefinition(row.get("columns").getAsInt(),number(row,"cell")*360,number(row,"card")*360,
                    number(row,"extent")*360,number(row.getAsJsonObject("left"),"x")*360,number(row.getAsJsonObject("left"),"pivot_x")*360,
                    number(row.getAsJsonObject("right"),"x")*360,number(row.getAsJsonObject("right"),"pivot_x")*360,
                    reverse(row.getAsJsonObject("left")),reverse(row.getAsJsonObject("right")),
                    number(row,"hit_padding")*360,ResourceLocation.parse(row.get("tile").getAsString()),colour(rgba),motion,
                    motion.index(207,NativeSubclassTransitions.SCALE_X),motion.index(207,NativeSubclassTransitions.SCALE_Y),
                    motion.index(208,NativeSubclassTransitions.ALPHA),motion.index(214,0xBA86EC59L));
        }
    }
    private static boolean reverse(JsonObject side){
        int direction=side.get("direction").getAsInt();
        if(direction!=2&&direction!=3)throw new IllegalArgumentException("Unsupported equipment list direction: "+direction);
        return direction==3;
    }

    static Prepared prepare(ResourceManager manager) throws IOException {
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/options.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            if(root.get("schema").getAsInt()!=1)throw new IOException("Unknown character option schema");
            var shadow=root.getAsJsonObject("shadow");var rows=shadow.getAsJsonArray("quads");var quads=new Quad[rows.size()];
            for(int i=0;i<quads.length;i++){
                var row=rows.get(i).getAsJsonObject();quads[i]=new Quad(ResourceLocation.parse(row.get("sprite").getAsString()),vector(row.getAsJsonArray("xyxy")),vector(row.getAsJsonArray("uv")));
            }
            var frame=root.getAsJsonObject("frame");var label=root.getAsJsonObject("label");var lock=root.getAsJsonObject("lock");
            var motion=NativeSubclassTransitions.prepare(root).get("power_label");int[] grey=new int[4],gold=new int[4];
            for(int i=0;i<4;i++){grey[i]=motion.index(67,NativeSubclassTransitions.COLOUR,i);gold[i]=motion.index(68,NativeSubclassTransitions.COLOUR,i);}
            return new Prepared(quads,colour(vector(shadow.getAsJsonArray("colour"))),ResourceLocation.parse(frame.get("sprite").getAsString()),
                    number(frame,"width"),colour(vector(frame.getAsJsonArray("colour"))),number(label,"width"),number(label,"height"),number(label,"right"),number(label,"bottom"),number(label,"source_card"),textDefinition(label.getAsJsonObject("text")),
                    ResourceLocation.parse(lock.get("sprite").getAsString()),number(lock,"width"),number(lock,"height"),number(lock,"top"),number(lock,"right"),motion,grey,gold,navigation(manager),backdrop(manager),optionCards(manager),grid(manager),exchange(manager),equipment(manager),information(manager));
        }
    }
    record TextDefinition(float[] rect,Style style,float size,int align,int colour,int shadow,float shadowX,float shadowY,float opacity) {
        Component text(String value){return Component.literal(value).withStyle(style);}
    }
    record StatDefinition(ArmorStat stat,ResourceLocation sprite) {}
    record InformationDefinition(float scale,float[] powerHit,float[] powerIcon,ResourceLocation powerSprite,int powerColour,
                                 TextDefinition label,Label labelText,TextDefinition powerText,
                                 float[] statHit,float pitch,float[] statIcon,float[] statShadow,int statShadowColour,
                                 TextDefinition statText,StatDefinition[] stats,float[] divider,ResourceLocation white,int dividerColour,
                                 NativeSubclassTransitions.Layout powerMotion,NativeSubclassTransitions.Layout statMotion,
                                 int labelAlpha,int powerAlpha,int iconAlpha,int statAlpha) {}
    private static TextDefinition textDefinition(JsonObject row){
        var offset=row.getAsJsonArray("shadow_offset");
        return new TextDefinition(vector(row.getAsJsonArray("rect")),Style.EMPTY.withFont(ResourceLocation.parse(row.get("font").getAsString())),
                number(row,"size"),row.get("align").getAsInt(),colour(vector(row.getAsJsonArray("colour"))),colour(vector(row.getAsJsonArray("shadow"))),
                offset.get(0).getAsFloat(),offset.get(1).getAsFloat(),number(row,"alpha"));
    }
    private static InformationDefinition information(ResourceManager manager)throws IOException{
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/information.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var data=JsonParser.parseReader(reader).getAsJsonObject();var p=data.getAsJsonObject("power");var s=data.getAsJsonObject("stats");
            var icon=p.getAsJsonObject("icon");var label=p.getAsJsonObject("label");var words=label.getAsJsonObject("text");
            var rows=s.getAsJsonArray("rows");var stats=new StatDefinition[rows.size()];
            for(int i=0;i<stats.length;i++){var row=rows.get(i).getAsJsonObject();stats[i]=new StatDefinition(ArmorStat.valueOf(row.get("key").getAsString()),ResourceLocation.parse(row.get("sprite").getAsString()));}
            var layouts=NativeSubclassTransitions.prepare(data);var power=layouts.get("power");var stat=layouts.get("stat");var divider=s.getAsJsonObject("divider");
            return new InformationDefinition(360/NativeSubclassScene.positive(data.getAsJsonArray("canvas").get(1)),vector(p.getAsJsonArray("hit")),vector(icon.getAsJsonArray("rect")),
                    ResourceLocation.parse(icon.get("sprite").getAsString()),colour(vector(icon.getAsJsonArray("colour"))),textDefinition(label),new Label(words.get("en").getAsString(),words.get("zh").getAsString()),textDefinition(p.getAsJsonObject("value")),
                    vector(s.getAsJsonArray("hit")),number(s,"pitch"),vector(s.getAsJsonArray("icon")),vector(s.getAsJsonArray("shadow_rect")),colour(vector(s.getAsJsonArray("shadow"))),textDefinition(s.getAsJsonObject("value")),stats,
                    vector(divider.getAsJsonArray("rect")),ResourceLocation.parse(divider.get("sprite").getAsString()),channel(number(divider,"alpha"))<<24|0xffffff,
                    power,stat,power.index(9,NativeSubclassTransitions.ALPHA),power.index(11,NativeSubclassTransitions.ALPHA),power.index(24,NativeSubclassTransitions.ALPHA),stat.index(1,NativeSubclassTransitions.ALPHA));
        }
    }
    /** Static fonts, images and tracks belong to the resource generation. A page
     * owns only its hover state and cached text for actual MC equipment values. */
    static final class InformationDisplay {
        private InformationDefinition source;
        private NativeSubclassTransitions.Instance power;
        private NativeSubclassTransitions.Instance[] rows;
        private boolean powerHovered,chinese;
        private boolean[] hovered;
        private Component label,powerText;
        private Component[] values;
        private int lastPower,powerWidth;
        private int[] lastValues;
        private boolean knownPower;
        void draw(GuiGraphics g,java.util.List<Integer> stats,int light,boolean available,float pointerX,float pointerY,double clock,float opacity){
            var next=GuiRenderResources.characterOptions().information;
            boolean language=Minecraft.getInstance().options.languageCode.startsWith("zh_");
            if(source!=next){
                source=next;power=source.powerMotion.instance();rows=new NativeSubclassTransitions.Instance[source.stats.length];
                hovered=new boolean[rows.length];values=new Component[rows.length];lastValues=new int[rows.length];
                for(int i=0;i<rows.length;i++)rows[i]=source.statMotion.instance();
                powerHovered=false;powerText=null;label=null;
            }
            if(label==null||chinese!=language){chinese=language;label=source.label.text(chinese?source.labelText.chinese:source.labelText.english);}
            if(available&&(powerText==null||!knownPower||lastPower!=light)){
                powerText=source.powerText.text(Integer.toString(light));
                powerWidth=Minecraft.getInstance().font.width(powerText);
            }
            knownPower=available;lastPower=light;
            float x=pointerX/source.scale,y=pointerY/source.scale;
            boolean over=contains(source.powerHit,x,y,0);
            if(over!=powerHovered){powerHovered=over;power.dispatch(over?"01E4E6D8":"CAFCD803",clock);}else power.advance(clock);
            for(int i=0;i<rows.length;i++){
                int value=stats.get(source.stats[i].stat.ordinal());
                if(values[i]==null||lastValues[i]!=value){lastValues[i]=value;values[i]=source.statText.text(Integer.toString(value));}
                boolean selected=contains(source.statHit,x,y,i*source.pitch);
                if(selected!=hovered[i]){hovered[i]=selected;rows[i].dispatch(selected?"01E4E6D8":"CAFCD803",clock);}else rows[i].advance(clock);
            }
            g.flush();g.pose().pushPose();g.pose().scale(source.scale,source.scale,1);
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0,sprite(source.white).atlasLocation());
            var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);var pose=g.pose().last().pose();
            // 80C0E2BE stack 10 packs 11 and 15 against its trailing edge.
            // Use the glyph advance of the active MC font in source units.
            if(available){
                float dx=source.powerText.rect[2]-powerWidth;
                var icon=source.powerIcon;
                rect(out,pose,sprite(source.powerSprite),icon[0]+dx,icon[1],icon[0]+dx+icon[2],icon[1]+icon[3],
                        alpha(source.powerColour,opacity*power.value(source.iconAlpha)));
            }
            informationQuad(out,pose,source.white,source.divider,0,alpha(source.dividerColour,opacity));
            for(int i=0;i<rows.length;i++){
                float rowAlpha=opacity*rows[i].value(source.statAlpha),dy=i*source.pitch;var image=source.stats[i].sprite;
                informationQuad(out,pose,image,source.statShadow,dy,alpha(source.statShadowColour,rowAlpha));
                informationQuad(out,pose,image,source.statIcon,dy,alpha(0xffffffff,rowAlpha));
            }
            BufferUploader.drawWithShader(out.buildOrThrow());
            // The named source alpha replaces the label's initial .8; it is not
            // an additional multiplicative opacity on the same property.
            informationText(g,label,source.label,0,opacity*power.value(source.labelAlpha),2);
            if(available)informationText(g,powerText,source.powerText,0,opacity*power.value(source.powerAlpha));
            for(int i=0;i<rows.length;i++)informationText(g,values[i],source.statText,i*source.pitch,opacity*rows[i].value(source.statAlpha)*source.statText.opacity);
            g.pose().popPose();
        }
        private static boolean contains(float[] rect,float x,float y,float dy){return x>=rect[0]&&x<rect[0]+rect[2]&&y>=rect[1]+dy&&y<rect[1]+rect[3]+dy;}
    }
    private static void informationQuad(BufferBuilder out,Matrix4f pose,ResourceLocation image,float[] bounds,float dy,int color){
        rect(out,pose,sprite(image),bounds[0],bounds[1]+dy,bounds[0]+bounds[2],bounds[1]+bounds[3]+dy,color);
    }
    private static void informationText(GuiGraphics g,Component value,TextDefinition style,float dy,float opacity){
        informationText(g,value,style,dy,opacity,style.align);
    }
    private static void informationText(GuiGraphics g,Component value,TextDefinition style,float dy,float opacity,int align){
        int color=alpha(style.colour,opacity);if((color>>>24)<4)return;
        var font=Minecraft.getInstance().font;float x=style.rect[0],y=style.rect[1]+dy+style.size-7;
        if(align==2)x+=style.rect[2]-font.width(value);else if(align==1)x+=(style.rect[2]-font.width(value))/2;
        int shadow=alpha(style.shadow,opacity);
        if((shadow>>>24)>=4)g.drawString(font,value,Math.round(x+style.shadowX),Math.round(y+style.shadowY),shadow,false);
        g.drawString(font,value,Math.round(x),Math.round(y),color,false);
    }
    private static float number(JsonObject row,String key){return NativeSubclassScene.finite(row.get(key));}
    private static float[] vector(JsonArray values){
        if(values.size()!=4)throw new IllegalArgumentException("Character option vector arity");
        var result=new float[4];for(int i=0;i<4;i++)result[i]=NativeSubclassScene.finite(values.get(i));return result;
    }
    private static int colour(float[] value){return channel(value[3])<<24|channel(value[0])<<16|channel(value[1])<<8|channel(value[2]);}
    private static int channel(float value){return Math.clamp(Math.round(value*255),0,255);}
    private static int alpha(int colour,float value){return channel((colour>>>24)/255f*value)<<24|colour&0xffffff;}
    static TextureAtlasSprite sprite(ResourceLocation id){return Minecraft.getInstance().getGuiSprites().getSprite(id);}
    static void quad(BufferBuilder out,Matrix4f pose,TextureAtlasSprite image,float x0,float y0,float x1,float y1,float u0,float v0,float u1,float v1,int colour){
        out.addVertex(pose,x0,y0,0).setUv(image.getU(u0),image.getV(v0)).setColor(colour);
        out.addVertex(pose,x0,y1,0).setUv(image.getU(u0),image.getV(v1)).setColor(colour);
        out.addVertex(pose,x1,y1,0).setUv(image.getU(u1),image.getV(v1)).setColor(colour);
        out.addVertex(pose,x1,y0,0).setUv(image.getU(u1),image.getV(v0)).setColor(colour);
    }
    private static void rect(BufferBuilder out,Matrix4f pose,TextureAtlasSprite image,float x0,float y0,float x1,float y1,int colour){quad(out,pose,image,x0,y0,x1,y1,0,0,1,1,colour);}

    // A single atlas sprite fills the header. Crop about the centre for
    // non-standard native aspect ratios without stretching or tiling.
    private static void banner(BufferBuilder out,Matrix4f pose,TextureAtlasSprite image,float x,float y,float right,float bottom){
        float ratio=(right-x)*image.contents().height()/((bottom-y)*image.contents().width());
        float du=.5f*Math.min(1,ratio),dv=.5f*Math.min(1,1/ratio);
        quad(out,pose,image,x,y,right,bottom,.5f-du,.5f-dv,.5f+du,.5f+dv,0xffffffff);
    }
    static void banner(GuiGraphics g,ResourceLocation id,int x,int y,int width,int height){
        g.flush();
        var image=sprite(id);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0,image.atlasLocation());
        var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        banner(out,g.pose().last().pose(),image,x,y,x+width,y+height);
        BufferUploader.drawWithShader(out.buildOrThrow());
    }
    static String label(String key){
        var value=GuiRenderResources.characterOptions().navigation.labels.get(key);
        return Minecraft.getInstance().options.languageCode.startsWith("zh_")?value.chinese:value.english;
    }
    static Header header(){return GuiRenderResources.characterOptions().navigation.header;}
    static Component navigationInput(net.minecraft.client.KeyMapping key){return NativeSkillTooltip.inputGlyph(key).copy().withStyle(GuiRenderResources.characterOptions().navigation.inputFont);}
    static float navigationInputWidth(){return GuiRenderResources.characterOptions().navigation.inputWidth;}
    static void drawNavigationInput(GuiGraphics g,Component label,float x,float y){
        drawNavigationInput(g,label,x,y,1);
    }
    static void drawNavigationInput(GuiGraphics g,Component label,float x,float y,float opacity){
        int color=alpha(0xffffffff,opacity);
        if((color>>>24)<4)return;
        var data=GuiRenderResources.characterOptions().navigation;var font=Minecraft.getInstance().font;
        g.pose().pushPose();g.pose().translate(x+data.inputWidth/2,y+(data.cellHeight-data.inputHeight)/2,0);g.pose().scale(1/3f,1/3f,1);
        g.drawString(font,label,-font.width(label)/2,Math.round(data.inputSize-7),color,false);g.pose().popPose();
    }
    static net.minecraft.client.gui.components.Button option(InspectTheme theme,String key,int x,int y,int size,
                                                             net.minecraft.client.gui.components.Button.OnPress action){
        return new net.minecraft.client.gui.components.Button(theme.x(x),theme.y(y),Math.round(size*theme.scale),Math.round(size*theme.scale),
                InspectTheme.face(label(key),false),action,supplier->supplier.get()){
            private final Card card=new Card();
            private final long started=System.nanoTime();
            @Override protected void renderWidget(GuiGraphics graphics,int mx,int my,float dt){
                theme.push(graphics);
                card.drawOption(graphics,key,x,y,size,isHoveredOrFocused(),(System.nanoTime()-started)*1e-6);
                theme.pop(graphics);
            }
        };
    }
    // 80A9F919 right stack: the keys and the selected inventory are MC inputs.
    // Cache text and advances per open screen. Nothing is measured on draw.
    static final class ActionBar {
        private NavigationDefinition source;
        private final Component[] labels=new Component[5];
        private final int[] advance=new int[5];
        void bind(Component control,Component vault,Component stats,Component back){
            source=GuiRenderResources.characterOptions().navigation;
            set(0,back,"dismiss");set(1,stats,"stats");set(2,vault,"vault");
            set(3,control,"vaultToggle");set(4,control,"equipToggle");
        }
        private void set(int slot,Component binding,String id){
            labels[slot]=binding.copy().append(label(id)).withStyle(source.inputFont);
            advance[slot]=Minecraft.getInstance().font.width(labels[slot]);
        }
        void draw(GuiGraphics g,boolean lower,boolean vault,float left,float right){
            var f=source.footer;
            g.flush();var white=sprite(source.white);
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0,white.atlasLocation());
            var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            rect(out,g.pose().last().pose(),white,left,360+(f.tintTop-f.height)/3,right,360,f.tint);
            BufferUploader.drawWithShader(out.buildOrThrow());
            float x=1920-f.right;
            float baseline=1080-f.height+f.rowTop+f.textTop+(f.textHeight+source.inputSize)/2-7;
            g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);
            for(int i=0;i<(lower?1:4);i++){
                int slot=i==3&&vault?4:i;
                x-=advance[slot];
                g.drawString(Minecraft.getInstance().font,labels[slot],Math.round(x),Math.round(baseline),f.colour,false);
                x-=f.gap;
            }
            g.pose().popPose();
        }
    }
    // The side tab is a page child. It leaves along with the equipment layer.
    static final class ModTab {
        private SideControl side;
        private NativeSubclassTransitions.Instance hover;
        private Component key;
        private int keyWidth;
        void bind(Component binding){
            var nav=GuiRenderResources.characterOptions().navigation;
            side=nav.side;hover=side.hover.instance();
            key=binding.copy().withStyle(nav.inputFont);
            keyWidth=Minecraft.getInstance().font.width(key);
        }
        boolean hit(int x,int y){return side.contains(x,y);}
        void drawButton(GuiGraphics g,float opacity){
            EquipmentModOverview.image(g,GuiRenderResources.gearSprite("layer/customize"),side.x,side.y,side.size,opacity);
        }
        void draw(GuiGraphics g,boolean focused,double clock,float opacity){
            hover.update(focused,clock);
            float a=opacity*hover.value(side.opacity);
            if((alpha(0xffffffff,a)>>>24)<4)return;
            var font=Minecraft.getInstance().font;
            var nav=GuiRenderResources.characterOptions().navigation;
            g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);
            int x=side.x,y=side.y,size=side.size;
            int axis=x+(size-side.railWidth)/2;
            g.flush();var image=sprite(side.rail);
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0,image.atlasLocation());
            var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            var pose=g.pose().last().pose();
            int tint=alpha(0xffffffff,a*side.railAlpha);
            rect(out,pose,image,axis,y-side.railHeight,axis+side.railWidth,y,tint);
            quad(out,pose,image,axis,y+size,axis+side.railWidth,y+size+side.railHeight,0,1,1,0,tint);
            BufferUploader.drawWithShader(out.buildOrThrow());
            drawButton(g,a);
            float scale=side.keySize/nav.inputSize;
            g.pose().translate(x-size/2f,y+(size-side.keySize)/2f,0);
            g.pose().scale(scale,scale,1);
            g.drawString(font,key,-keyWidth/2,Math.round(nav.inputSize-7),alpha(0xffffffff,a),false);
            g.pose().popPose();
        }
    }
    // Page-local circular viewport. Unit coordinates double as UVs so the
    // inventory image and the gallery remain unchanged. Build once on reload.
    private static float[] emblemClip(float diameter){
        int segments=Math.max(4,(int)Math.ceil(Math.PI*Math.sqrt(diameter)));
        var uv=new float[(segments+1)*2];
        for(int n=0;n<=segments;n++){
            double angle=Math.PI*n/segments;
            uv[2*n]=(float)(.5-.5*Math.sin(angle));
            uv[2*n+1]=(float)(.5-.5*Math.cos(angle));
        }
        return uv;
    }
    static final class PlayerHeader {
        private static void vertex(BufferBuilder out,Matrix4f pose,TextureAtlasSprite art,Header h,float u,float v){
            out.addVertex(pose,h.identityX+u*h.emblemSize,h.identityY+v*h.emblemSize,0)
                    .setUv(art.getU(u),art.getV(v)).setColor(0xffffffff);
        }
        private static void emblem(BufferBuilder out,Matrix4f pose,TextureAtlasSprite art,Header h){
            var uv=h.emblemUV;
            for(int k=2;k<uv.length;k+=2){
                vertex(out,pose,art,h,uv[k-2],uv[k-1]);
                vertex(out,pose,art,h,uv[k],uv[k+1]);
                vertex(out,pose,art,h,1-uv[k],uv[k+1]);
                vertex(out,pose,art,h,1-uv[k-2],uv[k-1]);
            }
        }
        private Component name,details;
        Component name(){return name;}
        Component details(){return details;}
        private float nameScale,detailScale;
        private GuardianClass kind;
        private GuardianElement element;
        private int level;
        private GuardianNamecards.Card equipped;
        private ResourceLocation banner,icon;
        private NavigationDefinition version;
        void bind(Component playerName){
            name=playerName.copy().withStyle(header().nameFont);
            nameScale=fit(name,header().nameWidth);
            details=null;version=null;
        }
        private static float fit(Component text,float width){
            return Math.min(1/3f,width/Math.max(1,Minecraft.getInstance().font.width(text)));
        }
        void update(GuardianClass current,GuardianElement branch,int xp,GuardianNamecards.Card card){
            var nav=GuiRenderResources.characterOptions().navigation;
            if(version!=nav||card!=equipped){
                version=nav;equipped=card;
                banner=card==null?null:GuiRenderResources.gearSprite("namecards/"+card.id()+"/banner");
                icon=card==null?null:GuiRenderResources.gearSprite("namecards/"+card.id()+"/icon");
            }
            if(details!=null&&kind==current&&element==branch&&level==xp)return;
            kind=current;element=branch;level=xp;
            String identity=label(kind.getSerializedName());
            if(branch!=null)identity+="  ·  "+label(branch.getSerializedName());
            details=Component.literal(identity+"    "+label("experience")+" "+level).withStyle(nav.textFont);
            detailScale=fit(details,nav.header.nameWidth);
        }
        void draw(GuiGraphics graphics,float left,float right){
            var nav=version;var h=nav.header;
            graphics.flush();
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            var white=sprite(nav.white);
            RenderSystem.setShaderTexture(0,white.atlasLocation());
            var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            var pose=graphics.pose().last().pose();
            rect(out,pose,white,left,0,right,h.height,equipped==null?h.colour:0xff000000|equipped.colour());
            if(banner!=null)banner(out,pose,sprite(banner),left,0,right,h.height);
            if(icon!=null)emblem(out,pose,sprite(icon),h);
            float x=h.identityX+h.nameX;
            rect(out,pose,white,x,h.identityY,x+h.accentWidth,h.identityY+h.accentHeight,h.accentColour);
            BufferUploader.drawWithShader(out.buildOrThrow());
            line(graphics,h,name,x,h.identityY,nameScale,h.nameSize);
            line(graphics,h,details,x,h.identityY+h.nameHeight,detailScale,nav.textSize);
        }
        private static void line(GuiGraphics g,Header h,Component text,float x,float y,float scale,float size){
            var font=Minecraft.getInstance().font;
            g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(scale,scale,1);
            g.drawString(font,text,Math.round(h.shadowX),Math.round(size-7+h.shadowY),h.shadow,false);
            g.drawString(font,text,0,Math.round(size-7),h.nameColour,false);
            g.pose().popPose();
        }
    }
    /** MC container adapter. Keep the artwork's aspect ratio independent
     * of the logical 640x360 content canvas and of the slot coordinates. */
    static void drawBackdrop(GuiGraphics graphics,int width,int height){
        drawBackdrop(graphics,width,height,false);
    }
    static void drawCharacterBackdrop(GuiGraphics graphics,int width,int height){
        drawBackdrop(graphics,width,height,true);
    }
    private static void drawBackdrop(GuiGraphics graphics,int width,int height,boolean character){
        float scale=Math.max(width/640f,height/360f);
        var pose=graphics.pose();
        pose.pushPose();
        pose.translate((width-640*scale)*.5f,(height-360*scale)*.5f,0);
        pose.scale(scale,scale,1);
        var data=GuiRenderResources.characterOptions();
        graphics.flush();
        // position_tex_color discards alpha below 0.1, cutting a hard contour
        // into the character mask. These quads have no vertex tint.
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0,sprite(data.white).atlasLocation());
        var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
        var matrix=pose.last().pose();
        backdropQuads(out,matrix,data.backdrop.page);
        if(character)backdropQuads(out,matrix,data.backdrop.character);
        BufferUploader.drawWithShader(out.buildOrThrow());
        pose.popPose();
    }

    private static void frame(BufferBuilder out,Matrix4f pose,TextureAtlasSprite white,
                              float x,float y,float size,float border,int frameColour){
        frame(out,pose,white,x,y,size,size,border,frameColour);
    }
    private static void frame(BufferBuilder out,Matrix4f pose,TextureAtlasSprite white,
                              float x,float y,float w,float h,float border,int colour){
        // Native 96F125..96F206: four strips, with corners assigned once.
        rect(out,pose,white,x+border,y,x+w,y+border,colour);
        rect(out,pose,white,x+w-border,y+border,x+w,y+h,colour);
        rect(out,pose,white,x,y+h-border,x+w-border,y+h,colour);
        rect(out,pose,white,x,y,x+border,y+h-border,colour);
    }

    /** MC control adapter. Use the same atlas, inventory tile and frame as the
     * real slots. Content, input and selection remain owned by the widget. */
    static void control(GuiGraphics g,int x,int y,int w,int h,boolean focus,boolean selected){
        var data=GuiRenderResources.characterOptions();
        var white=sprite(data.white);
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0,white.atlasLocation());
        var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        var pose=g.pose().last().pose();
        rect(out,pose,sprite(data.grid.tile),x,y,x+w,y+h,data.grid.colour);
        frame(out,pose,white,x,y,w,h,Math.max(1,Math.min(w,h)*data.frameWidth),
                selected?data.information.powerColour:focus?InspectTheme.WHITE:data.frameColour);
        BufferUploader.drawWithShader(out.buildOrThrow());
    }

    /** Reuse the inventory tile and equipment frame in one atlas submission.
     * Slots, item stacks, badges, hover state and clicks stay with the menu. */
    static void drawSlots(GuiGraphics g,Iterable<? extends net.minecraft.world.inventory.Slot> slots,
                          int left,int top,int pitch,java.util.Set<net.minecraft.world.inventory.Slot> gridSlots){
        drawSlots(g,slots,left,top,pitch,gridSlots,null);
    }

    static void drawSlots(GuiGraphics g,Iterable<? extends net.minecraft.world.inventory.Slot> slots,
                          int left,int top,int pitch,java.util.Set<net.minecraft.world.inventory.Slot> gridSlots,
                          net.minecraft.world.entity.player.Inventory inventory){
        var data=GuiRenderResources.characterOptions();
        var tile=sprite(data.grid.tile);
        var white=sprite(data.white);
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0,white.atlasLocation());
        var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        var pose=g.pose().last().pose();
        for(var slot:slots){
            if(slot.x<0||slot.y<0)continue;
            if(inventory!=null&&(!slot.isActive()||slot.container!=inventory||slot.getContainerSlot()<0||slot.getContainerSlot()>=36))continue;
            int cell=gridSlots==null||gridSlots.contains(slot)?pitch:18;
            int pad=GuardianSlotLayout.inset(cell);
            float x=left+slot.x-pad,y=top+slot.y-pad;
            rect(out,pose,tile,x,y,x+cell,y+cell,data.grid.colour);
            float size=cell-2;
            frame(out,pose,white,x+1,y+1,size,Math.max(1,size*data.frameWidth),data.frameColour);
        }
        var mesh=out.build();
        if(mesh!=null)BufferUploader.drawWithShader(mesh);
    }

    private static void backdropQuads(BufferBuilder out,Matrix4f pose,Quad[] layers){
        for(var layer:layers){
            var rect=layer.rect;var uv=layer.uv;var image=sprite(layer.sprite);
            float u0=image.getU(uv[0]),v0=image.getV(uv[1]),u1=image.getU(uv[2]),v1=image.getV(uv[3]);
            out.addVertex(pose,rect[0],rect[1],0).setUv(u0,v0);
            out.addVertex(pose,rect[0],rect[3],0).setUv(u0,v1);
            out.addVertex(pose,rect[2],rect[3],0).setUv(u1,v1);
            out.addVertex(pose,rect[2],rect[1],0).setUv(u1,v0);
        }
    }

    /** A session retains these instances across widget rebuilds and page switches.
     * Native node87 hover must not cancel node86/89 selected-tab animation. */
    static Component navigationTitle(String text){
        return Component.literal(text).withStyle(GuiRenderResources.characterOptions().navigation.textFont);
    }
    static final class Navigation {
        private NavigationDefinition definition;
        private NativeSubclassTransitions.Instance hover,selection;
        private void prepare(){
            var next=GuiRenderResources.characterOptions().navigation;
            if(definition==next)return;
            definition=next;hover=next.hover.instance();selection=next.selection.instance();
        }
        Component title(String text){prepare();return navigationTitle(text);}
        float width(net.minecraft.network.chat.Component label){
            prepare();var font=Minecraft.getInstance().font;
            return Math.max(definition.cellWidth,font.width(label)/3f+2*definition.padding);
        }
        float height(){prepare();return definition.cellHeight;}
        void draw(GuiGraphics graphics,net.minecraft.network.chat.Component label,float x,float y,float width,
                  boolean focused,boolean selected,double clock){
            prepare();hover.update(focused,clock);selection.update(selected,clock);
            var font=Minecraft.getInstance().font;
            graphics.pose().pushPose();graphics.pose().translate(x+width/2,y+(definition.cellHeight-definition.textHeight)/2,0);graphics.pose().scale(1/3f,1/3f,1);
            int textWidth=font.width(label);
            int baseline=Math.round(definition.textSize-7);
            graphics.drawString(font,label,-textWidth/2,baseline,channel(selection.value(definition.textAlpha))<<24|0xffffff,false);
            int overlay=channel(hover.value(definition.hoverAlpha));
            // Font.adjustColor treats alpha 0..3 as an unspecified, opaque
            // colour. Preserve the source fade instead of flashing at entry.
            if(overlay>=4)graphics.drawString(font,label,-textWidth/2,baseline,overlay<<24|0xffffff,false);
            graphics.pose().popPose();
            float sy=selection.value(definition.underlineScale);
            if(sy==0)return;
            graphics.flush();var white=sprite(definition.white);
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0,white.atlasLocation());
            var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            float centreY=y+definition.underlineY+definition.underlineHeight/2;
            rect(out,graphics.pose().last().pose(),white,x+(width-definition.underlineWidth)/2,centreY-definition.underlineHeight*sy/2,
                    x+(width+definition.underlineWidth)/2,centreY+definition.underlineHeight*sy/2,definition.underlineColour);
            BufferUploader.drawWithShader(out.buildOrThrow());
        }
    }

    /** Each equipment bucket retains its own captured expansion across pointer
     * changes. The authored mini-grid and expanded list share node207's pivot;
     * they are not separate pop-up panels. MC supplies only inventory entries. */
    static final class Grid {
        private GridDefinition definition;
        private NativeSubclassTransitions.Instance motion;
        private Card[] cards;
        private float x,y,sx,sy;
        private boolean reverse;
        void update(boolean expanded,boolean left,float anchorX,float anchorY,float viewportBottom,double clock){
            var next=GuiRenderResources.characterOptions().grid;
            if(next!=definition){
                definition=next;motion=next.motion.instance();cards=new Card[next.capacity()];
                for(int i=0;i<cards.length;i++)cards[i]=new Card();
            }
            motion.update(expanded,clock);sx=motion.value(next.scaleX);sy=motion.value(next.scaleY);
            reverse=left?next.leftReverse:next.rightReverse;
            float pivot=left?next.leftPivot:next.rightPivot;
            x=anchorX+(left?next.leftX:next.rightX)+pivot*(1-sx);
            // The MC page has a sixth equipment slot. Constrain its transformed
            // bounds to the actual GUI viewport, without replacing the track.
            y=Math.min(anchorY,viewportBottom-next.extent*sy);
        }
        int capacity(){return definition.capacity();}
        int lastPage(int count){return definition.lastPage(count);}
        boolean contains(float mx,float my){
            float pad=definition.hitPadding;
            return mx>=x-pad&&mx<x+definition.extent*sx+pad&&my>=y-pad&&my<y+definition.extent*sy+pad;
        }
        boolean retains(float mx,float my,float anchorX,float anchorY){
            float pad=definition.hitPadding;
            return mx>=Math.min(x,anchorX)-pad&&mx<Math.max(x+definition.extent*sx,anchorX+definition.card)+pad
                    &&my>=Math.min(y,anchorY)-pad&&my<Math.max(y+definition.extent*sy,anchorY+definition.card)+pad;
        }
        int cellAt(float mx,float my){
            if(cards.length==0||motion.value(definition.visible)==0||!contains(mx,my))return -1;
            float px=(mx-x)/sx,py=(my-y)/sy;
            if(px<0||py<0)return -1;
            int column=(int)(px/definition.cell),row=(int)(py/definition.cell);
            if(column>=definition.columns||row>=definition.columns||px-column*definition.cell>=definition.card||py-row*definition.cell>=definition.card)return -1;
            return row*definition.columns+(reverse?definition.columns-1-column:column);
        }
        float cellX(int cell){return x+column(cell)*definition.cell*sx;}
        float cellY(int cell){return y+(cell/definition.columns)*definition.cell*sy;}
        float cellWidth(){return definition.card*sx;}
        float cellHeight(){return definition.card*sy;}
        private int column(int index){int column=index%definition.columns;return reverse?definition.columns-1-column:column;}
        void draw(GuiGraphics graphics,java.util.List<String> keys,int page,float mx,float my,double clock){
            draw(graphics,keys,page,mx,my,clock,1);
        }
        void draw(GuiGraphics graphics,java.util.List<String> keys,int page,float mx,float my,double clock,float parentAlpha){
            if(parentAlpha<=0)return;
            boolean expanded=begin(graphics,keys.size(),page,parentAlpha);
            if(expanded){
                int hovered=cellAt(mx,my);
                for(int i=0;i<definition.capacity()&&page*definition.capacity()+i<keys.size();i++){
                    var entry=ArmoryClient.entry(keys.get(page*definition.capacity()+i));
                    cards[i].draw(graphics,entry.key(),entry.stack(),column(i)*definition.cell,i/definition.columns*definition.cell,definition.card,i==hovered,clock,parentAlpha);
                }
            }
            graphics.flush();graphics.pose().popPose();
        }
        void drawImages(GuiGraphics graphics,java.util.List<NativeCharacterSelection.Entry> entries,int page,
                        float mx,float my,double clock,float parentAlpha){
            if(parentAlpha<=0)return;
            boolean expanded=begin(graphics,entries.size(),page,parentAlpha);
            if(expanded){
                int hovered=cellAt(mx,my);
                for(int i=0;i<definition.capacity()&&page*definition.capacity()+i<entries.size();i++){
                    var entry=entries.get(page*definition.capacity()+i);
                    cards[i].drawSource(graphics,entry.art(),column(i)*definition.cell,i/definition.columns*definition.cell,definition.card,i==hovered,clock,parentAlpha);
                }
            }
            graphics.flush();graphics.pose().popPose();
        }
        private boolean begin(GuiGraphics graphics,int count,int page,float parentAlpha){
            var data=GuiRenderResources.characterOptions();boolean expanded=motion.value(definition.visible)!=0;
            graphics.flush();graphics.pose().pushPose();graphics.pose().translate(x,y,0);graphics.pose().scale(sx,sy,1);
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            var white=sprite(data.white);RenderSystem.setShaderTexture(0,white.atlasLocation());
            var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);var pose=graphics.pose().last().pose();
            // Native repeated bitmap221 includes the transparent cell gutters.
            // Mini node212 is the original white sprite, tinted by the source.
            float mini=motion.value(definition.miniAlpha);int miniColour=alpha(definition.colour,mini*parentAlpha);
            for(int i=0;i<definition.capacity();i++){
                float xx=column(i)*definition.cell,yy=i/definition.columns*definition.cell;
                if(expanded)rect(out,pose,sprite(definition.tile),xx,yy,xx+definition.cell,yy+definition.cell,alpha(definition.colour,parentAlpha));
                if(mini>0&&page*definition.capacity()+i<count)rect(out,pose,white,xx,yy,xx+definition.card,yy+definition.card,miniColour);
            }
            var mesh=out.build();if(mesh!=null)BufferUploader.drawWithShader(mesh);
            return expanded;
        }
    }

    /** One actual inventory request owns both original item identities. It is
     * moved to the new slots only by that request's server receipt. Resource
     * reload and menu closure retire this display state, not shared resources. */
    static final class Exchange {
        final String token,source,target;
        final ExchangeDefinition definition=GuiRenderResources.characterOptions().exchange;
        final NativeSubclassTransitions.Instance selected=definition.motion.instance(),previous;
        private boolean returned;
        Exchange(String token,String source,String target,boolean occupied,double clock){
            this.token=token;this.source=source;this.target=target;
            previous=occupied?definition.motion.instance():null;
            selected.play("39FE3C46",clock);if(previous!=null)previous.play("FF00F64D",clock);
        }
        void complete(double clock){
            if(returned)return;
            returned=true;selected.play("812ACEA6",clock);if(previous!=null)previous.play("0DD30CAD",clock);
        }
        boolean accept(net.minecraft.nbt.CompoundTag result,double clock){
            if(!token.equals(result.getString("Token")))return true;
            if(!source.equals(result.getString("Source"))||!target.equals(result.getString("Target")))return false;
            complete(clock);return true;
        }
        boolean advance(double clock){
            selected.advance(clock);if(previous!=null)previous.advance(clock);
            return definition==GuiRenderResources.characterOptions().exchange&&(!returned||selected.running()||previous!=null&&previous.running());
        }
        NativeSubclassTransitions.Instance forSlot(String key){
            if(key.equals(returned?target:source))return selected;
            return key.equals(returned?source:target)?previous:null;
        }
    }

    static final class Card {
        private Prepared definition;
        private NativeSubclassTransitions.Instance motion;
        private Component powerText;
        private int displayedPower;
        void drawOption(GuiGraphics g,String key,float x,float y,float size,boolean focused,double clock){
            var art=GuiRenderResources.characterOptions().optionCards.get(key);
            draw(g,ItemStack.EMPTY,art.primary,art.background,x,y,size,focused,clock,null,1);
        }
        void draw(GuiGraphics g,ItemStack stack,float x,float y,float size,boolean focused,double clock){
            draw(g,stack,InspectTheme.gearIcon(stack),null,x,y,size,focused,clock,null,1);
        }
        void draw(GuiGraphics g,String key,ItemStack stack,float x,float y,float size,boolean focused,double clock){
            draw(g,stack,InspectTheme.gearIcon(stack),null,x,y,size,focused,clock,ArmoryClient.exchange(key),1);
        }
        void drawOption(GuiGraphics g,String key,float x,float y,float size,boolean focused,double clock,float opacity){
            var art=GuiRenderResources.characterOptions().optionCards.get(key);
            draw(g,ItemStack.EMPTY,art.primary,art.background,x,y,size,focused,clock,null,opacity);
        }
        void drawSource(GuiGraphics g,IconCard art,float x,float y,float size,boolean focused,double clock,float opacity){
            draw(g,ItemStack.EMPTY,art.primary,art.background,x,y,size,focused,clock,null,opacity);
        }
        void drawEmpty(GuiGraphics g,float x,float y,float size,double clock,float opacity){
            draw(g,ItemStack.EMPTY,null,null,x,y,size,false,clock,null,opacity);
        }
        void draw(GuiGraphics g,String key,ItemStack stack,float x,float y,float size,boolean focused,double clock,float opacity){
            draw(g,stack,InspectTheme.gearIcon(stack),null,x,y,size,focused,clock,ArmoryClient.exchange(key),opacity);
        }
        private void draw(GuiGraphics g,ItemStack stack,ResourceLocation icon,ResourceLocation background,
                          float x,float y,float size,boolean focused,double clock,NativeSubclassTransitions.Instance change,float parentAlpha){
            var prepared=GuiRenderResources.characterOptions();
            if(definition!=prepared){definition=prepared;motion=prepared.labelMotion.instance();powerText=null;}
            motion.update(focused,clock);
            var exchange=prepared.exchange;
            float imageAlpha=parentAlpha*(change==null?1:change.value(exchange.image)),frameAlpha=parentAlpha*(change==null?1:change.value(exchange.frame)),
                    childrenAlpha=parentAlpha*(change==null?1:change.value(exchange.children));
            int imageColour=alpha(0xffffffff,imageAlpha),frameColour=alpha(prepared.frameColour,frameAlpha);
            var white=sprite(prepared.white);
            int light=com.atlanticpho.destiny2mod.light.LightLevelCalculator.getStackLight(stack);
            // The source grey/gold labels are separate children 67/68. MC
            // supplies a normal power label; the original gold selector is not
            // inferred from rarity, catalyst or some unrelated MC component.
            boolean label=icon!=null&&light>0&&com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.equipmentDataDown();
            int[] indices=prepared.grey;
            int labelColour=channel(motion.value(indices[3]))<<24|channel(motion.value(indices[0]))<<16|
                    channel(motion.value(indices[1]))<<8|channel(motion.value(indices[2]));
            float border=size*prepared.frameWidth;
            if(icon==null&&!stack.isEmpty()&&imageAlpha>0&&InspectTheme.gearKey(stack).isEmpty()
                    &&!(stack.getItem() instanceof com.atlanticpho.destiny2mod.armor.D2ArmorPiece)){
                // Non-source MC items retain their actual model, without a
                // generated Destiny icon or fabricated rarity/element artwork.
                g.pose().pushPose();g.pose().translate(x+border,y+border,0);g.pose().scale((size-2*border)/16,(size-2*border)/16,1);g.renderItem(stack,0,0);g.pose().popPose();
            }
            g.flush();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);RenderSystem.setShaderTexture(0,white.atlasLocation());
            var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            var pose=g.pose().last().pose();
            for(var q:prepared.shadow){var r=q.rect;var uv=q.uv;quad(out,pose,sprite(q.sprite),x+r[0]*size,y+r[1]*size,x+r[2]*size,y+r[3]*size,uv[0],uv[1],uv[2],uv[3],alpha(prepared.shadowColour,parentAlpha));}
            if(background!=null)rect(out,pose,sprite(background),x,y,x+size,y+size,imageColour);
            if(icon!=null)rect(out,pose,sprite(icon),x,y,x+size,y+size,imageColour);
            frame(out,pose,white,x,y,size,border,frameColour);
            float labelX=x+size*(1-prepared.labelRight-prepared.labelWidth),labelY=y+size*(1-prepared.labelBottom-prepared.labelHeight);
            if(label)rect(out,pose,white,labelX,labelY,labelX+size*prepared.labelWidth,labelY+size*prepared.labelHeight,alpha(labelColour,childrenAlpha));
            if(!stack.isEmpty()&&ArmoryService.locked(stack)){
                float lx=x+size*(1-prepared.lockRight-prepared.lockWidth),ly=y+size*prepared.lockTop;
                rect(out,pose,sprite(prepared.lock),lx,ly,lx+size*prepared.lockWidth,ly+size*prepared.lockHeight,alpha(0xffffffff,childrenAlpha));
            }
            BufferUploader.drawWithShader(out.buildOrThrow());
            if(label&&channel(childrenAlpha)>=4){
                if(powerText==null||displayedPower!=light){displayedPower=light;powerText=prepared.labelText.text(Integer.toString(light));}
                // Item70 is centred in its own native box, with a24px font
                // override. Scaling the card scales that box, not its text fit.
                float scale=size/prepared.sourceCard;
                g.pose().pushPose();g.pose().translate(labelX,labelY,200);g.pose().scale(scale,scale,1);
                informationText(g,powerText,prepared.labelText,0,childrenAlpha*prepared.labelText.opacity);g.pose().popPose();
            }
            if(change!=null)drawSweep(g,exchange,change,x,y,size,parentAlpha);
        }
    }
    private static void drawSweep(GuiGraphics g,ExchangeDefinition data,NativeSubclassTransitions.Instance change,float x,float y,float size,float parentAlpha){
        float height=change.value(data.height)/data.extent*size,opacity=change.value(data.alpha)*parentAlpha;
        if(height<=0||opacity<=0)return;
        float top=y+change.value(data.y)/data.extent*size;
        g.flush();var mask=sprite(data.mask);
        RenderSystem.enableBlend();RenderSystem.setShader(()->maskShader);RenderSystem.setShaderTexture(0,mask.atlasLocation());
        maskShader.getUniform("MaskRange").set(data.maskRange);
        maskShader.getUniform("MaskAlphaFloor").set(data.maskAlphaFloor);
        var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        rect(out,g.pose().last().pose(),mask,x,top,x+size,top+height,alpha(0xffffffff,opacity));
        BufferUploader.drawWithShader(out.buildOrThrow());RenderSystem.defaultBlendFunc();
    }
    private NativeCharacterOptions(){}
}
