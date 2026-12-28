package com.atlanticpho.destiny2mod.building;

import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class BuildScreen extends Screen {
    private static final KeyMapping KEY = new KeyMapping("building.destiny2mod.open", GLFW.GLFW_KEY_UNKNOWN,"key.categories.destiny2mod");
    private final boolean plate;
    private int phase, facing, join, start, size;
    private boolean inward;

    @EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static class Keys {
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent e) { e.register(KEY); }
    }

    @SubscribeEvent public static void rightClick(PlayerInteractEvent.RightClickEmpty event) {
        if (event.getEntity().isShiftKeyDown()) open(event.getHand());
    }

    @SubscribeEvent public static void key(ClientTickEvent.Post event) {
        while (KEY.consumeClick()) {
            var player = Minecraft.getInstance().player;
            if (player!=null) open(player.getMainHandItem().getItem() instanceof PartItem ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
        }
    }

    private static void open(InteractionHand hand) {
        var mc = Minecraft.getInstance();
        if (mc.player!=null && mc.screen==null && mc.player.getItemInHand(hand).getItem() instanceof PartItem item)
            mc.setScreen(new BuildScreen(item.getBlock() instanceof PlateBlock, BuildMode.of(mc.player)));
    }

    @SubscribeEvent public static void outline(RenderHighlightEvent.Block event) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player==null || mc.screen!=null) return;
        var hand = player.getMainHandItem().getItem() instanceof PartItem ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        var stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof PartItem item)) return;
        var ctx = new BlockPlaceContext(player, hand, stack, event.getTarget());
        var pos = ctx.getClickedPos();
        var state = ctx.canPlace() ? item.getPlacementState(ctx) : null;
        var camera = event.getCamera().getPosition();
        double dx=pos.getX()-camera.x,dy=pos.getY()-camera.y,dz=pos.getZ()-camera.z;
        var lines = event.getMultiBufferSource().getBuffer(RenderType.lines());
        if (state==null) {
            LevelRenderer.renderLineBox(event.getPoseStack(),lines,dx,dy,dz,dx+1,dy+1,dz+1,1,.25f,.12f,.7f);
        } else {
            state.getShape(player.level(),pos).forAllBoxes((x,y,z,a,b,c) ->
                LevelRenderer.renderLineBox(event.getPoseStack(),lines,dx+x,dy+y,dz+z,dx+a,dy+b,dz+c,.31f,1,.83f,.72f));
        }
    }

    private static Component tr(String value) { return Component.translatable("building.destiny2mod."+value); }
    private final Component help;
    public BuildScreen(boolean plate, BuildMode mode) {
        super(tr(plate?"plate":"wool"));
        this.plate=plate;help=tr(plate?"plateHelp":"woolHelp");
        phase=mode.phase(); facing=mode.facing(); join=mode.join(); inward=mode.inward();
        size=WoolLayerBlock.SIZE[mode.wool()]; start=WoolLayerBlock.START[mode.wool()];
    }

    private void row(int index, int selected, String[] labels, java.util.function.IntConsumer change) {
        int w=280/labels.length;
        for (int i=0;i<labels.length;i++) {
            int choice=i;
            var b=Button.builder(tr(labels[i]), e -> {change.accept(choice); rebuildWidgets();})
                    .bounds(width/2-140+i*w,height/2-66+index*29,w-2,20).build();
            b.active=i!=selected;
            addRenderableWidget(b);
        }
    }

    @Override protected void init() {
        if (plate) {
            row(0,inward?1:0,new String[]{"out","in"},n -> inward=n==1);
            row(1,phase+1,new String[]{"autoPhase","a","b","c","d"},n -> phase=n-1);
            row(2,join+1,new String[]{"autoJoin","straight","outer","inner"},n -> join=n-1);
            row(3,facing+1,join>0 ? new String[]{"autoDir","ne","se","sw","nw"} :
                    new String[]{"autoDir","north","east","south","west"},n -> facing=n-1);
        } else {
            row(0,size==0?0:1,new String[]{"autoWool","fixed"},n -> {start=0;size=n;});
            row(1,size==0?-1:start,new String[]{"layer1","layer2","layer3","layer4"},
                    n -> {start=n;size=Math.clamp(size,1,4-n);});
            row(2,size-1,switch(start){
                case 1->new String[]{"one","two","three"};
                case 2->new String[]{"one","two"};
                case 3->new String[]{"one"};
                default->new String[]{"one","two","three","four"};
            },n -> size=n+1);
            row(3,start==1&&size==2?0:-1,new String[]{"center"},n -> {start=1;size=2;});
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> commit())
                .bounds(width/2-68,height/2+67,136,20).build());
    }

    private void commit() {
        if (minecraft.player==null) return;
        BuildMode mode=new BuildMode(phase,facing,join,inward,size==0?0:WoolLayerBlock.interval(start,size));
        mode.apply(minecraft.player);
        PacketDistributor.sendToServer(mode);
        onClose();
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial) {
        super.render(g,mouseX,mouseY,partial);
        g.drawCenteredString(font,title,width/2,height/2-87,0xfff4daae);
        g.drawCenteredString(font,help,width/2,height/2+50,0xffafeade);
    }
}
