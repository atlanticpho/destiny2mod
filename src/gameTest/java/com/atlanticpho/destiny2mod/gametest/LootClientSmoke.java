package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.ghost.GhostClient;
import com.atlanticpho.destiny2mod.client.render.LootDropRenderer;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.loot.*;
import com.atlanticpho.destiny2mod.patrol.*;
import com.atlanticpho.destiny2mod.workshop.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.*;

/** Opt-in probe inside the existing disposable Ghost preview world only. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class LootClientSmoke {
    private static boolean prepared;private static volatile boolean ready;private static volatile String failure;
    private static int ticks,startup;private static int before;private static ItemStack original;
    private static java.util.concurrent.CompletableFuture<Void> resourceReload;
    private static int reloadWait;
    private static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> work){
        var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{work.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(id));}catch(Throwable e){failure=e.toString();Destiny2Mod.LOGGER.error("[LootSmoke] failed",e);}});
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.lootClientSmoke"))return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(++startup>2400)mc.stop();return;}
        if(failure!=null){Destiny2Mod.LOGGER.error("[LootSmoke] FAIL {}",failure);mc.stop();return;}
        if(!prepared){prepared=true;mc.options.renderDistance().set(5);mc.options.framerateLimit().set(60);mc.options.fov().set(65);mc.options.hideGui=true;mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc,p->{
                var l=p.serverLevel();var all=new ArrayList<Entity>();l.getAllEntities().forEach(e->{if(!(e instanceof ServerPlayer))all.add(e);});all.forEach(Entity::discard);
                var d=PatrolData.get(l);d.tasks.clear();d.sites.clear();d.cooldowns.clear();d.setDirty();
                l.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false,l.getServer());
                l.setDayTime(18000);l.setWeatherParameters(60000,0,false,false);
                for(int x=-8;x<=8;x++)for(int z=-5;z<=8;z++)for(int y=79;y<=84;y++)l.setBlock(new BlockPos(x,y,z),y==79||y==84||x==-8||x==8||z==-5||z==8?Blocks.BLACK_CONCRETE.defaultBlockState():Blocks.AIR.defaultBlockState(),2);
                p.setGameMode(GameType.CREATIVE);p.getInventory().clearContent();p.teleportTo(l,.5,80,5,180,14);
                int i=0;for(var rarity:com.atlanticpho.destiny2mod.component.Rarity.values()){
                    var gun=WorkshopLoot.adeptGun(123,ResourceLocation.parse("destiny2mod:loot_smoke"));gun.set(ModDataComponents.RARITY.get(),rarity);
                    var drop=new ItemEntity(l,-3+i,80.65,0,gun);drop.setNoGravity(true);drop.setDeltaMovement(Vec3.ZERO);drop.setNeverPickUp();l.addFreshEntity(drop);i++;
                }
                var material=new LootItemEntity(LootDrops.ITEM.get(),l);material.setItem(new ItemStack(Items.COPPER_INGOT,2));material.setPos(2,80.65,0);material.setNoGravity(true);material.setDeltaMovement(Vec3.ZERO);material.setNeverPickUp();l.addFreshEntity(material);
                var glimmer=new GlimmerPickupEntity(LootDrops.GLIMMER.get(),l);glimmer.configure(150,p.getUUID());glimmer.setPos(3,80.65,0);glimmer.setNoGravity(true);l.addFreshEntity(glimmer);
                ready=true;
            });return;
        }
        if(resourceReload!=null){
            if(!resourceReload.isDone()){if(++reloadWait>1200){failure="resource reload timeout";mc.stop();}return;}
            try{resourceReload.join();}catch(Exception e){failure=e.toString();mc.stop();return;}
            resourceReload=null;
        }
        // The reload future completes before the Mojang overlay finishes fading.
        if(ticks>=180&&ticks<185&&mc.getOverlay()!=null)return;
        if(!ready)return;if(mc.screen!=null)mc.setScreen(null);ticks++;
        try{
            if(ticks==80){
                if(Boolean.getBoolean("destiny2mod.requireLootShaders"))check(com.atlanticpho.destiny2mod.client.render.MeshShaders.isIrisShaderPackInUse(),"Iris shader pack is actually active");
                check(LootDropRenderer.ready(),"all original loot assets loaded");check(LootDropRenderer.hdrRendered(),"floating point loot pass composed");capture(mc,"native-dark");Destiny2Mod.LOGGER.info("[LootSmoke] PASS twelve native variants loaded; seven loot roles rendered through HDR pass; shaders={}",com.atlanticpho.destiny2mod.client.render.MeshShaders.isIrisShaderPackInUse());}
            if(ticks==90)server(mc,p->{
                for(int x=-7;x<=7;x++)for(int z=-4;z<=7;z++)p.serverLevel().setBlock(new BlockPos(x,84,z),Blocks.SEA_LANTERN.defaultBlockState(),2);
            });
            if(ticks==115)capture(mc,"native-lit");
            if(ticks==120)server(mc,p->p.teleportTo(p.serverLevel(),2.5,80,1.5,180,28));
            if(ticks==150){visiblePixels(mc);capture(mc,"material-glimmer-close");}
            if(ticks==155)server(mc,p->{for(int x=2;x<=3;x++)for(int y=80;y<=81;y++)p.serverLevel().setBlock(new BlockPos(x,y,0),Blocks.STONE.defaultBlockState(),2);});
            if(ticks==160)org.lwjgl.glfw.GLFW.glfwSetWindowSize(mc.getWindow().getWindow(),960,540);
            if(ticks==175){check(LootDropRenderer.hdrRendered(),"HDR target follows window resize");capture(mc,"depth-resized");}
            if(ticks==180){
                server(mc,p->{for(int x=2;x<=3;x++)for(int y=80;y<=81;y++)p.serverLevel().setBlock(new BlockPos(x,y,0),Blocks.AIR.defaultBlockState(),2);});
                resourceReload=mc.reloadResourcePacks();
            }
            if(ticks==185){check(LootDropRenderer.ready()&&LootDropRenderer.hdrRendered(),"HDR resources rebuilt after reload");capture(mc,"resource-reload");Destiny2Mod.LOGGER.info("[LootSmoke] PASS HDR resize and resource reload; depth-occlusion screenshot captured");}
            if(ticks==190)server(mc,p->{
                var l=p.serverLevel();var list=new ArrayList<Entity>();l.getAllEntities().forEach(e->{if(e instanceof ItemEntity||e instanceof GlimmerPickupEntity)list.add(e);});list.forEach(Entity::discard);
                var d=PatrolData.get(l);var pos=new BlockPos(0,80,0);var site=new PatrolData.Site(UUID.randomUUID(),pos.offset(-4,0,0),pos,pos,pos,pos);d.sites.put(site.id(),site);
                var task=new PatrolData.Task(p.getUUID(),site.id(),0);task.complete=true;task.glimmer=150;task.chestUntil=l.getGameTime()+2400;
                original=WorkshopLoot.adeptGun(187,ResourceLocation.parse("destiny2mod:loot_smoke"));task.rewards.add(original.copy());task.rewards.add(new ItemStack(Items.COPPER_INGOT,2));d.tasks.put(p.getUUID(),task);d.setDirty();
                var chest=new PatrolStationEntity(EnemyEntities.PATROL_STATION.get(),l);chest.configure(site.id(),2,0,p.getUUID());chest.setPos(Vec3.atBottomCenterOf(pos));l.addFreshEntity(chest);
                for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.STONE,64));p.inventoryMenu.broadcastChanges();before=Workshop.balance(p);p.teleportTo(l,.5,80,3.5,180,18);
            });
            if(ticks==225)KeyMapping.click(GhostClient.INTERACT.getKey());
            if(ticks==232)capture(mc,"chest-ejection");
            // Ejection is random; keep the observer away before pickup delay
            // expires, so a legitimate early collision cannot flake this check.
            if(ticks==233)server(mc,p->p.teleportTo(p.serverLevel(),6.5,80,3.5,180,18));
            if(ticks==265)server(mc,p->{
                check(!PatrolData.get(p.serverLevel()).tasks.containsKey(p.getUUID()),"E dispatch closes chest");check(Workshop.balance(p)==before,"no direct wallet credit");
                var drops=p.serverLevel().getEntitiesOfClass(LootItemEntity.class,p.getBoundingBox().inflate(10));check(drops.size()==2,"full bag leaves both chest rewards in world");
                var money=p.serverLevel().getEntitiesOfClass(GlimmerPickupEntity.class,p.getBoundingBox().inflate(10));check(money.size()==1,"one currency block");money.getFirst().setPos(p.position());money.getFirst().setDeltaMovement(Vec3.ZERO);
            });
            if(ticks==285)server(mc,p->{
                check(Workshop.balance(p)==before+150,"actual server collision credits once despite full bag");
                p.getInventory().setItem(34,ItemStack.EMPTY);p.getInventory().setItem(35,ItemStack.EMPTY);p.inventoryMenu.broadcastChanges();
                p.serverLevel().getEntitiesOfClass(LootItemEntity.class,p.getBoundingBox().inflate(10)).forEach(e->{e.setPos(p.position());e.setDeltaMovement(Vec3.ZERO);});
            });
            if(ticks==310)server(mc,p->{
                check(p.serverLevel().getEntitiesOfClass(LootItemEntity.class,p.getBoundingBox().inflate(10)).isEmpty(),"ground rewards consumed on touch");
                check(p.getInventory().items.stream().anyMatch(s->ItemStack.matches(s,original)),"original weapon UUID/perks/light delivered");
                check(Workshop.balance(p)==before+150,"no duplicate currency");Destiny2Mod.LOGGER.info("[LootSmoke] PASS E chest ejection, full bag, actual currency collision, item pickup and exact weapon roll");
            });
            if(ticks==335)mc.stop();
        }catch(Throwable e){failure=e.toString();Destiny2Mod.LOGGER.error("[LootSmoke] failed",e);}
    }
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,"loot-"+name+".png",mc.getMainRenderTarget(),m->Destiny2Mod.LOGGER.info("[LootSmoke] screenshot {}",name));}
    private static void visiblePixels(Minecraft mc){
        // At this camera the three silhouettes occupy separate columns against
        // black concrete. Rendering a pass is not proof Iris kept its output.
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            int[] lit=new int[3];int w=image.getWidth(),h=image.getHeight();
            for(int y=h/4;y<h*3/4;y++)for(int x=0;x<w*3/4;x++){
                int pixel=image.getPixelRGBA(x,y);
                if(Math.max(pixel&255,Math.max(pixel>>8&255,pixel>>16&255))>180)lit[Math.min(2,x*4/w)]++;
            }
            for(int i=0;i<3;i++)check(lit[i]>100,"visible pixels for engram/material/glimmer column "+i+": "+lit[i]);
            Destiny2Mod.LOGGER.info("[LootSmoke] PASS actual framebuffer loot visibility {}",Arrays.toString(lit));
        }
    }
}
