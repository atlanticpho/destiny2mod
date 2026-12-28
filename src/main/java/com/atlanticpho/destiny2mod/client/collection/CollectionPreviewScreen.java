package com.atlanticpho.destiny2mod.client.collection;
import com.atlanticpho.destiny2mod.collection.CollectionCatalogue;
import net.minecraft.client.gui.screens.Screen;
import com.atlanticpho.destiny2mod.collection.CollectionEquipment;
import com.atlanticpho.destiny2mod.client.gui.GuardianMenuSession;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import com.mojang.math.Axis;
public final class CollectionPreviewScreen extends Screen implements GuardianMenuSession.Child {
    private final Screen parent;
    private CollectionCatalogue.Entry entry;
    private java.util.List<CollectionCatalogue.Entry> items;
    private Button equip,dyeButton;
    private String shader="";
    private void restoreShader(){
        var p=net.minecraft.client.Minecraft.getInstance().player;
        var key=CollectionCatalogue.appearance(p,entry.kind());
        shader=entry.id().equals(CollectionCatalogue.base(key))?CollectionCatalogue.dye(key):"";
        if(dyeButton!=null)dyeButton.setMessage(shaderName());
    }
    private Component shaderName(){
        for(var preset:com.atlanticpho.destiny2mod.client.skin.ShaderCatalog.entries())
            if(preset.id().equals(shader))return Component.literal(preset.name());
        return Component.literal("原厂着色器");
    }
    public String selection(){return CollectionCatalogue.key(entry.id(),shader);}
    public void cycleShader(){
        var model=CollectionAssets.model(entry.id());
        if(model==null)return;
        boolean next=shader.isEmpty();
        for(var preset:com.atlanticpho.destiny2mod.client.skin.ShaderCatalog.entries()){
            if(!model.paint().containsKey(preset.id())||!CollectionCatalogue.supported(preset.id()))continue;
            if(next){shader=preset.id();dyeButton.setMessage(shaderName());return;}
            next=shader.equals(preset.id());
        }
        shader="";dyeButton.setMessage(shaderName());
    }
    public void applyShader(){PacketDistributor.sendToServer(new CollectionEquipment.Select(selection()));}
    private static final Component EQUIP=Component.literal("装备"), CURRENT=Component.literal("已装备"), MISSING=Component.literal("背包中没有");
    private Component label;
    private float yaw=135,pitch=16,zoom=1;
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(button!=0)return super.mouseDragged(x,y,button,dx,dy);
        yaw+=(float)dx;
        pitch=Math.clamp(pitch+(float)dy,-88f,88f);
        return true;
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        zoom=Math.clamp(zoom*(float)Math.pow(1.12,vertical),.5f,3f);
        return true;
    }
    public CollectionPreviewScreen(CollectionCatalogue.Entry entry){
        super(Component.literal(entry.name()));
        parent=null;
        this.entry=entry;restoreShader();
        if(entry.kind().equals("ghost")){yaw=18;pitch=8;}
    }
    public CollectionPreviewScreen(Screen parent,String kind){
        super(Component.literal("收藏"));
        this.parent=parent;
        category(kind);
    }
    @Override public Screen parent(){return parent;}
    @Override public void onClose(){minecraft.setScreen(parent);}
    private void category(String kind){
        items=CollectionCatalogue.ENTRIES.values().stream().filter(e->kind.equals(e.kind())).toList();
        var player=net.minecraft.client.Minecraft.getInstance().player;
        String current=CollectionCatalogue.selected(player,kind);
        choose(items.stream().filter(e->e.id().equals(current)).findFirst()
                .orElseGet(()->items.stream().filter(e->CollectionEquipment.owned(player,e)).findFirst().orElseGet(items::getFirst)));
    }
    private void choose(CollectionCatalogue.Entry item){
        entry=item;restoreShader();
        yaw=item.kind().equals("ghost")?18:135;
        pitch=item.kind().equals("ghost")?8:16;
        zoom=1;
        label=Component.literal(item.name()+"   "+(items.indexOf(item)+1)+" / "+items.size());
        if(equip!=null){CollectionClient.preview(entry.id());updateEquip();}
    }
    private void button(String name,int x,int y,int w,Runnable click){
        addRenderableWidget(Button.builder(Component.literal(name),b->click.run()).bounds(x,y,w,20).build());
    }
    @Override protected void init(){
        CollectionClient.preview(entry.id());
        int row=parent==null?height-34:height-54;
        dyeButton=addRenderableWidget(Button.builder(shaderName(),b->cycleShader()).bounds(width/2-68,row,136,20).build());
        if(parent==null){
            button("返回",width-74,row,62,this::onClose);
            equip=addRenderableWidget(Button.builder(EQUIP,b->applyShader()).bounds(12,row,64,20).build());
            updateEquip();return;
        }
        int x=width/2,y=height-30;
        button("机灵",x-107,8,68,()->category("ghost"));
        button("快雀",x-34,8,68,()->category("sparrow"));
        button("飞船",x+39,8,68,()->category("ship"));
        button("<",x-112,y,26,()->choose(items.get(Math.floorMod(items.indexOf(entry)-1,items.size()))));
        button(">",x+86,y,26,()->choose(items.get((items.indexOf(entry)+1)%items.size())));
        button("返回",x+12,y,66,this::onClose);
        equip=addRenderableWidget(Button.builder(EQUIP,b->applyShader())
                .bounds(x-78,y,84,20).build());
        updateEquip();
    }
    private void updateEquip(){
        boolean current=selection().equals(CollectionCatalogue.appearance(minecraft.player,entry.kind()));
        equip.active=!current&&CollectionEquipment.owned(minecraft.player,entry);
        equip.setMessage(current?CURRENT:equip.active?EQUIP:MISSING);
    }
    @Override public void tick(){if(equip!=null)updateEquip();}
    @Override public void removed(){CollectionClient.preview("");}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float delta){}
    @Override public void render(GuiGraphics g,int x,int y,float delta){
        g.fillGradient(0,0,width,height,0xff263340,0xff10151e);g.drawCenteredString(font,parent==null?title:label,width/2,parent==null?24:35,0xffffff);
        drawModel(g,selection(),entry.kind().equals("ghost"),width*.5f,height*(parent!=null?.53f:entry.kind().equals("ghost")?.51f:.55f),
                zoom*Math.min(width*.74f,parent==null?height*.65f:Math.max(40,height-92)),yaw,pitch,delta);
        super.render(g,x,y,delta);
    }
    /** Share the collection model, equipped shader and idle animation without its button overlay. */
    public static void drawShell(GuiGraphics g,String selection,float x,float y,float width,float height,float delta){
        drawModel(g,selection,true,x,y,Math.min(width*.74f,height*.65f),18,8,delta);
    }
    private static void drawModel(GuiGraphics g,String selection,boolean shell,float x,float y,float size,float yaw,float pitch,float delta){
        var minecraft=net.minecraft.client.Minecraft.getInstance();
        var model=CollectionAssets.model(CollectionCatalogue.base(selection));var pose=g.pose();
        com.atlanticpho.destiny2mod.client.ghost.GhostNativeAssets.Pose sample=null;int eyelid=0;
        if(shell){var ghost=com.atlanticpho.destiny2mod.client.ghost.GhostNativeAssets.current();double seconds=(minecraft.level.getGameTime()+(double)delta)/20.0;
            sample=ghost.clips().get("idle").sample(seconds,true);
            eyelid=Math.round(ghost.eyes().get("idle").sample(seconds,true)*65535);}
        var center=new org.joml.Vector3f();
        float diameter=model.previewDiameter(sample,center);
        float scale=size/diameter;
        pose.pushPose();
        try{
            pose.translate(x,y,150);
            pose.scale(scale,-scale,scale);
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            pose.translate(-center.x,-center.y,-center.z);
            CollectionAssets.draw(selection,pose,g.bufferSource(),0xf000f0,sample,eyelid);g.flush();
        }finally{pose.popPose();}
    }
}
