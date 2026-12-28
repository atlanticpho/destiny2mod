package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.sanctuary.*;
import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_npc")
@PrefixGameTestTemplate(false)
public final class SanctuaryNpcTests {
    @GameTest(template="empty", timeoutTicks=80)
    public static void allNpcTypesPersistAndStayFixedWithoutAi(GameTestHelper h) {
        h.assertTrue(SanctuaryNpcRegistry.TYPES.size()==16,"All 16 NPC types registered");
        var actors=new ArrayList<SanctuaryNpcEntity>();
        var origin=h.absolutePos(new net.minecraft.core.BlockPos(1,3,1));
        for(var entry:SanctuaryNpcRegistry.TYPES.entrySet()) {
            var entity=entry.getValue().get().create(h.getLevel());
            h.assertTrue(entity!=null&&!Mob.class.isAssignableFrom(entity.getClass()),"Display entity cannot inherit mob AI");
            entity.moveTo(origin.getX(),origin.getY(),origin.getZ(),37,0);
            h.getLevel().addFreshEntity(entity);actors.add(entity);
            var tag=new CompoundTag();h.assertTrue(entity.save(tag),"NPC is saved");
            var copy=EntityType.loadEntityRecursive(tag,h.getLevel(),e->e);
            h.assertTrue(copy instanceof SanctuaryNpcEntity npc&&npc.characterId().equals(entry.getKey()),"Character survives entity type/NBT round trip");
            h.assertTrue(copy.isNoGravity()&&copy.getYRot()==37,"Stationary flags and facing survive save");
            h.assertTrue(!entity.hurt(h.getLevel().damageSources().generic(),100),"No combat/death/drop behavior");
        }
        h.runAfterDelay(40,()->{
            for(var entity:actors) {
                h.assertTrue(entity.isAlive()&&entity.getYRot()==37,"NPC stays present without look/turn AI");
                h.assertTrue(entity.position().distanceTo(net.minecraft.world.phys.Vec3.atLowerCornerOf(origin))<1e-8,"No wandering or gravity");
                entity.discard();
            }
            h.succeed();
        });
    }
    private static JsonObject json(String path) throws Exception {
        try(var stream=SanctuaryNpcTests.class.getResourceAsStream("/assets/destiny2mod/"+path)) {
            if(stream==null)throw new IllegalStateException("Missing "+path);
            return JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
    @GameTest(template="empty", timeoutTicks=20)
    public static void completeModelsAndClosedNativeAnimationTracks(GameTestHelper h) throws Exception {
        for(String id:SanctuaryNpcRegistry.IDS) {
            var geometry=json("geo/npc/"+id+".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            var names=new HashSet<String>();
            int meshes=0;
            for(var value:geometry.getAsJsonArray("bones")) {
                var bone=value.getAsJsonObject();
                h.assertTrue(names.add(bone.get("name").getAsString()),"Unique bone names");
                if(bone.has("poly_mesh")) meshes++;
            }
            h.assertTrue(meshes>0,"Missing B4 meshes for "+id);
            try(var in=new java.io.DataInputStream(new java.io.BufferedInputStream(
                    SanctuaryNpcTests.class.getResourceAsStream("/assets/destiny2mod/sanctuary/actions/"+id+".bin")))) {
                h.assertTrue(in.readInt()==0x4e504302,"Action format "+id);
                int bones=in.readInt();
                h.assertTrue(bones==16,"B4 rig size "+id);
                for(int i=0;i<bones;i++) h.assertTrue(names.remove(in.readUTF()),"Unique B4 target "+id);
                int models=in.readInt();
                for(int i=0;i<models;i++) {
                    String tex=in.readUTF();
                    h.assertTrue(SanctuaryNpcTests.class.getResource("/assets/destiny2mod/textures/entity/npc/prop_"+tex+".png")!=null,"Missing "+tex);
                    in.skipNBytes(36L*in.readInt());
                }
                int branches=in.readInt();
                h.assertTrue(branches>0,"Missing world sequence "+id);
                for(int b=0;b<branches;b++) {
                    in.readUTF();
                    for(int i=0;i<4;i++) h.assertTrue(in.readFloat()>0,"Timing "+id);
                    int count=in.readInt();
                    boolean[] timed=new boolean[count];
                    float[] seam=new float[count],motion=new float[count];
                    for(int i=0;i<count;i++) {
                        String tag=in.readUTF();
                        float at=in.readFloat();
                        timed[i]=at>=0;
                        h.assertTrue(in.readFloat()>=at,"Early release "+tag);
                        int frames=in.readInt();
                        float[] first=new float[3+4*bones];
                        for(int f=0;f<frames;f++) {
                            float dot=0;
                            for(int j=0;j<first.length;j++) {
                                float v=in.readFloat();
                                if(!Float.isFinite(v)) throw new AssertionError(tag);
                                if(f==0) first[j]=v;
                                if(j<3) continue;
                                dot+=v*first[j];
                                if((j-3)%4==3) {
                                    float error=1-Math.abs(dot);
                                    if(f==frames-1) seam[i]=Math.max(seam[i],error);
                                    motion[i]=Math.max(motion[i],error);
                                    dot=0;
                                }
                            }
                        }
                        for(int p=in.readInt();p>0;p--) {
                            int model=in.readInt(),start=in.readInt(),length=in.readInt();
                            h.assertTrue(model>=0 && model<models && start>=0 && length>0 && start+length<=frames,"Prop "+tag);
                            in.readInt();
                            in.skipNBytes(28L*length);
                        }
                    }
                    for(int group=0;group<5;group++) {
                        int size=in.readInt();
                        h.assertTrue((size>0)==(group!=4 || !id.equals("tess")),"Group "+group+" for "+id);
                        for(int i=0;i<size;i++) {
                            int index=in.readInt();
                            h.assertTrue(timed[index]==(group==2||group==3),"Transition marker "+id);
                            if(!timed[index] && i==0) {
                                h.assertTrue(seam[index]<.00001f,"Loop seam "+id);
                                h.assertTrue(motion[index]>.000001f,"Static loop "+id);
                            }
                        }
                    }
                }
                h.assertTrue(in.read()==-1,"Unused action data "+id);
            }
            try(var png=SanctuaryNpcTests.class.getResourceAsStream("/assets/destiny2mod/textures/entity/npc/"+id+".png")) {
                h.assertTrue(png!=null&&png.readNBytes(8)[0]==(byte)137,"Texture included: "+id);
            }
        }
        h.succeed();
    }
}
