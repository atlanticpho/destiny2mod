package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.building.door.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import com.atlanticpho.destiny2mod.world.cabal.CabalModules;


import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Only run in the disposable natural terrain test world prepared for this fixture. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class CabalFieldSmoke {

    private static final Queue<Runnable> jobs=new ArrayDeque<>();
    private static int cooldown,startup;
    private static volatile boolean busy,failed;
    private static boolean started;
    private static Minecraft mc;

    private static void check(boolean pass,String what) { if (!pass) throw new AssertionError(what); }
    private static void fail(Throwable t) {failed=true; Destiny2Mod.LOGGER.error("[FieldQA] FAIL",t);}
    private static void info(String s) {Destiny2Mod.LOGGER.info("[FieldQA] {}",s);}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("d2.cabalFieldSmoke")) return;
        mc=Minecraft.getInstance();
        mc.options.pauseOnLostFocus=false;
        mc.noRender=false;
        if (mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if (mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.GuardianClassScreen) mc.setScreen(null);
        if (failed || started && jobs.isEmpty() && !busy) {
            if (mc.level!=null) {mc.level.disconnect();mc.disconnect();}
            mc.stop();return;
        }
        if (mc.player==null || mc.level==null || mc.getSingleplayerServer()==null) {
            if (++startup>2400) fail(new IllegalStateException("startup "+mc.screen));
            return;
        }
        try {
            if (!started) {
                started=true;mc.setScreen(null);mc.options.hideGui=true;
                plan();cooldown=36;
            }
            if (!busy && cooldown--<=0) jobs.remove().run();
        } catch(Throwable t){fail(t);}
    }
    private static void server(int wait,Consumer<ServerPlayer> task) {
        jobs.add(()->{
            busy=true;cooldown=wait;
            var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
            server.execute(()->{
                try {
                    var p=server.getPlayerList().getPlayer(uuid);
                    check(p.gameMode.getGameModeForPlayer()==GameType.SPECTATOR,"spectator");
                    task.accept(p);
                } catch(Throwable t){fail(t);}finally{busy=false;}
            });
        });
    }
    private static void shot(String name) {
        jobs.add(()->{
            check(mc.screen==null && mc.getOverlay()==null,"obscured capture "+mc.screen);

            Screenshot.grab(mc.gameDirectory,name+".png",mc.getMainRenderTarget(),m->{});
            info("capture "+name);cooldown=3;
        });
    }
    static final BlockPos BASE=new BlockPos(6949,100,-762), DEPOT=new BlockPos(-104,100,84);
    static final Map<CabalModules.Port,Pig> sensors=new LinkedHashMap<>();
    static final Set<DoorType> tested=EnumSet.noneOf(DoorType.class);
    static CabalModules.Placement site;
    static void camera(ServerPlayer p,BlockPos center,double x,double y,double z,double u,double v,double w){
        double dx=u-x,dz=w-z;
        p.teleportTo(p.serverLevel(),center.getX()+x+.5,center.getY()+y-p.getEyeHeight(),center.getZ()+z+.5,
            (float)Math.toDegrees(Math.atan2(-dx,dz)),(float)Math.toDegrees(Math.atan2(y-v,Math.hypot(dx,dz))));
    }
    static void frame(String name,int index,double x,double y,double z,double u,double v,double w){
        server(19,p->camera(p,site.decks().get(index),x,y,z,u,v,w));
        shot(name);
    }
    static void build(ServerPlayer p,boolean cargo){
        var l=p.serverLevel();
        var center=cargo?DEPOT:BASE;
        for(int i=-5;i<=5;i++) for(int j=-5;j<=5;j++) l.getChunk((center.getX()>>4)+i,(center.getZ()>>4)+j);
        // Chunk generation can populate passive mobs even with doMobSpawning=false.
        // Only move them in this named disposable world. Production placement refuses occupants.
        for(var mob:l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,new AABB(center).inflate(75,62,67))){
            var safe=l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    center.offset(-68,0,mob.getId()%40-20));
            mob.teleportTo(safe.getX()+.5,safe.getY(),safe.getZ()+.5);
        }
        site=cargo?CabalModules.depot(l,center,Rotation.NONE,53):CabalModules.outpost(l,center,Rotation.NONE,31,60,37);
        info("built "+site);
        for(var port:site.doors()){
            check(l.getBlockEntity(port.root()) instanceof DoorController d && d.kind()==port.type() && d.facing()==port.face(),"root "+port);
            check(!l.getBlockState(port.root()).getCollisionShape(l,port.root()).isEmpty(),"closed "+port);
        }
        camera(p,site.decks().get(0),cargo?57:47,cargo?38:46,cargo?27:65,cargo?-2:7,8,cargo?-22:0);
    }
    static void open(ServerPlayer p){
        for(var port:site.doors()){
            var pig=EntityType.PIG.create(p.level());
            pig.setNoAi(true);pig.setNoGravity(true);pig.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY,1200,0,false,false));
            var a=port.root().relative(port.face(),2);
            pig.moveTo(a.getX()+.5,a.getY()+.2,a.getZ()+.5,0,0);
            check(p.serverLevel().addFreshEntity(pig),"sensor");
            sensors.put(port,pig);
        }
    }
    static void pass(ServerPlayer p){
        var l=p.serverLevel();
        for(var port:site.doors()){
            var door=(DoorController)l.getBlockEntity(port.root());
            check(door.targetOpen() && door.seconds(0)>=port.type().opening,"open "+port+" "+door.age());
            for(int i=-2;i<=2;i++){
                var pos=port.root().relative(port.face(),i);
                var box=new AABB(pos.getX()+.2,pos.getY(),pos.getZ()+.2,pos.getX()+.8,pos.getY()+1.85,pos.getZ()+.8);
                check(!l.getBlockCollisions(null,box).iterator().hasNext(),"blocked "+port+" "+pos);
                check(!l.getBlockState(pos.below()).getCollisionShape(l,pos.below()).isEmpty(),"floor "+pos);
            }
            tested.add(port.type());
            info("PASS "+port);
        }
        connected(p);
    }

    // Conservative full-block headroom flood, with +/-1 step, no flight or jumps across gaps.
    private static void connected(ServerPlayer p){
        var l=p.serverLevel();
        var first=site.decks().getFirst();
        var queue=new ArrayDeque<BlockPos>();
        var seen=new HashSet<BlockPos>();
        queue.add(first.above());seen.add(first.above());
        int minY=site.decks().stream().mapToInt(BlockPos::getY).min().orElseThrow()+1;
        while(!queue.isEmpty()){
            var b=queue.remove();
            for(var dir:Direction.Plane.HORIZONTAL) for(int dy=-1;dy<=1;dy++){
                var n=b.relative(dir).above(dy);
                if(n.getY()<minY || seen.contains(n) || n.distManhattan(first)>110) continue;
                if(l.getBlockState(n.below()).getCollisionShape(l,n.below()).isEmpty()
                    || !l.getBlockState(n).getCollisionShape(l,n).isEmpty()
                    || !l.getBlockState(n.above()).getCollisionShape(l,n.above()).isEmpty()) continue;
                seen.add(n);queue.add(n);
            }
        }
        for(var port:site.doors()) check(seen.contains(port.root()),"no walking route "+port);
        if(site.decks().size()==4) check(seen.contains(site.decks().get(2).above(19)),"tower top");
        info("connected "+seen.size()+" tiles, "+site.doors().size()+" thresholds");
    }

    static void close(){
        server(138,p->{sensors.values().forEach(Pig::discard);sensors.clear();});
        server(3,p->{for(var port:site.doors()){
            var l=p.serverLevel();
            check(!((DoorController)l.getBlockEntity(port.root())).targetOpen() &&
                !l.getBlockState(port.root()).getCollisionShape(l,port.root()).isEmpty(),"reclose "+port);
        } info("reclosed "+site.doors().size());});
    }
    private static void plan(){
        server(149,p->{
            check(p.server.getWorldData().getLevelName().equals("Cabal Field QA"),"wrong save");
            p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
            camera(p,BASE,47,43,65,7,11,0);
        });
        jobs.add(()->{mc.setScreen(null);mc.options.hideGui=true;});
        shot("terrain");
        server(92,p->build(p,false));
        shot("outpost");
        frame("gate",1,11,6,34,0,7,0);
        frame("hangar",0,-3,3.5,24,0,7,10);
        frame("tower",2,22,16,33,0,14,0);
        frame("supply",3,-10,5,25,0,7,0);
        frame("bridge",0,32,17,26,32,9,0);
        frame("cabin",2,-15,11.4,1,-8,12,0);
        frame("service",3,14,2.4,0,7,2.1,0);
        frame("deck",0,-9,3,-8,3,5,6);
        server(105,CabalFieldSmoke::open);
        server(4,CabalFieldSmoke::pass);
        frame("gate_open",1,5,4,32,0,6,0);
        frame("lift_open",0,3,3,24,0,5,10);
        frame("upper",2,4,20.8,-4,-1,20,5);
        frame("cabin_open",2,-15,11.4,1,-8,12,0);
        frame("service_open",3,14,2.4,0,7,2.1,0);
        close();
        server(86,p->camera(p,DEPOT,0,15,30,0,-22,0));
        server(94,p->build(p,true));
        shot("depot");
        frame("split",0,7,4,38,0,7,11);
        frame("tunnel",1,0,5,33,0,11,0);
        frame("wide",0,-5,3,-1,0,3,-11);
        server(118,CabalFieldSmoke::open);
        server(3,CabalFieldSmoke::pass);
        frame("split_open",0,7,4,38,0,7,11);
        frame("tunnel_open",1,0,5,33,0,11,0);
        frame("wide_open",0,-5,3,-1,0,3,-11);
        frame("reverse",1,-7,6,-36,0,10,0);
        close();
        jobs.add(()->{check(tested.size()==7,"types "+tested);info("ALL PASS "+tested);});
    }
}
