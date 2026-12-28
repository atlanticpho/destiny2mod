package com.atlanticpho.destiny2mod.ability;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("destiny2mod_native_melee")
@PrefixGameTestTemplate(false)
public final class StasisFormationGameTests {
    @GameTest(template="empty")
    public static void stasisGlacierPredicates(GameTestHelper helper) {
        // 80C314C3 G2..7. Test the two input channels independently of MC terrain.
        float belowAlternate = Math.nextDown(.9999f);
        check(Math.nextDown(.0999f), belowAlternate, 4);
        check(0, .9999f, 3);
        check(.0999f, 0, 0);
        check(Math.nextDown(.9001f), 1, 0);
        check(.9001f, .9999f, 6);
        check(.9001f, belowAlternate, 7);
        check(1, 0, 7);
        check(Float.MAX_VALUE, 0, 0);
        check(1, Float.MAX_VALUE, 0);
        check(Float.NaN, 1, 0);
        check(1, Float.POSITIVE_INFINITY, 0);
        helper.succeed();
    }

    @GameTest(template="empty")
    public static void stasisSplinterPlanes(GameTestHelper helper) {
        for(float value:new float[]{0,.3f,Float.NaN,Math.nextUp(.3f)})
            for(int type:new int[]{0,1,2,9,10,11})
                for(int subtype:new int[]{-1,4,5}){
                    boolean accepted=value>.3f&&switch(type){case 1,10->true;case 0->subtype==5;default->false;};
                    if(NativeGrenadeGameplay.classifiedContacts(7,value,type,subtype)!=(accepted?8:7)
                            ||NativeGrenadeGameplay.classifiedContacts(255,value,type,subtype)!=255)
                        throw new AssertionError("classified contact "+value+" "+type+" "+subtype);
                }
        if(NativeGrenadeGameplay.splinterWork(false,0)!=3||NativeGrenadeGameplay.splinterWork(false,1)!=2
                ||NativeGrenadeGameplay.splinterWork(true,255)!=26)throw new AssertionError("splinter routing");
        for(var n:new net.minecraft.world.phys.Vec3[]{new net.minecraft.world.phys.Vec3(0,1,0),new net.minecraft.world.phys.Vec3(0,0,-1)})
            for(int w:new int[]{2,3,5,6,26,27,29})for(int i=0;i<6;i++){
                var v=NativeGrenadeGameplay.splinterDirection(w,i,6,n,new net.minecraft.world.phys.Vec3(0,0,1));
                if(!(v.dot(n)>0&&Math.abs(v.length()-1)<1e-6))throw new AssertionError("Invalid contact plane "+w);
            }
        helper.succeed();
    }

    /** Exercise the actual packet listener's post-doTick restoration. No client
     * acknowledges teleports between samples. Relative deltas must accumulate. */
    @GameTest(template="empty")
    public static void horizontalCastSurvivesListenerTick(GameTestHelper helper) {
        var level=helper.getLevel();
        var origin=helper.absolutePos(new net.minecraft.core.BlockPos(0,8,0)).getCenter();
        class Actor extends net.neoforged.neoforge.common.util.FakePlayer {
            double step;
            Actor(net.minecraft.server.level.ServerLevel world) {
                super(world,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"RootTravel"));
            }
            @Override public void doTick() {
                var move=new net.minecraft.world.phys.Vec3(0,0,step);
                if(NativeMeleeAnimations.submittable(move)&&!NativeRoamingSupers.moveRoot(this,move))
                    throw new AssertionError("Clear horizontal cast was blocked at step "+step);
            }
        }
        var actor=new Actor(level);
        var listener=new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),
            new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),actor,
            net.minecraft.server.network.CommonListenerCookie.createInitial(actor.getGameProfile(),false)){
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet){}
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener callback){}
        };
        actor.connection=listener;
        actor.getAbilities().flying=false;
        var roots=GuardianSkillDefinitions.additionalComponents().castTracks();
        var tracks=new java.util.ArrayList<>(roots.forward().values());
        tracks.addAll(roots.left().values());
        tracks.add(NativeCastTranslations.slam());
        var attacks=roots.attack();
        if(!attacks.keySet().equals(java.util.Set.of(29,30,46,190,191,192,182,184)))
            throw new AssertionError("Unexpected staff or maul attack trajectories");
        tracks.addAll(attacks.values());
        if(!roots.forward().keySet().containsAll(java.util.Set.of(68,76,100,107,108,123,124,126))
                ||!roots.left().keySet().containsAll(java.util.Set.of(107,126)))
            throw new AssertionError("Missing source movement on a selected cast");
        for(var track:tracks){
            actor.setPos(origin);
            double peak=0;
            double previous=0;
            for(int t=1;t<=track.duration;t++){
                double next=track.blocks(t);
                actor.step=next-previous;
                peak=Math.max(peak,Math.abs(next));
                listener.tick();
                if(NativeMeleeAnimations.submittable(new net.minecraft.world.phys.Vec3(0,0,actor.step)))previous=next;
                if(Math.abs(previous-next)>.000317||Math.abs(actor.getZ()-origin.z-previous)>1e-5||Math.abs(actor.getY()-origin.y)>1e-6)
                    throw new AssertionError("Lost cast translation at tick "+t+" expected "+next+" actual "+(actor.getZ()-origin.z));
            }
            if((track==attacks.get(190)||track==attacks.get(184))&&peak-previous<.1)
                throw new AssertionError("Signed backswing was lost");
            // Side tracks can return to zero. Still check the original long casts at their endpoint.
            if(peak<.001 || (track==NativeCastTranslations.slam()
                    || track==NativeCastTranslations.forward(68)
                    || track==NativeCastTranslations.forward(76))&&Math.abs(previous)<.5)
                throw new AssertionError("Missing root travel");
        }
        helper.succeed();
    }

    private static void check(float primary, float alternate, int expected) {
        int actual = NativeGrenadeGameplay.glacierGroup(primary, alternate);
        if (actual != expected)
            throw new AssertionError("glacierGroup(" + primary + ", " + alternate + ") expected " + expected + " got " + actual);
    }
}
