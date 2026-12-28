package com.atlanticpho.destiny2mod.client.mobility;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.mobility.SparrowEntity;
import com.google.gson.Gson;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Original engine work bindings, material inputs and VM samples. MC supplies the nozzle
 * socket, boost channels and strip path. No render-frame integration or synthetic bend. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SparrowExhaust extends SimplePreparableReloadListener<SparrowExhaust.Prepared> {
    private static final Vec3 UP=new Vec3(0,1,0);
    record Mesh(float outerRadius,float[][] positions,float[][] normals,float[][] uv,int[][] triangles){}
    record Binding(String tag){}
    record Vehicle(float threshold,float powerGate,float[] socket,Binding[] bindings){}
    record Axial(float span,float bound,float density,int count,float[] scroll){}
    record Layer(int mode,Axial[] axial,float seconds,float period,float edgePower,float[] rim,float[][][] samples){
        float life(float drive){
            float x=drive*(samples.length-1);
            int i=Math.min(samples.length-2,(int)x);
            return Mth.lerp(x-i,samples[i][0][11],samples[i+1][0][11]);
        }
        void sample(float drive,float age,float[] dst){
            float x=drive*(samples.length-1),y=Math.clamp(age,0,1)*(samples[0].length-1);
            int a=Math.min(samples.length-2,(int)x),b=Math.min(samples[0].length-2,(int)y);
            var low=samples[a];var high=samples[a+1];
            for(int i=0;i<dst.length;i++)dst[i]=Mth.lerp(x-a,
                Mth.lerp(y-b,low[b][i],low[b+1][i]),Mth.lerp(y-b,high[b][i],high[b+1][i]));
        }
    }
    record Catalog(String defaultVehicle,Map<String,Vehicle> vehicles,Map<String,Layer> layers,String[] textures,Mesh mesh){}
    record Prepared(Catalog catalog,Map<ResourceLocation,NativeImage> images,int capacity){}
    static ShaderInstance shader;
    private static Catalog assets;
    private static RenderType type;
    private static int capacity;
    private static final Map<SparrowEntity,History> tracks=new IdentityHashMap<>();
    private static final float[] sample=new float[18];
    public static long plumes,strips,axialPoints,interiorSamples;
    public static int profileCount(){return assets==null?0:assets.vehicles.size();}
    public static void verifyCurves(){
        float[] result=new float[18];
        for(var layer:assets.layers.values())for(int state=0;state<layer.samples.length;state++){
            var table=layer.samples[state];
            for(int i=0;i<table.length;i++){
                layer.sample((float)state/(layer.samples.length-1),(float)i/(table.length-1),result);
                for(int j=0;j<result.length;j++)require(Math.abs(result[j]-table[i][j])<.0001f);
            }
        }
    }
    private static void require(boolean ok){if(!ok)throw new IllegalStateException("Invalid Sparrow engine asset");}
    private static void check(float[] data,int count){
        require(data.length==count);
        for(float v:data)require(Float.isFinite(v));
    }
    @Override protected Prepared prepare(ResourceManager rm,ProfilerFiller profiler){
        Map<ResourceLocation,NativeImage> images=new LinkedHashMap<>();
        try(var reader=rm.getResourceOrThrow(ResourceLocation.parse("destiny2mod:mobility/sparrow_exhaust.json")).openAsReader()){
            var c=new Gson().fromJson(reader,Catalog.class);
            require(c.vehicles.containsKey(c.defaultVehicle)&&c.textures.length==7);
            int count=0;
            for(var v:c.vehicles.values()){
                check(v.socket,3);
                require(v.socket[2]>0&&v.powerGate>=0&&v.powerGate<=1&&v.threshold>=0&&v.threshold<=1);
                int cores=0;
                for(var b:v.bindings){
                    var l=c.layers.get(b.tag);
                    require(l!=null&&l.mode>=0&&l.mode<=6&&l.seconds>0&&l.seconds<=5&&l.samples.length==9);
                    if(l.mode==0||l.mode>=4)count=Math.max(count,(int)Math.ceil(l.seconds*20)+2);
                    if(l.mode==0){cores++;require(l.period>0&&Math.abs(l.period*20-1)<1e-5);check(l.rim,3);}
                    for(var rows:l.samples){require(rows.length==49);if(l.mode>=4)require(rows[0][11]>0&&rows[0][11]<=l.seconds);for(var row:rows)check(row,18);}
                    if(l.mode>0&&l.mode<4){
                        require(l.axial.length==l.samples.length);
                        for(Axial axial:l.axial){
                            require(Float.isFinite(axial.span)&&axial.span>0&&Float.isFinite(axial.density)&&axial.density>0);
                            require(Float.isFinite(axial.bound)&&axial.bound>=0&&axial.bound==l.axial[0].bound);
                            require(axial.count==Math.clamp((int)Math.ceil(axial.bound*axial.density),1,96));
                            check(axial.scroll,49);
                        }
                    }
                }
                require(cores==1);
            }
            var m=c.mesh;
            require(Float.isFinite(m.outerRadius)&&m.outerRadius>0);
            require(m.positions.length==m.normals.length&&m.uv.length==m.positions.length);
            for(int i=0;i<m.uv.length;i++){check(m.positions[i],3);check(m.normals[i],3);check(m.uv[i],2);}
            for(var tri:m.triangles){require(tri.length==3);for(int i:tri)require(i>=0&&i<m.uv.length);}
            for(String tex:c.textures){
                var id=ResourceLocation.parse("destiny2mod:textures/mobility/native_vfx/"+tex.toLowerCase(Locale.ROOT)+".png");
                require(!images.containsKey(id));
                try(var input=rm.open(id)){images.put(id,NativeImage.read(input));}
            }
            return new Prepared(c,images,count);
        }catch(IOException|RuntimeException e){
            images.values().forEach(NativeImage::close);
            throw new IllegalStateException("Sparrow exhaust preparation",e);
        }
    }
    @Override protected void apply(Prepared p,ResourceManager rm,ProfilerFiller profiler){
        var tm=Minecraft.getInstance().getTextureManager();
        var textures=RenderStateShard.MultiTextureStateShard.builder();
        try{
            var it=p.images.entrySet().iterator();
            while(it.hasNext()){
                var row=it.next();var id=row.getKey();
                var texture=new DynamicTexture(row.getValue());it.remove();
                try{tm.register(id,texture);}
                catch(RuntimeException|Error failure){if(tm.getTexture(id,null)!=texture)texture.close();throw failure;}
                textures.add(id,true,false);
            }
        }finally{p.images.values().forEach(NativeImage::close);}
        type=RenderType.create("sparrow_engine",DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.TRIANGLES,16384,false,false,
            RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(()->shader))
                .setTextureState(textures.build()).setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL).setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false));
        tracks.clear();capacity=p.capacity;assets=p.catalog;
    }
    private record Point(Vec3 at,float yaw,float drive){
        float power(){return Math.min(1,2*drive);}
        float boost(){return Math.max(0,2*drive-1);}
    }
    private static Point nozzle(Vec3 pos,float yaw,Vehicle v,float drive){
        var socket=v.socket;
        return new Point(pos.add(0,.12+socket[1],0).add(Vec3.directionFromRotation(0,yaw).scale(socket[0]-.485)),yaw,drive);
    }
    private static final class History {
        final Vehicle vehicle;
        final Point[] ring=new Point[capacity];
        int head,size,tick,started;
        History(Vehicle vehicle){this.vehicle=vehicle;}
        Point at(int age){return ring[(head+ring.length-age)%ring.length];}
        void push(Point point,int now){
            if(size>0&&(now!=tick+1||point.at.distanceToSqr(at(0).at)>16))size=0;
            if(size==0)started=now;
            head=(head+1)%ring.length;ring[head]=point;tick=now;size=Math.min(ring.length,size+1);
        }
    }
    @SubscribeEvent public static void tick(EntityTickEvent.Post e){
        if(!(e.getEntity() instanceof SparrowEntity s)||!s.level().isClientSide||assets==null)return;
        var vehicle=assets.vehicles.get(s.collectionId().isEmpty()?assets.defaultVehicle:s.collectionId());
        if(vehicle==null||s.getPassengers().isEmpty()||s.ridePhase()!=0){tracks.remove(s);return;}
        History h=tracks.get(s);
        if(h==null||h.vehicle!=vehicle){h=new History(vehicle);tracks.put(s,h);}
        h.push(nozzle(s.position(),s.getYRot(),vehicle,s.driveOutput()),s.tickCount);
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload e){
        if(e.getLevel().isClientSide())tracks.keySet().removeIf(s->s.level()==e.getLevel());
    }
    @SubscribeEvent public static void removed(EntityLeaveLevelEvent e){
        if(e.getLevel().isClientSide&&e.getEntity() instanceof SparrowEntity s)tracks.remove(s);
    }
    static void render(SparrowEntity s,float partial,Vec3 camera,PoseStack pose,MultiBufferSource.BufferSource buffers){
        History h=tracks.get(s);
        if(h==null||h.size<2||shader==null)return;
        var now=nozzle(s.getPosition(partial),Mth.rotLerp(partial,s.yRotO,s.getYRot()),h.vehicle,Mth.lerp(partial,h.at(1).drive,h.at(0).drive));
        // MC propulsion supplies the vehicle_power input. At rest, finish only
        // previously emitted boost shells. Never extend the axis with speed.
        float power=now.power();
        for(var binding:h.vehicle.bindings){
            Layer l=assets.layers.get(binding.tag);
            shader.safeGetUniform("Mode").set(l.mode);
            if(l.mode==0)core(h,now,partial,l,pose,buffers);
            else if(l.mode>=4)wake(h,now,partial,l,camera,pose,buffers);
            else if(power>=h.vehicle.powerGate)strip(h,now,partial,l,camera,pose,buffers);
        }
    }
    private static void core(History h,Point now,float partial,Layer l,PoseStack pose,MultiBufferSource.BufferSource buffers){
        var m=assets.mesh;
        shader.safeGetUniform("Rim").set(l.rim[0],l.rim[1],l.rim[2],l.edgePower);
        for(int n=1;n<h.size;n++){
            float age=(n-1+partial)*l.period/l.seconds;
            if(age>=1)break;
            Point born=h.at(n);
            // Synchronized motor output above cruise, with unit hover on MC support.
            if(born.boost()<h.vehicle.threshold)continue;
            l.sample(born.drive,age,sample);
            shader.safeGetUniform("Polar").set(sample[3],sample[4],sample[5],sample[6]);
            shader.safeGetUniform("Falloff").set(sample[7],sample[8],sample[9],sample[10]);
            pose.pushPose();
            pose.translate(now.at.x,now.at.y,now.at.z);
            pose.mulPose(Axis.YP.rotationDegrees(180-now.yaw));
            // The calibrated opening is a radius. Convert the source mesh
            // from model units once, preserving the VM's nonuniform scale.
            float scale=h.vehicle.socket[2]/m.outerRadius;
            pose.scale(scale*sample[12],scale*sample[13],scale*sample[11]);
            pose.translate(0,0,.21027713);
            var out=buffers.getBuffer(type);
            for(var tri:m.triangles)for(int i:tri){
                var p=m.positions[i];var uv=m.uv[i];var normal=m.normals[i];
                out.addVertex(pose.last(),p[0],p[1],p[2]).setColor(sample[0],sample[1],sample[2],1f)
                    .setUv(uv[0],uv[1]).setUv1(0,0).setUv2(0,0).setNormal(pose.last(),normal[0],normal[1],normal[2]);
            }
            pose.popPose();
            NativePresentationEffects.flush(buffers,type,2,1);
            plumes++;
        }
    }
    // Geometry mode 5 expands an axis in the emitter's local transform. Neither the
    // spatial descriptor nor its extent is a time or a previous vehicle position.
    private static void strip(History h,Point now,float partial,Layer l,Vec3 camera,PoseStack pose,MultiBufferSource.BufferSource buffers){
        float level=now.drive*(l.axial.length-1);
        int power=Math.min((int)level,l.axial.length-2);
        float blend=level-power;
        Axial axial=l.axial[power],next=l.axial[power+1];
        float span=Mth.lerp(blend,axial.span,next.span);
        float phase=((h.tick-h.started+partial)/(20*l.seconds))%1;
        float x=phase*(axial.scroll.length-1);
        int index=Math.min((int)x,axial.scroll.length-2);
        float scroll=Mth.lerp(blend,Mth.lerp(x-index,axial.scroll[index],axial.scroll[index+1]),
            Mth.lerp(x-index,next.scroll[index],next.scroll[index+1]));
        Vec3 axis=Vec3.directionFromRotation(0,now.yaw).scale(-1);
        shader.safeGetUniform("Bias").set(Mth.lerp(blend,l.samples[power][0][13],l.samples[power+1][0][13]));
        VertexConsumer out=null;
        // Build 245298, mode 5, 942888..942995. Density (descriptor 34)
        // allocates against the fixed bound, never against the live span.
        float density=Mth.lerp(blend,axial.density,next.density);
        int points=Math.clamp((int)Math.ceil(axial.bound*density),1,96);
        axialPoints+=points;
        boolean plume=l.mode==2;
        // The two authored endpoints include a transparent tip. Subdivide
        // the MC mask between neighbours at the outlet diameter, preserving
        // each original i/(count-1) knot. No extra emitter state or lifetime.
        int segments=points-1;
        float diameter=2*Mth.lerp(blend,l.samples[power][0][14],l.samples[power+1][0][14]);
        int detail=plume&&segments>0&&diameter>0
                ?Math.clamp(Math.round(span/(segments*diameter)),1,96/segments):1;
        int divisions=segments*detail;
        interiorSamples+=divisions-segments;
        float intervals=Math.max(1,divisions);
        for(int n=0;n<=divisions;n++){
            float fraction=n/intervals;
            l.sample(now.drive,fraction,sample);
            sample[5]=scroll;
            if(plume){
                // Axial position and independent emitter clock feed the paired
                // turbulence maps. They are not a new particle age.
                sample[3]=fraction;
                sample[4]=phase;
            }
            double radius=sample[14];
            if(radius<=0||sample[9]<=0||sample[10]<=0)continue;
            Vec3 origin=now.at.add(axis.scale(span*fraction));
            Vec3 eye=camera.subtract(origin).normalize();
            Vec3 side=axis.cross(eye);
            if(side.lengthSqr()<1e-8)side=axis.cross(UP);
            side=side.normalize();
            Vec3 forward=eye.cross(side);
            double facing=Math.pow(Math.abs(eye.dot(axis)),2.5);
            double half=radius*Mth.lerp(facing,(double)sample[16],(double)sample[15]);
            double width=radius*sample[15];
            if(plume){
                // Follow the source radius envelope instead of narrowing it
                // a second time through the aspect term at the tip.
                width=radius+h.vehicle.socket[2]*Math.sqrt(sample[9]);
                // Overlap neighbouring masks, including their faded borders.
                // Keep the sampler's tip radius at zero.
                half=Math.min(half*1.45,Math.max(radius,span/intervals)*1.32);
                sample[10]*=.78*Math.sqrt(Math.max(0,sample[15]));
            }else if(l.mode==3){
                width+=h.vehicle.socket[2]*.65*Math.sqrt(sample[10]/Math.max(sample[10],l.samples[power][0][10]));
            }
            Vec3 across=side.scale(width);
            Vec3 start=origin.add(forward.scale(half*(sample[17]-1)));
            Vec3 end=origin.add(forward.scale(half*(sample[17]+1)));
            if(out==null)out=buffers.getBuffer(type);
            Vec3 a=start.add(across),b=start.subtract(across),c=end.add(across),d=end.subtract(across);
            vertex(out,pose,a,0,0);vertex(out,pose,b,0,1);vertex(out,pose,c,1,0);
            vertex(out,pose,c,1,0);vertex(out,pose,b,0,1);vertex(out,pose,d,1,1);
        }
        if(out!=null){NativePresentationEffects.flush(buffers,type,2,1);strips++;}
    }
    // Mode 2 is a world-space ribbon. Only these short lived births follow the
    // trail of the moving socket. Mode 5 keeps its independent local axis.
    public static long wakeSegments;
    private static void wake(History h,Point now,float partial,Layer layer,Vec3 eye,
                             PoseStack pose,MultiBufferSource.BufferSource buffers){
        VertexConsumer out=null;
        Vec3 previous=now.at;
        float previousAge=0,previousDrive=now.drive;
        double distance=0;
        for(int n=1;n<h.size;n++){
            Point birth=h.at(n);
            float age=(n-1+partial)*.05f;
            if(previousAge>=layer.seconds)break;
            // End the ribbon at the last powered socket. A coasting interval
            // cannot connect fresh births to a previous acceleration.
            if(birth.power()<h.vehicle.powerGate||previousDrive*2<h.vehicle.powerGate){
                previous=birth.at;previousAge=age;previousDrive=birth.drive;
                continue;
            }
            Vec3 axis=birth.at.subtract(previous);
            double length=axis.length();
            if(length>1e-6){
                Vec3 side=axis.cross(eye.subtract(previous));
                if(side.lengthSqr()<1.e-12)break;
                side=side.normalize();
                Vec3 tangent=axis.scale(1/length);
                // Resolve the age curve within a 50 ms server interval, including
                // short pulses which can end before the next position sample.
                    float interval=age-previousAge;
                    float active=Math.min(interval,layer.seconds-previousAge);
                    float end=interval>0?active/interval:1;
                    int pieces=Math.max(1,(int)Math.ceil(active/layer.seconds*48));
                    for(int k=0;k<pieces;k++){
                        float u=end*k/pieces,v=end*(k+1)/pieces;
                    float middle=(u+v)*.5f;
                    float drive=Mth.lerp(middle,previousDrive,birth.drive);
                    float elapsed=Mth.lerp(middle,previousAge,age);
                    float life=layer.life(drive);
                    if(elapsed>=life)continue;
                    layer.sample(drive,elapsed/life,sample);
                    if(sample[14]<=0||sample[9]<=0||sample[10]<=0)continue;
                    Vec3 center=previous.lerp(birth.at,middle);
                    float range=(float)eye.distanceTo(center);
                    float visibility=Mth.clamp(range*4-2,0,1);
                    if(layer.mode==5){
                        double facing=Math.abs(eye.subtract(center).normalize().dot(tangent));
                        visibility*=Mth.clamp((float)((.998629534754574-facing)/.00106548449475),0,1);
                        visibility*=Mth.clamp(range*.288991988f-.155968994f,0,1);
                    }
                    sample[9]*=visibility;
                    if(sample[9]<=0)continue;
                    if(out==null)out=buffers.getBuffer(type);
                    // View-facing section of a dissipating trail. The cross
                    // section follows the original particle alpha over life.
                    double radius=sample[14]*Math.sqrt(sample[9]);
                    if(layer.mode==4||layer.mode==6){
                        // Resolve the nozzle footprint in the fresh part of
                        // the trail. Keep the actual lifetime and path.
                        double remaining=Math.max(0,1-elapsed/life);
                        radius+=h.vehicle.socket[2]*remaining*Math.sqrt(sample[9]);
                    }
                    Vec3 offset=side.scale(radius);
                    Vec3 p=previous.lerp(birth.at,u),q=previous.lerp(birth.at,v);
                    Vec3 a=p.add(offset),b=p.subtract(offset),c=q.add(offset),d=q.subtract(offset);
                    float s=(float)(distance+u*length),t=(float)(distance+v*length);
                    vertex(out,pose,a,s,0);vertex(out,pose,b,s,1);vertex(out,pose,c,t,0);
                    vertex(out,pose,c,t,0);vertex(out,pose,b,s,1);vertex(out,pose,d,t,1);
                    wakeSegments++;
                }
                distance+=length;
            }
            previous=birth.at;previousAge=age;previousDrive=birth.drive;
        }
        if(out!=null)NativePresentationEffects.flush(buffers,type,2,1);
    }
    // Signed short UV attributes carry the VM's noise transform. Normal lanes
    // carry distortion, threshold and intensity, not lighting coordinates.
    private static void vertex(VertexConsumer out,PoseStack pose,Vec3 p,float u,float v){
        out.addVertex(pose.last(),(float)p.x,(float)p.y,(float)p.z)
            .setColor(sample[0],sample[1],sample[2],sample[9])
            .setUv(u,v)
            .setUv1(Math.round(sample[3]*8192),Math.round(sample[4]*8192))
            .setUv2(Math.round(sample[5]*8192),Math.round(sample[6]*8192))
            .setNormal(sample[7],sample[8],sample[10]/64);
    }
}
