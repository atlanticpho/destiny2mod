package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.render.DivinityCageRenderer;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.SourceDivinityCombat;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.entity.DivinityCageEntity;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Real held trigger, server accepted damage, synced entity, renderer and a
 * different weapon's actual weakpoint impact. No fabricated hit/cage dispatch. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SourceDivinityClientSmoke {
    private static final String DIVINITY="weapon_4103414242",OTHER="weapon_4230965989";
    private static int phase,elapsed,startup;
    private static boolean prepared,moved;
    private static UUID owner;
    private static volatile boolean ready;
    private static volatile String failure;
    private static volatile int targetId=-1,cageId=-1,acceptedBeamHits,otherPrecisionHits;
    private static volatile float otherDamage;
    private static volatile long serverUntil,expiryTick;
    private static volatile boolean serverCageActive;
    private static net.minecraft.world.entity.monster.Zombie target;
    private static long rendererStart;
    private static Vec3 originalCenter;
    private static final Map<String,Object> receipt=new LinkedHashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
        &&"divinity_cage".equals(System.getProperty("destiny2mod.sourceSmokeScope"));}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Divinity client: "+why);}
    private static void observeShaderpack(){
        boolean actual=false;String name="none";
        try{var iris=Class.forName("net.irisshaders.iris.Iris");actual=(boolean)iris.getMethod("isPackInUseQuick").invoke(null);name=String.valueOf(iris.getMethod("getCurrentPackName").invoke(null));}
        catch(ClassNotFoundException absent){ }
        catch(ReflectiveOperationException error){throw new IllegalStateException("Read actual Iris state",error);}
        boolean expected=Boolean.getBoolean("destiny2mod.sourceSwordRenderIris");
        check(actual==expected,"actual shaderpack state matches requested run");
        if(expected)check(name.toLowerCase(java.util.Locale.ROOT).contains("photon"),"actual Photon pack is active");
        receipt.put("actual_shaderpack_enabled",actual);receipt.put("actual_shaderpack_name",name);
    }
    private static void server(Minecraft mc,java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> task){
        var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);check(p!=null,"server player exists");task.accept(p);}
            catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[DivinityClientSmoke] SERVER_FAIL",error);}
        });
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Post event){
        if(!enabled()||target==null||event.getEntity()!=target||event.getNewDamage()<=0
                ||!(event.getSource() instanceof ShotContext.GunDamageSource shot))return;
        var gun=IGun.getIGunOrNull(shot.shot().weaponSnapshot());if(gun==null)return;
        String slug=gun.getGunId(shot.shot().weaponSnapshot()).getPath();
        if(DIVINITY.equals(slug))acceptedBeamHits++;
        if(OTHER.equals(slug))Destiny2Mod.LOGGER.info("[DivinityClientSmoke] OTHER_IMPACT source={} precision={} now={} until={}",event.getSource().getClass().getSimpleName(),shot.precision(),target.level().getGameTime(),serverUntil);
        if(OTHER.equals(slug)&&event.getSource() instanceof SourceDivinityCombat.CageDamageSource&&shot.precision()){
            check(shot.shot().shooterId().equals(owner),"real other-gun shot preserves shooter identity");
            otherPrecisionHits++;otherDamage+=event.getNewDamage();
        }
    }
    @SubscribeEvent public static void observe(PlayerTickEvent.Post event){
        if(!enabled()||owner==null||!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)||!owner.equals(p.getUUID())||target==null)return;
        var cage=SourceDivinityCombat.cage(target);serverCageActive=cage!=null;
        if(cage!=null){cageId=cage.getId();serverUntil=cage.until();check(cage.target()==target,"server cage owns actual host");}
        else if(cageId>=0&&expiryTick==0)expiryTick=p.level().getGameTime();
    }
    private static void next(int value){phase=value;elapsed=0;}
    private static ItemStack gun(String slug){
        var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+slug+"_gun"));check(item instanceof GunItem,"registered original weapon "+slug);
        var stack=new ItemStack(item);((GunItem)item).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
        stack.set(ModDataComponents.GUN_AMMO.get(),Math.max(20,GunDataAccess.magazineSize(stack)));
        stack.set(ModDataComponents.GUN_RESERVE.get(),300);return stack;
    }
    private static void aim(Minecraft mc,Vec3 point){
        var d=point.subtract(mc.player.getEyePosition());
        float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z)),pitch=(float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance()));
        mc.player.setYRot(yaw);mc.player.yRotO=yaw;mc.player.setXRot(pitch);mc.player.xRotO=pitch;
    }
    private static DivinityCageEntity clientCage(Minecraft mc){
        return mc.level.getEntity(cageId) instanceof DivinityCageEntity cage?cage:null;
    }
    private static void capture(Minecraft mc,String name){
        net.minecraft.client.Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),message->{});
        receipt.put(name,"screenshots/"+name);
    }
    public static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
        if(!prepared){
            observeShaderpack();
            prepared=true;owner=mc.player.getUUID();mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
            mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.fov().set(70);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
            mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            rendererStart=DivinityCageRenderer.renderedCages;mc.player.getInventory().selected=0;
            server(mc,p->{
                var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                for(var old:level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,new net.minecraft.world.phys.AABB(-8,75,-12,8,90,8),e->e.getTags().contains("D2DivinityClientSmoke")))old.discard();
                for(int x=-6;x<=6;x++)for(int z=-10;z<=6;z++){
                    level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                    for(int y=80;y<=86;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
                }
                p.setGameMode(GameType.SURVIVAL);p.setHealth(p.getMaxHealth());p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                p.getInventory().clearContent();p.getInventory().selected=0;
                p.getInventory().setItem(0,gun(DIVINITY));p.getInventory().setItem(1,gun(OTHER));
                p.connection.teleport(0,80,4,180,0);p.connection.resetPosition();p.setDeltaMovement(Vec3.ZERO);
                target=new net.minecraft.world.entity.monster.Zombie(net.minecraft.world.entity.EntityType.ZOMBIE,level);
                target.setNoAi(true);target.setNoGravity(true);target.setSilent(true);target.addTag("D2RangeTarget");target.addTag("D2DivinityClientSmoke");
                target.getPersistentData().putBoolean("D2RangeTarget",true);
                target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024);
                target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
                target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
                target.setHealth(1024);target.setPos(0,80,-2);
                target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
                level.addFreshEntity(target);targetId=target.getId();p.inventoryMenu.broadcastChanges();ready=true;
            });next(1);return;
        }
        elapsed++;check(elapsed<200,"phase "+phase+" timed out; beam hits="+acceptedBeamHits+", cage="+cageId+", redirected="+otherPrecisionHits);
        var host=mc.level.getEntity(targetId);
        if(host!=null&&phase<4)aim(mc,host.getBoundingBox().getCenter());
        switch(phase){
            case 1->{if(ready&&host!=null&&elapsed>30&&mc.player.getMainHandItem().getItem()
                    ==BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+DIVINITY+"_gun"))){
                mc.options.keyAttack.setDown(true);next(2);
            }}
            case 2->{var cage=clientCage(mc);if(cage!=null&&cage.target()==host&&DivinityCageRenderer.renderedCages>rendererStart){
                check(acceptedBeamHits>=10,"sphere established by at least ten real accepted beam hits");
                check(cage.until()>mc.level.getGameTime()&&serverUntil>mc.level.getGameTime(),"server/client synced live expiry");
                check(cage.targetId()==targetId,"synced target id");originalCenter=cage.center();
                receipt.put("real_divinity_hits_at_visible_cage",acceptedBeamHits);receipt.put("client_cage_id",cageId);receipt.put("synced_target_id",cage.targetId());
                capture(mc,"divinity-cage-attached.png");
                server(mc,p->{target.setPos(target.position().add(.6,0,0));});moved=true;next(3);
            }}
            case 3->{var cage=clientCage(mc);if(cage!=null&&host!=null&&moved&&cage.center().distanceTo(originalCenter)>.4&&elapsed>8){
                check(cage.target()==host&&cage.position().add(0,cage.radius(),0).distanceTo(host.getBoundingBox().getCenter())<1e-4,"actual synced entity follows moving host");
                receipt.put("host_move_client_distance",cage.center().distanceTo(originalCenter));
                receipt.put("rendered_cage_frames",DivinityCageRenderer.renderedCages-rendererStart);capture(mc,"divinity-cage-moved.png");
                mc.options.keyAttack.setDown(false);mc.player.getInventory().selected=1;
                server(mc,p->{p.getInventory().selected=1;p.inventoryMenu.broadcastChanges();});next(4);
            }}
            case 4->{if(otherPrecisionHits>0){
                    // The accepted server impact may arrive in the same client
                    // batch as entity removal after a shader/screenshot stall.
                    // Keep the original deadline; assert the real damage event.
                    mc.options.keyAttack.setDown(false);check(otherDamage>0,"other weapon lowers real host health through precision sphere");
                    receipt.put("other_weapon",OTHER);receipt.put("actual_precision_cage_damage_events",otherPrecisionHits);receipt.put("real_host_damage_from_other_weapon",otherDamage);
                    receipt.put("original_sphere_deadline_after_last_divinity_hit",serverUntil);capture(mc,"divinity-cage-other-weapon.png");next(5);break;
                }
                var cage=clientCage(mc);if(cage!=null&&host!=null){
                // This point is outside the zombie body width but inside its
                // attached 0.7-block sphere. A real cage impact must route back.
                aim(mc,cage.center().add(.48,0,0));
                if(elapsed>=2&&mc.player.getMainHandItem().getItem()==BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+OTHER+"_gun")))mc.options.keyAttack.setDown(true);
            }else if(elapsed>40)throw new AssertionError("Cage expired before the different real gun could hit it");}
            case 5->{mc.options.keyAttack.setDown(false);if(!serverCageActive&&clientCage(mc)==null&&elapsed>30){
                check(expiryTick>=serverUntil&&expiryTick<=serverUntil+1,"server removes cage at live linger deadline");
                check(DivinityCageRenderer.renderedCages>rendererStart,"actual client renderer drew the sphere");
                observeShaderpack();
                receipt.put("server_expiry_tick",expiryTick);receipt.put("client_entity_removed",true);receipt.put("rendered_cage_frames",DivinityCageRenderer.renderedCages-rendererStart);
                receipt.put("status","PASS");receipt.put("scope","real client trigger, accepted beam hits, synced attachment/expiry, rendered MC sphere, other real gun CageDamageSource precision to host; not original sphere shader/mesh/emitter");
                try{Files.writeString(mc.gameDirectory.toPath().resolve("divinity-cage-client-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(receipt));}
                catch(Exception error){throw new IllegalStateException(error);}
                Destiny2Mod.LOGGER.info("[DivinityClientSmoke] PASS {}",receipt);mc.stop();next(99);
            }}
            case 99->{ }
            default->throw new AssertionError("Unknown Divinity phase "+phase);
        }
    }
    private SourceDivinityClientSmoke() { }
}
