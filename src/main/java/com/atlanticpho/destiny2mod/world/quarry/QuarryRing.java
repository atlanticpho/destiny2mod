package com.atlanticpho.destiny2mod.world.quarry;

import java.io.IOException;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

final class QuarryRing extends Block implements EntityBlock {
    static final IntegerProperty SITE=IntegerProperty.create("site",0,4), TURN=IntegerProperty.create("turn",0,3);
    private static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(Registries.BLOCK,"destiny2mod");
    private static final DeferredRegister<BlockEntityType<?>> TYPES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,"destiny2mod");
    static final Supplier<QuarryRing> BLOCK=BLOCKS.register("quarry_launcher",QuarryRing::new);
    static final Supplier<BlockEntityType<Anchor>> TYPE=TYPES.register("quarry_launcher",
            ()->BlockEntityType.Builder.of(Anchor::new,BLOCK.get()).build(null));
    static void register(IEventBus bus) {BLOCKS.register(bus); TYPES.register(bus); QuarryFlight.register(bus); QuarryFinish.register(bus);}
    record Face(int rgb,boolean glow,float[] vertices,float nx,float ny,float nz) {}
    record Site(int x,int y,int z,Face[] faces,Vec3[] path) {}
    static final Site[] sites=new Site[5];

    static void prepare() throws IOException {
        try(var in=QuarryData.stream("launchers")) {
            for(int i=0;i<5;i++) {
                int x=in.readShort(),y=in.readShort(),z=in.readShort();
                var faces=new Face[in.readUnsignedShort()];
                for (int j=0;j<faces.length;j++) {
                    int rgb=in.readInt();
                    boolean glow=in.readBoolean();
                    float[] v=new float[12];
                    for(int k=0;k<12;k++) v[k]=in.readFloat();
                    double ax=v[0],ay=v[1],az=v[2];
                    double ux=v[3]-ax,uy=v[4]-ay,uz=v[5]-az;
                    double vx=v[9]-ax,vy=v[10]-ay,vz=v[11]-az;
                    var n=new Vec3(uy*vz-uz*vy,uz*vx-ux*vz,ux*vy-uy*vx).normalize();
                    faces[j]=new Face(rgb,glow,v,(float)n.x,(float)n.y,(float)n.z);
                }
                var path=new Vec3[in.readUnsignedShort()];
                for (int j=0;j<path.length;j++) {
                    var point=new Vec3(in.readFloat()-x,in.readFloat()-1-y,in.readFloat()-z);
                    path[j]=point;
                }
                sites[i]=new Site(x,y,z,faces,path);
            }
        }
    }
    private QuarryRing() {
        super(Properties.of().strength(4,8).noOcclusion().noCollission().lightLevel(s->s.getValue(SITE)<3?12:0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){ b.add(SITE,TURN); }
    @Override protected RenderShape getRenderShape(BlockState state) {return RenderShape.INVISIBLE;}
    @Override protected void entityInside(BlockState state,net.minecraft.world.level.Level level,BlockPos pos,
                                          net.minecraft.world.entity.Entity entity) {
        if (entity instanceof net.minecraft.server.level.ServerPlayer player)
            QuarryFlight.launch(player,pos,state.getValue(SITE),state.getValue(TURN));
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state) {return new Anchor(pos,state);}
    static final class Anchor extends BlockEntity {
        Anchor(BlockPos pos,BlockState state) {super(TYPE.get(),pos,state);}
    }
}