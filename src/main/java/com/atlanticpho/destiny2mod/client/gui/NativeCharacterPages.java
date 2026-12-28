package com.atlanticpho.destiny2mod.client.gui;

import com.google.gson.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import java.io.IOException;

/** The character sheet's equipment and appearance pages share one cinematic
 * owner. Only page-local CUI values change; resource definitions remain owned
 * by the reload generation. Inventory identities are supplied by MC. */
final class NativeCharacterPages {
    record Rect(float x,float y,float width,float height) {
        boolean contains(float px,float py){return px>=x&&px<x+width&&py>=y&&py<y+height;}
    }
    record Slot(String key,Rect rect) {}
    record Page(NativeSubclassTransitions.Layout tracks,String enter,String exit,String sceneEnter,String previousSceneExit,float pointerGain,
                int contentAlpha,int controlAlpha,int highlightAlpha,int arrowAlpha,int lineScale,
                Rect hit,Rect line,Rect arrow,boolean flipY,float lineAlpha) {}
    record Prepared(Page[] pages,Slot[] slots,NativeSubclassScene.Viewport appearanceViewport,
                    ResourceLocation line,ResourceLocation arrow,ResourceLocation white,
                    ResourceLocation customization,Rect customizationRect) {}

    static Prepared prepare(ResourceManager manager)throws IOException{
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/pages.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var root=JsonParser.parseReader(reader).getAsJsonObject();var layouts=NativeSubclassTransitions.prepare(root);
            float scale=360/NativeSubclassScene.positive(root.getAsJsonArray("canvas").get(1));
            var rows=root.getAsJsonArray("pages");if(rows.size()!=2)throw new IOException("Character page pair missing");
            var pages=new Page[rows.size()];
            for(int i=0;i<pages.length;i++){
                var row=rows.get(i).getAsJsonObject();String key=row.get("key").getAsString();var c=row.getAsJsonObject("control");
                var tracks=layouts.get(key);
                pages[i]=new Page(tracks,nullableString(c,"enter_event"),nullableString(c,"exit_event"),
                        row.get("scene_enter").getAsString(),row.get("previous_scene_exit").getAsString(),
                        NativeSubclassScene.finite(row.get("pointer_gain")),
                        tracks.index(row.get("content_node").getAsInt(),NativeSubclassTransitions.ALPHA),
                        c.get("opacity_node").isJsonNull()?-1:tracks.index(c.get("opacity_node").getAsInt(),NativeSubclassTransitions.ALPHA),
                        tracks.index(c.get("highlight_node").getAsInt(),NativeSubclassTransitions.ALPHA),
                        tracks.index(c.get("arrow_node").getAsInt(),NativeSubclassTransitions.ALPHA),
                        tracks.index(c.get("loop_node").getAsInt(),NativeSubclassTransitions.SCALE_Y),
                        rect(c.getAsJsonArray("hit"),scale),rect(c.getAsJsonArray("line"),scale),rect(c.getAsJsonArray("arrow"),scale),
                        c.get("flip_y").getAsBoolean(),NativeSubclassScene.finite(c.get("line_alpha")));
            }
            var supplied=root.getAsJsonArray("slots");var slots=new Slot[supplied.size()];
            for(int i=0;i<slots.length;i++){
                var row=supplied.get(i).getAsJsonObject();float size=NativeSubclassScene.positive(row.get("size"))*scale;
                slots[i]=new Slot(row.get("key").getAsString(),new Rect(NativeSubclassScene.finite(row.get("x"))*scale,NativeSubclassScene.finite(row.get("y"))*scale,size,size));
            }
            var view=rect(root.getAsJsonArray("appearance_viewport"),1);var art=root.getAsJsonObject("sprites");var custom=root.getAsJsonObject("customization");
            return new Prepared(pages,slots,new NativeSubclassScene.Viewport(view.x,view.y,view.width,view.height),
                    sprite(art,"line"),sprite(art,"arrow"),sprite(art,"white"),sprite(custom,"sprite"),rect(custom.getAsJsonArray("rect"),scale));
        }
    }
    private static String nullableString(JsonObject row,String key){var value=row.get(key);return value.isJsonNull()?null:value.getAsString();}
    private static ResourceLocation sprite(JsonObject row,String key){return ResourceLocation.parse(row.get(key).getAsString());}
    private static Rect rect(JsonArray row,float scale){
        if(row.size()!=4)throw new IllegalArgumentException("Character page rectangle arity");
        return new Rect(NativeSubclassScene.finite(row.get(0))*scale,NativeSubclassScene.finite(row.get(1))*scale,
                NativeSubclassScene.positive(row.get(2))*scale,NativeSubclassScene.positive(row.get(3))*scale);
    }

    static final class Display {
        private Prepared definition;
        private NativeSubclassTransitions.Instance[] values;
        private NativeSubclassScene.Transition[] scenes;
        private boolean[] sceneStarted;
        private boolean[] focused;
        private NativeCharacterOptions.Card[] cards;
        private NativeCharacterSelection.Instance[] grids;
        private NativeCharacterSelection.Bucket[] buckets;
        private int expanded=-1,emblemSlot=-1;
        private com.atlanticpho.destiny2mod.menu.GuardianNamecards.State displayedCards;
        private boolean appearance,initialized,exiting;
        private net.minecraft.network.chat.Component down,up;
        private double clock;
        private void prepare(){
            var next=NativeSubclassScene.characterPages();if(next==definition)return;
            down=NativeCharacterOptions.navigationInput(GuardianMenuKeys.APPEARANCE_DOWN);
            up=NativeCharacterOptions.navigationInput(GuardianMenuKeys.APPEARANCE_UP);
            downKey=keyBounds(next.pages[0]);upKey=keyBounds(next.pages[1]);
            definition=next;values=new NativeSubclassTransitions.Instance[next.pages.length];focused=new boolean[next.pages.length];initialized=false;
            scenes=new NativeSubclassScene.Transition[next.pages.length];sceneStarted=new boolean[next.pages.length];
            for(int i=0;i<next.pages.length;i++)values[i]=next.pages[i].tracks.instance();
            for(int i=0;i<scenes.length;i++)scenes[i]=new NativeSubclassScene.Transition();
            expanded=emblemSlot=-1;displayedCards=null;
            cards=new NativeCharacterOptions.Card[next.slots.length];
            grids=new NativeCharacterSelection.Instance[cards.length];
            buckets=new NativeCharacterSelection.Bucket[cards.length];
            var selection=GuiRenderResources.characterSelection();
            for(int i=0;i<cards.length;i++){
                cards[i]=new NativeCharacterOptions.Card();
                if(next.slots[i].key.equals("emblem")){
                    emblemSlot=i;
                    grids[i]=new NativeCharacterSelection.Instance();
                    continue;
                }
                buckets[i]=selection.buckets().get(next.slots[i].key);
                if(buckets[i]!=null&&buckets[i].replacementGrid())grids[i]=new NativeCharacterSelection.Instance();
            }
        }
        void update(float x,float y,double clock){
            prepare();this.clock=clock;
            if(!initialized){initialized=true;if(!exiting){int page=appearance?1:0;show(page,true,clock);sceneStarted[page]=true;scenes[page].prepare(nanos(clock));}}
            for(int i=0;i<definition.pages.length;i++){
                values[i].advance(clock);
                if(sceneStarted[i])scenes[i].advance(nanos(clock));
                focus(i,!exiting&&(i==1)==appearance&&hitControl(i,x,y),clock);
            }
            if(sceneStarted[1]&&!sceneRetired(1))updateBuckets(x,y-offsetY(1));
        }
        private void updateBuckets(float x,float y){
            var state=GuardianMenuSession.namecards();
            if(emblemSlot>=0&&state!=displayedCards){
                buckets[emblemSlot]=GuiRenderResources.characterSelection().emblems(state);
                displayedCards=state;
            }
            int hovered=-1;
            if(appearance&&!exiting){
                for(int i=0;i<buckets.length;i++)if(grids[i]!=null&&definition.slots[i].rect.contains(x,y)){hovered=i;break;}
                if(hovered<0&&expanded>=0){
                    var r=definition.slots[expanded].rect;
                    if(grids[expanded].retains(x,y,r.x,r.y))hovered=expanded;
                }
            }
            expanded=hovered;
            for(int i=0;i<buckets.length;i++)if(grids[i]!=null){
                var r=definition.slots[i].rect;
                grids[i].update(buckets[i],expanded==i,r.x,r.y,360,clock);
            }
        }
        boolean scroll(float x,float y,double delta){
            return appearance&&!exiting&&expanded>=0&&grids[expanded].scroll(x,y-offsetY(1),delta);
        }
        String emblemAt(float x,float y){
            if(!appearance||exiting||expanded<0||expanded!=emblemSlot||displayedCards!=GuardianMenuSession.namecards())return null;
            var entry=grids[expanded].entryAt(x,y-offsetY(1));
            return entry==null?null:entry.key();
        }
        boolean tooltip(NativeItemTooltip tip,GuiGraphics g,InspectTheme theme,int width,int height,int mx,int my,float x,float y){
            if(!appearance||exiting)return false;
            float offset=offsetY(1);
            if(expanded>=0){
                var entry=grids[expanded].entryAt(x,y-offset);
                if(entry!=null){
                    var grid=grids[expanded].grid();
                    int cell=grid.cellAt(x,y-offset);
                    var action=expanded==emblemSlot?NativeItemTooltip.Option.EQUIP:NativeItemTooltip.Option.DISPLAY;
                    tip.option(g,theme,width,height,mx,my,entry.tooltip(),action,
                            grid.cellX(cell),grid.cellY(cell)+offset,grid.cellWidth(),grid.cellHeight());
                    return true;
                }
            }
            for(int index=0;index<buckets.length;index++){
                var bucket=buckets[index];var r=definition.slots[index].rect;
                var key=definition.slots[index].key;
                if((key.equals("sparrows")||key.equals("ship"))&&r.contains(x,y-offset)){
                    tip.hide();
                    var mc=net.minecraft.client.Minecraft.getInstance();
                    String id=com.atlanticpho.destiny2mod.collection.CollectionCatalogue.selected(mc.player,key.equals("ship")?"ship":"sparrow");
                    String name=id.isEmpty()?(key.equals("ship")?"飞船":"快雀"):com.atlanticpho.destiny2mod.collection.CollectionCatalogue.ENTRIES.get(id).name();
                    g.renderTooltip(mc.font,net.minecraft.network.chat.Component.literal(name+" · 右键查看机灵、快雀和飞船"),mx,my);
                    return true;
                }
                if(bucket==null||bucket.sourceEntry()==null||!r.contains(x,y-offset))continue;
                var action=collection(bucket.key())?NativeItemTooltip.Option.COLLECTION:NativeItemTooltip.Option.EQUIPPED;
                tip.option(g,theme,width,height,mx,my,bucket.sourceEntry().tooltip(),action,r.x,r.y+offset,r.width,r.height);
                return true;
            }
            return false;
        }
        static boolean collection(String key){return key.equals("emotes")||key.equals("finisher");}
        private void focus(int page,boolean next,double clock){
            if(focused[page]==next)return;
            focused[page]=next;values[page].dispatch(next?"01E4E6D8":"CAFCD803",clock);
        }
        private void show(int page,boolean visible,double clock){
            var row=definition.pages[page];
            if(!visible)focus(page,false,clock);
            values[page].dispatch(visible?"8803E48B":"B1AC8748",clock);
            String controlEvent=visible?row.enter:row.exit;
            if(controlEvent!=null)values[page].dispatch(controlEvent,clock);
        }
        void reopen(){definition=null;exiting=false;}
        boolean appearance(){return appearance;}
        void select(boolean lower,double clock){
            update(-1,-1,clock);if(exiting||appearance==lower)return;
            int previous=appearance?1:0,next=lower?1:0;
            // c_screen_loader_component:1026 enters the requested screen;
            // 1030 is sent to the PREVIOUS screen, not the incoming one.
            scenes[previous].event(definition.pages[next].previousSceneExit,nanos(clock));
            sceneStarted[next]=true;scenes[next].event(definition.pages[next].sceneEnter,nanos(clock));
            show(previous,false,clock);appearance=lower;show(next,true,clock);
            updateBuckets(-1,-1);
        }
        void requestExit(double clock){
            update(-1,-1,clock);if(exiting)return;
            exiting=true;show(appearance?1:0,false,clock);
            for(int i=0;i<scenes.length;i++)if(sceneStarted[i])scenes[i].requestExit(nanos(clock));
        }
        boolean exitComplete(double clock){
            if(!exiting)return false;
            for(var state:values){state.advance(clock);if(state.running())return false;}
            for(int i=0;i<scenes.length;i++)if(sceneStarted[i]&&!scenes[i].exitComplete(nanos(clock)))return false;
            return true;
        }
        private static long nanos(double clock){return (long)(clock*1e6);}
        float opacity(int page){return sceneStarted[page]?values[page].value(definition.pages[page].contentAlpha)*scenes[page].opacity():0;}
        float offsetY(int page){return sceneStarted[page]?scenes[page].matrix().m31():0;}
        boolean sceneVisible(int page){return sceneStarted[page]&&scenes[page].visible()&&scenes[page].opacity()>0;}
        boolean sceneRetired(int page){return sceneStarted[page]&&!scenes[page].visible();}
        float sceneOpacity(int page){return scenes[page].opacity();}
        org.joml.Matrix4f sceneMatrix(int page){return scenes[page].matrix();}
        NativeSubclassScene.Viewport viewport(int page,NativeSubclassScene.Viewport equipment){return page==1?definition.appearanceViewport:equipment;}
        void pushContent(GuiGraphics graphics,int page){graphics.pose().pushPose();graphics.pose().mulPose(scenes[page].matrix());}
        private Rect downKey,upKey;
        private static Rect keyBounds(Page c){
            var nav=GuiRenderResources.characterOptions().navigation();
            var arrow=c.arrow;
            return new Rect(arrow.x+(arrow.width-nav.inputWidth())/2,
                    c.flipY?arrow.y-nav.cellHeight():arrow.y+arrow.height,nav.inputWidth(),nav.cellHeight());
        }
        private boolean hitControl(int page,float x,float y){
            var c=definition.pages[page];
            return c.hit.contains(x,y)||c.arrow.contains(x,y)||(page==0?downKey:upKey).contains(x,y);
        }
        boolean toggleAt(float x,float y){return !exiting&&hitControl(appearance?1:0,x,y);}
        String optionAt(float x,float y){
            if(!appearance||exiting)return "";
            y-=offsetY(1);
            for(var slot:definition.slots)if(slot.rect.contains(x,y))return slot.key;
            return "";
        }
        void drawAppearance(GuiGraphics graphics,float x,float y){
            float opacity=opacity(1);if(opacity<=0)return;
            y-=offsetY(1);pushContent(graphics,1);
            for(int i=0;i<cards.length;i++){
                var slot=definition.slots[i];var r=slot.rect;
                var entry=buckets[i]==null?null:buckets[i].sourceEntry();
                if(slot.key.equals("sparrows")||slot.key.equals("ship")){
                    String id=com.atlanticpho.destiny2mod.collection.CollectionCatalogue.selected(
                            net.minecraft.client.Minecraft.getInstance().player,slot.key.equals("ship")?"ship":"sparrow");
                    if(!id.isEmpty())entry=GuiRenderResources.characterSelection().entries().get(id);
                }
                boolean equipped=entry!=null||GuiRenderResources.characterOptions().optionCards().containsKey(slot.key);
                boolean focused=appearance&&!exiting&&equipped&&r.contains(x,y);
                if(entry!=null)cards[i].drawSource(graphics,entry.art(),r.x,r.y,r.width,focused,clock,opacity);
                else if(equipped)cards[i].drawOption(graphics,slot.key,r.x,r.y,r.width,focused,clock,opacity);
                else cards[i].drawEmpty(graphics,r.x,r.y,r.width,clock,opacity);
            }
            for(var grid:grids)if(grid!=null)grid.draw(graphics,x,y,clock,opacity);
            // Its original art is visible; it does not open ArmorModsScreen,
            // whose gameplay is different from native appearance customization.
            drawSprite(graphics,definition.customization,definition.customizationRect,opacity,false,1);
            graphics.pose().popPose();
        }
        void drawControl(GuiGraphics graphics){
            int page=appearance?1:0;var c=definition.pages[page];var state=values[page];
            float alpha=c.controlAlpha<0?1:state.value(c.controlAlpha);
            drawSprite(graphics,definition.line,c.line,c.lineAlpha*alpha,false,state.value(c.lineScale));
            drawSprite(graphics,definition.white,c.line,state.value(c.highlightAlpha)*alpha,false,1);
            drawSprite(graphics,definition.arrow,c.arrow,state.value(c.arrowAlpha)*alpha,c.flipY,1);
            // MC keybinding adapter. Keep the glyph clear of the animated divider.
            var key=appearance?upKey:downKey;
            NativeCharacterOptions.drawNavigationInput(graphics,appearance?up:down,key.x,key.y,alpha);
        }
    }
    private static void drawSprite(GuiGraphics graphics,ResourceLocation id,Rect r,float opacity,boolean flipY,float scaleY){
        if(opacity<=0)return;
        graphics.flush();var texture=NativeCharacterOptions.sprite(id);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0,texture.atlasLocation());
        var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        // CUI transforms use the authored pivot (250,0), so only the line's
        // height changes; no hand-written pulse or centre-origin correction.
        NativeCharacterOptions.quad(out,graphics.pose().last().pose(),texture,r.x,r.y,r.x+r.width,r.y+r.height*scaleY,
                0,flipY?1:0,1,flipY?0:1,Math.round(Math.clamp(opacity,0,1)*255)<<24|0xffffff);
        BufferUploader.drawWithShader(out.buildOrThrow());
    }
    private NativeCharacterPages(){}
}
