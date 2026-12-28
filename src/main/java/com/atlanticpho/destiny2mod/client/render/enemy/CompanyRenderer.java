package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.enemy.fallen.*;
import com.atlanticpho.destiny2mod.enemy.cabal.*;
import com.atlanticpho.destiny2mod.enemy.skiff.*;
import com.atlanticpho.destiny2mod.enemy.walker.*;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import org.joml.Matrix4f;
import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
import static com.atlanticpho.destiny2mod.client.render.enemy.CaptainMeshRenderer.Part;

/** Original sampled skin matrices. Only material and attachment state varies between passes. */
final class CompanyRenderer<T extends Entity> extends EntityRenderer<T> {
    // The mesh and shot consumers address source bones. Store only their union per
    // frame and a single source-bone -> row table for the entire clip.
    private record Track(int frames,int stride,float[] data,int[] rows){
        private static final com.atlanticpho.destiny2mod.resource.manager.PreparedContent<Track> CONTENT=
                new com.atlanticpho.destiny2mod.resource.manager.PreparedContent<>();

        static Track read(ResourceManager resources,String family,String key,BitSet palette)throws IOException{
            var id=CaptainMesh.resource("enemy/"+family+"/"+key+".pose.gz");
            var source=resources.getResourceOrThrow(id);
            if(com.atlanticpho.destiny2mod.client.render.ModelBlocks.installed(source))
                return CONTENT.resolve(id+":"+palette,()->decode(source.open(),key,palette));
            return decode(source.open(),key,palette);
        }

        private static Track decode(InputStream stream,String key,BitSet palette)throws IOException{
            try(stream;var in=new DataInputStream(new BufferedInputStream(new GZIPInputStream(stream)))){
                int frames=in.readInt(),bones=in.readInt();
                if(frames<1||frames>2000||bones<1||bones>512||frames*bones>262144)throw new IOException(key);
                if(palette.isEmpty()||palette.length()>bones)throw new IOException(key);
                int stride=palette.cardinality()*12;
                int[] rows=new int[bones];
                float[] data=new float[frames*stride];
                int offset=0;
                for(int j=palette.nextSetBit(0);j>=0;j=palette.nextSetBit(j+1)){
                    rows[j]=offset;
                    offset+=12;
                }
                for(int frame=0,index=0;frame<frames;frame++){
                    int cursor=0;
                    for(int start=palette.nextSetBit(0);start>=0;start=palette.nextSetBit(cursor)){
                        if(cursor<start)in.skipNBytes((start-cursor)*48L);
                        cursor=palette.nextClearBit(start);
                        int end=index+(cursor-start)*12;
                        while(index<end)data[index++]=in.readFloat();
                    }
                    if(cursor<bones)in.skipNBytes((bones-cursor)*48L);
                }
                return new Track(frames,stride,data,rows);
            }
        }
    }
    private record Section(String slot,Part part,int leg){}
    record Skin(Map<String,Track> tracks,Section[] sections,ResourceLocation texture,float origin){
        void request(Set<Part> demand){for(var section:sections)demand.add(section.part);}
    }
    static String key(Entity e){
        if(e instanceof CabalEntity c)return c.profile.key();
        if(e instanceof FallenUnitEntity u)return u.kind.key();
        if(e instanceof FallenSkiffEntity)return "skiff";
        if(e instanceof FallenWalkerEntity)return e.getType()==FallenRegistry.SCORN.get()?"scorn_walker":"walker";
        return null;
    }
    static Map<String,Skin> prepare(ResourceManager resources,Map<String,Part> parts,Map<ResourceLocation,CaptainTexture> textures)throws IOException{
        var skins=new HashMap<String,Skin>();
        java.util.function.Function<ResourceLocation,CaptainTexture> createTexture=k->new CaptainTexture(k,resources);
        var banks=new HashMap<String,Track>();
        var units=new HashMap<String,FallenUnitEntity.Kind>();
        for(var kind:FallenRegistry.UNITS.keySet())units.put(kind.key(),kind);
        var rounds=CaptainRound.values();
        for(String family:List.of("company","cabal"))try(var reader=resources.openAsReader(CaptainMesh.resource("enemy/"+family+"/catalog.json"))){
            banks.clear();
            var geometry=new HashMap<String,CaptainMesh>();
            String folder=family.equals("company")?"textures/entity/fallen/company/":"textures/entity/cabal/";
            var catalogue=JsonParser.parseReader(reader).getAsJsonObject();
            var required=new HashMap<String,BitSet>();
            // Keep precisely the types selected by key() and the walker wreck phase.
            Iterable<String> keys;
            if(family.equals("company")){
                var company=new ArrayList<>(units.keySet());
                company.add("skiff");company.add("walker");company.add("scorn_walker");company.add("wreck");
                keys=company;
            }else keys=CabalRegistry.ALL.keySet();
            for(var key:keys){
                var def=catalogue.getAsJsonObject(key);
                var clips=def.getAsJsonObject("tracks");
                var palette=new BitSet();
                var sections=new ArrayList<Section>();
                ResourceLocation base=null;
                for(var s:def.getAsJsonObject("parts").entrySet()){
                    var fields=s.getValue().getAsJsonArray();
                    String name=fields.get(0).getAsString(),slot=s.getKey();
                    var texture=CaptainMesh.resource(folder+fields.get(1).getAsString()+".png");
                    String material=family+"/"+name+"/"+texture;
                    var mesh=geometry.get(name);
                    if(mesh==null){
                        mesh=CaptainMesh.prepare(family,name,texture,resources,512);
                        geometry.put(name,mesh);
                    }
                    var part=parts.get(material);
                    if(part==null){
                        part=new Part(mesh,texture,textures.computeIfAbsent(texture,createTexture));
                        parts.put(material,part);
                    }
                    for(int i=0;i<mesh.pairs.length;i+=2)palette.set(mesh.pairs[i]);
                    if(slot.equals("body"))base=texture;
                    sections.add(new Section(slot,part,slot.startsWith("leg")?1<<Integer.parseInt(slot.substring(3)):0));
                }
                for(var id:clips.entrySet())required.computeIfAbsent(id.getValue().getAsString(),k->new BitSet()).or(palette);
                // visiblePort also samples sockets that need not be weighted by any part.
                var kind=units.get(key);
                if(kind!=null&&clips.has("attack")){
                    var idle=required.get(clips.get("idle").getAsString());
                    var attack=required.get(clips.get("attack").getAsString());
                    for(var round:rounds){
                        var socket=CompanySockets.port(kind,round);
                        if(socket!=null){idle.set(socket.bone());attack.set(socket.bone());}
                    }
                }
                skins.put(key,new Skin(new HashMap<>(),sections.toArray(Section[]::new),Objects.requireNonNull(base),def.get("origin").getAsFloat()));
            }
            // Shared clips can have different mesh and socket consumers across ranks.
            for(var entry:required.entrySet())
                banks.put(entry.getKey(),Track.read(resources,family,entry.getKey(),entry.getValue()));
            for(var key:keys){
                var tracks=skins.get(key).tracks;
                for(var t:catalogue.getAsJsonObject(key).getAsJsonObject("tracks").entrySet())
                    tracks.put(t.getKey(),banks.get(t.getValue().getAsString()));
            }
        }
        return skins;
    }
    // Sample the active palette once, on the first visible frame of a shot.
    static net.minecraft.world.phys.Vec3 visiblePort(FallenUnitEntity u,CaptainRound round,float partial){
        var s=CompanySockets.port(u.kind,round);
        if(s==null)return null;
        var skin=CaptainMeshRenderer.skin(u.kind.key());
        var track=skin.tracks.get("attack");
        int frame=(int)((u.shotAge()+partial)*1.5f);
        if(frame<0||frame>=track.frames){
            track=skin.tracks.get("idle");
            frame=(int)((u.tickCount+partial)*1.5f)%track.frames;
        }
        var point=new net.minecraft.world.phys.Vec3(s.x(),s.y(),s.z());
        if(u.kind.role==FallenUnitEntity.Role.TURRET)
            point=point.add(0,-u.pivot(),0).xRot(u.getXRot()*Mth.DEG_TO_RAD).add(0,u.pivot(),0);
        int i=frame*track.stride+track.rows[s.bone()];
        float[] v=track.data;
        double x=point.x,y=point.y,z=point.z;
        var local=new net.minecraft.world.phys.Vec3(
            -(v[i]*x+v[i+1]*y+v[i+2]*z+v[i+3]),
            v[i+4]*x+v[i+5]*y+v[i+6]*z+v[i+7]+skin.origin,
            -(v[i+8]*x+v[i+9]*y+v[i+10]*z+v[i+11]));
        return u.getPosition(partial).add(local.scale(u.getScale())
                .yRot(-Mth.rotLerp(partial,u.yBodyRotO,u.yBodyRot)*Mth.DEG_TO_RAD));
    }

    static int brigLight(FallenUnitEntity unit,int packed){
        // A loaded exterior can cross a section whose sky nibble has not arrived yet.
        // Never add block light or force brightness under a roof or in a skyless dimension.
        if(LightTexture.sky(packed)==15||!unit.level().dimensionType().hasSkyLight())return packed;
        var level=unit.level();
        var pos=net.minecraft.core.BlockPos.containing(unit.getX(),unit.getEyeY(),unit.getZ());
        if(level.hasChunkAt(pos)&&level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                pos.getX(),pos.getZ())<=pos.getY())return LightTexture.pack(LightTexture.block(packed),15);
        return packed;
    }
    private final float[] rows=new float[CaptainMesh.MAX_BONES*12];
    private final Matrix4f joint=new Matrix4f(),world=new Matrix4f();
    CompanyRenderer(EntityRendererProvider.Context ctx){super(ctx);}
    @Override public ResourceLocation getTextureLocation(T e){return CaptainMeshRenderer.skin(key(e)).texture;}
    @Override public boolean shouldRender(T e,Frustum frustum,double x,double y,double z){
        return e.shouldRender(x,y,z)&&(e.noCulling||frustum.isVisible(e.getBoundingBoxForCulling().inflate(e instanceof FallenSkiffEntity?14:e.getBbWidth())));
    }
    @Override public void render(T e,float yaw,float partial,PoseStack stack,MultiBufferSource buffers,int light){
        super.render(e,yaw,partial,stack,buffers,light);
        var mc=Minecraft.getInstance();
        boolean outline=e.isInvisible()&&mc.shouldEntityAppearGlowing(e);
        if(e.isInvisible()&&!outline)return;
        var walker=e instanceof FallenWalkerEntity w?w:null;
        var unit=e instanceof FallenUnitEntity u?u:null;
        if(unit!=null&&unit.kind.role==FallenUnitEntity.Role.BRIG)light=brigLight(unit,light);
        boolean wreck=walker!=null&&walker.getPhase()==WalkerLifecycle.Phase.WRECK;
        var skin=CaptainMeshRenderer.skin(wreck?"wreck":key(e));
        var track=skin.tracks.get("idle");
        float tick=e.tickCount+partial;
        boolean loop=true;
        var cabal=e instanceof CabalEntity c?c:null;
        if(cabal!=null){
            float age=cabal.actionAge(partial);
            String role=cabal.track();
            var current=skin.tracks.get(role);
            if(current==null&&role.equals("flinch"))current=skin.tracks.get("surprise_front");
            if(cabal.profile.kind()==CabalRegistry.Kind.DROP_POD){
                if(age<0||current==null)return;
                track=current;tick=age;loop=false;
                if(!outline&&!com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active())CaptainShotEffects.pod(cabal);
            }else if(cabal.shieldDown()||cabal.deployed()){
                track=current;tick=Math.max(0,age);
            }else if(cabal.ward.active()==FallenWard.STUN||cabal.ward.active()==FallenWard.BARRIER&&!cabal.phaseShield()){
                track=skin.tracks.getOrDefault("brace",skin.tracks.getOrDefault("surprise_front",track));loop=false;
            }else if(current!=null&&age>=0&&age*1.5f<current.frames){
                track=current;tick=age;loop=false;
            }else if(cabal.profile.kind()==CabalRegistry.Kind.PHALANX){
                // C0E8 sweeps the shield sideways after its raised start. The
                // portable guard holds that start until a real action arrives.
                tick=0;loop=false;
            }else if(!e.onGround())track=skin.tracks.getOrDefault("airborne",track);
            else if(cabal.walkAnimation.isMoving())track=skin.tracks.getOrDefault("move",track);
        }else if(unit!=null){
            var attack=skin.tracks.get("attack");
            float age=unit.shotAge()+partial;
            float evade=unit.evadeAge()+partial;
            var special=unit.specialTrack();
            if(special!=null&&unit.isAlive()){
                track=skin.tracks.get(special);
                tick=unit.specialAge()+partial;
                loop=false;
            }else if(evade>=0&&evade<32){
                track=skin.tracks.get(unit.evadeLeft()?"evade_left":"evade_right");
                tick=evade;loop=false;
            }else if(attack!=null&&age>=0&&age*1.5f<attack.frames){track=attack;tick=age;loop=false;}
        }else if(e instanceof FallenSkiffEntity skiff){
            float age=skiff.getPhaseAge(partial);
            if(skiff.infantry()&&age>=SkiffFlightPlan.DOORS_OPEN){
                boolean close=age>=SkiffFlightPlan.LAST_EXIT;
                track=skin.tracks.get(close?"close":"drop");
                tick=age-(close?SkiffFlightPlan.LAST_EXIT:SkiffFlightPlan.DOORS_OPEN);
                loop=false;
            }
        }else if(walker!=null&&!wreck){
            String action=switch(walker.getPhase()){
                case CARRIED -> walker.exitAge(partial)>=0?"exit":"seat";
                case FALLING -> "air";
                case DYING -> "death";
                case LANDING -> "land";
                case COLLAPSING -> "collapse";
                case EXPOSED -> "exposed";
                case RECOVERING -> "recover";
                default -> switch(walker.getWalkerAction()){
                    case MOVE_FRONT -> "move";
                    case MOVE_BACK -> "back";
                    case MOVE_LEFT -> "left";
                    case MOVE_RIGHT -> "right";
                    case TURN_LEFT -> "turn_l";
                    case TURN_RIGHT -> "turn_r";
                    case FIRE_ENTER -> "fire_in";
                    case FIRE_LOOP -> "fire_hold";
                    case FIRE_EXIT -> "fire_out";
                    case SPAWN_SHANK_ENTER -> "spawn_in";
                    case SPAWN_SHANK_LOOP -> "spawn_hold";
                    case SPAWN_SHANK_EXIT -> "spawn_out";
                    case EMP -> "emp";
                    case AIRBORNE -> "air";
                    default -> "idle";
                };
            };
            track=skin.tracks.get(action);tick=walker.getAnimationElapsedTicks()+partial;
            if(action.equals("exit"))tick=walker.exitAge(partial);
            loop=switch(action){
                case "idle","move","back","left","right","turn_l","turn_r","exposed","fire_hold","air" -> true;
                default -> false;
            };
        }
        int frame=Math.max(0,(int)(tick*1.5f));
        int base=(loop?frame%track.frames:Math.min(frame,track.frames-1))*track.stride;
        var v=track.data;
        int overlay=e instanceof LivingEntity living?LivingEntityRenderer.getOverlayCoords(living,0):OverlayTexture.NO_OVERLAY;
        stack.pushPose();
        float body=e instanceof LivingEntity living?Mth.rotLerp(partial,living.yBodyRotO,living.yBodyRot):Mth.rotLerp(partial,e.yRotO,e.getYRot());
        if(e instanceof LivingEntity living){float scale=living.getScale();stack.scale(scale,scale,scale);}
        else if(e instanceof FallenSkiffEntity){
            float scale=FallenSkiffEntity.MODEL_SCALE;
            stack.scale(scale,scale,scale);
        }
        boolean tank=cabal!=null&&cabal.profile.kind()==CabalRegistry.Kind.GOLIATH;
        if(cabal!=null&&cabal.profile.kind()==CabalRegistry.Kind.DROP_POD)stack.translate(0,cabal.descentOffset(partial),0);
        if(tank)body=Mth.rotLerp(partial,e.yRotO,e.getYRot());
        stack.translate(0,skin.origin,0);
        stack.mulPose(Axis.YP.rotationDegrees(180-body));
        var pose=stack.last().pose();
        for(var section:skin.sections){
            if(walker!=null&&(section.leg&walker.getBrokenLegMask())!=0)continue;
            if(cabal!=null&&switch(section.slot){
                case "weaponR" -> cabal.gun()!=0;
                case "alt1" -> cabal.gun()!=1;
                case "alt2" -> cabal.gun()!=2;
                default -> false;
            })continue;
            if(section.slot.equals("plate")&&unit!=null&&unit.exposed())continue;
            boolean glow=section.slot.equals("light")||section.slot.startsWith("light_");
            if(glow&&(outline||com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active()))continue;
            var part=section.part;
            var pairs=part.mesh.pairs;
            for(int j=0;j<pairs.length;j+=2){
                int bone=pairs[j],i=base+track.rows[bone];
                joint.set(v[i],v[i+4],v[i+8],0,v[i+1],v[i+5],v[i+9],0,v[i+2],v[i+6],v[i+10],0,v[i+3],v[i+7],v[i+11],1);
                // Goliath has 43 source joints followed by the draw groups. Yaw drives
                // the cradle, bolt, guard and barrel around its own offset pivot.
                if(tank&&bone>=56&&bone<=60){
                    float head=Mth.rotLerp(partial,cabal.yHeadRotO,cabal.getYHeadRot());
                    joint.translate(0,3.84f,1.94f).rotateY((body-head)*Mth.DEG_TO_RAD).translate(0,-3.84f,-1.94f);
                    if(bone>=57)joint.translate(0,4.22f,1.25f).rotateX(-cabal.getXRot()*Mth.DEG_TO_RAD).translate(0,-4.22f,-1.25f);
                }
                if(walker!=null&&(section.slot.equals("turret")||section.slot.equals("barrel"))){
                    joint.translate(.019f,2.56f,.21f).rotateY(-walker.getTurretYaw(partial)*Mth.DEG_TO_RAD).translate(-.019f,-2.56f,-.21f);
                    if(section.slot.equals("barrel"))
                        joint.translate(-.025f,3.075f,-.244f).rotateX(-walker.getTurretPitch(partial)*Mth.DEG_TO_RAD).translate(.025f,-3.075f,.244f);
                }
                if(unit!=null&&unit.kind.role==FallenUnitEntity.Role.TURRET&&bone>=2&&bone!=15){
                    float pivot=unit.pivot();
                    joint.translate(0,pivot,0).rotateX(-unit.getXRot()*Mth.DEG_TO_RAD).translate(0,-pivot,0);
                }
                CaptainMesh.store(rows,j*6,pose.mul(joint,world));
            }
            int packed=glow||walker!=null&&section.slot.equals("core")&&walker.isCoreExposed()?LightTexture.FULL_BRIGHT:light;
            CaptainMeshRenderer.submit(part,rows,buffers,packed,overlay,false,outline);
            if(walker!=null&&section.slot.equals("core")&&walker.isCoreExposed()&&!outline){
                stack.pushPose();
                stack.mulPose(joint);
                WalkerEffectsLayer.discharge(stack,buffers,walker,partial,"core_drum__1",4);
                WalkerEffectsLayer.discharge(stack,buffers,walker,partial,"core_drum_1",-4);
                stack.popPose();
            }
        }
        stack.popPose();
        if(cabal!=null)CaptainShotEffects.ward(cabal,cabal.ward);
        if(unit!=null)CaptainShotEffects.ward(unit,unit.ward);
        if(walker!=null&&!wreck)WalkerRenderer.warnings(walker,partial,stack,buffers);
    }
}