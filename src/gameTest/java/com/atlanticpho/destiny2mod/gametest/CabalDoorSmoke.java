package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.building.door.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Only run in the disposable flat test world prepared for this fixture. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class CabalDoorSmoke {
    private static final BlockPos ROOT=new BlockPos(0,-60,0);
    private static final Queue<Runnable> jobs=new ArrayDeque<>();
    private static int cooldown,startup;
    private static volatile boolean busy,failed;
    private static boolean started;
    private static Minecraft mc;
    private static Pig pig;
    private static void check(boolean pass,String what) { if (!pass) throw new AssertionError(what); }
    private static void fail(Throwable t) {failed=true; Destiny2Mod.LOGGER.error("[DoorQA] FAIL",t);}
    private static void info(String s) {Destiny2Mod.LOGGER.info("[DoorQA] {}",s);}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("d2.cabalDoorSmoke")) return;
        mc=Minecraft.getInstance();
        mc.options.pauseOnLostFocus=false;
        mc.noRender=false;
        if (mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if (mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.GuardianClassScreen) mc.setScreen(null);
        if (failed || started && jobs.isEmpty() && !busy) {
            if (mc.level!=null) {mc.level.disconnect();mc.disconnect();}
            mc.stop();return;
        }
        if (mc.player==null || mc.level==null || mc.getSingleplayerServer()==null) {
            if (++startup>2400) fail(new IllegalStateException("startup "+mc.screen));
            return;
        }
        try {
            if (!started) {
                started=true;mc.setScreen(null);mc.options.hideGui=true;
                plan();cooldown=36;
            }
            if (!busy && cooldown--<=0) jobs.remove().run();
        } catch(Throwable t){fail(t);}
    }
    private static void server(int wait,Consumer<ServerPlayer> task) {
        jobs.add(()->{
            busy=true;cooldown=wait;
            var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
            server.execute(()->{
                try {
                    var p=server.getPlayerList().getPlayer(uuid);
                    check(p.gameMode.getGameModeForPlayer()==GameType.SURVIVAL,"survival");
                    task.accept(p);
                } catch(Throwable t){fail(t);}finally{busy=false;}
            });
        });
    }
    private static void shot(String name) {
        jobs.add(()->{
            check(mc.screen==null && mc.getOverlay()==null,"obscured capture "+mc.screen);
            check(mc.level.getBlockEntity(ROOT) instanceof DoorController,name+" client root");
            Screenshot.grab(mc.gameDirectory,name+".png",mc.getMainRenderTarget(),m->{});
            info("capture "+name);cooldown=3;
        });
    }
    private static void view(ServerPlayer p,DoorType kind,boolean back) {
        double dist=Math.max(7.5,kind.width*1.02);
        double x=dist*.19,z=dist*(back?-1:1);
        p.teleportTo(p.serverLevel(),x+.5,-60,z+.5,(float)Math.toDegrees(Math.atan2(x,-z)),
                (float)-Math.toDegrees(Math.atan2(kind.height*.47-1.62,dist)));
    }
    private static DoorController door(ServerPlayer p){return (DoorController)p.level().getBlockEntity(ROOT);}
    private static void install(ServerPlayer p,DoorType k) {
        var level=p.serverLevel();
        p.teleportTo(level,.5,-60,3.5,180,22);
        var holder=level.getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("destiny2mod",k.kit())).orElseThrow();
        var recipe=(ShapedRecipe)holder.value();
        var grid=recipe.getIngredients().stream().map(in->in.isEmpty()?ItemStack.EMPTY:in.getItems()[0].copy()).toList();
        CraftingInput input=CraftingInput.of(recipe.getWidth(),recipe.getHeight(),grid);
        check(recipe.matches(input,level),"recipe "+k);
        var kit=recipe.assemble(input,level.registryAccess());
        check(kit.is(DoorRegistry.KITS.get(k).get()),"kit "+k);
        p.setItemInHand(InteractionHand.MAIN_HAND,kit);
        var hit=new BlockHitResult(Vec3.atBottomCenterOf(ROOT),Direction.UP,ROOT.below(),false);
        if (k==DoorType.S) {
            level.setBlockAndUpdate(ROOT.above(),Blocks.STONE.defaultBlockState());
            check(!kit.getItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,hit)).consumesAction()
                    && !kit.isEmpty() && level.isEmptyBlock(ROOT),"blocked install");
            level.removeBlock(ROOT.above(),false);
        }
        check(kit.getItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,hit)).consumesAction(),"install "+k);
        check(kit.isEmpty() && door(p).kind()==k,"consume "+k);
        view(p,k,false);
        info("installed "+k+" "+door(p).facing());
    }
    private static boolean clear(ServerPlayer p) {
        var l=p.level();
        return l.getBlockState(ROOT).getCollisionShape(l,ROOT).isEmpty()
            && l.getBlockState(ROOT.above()).getCollisionShape(l,ROOT.above()).isEmpty();
    }
    private static void toggle(ServerPlayer p,boolean shift) {
        BlockPos pos=ROOT.above(2);
        p.setShiftKeyDown(shift);
        p.level().getBlockState(pos).useWithoutItem(p.level(),p,new BlockHitResult(Vec3.atCenterOf(pos),Direction.SOUTH,pos,false));
        p.setShiftKeyDown(false);
    }
    private static void plan() {
        server(24,p->{
            check(p.server.getWorldData().getLevelName().equals("Cabal Door QA"),"wrong world");
            p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        });
        jobs.add(()->{mc.setScreen(null);mc.options.hideGui=true;});
        for (DoorType k:DoorType.values()) {
            server(16,p->install(p,k));
            shot(k+"_closed");
            if (k==DoorType.W && Boolean.getBoolean("d2.doorReload")) {
                jobs.add(()->{busy=true;mc.reloadResourcePacks().whenComplete((v,t)->{
                    if (t!=null) fail(t);else info("reload complete");busy=false;});cooldown=14;});
                shot(k+"_reload");
            }
            server((int)(k.opening*10)+1,p->{
                check(!clear(p),"closed collision "+k);
                pig=EntityType.PIG.create(p.level());pig.setNoAi(true);
                pig.moveTo(1.1,-60,2.5,0,0);p.serverLevel().addFreshEntity(pig);
            });
            shot(k+"_moving");
            server((int)(k.opening*10)+9,p->{check(door(p).targetOpen(),"pig sensing "+k);});
            shot(k+"_open");
            server(10,p->{check(clear(p),"open collision "+k);view(p,k,true);});
            shot(k+"_rear");
            server(12,p->{pig.discard();});
            if (k==DoorType.W) {
                server(10,p->{toggle(p,true);toggle(p,true);});
                server(50,p->{p.level().setBlockAndUpdate(ROOT.east(4).south(),Blocks.REDSTONE_BLOCK.defaultBlockState());});
                server(5,p->{check(door(p).targetOpen(),"redstone");
                    pig=EntityType.PIG.create(p.level());pig.setNoAi(true);
                    pig.moveTo(.5,-60,.5,0,0);p.serverLevel().addFreshEntity(pig);
                    p.level().removeBlock(ROOT.east(4).south(),false);});
                server(44,p->{check(door(p).targetOpen(),"anti-crush");pig.discard();});
                server(44,p->{check(!door(p).targetOpen(),"signal off");toggle(p,false);});
                server(3,p->{check(door(p).targetOpen(),"manual");toggle(p,false);});
            }
            server((int)(k.closing*20)+20,p->{});
            shot(k+"_rear_closed");
            server(6,p->{
                check(!clear(p)&&!door(p).targetOpen(),"reclosed "+k);
                BlockPos part=k==DoorType.R?ROOT.offset(16,4,0):ROOT.above(1);
                var drops=p.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(ROOT).inflate(4));
                drops.forEach(e->e.discard());
                check(p.gameMode.destroyBlock(part),"break part");
                var recovered=p.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(part).inflate(2),
                        e->e.getItem().is(DoorRegistry.KITS.get(k).get()));
                check(recovered.size()==1 && recovered.getFirst().getItem().getCount()==1,"one kit "+k);
                recovered.getFirst().discard();
                for(int x=-k.width/2;x<=k.width/2;x++)for(int y=0;y<k.height;y++)
                    check(p.level().getBlockState(ROOT.offset(x,y,0)).isAir(),"orphan "+k);
                info("PASS "+k);
            });
        }
        jobs.add(()->info("ALL PASS"));
    }
}
