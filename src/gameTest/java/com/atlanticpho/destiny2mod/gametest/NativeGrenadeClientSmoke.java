package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.PulseGrenadeEntity;
import com.atlanticpho.destiny2mod.client.render.NativeGrenadeExplosionPreview;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ClientCommandHandler;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.concurrent.CompletableFuture;
import org.lwjgl.opengl.*;

/** Disposable-world render and lifecycle acceptance check; excluded from release JAR. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NativeGrenadeClientSmoke {
    private static boolean prepared,done;
    private static volatile boolean ready;
    private static int ticks,startup,overlayWait;
    private static CompletableFuture<Void> reload;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if(!Boolean.getBoolean("destiny2mod.nativeGrenadeSmoke")||done)return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        try {
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null) {
                if(++startup>2400)throw new IllegalStateException("startup timeout: "+mc.screen);
                return;
            }
            mc.options.hideGui=ticks<420||ticks>456;if(mc.screen!=null && reload==null)mc.setScreen(null);
            if(!prepared) {
                java.nio.file.Files.deleteIfExists(mc.gameDirectory.toPath().resolve("acceptance.json"));
                prepared=true;mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
                mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
                mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                var id=mc.player.getUUID();
                mc.getSingleplayerServer().execute(()->{
                    var player=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=player.serverLevel();
                    level.setDayTime(14000);level.setWeatherParameters(6000,0,false,false);
                    var actors=new java.util.ArrayList<net.minecraft.world.entity.Entity>();
                    for(var entity:level.getAllEntities())if(!(entity instanceof net.minecraft.world.entity.player.Player))actors.add(entity);
                    actors.forEach(net.minecraft.world.entity.Entity::discard);
                    for(int x=-12;x<=12;x++)for(int z=-12;z<=12;z++)for(int y=79;y<=87;y++)
                        level.setBlock(new BlockPos(x,y,z),(y==79?Blocks.SMOOTH_STONE:Blocks.AIR).defaultBlockState(),2);
                    for(int x=-5;x<=5;x++)for(int y=80;y<=84;y++)level.setBlock(new BlockPos(x,y,-3),Blocks.STONE_BRICKS.defaultBlockState(),2);
                    player.setGameMode(GameType.SPECTATOR);
                    player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                    player.teleportTo(level,0,82,9,180,8);ready=true;
                });return;
            }
            if(!ready)return;
            if(reload!=null) {
                if(!reload.isDone())return;
                reload.join();reload=null;command("d2native explosion");
                Destiny2Mod.LOGGER.info("[NativeGrenadeSmoke] reload and respawn passed");
            }
            // Reload completion precedes the loading overlay's fade-out. Screen shaders
            // intentionally wait for that overlay; do not count these as rendered test frames.
            if(mc.getOverlay()!=null){if(++overlayWait>600)throw new IllegalStateException("loading overlay timeout");return;}
            overlayWait=0;ticks++;
            if(ticks==70)checkDdsUpload();
            if(ticks==80){command("d2native explosion");checkLoaded();}
            if(ticks==81||ticks==84||ticks==92||ticks==110||ticks==155)capture("manual-"+ticks);
            if(ticks==180)command("d2native explosion bolts");
            if(ticks==181||ticks==184||ticks==187)capture("center-bolts-"+ticks);
            if(ticks==190)checkCenterBolts();
            if(ticks==260){command("d2native explosion stop");checkEmpty();command("d2native explosion grenades true");spawnGrenade();}
            if(ticks==265||ticks==275||ticks==310||ticks==345)capture("grenade-"+ticks);
            if(ticks==280) {
                boolean replacement=false;
                for(var entity:mc.level.entitiesForRendering())if(entity instanceof PulseGrenadeEntity g)replacement|=NativeGrenadeExplosionPreview.replaces(g);
                if(!replacement)throw new IllegalStateException("detonated grenade not replaced");
                checkLoaded();Destiny2Mod.LOGGER.info("[NativeGrenadeSmoke] grenade replacement passed");
            }
            if(ticks==380){command("d2native explosion grenades false");checkEmpty();reload=mc.reloadResourcePacks();}
            if(ticks==384||ticks==394)capture("reload-"+ticks);
            if(ticks==420)command("d2native radial 8 0.08 5");
            if(ticks==428){checkScreen();capture("screen-8");command("d2native radial 12 0.08 5");}
            if(ticks==436){checkScreen();capture("screen-12");command("d2native radial 16 0.08 5");}
            if(ticks==444){checkScreen();capture("screen-16");mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);}
            if(ticks==448){checkScreenStopped();mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);command("d2native radial 8 0.08 5");}
            if(ticks==456){checkScreen();command("d2native stop");checkScreenStopped();}
            if(ticks==560) {
                checkLoaded();command("d2native explosion stop");checkEmpty();
                done=true;java.nio.file.Files.writeString(mc.gameDirectory.toPath().resolve("acceptance.json"),
                    "{\"passed\":true,\"runtime_layers\":8,\"center_bolts\":true,\"manual\":true,\"grenade_trigger\":true,\"resource_reload\":true,\"stop_cleanup\":true,\"dds_unpack_state\":true,\"first_person_shader_probes\":true,\"camera_cleanup\":true,\"native_fidelity_verified\":false,\"runtime_sha256\":\""+fingerprint()+"\"}\n");
                Destiny2Mod.LOGGER.info("[NativeGrenadeSmoke] PASS eight layers/center-bolts/manual/grenade/reload/cleanup/DDS/screen");mc.stop();
            }
        } catch(Exception error) {
            done=true;Destiny2Mod.LOGGER.error("[NativeGrenadeSmoke] FAILED tick="+ticks,error);mc.stop();
        }
    }
    private static void spawnGrenade(){
        var server=Minecraft.getInstance().getSingleplayerServer();server.execute(()->{
            var level=server.overworld();var g=new PulseGrenadeEntity(ModRegistry.PULSE_GRENADE.get(),level);
            g.setPos(0,80.15,0);g.detonate();level.addFreshEntity(g);
        });
    }
    private static void command(String command)throws Exception {
        int result=ClientCommandHandler.getDispatcher().execute(command,ClientCommandHandler.getSource());
        if(result!=1)throw new IllegalStateException("command failed: "+command);
    }
    private static Object field(String name)throws Exception {
        var f=NativeGrenadeExplosionPreview.class.getDeclaredField(name);f.setAccessible(true);return f.get(null);
    }
    private static void checkLoaded()throws Exception {
        if((boolean)field("failed")||(int)field("render")==0)throw new IllegalStateException("native render failed");
        for(String name:new String[]{"FLASH","CLOUD"}) {
            var c=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeGrenadeLitLayers");
            var f=c.getDeclaredField(name);f.setAccessible(true);var layer=f.get(null);
            for(String program:new String[]{"curves","graphics"}){var p=layer.getClass().getDeclaredField(program);p.setAccessible(true);if(p.getInt(layer)==0)throw new IllegalStateException("unloaded "+name+" "+program);}
        }
        checkGl();
    }
    private static void checkCenterBolts()throws Exception {
        var c=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeGrenadeCenterBolts");
        for(String name:new String[]{"curves","graphics","births","attributes","lutSampler"}) {
            var f=c.getDeclaredField(name);f.setAccessible(true);
            if(f.getInt(null)==0)throw new IllegalStateException("center bolts missing "+name);
        }
        var f=c.getDeclaredField("renderedFrames");f.setAccessible(true);
        if(f.getLong(null)==0)throw new IllegalStateException("center bolts never rendered");
        checkGl();Destiny2Mod.LOGGER.info("[NativeGrenadeSmoke] separate center bolts rendered");
    }
    private static Object screenField(String name)throws Exception {
        var c=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeGrenadeScreenPreview");
        var f=c.getDeclaredField(name);f.setAccessible(true);return f.get(null);
    }
    private static void checkScreen()throws Exception {
        var mc=Minecraft.getInstance();
        if((long)screenField("renderedFrames")==0||!(String.valueOf(screenField("failure"))).isEmpty())throw new IllegalStateException("screen shader failed: frames="+screenField("renderedFrames")+" taps="+screenField("taps")+" failure="+screenField("failure")+" screen="+mc.screen+" overlay="+mc.getOverlay()+" camera="+mc.options.getCameraType()+" hideGui="+mc.options.hideGui);
        checkGl();
    }
    private static void checkScreenStopped()throws Exception {
        if((int)screenField("taps")!=0||screenField("scene")!=null)throw new IllegalStateException("screen buffers survived stop/camera switch");
    }
    private static void checkGl(){int error=GL11.glGetError();if(error!=GL11.GL_NO_ERROR)throw new IllegalStateException("OpenGL error "+error);}
    private static String fingerprint()throws Exception {
        var files=new java.util.TreeMap<String,byte[]>();var resources=Minecraft.getInstance().getResourceManager();
        for(String directory:new String[]{"native_vfx","shaders/core"})
            for(var entry:resources.listResources(directory,id->id.getNamespace().equals("destiny2mod")&&id.getPath().startsWith("native_vfx/")||id.getNamespace().equals("minecraft")&&id.getPath().startsWith("shaders/core/d2_native_radial_")).entrySet())
                try(var stream=entry.getValue().open()){files.put("assets/"+entry.getKey().getNamespace()+"/"+entry.getKey().getPath(),stream.readAllBytes());}
        for(String name:new String[]{"NativeGrenadeExplosionPreview","NativeGrenadeSecondarySpark","NativeGrenadeShockwave","NativeGrenadeCore","NativeGrenadeCenterBolts","NativeGrenadeSmoke","NativeGrenadeLitLayers","NativeGrenadeSceneDepth","NativeGrenadeStepBindings","NativeGrenadeScreenPreview","NativeGrenadeParticlePreview","UploadState","NativeDdsTexture"})
            classBytes(Class.forName("com.atlanticpho.destiny2mod.client.render."+name),files);
        var digest=java.security.MessageDigest.getInstance("SHA-256");
        for(var entry:files.entrySet()){digest.update(entry.getKey().getBytes(java.nio.charset.StandardCharsets.UTF_8));digest.update((byte)0);digest.update(entry.getValue());}
        return java.util.HexFormat.of().formatHex(digest.digest());
    }
    private static void classBytes(Class<?> type,java.util.Map<String,byte[]> files)throws Exception {
        String path=type.getName().replace('.','/')+".class";
        try(var stream=type.getClassLoader().getResourceAsStream(path)){if(stream==null)throw new IllegalStateException("missing runtime class "+path);files.put(path,stream.readAllBytes());}
        for(var child:type.getDeclaredClasses())classBytes(child,files);
    }
    private static void checkDdsUpload()throws Exception {
        int[] keys={GL11.GL_UNPACK_ALIGNMENT,GL11.GL_UNPACK_ROW_LENGTH,GL11.GL_UNPACK_SKIP_ROWS,GL11.GL_UNPACK_SKIP_PIXELS};
        int[] saved=new int[keys.length],poison={8,4096,13,17};
        for(int i=0;i<keys.length;i++)saved[i]=GL11.glGetInteger(keys[i]);
        int previous=GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING),pbo=GL15.glGenBuffers();
        net.minecraft.client.renderer.texture.AbstractTexture texture=null;
        try {
            GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,pbo);GL15.glBufferData(GL21.GL_PIXEL_UNPACK_BUFFER,32,GL15.GL_STATIC_DRAW);
            for(int i=0;i<keys.length;i++)GL11.glPixelStorei(keys[i],poison[i]);
            var c=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeDdsTexture");
            var ctor=c.getDeclaredConstructor(net.minecraft.resources.ResourceLocation.class,int.class);ctor.setAccessible(true);
            texture=(net.minecraft.client.renderer.texture.AbstractTexture)ctor.newInstance(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2mod","native_vfx/core/80c23fcf.dds"),29);
            texture.load(Minecraft.getInstance().getResourceManager());
            for(int i=0;i<keys.length;i++)if(GL11.glGetInteger(keys[i])!=poison[i])throw new IllegalStateException("DDS leaked unpack state");
            if(GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING)!=pbo)throw new IllegalStateException("DDS leaked upload buffer");
            checkGl();Destiny2Mod.LOGGER.info("[NativeGrenadeSmoke] DDS poisoned unpack/PBO regression passed");
        } finally {
            if(texture!=null)texture.releaseId();
            for(int i=0;i<keys.length;i++)GL11.glPixelStorei(keys[i],saved[i]);
            GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,previous);GL15.glDeleteBuffers(pbo);
        }
    }
    private static void checkEmpty()throws Exception {
        if(!((java.util.List<?>)field("BURSTS")).isEmpty()||(boolean)field("grenades"))throw new IllegalStateException("native buffers not cleared");
    }
    private static void capture(String name){
        var mc=Minecraft.getInstance();Screenshot.grab(mc.gameDirectory,"native-"+name+".png",mc.getMainRenderTarget(),
            message->Destiny2Mod.LOGGER.info("[NativeGrenadeSmoke] screenshot {}",name));
    }
}
