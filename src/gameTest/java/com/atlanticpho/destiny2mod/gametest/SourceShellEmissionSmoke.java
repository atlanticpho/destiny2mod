package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.render.NativeGearViewColor;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import java.nio.file.*;

/** Exercises the actual buffered shader upload with distinct rendered stacks. */
final class SourceShellEmissionSmoke {
    private static int tick,frameId=-1;
    private static volatile boolean ready;
    private static volatile String failure;
    private static long lastDraw;
    private static final JsonArray phases=new JsonArray();
    private static JsonObject phase;
    private static int samples;
    private static float min,max;
    private static final String SALVATION="weapon_370712896",OTHER="weapon_1594120904";
    private static void check(boolean value,String detail){if(!value)throw new AssertionError("Shell emission: "+detail);}
    private static void server(Minecraft mc,java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> action){
        var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{action.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(uuid));ready=true;}
            catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[ShellEmission] SERVER_FAIL",error);}
        });
    }
    private static ItemStack gun(String slug,int ammo){
        var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());
        ((GunItem)stack.getItem()).initializeStoredComponents(stack);
        var item=IGun.getIGunOrNull(stack);item.setCurrentAmmoCount(stack,ammo);item.setBulletInBarrel(stack,false);
        com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);return stack;
    }
    private static void begin(String name){
        phase=new JsonObject();phase.addProperty("phase",name);samples=0;min=Float.POSITIVE_INFINITY;max=Float.NEGATIVE_INFINITY;
        lastDraw=NativeGearViewColor.configuredEmissionDraws();
    }
    private static void verifyCompositeState(Minecraft mc,ItemStack stack,boolean fixed){
        String name="destiny2_gunpack:textures/gun/uv/"+SALVATION+(fixed?"_opaque_static":"");
        var color=net.minecraft.resources.ResourceLocation.parse(name+".png");
        JsonObject binding;
        try(var reader=mc.getResourceManager().getResourceOrThrow(net.minecraft.resources.ResourceLocation.parse(name+".view.json")).openAsReader()){
            binding=JsonParser.parseReader(reader).getAsJsonObject();
        }catch(Exception e){throw new IllegalStateException(e);}
        var type=com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.select(color,
            com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.entityCutoutTriangles(color),stack);
        check(com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.owns(type),"native material RenderType required");
        // Overlay and lightmap setup run after the shader state's configure.
        // Inspect after the whole CompositeState, not just its upload callback.
        type.setupRenderState();
        try{
            var textures=mc.getTextureManager();
            int mask=textures.getTexture(net.minecraft.resources.ResourceLocation.parse(binding.get("mask").getAsString())).getId();
            int raw=textures.getTexture(net.minecraft.resources.ResourceLocation.parse(binding.get("raw_color").getAsString())).getId();
            check(com.mojang.blaze3d.systems.RenderSystem.getShaderTexture(1)==mask,"source coverage was replaced after shader setup");
            check(com.mojang.blaze3d.systems.RenderSystem.getShaderTexture(10)==raw,"raw shell colour was replaced after shader setup");
            phase.addProperty("composite_state_mask_bound",true);phase.addProperty("composite_state_raw_bound",true);
        }finally{type.clearRenderState();}
        phase.add("pixel_consumption",SourceShellPixelProbe.run(mc,stack,color));
    }
    private static void sample(int expected){
        long draw=NativeGearViewColor.configuredEmissionDraws();if(draw==lastDraw)return;lastDraw=draw;
        check(NativeGearViewColor.lastEmissionRounds()==expected,"rendered stack ammo mismatch: "+NativeGearViewColor.lastEmissionRounds()+" vs "+expected);
        var colors=NativeGearViewColor.lastEmissionColors();check(colors.length==2,"both original shell programs must upload");
        for(var color:colors){
            for(float v:color)check(Float.isFinite(v),"nonfinite source expression");
            if(expected==0){check(Math.abs(color[0])<1e-5f&&Math.abs(color[1]-14.28f)<1e-4f&&Math.abs(color[2]-15)<1e-5f,"empty-magazine original CB colour");}
            else check(color[0]>=.999f&&color[0]<=45.001f&&Math.abs(color[1])+Math.abs(color[2])<1e-5f,"loaded-magazine original CB colour");
        }
        for(int c=0;c<4;c++)check(Math.abs(colors[0][c]-colors[1][c])<1e-5f,"B8 and BB original expressions disagree");
        min=Math.min(min,colors[0][0]);max=Math.max(max,colors[0][0]);samples++;
    }
    private static void end(Minecraft mc,boolean dynamic){
        check(samples>10,"too few actual shader uploads");if(dynamic)check(max-min>20,"original time expression did not advance");
        phase.addProperty("shader_samples",samples);phase.addProperty("red_min",min);phase.addProperty("red_max",max);phases.add(phase);
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            var dir=mc.gameDirectory.toPath().resolve("screenshots/source-shell-emission");Files.createDirectories(dir);
            image.writeToFile(dir.resolve(phase.get("phase").getAsString()+".png"));
        }catch(Exception e){throw new IllegalStateException(e);}
    }
    static void tick(Minecraft mc){
        if(Boolean.getBoolean("destiny2mod.shellSkinEmissionSmoke")){SourceShellSkinEmissionSmoke.tick(mc);return;}
        if(failure!=null)throw new AssertionError(failure);
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);
        mc.player.getInventory().selected=0;
        if(tick==0){tick++;ready=false;server(mc,p->{
            var level=p.serverLevel();
            for(var e:level.getEntitiesOfClass(ItemFrame.class,new net.minecraft.world.phys.AABB(-6,78,-35,6,86,6)))e.discard();
            p.getInventory().setItem(0,gun(SALVATION,8));p.inventoryMenu.broadcastChanges();
        });return;}
        if(!ready)return;tick++;
        if(tick==50){begin("loaded-in-hand");verifyCompositeState(mc,mc.player.getMainHandItem(),false);}
        if(tick>50&&tick<90)sample(8);
        if(tick==90){end(mc,true);ready=false;server(mc,p->{p.getInventory().setItem(0,gun(SALVATION,0));p.inventoryMenu.broadcastChanges();});}
        if(tick==120){begin("empty-in-hand");verifyCompositeState(mc,mc.player.getMainHandItem(),false);}
        if(tick>120&&tick<150)sample(0);
        if(tick==150){end(mc,false);ready=false;server(mc,p->{
            var level=p.serverLevel();level.setBlock(new BlockPos(0,81,0),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),2);
            var frame=new ItemFrame(level,new BlockPos(0,81,1),Direction.SOUTH);frame.setItem(gun(SALVATION,8));level.addFreshEntity(frame);frameId=frame.getId();
            p.getInventory().setItem(0,gun(OTHER,5));p.inventoryMenu.broadcastChanges();
        });}
        if(tick==190){check(frameId>=0&&mc.level.getEntity(frameId)!=null,"item frame missing");begin("loaded-frame-other-gun-held");verifyCompositeState(mc,((ItemFrame)mc.level.getEntity(frameId)).getItem(),true);}
        if(tick>190&&tick<230)sample(8);
        if(tick==230){
            end(mc,true);var report=new JsonObject();report.addProperty("status","pass");report.addProperty("visual_parity_verified",false);report.add("phases",phases);
            try{Files.writeString(mc.gameDirectory.toPath().resolve("source-shell-emission-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}
            catch(Exception e){throw new IllegalStateException(e);}
            Destiny2Mod.LOGGER.info("[ShellEmission] PASS loaded/empty original time expressions and rendered-stack snapshot {}",report);
            server(mc,p->{var e=p.serverLevel().getEntity(frameId);if(e!=null)e.discard();});mc.stop();
        }
    }
}
