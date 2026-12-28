package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.gui.NativeCharacterSelection.Entry;
import com.atlanticpho.destiny2mod.client.input.ArmorInput;
import com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.config.ClientConfig;
import com.atlanticpho.destiny2mod.config.ClientConfig.EmoteDirection;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.mobility.EmoteService;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Collection inventory and action dispatch are separate. Local direction
 * preferences refer to the data keys, never to a transient position in a grid. */
public final class CharacterCollectionScreen extends Screen implements GuardianMenuSession.Child {
    private static final EmoteDirection[] DIRECTIONS=EmoteDirection.values();
    private final Screen parent;
    private final String titleKey;
    private final boolean readOnly;
    private final long opened=System.nanoTime();
    private final NativeItemTooltip tooltip=new NativeItemTooltip();
    private final NativeCharacterOptions.Card[] slots=cards(DIRECTIONS.length);
    private final Entry[] equipped=new Entry[DIRECTIONS.length];
    private final Component[] arrows=new Component[DIRECTIONS.length];
    private NativeCharacterOptions.Card[] cards;
    private NativeCharacterSelection.Prepared source;
    private GuardianClass kind;
    private InspectTheme theme;
    private List<Entry> entries;
    private final NativeCharacterOptions.Card pending=new NativeCharacterOptions.Card();
    private Entry selected,preview;
    private long previewStart;
    private int previewAction;
    private void endPreview(){
        long now=System.nanoTime();
        int exit=EmoteService.releaseAction(previewAction,kind.getSerializedName(),(long)((now-previewStart)/50_000_000L));
        if(exit==EmoteService.STOP){preview=null;return;}
        previewAction=exit;
        previewStart=now;
    }
    private int first;
    private Component heading;

    public CharacterCollectionScreen(Screen parent){this(parent,"emotes");}
    CharacterCollectionScreen(Screen parent,String category){
        super(Component.literal(GuiRenderResources.itemTooltips().items().get("option/"+category).name()
                .text(net.minecraft.client.Minecraft.getInstance().options.languageCode.startsWith("zh"))));
        this.parent=parent;
        titleKey="option/"+category;
        readOnly=category.equals("finisher");
    }
    private static NativeCharacterOptions.Card[] cards(int length){
        var result=new NativeCharacterOptions.Card[length];
        for(int i=0;i<length;i++)result[i]=new NativeCharacterOptions.Card();
        return result;
    }
    private static int key(EmoteDirection direction){
        return switch(direction){
            case UP->GLFW.GLFW_KEY_UP;
            case RIGHT->GLFW.GLFW_KEY_RIGHT;
            case DOWN->GLFW.GLFW_KEY_DOWN;
            case LEFT->GLFW.GLFW_KEY_LEFT;
        };
    }
    @Override public Screen parent(){return parent;}
    @Override protected void init(){theme=new InspectTheme(width,height);sync();}
    private void sync(){
        var current=GuiRenderResources.characterSelection();
        var playerKind=minecraft.player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        if(source==current&&playerKind==kind)return;
        source=current;kind=playerKind;selected=null;preview=null;first=0;tooltip.hide();
        entries=readOnly?source.finishers():source.collection().get(kind);
        cards=cards(Math.min(source.layout().capacity(),entries.size()));
        var tips=GuiRenderResources.itemTooltips();
        var name=tips.items().get(titleKey).name().text(minecraft.options.languageCode.startsWith("zh"));
        heading=Component.literal(name).withStyle(tips.layout().title().style());
        if(readOnly)return;
        var fontStyle=GuiRenderResources.characterOptions().navigation().inputFont();
        for(var d:DIRECTIONS){
            var input=InputConstants.Type.KEYSYM.getOrCreate(key(d));
            arrows[d.ordinal()]=Component.literal(Character.toString(NativeSkillTooltip.inputGlyphCode(input))).withStyle(fontStyle);
            equipped[d.ordinal()]=source.resolveSlot(kind,d,ClientConfig.emote(kind,d).get());
        }
    }
    private void perform(Entry entry){
        if(entry==null)return;
        minecraft.setScreen(null);
        EmoteClient.request(entry.emoteAction());
    }
    private void assign(EmoteDirection direction,Entry entry){
        if(entry!=null&&source.resolveSlot(kind,direction,entry.key())!=entry)return;
        var binding=ClientConfig.emote(kind,direction);
        var value=entry==null?"":entry.key();
        if(!binding.get().equals(value)){binding.set(value);binding.save();}
        equipped[direction.ordinal()]=entry;selected=null;
    }
    private void activate(EmoteDirection direction){
        if(selected!=null)assign(direction,selected);
        else perform(equipped[direction.ordinal()]);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        boolean back=key==GLFW.GLFW_KEY_ESCAPE||GuardianMenuKeys.matches(GuardianMenuKeys.BACK,key,scan);
        if(back&&preview!=null){endPreview();return true;}
        if(back&&selected!=null){selected=null;return true;}
        if(GuardianMenuKeys.closeMatches(EmoteClient.KEY,key,scan)||back){
            onClose();return true;
        }
        if(GuardianMenuKeys.closeMatches(ArmorInput.KEY,key,scan)){minecraft.setScreen(null);return true;}
        if(minecraft.player==null)return false;
        sync();
        if(preview!=null){endPreview();return true;}
        if(readOnly){
            if(key==GLFW.GLFW_KEY_PAGE_DOWN||key==GLFW.GLFW_KEY_RIGHT)return page(1);
            if(key==GLFW.GLFW_KEY_PAGE_UP||key==GLFW.GLFW_KEY_LEFT)return page(-1);
            return super.keyPressed(key,scan,modifiers);
        }
        if(key==GLFW.GLFW_KEY_DELETE){minecraft.setScreen(null);EmoteClient.request(EmoteService.STOP);return true;}
        for(var d:DIRECTIONS)if(key==key(d)){activate(d);return true;}
        for(int i=0;i<Math.min(Math.min(entries.size()-first,cards.length),minecraft.options.keyHotbarSlots.length);i++)
            if(GuardianMenuKeys.closeMatches(minecraft.options.keyHotbarSlots[i],key,scan)){perform(entries.get(first+i));return true;}
        return super.keyPressed(key,scan,modifiers);
    }
    @Override public boolean mouseScrolled(double mx,double my,double dx,double dy){
        if(minecraft.player==null||preview!=null||dy==0)return false;
        sync();
        return page(dy<0?1:-1);
    }
    private boolean page(int step){
        int next=source.layout().turn(first,entries.size(),step);
        if(next==first)return false;
        first=next;selected=null;tooltip.hide();return true;
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button>1)return keyPressed(-100-button,0,0);
        if(minecraft.player==null)return false;
        sync();
        if(preview!=null){endPreview();return true;}
        if(readOnly)return false;
        var layout=source.layout();
        float x=(float)((mx-theme.ox)/theme.scale),y=(float)((my-theme.oy)/theme.scale);
        int index=layout.cell(x,y,entries.size()-first);
        if(index>=0){
            Entry item=entries.get(first+index);
            if(button==0)selected=selected==item?null:item;
            else {preview=item;previewAction=item.emoteAction();previewStart=System.nanoTime();tooltip.hide();}
            return true;
        }
        var direction=layout.direction(x,y);
        if(direction!=null){
            if(button==0)activate(direction);else assign(direction,null);
            return true;
        }
        selected=null;return false;
    }
    @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){}
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(minecraft.player==null)return;
        sync();
        float x=(mx-theme.ox)/theme.scale,y=(my-theme.oy)/theme.scale;
        var l=source.layout();
        int hovered=l.cell(x,y,entries.size()-first);
        var direction=readOnly?null:l.direction(x,y);
        var current=hovered>=0?entries.get(first+hovered):direction==null?null:equipped[direction.ordinal()];
        double clock=(System.nanoTime()-opened)*1e-6;
        NativeCharacterOptions.drawBackdrop(g,width,height);
        theme.push(g);
        if(preview!=null){
            var pose=EmoteClient.sampleAt(previewAction,kind.getSerializedName(),(System.nanoTime()-previewStart)*2e-8f);
            if(pose!=null){
                g.flush();
                NativeCharacterScene.preview(g,width,height,pose);
                theme.pop(g);
                return;
            }
            preview=null;
        }
        if(selected!=null)pending.drawSource(g,selected.art(),l.centreX()-l.card()/2,l.centreY()-l.card()/2,l.card(),false,clock,1);
        for(int i=0;i<Math.min(cards.length,entries.size()-first);i++){
            var entry=entries.get(first+i);
            cards[i].drawSource(g,entry.art(),l.x(i),l.y(i),l.card(),i==hovered||entry==selected,clock,1);
        }
        if(!readOnly)for(var d:DIRECTIONS){
            float sx=l.x(d,l.radius())-l.card()/2,sy=l.y(d,l.radius())-l.card()/2;
            int index=d.ordinal();var entry=equipped[index];
            if(entry==null)slots[index].drawEmpty(g,sx,sy,l.card(),clock,1);
            else slots[index].drawSource(g,entry.art(),sx,sy,l.card(),direction==d,clock,1);
        }
        g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);
        g.drawString(font,heading,Math.round(l.titleX()*3),Math.round(l.titleY()*3),0xffffffff,false);
        if(!readOnly)for(var d:DIRECTIONS){
            var glyph=arrows[d.ordinal()];
            g.drawString(font,glyph,Math.round(l.x(d,l.keyRadius())*3-font.width(glyph)/2f),
                    Math.round(l.y(d,l.keyRadius())*3-GuiRenderResources.characterOptions().navigation().inputHeight()*1.5f),0xffffffff,false);
        }
        g.pose().popPose();theme.pop(g);
        super.render(g,mx,my,dt);
        if(current==null){tooltip.hide();return;}
        NativeItemTooltip.Option action;
        float left,top;
        if(hovered>=0){
            left=l.x(hovered);top=l.y(hovered);
            action=readOnly?NativeItemTooltip.Option.DISPLAY:current==selected?
                    NativeItemTooltip.Option.DESELECT:NativeItemTooltip.Option.SELECT;
        }else{
            left=l.x(direction,l.radius())-l.card()/2;top=l.y(direction,l.radius())-l.card()/2;
            action=selected==null?NativeItemTooltip.Option.PERFORM:
                    source.resolveSlot(kind,direction,selected.key())==selected?
                    NativeItemTooltip.Option.ASSIGN:NativeItemTooltip.Option.UNASSIGN;
        }
        if(current.tooltip()==null){
            tooltip.hide();
            var name=Component.translatable("item.destiny2mod."+current.key().substring("collection/".length()));
            g.renderTooltip(font,name,mx,my);
            return;
        }
        tooltip.option(g,theme,width,height,mx,my,current.tooltip(),action,left,top,l.card(),l.card());
    }
}
