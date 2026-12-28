package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import com.atlanticpho.destiny2mod.client.GuardianSkillIcons;
import com.atlanticpho.destiny2mod.client.CharacterSubclassArt;
import com.atlanticpho.destiny2mod.network.GuardianLoadoutRequest;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import java.io.IOException;
import java.util.EnumMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

/** The character sheet's equipped slot, other family and single-element flyout. */
final class CharacterSubclassSelector {
    private static ShaderInstance outlineShader;

    static void registerOutlineShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.withDefaultNamespace("d2_native_cui_outline"), DefaultVertexFormat.POSITION_TEX),
                shader -> outlineShader = shader);
    }
    private static final GuardianElement PRISM = GuardianElement.PRISMATIC;
    // 80C0E2B0: node602 margin(-192,32), then five 96px cards at these local offsets.
    private static final int[] FLYOUT_X = {-172, -224, -224, -276, -328};
    private static final int[] FLYOUT_Y = {0, -52, 52, 0, 54};
    private static final GuardianElement[] DISPLAY_ORDER = {GuardianElement.ARC, GuardianElement.SOLAR,
            GuardianElement.VOID, GuardianElement.STRAND, GuardianElement.STASIS};
    // Source widget sizes are authored on a 1080-high canvas.
    private static final int MAIN_SIZE = 160, OPTION_SIZE = 96, SWITCH_SIZE = 68, NORMAL_MARK_SIZE = 30;
    private static final int MAIN_X = 519, CENTER_Y = 234;
    private static final int SWITCH_X = MAIN_X - MAIN_SIZE / 2 + 180 + SWITCH_SIZE / 2;

    private final InspectTheme theme;
    private final Consumer<GuardianElement> inspect;
    private final Mark ordinary, prism;
    private final EnumMap<GuardianElement,Mark> alternatives = new EnumMap<>(GuardianElement.class);
    private GuardianElement equipped;
    private GuardianClass guardianClass;
    private boolean expanded;
    private float pageAlpha=1,pageOffsetY;
    private boolean pageActive=true,pageShown;
    void page(float alpha,boolean active,float offsetY){
        pageAlpha=alpha;pageOffsetY=offsetY;pageActive=active;ordinary.active=prism.active=active;
        if(!active)for(var mark:alternatives.values()){mark.active=false;mark.setFocused(false);}
    }
    private final NativeSkillTooltip tooltip = new NativeSkillTooltip();
    private NativeSubclassTransitions.Layout flyoutDefinition;
    private NativeSubclassTransitions.Instance flyout;
    private int flyoutScaleX,flyoutScaleY,collapsedAlpha,outlineAlpha;
    private final int[] choiceAlphas=new int[5];
    private NativeSubclassTransitions.Layout prismDefinition;
    private NativeSubclassTransitions.Instance prismLoop;
    private int prismRotation,prismRadius,prismScaleX,prismScaleY,haloScaleX,haloScaleY;
    private final int[] prismColour=new int[4];
    private final int[] outlineRotations=new int[4],outlineWidths=new int[4],outlineHeights=new int[4];

    CharacterSubclassSelector(InspectTheme theme, Consumer<Button> add, Consumer<GuardianElement> inspect) {
        this.theme = theme;
        this.inspect = inspect;
        ordinary = new Mark(null, Component.translatable("gui.destiny2mod.configure_abilities"));
        prism = new Mark(PRISM, Component.literal(PRISM.label()));
        add.accept(ordinary);
        add.accept(prism);
        for (var element : GuardianElement.values()) {
            if (element == PRISM) continue;
            var candidate = new Mark(element, Component.literal(element.label()));
            alternatives.put(element, candidate);
            add.accept(candidate);
        }
    }

    void update(double mx, double my) {
        var state = GuardianSkillClient.elementalLoadout;
        if (state == null || pageAlpha<=0) {
            pageShown=false;
            equipped = null;
            ordinary.visible = prism.visible = expanded = false;
            for (var mark : alternatives.values()) mark.visible = false;
            return;
        }
        boolean mixed = state.element() == PRISM;
        if (!pageShown || equipped != state.element() || guardianClass != state.guardianClass())
            layout(state.guardianClass(), state.element());
        pageShown=true;
        ordinary.place(mixed ? SWITCH_X : MAIN_X, CENTER_Y, mixed ? SWITCH_SIZE : MAIN_SIZE);
        prism.place(mixed ? MAIN_X : SWITCH_X, CENTER_Y, mixed ? MAIN_SIZE : SWITCH_SIZE);
        boolean keyboard = Minecraft.getInstance().getLastInputType().isKeyboard();
        boolean focus = keyboard && ordinary.isFocused();
        for (var mark : alternatives.values()) focus |= keyboard && mark.visible && mark.isFocused();
        float unit=theme.scale/3f;
        boolean inTray = mx >= theme.ox+(MAIN_X-376)*unit && mx < theme.ox+(mixed?SWITCH_X+34:MAIN_X+80)*unit
                && my >= theme.oy+(CENTER_Y-100)*unit+pageOffsetY*theme.scale && my < theme.oy+(CENTER_Y+102)*unit+pageOffsetY*theme.scale;
        expanded = pageActive && (keyboard ? focus : ordinary.isMouseOver(mx,my) || expanded && inTray && !prism.isMouseOver(mx,my));
        ordinary.active=prism.active=pageActive;
        prepareFlyout();
        preparePrismLoop();
        // MC clock adapter, shared with the skill page; the source key durations are retained.
        double clock=net.minecraft.Util.getMillis();
        flyout.update(expanded,clock);
        // 80C0E2A5 item45:531 -> imported controller1:1546.
        // DC78F0 updates hit-owner bit7; C730E0 retires the opposite event and starts this one.
        prismLoop.update(pageActive&&!mixed&&prism.showDetails(mx,my),clock);
        float sx=flyout.value(flyoutScaleX),sy=flyout.value(flyoutScaleY);
        for (var branch : DISPLAY_ORDER) {
            var mark=alternatives.get(branch);
            if(mark.branch==equipped){mark.visible=false;continue;}
            int slot=mark.flyoutSlot;
            mark.place(MAIN_X-80+(FLYOUT_X[slot]+80)*sx,CENTER_Y+FLYOUT_Y[slot]*sy,
                    OPTION_SIZE*sx,OPTION_SIZE*sy);
            mark.visible = flyout.value(choiceAlphas[slot])>0;
            mark.active = expanded;
            if (!mark.active) mark.setFocused(false);
        }
    }

    private void prepareFlyout(){
        var definition=GuardianSkillIcons.transition("80C0E2B0");
        if(definition==flyoutDefinition&&flyout!=null)return;
        flyoutDefinition=definition;flyout=definition.instance();
        flyoutScaleX=definition.index(602,NativeSubclassTransitions.SCALE_X);
        flyoutScaleY=definition.index(602,NativeSubclassTransitions.SCALE_Y);
        collapsedAlpha=definition.index(604,NativeSubclassTransitions.ALPHA);
        outlineAlpha=definition.index(612,NativeSubclassTransitions.ALPHA);
        for(int i=0;i<choiceAlphas.length;i++)choiceAlphas[i]=definition.index(617+6*i,NativeSubclassTransitions.ALPHA);
    }

    private void preparePrismLoop(){
        var definition=GuardianSkillIcons.transition("80C0E299");
        if(definition==prismDefinition&&prismLoop!=null)return;
        prismDefinition=definition;prismLoop=definition.instance();
        prismRotation=definition.index(3,NativeSubclassTransitions.ROTATION);
        prismRadius=definition.index(22,NativeSubclassTransitions.ALPHA);
        prismScaleX=definition.index(3,NativeSubclassTransitions.SCALE_X);
        prismScaleY=definition.index(3,NativeSubclassTransitions.SCALE_Y);
        haloScaleX=definition.index(4,NativeSubclassTransitions.SCALE_X);
        haloScaleY=definition.index(4,NativeSubclassTransitions.SCALE_Y);
        for(int i=0;i<prismColour.length;i++)prismColour[i]=definition.index(2,NativeSubclassTransitions.COLOUR,i);
        for(int i=0;i<outlineRotations.length;i++){
            outlineRotations[i]=definition.index(6+4*i,NativeSubclassTransitions.ROTATION);
            outlineWidths[i]=definition.index(8+4*i,NativeSubclassTransitions.WIDTH);
            outlineHeights[i]=definition.index(8+4*i,NativeSubclassTransitions.HEIGHT);
        }
    }

    void layout(GuardianClass kind, GuardianElement element) {
        guardianClass = kind;
        equipped = element;
        boolean mixed = element == PRISM;
        ordinary.place(mixed ? SWITCH_X : MAIN_X, CENTER_Y, mixed ? SWITCH_SIZE : MAIN_SIZE);
        prism.place(mixed ? MAIN_X : SWITCH_X, CENTER_Y, mixed ? MAIN_SIZE : SWITCH_SIZE);
        ordinary.visible = prism.visible = true;
        int i = 0;
        for (var branch : DISPLAY_ORDER) {
            var mark=alternatives.get(branch);
            mark.visible = false;
            mark.setFocused(false);
            if (mark.branch == element) continue;
            mark.flyoutSlot=i;
            mark.place(MAIN_X+FLYOUT_X[i], CENTER_Y+FLYOUT_Y[i], OPTION_SIZE);
            i++;
        }
        expanded = false;
        flyout=null;
    }

    private void activate(Mark mark) {
        if (mark == ordinary) {
            expanded = true;
        } else if (mark.branch != equipped) {
            NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,mark.branch.ordinal()));
        }
    }
    private final class Mark extends Button {
        final GuardianElement branch;
        int flyoutSlot=-1;
        Mark(GuardianElement branch, Component label) {
            super(0,0,1,1,label,b -> activate((Mark)b),s -> s.get());
            this.branch = branch;
            visible = false;
        }
        void place(int cx, int cy, int size) {
            place((float)cx,(float)cy,(float)size,(float)size);
        }
        void place(float cx,float cy,float width,float height) {
            float x = cx - width/2, y = cy - height/2+pageOffsetY*3;
            float scale = theme.scale / 3f;
            int left = Math.round(x * scale), top = Math.round(y * scale);
            setPosition(theme.ox + left, theme.oy + top);
            setWidth(Math.round((x + width) * scale) - left);
            setHeight(Math.round((y + height) * scale) - top);
        }
        @Override public boolean mouseClicked(double x,double y,int button) {
            if (active && button == 1 && isMouseOver(x,y)) {
                if (isFamilySwitch()) return false;
                inspect.accept(this == ordinary ? equipped : branch);
                return true;
            }
            return super.mouseClicked(x,y,button);
        }
        @Override public boolean keyPressed(int key,int scan,int mods) {
            if (!visible || !active) return false;
            if (CommonInputs.selected(key) && (this == ordinary && equipped != PRISM || this == prism && equipped == PRISM)) {
                inspect.accept(equipped);
                return true;
            }
            return super.keyPressed(key,scan,mods);
        }

        boolean isFamilySwitch() {
            return this == ordinary && equipped == PRISM || this == prism && equipped != PRISM;
        }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial) {
            var art = GuardianSkillIcons.characterCards();
            boolean toPrism = this == prism && equipped != PRISM;
            boolean toElements = this == ordinary && equipped == PRISM;
            GuardianElement element = this == ordinary ? equipped : branch;
            ResourceLocation face;
            int width = getWidth(), height = getHeight();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (this==ordinary) {
                float unit=theme.scale/3f;
                float cx=theme.ox+MAIN_X*unit,cy=theme.oy+CENTER_Y*unit+pageOffsetY*theme.scale;
                for (var layer:art.backdrop(equipped)) drawLayer(g,layer,cx,cy,unit);
                if (equipped!=PRISM) {
                    float sx=flyout.value(flyoutScaleX),sy=flyout.value(flyoutScaleY);
                    // Node602: margin(-192,32), pivot(192,48). Its pivot is main centre(-80,0).
                    g.pose().pushPose();g.pose().translate(cx-80*unit,cy,0);g.pose().scale(sx,sy,1);
                    float fade=flyout.value(outlineAlpha);
                    if(fade>0){
                        draw(g,art.decoration("flyout_outline"),-144*unit,0,218*unit,218*unit,0xffffff,.6f*fade,0);
                        g.fill(Math.round(-36*unit),Math.round(-unit),Math.round(-4*unit),Math.round(unit),
                                (Math.round(153*fade*pageAlpha)<<24)|0xffffff);
                    }
                    fade=flyout.value(collapsedAlpha);
                    if(fade>0)draw(g,art.decoration("collapsed_diamond"),-92*unit,0,96*unit,96*unit,0xc2c2c2,.2f*fade,0);
                    g.pose().popPose();
                }
            }
            if (toPrism || toElements) {
                if (toPrism) for (var layer:art.prismSwitch()){
                    float cx=getX()+getWidth()/2f,cy=getY()+getHeight()/2f,size=layer.size()*theme.scale/3f;
                    if(layer.image().equals(art.decoration("prism_halo"))){
                    if(art.prismOutline()==null||art.prismOutline().scale()==0)continue;
                        draw(g,layer.image(),cx,cy,size*prismLoop.value(prismScaleX)/art.prismOutline().scale()*prismLoop.value(haloScaleX),
                                size*prismLoop.value(prismScaleY)/art.prismOutline().scale()*prismLoop.value(haloScaleY),
                                layer.rgb(),layer.alpha(),prismLoop.value(prismRotation));
                }
                    else draw(g,layer.image(),cx,cy,size,size,prismLoop.value(prismColour[0]),prismLoop.value(prismColour[1]),
                            prismLoop.value(prismColour[2]),prismLoop.value(prismColour[3]),0);
                }
                if (toPrism && art.prismOutline() != null)
                    drawOutline(g,art.prismOutline(),getX()+getWidth()/2f,getY()+getHeight()/2f,theme.scale/3f);
                face = art.switchMarker(guardianClass, toPrism);
                if (toElements) {
                    width = Math.round(width * NORMAL_MARK_SIZE / (float) SWITCH_SIZE);
                    height = Math.round(height * NORMAL_MARK_SIZE / (float) SWITCH_SIZE);
                }
            } else {
                if (element == PRISM && art.prismBackground() != null)
                    draw(g,art.prismBackground(),getX()+width/2f,getY()+height/2f,width,height,0xffffff,1,0);
                face = art.face(guardianClass, element);
            }
            if (face != null) {
                float alpha=flyoutSlot>=0?flyout.value(choiceAlphas[flyoutSlot]):toPrism||toElements?.8f:1;
                draw(g,face,getX()+getWidth()/2f,getY()+getHeight()/2f,width,height,0xffffff,alpha,0);
            }
            RenderSystem.disableBlend();
        }

        boolean showDetails(double mx, double my) {
            return visible && active && (Minecraft.getInstance().getLastInputType().isKeyboard()
                    ? isFocused() : isMouseOver(mx, my));
        }
    }

    private void drawOutline(GuiGraphics g,CharacterSubclassArt.Outline outline,float cx,float cy,float unit) {
        g.flush();
        var previousShader = RenderSystem.getShader();
        outlineShader.getUniform("Opacity").set(outline.alpha()*pageAlpha);
        RenderSystem.setShader(() -> outlineShader);
        // The original 80A9F497 input is opaque white; 80C0E276 outputs premultiplied colour.
        RenderSystem.blendFunc(org.lwjgl.opengl.GL11.GL_ONE,org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA);
        for (int i=0;i<outlineRotations.length;i++) {
            float width=1080*prismLoop.value(outlineWidths[i]),height=1080*prismLoop.value(outlineHeights[i]);
            outlineShader.getUniform("Shape").set(width,height,prismLoop.value(prismRadius),outline.border());
            var buffer=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
            g.pose().pushPose();
            g.pose().translate(cx,cy,0);
            g.pose().scale(unit*prismLoop.value(prismScaleX),unit*prismLoop.value(prismScaleY),1);
            g.pose().mulPose(Axis.ZP.rotationDegrees(prismLoop.value(prismRotation)+prismLoop.value(outlineRotations[i])));
            var matrix = g.pose().last().pose();
            float w=width/2,h=height/2;
            buffer.addVertex(matrix,-w,-h,0).setUv(0,0);
            buffer.addVertex(matrix,-w,h,0).setUv(0,1);
            buffer.addVertex(matrix,w,h,0).setUv(1,1);
            buffer.addVertex(matrix,w,-h,0).setUv(1,0);
            g.pose().popPose();
            BufferUploader.drawWithShader(buffer.buildOrThrow());
        }
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> previousShader);
    }

    private void drawLayer(GuiGraphics g,CharacterSubclassArt.Layer layer,float cx,float cy,float unit) {
        drawLayer(g,layer,cx,cy,unit,0);
    }

    private void drawLayer(GuiGraphics g,CharacterSubclassArt.Layer layer,float cx,float cy,float unit,float rotation) {
        float size=layer.size()*unit;
        if(layer.clipHalf()!=0)g.enableScissor(Math.round(cx-size/2),Math.round(layer.clipHalf()>0?cy:cy-size/2),
                Math.round(cx+size/2),Math.round(layer.clipHalf()>0?cy+size/2:cy));
        draw(g,layer.image(),cx,cy,size,size,layer.rgb(),layer.alpha(),rotation);
        if(layer.clipHalf()!=0)g.disableScissor();
    }

    private void draw(GuiGraphics g,ResourceLocation image,float cx,float cy,float w,float h,int rgb,float alpha,float rotation) {
        draw(g,image,cx,cy,w,h,(rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f,alpha,rotation);
    }
    private void draw(GuiGraphics g,ResourceLocation image,float cx,float cy,float w,float h,float r,float green,float b,float alpha,float rotation) {
        if(image==null)return;
        g.flush();RenderSystem.setShaderColor(r,green,b,alpha*pageAlpha);
        g.pose().pushPose();g.pose().translate(cx,cy,0);
        if(rotation!=0)g.pose().mulPose(Axis.ZP.rotationDegrees(rotation));
        g.pose().scale(w,h,1);g.pose().translate(-.5f,-.5f,0);
        g.blitSprite(image,0,0,1,1);
        g.pose().popPose();g.flush();RenderSystem.setShaderColor(1,1,1,1);
    }

    void details(GuiGraphics g,int mx,int my) {
        if(!pageActive)return;
        var state=GuardianSkillClient.elementalLoadout;
        if(state==null){tooltip.hide();return;}
        Mark hovered=null;
        for(var mark:alternatives.values())if(mark.showDetails(mx,my)){hovered=mark;break;}
        if(hovered==null&&prism.showDetails(mx,my))hovered=prism;
        if(hovered==null&&ordinary.showDetails(mx,my))hovered=ordinary;
        if(hovered==null){tooltip.hide();return;}
        if(hovered.isFamilySwitch()){
            var window=Minecraft.getInstance().getWindow();
            theme.push(g);
            tooltip.renderFamily(g,theme,window.getGuiScaledWidth(),window.getGuiScaledHeight(),mx,my,hovered==prism);
            theme.pop(g);
            return;
        }
        GuardianElement element=hovered==ordinary?equipped:hovered.branch;
        var saved=GuardianSkillClient.branch(state.guardianClass(),element);
        var selection=saved==null?null:saved.skills();
        long selected=0;
        if(selection!=null){
            var choices=GuardianSkillIcons.choices(state.guardianClass(),element,0);
            if(selection.superType()>=0&&selection.superType()<choices.length)
                selected=choices[selection.superType()].inventoryHash();
        }
        var window=Minecraft.getInstance().getWindow();
        theme.push(g);
        tooltip.renderBranch(g,theme,window.getGuiScaledWidth(),window.getGuiScaledHeight(),mx,my,
                state.guardianClass(),element,selected);
        theme.pop(g);
    }
}
