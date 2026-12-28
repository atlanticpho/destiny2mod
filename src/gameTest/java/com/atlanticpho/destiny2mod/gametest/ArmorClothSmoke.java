package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.render.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.GameProfile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.Team;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Observe vertices returned to the real world player layer on independently moving client-only mannequins. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class ArmorClothSmoke {
    private static final String[][] STYLES={{"brave_titan","daring_hunter","wise_warlock"},{"techsec","techsec_hunter","techsec_warlock"}};
    private static final List<RemotePlayer> actors=new ArrayList<>();
    private static final Map<ArmorArtAssets.Art,String> watching=new IdentityHashMap<>();
    private static final Map<String,Stats> results=new TreeMap<>();
    private static final class Stats {
        int stand,move,stopped;
        float maxSeam,hemTravel;
        transient float[] initial;
    }
    private static Vec3 base;
    private static boolean finished,oldHud,oldPause;
    private static RemotePlayer camera;
    private static Entity oldCamera;
    private static int stage,age,lastCapture=-1;
    private static Path out;

    public static void surface(ArmorArtAssets.Art art,ArmorArtAssets.Batch batch,float[] vertices){
        String label=watching.get(art);
        if(label==null || age<3)return;
        var stats=results.get(label+"/"+batch.cloth());
        if(age<13){stats.initial=vertices.clone();stats.stand++;}
        if(stats.initial==null)return;
        if(age>=13&&age<43)stats.move++;
        if(age>=48)stats.stopped++;
        var cage=art.cloth().get(batch.cloth());
        for(int i=0;i<vertices.length;i+=8){
            int first=batch.cell().length==4?0:i/2;
            float row=0;
            for(int j=0;j<4;j++)row+=batch.weights()[i/2+j]*(batch.cell()[first+j]/cage.cols());
            float d=0;
            for(int k=0;k<3;k++){
                float rest=row<1e-5f?batch.vertices()[i+k]:stats.initial[i+k];
                float diff=rest-vertices[i+k];d+=diff*diff;
            }
            float pixels=(float)Math.sqrt(d)*16;
            if(row<1e-5f)stats.maxSeam=Math.max(stats.maxSeam,pixels);
            if(row>(cage.rows()-1)*.72f && age>=13&&age<43)stats.hemTravel=Math.max(stats.hemTravel,pixels);
        }
    }
    private static void group(Minecraft mc){
        var level=mc.level;
        var board=level.getScoreboard();
        var team=board.getPlayerTeam("cloth_test");
        if(team==null)team=board.addPlayerTeam("cloth_test");
        team.setNameTagVisibility(Team.Visibility.NEVER);
        boolean female=stage%2==1;
        for(int i=0;i<3;i++){
            String style=STYLES[stage/2][i];
            GuardianClass clazz=style.equals("techsec")?GuardianClass.TITAN:ArmorCatalog.get(style).clazz();
            var actor=new RemotePlayer(level,new GameProfile(UUID.randomUUID(),"ClothTest"+i));
            board.addPlayerToTeam(actor.getScoreboardName(),team);
            actor.setPos(base.x+(i-1)*1.65,base.y,base.z+4.6);
            actor.xo=actor.getX();actor.yo=actor.getY();actor.zo=actor.getZ();
            actor.setNoGravity(true);actor.setOnGround(true);
            level.addEntity(actor);actors.add(actor);
            actor.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),clazz);
            var random=new Random(17);
            for(var slot:ArmorSlot.values()){
                var stack=style.startsWith("techsec")?ArmorItems.create(slot,3,clazz,ArmorArchetype.GUNNER,100,random):ArmorItems.create(style,slot,1,100,random);
                stack.set(ModDataComponents.ARMOR_FEMALE.get(),female);
                ArmorEquipment.set(actor,slot,stack);
                var art=ArmorPlayerLayer.art(actor,ArmorPlayerLayer.visibleStack(actor,slot));
                if(art==null)throw new IllegalStateException("Missing "+style+" "+slot);
                String label=style+"/"+(female?"female":"male");
                if(!art.cloth().isEmpty()){
                    watching.put(art,label);
                    for(var cage:art.cloth().values())results.put(label+"/"+cage.id(),new Stats());
                }
            }
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event)throws Exception{
        if(!Boolean.getBoolean("destiny2mod.armorClothSmoke")||finished)return;
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||mc.getOverlay()!=null||mc.player.tickCount<35)return;
        if(base==null){
            out=mc.gameDirectory.toPath().resolve("armor-cloth-evidence");Files.createDirectories(out);
            base=mc.player.position().add(0,15,0);
            oldCamera=mc.getCameraEntity();oldHud=mc.options.hideGui;oldPause=mc.options.pauseOnLostFocus;
            camera=new RemotePlayer(mc.level,new GameProfile(UUID.randomUUID(),"ClothCamera"));
            camera.setPos(base.x,base.y-.64,base.z);
            camera.xo=camera.getX();camera.yo=camera.getY();camera.zo=camera.getZ();
            mc.options.hideGui=true;mc.options.pauseOnLostFocus=false;mc.setScreen(null);mc.setCameraEntity(camera);
        }
        if(age==0)group(mc);
        if(age==65){
            for(var actor:actors)mc.level.removeEntity(actor.getId(),Entity.RemovalReason.DISCARDED);
            watching.clear();actors.clear();stage++;age=0;lastCapture=-1;
            if(stage==4){
                finished=true;
                Files.writeString(out.resolve("surface-motion.json"),new GsonBuilder().setPrettyPrinting().create().toJson(results));
                boolean passed=results.size()==22 && results.values().stream().allMatch(s->s.stand>0&&s.move>0&&s.stopped>0&&s.maxSeam<.002f&&s.hemTravel>.02f&&Float.isFinite(s.hemTravel));
                Destiny2Mod.LOGGER.info("World cloth surfaces: {} panels, passed={}",results.size(),passed);
                mc.setCameraEntity(oldCamera);mc.options.hideGui=oldHud;mc.options.pauseOnLostFocus=oldPause;mc.stop();
            }
            return;
        }
        int t=Math.clamp(age-12,0,27);
        for(int i=0;i<actors.size();i++){
            var p=actors.get(i);
            double x=base.x+(i-1)*1.65+.42*Math.sin(t*Math.PI/13.5);
            double z=base.z+4.6-.75*Math.sin(t*Math.PI/27);
            p.setPos(x,base.y,z);p.setOnGround(true);
            float yaw=25+Math.min(t,16)*7;
            p.setYRot(yaw);p.setYHeadRot(yaw);p.setYBodyRot(yaw);
            p.walkAnimation.update(t>0&&t<27?.9f:0,.65f);
        }
        age++;
    }
    @SubscribeEvent public static void capture(RenderFrameEvent.Post e)throws Exception{
        if(out==null||finished||age<5||age>57||age%4!=1||age==lastCapture)return;
        lastCapture=age;
        var mc=Minecraft.getInstance();
        try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            pixels.writeToFile(out.resolve("group-"+stage+"-"+String.format(Locale.ROOT,"%02d",age)+".png"));
        }
    }
}
