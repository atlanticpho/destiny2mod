package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.enemy.fallen.CaptainRound;
import com.atlanticpho.destiny2mod.enemy.fallen.ShankPose;
import com.atlanticpho.destiny2mod.enemy.fallen.ShankEntity;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenInfantryEntity;
import com.atlanticpho.destiny2mod.network.CaptainShotPayload;
import com.google.gson.Gson;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenWard;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenUnitEntity;
import net.minecraft.world.entity.Mob;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.EnumMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.TextureAtlasHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** One source atlas, one additive submission for Fallen rounds and Shank engines.
 * Static mesh/curve validation runs in reload preparation. No per-shot GL objects. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class CaptainShotEffects {
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,path);}
    private static final ResourceLocation SHEET=id("textures/atlas/captain_shots.png");
    private static final ResourceLocation CABAL=id("cabal/shots");
    private static final ResourceLocation COMPANY=id("fallen/company_shots");
    private static final ResourceLocation RESPONSE=id("fallen/shank_responses");
    private static final ResourceLocation SPRITE=id("fallen/captain_shots");
    // The atlas contains premultiplied light. Iris routes entity eyes through its
    // opaque G-buffer on some packs. Use the player tracer phase and color writes only.
    private static final RenderType TYPE=RenderType.create("captain_shots",DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,131072,false,false,RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionTexColorShader))
            .setTextureState(new RenderStateShard.TextureStateShard(SHEET,false,false))
            .setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY)
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).createCompositeState(false));
    @EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class WardShaders {
        private static net.minecraft.client.renderer.ShaderInstance program;
        @SubscribeEvent public static void register(net.neoforged.neoforge.client.event.RegisterShadersEvent event) throws IOException {
            event.registerShader(new net.minecraft.client.renderer.ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.withDefaultNamespace("d2_fallen_ward"),DefaultVertexFormat.POSITION_TEX_COLOR),s->program=s);
        }
    }
    private static final ResourceLocation WARD=id("fallen/wards");
    private static final RenderType WARD_TYPE=RenderType.create("fallen_wards",DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,16384,false,false,RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(()->WardShaders.program))
            .setTextureState(new RenderStateShard.TextureStateShard(SHEET,true,false))
            .setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY)
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).createCompositeState(false));
    private static final Matrix4f savedProjection=new Matrix4f(),worldProjection=new Matrix4f();
    private static final it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap<Shot> shots=new it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap<>();
    private static final Batch batch=new Batch();
    private static EnumMap<CaptainRound,Profile> profiles=new EnumMap<>(CaptainRound.class);
    private static Atlas atlas;
    private static ClientLevel world;
    // World time can jump on join or time synchronization. Count actual simulation
    // steps since receipt, so the first packet batch does not age by the time correction.
    private static long flightTick;

    private static final class Atlas extends TextureAtlasHolder {
        Atlas(){super(Minecraft.getInstance().getTextureManager(),SHEET,id("captain_shots"));}
        TextureAtlasSprite ward(){return getSprite(WARD);}
        TextureAtlasSprite cabal(){return getSprite(CABAL);}
        TextureAtlasSprite company(){return getSprite(COMPANY);}
        TextureAtlasSprite response(){return getSprite(RESPONSE);}
        TextureAtlasSprite sprite(){return getSprite(SPRITE);}
    }

    private record Layer(int first,float[] radii,float aspect,float life,float delay,float[] widths,float[] gain){
        Layer{
            if(widths!=null){
                float base=radii[0]/widths[0];
                for(int k=0;k<widths.length;k++){
                    widths[k]=NativeSkillMetric.blocks(widths[k]*base);
                }
            }
            if(aspect==0)aspect=1;
            for(int i=0;i<radii.length;i++){
                radii[i]=NativeSkillMetric.blocks(radii[i]);
            }
        }
        float width(double age){
            return widths==null?radii[frame(age)]:sample(widths,age);
        }
        float brightness(double age){return gain==null?1:sample(gain,age);}
        private float sample(float[] curve,double age){
            float t=Math.clamp((float)(5*age/life),0,5);
            int index=Math.min(4,(int)t);
            return Mth.lerp(t-index,curve[index],curve[index+1]);
        }
        int frame(double ticks){return Math.min(radii.length-1,(int)(ticks*radii.length/life));}
    }
    private record Mesh(String source,float[] xyz,int[] indices,float[] rgb) {
        Mesh{
            for(int i=0;i<xyz.length;i++){
                xyz[i]=NativeSkillMetric.blocks(xyz[i]);
            }
            float peak=Math.max(rgb[0],Math.max(rgb[1],rgb[2]));
            for(int i=0;i<3;i++){
                rgb[i]=(float)Math.pow(rgb[i]/(1+peak),1/2.2);
            }
        }
    }
    private record Profile(String weapon,String projectile,Mesh model,Layer[] muzzle,Layer trail,Layer head,Layer[] impact,Layer[] contacts,Layer rack){
    }
    private record Air(Profile[] rounds,Layer[] engines){}
    private static final RenderType GROUND=RenderType.create("cabal_drop_imprint",DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,16384,false,false,RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionTexColorShader))
            .setTextureState(new RenderStateShard.TextureStateShard(SHEET,false,false))
            .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).createCompositeState(false));
    private record Imprint(int cell,float side,float delay,float life,float fade){
    }
    private static Imprint[] imprints=new Imprint[0];
    private record Strip(float left,float right,float top,float bottom){}
    private record Landing(int id,long start,double x,double y,double z,Strip[] floor){}
    private static final ArrayList<Landing> landings=new ArrayList<>();
    private static final ArrayList<com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity> descending=new ArrayList<>();
    @SubscribeEvent public static void joined(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){
        if(e.getLevel() instanceof ClientLevel&&e.getEntity() instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity c
                &&c.profile.kind()==com.atlanticpho.destiny2mod.enemy.cabal.CabalRegistry.Kind.DROP_POD)descending.add(c);
    }
    private static void groundTick(ClientLevel level){
        long now=level.getGameTime();
        float end=0,span=0;
        for(var m:imprints){end=Math.max(end,m.delay+m.life);span=Math.max(span,m.side*.5f);}
        for(int i=landings.size()-1;i>=0;i--)if(now-landings.get(i).start>=end)landings.remove(i);
        for(int i=descending.size()-1;i>=0;i--){
            var c=descending.get(i);
            if(c.isRemoved()||c.level()!=level){descending.remove(i);continue;}
            float age=c.actionAge(0);
            if(age<0||c.descentOffset(0)>0||span==0)continue;
            descending.remove(i);
            if(age>=end)continue;
            for(int j=landings.size()-1;j>=0;j--)if(landings.get(j).id==c.getId())landings.remove(j);
            // Resolve just once, compact continuous horizontal rows. No block
            // lookups in render, no reference to the retiring shell or world.
            var runs=new ArrayList<Strip>();
            var pos=new net.minecraft.core.BlockPos.MutableBlockPos();
            double x=c.getX(),y=c.getY(),z=c.getZ();
            int floor=Mth.floor(y-.001),right=Mth.ceil(x+span);
            for(int row=Mth.floor(z-span);row<z+span;row++){
                int from=right;
                for(int col=Mth.floor(x-span);col<=right;col++){
                    pos.set(col,floor,row);
                    boolean solid=false;
                    if(col<right&&level.hasChunkAt(pos)){
                        var shape=level.getBlockState(pos).getCollisionShape(level,pos);
                        solid=!shape.isEmpty()&&Math.abs(floor+shape.max(net.minecraft.core.Direction.Axis.Y)-y)<.01
                                &&level.getBlockState(pos.above()).isAir();
                    }
                    if(solid){if(from==right)from=col;}
                    else if(from!=right){
                        runs.add(new Strip((float)(from-x),(float)(col-x),(float)(row-z),(float)(row+1-z)));
                        from=right;
                    }
                }
            }
            if(!runs.isEmpty())landings.add(new Landing(c.getId(),now-(long)age,x,y+.012,z,runs.toArray(Strip[]::new)));
        }
    }
    private static void drawGround(VertexConsumer sink,long time,float partial){
        for(int i=0;i<landings.size();i++){
            var site=landings.get(i);
            float x=(float)(site.x-batch.eye.x),y=(float)(site.y-batch.eye.y),z=(float)(site.z-batch.eye.z);
            if(!batch.visible(x,y,z,9))continue;
            for(var mark:imprints){
                float age=time-site.start+partial-mark.delay;
                if(age<0||age>=mark.life)continue;
                int tint=0xffffff|Math.round(255*Math.min(1,(mark.life-age)/mark.fade))<<24;
                float r=mark.side*.5f;
                float u=batch.cabalU+batch.du*((mark.cell&15)+1),v=batch.cabalV+batch.dv*((mark.cell>>4)+1);
                float us=batch.du*1.984375f/mark.side,vs=batch.dv*1.984375f/mark.side;
                for(var row:site.floor){
                    float a=Math.max(-r,row.left),b=Math.min(r,row.right),c=Math.max(-r,row.top),d=Math.min(r,row.bottom);
                    if(a>=b||c>=d)continue;
                    sink.addVertex(x+a,y,z+c).setUv(u+a*us,v+c*vs).setColor(tint);
                    sink.addVertex(x+a,y,z+d).setUv(u+a*us,v+d*vs).setColor(tint);
                    sink.addVertex(x+b,y,z+d).setUv(u+b*us,v+d*vs).setColor(tint);
                    sink.addVertex(x+b,y,z+c).setUv(u+b*us,v+c*vs).setColor(tint);
                }
            }
        }
    }
    private record PodEmitter(float x,float y,float z,float vx,float vy,float vz,float gravity,Layer layer){
    }
    private record Prepared(EnumMap<CaptainRound,Profile> rounds,Layer[] engines,int[][] tint,PodEmitter[] pod,Imprint[] marks){}
    private static PodEmitter[] podLayers=new PodEmitter[0];
    private static final ArrayList<Mob> pods=new ArrayList<>();
    static void pod(Mob mob){
        if(!pods.contains(mob))pods.add(mob);
    }
    private static int[][] thrustTint;
    private static int[][] buildTint(float[][][] endpoints){
        int[][] colors=new int[3][64];
        for(int i=0;i<3;i++)for(int k=0;k<64;k++){
            int rgb=0xff;
            for(int channel=0;channel<3;channel++){
                float v=Mth.lerp(k/63f,endpoints[i][0][channel],endpoints[i][1][channel]);
                rgb=rgb<<8|(i==0?255:Math.round(255*(float)Math.pow(v,1/2.2)));
            }
            colors[i][k]=rgb;
        }
        return colors;
    }
    private static Layer[] engineLayers;
    private static <T> T read(ResourceManager manager,Gson gson,String path,Class<T> type)throws IOException{
        try(var reader=manager.openAsReader(id(path))){return gson.fromJson(reader,type);}
    }
    private static void rounds(ResourceManager manager,Gson gson,String path,EnumMap<CaptainRound,Profile> result)throws IOException{
        for(var profile:read(manager,gson,path,Profile[].class))
            result.put(CaptainRound.forWeapon(profile.weapon),profile);
    }
    public static void register(RegisterClientReloadListenersEvent event){
        atlas=new Atlas();
        event.registerReloadListener(atlas);
        event.registerReloadListener(new SimplePreparableReloadListener<Prepared>(){
            @Override protected Prepared prepare(ResourceManager manager,ProfilerFiller profiler){
                var result=new EnumMap<CaptainRound,Profile>(CaptainRound.class);
                try{
                    var gson=new Gson();
                    rounds(manager,gson,"fallen/captain_shots.json",result);
                    rounds(manager,gson,"fallen/company_shots.json",result);
                    rounds(manager,gson,"cabal/shots.json",result);
                    var air=read(manager,gson,"fallen/shank_effects.json",Air.class);
                    for(var profile:air.rounds)result.put(CaptainRound.forWeapon(profile.weapon),profile);
                    result.put(CaptainRound.BRIG_RIGHT,result.get(CaptainRound.BRIG));
                    result.put(CaptainRound.LARGE_RIGHT,result.get(CaptainRound.LARGE_BRIG));
                    var shell=result.get(CaptainRound.LARGE_SHELL);
                    result.put(CaptainRound.LARGE_RACK,new Profile(shell.weapon,shell.projectile,null,
                            new Layer[]{shell.rack},shell.trail,shell.head,shell.impact,shell.contacts,null));
                    result.put(CaptainRound.HEAVY_RIGHT,result.get(CaptainRound.HEAVY_LEFT));
                    return new Prepared(result,air.engines,
                            buildTint(read(manager,gson,"fallen/shank_thrusters.json",float[][][].class)),
                            read(manager,gson,"cabal/drop_effects.json",PodEmitter[].class),
                            read(manager,gson,"cabal/drop_marks.json",Imprint[].class));
                }catch(IOException error){throw new UncheckedIOException(error);}
            }
            @Override protected void apply(Prepared next,ResourceManager manager,ProfilerFiller profiler){
                profiles=next.rounds;
                engineLayers=next.engines;
                podLayers=next.pod;
                imprints=next.marks;
                thrustTint=next.tint;
                batch.transformed=new float[profiles.values().stream().filter(p->p.model!=null)
                        .mapToInt(p->p.model.xyz.length).max().orElse(0)];
            }
        });
    }

    // Copy only the positions from the current visible main pass. The renderer
    // immediately reuses its palette for the next drone. Never retain entities.
    private static final Int2ObjectOpenHashMap<Ports> visiblePorts=new Int2ObjectOpenHashMap<>();
    private static final ArrayList<Ports> pool=new ArrayList<>();
    private static final class Ports {
        final Vector3f[] points={new Vector3f(),new Vector3f(),new Vector3f(),new Vector3f(),
                new Vector3f(),new Vector3f(),new Vector3f(),new Vector3f(),new Vector3f(),new Vector3f(),new Vector3f()};
        double x,y,z;
        float angle,age,thrust;
        boolean heavy,bomb;
        void port(int slot,ShankPose pose,ShankPose.Rig rig,int bone,float a,float b,float c){
            points[slot].set(pose.anchor(rig,bone,a,b,c)).rotateY(angle);
        }
        Vec3 muzzle(CaptainRound round){
            var p=points[round==CaptainRound.HEAVY_RIGHT?6:5];
            return new Vec3(x+p.x,y+p.y,z+p.z);
        }
        void draw(Batch batch){
            int count=heavy?4:bomb?5:2;
            for(int i=0;i<count;i++){
                if(bomb&&(i==2||i==3))continue;
                int group=i==4?3:heavy?(i<2?1:2):0;
                var layer=engineLayers[group];
                var p=points[i];
                float px=(float)(x-batch.eye.x)+p.x,py=(float)(y-batch.eye.y)+p.y,pz=(float)(z-batch.eye.z)+p.z;
                batch.sprite(layer,px,py,pz,age%layer.life);
                if(i<4)batch.jet(engineLayers[4+group],px,py,pz,p,points[7+i],age,group,thrust);
            }
        }
    }
    private static final Int2ObjectOpenHashMap<Mob> wards=new Int2ObjectOpenHashMap<>();
    private static final ArrayList<Mob> visibleWards=new ArrayList<>();
    static void ward(Mob mob,FallenWard state){
        if((!(mob instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity c&&c.field()!=null)&&state.active()<FallenWard.BARRIER&&!state.showing()&&mob.tickCount-state.burst>=16
                &&mob.tickCount-state.flash>=13&&!(mob instanceof FallenUnitEntity unit&&unit.hasLinks()))||!mob.isAlive()||mob.isInvisible()
                ||com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active())return;
        if(wards.put(mob.getId(),mob)==null)visibleWards.add(mob);
    }
    @SubscribeEvent public static void beginFrame(RenderFrameEvent.Pre e){
        pods.clear();visiblePorts.clear();wards.clear();visibleWards.clear();
    }

    static void engines(ShankEntity e,ShankPose pose,ShankPose.Rig rig,float yaw,float partial){
        if(!e.isAlive()||e.level()!=Minecraft.getInstance().level)return;
        int n=visiblePorts.size();
        if(n==pool.size())pool.add(new Ports());
        var ports=pool.get(n);
        if(visiblePorts.putIfAbsent(e.getId(),ports)!=null)return;
        ports.angle=(180-yaw)*Mth.DEG_TO_RAD;
        ports.age=e.tickCount+partial;
        // Evaluate once per visible drone from interpolated movement. No extra network field.
        double dx=e.getX()-e.xOld,dz=e.getZ()-e.zOld,dy=e.getY()-e.yOld;
        ports.thrust=Mth.clamp((float)(Math.sqrt(dx*dx+dz*dz)*4.5+dy*2.3),0,1);
        ports.x=Mth.lerp((double)partial,e.xOld,e.getX());
        ports.y=Mth.lerp((double)partial,e.yOld,e.getY())+ShankPose.height(e.kind);
        ports.z=Mth.lerp((double)partial,e.zOld,e.getZ());
        ports.heavy=e.kind==ShankEntity.Kind.HEAVY;
        ports.bomb=e.kind==ShankEntity.Kind.EXPLODER;
        if(ports.heavy){
            ports.port(0,pose,rig,9,1.276f,1.732f,1.316f);
            ports.port(1,pose,rig,10,-1.276f,1.732f,1.316f);
            ports.port(2,pose,rig,1,.893f,1.731f,.548f);
            ports.port(3,pose,rig,1,-.893f,1.731f,.548f);
            ports.port(7,pose,rig,9,1.363f,.717f,1.441f);
            ports.port(8,pose,rig,10,-1.363f,.717f,1.441f);
            ports.port(9,pose,rig,1,.893f,1.731f,1.164f);
            ports.port(10,pose,rig,1,-.893f,1.731f,1.164f);
        }else{
            ports.port(0,pose,rig,3,.38f,.748f,.386f);
            ports.port(1,pose,rig,5,-.38f,.748f,.386f);
            ports.port(7,pose,rig,3,.414f,.351f,.435f);
            ports.port(8,pose,rig,5,-.414f,.351f,.435f);
            if(ports.bomb)ports.port(4,pose,rig,1,0,.49f,-.53f);
        }
        ports.points[5].set(pose.exit(e.kind,CaptainRound.HEAVY_LEFT,rig)).rotateY(ports.angle);
        if(ports.heavy)ports.points[6].set(pose.exit(e.kind,CaptainRound.HEAVY_RIGHT,rig)).rotateY(ports.angle);
    }

    private static final class Shot {
        final CaptainRound round;
        final Vec3 origin;
        Vec3 velocity,segment,prior,oldVelocity;
        double segmentTime,priorTime;
        int sourceAge,priorAge;
        double displacement(double time,boolean current){
            double elapsed=time-(current?segmentTime:priorTime);
            if(round!=CaptainRound.CABAL_MISSILE)return elapsed;
            int start=current?sourceAge:priorAge;
            return start==0?CaptainRound.missileTravel(elapsed):elapsed;
        }
        final int id,actor;
        Vec3 visibleMuzzle;
        final long receivedNanos = System.nanoTime();
        double birth;
        double stop;
        Vec3 endpoint;
        boolean impact, launchSampled;
        int surface;
        Shot(CaptainShotPayload p,double now){
            surface=p.surface();round=p.round();id=p.id();actor=p.actor();origin=p.position();velocity=p.velocity();birth=now;
            visibleMuzzle=segment=origin;
            stop=velocity==null?0:round==CaptainRound.LARGE_RACK?round.ticks:Math.min(round.ticks,round.distance/round.speed);
        }
        void redirect(CaptainShotPayload p,double now){
            if(endpoint!=null||velocity==null)return;
            if(-p.actor()-1<=sourceAge)return;
            priorAge=sourceAge;sourceAge=-p.actor()-1;
            priorTime=segmentTime;prior=segment;oldVelocity=velocity;
            segmentTime=Math.max(segmentTime,now-birth);
            segment=p.position();velocity=p.velocity();
        }
        void finish(CaptainShotPayload p,double now){
            endpoint=p.position();impact=p.hit();surface=p.surface();
            if(round==CaptainRound.CABAL_MISSILE){stop=Math.max(0,now-birth);return;}
            double horizontal=velocity.horizontalDistanceSqr();
            // Horizontal speed is constant. Project the server contact back to its exact sub-tick.
            if(horizontal>1e-10)stop=Math.max(0,((endpoint.x-origin.x)*velocity.x+(endpoint.z-origin.z)*velocity.z)/horizontal);
            else stop=endpoint.distanceTo(origin)/round.speed;
        }
    }

    public static void accept(CaptainShotPayload event){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        if(world!=level){shots.clear();world=level;flightTick=0;}
        double now=flightTick;
        long key=((long)event.id()<<32)|event.round().ordinal();
        var existing=shots.get(key);
        if(event.round()==CaptainRound.CABAL_MISSILE&&event.velocity()!=null&&event.actor()<0){
            if(existing!=null)existing.redirect(event,now);
            return;
        }
        if(event.velocity()!=null){shots.put(key,new Shot(event,now));return;}
        if(existing!=null){
            if(existing.velocity!=null)existing.finish(event,now);
            return;
        }
        if(event.hit()){
            var shot=new Shot(event,now);
            shot.impact=true;
            shot.endpoint=event.position();
            shots.put(key,shot);
        }
    }

    @SubscribeEvent public static void unload(LevelEvent.Unload event){
        if(event.getLevel() instanceof ClientLevel){descending.clear();landings.clear();pods.clear();visiblePorts.clear();pool.clear();wards.clear();visibleWards.clear();}
        if(world==event.getLevel()){shots.clear();world=null;flightTick=0;}
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){
        if(!descending.isEmpty()||!landings.isEmpty()){
            var level=Minecraft.getInstance().level;
            if(level!=null&&!Minecraft.getInstance().isPaused())groundTick(level);
        }
        if(shots.isEmpty()||world==null||Minecraft.getInstance().isPaused()
                ||!world.tickRateManager().runsNormally())return;
        double now=++flightTick;
        long batchNanos=0;
        var iterator=shots.values().iterator();
        while(iterator.hasNext()){
            var s=iterator.next();
            var p=profiles.get(s.round);
            double age=now-s.birth;
            // Minecraft drains network work before running a batch of catch-up ticks.
            // Before first presentation, at most one tick boundary plus the actual
            // time since receipt can belong to this shot. Count normal/pause-aware
            // simulation steps thereafter. Never advance or retime server contact.
            if(!s.launchSampled && age>1){
                if(batchNanos==0)batchNanos=System.nanoTime();
                long elapsed=batchNanos-s.receivedNanos;
                long steps=1+elapsed/Math.max(1L,world.tickRateManager().nanosecondsPerTick());
                if(age>steps){
                    s.birth=now-steps;
                    age=steps;
                }
            }
            if(age<s.stop+(p.trail==null?0:p.trail.life))continue;
            Layer contact=s.impact&&s.surface>0&&p.contacts!=null?p.contacts[s.surface-1]:null;
            if(s.impact&&(contact!=null?age-s.stop<contact.delay+contact.life:
                    alive(p.impact,age-s.stop)||p.contacts==null&&age-s.stop<responseDuration(s))
                    ||s.velocity!=null&&alive(p.muzzle,age))continue;
            iterator.remove();
        }
    }
    private static int responseDuration(Shot s){
        if(s.round==CaptainRound.DETONATION)return 23;
        return switch(s.surface){
            case 1 -> 13;
            case 2,6,7 -> 4;
            case 3,4 -> 9;
            case 5,8 -> 7;
            default -> 0;
        };
    }
    private static boolean alive(Layer[] layers,double age){
        for(var l:layers)if(age<l.delay+l.life)return true;
        return false;
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL||shots.isEmpty()&&visiblePorts.isEmpty()&&visibleWards.isEmpty()&&pods.isEmpty()&&landings.isEmpty()
                ||!shots.isEmpty()&&world!=Minecraft.getInstance().level)return;
        var buffers=Minecraft.getInstance().renderBuffers().bufferSource();
        float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double now=flightTick+partial;
        batch.begin(event,atlas.sprite(),atlas.response(),atlas.company(),atlas.cabal());
        savedProjection.set(RenderSystem.getProjectionMatrix());
        var sorting=RenderSystem.getVertexSorting();
        var mv=RenderSystem.getModelViewStack();
        mv.pushMatrix().identity().mul(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(worldProjection.set(event.getProjectionMatrix()),VertexSorting.DISTANCE_TO_ORIGIN);
        try{
            if(!landings.isEmpty()){
                try{drawGround(buffers.getBuffer(GROUND),Minecraft.getInstance().level.getGameTime(),partial);}
                finally{buffers.endBatch(GROUND);}
            }
            if(!visibleWards.isEmpty()){
                var sheet=atlas.ward();
                WardShaders.program.safeGetUniform("WardSheet").set(sheet.getX()*1f,sheet.getY()*1f,
                        ((Minecraft.getInstance().level.getGameTime()%60000)+partial)*.05f);
                batch.surfaces=buffers.getBuffer(WARD_TYPE);
                try{
                    for(int i=0;i<visibleWards.size();i++){
                        Mob mob=visibleWards.get(i);
                        batch.ward(mob,mob instanceof ShankEntity s?s.ward:mob instanceof FallenInfantryEntity f?f.ward:
                                mob instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity c?c.ward:((FallenUnitEntity)mob).ward,partial);
                    }
                }finally{
                    batch.surfaces=null;
                    buffers.endBatch(WARD_TYPE);
                }
            }
            for(int i=0;i<visibleWards.size();i++){
                if(visibleWards.get(i) instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity c&&c.field()!=null)
                    batch.field(c,partial);
            }
            // WARD_TYPE flushes the shared builder. Open the additive
            // sprite batch only after all ward surfaces have been submitted.
            for(int i=0;i<pods.size();i++){
                var pod=(com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity)pods.get(i);
                float age=pod.actionAge(partial);
                float x=(float)(pod.getX()-batch.eye.x),y=(float)(pod.getY()-batch.eye.y),z=(float)(pod.getZ()-batch.eye.z);
                for(var fx:podLayers){
                    float t=age-fx.layer.delay;
                    if(t>=0&&t<fx.layer.life)batch.sprite(fx.layer,x+fx.x+t*fx.vx,
                            y+fx.y+t*(fx.vy-t*fx.gravity),z+fx.z+t*fx.vz,age);
                }
            }
            for(int i=0;i<visiblePorts.size();i++)pool.get(i).draw(batch);
        for(var s:shots.values()){
                var p=profiles.get(s.round);
                double age=Math.max(0,now-s.birth);
                if(s.velocity!=null){
                    // Reconcile only the visible launch joint. Neither hit tests nor the endpoint
                    // depend on client interpolation. Keep the first ribbon point at that joint.
                    // First presentation can cross a client tick, or a flinch can follow the
                    // release in the same network batch. Never drag an existing trail along.
                    if(!s.launchSampled){
                        s.launchSampled=true;
                        if(s.round.company()){
                            if(world.getEntity(s.actor) instanceof com.atlanticpho.destiny2mod.enemy.fallen.FallenUnitEntity unit){
                                var port=CompanyRenderer.visiblePort(unit,s.round,partial);
                                if(port!=null&&port.distanceToSqr(s.origin)<unit.getBbWidth()*unit.getBbWidth())s.visibleMuzzle=port;
                            }
                        }else if(s.round.airborne()){
                            var ports=visiblePorts.get(s.actor);
                            if(ports!=null)s.visibleMuzzle=ports.muzzle(s.round);
                        }else if((p.trail!=null&&age<p.trail.life||alive(p.muzzle,age))
                                &&world.getEntity(s.actor) instanceof FallenInfantryEntity actor
                                &&actor.combatReady()&&(actor.combatAction()==2||actor.combatAction()==3)
                                &&actor.variant().weapon().equals(s.round.weapon)){
                            var at=actor.muzzleWorld(partial);
                            if(at.distanceToSqr(s.origin)<1)s.visibleMuzzle=at;
                        }
                    }
                    for(var flash:p.muzzle)batch.sprite(flash,s.visibleMuzzle,age);
                    if(p.trail!=null&&age<s.stop+p.trail.life)batch.ribbon(s,p.trail,age);
                    if(age<s.stop)batch.projectile(s,p,age);
                }
                else s.launchSampled=true;
                if(s.impact&&age>=s.stop){
                    double t=age-s.stop;
                    Layer contact=s.surface>0&&p.contacts!=null?p.contacts[s.surface-1]:null;
                    if(contact!=null)batch.sprite(contact,s.endpoint,t);
                    else for(var hit:p.impact)batch.sprite(hit,s.endpoint,t);
                    int duration=p.contacts==null?responseDuration(s):0;
                    if(t<duration)batch.response(s,(float)t,duration);
                }
            }
        }finally{
            try{
                if(batch.vertices!=null){batch.vertices=null;buffers.endBatch(TYPE);}
            }finally{
                mv.popMatrix();
                RenderSystem.applyModelViewMatrix();
                RenderSystem.setProjectionMatrix(savedProjection,sorting);
            }
        }
    }
    private static final class Batch {
        private final Vector3f right=new Vector3f(),up=new Vector3f(),forward=new Vector3f();
        private final Vector3f axis=new Vector3f(),side=new Vector3f(),top=new Vector3f();
        private final Vector3f point=new Vector3f(),previous=new Vector3f(),edge=new Vector3f();
        private float[] transformed;
        private VertexConsumer vertices;
        private Vec3 eye;
        private float u,v,du,dv,lo,hi,bottom,upper,extraU,extraV;
        private int color;

        private float companyU,companyV,cabalU,cabalV;
        void begin(RenderLevelStageEvent event,TextureAtlasSprite sprite,TextureAtlasSprite response,TextureAtlasSprite company,TextureAtlasSprite cabal){
            cabalU=cabal.getU0();cabalV=cabal.getV0();
            companyU=company.getU0();companyV=company.getV0();
            extraU=response.getU0();extraV=response.getV0();
            eye=event.getCamera().getPosition();
            var camera=event.getCamera().rotation();
            right.set(1,0,0).rotate(camera);
            up.set(0,1,0).rotate(camera);
            forward.set(0,0,-1).rotate(camera);
            u=sprite.getU0();v=sprite.getV0();
            du=(sprite.getU1()-u)/16;dv=(sprite.getV1()-v)/16;
        }
        void cell(int id,int tint){
            if(vertices==null)vertices=Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(TYPE);
            color=tint;
            lo=(id>=512?cabalU:id>=256?companyU:u)+du*((id&15)+.5f/64);hi=lo+du*63/64;
            upper=(id>=512?cabalV:id>=256?companyV:v)+dv*(((id>>4)&15)+.5f/64);bottom=upper+dv*63/64;
        }
        void responseCell(int id,int tint){
            if(vertices==null)vertices=Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(TYPE);
            color=tint;
            lo=extraU+du*((id&3)+.5f/64);hi=lo+du*63/64;
            upper=extraV+dv*((id>>2)+.5f/64);bottom=upper+dv*63/64;
        }
        // The shard and the two terrain responses share native model 80D8A186.
        // MC motion is analytic. No fragment entities, allocations or physics queries.
        void response(Shot shot,float t,int duration){
            float x=(float)(shot.endpoint.x-eye.x),y=(float)(shot.endpoint.y-eye.y),z=(float)(shot.endpoint.z-eye.z);
            boolean blast=shot.round==CaptainRound.DETONATION;
            if(!visible(x,y,z,blast?5:1))return;
            float life=t/duration;
            int surface=shot.surface;
            if(!blast&&surface!=3&&surface!=4){
                int fade=(int)(255*(1-life));
                responseCell(7+surface,0xff000000|fade*0x010101);
                float radius=(surface==1?.24f:surface==5?.32f:.45f)*(.6f+life);
                // Small depth bias toward camera for a coplanar impact.
                billboard(x-.025f*forward.x,y-.025f*forward.y,z-.025f*forward.z,radius,radius);
                return;
            }
            int count=blast?10:surface==3?4:3;
            float seed=(shot.id&255)*.753f;
            float fade=1-life*life;
            for(int i=0;i<count;i++){
                float angle=seed+i*2.399963f;
                float speed=(blast?.165f:.052f)*(1+(i%3)*.23f);
                float distance=speed*t;
                float rise=(blast?.18f:.066f)*(1+(i&3)*.28f)*t-(blast?.013f:.011f)*t*t;
                float size=(blast?.063f:.041f)*(1+(i&1)*.45f)*fade;
                int red=(int)((blast?255:surface==3?156:175)*fade);
                int green=(int)(red*(blast?.58f:surface==3?.68f:.94f));
                int blue=(int)(red*(blast?.25f:surface==3?.43f:.92f));
                responseCell((shot.id+i*3+(int)(t*(.63f+.11f*(i&3))))&7,0xff000000|red<<16|green<<8|blue);
                billboard(x+Mth.sin(angle)*distance,y+rise,z+Mth.cos(angle)*distance,size,size);
            }
        }
        void field(com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity mob,float partial){
            var f=mob.field(partial);
            float a=Mth.rotLerp(partial,mob.yBodyRotO,mob.yBodyRot)*Mth.DEG_TO_RAD;
            float sn=Mth.sin(a),cs=Mth.cos(a);
            float x=(float)(Mth.lerp(partial,mob.xo,mob.getX())-eye.x);
            float y=(float)(Mth.lerp(partial,mob.yo,mob.getY())-eye.y);
            float z=(float)(Mth.lerp(partial,mob.zo,mob.getZ())-eye.z);
            cell(512,mob.fieldFlash()>0?0xffffffff:0xffb0b0b0);
            float u0=cabalU+du*(4*((mob.tickCount/3)&3)+.008f);
            float v0=cabalV+dv*(mob.deployed()?12.008f:8.008f);
            for(int i=0;i<f.count();i+=3){
                for(int j=0;j<4;j++){
                    int p=f.index(i+Math.min(2,j))*5;
                    float dx=f.value(p),dz=f.value(p+2);
                    vertex(x+cs*dx-sn*dz,y+f.value(p+1),z+sn*dx+cs*dz,
                            u0+du*3.984f*f.value(p+3),v0+dv*3.984f*f.value(p+4));
                }
            }
        }
        void vertex(float x,float y,float z,float tx,float ty){
            vertices.addVertex(x,y,z).setUv(tx,ty).setColor(color);
        }
        boolean visible(float x,float y,float z,float margin){
            return x*forward.x+y*forward.y+z*forward.z>=-margin;
        }
        void projectile(Shot shot,Profile profile,double age){
            // Use the original double-precision trajectory. Share the same camera-relative
            // position for mesh and head without allocating per-particle vectors.
            Vec3 start=shot.segment,v=shot.velocity;
            double elapsed=shot.displacement(age,true);
            double gravity=shot.round.gravity;
            double x=start.x+v.x*elapsed, y=start.y+(v.y*elapsed-.5*gravity*elapsed*elapsed), z=start.z+v.z*elapsed;
            if(age<1){
                double weight=1-age;
                x+=(shot.visibleMuzzle.x-start.x)*weight;
                y+=(shot.visibleMuzzle.y-start.y)*weight;
                z+=(shot.visibleMuzzle.z-start.z)*weight;
            }
            float px=(float)(x-eye.x),py=(float)(y-eye.y),pz=(float)(z-eye.z);
            if(profile.model!=null)mesh(profile.model,px,py,pz,v,gravity*age,(float)((shot.round==CaptainRound.CABAL_MISSILE?CaptainRound.missileTravel(age):age)*shot.round.speed));
            if(profile.head!=null)sprite(profile.head,px,py,pz,age%profile.head.life);
        }
        // A single eye-facing strip about the moving bell axis. A top-down
        // sightline sees just the glow, without an indeterminate strip normal.
        void jet(Layer layer,float x,float y,float z,Vector3f bell,Vector3f end,float age,int group,float thrust){
            if(!visible(x,y,z,2))return;
            int frame=layer.frame(age%layer.life);
            end.sub(bell,axis);
            edge.set(x,y,z).cross(axis);
            if(edge.lengthSquared()<1e-9f)return;
            edge.normalize(layer.radii[frame]*(.76f+.24f*thrust));
            axis.mul(.48f+.52f*thrust);
            if(group==0)cell(layer.first+frame,-1);
            else responseCell(9+group,thrustTint[group][Math.round(thrust*63)]);
            vertex(x-edge.x,y-edge.y,z-edge.z,lo,bottom);
            vertex(x+edge.x,y+edge.y,z+edge.z,lo,upper);
            x+=axis.x;y+=axis.y;z+=axis.z;
            vertex(x+edge.x,y+edge.y,z+edge.z,hi,upper);
            vertex(x-edge.x,y-edge.y,z-edge.z,hi,bottom);
        }
        // Additive impact sheets crossing the first-person camera have unbounded
        // projected area. Attenuate premultiplied RGB in camera space only. Keep
        // the ordinary world-space sheets, their timing and all hit events intact.
        private static float nearLight(float x,float y,float z,float radius){
            float d2=x*x+y*y+z*z;
            float start=Math.max(.85f,radius);
            float t=Mth.clamp((d2-start*start)/(3*start*start),0,1);
            return t*t*(3-2*t);
        }
        void sprite(Layer layer,Vec3 at,double age){
            sprite(layer,(float)(at.x-eye.x),(float)(at.y-eye.y),(float)(at.z-eye.z),age);
        }
        void sprite(Layer layer,float x,float y,float z,double age){
            age-=layer.delay;
            if(age<0||age>=layer.life)return;
            int frame=layer.frame(age);
            float w=layer.width(age),h=w*layer.aspect;
            if(w<=0||!visible(x,y,z,w+h))return;
            float light=nearLight(x,y,z,Math.max(w,h))*layer.brightness(age);
            if(light<=0)return;
            cell(layer.first+frame,0xff000000|((int)(255*light))*0x010101);
            billboard(x,y,z,w,h);
        }
        // Signed radii encode the four corners. Positions stay camera-relative.
        // A single pass shares the source atlas and never samples the host framebuffer.
        private VertexConsumer surfaces;
        private static int channel(float value){return Math.clamp(Math.round(value*255),0,255);}
        private void shell(float x,float y,float z,float w,float h,int layer,float progress,float vitality,float phase){
            int packed=(channel(phase)<<24)|(layer<<16)|(channel(progress)<<8)|channel(vitality);
            surfaces.addVertex(x,y,z).setUv(-w,-h).setColor(packed);
            surfaces.addVertex(x,y,z).setUv(w,-h).setColor(packed);
            surfaces.addVertex(x,y,z).setUv(w,h).setColor(packed);
            surfaces.addVertex(x,y,z).setUv(-w,h).setColor(packed);
        }
        // 80E12633 / 80E12CB3. Owner is the only submitter. Read the same
        // three synchronized entity IDs that the server releases on interruption.
        private void links(FallenUnitEntity owner,float x,float y,float z,float dt){
            int kind=owner.kind==FallenUnitEntity.Kind.BARRIER_SERVITOR?18:
                    owner.kind==FallenUnitEntity.Kind.EXILE_SERVITOR?19:17;
            int packed=0xff000000|(kind<<16);
            for(int slot=0;slot<3;slot++){
                int id=owner.linkTarget(slot);
                if(id<=0||!(owner.level().getEntity(id) instanceof Mob target)||!target.isAlive()
                        ||target.isInvisible()||target instanceof FallenInfantryEntity f&&f.cloaked())continue;
                float bx=(float)(Mth.lerp(dt,target.xOld,target.getX())-eye.x);
                float by=(float)(Mth.lerp(dt,target.yOld,target.getY())-eye.y)+target.getBbHeight()*.5f;
                float bz=(float)(Mth.lerp(dt,target.zOld,target.getZ())-eye.z);
                axis.set(bx-x,by-y,bz-z);
                if(axis.lengthSquared()<.001f)continue;
                edge.set(x,y,z).cross(axis);
                if(edge.lengthSquared()<1e-8f)continue;
                // World-space ribbon with perspective-correct UV.
                edge.normalize(.24f);
                surfaces.addVertex(x-edge.x,y-edge.y,z-edge.z).setUv(0,0).setColor(packed);
                surfaces.addVertex(x+edge.x,y+edge.y,z+edge.z).setUv(0,1).setColor(packed);
                surfaces.addVertex(bx+edge.x,by+edge.y,bz+edge.z).setUv(1,1).setColor(packed);
                surfaces.addVertex(bx-edge.x,by-edge.y,bz-edge.z).setUv(1,0).setColor(packed);
            }
        }
        void ward(Mob mob,FallenWard state,float partial){
            float x=(float)(Mth.lerp(partial,mob.xOld,mob.getX())-eye.x);
            float y=(float)(Mth.lerp(partial,mob.yOld,mob.getY())-eye.y)+mob.getBbHeight()*.52f;
            float z=(float)(Mth.lerp(partial,mob.zOld,mob.getZ())-eye.z);
            float w=Math.max(mob.getBbWidth()*.83f,mob.getBbHeight()*.37f);
            float h=Math.max(mob.getBbHeight()*.62f,w*.78f);
            if(mob instanceof ShankEntity){w=mob.getBbWidth()*.75f;h=Math.max(h*.82f,mob.getBbHeight()*.72f);y-=.09f*h;}
            if(mob instanceof FallenUnitEntity owner&&owner.hasLinks())links(owner,x,y,z,partial);
            float dist=x*x+y*y+z*z;
            float arc=mob instanceof FallenInfantryEntity f?f.shield()/40:0;
            byte type=arc>0?FallenWard.ARC:state.active();
            float age=mob.tickCount-state.burst+partial;
            if(type==FallenWard.BARRIER||state.broken==FallenWard.BARRIER&&age<16)w=h=Math.max(h,w)*1.15f;
            if(dist<w*w*1.25f)return;
            float hit=mob.tickCount-state.flash+partial;
            float recharge=mob.tickCount-state.recharging+partial;
            if(type==FallenWard.STUN){
                shell(x,y+h*.9f,z,w*.56f,w*.36f,5,0,0,1);
            }else if(type==FallenWard.ETHER){
                shell(x,y,z,w,h,6,0,0,1);
            }else if(type==FallenWard.BARRIER){
                float open=mob.tickCount-state.opened+partial;
                shell(x,y,z,w,h,4,0,1,open/15);
                if(open<7)shell(x,y,z,w,h,13,open/7,open>=3?1:0,1);
                if(hit<10)shell(x,y,z,w,h,15,hit/10,0,1);
                if(recharge<10)shell(x,y,z,w,h,16,recharge/10,1,1);
            }else if(type!=0){
                float life=arc>0?arc:state.vitality();
                if(state.showing())shell(x,y,z,w,h,type,state.surface(partial),life,state.respawn(partial));
                if(hit<12.5f){
                    float roll=((mob.getId()*157+state.flash*67)&255)/255f;
                    shell(x,y,z,w,h,type+6,hit/12.5f,state.contactYaw,roll);
                }
            }
            // 80D86642 / 80D9068F / 80D9091F. The vertex stage samples their
            // normalized size and energy curves. Actor dimensions anchor the result.
            boolean barrier=state.broken==FallenWard.BARRIER;
            float life=barrier?16f:state.matched?3.4f:7.32f;
            if(age<life){
                float size=barrier?1.3f:state.matched?1.6f:1.25f;
                shell(x,y,z,w*size,h*size,barrier?14:state.broken+9,age/life,state.matched?1:0,1);
            }
        }
        void billboard(float x,float y,float z,float w,float h){
            right.mul(w,side);up.mul(h,top);
            vertex(x-side.x-top.x,y-side.y-top.y,z-side.z-top.z,lo,bottom);
            vertex(x+side.x-top.x,y+side.y-top.y,z+side.z-top.z,hi,bottom);
            vertex(x+side.x+top.x,y+side.y+top.y,z+side.z+top.z,hi,upper);
            vertex(x-side.x+top.x,y-side.y+top.y,z-side.z+top.z,lo,upper);
        }
        void mesh(Mesh m,float x,float y,float z,Vec3 velocity,double drop,float travelled){
            if(!visible(x,y,z,2)||x*x+y*y+z*z<.36f)return;
            axis.set(velocity.x,velocity.y-drop,velocity.z).normalize();
            if(Math.abs(axis.y)<.999f)side.set(-axis.z,0,axis.x).normalize();
            else side.set(1,0,0);
            axis.cross(side,top);
            float tail="80A6DE6E".equals(m.source)?-travelled:Float.NEGATIVE_INFINITY;
            for(int i=0;i<m.xyz.length;i+=3){
                float a=Math.max(tail,m.xyz[i]),b=m.xyz[i+1],c=m.xyz[i+2];
                transformed[i]=x+a*axis.x+b*side.x+c*top.x;
                transformed[i+1]=y+a*axis.y+b*side.y+c*top.y;
                transformed[i+2]=z+a*axis.z+b*side.z+c*top.z;
            }
            cell(0,0xff000000|((int)(m.rgb[0]*255)<<16)|((int)(m.rgb[1]*255)<<8)|(int)(m.rgb[2]*255));
            for(int i=0;i<m.indices.length;i+=3){
                meshVertex(m.indices[i]);meshVertex(m.indices[i+1]);
                meshVertex(m.indices[i+2]);meshVertex(m.indices[i+2]);
            }
        }
        void meshVertex(int index){
            int i=index*3;
            vertex(transformed[i],transformed[i+1],transformed[i+2],lo,upper);
        }
        void position(Shot s,double time,Vector3f out){
            if(time>=s.stop&&s.endpoint!=null)out.set(s.endpoint.x-eye.x,s.endpoint.y-eye.y,s.endpoint.z-eye.z);
            else if(s.round==CaptainRound.CABAL_MISSILE){
                boolean current=s.prior==null||time>=s.segmentTime;
                Vec3 start=current?s.segment:s.prior,velocity=current?s.velocity:s.oldVelocity;
                double dt=s.displacement(time,current);
                out.set(start.x-eye.x+velocity.x*dt,start.y-eye.y+velocity.y*dt,start.z-eye.z+velocity.z*dt);
            }else if(time<1){
                double weight=1-time;
                out.set(s.origin.x-eye.x+s.velocity.x*time+(s.visibleMuzzle.x-s.origin.x)*weight,
                        s.origin.y-eye.y+(s.velocity.y-.5*s.round.gravity*time)*time+(s.visibleMuzzle.y-s.origin.y)*weight,
                        s.origin.z-eye.z+s.velocity.z*time+(s.visibleMuzzle.z-s.origin.z)*weight);
            }else out.set(s.origin.x-eye.x+s.velocity.x*time,s.origin.y-eye.y+(s.velocity.y-.5*s.round.gravity*time)*time,
                         s.origin.z-eye.z+s.velocity.z*time);
        }
        void ribbon(Shot s,Layer layer,double age){
            double head=Math.min(s.stop,age),tail=Math.max(0,age-layer.life);
            if(head<=tail)return;
            int count=Math.max(1,(int)Math.ceil((layer.widths==null?layer.radii.length:3)*(head-tail)/layer.life));
            if(s.prior!=null)count=Math.max(count,3);
            position(s,head,previous);
            position(s,tail,point);
            if(!visible(previous.x,previous.y,previous.z,2)&&!visible(point.x,point.y,point.z,2))return;
            point.cross(previous,edge);
            if(edge.lengthSquared()<1e-12f)edge.set(right);else edge.normalize();
            float width=layer.width(age-head);
            for(int i=1;i<=count;i++){
                double time=i==count?tail:head-(head-tail)*i/count;
                position(s,time,point);
                float other=layer.width(age-time);
                cell(layer.first,-1);
                float a=lo+(hi-lo)*(float)((age-head+(head-tail)*(i-1)/count)/layer.life);
                float b=lo+(hi-lo)*(float)((age-time)/layer.life);
                color=0xff000000|((int)(255*nearLight(previous.x,previous.y,previous.z,width)*layer.brightness(age-head+(head-tail)*(i-1)/count)))*0x010101;
                strip(previous,width,a,upper);strip(previous,-width,a,bottom);
                color=0xff000000|((int)(255*nearLight(point.x,point.y,point.z,other)*layer.brightness(age-time)))*0x010101;
                strip(point,-other,b,bottom);strip(point,other,b,upper);
                previous.set(point);width=other;
            }
        }
        void strip(Vector3f v,float radius,float tx,float ty){
            vertex(v.x+edge.x*radius,v.y+edge.y*radius,v.z+edge.z*radius,tx,ty);
        }
    }
}
