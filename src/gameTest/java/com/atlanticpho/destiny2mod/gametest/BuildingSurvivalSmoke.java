package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.building.*;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Disposable singleplayer fixture. Only the floor, backing, camera positions and raw ingredients
 * are supplied. All new blocks go through the inventory menu and MultiPlayerGameMode. */
@EventBusSubscriber(modid="destiny2mod", value=Dist.CLIENT)
public final class BuildingSurvivalSmoke {
    private record Step(int delay, Runnable run) {}
    private static final Queue<Step> steps = new ArrayDeque<>();
    private static final Map<BlockPos,BlockState> placed = new LinkedHashMap<>();
    private static Minecraft mc;
    private static int cooldown,startup;
    private static volatile boolean busy,failed;
    private static boolean started;
    private static final int Y=-60;

    @SubscribeEvent public static void tick(ClientTickEvent.Post tick) {
        if (!Boolean.getBoolean("d2.buildReview")) return;
        mc=Minecraft.getInstance();
        mc.noRender=false;
        mc.options.pauseOnLostFocus=false;
        if (mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if (failed) { stop();return; }
        if (mc.player==null || mc.level==null || mc.getSingleplayerServer()==null) {
            if (++startup>2400) {Destiny2Mod.LOGGER.error("[BuildQA] startup timeout {}",mc.screen);mc.stop();}
            return;
        }
        try {
            if (!started) {
                started=true;
                mc.setScreen(null);
                mc.options.hideGui=false;
                mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
                plan();
                cooldown=35;
            }
            if (busy || cooldown-->0) return;
            if (steps.isEmpty()) {stop();return;}
            var job=steps.remove();
            job.run.run();
            cooldown=job.delay;
        } catch(Throwable err) {fail(err);}
    }

    private static void stop() {
        mc.setScreen(null);
        if (mc.level!=null) { mc.level.disconnect(); mc.disconnect(); }
        mc.stop();
    }
    private static void fail(Throwable t) {
        Destiny2Mod.LOGGER.error("[BuildQA] FAIL remaining="+steps.size()+" screen="+mc.screen,t);
        failed=true;
    }
    private static void check(boolean ok,Object msg) { if (!ok) throw new AssertionError(msg); }
    private static void log(String s) { Destiny2Mod.LOGGER.info("[BuildQA] {}",s); }
    private static void job(int delay,Runnable r){ steps.add(new Step(delay,r)); }
    private static void server(int delay, Consumer<ServerPlayer> action) {
        job(delay,()->{
            var id=mc.player.getUUID();
            var server=mc.getSingleplayerServer();
            busy=true;
            server.execute(()->{
                try {
                    var player=server.getPlayerList().getPlayer(id);
                    check(player.gameMode.getGameModeForPlayer()==GameType.SURVIVAL && !player.getAbilities().instabuild,"not survival");
                    action.accept(player);
                } catch (Throwable t) {fail(t);} finally {busy=false;}
            });
        });
    }

    private static BlockPos pos(int x,int y,int z){return new BlockPos(x,Y+y,z);}
    private static void support(ServerPlayer p,int x,int y,int z,Block b){
        p.serverLevel().setBlock(pos(x,y,z),b.defaultBlockState(),3);
    }
    private static Item wool(DyeColor c){
        return BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(c.getName()+"_wool"));
    }

    private static void stage(ServerPlayer p) {
        check(p.server.getWorldData().getLevelName().equals("Survival Builder"),"wrong world");
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        var inv=p.getInventory();
        inv.clearContent();
        for(int i=0;i<4;i++){
            inv.setItem(9+i*2,new ItemStack(Items.RED_TERRACOTTA,36));
            inv.setItem(10+i*2,new ItemStack(Items.IRON_NUGGET,36));
        }
        for (DyeColor color:DyeColor.values())
            inv.setItem(17+color.getId(),new ItemStack(wool(color),color==DyeColor.PURPLE?9:2));
        inv.setItem(33,new ItemStack(Items.LEATHER,39));
        p.inventoryMenu.broadcastFullState();
        for (int n=0;n<4;n++) {
            int x=n*12, side=n%2==0?-1:1;
            for(int a=-5;a<=5;a++)for(int b=-5;b<=5;b++){
                for(int y=0;y<5;y++)support(p,x+a,y,b,Blocks.AIR);
                support(p,x+a,-1,b,Math.abs(a)==5||Math.abs(b)==5?Blocks.POLISHED_DEEPSLATE:Blocks.SMOOTH_STONE);
            }
            for(int y=0;y<5;y++)for(int j=side==1?0:1;j<=4;j++){
                Block back=y==4?Blocks.POLISHED_DEEPSLATE:Blocks.GRAY_CONCRETE;
                support(p,x+side*j,y,-1,back);
                support(p,x-1,y,side*j,back);
            }
            if(side>0)for(int y=0;y<=4;y++)support(p,x-1,y,-1,Blocks.GRAY_CONCRETE);
        }
        for (int z:new int[]{14,24})for(int x=-2;x<=17;x++){
            for(int y=0;y<=3;y++){
                support(p,x,y,z,Blocks.AIR);
                support(p,x,y,z-1,y==0||y==3?Blocks.POLISHED_DEEPSLATE:Blocks.SMOOTH_STONE);
            }
            for(int t=0;t<=3;t++)support(p,x,-1,z+t,Blocks.SMOOTH_STONE);
        }
        log("survival fixture ready; raw materials only");
    }

    private static void camera(double x,double z,double tx,double ty,double tz) {
        server(5,p->{
            if (p.distanceToSqr(x,Y,z)>12*12) p.serverLevel().getChunk((int)x>>4,(int)z>>4);
            double dx=tx-x, dz=tz-z;
            p.teleportTo(p.serverLevel(),x,Y,z,(float)Math.toDegrees(Math.atan2(-dx,dz)),
                    (float)-Math.toDegrees(Math.atan2(ty-1.62,Math.hypot(dx,dz))));
        });
    }
    private static void shot(String name,boolean hud) {
        job(10,()->{mc.options.hideGui=!hud;});
        job(4,()->{Screenshot.grab(mc.gameDirectory,name+".png",mc.getMainRenderTarget(),msg->{});log("capture "+name);});
        job(0,()->mc.options.hideGui=false);
    }

    private static void click(int slot,int btn,ClickType type){
        var p=mc.player;
        check(p.containerMenu==p.inventoryMenu,"wrong container");
        mc.gameMode.handleInventoryMouseClick(0,slot,btn,type,p);
    }
    private static void pickup(int slot){click(slot,0,ClickType.PICKUP);}
    private static ItemStack slot(int n){return mc.player.inventoryMenu.getSlot(n).getItem();}
    private static void require(int n,Item i,int count) {
        check(slot(n).is(i)&&slot(n).getCount()==count,"slot "+n+" got "+slot(n)+" wanted "+i+" x"+count);
    }
    private static int emptySlot() {
        for(int k=9;k<=44;k++)if(slot(k).isEmpty())return k;
        throw new AssertionError("no free slot");
    }
    private static int find(Item i){
        for(int k=9;k<=44;k++)if(slot(k).is(i))return k;
        throw new AssertionError("missing "+i);
    }
    private static void open() {
        job(3,()->{mc.setScreen(new InventoryScreen(mc.player));mc.player.getInventory().selected=8;});
    }
    private static void equip(Item i) {
        job(3,()->{
            int from=find(i);
            if(from!=44)click(from,8,ClickType.SWAP);
            mc.player.getInventory().selected=8;
            mc.setScreen(null);
        });
    }
    private static void mode(BuildMode setting) {
        job(1,()->{setting.apply(mc.player);PacketDistributor.sendToServer(setting);});
    }

    private static void use(BlockPos support,Direction face,double u,double v,double w,BlockPos target,BlockState want,int cost){
        job(1,()->{
            var p=mc.player;
            check(mc.gameMode.getPlayerMode()==GameType.SURVIVAL && !p.getAbilities().instabuild,"mode");
            var hit=new BlockHitResult(Vec3.atLowerCornerOf(support).add(u,v,w),face,support,false);
            check(p.getEyePosition().distanceTo(hit.getLocation())<=p.blockInteractionRange()+.001,"out of reach "+support+" "+p.position());
            int before=p.getMainHandItem().getCount();
            InteractionResult result=mc.gameMode.useItemOn(p,InteractionHand.MAIN_HAND,hit);
            var actual=mc.level.getBlockState(target);
            check(result.consumesAction() && actual==want && before-p.getMainHandItem().getCount()==cost,
                    "use "+hit+" "+result+" expected "+want+" got "+actual+" cost "+before+" -> "+p.getMainHandItem());
            placed.put(target,want);
        });
    }

    private static void verify(String label) {
        job(4,()->{});
        server(1,p->{
            for(var e:placed.entrySet()){
                var actual=p.serverLevel().getBlockState(e.getKey());
                check(actual==e.getValue(),"server "+e+" got "+actual);
            }
            log("SERVER OK "+label+" cells="+placed.size()+" hand="+p.getMainHandItem());
        });
    }
    private static BlockState armor(int y,Direction face,PlateBlock.Join join,boolean rev) {
        return BuildParts.PLATE.get().defaultBlockState().setValue(PlateBlock.FACE,face)
                .setValue(PlateBlock.JOIN,join).setValue(PlateBlock.PHASE,y).setValue(PlateBlock.INWARD,rev);
    }
    private static void station(int n) {
        int x=n*12, side=n%2==0?-1:1;
        boolean rev=n>=2;
        var item=BuildParts.PLATE.get().asItem();
        open();
        job(4,()->{
            require(9+n*2,Items.RED_TERRACOTTA,36);
            pickup(9+n*2);pickup(1);pickup(10+n*2);pickup(2);
        });
        job(1,()->require(0,item,1));
        if(n==0) shot("01-armor-craft",true);
        job(4,()->click(0,0,ClickType.QUICK_MOVE));
        job(1,()->require(find(item),item,36));
        equip(item);
        mode(new BuildMode(-1,-1,-1,rev,0));
        if(n==0) {
            job(3,()->mc.setScreen(new BuildScreen(true,BuildMode.of(mc.player))));
            shot("02-armor-panel",true);
            job(1,()->mc.setScreen(null));
        }
        camera(x+side*2.5+.5,3.25,x+side*2.5+.5,2,0);
        for(int j=1;j<=4;j++)for(int y=0;y<4;y++){
            int a=x+side*j;
            use(pos(a,y,-1),Direction.SOUTH,.5,.5,1,pos(a,y,0),armor(y,Direction.SOUTH,PlateBlock.Join.STRAIGHT,rev),1);
        }
        camera(x+3.25,side*2.5+.5,x,2,side*2.5+.5);
        for(int j=1;j<=4;j++)for(int y=0;y<4;y++){
            int z=side*j;
            use(pos(x-1,y,z),Direction.EAST,1,.5,.5,pos(x,y,z),armor(y,Direction.EAST,PlateBlock.Join.STRAIGHT,rev),1);
        }
        camera(x+2.55,2.55,x+.5,2,.5);
        for(int y=0;y<4;y++){
            double t=(y+.5)/4;
            if(rev)t=1-t;
            if(side<0)
                use(pos(x-1,y,0),Direction.EAST,1,.5,t/2,pos(x,y,0),armor(y,Direction.EAST,PlateBlock.Join.OUTER,rev),1);
            else
                use(pos(x,y,-1),Direction.SOUTH,.5,.5,1,pos(x,y,0),armor(y,Direction.EAST,PlateBlock.Join.INNER,rev),1);
        }
        verify("armor "+n);
        int dist=side<0?5:8;
        camera(x+dist+.8,dist,x+.25+side*1.35,2,.25+side*1.35);
        shot("1"+n+"-"+(rev?"inward":"outward")+"-"+(side<0?"outer":"inner"),false);
        if(n==0||n==3) {
            camera(x+3.1,side<0?4.4:5.6,x+.5,1.98,.5);
            shot("2"+n+"-seam-survival",true);
        }
    }

    private static void color(DyeColor color) {
        int index=color.getId(), in=17+index, count=color==DyeColor.PURPLE?9:2;
        var block=BuildParts.WOOL.get(color).get();
        var item=block.asItem();
        open();
        job(4,()->{
            require(in,wool(color),count);
            pickup(in);pickup(1);pickup(33);
            for(int c=0;c<count;c++)click(2,1,ClickType.PICKUP);
            if(!mc.player.inventoryMenu.getCarried().isEmpty())pickup(33);
        });
        job(1,()->require(0,item,4));
        if(color==DyeColor.PURPLE)shot("03-purple-craft",true);
        job(4,()->click(0,0,ClickType.QUICK_MOVE));
        job(4,()->{
            int output=find(item);
            require(output,item,4*count);
            pickup(output);
            for(int i=1;i<=4;i++)click(i,1,ClickType.PICKUP);
            pickup(output);
        });
        job(1,()->require(0,wool(color),1));
        if(color==DyeColor.PURPLE)shot("04-purple-pack",true);
        job(3,()->{
            int free=emptySlot();
            pickup(0);pickup(free);
            check(mc.player.inventoryMenu.getCarried().isEmpty(),"cursor after packing "+color);
        });
        job(0,()->{require(find(wool(color)),wool(color),1);log("craft + pack "+color);});
        equip(item);
        mode(new BuildMode(-1,-1,-1,false,6));
        camera(index+.5,17,index+.5,1.5,14);
        use(pos(index,1,13),Direction.SOUTH,.5,.5,1,pos(index,1,14),block.defaultBlockState().setValue(WoolLayerBlock.CUT,6),2);
    }

    private static void intervals() {
        var block=BuildParts.WOOL.get(DyeColor.PURPLE).get();
        open();
        equip(block.asItem());
        mode(new BuildMode(-1,-1,-1,false,6));
        job(3,()->mc.setScreen(new BuildScreen(false,BuildMode.of(mc.player))));
        shot("05-wool-panel",true);
        job(0,()->mc.setScreen(null));
        for(int i=1;i<=9;i++){
            int x=i-1;
            camera(x+.5,26.5,x+.5,1.5,24);
            var expected=block.defaultBlockState().setValue(WoolLayerBlock.CUT,i);
            if(i==6) {
                mode(BuildMode.DEFAULT);
                use(pos(x,1,23),Direction.SOUTH,.5,.375,1,pos(x,1,24),
                        block.defaultBlockState().setValue(WoolLayerBlock.CUT,2),1);
                use(pos(x,1,24),Direction.UP,.5,.5,.65,pos(x,1,24),expected,1);
            } else {
                mode(new BuildMode(-1,-1,-1,false,i<=4?0:i));
                use(pos(x,1,23),Direction.SOUTH,.5,i<=4?(i-.5)/4:.5,1,pos(x,1,24),expected,WoolLayerBlock.SIZE[i]);
            }
        }
        camera(9.5,26.5,9.5,1.5,24);
        mode(new BuildMode(-1,-1,-1,false,8));
        use(pos(9,1,23),Direction.SOUTH,.5,.5,1,pos(9,1,24),block.defaultBlockState().setValue(WoolLayerBlock.CUT,8),3);
        mode(BuildMode.DEFAULT);
        use(pos(9,1,24),Direction.UP,.5,.75,.5,pos(9,1,24),Blocks.PURPLE_WOOL.defaultBlockState(),1);
        verify("9 wool cuts + full vanilla");
        camera(5,31.6,5,1.55,24);
        shot("31-wool-all-heights",false);
        camera(5.4,27.7,5.4,1.5,24);
        shot("32-center-survival",true);
        // Reusing a stack with only two pieces must not be able to buy a three-layer interval.
        open();equip(BuildParts.WOOL.get(DyeColor.WHITE).get().asItem());
        mode(new BuildMode(-1,-1,-1,false,8));
        camera(10.5,26.5,10.5,1.5,24);
        job(6,()->{
            var hit=new BlockHitResult(Vec3.atLowerCornerOf(pos(10,1,23)).add(.5,.5,1),Direction.SOUTH,pos(10,1,23),false);
            check(!mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,hit).consumesAction(),"insufficient materials");
        });
        server(2,p->{
            check(p.serverLevel().getBlockState(pos(10,1,24)).isAir() && p.getMainHandItem().getCount()==2,"overdraw");
            log("insufficient stack refused");
        });
        mode(BuildMode.DEFAULT);
        camera(5.5,26.25,5.5,1.5,24);
        server(3,p->check(p.gameMode.destroyBlock(pos(5,1,24)),"survival break"));
        server(0,p->{
            var drops=p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(pos(5,1,24)).inflate(2));
            int total=drops.stream().filter(e->e.getItem().is(block.asItem())).mapToInt(e->e.getItem().getCount()).sum();
            check(total==2 && p.serverLevel().getBlockState(pos(5,1,24)).isAir(),"break drops="+total);
            log("PASS survival armor=144 wool_colors=16 inverse=16 cuts=9 dropped_layers="+total);
        });
    }

    private static void reloadReview() {
        server(20,p->{
            check("Survival Builder".equals(p.server.getWorldData().getLevelName()),"wrong world");
            for(DyeColor c:DyeColor.values()) {
                var found=p.serverLevel().getBlockState(pos(c.getId(),1,14));
                check(found.is(BuildParts.WOOL.get(c).get()) && found.getValue(WoolLayerBlock.CUT)==6,c);
            }
            for(int n=0;n<4;n++)for(int y=0;y<4;y++) {
                var join=n%2==0?PlateBlock.Join.OUTER:PlateBlock.Join.INNER;
                int sign=n%2==0?-1:1;
                check(p.serverLevel().getBlockState(pos(n*12,y,0))==armor(y,Direction.EAST,join,n>=2),"corner lost");
                for(int j=1;j<=4;j++){
                    check(p.serverLevel().getBlockState(pos(n*12+j*sign,y,0))==armor(y,Direction.SOUTH,PlateBlock.Join.STRAIGHT,n>=2),"wall S lost");
                    check(p.serverLevel().getBlockState(pos(n*12,y,j*sign))==armor(y,Direction.EAST,PlateBlock.Join.STRAIGHT,n>=2),"wall E lost");
                }
            }
            log("RELOAD OK 144 plates + 16 wool colors");
        });
        job(2,()->mc.setScreen(null));
        camera(8,22.55,8,1.5,14);
        shot("30-wool-16",false);
        camera(8,21.9,8,1.5,14);
        shot("33-color-survival",true);
        camera(4,18.7,4,1.5,14);
        shot("34-color-a",false);
        camera(12,18.7,12,1.5,14);
        shot("35-color-b",false);
        // Use the remaining stack from the crafting run to restore the broken center and extend it.
        open();
        var wool=BuildParts.WOOL.get(DyeColor.PURPLE).get();
        equip(wool.asItem());
        mode(BuildMode.DEFAULT);
        camera(5.5,26.6,5.5,1.5,24);
        use(pos(5,1,23),Direction.SOUTH,.5,.375,1,pos(5,1,24),wool.defaultBlockState().setValue(WoolLayerBlock.CUT,2),1);
        use(pos(5,1,24),Direction.UP,.5,.5,.75,pos(5,1,24),wool.defaultBlockState().setValue(WoolLayerBlock.CUT,6),1);
        camera(12.5,26.6,12.5,1.5,24);
        use(pos(12,1,23),Direction.SOUTH,.5,.375,1,pos(12,1,24),wool.defaultBlockState().setValue(WoolLayerBlock.CUT,2),1);
        use(pos(12,1,24),Direction.UP,.5,.5,.75,pos(12,1,24),wool.defaultBlockState().setValue(WoolLayerBlock.CUT,6),1);
        camera(14.4,26.25,13,1.5,24.5);
        use(pos(12,1,24),Direction.EAST,1,.5,.5,pos(13,1,24),wool.defaultBlockState().setValue(WoolLayerBlock.CUT,6),2);
        verify("centered wool side copy");
        shot("36-side-copy",true);
    }

    private static void plan() {
        if (Boolean.getBoolean("d2.buildReload")) {
            reloadReview();
            return;
        }
        server(30,BuildingSurvivalSmoke::stage);
        camera(3,4,0,2,0);
        job(2,()->mc.setScreen(null));
        for(int i=0;i<4;i++)station(i);
        for(DyeColor c:DyeColor.values())color(c);
        verify("16 colors");
        camera(8,22.55,8,1.5,14);
        shot("30-wool-16",false);
        intervals();
    }
}
