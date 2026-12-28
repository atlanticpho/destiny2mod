package com.atlanticpho.destiny2mod.enemy.cabal;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.world.quarry.CabalPosts;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import static com.atlanticpho.destiny2mod.enemy.cabal.CabalDuty.Role.*;

/** Fresh seed 20261219, vanilla noise overworld. No direct structure or defender placement. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class QuarryDefenseSmoke {
    static final boolean enabled=Boolean.getBoolean("destiny2mod.quarryDefenseSmoke");
    static final int X=872,Z=1016;
    static volatile boolean ready,done;
    static volatile String capture;
    static int startup,age,wait,turn,idle=740;
    static BlockPos center;
    static final CabalPosts[] sectors=new CabalPosts[5];
    static final Set<UUID> patrol=new HashSet<>(),firing=new HashSet<>(),seen=new HashSet<>(),landed=new HashSet<>();
    static final Map<UUID,Vec3> initial=new HashMap<>();
    static final Map<UUID,Integer> arrivals=new HashMap<>();
    static final Set<Integer> turns=new HashSet<>();
    static final Set<String> flights=new HashSet<>();
    static final List<String> errors=new ArrayList<>();
    static final int[][] boxes={{80,-2,-40},{55,-17,-33},{16,-22,-53},{-54,-12,-47},{-71,-35,-16},{-25,-22,50},{56,-11,48}};
    static void log(String msg){Destiny2Mod.LOGGER.info("[MineQA] {}",msg);}
    static void check(boolean ok,String msg){if(!ok){errors.add(msg);log("FAIL "+msg);}}
    static BlockPos at(int x,int y,int z){
        return center.offset(switch(turn){case 1->-z;case 2->-x;case 3->z;default->x;},y,
                switch(turn){case 1->x;case 2->-z;case 3->-x;default->z;});
    }
    @SubscribeEvent public static void client(ClientTickEvent.Post e){
        if(!enabled)return;
        var m=Minecraft.getInstance();
        m.options.pauseOnLostFocus=false;m.noRender=false;
        if(m.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){m.screen.onClose();return;}
        if(done||++startup>10800){m.stop();return;}
        if(!ready&&startup%100==1)log("startup "+startup+" screen="+m.screen);
        if(m.player==null||m.level==null||m.getSingleplayerServer()==null)return;
        m.options.hideGui=true;
        if(!ready){log("client ready");m.options.fov().set(70);m.options.setCameraType(CameraType.FIRST_PERSON);ready=true;}
        String shot=capture;
        if(shot!=null){
            capture=null;
            Screenshot.grab(m.gameDirectory,shot+".png",m.getMainRenderTarget(),msg->log("capture "+shot));
        }
    }
    static void look(ServerPlayer p,int x,int y,int z,int u,int h,int v){
        var a=Vec3.atBottomCenterOf(at(x,y,z));var b=Vec3.atCenterOf(at(u,h,v));
        var d=b.subtract(a.add(0,p.getEyeHeight(),0));
        p.teleportTo(p.serverLevel(),a.x,a.y,a.z,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),
                (float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));
        p.getAbilities().mayfly=true;p.getAbilities().flying=true;p.onUpdateAbilities();
        p.setDeltaMovement(Vec3.ZERO);
    }
    static void inspect(ServerLevel l){
        int total=0;
        for(int i=0;i<boxes.length;i++){
            var a=boxes[i];var pos=at(a[0],a[1],a[2]);
            String tier=i==0?"field":i%2==1?"station":"outpost";
            int access=0;
            for(var side:Direction.Plane.HORIZONTAL)if(l.noCollision(new AABB(pos.relative(side)).expandTowards(0,1,0))
                    &&l.getBlockState(pos.relative(side).below()).isFaceSturdy(l,pos.relative(side).below(),Direction.UP))access++;
            boolean ok=access>=2&&l.getBlockEntity(pos) instanceof ChestBlockEntity chest&&chest.getLootTable()!=null
                    &&chest.getLootTable().location().getPath().equals("chests/cabal_"+tier)
                    &&l.getBlockState(pos.above()).isAir()&&l.getBlockState(pos.below()).isFaceSturdy(l,pos.below(),Direction.UP);
            if(ok)total++;
            log("box "+(i+1)+" "+pos+" "+tier+" access="+access+" clear+support+table="+ok);
        }
        check(total==7,"chests="+total);
        for(int x=-47;x<=-45;x++)for(int j=0;j<5;j++){
            var pos=at(x,-32+j,-8-j);var block=l.getBlockState(pos);
            check(block.is(Blocks.POLISHED_ANDESITE_STAIRS)&&block.getValue(StairBlock.FACING)==Rotation.values()[turn].rotate(Direction.NORTH)
                    &&l.noCollision(new AABB(pos.above()).expandTowards(0,3,0)),"stairs "+pos);
        }
        for(int x=-47;x<=-45;x++){
            var actor=EntityType.VILLAGER.create(l);
            actor.setPos(Vec3.atBottomCenterOf(at(x,-32,-7)));
            var delta=Vec3.atLowerCornerOf(at(0,0,-1).subtract(center)).scale(.1);
            for(int i=0;i<64;i++){actor.setOnGround(true);actor.move(MoverType.SELF,delta.add(0,-.1,0));}
            var top=actor.position();
            for(int i=0;i<64;i++){actor.setOnGround(true);actor.move(MoverType.SELF,delta.scale(-1).add(0,-.55,0));}
            log("stair "+x+" top="+top+" return="+actor.position());
            check(top.distanceTo(Vec3.atBottomCenterOf(at(x,-27,-13)))<.7&&actor.position().distanceTo(Vec3.atBottomCenterOf(at(x,-32,-7)))<.7,"round trip "+x);
        }
    }
    static List<CabalEntity> members(ServerLevel l,int i,CabalDuty.Role role){
        return l.getEntitiesOfClass(CabalEntity.class,new AABB(center).inflate(130),
                m->m.duty!=null&&m.duty.site.equals(sectors[i].watchId())&&m.duty.role==role);
    }
    static void audit(ServerLevel l){
        int g=0,t=0,r=0;
        for(int i=0;i<5;i++){
            var guards=members(l,i,GUARD);var guns=members(l,i,GUN);var scouts=members(l,i,PATROL);
            log("sector "+i+" guards="+guards.size()+" guns="+guns.size()+" patrol="+scouts.size()+" posts="+sectors[i].posts());
            g+=guards.size();t+=guns.size();r+=scouts.size();
            for(var gun:guns)check(sectors[i].guns().contains(gun.blockPosition()),"gun moved "+gun.position());
        }
        check(g==35&&t==4&&r==15,"deployment "+g+" "+t+" "+r);
    }
    static void combat(ServerPlayer p,int i,int x,int y,int z,int a,int b,int c){
        p.setGameMode(GameType.SURVIVAL);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,1800,5,false,false));
        look(p,x,y,z,a,b,c);
        var l=p.serverLevel();
        var units=members(l,i,GUARD);
        if(!units.isEmpty()){
            var m=units.stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElseThrow();
            log("attack sector="+i+" tick="+age+" hit="+m.hurt(l.damageSources().playerAttack(p),1));
        }
    }
    static void tick(ServerPlayer p,ServerLevel l){
        var d=CabalDefense.get(l);
        if(center==null){
            if(wait++==0){
                if(l.getSeed()!=20261219)throw new IllegalStateException("Bad test seed");
                p.setGameMode(GameType.CREATIVE);
                p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                p.getAbilities().mayfly=true;p.getAbilities().flying=true;p.onUpdateAbilities();
                p.teleportTo(l,X+.5,275,Z+.5,0,60);
            }
            for(var s:d.loaded.values())if(s.sector()!=null&&BlockPos.of(s.site().id().getMostSignificantBits()).getX()==X)
                sectors[s.sector().index()]=s;
            if(wait%100==0)log("waiting for natural mine "+wait+" loaded="+d.loaded.size()+" pos="+p.position());
            if(wait>900)throw new IllegalStateException("No natural mine");
            if(Arrays.asList(sectors).contains(null)||wait<80)return;
            for(int[] q:boxes)if(!l.isPositionEntityTicking(new BlockPos(X+q[0],60,Z+q[2])))return;
            center=BlockPos.of(sectors[0].site().id().getMostSignificantBits());turn=sectors[0].sector().turn();
            log("natural mine "+center+" rotation="+turn+" difficulty="+l.getDifficulty()+" spawning="+l.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING));
            inspect(l);
        }
        if(idle==740)log("starting idle patrol sample");
        if(--idle>0){
            if(idle==730)look(p,69,3,-51,64,-13,-39);
            if(idle==650)look(p,-26,-4,-66,-40,-19,-47);
            if(idle==585)look(p,-39,-23,-16,-48,-30,-9);
            if(idle==520)look(p,19,-6,52,42,-20,46);
            if(idle==450)look(p,-24,76,35,2,-13,0);
            if(idle==370)capture="00-view";
            for(int i:new int[]{0,2,4})for(var m:members(l,i,PATROL)){
                var first=initial.computeIfAbsent(m.getUUID(),k->m.position());
                if(first.distanceTo(m.position())>3)patrol.add(m.getUUID());
                if(idle%20==0&&m.duty.save().getInt("Direction")==-1&&turns.add(i))log("patrol reversed sector="+i+" remaining="+idle);
            }
            return;
        }
        age++;
        if(age%20==0)log("time "+age+" patrolMoved="+patrol.size()+" landed="+landed.size()+" health="+p.getHealth());
        for(int i=0;i<5;i++){
            for(var m:members(l,i,PATROL)){
                var first=initial.computeIfAbsent(m.getUUID(),k->m.position());
                if(first.distanceTo(m.position())>3)patrol.add(m.getUUID());
                if(age%20==0&&m.duty.save().getInt("Direction")==-1&&turns.add(i))log("patrol reversed sector="+i+" tick="+age);
            }
            for(var m:members(l,i,GUN))if(m.track().startsWith("fire")&&firing.add(m.getUUID()))log("gun fired sector="+i+" pos="+m.position());
            for(var m:members(l,i,CARRIER))if(seen.add(m.getUUID())){
                log("carrier "+i+" "+m.profile.kind()+" at="+m.position()+" tick="+age);
                flights.add(i+" "+m.profile.kind());
                arrivals.put(m.getUUID(),age);
            }
            for(var m:members(l,i,RELIEF))if(!m.duty.descending&&m.onGround()&&l.noCollision(m,m.getBoundingBox())&&landed.add(m.getUUID()))
                log("landed "+i+" "+m.profile.kind()+" "+m.position()+" tick="+age);
        }
        if(age>=320)p.setDeltaMovement(Vec3.ZERO);
        switch(age){
            case 1->look(p,69,3,-51,64,-13,-39);
            case 65->capture="01-east";
            case 75->look(p,-26,-4,-66,-40,-19,-47);
            case 120->capture="02-north";
            case 130->look(p,-48,-27,-3,-46,-30,-10);
            case 176->capture="03-stairs";
            case 185->look(p,-64,-30,-20,-71,-35,-16);
            case 224->capture="04-cache";
            case 235->look(p,19,-6,52,42,-20,46);
            case 285->capture="05-south";
            case 320->{audit(l);log("patrol moved so far="+patrol.size());combat(p,1,19,-13,-58,34,-5,-47);}
            case 445->look(p,10,4,-74,34,-7,-47);
            case 468->capture="06-ship";
            case 475->look(p,17,-14,-50,34,-18,-47);
            case 493->capture="07-disembark";
            case 535->combat(p,2,-28,-14,-48,-12,-19,-54);
            case 661->look(p,-25,-14,-59,-12,-19,-54);
            case 674->capture="08-north-pod";
            case 740->combat(p,4,-27,-13,46,-12,-19,54);
            case 865->look(p,-23,-13,58,-12,-19,54);
            case 877->capture="09-south-pod";
            case 942->capture="10-south-relief";
            case 965->combat(p,0,76,-3,-29,63,-11,-36);
            case 1035->capture="11-gun";
            case 1080->look(p,-46,-12,42,-53,-16,33);
            case 1140->capture="12-west-gun";
            case 1175->look(p,46,-12,44,53,-16,35);
            case 1240->capture="13-east-gun";
            case 1280->{
                log("flights="+flights+" carriers="+seen.size()+" landed="+landed.size()+" guns fired="+firing.size()+" patrol moved="+patrol.size());
                check(seen.size()==3&&flights.size()==3&&landed.size()==10,"delivery");
                check(firing.size()==4,"turret fire "+firing.size());
                check(patrol.size()==15&&turns.size()==3,"scout mobility "+turns);
                for(int i=0;i<5;i++){
                    var watch=d.watches.get(sectors[i].watchId());
                    log("final "+i+" waves="+(watch==null?-1:watch.waves)+" scouts="+members(l,i,PATROL).stream().map(m->m.position().toString()).toList());
                    check(watch!=null&&watch.waves==sectors[i].waves(),"waves "+i);
                }
                log("result "+(errors.isEmpty()?"PASS":errors));done=true;
            }
        }
    }
    @SubscribeEvent public static void server(ServerTickEvent.Post e){
        if(!enabled||!ready||done)return;
        var l=e.getServer().overworld();
        if(l.players().isEmpty())return;
        try{tick(l.players().getFirst(),l);}
        catch(Throwable ex){Destiny2Mod.LOGGER.error("[MineQA] failed",ex);done=true;}
    }
}
