package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.VoidAspectRuntime;
import com.atlanticpho.destiny2mod.network.*;
import static com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.Minecraft;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Quaternionf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Matrix4f;

/** Local display adapters for aspect events. No file access or texture creation.
 * Native actor sequences are submitted once per accepted cast edge.
 * Do not draw procedural substitutes for unbound aspect effects. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class VoidAspectView {
    private static final class Track {
        VoidAspectEvent state;
        boolean pending;
        NativeArcGrenadePhases.EquippedCamera camera;
        float progress252D7A83;
        Map<Integer,NativeTwilightHeldSource.Layer> layers;
        Vec3 anchor;
        Quaternionf basis;
        long sampledFrame=Long.MIN_VALUE;
        final Quaternionf landing;
        Track(VoidAspectEvent state,boolean pending){
            this.state=state;this.pending=pending;
            landing=state.kind()==AXE?new Quaternionf().rotationY((float)Math.atan2(state.axis().x,state.axis().z)):null;
        }
    }
    private static final Map<Long,Track> tracks=new LinkedHashMap<>();
    private static ClientLevel level;
    private static boolean useDown;
    private static void world(ClientLevel next){
        if(level==next)return;
        tracks.clear();level=next;useDown=false;
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload e){
        if(e.getLevel()==level)world(null);
    }
    public static void receive(VoidAspectEvent e){
        world(Minecraft.getInstance().level);
        if(level==null)return;
        var old=tracks.get(e.id());
        boolean stop=e.kind()==STOP||level.getGameTime()>=e.end();
        if(old!=null&&old.state.kind()!=e.kind()&&companion(e.id())!=null&&
                level.getEntity(old.state.owner()) instanceof AbstractClientPlayer owner&&owner.getUUID().equals(old.state.uuid()))
            NativeArcGrenadePhases.soulTransition(owner,old.state,stop?null:e);
        if(stop){tracks.remove(e.id());return;}
        if(old!=null&&(e.kind()==AXE||e.kind()==CARRY||old.state.start()==e.start())&&old.state.kind()==e.kind()&&old.state.uuid().equals(e.uuid())){
            // Keep pending start, anchors and camera on same-instance tracking refreshes.
            old.state=e;
            return;
        }
        // RELEASE deliberately reuses the carried id for the bank's Stop action.
        boolean transition=old!=null&&old.state.kind()==CARRY&&e.kind()==RELEASE&&old.state.uuid().equals(e.uuid());
        var track=new Track(e,transition||old==null&&(e.kind()==AXE||e.kind()==CARRY||e.kind()==RELEASE||e.kind()==CLASH||e.kind()==AIR_SLASH||e.kind()==SOUL||e.kind()==SIPHON
                ||e.kind()==GUARD||e.kind()==BLOCK||e.kind()==WAVE||e.kind()==TETHER));
        if(transition){
            track.camera=old.camera;

        }
        if(e.kind()==THROW||e.kind()==AIR_THROW){
            // Only a matching release in this server tick may hand its lens to the throw.
            for(var previous:tracks.values())if(previous.state.kind()==RELEASE&&previous.state.uuid().equals(e.uuid())
                    &&previous.state.start()==e.start())track.camera=previous.camera;
        }
        tracks.put(e.id(),track);
        // A paid transition supersedes the old track immediately on receipt.
        // The integrated server can be ahead of this client's tick. Hand the
        // still-live player audio object over before relicActive retires it.
        start(track,transition?Math.max(level.getGameTime(),e.start()):level.getGameTime());
    }
    private static void start(Track track,long now){
        if(!track.pending)return;
        var e=track.state;
        // Wait for the actual rendered grip before binding the carried emitters.
        if(e.kind()==CARRY&&track.anchor==null)return;
        // Rift 80C323C7 group 49 starts Work16 after 0.05 source seconds.
        long first=e.start()+(e.kind()==SOUL?1:0);
        if(now<first||!(level.getEntity(e.owner()) instanceof AbstractClientPlayer p)||!p.getUUID().equals(e.uuid()))return;
        track.pending=false;
        NativeArcGrenadePhases.aspect(p,e,(now-first)/20f);
    }
    static Collection<NativeTwilightHeldSource.Layer> relicLayers(long id){
        var t=tracks.get(id);
        return t==null||t.layers==null?List.of():t.layers.values();
    }
    static void relicLayer(long id,int work,NativeTwilightHeldSource.Layer layer){
        var t=tracks.get(id);
        if(t==null)return;
        if(layer==null){if(t.layers!=null)t.layers.remove(work);return;}
        if(t.layers==null)t.layers=new LinkedHashMap<>();
        t.layers.put(work,layer);
    }
    static void hideRelicLayer(long id,int work,boolean hidden){
        var t=tracks.get(id);
        if(t!=null&&t.layers!=null&&t.layers.get(work)!=null)t.layers.get(work).hidden=hidden;
    }
    static long relicEnd(long id){
        var t=tracks.get(id);
        return t==null?0:t.state.end();
    }
    static boolean relicActive(long id){
        var t=tracks.get(id);
        return t!=null&&t.state.end()>level.getGameTime()&&(t.state.kind()==AXE||t.state.kind()==CARRY);
    }
    // Preserve the rendered actor's world-space frame for its source emitters.
    // Source -> held = Rx(90) Rz(-90), MC -> source = Rx(90).
    private static void remember(Track t,Matrix4f model,Vec3 origin){
        t.anchor=origin.add(model.m30(),model.m31(),model.m32());
        var r=model.getUnnormalizedRotation(new Quaternionf());
        t.basis=new Quaternionf().rotationX((float)Math.PI/2).mul(r)
                .rotateX((float)Math.PI/2).rotateZ(-(float)Math.PI/2).normalize();
        t.sampledFrame=GuardianPoseSockets.frame();
    }
    static Vec3 relicOrigin(long id,AbstractClientPlayer owner){
        var t=tracks.get(id);
        if(t==null)return owner.position();
        if(t.state.kind()==AXE&&t.anchor==null)remember(t,planted(t,new Matrix4f()),t.state.point());
        return t.anchor==null?owner.getEyePosition():t.anchor;
    }
    static void placeRelic(long id,NativeArcGrenadeParticles particles,Vec3 at){
        var t=tracks.get(id);
        if(t==null||t.basis==null){particles.updatePose(at);return;}
        var q=t.basis;
        var pos=particles.space.positionFromMc(at);
        particles.heldPose(new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)pos.x,(float)pos.y,(float)pos.z,1));
    }
    private static Matrix4f planted(Track t,Matrix4f model){
        return model.rotate(t.landing).mul(NativeArcGrenadePhases.twilightModel().relic().planted());
    }
    static boolean guarding(long id){
        var t=tracks.get(id);
        return t!=null&&t.state.kind()==GUARD&&t.state.end()>level.getGameTime();
    }
    static int siphonTargets(long id){
        var cast=tracks.get(id);
        if(cast==null||cast.state.kind()!=SIPHON||cast.state.end()<=level.getGameTime())return -1;
        int count=0;
        for(var track:tracks.values()){
            var e=track.state;
            if(e.kind()==TETHER&&e.amount()==1&&e.uuid().equals(cast.state.uuid())&&e.start()>=cast.state.start()
                    &&e.end()>level.getGameTime())count++;
        }
        return count;
    }
    static VoidAspectEvent companion(long id){
        var t=tracks.get(id);
        if(t==null)return null;
        return switch(t.state.kind()){
            case SOUL,FLIGHT,DRAIN -> t.state;
            default -> null;
        };
    }
    public static VoidAspectEvent get(Player p,VoidAspectEvent.Kind kind){
        if(p==null||level!=p.level())return null;
        for(var track:tracks.values()){
            var e=track.state;
            if(e.kind()==kind&&e.owner()==p.getId()&&e.uuid().equals(p.getUUID())&&e.end()>level.getGameTime())return e;
        }
        return null;
    }
    // Stable over ammo updates, replaced on an actual pickup.
    static void equippedCamera(long id,NativeArcGrenadePhases.EquippedCamera camera){
        var track=tracks.get(id);
        if(track!=null)track.camera=camera;
    }
    static void equippedProgress(long id,float value){
        var track=tracks.get(id);
        if(track!=null)track.progress252D7A83=value;
    }
    static float relicHorizontal(Player p,float partial){
        var state=get(p,CARRY);
        if(state!=null){
            var profile=tracks.get(state.id()).camera;
            return profile==null?0:profile.lens().start();
        }
        var action=relicAction(p);
        if(action==null||(action.kind()!=THROW&&action.kind()!=AIR_THROW))return 0;
        var profile=tracks.get(action.id()).camera;
        if(profile==null)return 0;
        var lens=profile.lens();
        float age=(level.getGameTime()-action.start()+partial)/20f;
        if(age<lens.seconds())return lens.horizontal(age);
        // MC releases the actual item immediately. Return over the Work21 exit transition.
        float weight=profile.transition()>0?Math.clamp(1-(age-lens.seconds())/profile.transition(),0f,1f):0;
        return weight>0?90f+(lens.end()-90f)*weight:0;
    }
    static NativeArcGrenadePhases.EquippedCamera equippedCamera(Player p){
        var event=get(p,CARRY);
        return event==null?null:tracks.get(event.id()).camera;
    }
    static Object carriedInstance(Player p){
        var state=get(p,CARRY);
        return state==null?null:tracks.get(state.id());
    }
    // 80C0D77F sword_equipped_PC. Between pickup and the first rendered grip
    // the server has already transferred control; Work65 then owns the same context.
    public static boolean ownsEquipment(Player p){
        return NativeFistsControlTagStorage.swordContext(p)||carrying(p);
    }
    public static boolean carrying(Player p){return !tracks.isEmpty()&&get(p,CARRY)!=null;}
    public static List<Vec3> groundAxes(Player p){
        var points=new ArrayList<Vec3>();
        if(level!=null&&level==p.level())for(var track:tracks.values()){
            var e=track.state;
            if(e.kind()==AXE&&e.uuid().equals(p.getUUID())&&e.end()>level.getGameTime())points.add(e.point());
        }
        return List.copyOf(points);
    }
    private static boolean near(Player p){
        for(var t:tracks.values())if(t.state.kind()==AXE&&t.state.end()>level.getGameTime()&&
                p.getEyePosition().distanceToSqr(t.state.point().add(0,.65,0))<=9)return true;
        return false;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();world(mc.level);
        if(level==null)return;
        long now=level.getGameTime();
        for(var it=tracks.values().iterator();it.hasNext();){
            var e=it.next().state;
            if(e.end()<=now){
                // Client time can reach the declared end before the server STOP arrives.
                // Retire once, while the old position and kind are still available.
                if(companion(e.id())!=null&&level.getEntity(e.owner()) instanceof AbstractClientPlayer owner
                        &&owner.getUUID().equals(e.uuid()))NativeArcGrenadePhases.soulTransition(owner,e,null);
                it.remove();
            }else if(e.kind()!=AXE&&level.getEntity(e.owner())==null&&e.start()<now)it.remove();
        }
        for(var t:tracks.values())start(t,now);
        if(!mc.options.keyUse.isDown())useDown=false;
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void interaction(InputEvent.InteractionKeyMappingTriggered e){
        var mc=Minecraft.getInstance();var p=mc.player;
        if(p==null||p.level()!=level||mc.screen!=null||(!e.isAttack()&&!e.isUseItem()))return;
        boolean holding=get(p,CARRY)!=null;
        if(!holding&&!(e.isUseItem()&&near(p)))return;
        e.setCanceled(true);e.setSwingHand(false);
        if(e.isUseItem()&&useDown)return;
        if(e.isUseItem())useDown=true;
        NetworkHandler.sendToServer(new AbilityRequestPacket(!holding?VoidAspectRuntime.PICK_UP:
                NativeArcGrenadePhases.relicCommand(e.isAttack())));
    }
    @SubscribeEvent public static void hand(RenderHandEvent e){
        var p=Minecraft.getInstance().player;
        if(get(p,CARRY)==null)return;
        e.setCanceled(true);
        if(e.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND||p==null)return;
        var mc=Minecraft.getInstance();
        if(!(mc.getEntityRenderDispatcher().getRenderer(p) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer renderer))return;
        var poses=e.getPoseStack();
        poses.pushPose();
        try{
            poses.translate(.41,-.31,-.4);
            poses.mulPose(com.mojang.math.Axis.YP.rotationDegrees(6));
            poses.mulPose(com.mojang.math.Axis.XP.rotationDegrees(79));
            poses.scale(1,-1,-1);
            poses.translate(.3125,-.125,0);
            renderer.renderRightHand(poses,e.getMultiBufferSource(),e.getPackedLight(),p);
        }finally{poses.popPose();}
    }
    public static VoidAspectEvent relicAction(Player p){
        if(p==null||level!=p.level())return null;
        VoidAspectEvent latest=null;
        for(var track:tracks.values()){
            var e=track.state;
            if(e.owner()!=p.getId()||!e.uuid().equals(p.getUUID())||e.end()<=level.getGameTime())continue;
            switch(e.kind()){
                case SLASH,AIR_SLASH,THROW,AIR_THROW,CLASH -> {
                    if(latest==null||e.start()>latest.start()||e.start()==latest.start()&&e.kind()==CLASH)latest=e;
                }
                case CARRY -> {if(latest!=null&&e.start()>latest.start())latest=null;}
                default -> {}
            }
        }
        return latest;
    }
    private static Quaternionf rotation(com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample sample,String track){
        float[] v=sample.clip().sample(track,sample.time());
        float rad=(float)(Math.PI/180);
        return new Quaternionf().rotationZYX(v[2]*rad,v[1]*rad,v[0]*rad);
    }
    private static boolean mountRelic(Matrix4f model,AbstractClientPlayer p,Vec3 eye,float partial){
        var sample=com.atlanticpho.destiny2mod.client.animation.NativeVoidRoamingMotion.relicSample(p,relicAction(p),partial);
        if(sample==null)return false;
        var mc=Minecraft.getInstance();
        boolean firstPerson=mc.getCameraEntity()==p&&mc.options.getCameraType().isFirstPerson();
        if(firstPerson){
            // Camera-relative MC hand. Rebuild the same primary_weapon frame from
            // the authored arm, elbow and forearm-local socket when no TP arm draws.
            model.rotateY(-(float)Math.toRadians(p.getViewYRot(partial)))
                 .rotateX((float)Math.toRadians(p.getViewXRot(partial)))
                 .translate(-.36f,-.41f,.90f)
                 // Tip the upright source hold forward into the hand camera's frustum.
                 .rotateX((float)Math.toRadians(205))
                 .rotate(rotation(sample,"rightArm.rotation"))
                 .rotate(rotation(sample,"rightArm.joint_rotation"));
        }else{
            var palm=GuardianPoseSockets.current(p,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.RIGHT_PALM).orElse(null);
            var rotation=NativeSolarMcSockets.rightPalmOrientation(p);
            if(palm==null||rotation==null)return false;
            var at=palm.worldPosition().subtract(eye);
            model.translation((float)at.x,(float)at.y,(float)at.z).rotate(rotation);
        }
        // The 80C35A08 shaft passes through (0,0,0). Anchor that point at the
        // visible MC palm. weapon.position is relative to the source wrist.
        model.rotate(rotation(sample,"weapon.rotation"));
        // MC camera adapter only: roll about the shaft (source +Z maps to -Y)
        // so the lit edge faces out instead of disappearing end-on at this FOV.
        if(firstPerson)model.rotateY((float)Math.toRadians(60));
        return true;
    }
    private static float age(VoidAspectEvent e,float partial){return Math.max(0,level.getGameTime()-e.start()+partial);}
    static boolean relicFrame(){
        if(level!=Minecraft.getInstance().level)return false;
        for(var t:tracks.values())if(t.state.kind()==AXE||t.state.kind()==CARRY)return true;
        return false;
    }
    static void appendRelics(List<NativeSkillHeldSourceCapture.Held> dst){
        if(!relicFrame())return;
        var mc=Minecraft.getInstance();var camera=mc.gameRenderer.getMainCamera();Vec3 eye=camera.getPosition();
        float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        for(var t:tracks.values()){
            var e=t.state;
            if(e.kind()!=AXE&&e.kind()!=CARRY||e.end()<=level.getGameTime())continue;
            // A grounded pickup is a world prop and can outlive tracking of the caster.
            Matrix4f model=new Matrix4f();
            if(e.kind()==AXE){
                var pos=e.point().subtract(eye);
                if(pos.lengthSqr()>96*96)continue;
                planted(t,model.translation((float)pos.x,(float)pos.y,(float)pos.z));
            }else{
                if(!(level.getEntity(e.owner()) instanceof AbstractClientPlayer p)||!p.getUUID().equals(e.uuid()))continue;
                if(!mountRelic(model,p,eye,partial))continue;
                if(t.sampledFrame!=GuardianPoseSockets.frame())remember(t,model,eye);
            }
            dst.add(new NativeSkillHeldSourceCapture.Held(e.owner(),VoidAspectRuntime.TWILIGHT,e.id(),0,age(e,partial),
                    e.kind()==AXE?"twilight_pickup":"twilight_relic",NativeSkillMeshAssets.View.TP,model,eye,RenderSystem.getProjectionMatrix(),
                    RenderSystem.getModelViewMatrix(),GuardianPoseSockets.frame(),level));
        }
    }
    private static final Vec3 UP=new Vec3(0,1,0),EAST=new Vec3(1,0,0);
    private static final int IRIS=0x7351ff,CORE=0x240d58,PALE=0xe7caff;
    private static final int SEGMENTS=48;
    private static final double[] sin=new double[SEGMENTS+1],cos=new double[SEGMENTS+1];
    static{for(int i=0;i<=SEGMENTS;i++){double a=i*Math.PI*2/SEGMENTS;cos[i]=Math.cos(a);sin[i]=Math.sin(a);}}
    private record Canvas(BufferBuilder b,Matrix4f matrix,Vec3 eye,Vec3 facing){
        void v(Vec3 p,int rgb,double alpha){
            b.addVertex(matrix,(float)(p.x-eye.x),(float)(p.y-eye.y),(float)(p.z-eye.z))
                    .setColor(rgb>>16&255,rgb>>8&255,rgb&255,(int)Math.clamp(alpha*255,0,255));
        }
        void ring(Vec3 center,Vec3 normal,double r,double thick,int color,double alpha,double spin,double fraction){
            Vec3 x=normal.cross(Math.abs(normal.y)>.95?EAST:UP).normalize(),y=normal.cross(x);
            Vec3 u=x.scale(Math.cos(spin)).add(y.scale(Math.sin(spin)));
            Vec3 w=y.scale(Math.cos(spin)).subtract(x.scale(Math.sin(spin)));
            Vec3 a=center.add(u.scale(r)),b0=center.add(u.scale(r-thick));
            for(int i=1;i<=SEGMENTS*fraction;i++){
                Vec3 dir=u.scale(cos[i]).add(w.scale(sin[i]));
                Vec3 next=center.add(dir.scale(r)),inner=center.add(dir.scale(r-thick));
                v(a,color,alpha);v(next,color,alpha);v(inner,color,alpha*.28);v(b0,color,alpha*.28);
                a=next;b0=inner;
            }
        }
        void line(Vec3 a,Vec3 z,double width,int color,double alpha){
            var offset=z.subtract(a).cross(facing).normalize().scale(width);
            v(a.subtract(offset),color,alpha);v(a.add(offset),color,alpha);
            v(z.add(offset),color,alpha);v(z.subtract(offset),color,alpha);
        }
        void halo(Vec3 c,Vec3 dir,double r,double time,double alpha){
            ring(c,dir,r,r*.22,IRIS,alpha*.83,0,1);
            ring(c,dir,r*.98,r*.045,PALE,alpha,time*.14,.69);
            ring(c,dir,r*1.08,r*.064,0xbd83ff,alpha*.79,-time*.09,.44);
        }
        void draw(Track tr,float partial){
            var e=tr.state;var actor=level.getEntity(e.owner());
            double t=age(e,partial),q=t/Math.max(1,e.end()-e.start());
            if(q>=1)return;
            if(!(actor instanceof Player p)||!p.getUUID().equals(e.uuid()))return;
            var pt=e.point();var face=facing;
            switch(e.kind()){
                case BLINK,FINISH,SMOKE -> {
                    boolean smoke=e.kind()==SMOKE;
                    double r=smoke?1.9*Math.min(1,t/7):e.kind()==BLINK?.7:5*q;
                    var origin=e.kind()==BLINK?pt.add(0,.97,0):pt;
                    halo(origin,e.kind()==FINISH?UP:face,r,t,1-q);
                    for(int i=0;i<10;i++){
                        double theta=i*2.4+t*.06;
                        var pos=origin.add(Math.cos(theta)*r*.62,Math.sin(theta*.63)*.45,Math.sin(theta)*r*.62);
                        if(smoke)ring(pos,face,r*.56,r*.56,CORE,.37*(1-q),0,1);
                        else line(origin,pos,.036,IRIS,.83*(1-q));
                    }
                }
                default -> {}
            }
        }
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES||tracks.isEmpty()||level!=Minecraft.getInstance().level)return;
        var camera=e.getCamera();var eye=camera.getPosition();float partial=e.getPartialTick().getGameTimeDeltaPartialTick(false);
        var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        var canvas=new Canvas(b,e.getPoseStack().last().pose(),eye,new Vec3(camera.getLookVector()));
        for(var tr:tracks.values())canvas.draw(tr,partial);
        var mesh=b.build();if(mesh==null)return;
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.depthMask(false);
        try{RenderSystem.setShader(GameRenderer::getPositionColorShader);BufferUploader.drawWithShader(mesh);}
        finally{RenderSystem.enableCull();RenderSystem.depthMask(true);RenderSystem.disableBlend();}
    }
    private VoidAspectView(){}
}
