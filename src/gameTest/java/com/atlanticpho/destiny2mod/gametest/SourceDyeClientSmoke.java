package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.skin.*;
import com.atlanticpho.destiny2mod.client.render.DyeEmissionRenderer;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import java.nio.file.*;
import java.util.*;

/** Real client resource upload, server-authoritative selection, independent copies, and GPU glow. */
final class SourceDyeClientSmoke {
    private static final String[] WEAPONS={"weapon_1392919471","weapon_4230965989"};
    private static final String[] SHADERS=Boolean.getBoolean("destiny2mod.dyePbrOnly")?new String[]{"destiny2_shared:3650581589"}:new String[]{"destiny2_shared:2357830697","destiny2_shared:1781477733","destiny2_shared:3650581584","destiny2_shared:3650581589"};
    private static int shaderIndex(){return index%SHADERS.length;}
    private static int weaponIndex(){return index/SHADERS.length;}
    private static int ticks,index=-1,stage,renderTicks,uiStage,uiTick;private static boolean prepared,requested;
    private static volatile boolean ready;private static volatile Throwable serverFailure;private static long draws,depthSamples,changedPixels,gearDraws;private static float[][] earlier;
    private static final JsonArray rows=new JsonArray();private static JsonObject row;
    private static boolean fullScope,tintScope;private static int[] previousTextureIds;private static long[] previousTextureHashes;
    private static long rebuildUpdates;private static int[] rebuildIds;
    private static ClientSkinManager.MaterialSet preReloadMaterial;
    private static java.util.concurrent.CompletableFuture<Void> resourceReload;
    private static boolean iris(){return com.atlanticpho.destiny2mod.client.render.MeshShaders.isIrisShaderPackInUse();}
    private static long tintBindings(){return iris()?DyeEmissionRenderer.renderedDraws():DynamicDyeEmission.configuredGearBindings();}
    private static float[][] tintColors(){return iris()?DyeEmissionRenderer.lastColors():DynamicDyeEmission.lastGearColors();}
    private static int[] textureIds(ClientSkinManager.MaterialSet material){
        var tm=Minecraft.getInstance().getTextureManager();return new int[]{tm.getTexture(material.color()).getId(),tm.getTexture(material.normal()).getId(),tm.getTexture(material.specular()).getId()};
    }
    /** Test-only synchronous readback, never part of the production renderer. */
    private static long[] textureHashes(ClientSkinManager.MaterialSet material){
        var tm=Minecraft.getInstance().getTextureManager();int[] ids=textureIds(material);
        var color=(net.minecraft.client.renderer.texture.DynamicTexture)tm.getTexture(material.color());
        var buffer=org.lwjgl.BufferUtils.createByteBuffer(color.getPixels().getWidth()*color.getPixels().getHeight()*4);
        int previous=org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);long[] hashes=new long[3];
        try{for(int i=0;i<ids.length;i++){
            org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,ids[i]);buffer.clear();
            org.lwjgl.opengl.GL11.glGetTexImage(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,0,org.lwjgl.opengl.GL11.GL_RGBA,org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE,buffer);
            var crc=new java.util.zip.CRC32();crc.update(buffer);hashes[i]=crc.getValue();
        }}finally{org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,previous);}
        return hashes;
    }
    private static net.minecraft.client.gui.components.AbstractWidget widget(Minecraft mc,String label){
        return mc.screen.children().stream().filter(e->e instanceof net.minecraft.client.gui.components.AbstractWidget)
            .map(e->(net.minecraft.client.gui.components.AbstractWidget)e).filter(e->e.getMessage().getString().equals(label))
            .findFirst().orElseThrow(()->new AssertionError("Missing shader control "+label));
    }
    private static void point(Minecraft mc,String label){var w=widget(mc,label);mc.screen.mouseMoved(w.getX()+w.getWidth()/2.0,w.getY()+w.getHeight()/2.0);mc.screen.setFocused(w);}
    private static void click(Minecraft mc,String label,int button){var w=widget(mc,label);mc.screen.mouseClicked(w.getX()+w.getWidth()/2.0,w.getY()+w.getHeight()/2.0,button);}
    private static void release(Minecraft mc,String label,int button){var w=widget(mc,label);mc.screen.mouseReleased(w.getX()+w.getWidth()/2.0,w.getY()+w.getHeight()/2.0,button);}
    private static String shaderName(){return ShaderCatalog.entries().stream().filter(s->s.id().equals(SHADERS[shaderIndex()])).findFirst().orElseThrow().name();}
    private static void open(Minecraft mc,ItemStack stack){mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.GunShaderScreen(null,stack));point(mc,"着色器");}
    private static void capture(Minecraft mc,String phase){
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            Path path=mc.gameDirectory.toPath().resolve("screenshots/source-dyes");Files.createDirectories(path);
            image.writeToFile(path.resolve(WEAPONS[weaponIndex()]+"-"+SHADERS[shaderIndex()].split(":")[1]+"-"+phase+".png"));
        }catch(Exception e){throw new IllegalStateException(e);}
    }
    private static void equip(Minecraft mc,String slug){
        mc.player.getInventory().selected=0;
        ready=false;var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
            ItemStack gun=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());ShotContext.ensureWeaponId(gun);
            gun.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(gun));
            var independent=gun.copy();independent.remove(ModDataComponents.WEAPON_INSTANCE_ID.get());ShotContext.ensureWeaponId(independent);
            p.getInventory().selected=0;p.getInventory().setItem(0,gun);p.getInventory().setItem(1,independent);
            p.inventoryMenu.broadcastChanges();ready=true;
        });
    }
    static void tick(Minecraft mc){
        if(serverFailure!=null)throw new AssertionError("Shader server test failed",serverFailure);
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(++ticks>2400)throw new AssertionError("Dye smoke world timeout");return;}
        if(!prepared){
            prepared=true;ticks=0;mc.setScreen(null);mc.player.getInventory().selected=0;mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);mc.options.fov().set(70);
            mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
            mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                for(var e:level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new net.minecraft.world.phys.AABB(-10,78,-40,10,90,10)))if(e!=p)e.discard();
                for(int x=-6;x<=6;x++)for(int z=-30;z<=6;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<87;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
                p.setGameMode(GameType.CREATIVE);p.getAbilities().flying=false;p.onUpdateAbilities();p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                p.teleportTo(level,0,80,4,180,0);
                try{
                    p.getInventory().selected=0;
                    int rejected=0,allowed=0;
                    for(var entry:ModRegistry.GENERATED_GUNS.entrySet()){
                        var stack=new ItemStack(entry.getValue().value());
                        var gun=(com.atlanticpho.destiny2mod.item.GunItem)stack.getItem();
                        gun.initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);p.getInventory().setItem(0,stack);
                        boolean supported=com.atlanticpho.destiny2mod.item.WeaponShaderService.supports(stack);
                        boolean selected=com.atlanticpho.destiny2mod.item.WeaponShaderService.applyMainHand(p,ShotContext.weaponId(stack),SHADERS[Math.min(2,SHADERS.length-1)]);
                        if(selected!=supported)throw new AssertionError("Rarity shader permission "+entry.getKey());
                        if(!supported){
                            stack.set(ModDataComponents.GUN_SKIN.get(),SHADERS[Math.min(2,SHADERS.length-1)]);gun.initializeStoredComponents(stack);
                            if(stack.has(ModDataComponents.GUN_SKIN.get()))throw new AssertionError("Unsupported stale shader retained "+entry.getKey());
                            rejected++;
                        }else allowed++;
                    }
                    Destiny2Mod.LOGGER.info("[SourceDye] RARITY_PASS allowed={} rejected={} stale-components-cleared=true",allowed,rejected);
                }catch(Throwable error){serverFailure=error;}
                ready=true;
            });return;
        }
        if(!ready)return;
        if(stage==0){
            if(++index>=WEAPONS.length*SHADERS.length){
                try{Files.writeString(mc.gameDirectory.toPath().resolve("source-dye-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(rows));}catch(Exception e){throw new IllegalStateException(e);}
                Destiny2Mod.LOGGER.info("[SourceDye] PASS {} material selections, independent copies, factory restoration",rows.size());mc.stop();return;
            }
            requested=false;ticks=0;uiStage=uiTick=0;stage=1;row=new JsonObject();row.addProperty("weapon",WEAPONS[weaponIndex()]);row.addProperty("shader",SHADERS[shaderIndex()]);
            IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);equip(mc,WEAPONS[weaponIndex()]);return;
        }
        if(++ticks>2400)throw new AssertionError("Dye selection timeout "+row);
        var stack=mc.player.getMainHandItem();var display=TimelessAPI.getGunDisplay(stack).orElse(null);if(display==null)return;
        if(stage==1){
            if(ticks<30||ShotContext.weaponId(stack).isEmpty())return;
            if(!requested){capture(mc,"factory");open(mc,stack);point(mc,shaderName());click(mc,shaderName(),1);release(mc,shaderName(),1);requested=true;return;}
            if(uiStage==0){
                if(stack.has(ModDataComponents.GUN_SKIN.get()))throw new AssertionError("Right-click preview changed held stack");
                var preview=stack.copy();preview.set(ModDataComponents.GUN_SKIN.get(),SHADERS[shaderIndex()]);
                if(GunSkins.failed(preview,display.getBaseModelTexture(),display.getGeoLocation()))throw new AssertionError("Preview synthesis failed "+row);
                if(GunSkins.materialFor(preview,display.getBaseModelTexture(),display.getGeoLocation())==null)return;
                capture(mc,"ui-preview");
                mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE,0,0);
                if(mc.screen==null)throw new AssertionError("Esc closed page instead of ending preview");
                click(mc,shaderName(),0);release(mc,shaderName(),0);uiStage=1;uiTick=ticks;return;
            }
            if(uiStage==1){
                if(stack.has(ModDataComponents.GUN_SKIN.get()))throw new AssertionError("Short click applied shader without hold");
                if(ticks-uiTick<16)return;
                point(mc,shaderName());click(mc,shaderName(),0);uiStage=2;return;
            }
            if(!SHADERS[shaderIndex()].equals(stack.get(ModDataComponents.GUN_SKIN.get())))return;
            release(mc,shaderName(),0);mc.setScreen(null);
            if(GunSkins.failed(stack,display.getBaseModelTexture(),display.getGeoLocation()))throw new AssertionError("Native dye synthesis failed "+row);
            var material=GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation());if(material==null)return;
            if(material.color().equals(display.getBaseModelTexture()))throw new AssertionError("Dye texture was not uploaded");
            var actualColor=com.atlanticpho.destiny2mod.client.render.SourceOpaqueFallback.textureFor(stack,display.getBaseModelTexture(),display.getGeoLocation(),net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,!iris());
            if(!actualColor.equals(material.color())||ClientSkinManager.forColor(actualColor)!=material)throw new AssertionError("Fixture owner differs from actual first-person material");
            var other=mc.player.getInventory().getItem(1);
            if(!GunSkins.textureFor(other,display).equals(display.getBaseModelTexture()))throw new AssertionError("Shader leaked into another copy");
            row.addProperty("material_key",material.key().digest());row.addProperty("source_hash",material.key().sourceHash());
            fullScope=material.dynamicMaterial()!=null;row.addProperty("full_dynamic_material",fullScope);row.addProperty("iris_shaderpack",iris());
            tintScope=material.dynamicEmission()!=null;
            if(!fullScope)row.add("source_tint_admission",SourceDyeTintAdmission.inspect(mc,material));
            row.addProperty("right_click_preview_is_local",true);row.addProperty("escape_ends_preview",true);row.addProperty("short_click_cancelled",true);row.addProperty("held_click_applied",true);
            draws=tintBindings();gearDraws=iris()?NativeDynamicDyePbr.updates():com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.configuredDraws();earlier=null;renderTicks=0;stage=2;ticks=0;return;
        }
        if(stage==2){
            renderTicks++;
            if(renderTicks==8)capture(mc,"hip");
            if(renderTicks==16)IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(true);
            if(renderTicks==36){
                capture(mc,"ads");long materialDraws=(iris()?NativeDynamicDyePbr.updates():com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.configuredDraws())-gearDraws;
                if(iris()&&fullScope){
                    var material=GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation());
                    row.add("actual_photon_shell_pixels",SourceDyePbrShellProbe.run(mc,stack,material));
                }
                row.addProperty("native_material_draws",materialDraws);
                if(!iris()||fullScope){if(materialDraws<=0)throw new AssertionError("Native material channels never consumed by the actual gun renderer");}
                else{
                    var material=GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation());
                    var fallback=com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.entityCutoutTriangles(material.color());
                    if(materialDraws!=0||com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.select(material.color(),fallback,stack,true,1)!=fallback)
                        throw new AssertionError("Static Iris material must retain its existing fallback");
                    if(!com.atlanticpho.destiny2mod.client.compat.IrisDynamicPbrBridge.hasExistingCompanions(mc.getTextureManager().getTexture(material.color())))
                        throw new AssertionError("Iris static material has no actual PBR companions");
                    row.addProperty("existing_iris_static_fallback_preserved",true);row.addProperty("iris_live_shell_input_recovered",false);
                }
            }
            // Native Gear now integrates changing o0 and decoded o2 in its lit pass.
            // Two time snapshots verify bound inputs, not a same-pose pixel subtraction.
            if(tintScope&&renderTicks==9){earlier=tintColors();draws=tintBindings();capture(mc,"dynamic-time-a");}
            if(fullScope&&renderTicks==9){
                earlier=iris()?NativeDynamicDyePbr.lastFields():NativeDynamicDye.lastFields();draws=iris()?NativeDynamicDyePbr.updates():NativeDynamicDye.configuredBindings();
                if(iris()){var material=GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation());previousTextureIds=textureIds(material);previousTextureHashes=textureHashes(material);}
                capture(mc,"dynamic-material-a");
            }
            if(fullScope&&renderTicks==14){
                var now=iris()?NativeDynamicDyePbr.lastFields():NativeDynamicDye.lastFields();double delta=0;
                if(earlier!=null&&now!=null)for(int s=0;s<63;s++)for(int k=0;k<4;k++)delta=Math.max(delta,Math.abs(earlier[s][k]-now[s][k]));
                long bindings=(iris()?NativeDynamicDyePbr.updates():NativeDynamicDye.configuredBindings())-draws;
                row.addProperty("dynamic_material_bindings",bindings);row.addProperty("dynamic_material_field_delta",delta);
                if(bindings<=0||delta<1e-4)throw new AssertionError("Full source dye scope did not reach actual Gear renderer "+row);
                if(iris()){
                    var material=GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation());
                    boolean sameIds=Arrays.equals(previousTextureIds,textureIds(material));var hashes=textureHashes(material);
                    boolean borrowed=com.atlanticpho.destiny2mod.client.compat.IrisDynamicPbrBridge.hasExistingCompanions(mc.getTextureManager().getTexture(material.color()));
                    row.addProperty("same_actual_pbr_texture_ids",sameIds);row.addProperty("iris_borrowed_exact_companions",borrowed);
                    row.add("earlier_actual_gpu_color_normal_specular_crc32",new Gson().toJsonTree(previousTextureHashes));row.add("later_actual_gpu_color_normal_specular_crc32",new Gson().toJsonTree(hashes));
                    if(!sameIds||!borrowed||hashes[0]==previousTextureHashes[0]||NativeDynamicDyePbr.failed())throw new AssertionError("Iris must consume the same live GPU-updated PBR owner "+row);
                }
                capture(mc,"dynamic-material-b");
            }
            if(tintScope&&renderTicks==14){
                capture(mc,"dynamic-time-b");
                row.addProperty("dynamic_tint_consumer",iris()?"existing Iris additive dye pass":"native Gear uniforms");
                row.addProperty("dynamic_tint_bindings",tintBindings()-draws);
                row.addProperty("same_pose_pixel_verification",false);
                row.addProperty("dynamic_verification","Source coverage and actual uploaded GPU weights, actual consumer submissions and two bound time snapshots; not full-scene pixel parity");
                var now=tintColors();double delta=0;if(earlier!=null&&now!=null)for(int s=0;s<6;s++)for(int k=0;k<3;k++)delta=Math.max(delta,Math.abs(earlier[s][k]-now[s][k]));
                row.addProperty("dynamic_tint_delta",delta);
                if(tintBindings()<=draws||delta<1e-4)throw new AssertionError("Source dye time program did not reach its actual renderer "+row);
            }
            if(!fullScope&&!tintScope&&renderTicks==14){
                if(tintBindings()!=draws)throw new AssertionError("Zero source dye coverage must not borrow another material's tint binding "+row);
                row.addProperty("zero_source_tint_is_explicit_negative",true);row.addProperty("unexpected_tint_consumer_submissions",0);
            }
            if(iris()&&fullScope&&Boolean.getBoolean("destiny2mod.dyePbrOnly")){
                if(renderTicks==18){
                    var material=GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation());
                    SourceDyePbrWitness.begin(material.color());
                }
                if(renderTicks>=40){
                    if(!SourceDyePbrWitness.complete())return;
                    row.add("actual_gpu_producer_profile",SourceDyePbrWitness.report());SourceDyePbrWitness.end();
                    if(index==0){stage=4;ticks=0;return;}
                    IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);open(mc,stack);point(mc,"默认着色器");click(mc,"默认着色器",0);stage=3;ticks=0;return;
                }
            }
            if(renderTicks==41){IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);open(mc,stack);point(mc,shaderName());}
            if(renderTicks==46)capture(mc,"ui");
            if(renderTicks==48){point(mc,"默认着色器");click(mc,"默认着色器",0);stage=3;ticks=0;}
            return;
        }
        if(stage==4){
            var material=GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation());
            if(material==null)return;
            rebuildIds=textureIds(material);rebuildUpdates=NativeDynamicDyePbr.updates();
            NativeDynamicDyePbr.clear();stage=5;ticks=0;return;
        }
        if(stage==5){
            var material=GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation());
            if(material==null||ticks<4||NativeDynamicDyePbr.updates()<=rebuildUpdates)return;
            if(!Arrays.equals(rebuildIds,textureIds(material))||NativeDynamicDyePbr.failed())throw new AssertionError("Same output IDs must receive a newly compiled/recreated producer");
            row.addProperty("same_texture_ids_producer_recreated",true);row.addProperty("same_id_recreated_updates",NativeDynamicDyePbr.updates()-rebuildUpdates);
            preReloadMaterial=material;rebuildUpdates=NativeDynamicDyePbr.updates();
            resourceReload=mc.reloadResourcePacks();stage=6;ticks=0;return;
        }
        if(stage==6){
            if(!resourceReload.isDone())return;resourceReload.join();
            var material=GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation());
            if(material==null||ticks<8||NativeDynamicDyePbr.updates()<=rebuildUpdates)return;
            boolean borrowed=com.atlanticpho.destiny2mod.client.compat.IrisDynamicPbrBridge.hasExistingCompanions(mc.getTextureManager().getTexture(material.color()));
            if(!borrowed)return;
            if(material==preReloadMaterial||!material.key().equals(preReloadMaterial.key())||NativeDynamicDyePbr.failed())throw new AssertionError("F3T must rebuild current material and live producer from the same original resources");
            row.addProperty("actual_f3t_resource_reload",true);row.addProperty("same_resource_key_after_f3t",true);row.addProperty("actual_f3t_gpu_producer_updates",NativeDynamicDyePbr.updates()-rebuildUpdates);
            row.addProperty("actual_f3t_exact_iris_companions",borrowed);row.add("actual_texture_ids_after_f3t",new Gson().toJsonTree(textureIds(material)));capture(mc,"after-resource-reload");
            IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);open(mc,stack);point(mc,"默认着色器");click(mc,"默认着色器",0);stage=3;ticks=0;return;
        }
        if(stage==3&&!stack.has(ModDataComponents.GUN_SKIN.get())){
            release(mc,"默认着色器",0);mc.setScreen(null);
            if(!GunSkins.textureFor(stack,display).equals(display.getBaseModelTexture()))throw new AssertionError("Factory retained another shader");
            row.addProperty("factory_restored",true);row.addProperty("independent_copy_preserved",true);rows.add(row);
            Destiny2Mod.LOGGER.info("[SourceDye] {}",row);stage=0;
        }
    }
}
