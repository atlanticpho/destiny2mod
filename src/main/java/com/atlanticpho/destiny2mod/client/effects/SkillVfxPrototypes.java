package com.atlanticpho.destiny2mod.client.effects;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.View;
import com.atlanticpho.destiny2mod.client.render.IrisGunHandCompat;
import com.atlanticpho.destiny2mod.network.ChainLightningPathPacket;
import com.atlanticpho.destiny2mod.client.effects.EffectGeometry.Point;
import com.atlanticpho.destiny2mod.client.effects.EffectGeometry.Tint;
import com.mojang.blaze3d.vertex.*;
import com.mojang.brigadier.arguments.BoolArgumentType;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Opt-in lightning geometry/data probes. No FBO capture, gameplay simulation, or global shader override. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SkillVfxPrototypes {
    private static final int MAX_INSTANCES=8, MAX_QUADS=2048;
    private static final class Rendering {
    private static final MultiBufferSource.BufferSource BUFFERS=MultiBufferSource.immediate(new ByteBufferBuilder(262144));
    private static final RenderType HAND_MATERIAL=RenderType.create("destiny2mod_prototype_hand",DefaultVertexFormat.PARTICLE,VertexFormat.Mode.QUADS,65536,false,true,
        RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getParticleShader))
            .setTextureState(new RenderStateShard.TextureStateShard(ResourceLocation.fromNamespaceAndPath("destiny2mod","textures/effects/geometry_white.png"),false,false))
            .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY).setCullState(RenderStateShard.NO_CULL)
            .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setLightmapState(RenderStateShard.LIGHTMAP).setOutputState(RenderStateShard.MAIN_TARGET).createCompositeState(false));
    }
    private record Chain(AbstractClientPlayer actor,ChainLightningPathPacket packet) {}
    private static final Map<Integer,Chain> CHAINS=new LinkedHashMap<>();
    private static final Set<Integer> DRAWN_CHAINS=new HashSet<>();
    private static ClientLevel level;
    private static boolean enabled;
    private static long budgetFrame=-1,handFrame=-1;
    private static int instances,quads;

    public static boolean enabled(){return enabled&&com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed();}
    private static void clear(){CHAINS.clear();DRAWN_CHAINS.clear();budgetFrame=-1;handFrame=-1;instances=0;quads=0;}
    private static void sync(){var current=Minecraft.getInstance().level;if(level!=current){clear();level=current;}}
    private static void budget(){long frame=GuardianPoseSockets.frame();if(frame!=budgetFrame){budgetFrame=frame;instances=0;quads=0;DRAWN_CHAINS.clear();}}
    private static boolean claim(){budget();if(instances>=MAX_INSTANCES)return false;instances++;return true;}
    @SubscribeEvent public static void commands(RegisterClientCommandsEvent event){
        event.getDispatcher().register(Commands.literal("d2vfx")
            .then(Commands.literal("prototypes").then(Commands.argument("enabled",BoolArgumentType.bool()).executes(context->{
                enabled=BoolArgumentType.getBool(context,"enabled")&&com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed();clear();message(enabled
                    ?"[D2 特效] 已开启雷霆一击、连锁闪电验证；下一次释放生效。"
                    :"[D2 特效] 自制技能特效已移除；未确认原版发射器/材质调度的特效保持留空。");return 1;
            })))
            .then(Commands.literal("status").executes(context->{message("[D2 特效] 原型="+enabled+"；上一绘制帧实例="+instances+"/"+MAX_INSTANCES
                +"，顶点="+(quads*4)+"/"+(MAX_QUADS*4)+"；待消散命中链="+CHAINS.size()+"；新增 FBO 拷贝=0");return 1;})));
    }
    private static void message(String text){var p=Minecraft.getInstance().player;if(p!=null)p.displayClientMessage(Component.literal(text),false);}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){enabled=false;clear();level=null;}

    public static void receive(ChainLightningPathPacket packet){
        if(!enabled())return;
        sync();if(level==null)return;
        double age=(double)level.getGameTime()-packet.serverTime();
        if(age< -2||age>=packet.duration()||!(level.getEntity(packet.casterId()) instanceof AbstractClientPlayer actor))return;
        var old=CHAINS.get(packet.casterId());
        if(old!=null&&old.actor==actor&&old.packet.serverTime()>=packet.serverTime())return;
        if(old==null&&CHAINS.size()>=MAX_INSTANCES)CHAINS.remove(CHAINS.keySet().iterator().next());
        CHAINS.put(packet.casterId(),new Chain(actor,packet));
    }

    /** Decide before the caller changes its matrix, so an over-budget probe retains the old carrier. */
    public static boolean reserveThunder(float age,Vec3 worldView){
        if(!enabled()||!Float.isFinite(age)||age<0)return false;
        if(age>=14)return true; // The probe has finished; do not restart the old effect at its tail.
        budget();
        return worldView.lengthSqr()<=128*128&&quads+SkillPrototypeGeometry.THUNDER_MAX_QUADS<=MAX_QUADS&&claim();
    }
    /** Call after reserveThunder. Pose uses release direction/range; view stays in world blocks. */
    public static void thunder(float age,long seed,PoseStack pose,MultiBufferSource buffers,Vec3 view){
        if(!enabled()||age<0||age>=14||!Float.isFinite(age))return;
        var sink=sink(buffers.getBuffer(VolumetricEffects.MATERIAL),pose,Vec3.ZERO);
        SkillPrototypeGeometry.thunderWave(age,seed,view.lengthSqr()>32*32?12:24,sink);
    }
    /** Suppress only the old main carrier when its replacement was actually submitted this frame. */
    public static boolean replaces(int kind,int casterId){
        if(!enabled())return false;budget();
        var chain=CHAINS.get(casterId);
        return kind==9&&DRAWN_CHAINS.contains(casterId)&&chain!=null&&GuardianActionClient.actionKind(chain.actor)==40;
    }

    @SubscribeEvent(priority=EventPriority.HIGH) public static void world(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        if(!enabled())return;
        sync();if(level==null)return;budget();
        double now=level.getGameTime()+event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var camera=event.getCamera().getPosition();var sink=sink(Rendering.BUFFERS.getBuffer(VolumetricEffects.MATERIAL),event.getPoseStack(),camera);
        CHAINS.values().removeIf(chain->chain.actor.level()!=level||level.getEntity(chain.actor.getId())!=chain.actor
            ||chain.actor.isRemoved()||!chain.actor.isAlive()||now-chain.packet.serverTime()>=chain.packet.duration()||now<chain.packet.serverTime()-2);
        for(var chain:CHAINS.values()){
            if(chain.actor.isInvisible()||chain.actor.distanceToSqr(camera)>64*64)continue;
            double age=now-chain.packet.serverTime();if(age<0)continue;
            var points=chain.packet.hitPoints();var hand=GuardianPoseSockets.current(chain.actor,View.THIRD_PERSON,Socket.RIGHT_HAND);
            if(points.size()==1&&hand.isEmpty()||!claim())continue;
            int before=quads;
            if(GuardianActionClient.actionKind(chain.actor)==40&&hand.isPresent()
                &&hand.get().worldPosition().distanceToSqr(points.getFirst())<=12*12)
                lightning(hand.get().worldPosition(),points.getFirst(),chain.packet.serverTime(),age,chain.packet.duration(),camera,sink);
            boolean firstRendered=quads>before;
            for(int i=1;i<points.size();i++)lightning(points.get(i-1),points.get(i),chain.packet.serverTime()+i*719,age,chain.packet.duration(),camera,sink);
            // FP first links draw later. Keep the old accents if the complete replacement is absent.
            if(firstRendered&&quads<MAX_QUADS)DRAWN_CHAINS.add(chain.actor.getId());
        }
        Rendering.BUFFERS.endBatch();
    }

    /** Called after this frame's custom hands. Vanilla has cleared world depth before this pass. */
    public static void firstPerson(RenderHandEvent event){
        if(!enabled())return;
        sync();var mc=Minecraft.getInstance();var actor=mc.player;
        if(level==null||actor==null||event.getHand()!=InteractionHand.MAIN_HAND
            ||GuardianActionClient.actionKind(actor)!=40||handFrame==GuardianPoseSockets.frame()
            ||IrisGunHandCompat.skipCurrentPass(ItemStack.EMPTY))return;
        var chain=CHAINS.get(actor.getId());if(chain==null||chain.actor!=actor)return;
        double age=level.getGameTime()+event.getPartialTick()-chain.packet.serverTime();if(age<0||age>=chain.packet.duration())return;
        var target=chain.packet.hitPoints().getFirst();var camera=mc.gameRenderer.getMainCamera().getPosition();
        // A conservative whole-link visibility test, not a claim of per-pixel world depth in hand pass.
        if(camera.distanceToSqr(target)>12*12||!visible(actor,camera,target))return;
        var pose=GuardianPoseSockets.cameraSpacePose();if(pose.isEmpty())return;
        var left=GuardianPoseSockets.current(actor,View.FIRST_PERSON,Socket.LEFT_HAND);
        var right=GuardianPoseSockets.current(actor,View.FIRST_PERSON,Socket.RIGHT_HAND);
        if(left.isEmpty()&&right.isEmpty()||!claim())return;
        handFrame=GuardianPoseSockets.frame();var sink=sink(Rendering.BUFFERS.getBuffer(Rendering.HAND_MATERIAL),pose.get(),Vec3.ZERO);
        for(var hand:List.of(left,right))if(hand.isPresent()&&hand.get().worldPosition().distanceToSqr(target)<=12*12
            &&visible(actor,hand.get().worldPosition(),target)){
            var endpoint=GuardianPoseSockets.worldEndpointInHandProjection(hand.get(),target);
            if(endpoint.isPresent())lightning(hand.get().cameraPosition(),endpoint.get(),chain.packet.serverTime()+hand.get().socket().ordinal()*173,age,chain.packet.duration(),Vec3.ZERO,sink);
        }
        Rendering.BUFFERS.endBatch();
    }
    private static boolean visible(AbstractClientPlayer actor,Vec3 from,Vec3 to){
        return level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,actor)).getType()==HitResult.Type.MISS;
    }
    private static void lightning(Vec3 from,Vec3 to,long seed,double age,double duration,Vec3 camera,EffectGeometry.Sink sink){
        var path=SkillPrototypeGeometry.lightningPath(point(from),point(to),seed,age,duration,12);
        float fade=(float)Math.min(1,(duration-age)/4);
        for(int i=1;i<path.size();i++)line(vec(path.get(i-1)),vec(path.get(i)),.045,fade,camera,sink);
    }
    private static void line(Vec3 from,Vec3 to,double width,float alpha,Vec3 camera,EffectGeometry.Sink sink){
        var along=to.subtract(from);if(along.lengthSqr()<1e-8||!Float.isFinite(alpha)||alpha<.1)return;
        var side=along.cross(from.add(to).scale(.5).subtract(camera));
        if(side.lengthSqr()<1e-8)side=along.cross(new Vec3(0,1,0));
        if(side.lengthSqr()<1e-8)side=along.cross(new Vec3(1,0,0));side=side.normalize();
        for(int layer=0;layer<2;layer++){
            var offset=side.scale(width*(layer==0?1:.25));
            sink.quad(point(from.subtract(offset)),point(from.add(offset)),point(to.add(offset)),point(to.subtract(offset)),
                layer==0?new Tint(.12f,.48f,1,alpha*.4f):new Tint(.78f,.94f,1,alpha));
        }
    }
    private static EffectGeometry.Sink sink(VertexConsumer out,PoseStack pose,Vec3 origin){return (a,b,c,d,tint)->{
        budget();if(quads>=MAX_QUADS)return;quads++;
        vertex(out,pose,a,tint,origin,0,0);vertex(out,pose,b,tint,origin,1,0);
        vertex(out,pose,c,tint,origin,1,1);vertex(out,pose,d,tint,origin,0,1);
    };}
    private static void vertex(VertexConsumer out,PoseStack pose,Point p,Tint tint,Vec3 origin,float u,float v){
        out.addVertex(pose.last(),(float)(p.x()-origin.x),(float)(p.y()-origin.y),(float)(p.z()-origin.z))
            .setColor(tint.r(),tint.g(),tint.b(),tint.alpha()).setUv(u,v).setLight(LightTexture.FULL_BRIGHT);
    }
    private static Point point(Vec3 p){return new Point(p.x,p.y,p.z);}
    private static Vec3 vec(Point p){return new Vec3(p.x(),p.y(),p.z());}
    private SkillVfxPrototypes(){}
}
