package com.atlanticpho.destiny2mod.client;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.ability.FistsRules;
import net.minecraft.client.*;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.*;
import java.util.*;
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class SuperClient {
    private record State(int charge,int remaining,int selection,long received){}
    private static final Map<Integer,State> states=new HashMap<>();
    private static final com.atlanticpho.destiny2mod.client.animation.CastCameraState camera=new com.atlanticpho.destiny2mod.client.animation.CastCameraState();
    private static net.minecraft.client.multiplayer.ClientLevel world;
    private static boolean cameraActive;
    private static net.minecraft.client.player.AbstractClientPlayer roamingCameraOwner;
    private static long roamingCameraCast;
    private static final Set<Long> retiredHammerCameras=new LinkedHashSet<>();
    private static int inputCooldown;
    private static int heldAttack;
    private static long heldPress;
    private static boolean sprintHeld;
    /** 按住状态判定去抖：want==0 连续多少 tick 才认作真的松开。 */
    private static int releaseDelay;
    /** 按住心跳计时：每 5 tick 重发一次"仍按住"。 */
    private static int heartbeat;
    public static final KeyMapping SUPER=new KeyMapping("key.destiny2mod.super",org.lwjgl.glfw.GLFW.GLFW_KEY_F,"key.categories.destiny2mod");
    public static void receive(SuperStatePacket p){
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        if(world!=mc.level){reset();world=mc.level;}
        states.put(p.entityId(),new State(p.charge(),p.remaining(),p.selection(),mc.level.getGameTime()));
        if (p.selection() == 0 && mc.level.getEntity(p.entityId()) instanceof net.minecraft.client.player.AbstractClientPlayer owner) {
            com.atlanticpho.destiny2mod.client.render.NativeFistsHostFacts.observeEnergy(owner, p.remaining());
        }
        if(mc.player!=null&&p.entityId()==mc.player.getId()){
            if(p.remaining()>0&&GuardianSkillClient.element()==com.atlanticpho.destiny2mod.ability.GuardianElement.ARC&&!cameraActive&&!NativeRoamingSuperClient.usesGoldenGunView(mc.player)
                    &&!com.atlanticpho.destiny2mod.client.render.NativeBurningMaulHeldSource.cameraOwned(mc.player)){
                mc.options.setCameraType(camera.begin(mc.options.getCameraType()));cameraActive=true;
            }
            if(p.remaining()==0){inputCooldown=0;if(roamingCameraCast==0)restore();}
        }
    }
    public static boolean active(LivingEntity e){if(e==null)return false;var nativeState=NativeRoamingSuperClient.state(e);return nativeState!=null?nativeState.consumesWeapons():remaining(e)>0;}
    /** MC view policy for the accepted Staff guard. Its owned3197/356E
     * factory has a null FP actor; reuse the paid camera lease and TP source
     * pose instead of displaying a fabricated FP arm animation. */
    static void staffGuardCamera(){
        var mc=Minecraft.getInstance();
        if(!mc.options.getCameraType().isFirstPerson())return;
        if(!cameraActive){camera.begin(mc.options.getCameraType());cameraActive=true;}
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
    }
    public static int remaining(LivingEntity e){var s=states.get(e.getId());return s==null?0:remainingTicks(s.remaining,s.received,e.level().getGameTime());}
    static int remainingTicks(int remaining,long received,long now){
        // A server clock correction must not turn an authoritative zero into
        // an active super, or extend a positive countdown past its last packet.
        if(remaining<=0)return 0;
        if(now<=received)return remaining;
        long elapsed=now-received;
        return elapsed<0||elapsed>=remaining?0:remaining-(int)elapsed;
    }
    public static int selection(LivingEntity e){var s=states.get(e.getId());return s==null?0:s.selection;}
    public static int selection(){var p=Minecraft.getInstance().player;var s=p==null?null:states.get(p.getId());return s==null?0:s.selection;}
    public static int charge(){return charge(Minecraft.getInstance().player);}
    public static int charge(LivingEntity owner){
        var state=owner==null||owner.level()!=world?null:states.get(owner.getId());
        return state==null?0:state.charge;
    }
    public static com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.Entry importedSelection(){
        var p=Minecraft.getInstance().player;if(p==null)return null;
        return com.atlanticpho.destiny2mod.ability.NativeSuperAnimations.selected(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()),GuardianSkillClient.element(),GuardianSkillClient.loadout==null?0:GuardianSkillClient.loadout.superType());
    }
    /** The body action may finish while its paid roaming super still owns
     * the viewpoint. Transfer the saved origin once for the whole cast. */
    private static void beginRoamingCamera(net.minecraft.client.player.AbstractClientPlayer owner,long cast){
        var mc=Minecraft.getInstance();if(owner!=mc.player||mc.level==null||owner.level()!=mc.level||cast<=0)return;
        if(world!=mc.level){reset();world=mc.level;}
        if(roamingCameraOwned(owner)&&roamingCameraCast==cast)return;
        if(roamingCameraCast!=0&&(!roamingCameraOwned(owner)||roamingCameraCast!=cast))restore();
        var origin=GuardianActionClient.takeCastCameraOrigin(owner);
        // A generic budget may arrive while a preceding temporary action owns TP.
        // Its actual saved origin takes precedence when upgrading to this cast.
        if(roamingCameraCast==0&&origin!=null)camera.end();
        mc.options.setCameraType(camera.begin(origin==null?mc.options.getCameraType():origin));
        cameraActive=true;roamingCameraOwner=owner;roamingCameraCast=cast;
    }
    static boolean roamingCameraOwned(net.minecraft.client.player.AbstractClientPlayer owner){
        return roamingCameraCast>0&&cameraActive&&roamingCameraOwner==owner&&owner.level()==world;
    }
    static void beginHammerCamera(net.minecraft.client.player.AbstractClientPlayer owner,long cast){
        if(!retiredHammerCameras.contains(cast))beginRoamingCamera(owner,cast);
    }
    private static boolean ownsRoamingView(GuardianRoamingSuperStatePacket state){
        return state.inventoryHash()==DaybreakFxPacket.INVENTORY
                ||state.inventoryHash()==2021620139L||state.inventoryHash()==3683904166L;
    }
    static void roamingViewState(GuardianRoamingSuperStatePacket previous,GuardianRoamingSuperStatePacket next){
        var player=Minecraft.getInstance().player;
        if(player==null||player.getId()!=next.entityId())return;
        if(ownsRoamingView(next)&&next.castId()>0&&next.remaining()>0){
            beginRoamingCamera(player,next.castId());
        }else if(previous!=null&&ownsRoamingView(previous)
                &&previous.castId()==roamingCameraCast&&roamingCameraOwned(player)){
            restore();
        }
    }
    public static void hammerLifecycle(HammerOfSolLifecyclePacket p){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||p.ownerId()!=mc.player.getId()||p.castIdentity()<=0)return;
        if(world!=mc.level){reset();world=mc.level;}
        if(p.phase()!=HammerOfSolLifecyclePacket.END&&p.phase()!=HammerOfSolLifecyclePacket.STOP)return;
        retiredHammerCameras.add(p.castIdentity());while(retiredHammerCameras.size()>64)retiredHammerCameras.remove(retiredHammerCameras.iterator().next());
        if(roamingCameraOwned(mc.player)&&p.castIdentity()==roamingCameraCast)restore();
    }
    private static void restore(){var previous=camera.end();cameraActive=false;roamingCameraOwner=null;roamingCameraCast=0;if(previous!=null)Minecraft.getInstance().options.setCameraType(previous);}
    private static void reset(){restore();retiredHammerCameras.clear();states.clear();inputCooldown=0;sprintHeld=false;heldAttack=0;releaseDelay=0;heartbeat=0;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();if(world!=mc.level){reset();world=mc.level;}
        if(roamingCameraCast>0&&(roamingCameraOwner!=mc.player||roamingCameraOwner.isRemoved()||!roamingCameraOwner.isAlive()||roamingCameraOwner.level()!=mc.level))restore();
        if(mc.player==null||mc.isPaused())return;
        while(SUPER.consumeClick())if(!com.atlanticpho.destiny2mod.client.render.VoidAspectView.ownsEquipment(mc.player)&&mc.screen==null&&!(mc.player.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.SparrowEntity)&&(!AbilityClient.arcBusy()||NativeRoamingSuperClient.active(mc.player))
            &&(NativeRoamingSuperClient.active(mc.player)||NativeStormsEdgeClient.ready()|| (importedSelection()!=null?charge()>=FistsRules.CHARGE
                :GuardianSkillClient.element()==com.atlanticpho.destiny2mod.ability.GuardianElement.ARC&&charge()>=FistsRules.CHARGE)))NetworkHandler.sendToServer(new AbilityRequestPacket(3));
        boolean sprint=mc.screen==null&&mc.options.keySprint.isDown();
        boolean blinkPressed=sprint&&!sprintHeld;
        sprintHeld=sprint;
        if(NativeRoamingSuperClient.input(mc)){heldAttack=0;return;}
        // 超能结束/死亡：只清本地按住状态，**不再补发 release**——补发会让服务端清掉攻击状态，
        // 之后本地"还按着"的重新按下会被当成新攻击而重播 storm_attack；服务端在超能结束时已自行清零。
        if(GuardianSkillClient.element()!=com.atlanticpho.destiny2mod.ability.GuardianElement.ARC||!active(mc.player)||!mc.player.isAlive()){heldAttack=0;inputCooldown=0;if(cameraActive&&roamingCameraCast==0)restore();return;}
        if(inputCooldown>0)inputCooldown--;
        if(mc.player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.WARLOCK){
            // 术士超能（雷霆万钧／Stormtrance）：只发按下/松开两个边沿。按住不再重发，服务端自己循环 storm_attack_hold，
            // 松开后才播 storm_attack_end。其他职业的超能仍按原节奏周期重发。
            // Both bindings control one channel. Switching hands without a
            // gap must not restart the attack or pay a second opening cost.
            int want=mc.screen==null&&(mc.options.keyAttack.isDown()||mc.options.keyUse.isDown())?5:0;
            if(GuardianActionClient.actionKind(mc.player)==31)return;
            if(blinkPressed)NetworkHandler.sendToServer(new AbilityRequestPacket(com.atlanticpho.destiny2mod.ability.ArcClassAbilities.STORM_BLINK));
            // 松开要连续 want==0 三 tick 才发：按键状态在网络/输入层偶尔抖一 tick 时，
            // 补发 release 会让服务端清掉攻击状态，紧接着的"重新按下"就会重播 storm_attack。
            if(want==0&&heldAttack!=0&&++releaseDelay<3)return;
            if(want!=heldAttack){
                if(heldAttack!=0){NetworkHandler.sendToServer(new AttackReleasePacket(heldAttack,heldPress));com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[Super] release {}",heldAttack);}
                if(want!=0){heldPress=AbilityRequestPacket.sendPress(want);com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[Super] hold {}",want);}
                heldAttack=want;heartbeat=0;
            } else if(want!=0&&++heartbeat>=5){
                // 按住心跳：用专门的 AttackHoldPacket —— 服务端只会续期，绝不会因此重开一次攻击。
                NetworkHandler.sendToServer(new AttackHoldPacket(want,heldPress));heartbeat=0;
            }
            releaseDelay=0;
        } else if(selection()==2){
            if(GuardianActionClient.actionKind(mc.player)==GuardianActionPacket.ARC_STAFF_GUARD)staffGuardCamera();
            boolean use=mc.screen==null&&mc.options.keyUse.isDown(),attack=mc.screen==null&&mc.options.keyAttack.isDown();
            // The attack replaces guard on the server. Publish that request
            // before its release so one input change does not insert idle
            // between guard and attack and discard the retiring guard pose.
            if(attack&&inputCooldown==0){NetworkHandler.sendToServer(new AbilityRequestPacket(use?4:5));inputCooldown=3;}
            int want=use&&!attack?6:0;
            if(want!=heldAttack){
                if(heldAttack==6)NetworkHandler.sendToServer(new AttackReleasePacket(6,heldPress));
                heldAttack=want;heartbeat=0;
                if(want==6)heldPress=AbilityRequestPacket.sendPress(6);
            }else if(want==6&&++heartbeat>=5){
                // A rejected guard press during an attack gets retried once recovery finishes.
                if(GuardianActionClient.actionKind(mc.player)!=GuardianActionPacket.ARC_STAFF_GUARD)heldPress=AbilityRequestPacket.sendPress(6);
                else NetworkHandler.sendToServer(new AttackHoldPacket(6,heldPress));heartbeat=0;
            }
        } else if(mc.screen==null&&selection()!=1&&inputCooldown==0){
            if(mc.options.keyUse.isDown()){NetworkHandler.sendToServer(new AbilityRequestPacket(6));inputCooldown=5;}
            else if(mc.options.keyAttack.isDown()){NetworkHandler.sendToServer(new AbilityRequestPacket(5));inputCooldown=FistsRules.RETRIGGER;}
        }
    }
    @SubscribeEvent public static void interaction(InputEvent.InteractionKeyMappingTriggered e){
        var mc=Minecraft.getInstance();var p=mc.player;
        if(p!=null&&(com.atlanticpho.destiny2mod.client.render.NativeFistsControlTagStorage.actualFistsInputContext(p)||active(p)||com.atlanticpho.destiny2mod.client.render.NativeFistsWholeEquipmentHost.suppressesEquipment(p))){
            if(e.isUseItem())NativeRoamingSuperClient.useClick(mc);
            e.setCanceled(true);e.setSwingHand(false);
        }
    }
    @SubscribeEvent public static void key(InputEvent.Key e){
        var mc=Minecraft.getInstance();
        // F is the Destiny super key and Minecraft's default offhand-swap key.
        if(mc.player!=null&&mc.screen==null&&SUPER.matches(e.getKey(),e.getScanCode())&&mc.options.keySwapOffhand.matches(e.getKey(),e.getScanCode())){
            while(mc.options.keySwapOffhand.consumeClick()){}mc.options.keySwapOffhand.setDown(false);
        }
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){reset();world=null;}
    private SuperClient(){}
}
