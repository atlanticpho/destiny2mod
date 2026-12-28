package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.lighting.BlockLightEngine;
import net.minecraft.world.level.lighting.SkyLightEngine;
import net.minecraft.world.level.lighting.LayerLightEventListener;
import com.atlanticpho.destiny2mod.mixin.client.LightEngineAccessor;
import com.atlanticpho.destiny2mod.mixin.client.LightSectionAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.*;

/** MC scene irradiance, separate from the authored Work33 light contribution.
 * The native consumer evaluates dot(SH, vec4(normal,1)); MC's nondirectional
 * lightmap therefore supplies the constant lane, never a particle tint/alpha.
 * The compute program belongs to the resource generation; the mutable level
 * buffer and composed volumes belong to the world view, like the owned grid. */
final class NativeSolarMcSceneLight implements AutoCloseable {
    private static final int WIDTH=32,HEIGHT=32,LAYERS=16,CASCADES=4,DEPTH=1+LAYERS*CASCADES;
    private final NativeSolarMaterialGl device;
    private final int program,levelsBuffer;
    // Each sample is exactly two nibbles. Four consecutive cells occupy one SSBO word.
    private final ByteBuffer levels=ByteBuffer.allocateDirect(WIDTH*HEIGHT*DEPTH).order(ByteOrder.LITTLE_ENDIAN);
    private final int[] gridX=new int[WIDTH],gridZ=new int[HEIGHT];
    private final List<NativeSolarMaterialGl.ImageView> outputs=new ArrayList<>(3);
    private final List<NativeSolarMaterialGl.TextureView> views;
    private final double[] origins=new double[CASCADES*3];
    // A section lookup is shared only within one grid update. Never hold a
    // DataLayer across ticks. Queued server data is not the visible snapshot.
    // Only scalar values survive a grid pass. The four levels revisit columns
    // with identical X, Z and section Y. A missing vanilla sky layer inherits
    // the flat bottom row above it (SkyLightSectionStorage.getLightValue).
    private final ColumnCache skyColumns=new ColumnCache();
    static final class ColumnCache {
        private final long[] keys=new long[2048];
        private final byte[] light=new byte[keys.length];
        void reset(){java.util.Arrays.fill(light,(byte)0);}
        int inherited(LayerLightEventListener sky,BlockPos position){
            long key=position.asLong() & ~15L;
            int slot=(int)((key*0x9E3779B97F4A7C15L)>>>53);
            int value=light[slot];
            if(value!=0&&keys[slot]==key)return value-1;
            value=sky.getLightValue(position);
            keys[slot]=key;
            light[slot]=(byte)(value+1);
            return value;
        }
    }
    static final class Samples {
        private final BlockPos.MutableBlockPos position=new BlockPos.MutableBlockPos();
        private final LayerLightEventListener block,sky;
        private final LightSectionAccessor blockStore,skyStore;
        private DataLayer blockData,skyData;
        private long section=Long.MIN_VALUE;
        private final ColumnCache columns;
        Samples(ClientLevel world,ColumnCache cache){
            var engine=world.getLightEngine();
            block=engine.getLayerListener(LightLayer.BLOCK);
            sky=engine.getLayerListener(LightLayer.SKY);
            blockStore=block instanceof BlockLightEngine?storage(block):null;
            skyStore=sky instanceof SkyLightEngine?storage(sky):null;
            columns=sky.getClass()==SkyLightEngine.class?cache:null;
            if(columns!=null)columns.reset();
        }
        private static LightSectionAccessor storage(LayerLightEventListener layer){
            return (LightSectionAccessor)((LightEngineAccessor)layer).destiny2mod$storage();
        }
        int light(double x,double y,double z){
            return blockLight(net.minecraft.util.Mth.floor(x),net.minecraft.util.Mth.floor(y),net.minecraft.util.Mth.floor(z));
        }
        int blockLight(int bx,int by,int bz){
            long key=SectionPos.asLong(bx>>4,by>>4,bz>>4);
            if(section!=key){
                section=key;
                if(blockStore!=null)blockData=blockStore.destiny2mod$layer(key,false);
                if(skyStore!=null)skyData=skyStore.destiny2mod$layer(key,false);
            }
            // Missing sky data inherits light from above. Let the engine
            // resolve those columns and all nonstandard layer providers.
            if(skyData==null||blockStore==null)position.set(bx,by,bz);
            int lo=blockData!=null?blockData.get(bx&15,by&15,bz&15)
                    :blockStore!=null?0:block.getLightValue(position);
            int hi=skyData!=null?skyData.get(bx&15,by&15,bz&15):
                    columns==null?sky.getLightValue(position):columns.inherited(sky,position);
            return lo|(hi<<4);
        }
    }
    private ClientLevel level;
    private NativeSolarMcActorGraphBridge.Space space;
    private long sampledTick;
    private Object blockPublication,skyPublication;
    private int eyeX,eyeY,eyeZ;
    private float cellSize;
    long lastLevelPreparationNanos,maxLevelPreparationNanos,levelUpdates;

    NativeSolarMcSceneLight(NativeSolarMaterialGl device){
        this.device=device;program=device.hostComputeProgram(COMPUTE);
        levelsBuffer=device.allocateMcStorage(levels.capacity());
        var result=new ArrayList<NativeSolarMaterialGl.TextureView>(3);
        for(int i=0;i<3;i++){
            var target=device.allocateOriginalTarget(new NativeSolarSceneTargets.Shape(WIDTH,HEIGHT,DEPTH,1),
                    new NativeSolarSceneTargets.Format(9,10,10,10),new int[4]);
            outputs.add(target.unorderedView());result.add(target.shaderView());
        }
        views=List.copyOf(result);
    }

    // Empty source grids still carry the geometric probe for transforms.
    // Publish views now, fill them only before a consumer samples them.
    private NativeSolarMcLightFrame.Frame pending;
    private NativeSolarMcLightFrame.GridSettings configuration;
    private List<NativeSolarMaterialGl.TextureView> input;
    List<NativeSolarMaterialGl.TextureView> schedule(NativeSolarMcLightFrame.Frame frame,
            NativeSolarMcLightFrame.GridSettings settings,List<NativeSolarMaterialGl.TextureView> grids){
        cancel();
        if(!frame.lights().isEmpty())return compose(frame,settings,grids);
        pending=frame;configuration=settings;input=grids;device.pendingAmbient=this;
        return views;
    }
    boolean supplies(Object view){
        return view==views.get(0)||view==views.get(1)||view==views.get(2);
    }
    void cancel(){
        pending=null;configuration=null;input=null;
        if(device.pendingAmbient==this)device.pendingAmbient=null;
    }
    void resolve(){
        var grid=pending;var settings=configuration;var sources=input;
        cancel();
        compose(grid,settings,sources);
    }

    @NativeRenderLayout.FrameEntry
    List<NativeSolarMaterialGl.TextureView> compose(NativeSolarMcLightFrame.Frame grid,
            NativeSolarMcLightFrame.GridSettings settings,List<NativeSolarMaterialGl.TextureView> owned){
        var mc=Minecraft.getInstance();var world=mc.level;var probe=grid.probe96();
        var eye=settings.space().positionToMc(new Vec3(probe.getFloat(0),probe.getFloat(4),probe.getFloat(8)));
        int xEye=net.minecraft.util.Mth.floor(eye.x),yEye=net.minecraft.util.Mth.floor(eye.y),zEye=net.minecraft.util.Mth.floor(eye.z);
        var engine=world.getLightEngine();
        var block=engine.getLayerListener(LightLayer.BLOCK);
        var sky=engine.getLayerListener(LightLayer.SKY);
        Object blocks=block.getClass()==BlockLightEngine.class?Samples.storage(block).destiny2mod$published():null;
        Object skies=sky.getClass()==SkyLightEngine.class?Samples.storage(sky).destiny2mod$published():null;
        boolean changed=level!=world||space!=settings.space()||cellSize!=settings.sourceCellSize()
                ||xEye!=eyeX||yEye!=eyeY||zEye!=eyeZ
                ||(blocks==null||skies==null)&&sampledTick!=world.getGameTime()||blocks!=blockPublication||skies!=skyPublication;
        for(int cascade=0;cascade<CASCADES;cascade++){
            double step=Math.scalb(settings.sourceCellSize(),cascade);
            for(int axis=0;axis<3;axis++){
                double origin=Math.floor(probe.getFloat(axis*4)/step)*step;
                int index=cascade*3+axis;if(origins[index]!=origin)changed=true;origins[index]=origin;
            }
        }
        if(changed){
            long started=System.nanoTime();
            levelUpdates++;
            level=world;space=settings.space();cellSize=settings.sourceCellSize();
            // The source screen reservoir's centre is the view probe. MC has
            // no directional probe atlas; use its actual lightmap at the view
            // position for that reservoir, and spatial world light for cascades.
            var samples=new Samples(world,skyColumns);
            int viewLight=samples.blockLight(xEye,yEye,zEye);
            levels.clear();
            for(int i=0;i<WIDTH*HEIGHT/4;i++)levels.putInt(viewLight*0x01010101);
            for(int cascade=0;cascade<CASCADES;cascade++){
                double step=Math.scalb(cellSize,cascade);int at=cascade*3;
                // Axis conversion is evaluated once per cascade. This avoids
                // allocating a Vec3 for each of the 65,536 dynamic samples.
                if(space instanceof NativeSolarMcSpace mcSpace){
                var origin=mcSpace.positionToMc(origins[at]-WIDTH*.5*step,origins[at+1]-HEIGHT*.5*step,origins[at+2]-LAYERS*.5*step);
                double axis=step*(1.0/mcSpace.unitsPerBlock());
                    // The MC bridge maps (x,y,z) to (x,z,-y). Quantize each
                    // axis once, using the original double step before flooring.
                    for(int x=0;x<WIDTH;x++)gridX[x]=net.minecraft.util.Mth.floor(origin.x+x*axis);
                    for(int y=0;y<HEIGHT;y++)gridZ[y]=net.minecraft.util.Mth.floor(origin.z+y*(-axis));
                    for(int z=0;z<LAYERS;z++){
                        int by=net.minecraft.util.Mth.floor(origin.y+z*axis);
                        for(int y=0;y<HEIGHT;y++)for(int x=0;x<WIDTH;x++)
                            levels.put((byte)samples.blockLight(gridX[x],by,gridZ[y]));
                    }
                }else{
                    var origin=space.positionToMc(new Vec3(origins[at]-WIDTH*.5*step,origins[at+1]-HEIGHT*.5*step,origins[at+2]-LAYERS*.5*step));
                    var dx=space.vectorToMc(new Vec3(step,0,0));var dy=space.vectorToMc(new Vec3(0,step,0));var dz=space.vectorToMc(new Vec3(0,0,step));
                    for(int z=0;z<LAYERS;z++)for(int y=0;y<HEIGHT;y++)for(int x=0;x<WIDTH;x++)
                        levels.put((byte)samples.light(origin.x+x*dx.x+y*dy.x+z*dz.x,
                                origin.y+x*dx.y+y*dy.y+z*dz.y,origin.z+x*dx.z+y*dy.z+z*dz.z));
                }
            }
            levels.flip();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,levelsBuffer);
            GL15.glBufferSubData(GL43.GL_SHADER_STORAGE_BUFFER,0,levels);
            sampledTick=world.getGameTime();blockPublication=blocks;skyPublication=skies;
            eyeX=xEye;eyeY=yEye;eyeZ=zEye;
            lastLevelPreparationNanos=System.nanoTime()-started;
            maxLevelPreparationNanos=Math.max(maxLevelPreparationNanos,lastLevelPreparationNanos);
        }else lastLevelPreparationNanos=0;
        int oldLightmap=RenderSystem.getShaderTexture(2);
        mc.gameRenderer.lightTexture().turnOnLightLayer();int lightmap=RenderSystem.getShaderTexture(2);
        try{
            GL41.glBindProgramPipeline(0);GL20.glUseProgram(program);
            GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,levelsBuffer);
            GL13.glActiveTexture(GL13.GL_TEXTURE0);GL11.glBindTexture(GL11.GL_TEXTURE_2D,lightmap);GL33.glBindSampler(0,0);
            for(int i=0;i<3;i++){
                GL13.glActiveTexture(GL13.GL_TEXTURE0+1+i);GL11.glBindTexture(GL12.GL_TEXTURE_3D,owned.get(i).texture());GL33.glBindSampler(1+i,0);
                device.unbindOriginalAllocation(outputs.get(i).storage());
                GL42.glBindImageTexture(i,outputs.get(i).texture(),0,true,0,GL15.GL_WRITE_ONLY,GL30.GL_RGBA16F);
            }
            GL43.glDispatchCompute(WIDTH/8,HEIGHT/8,DEPTH);
            device.sourceWriteReadBarrier(GL42.GL_SHADER_IMAGE_ACCESS_BARRIER_BIT|GL42.GL_TEXTURE_FETCH_BARRIER_BIT);
        }finally{RenderSystem.setShaderTexture(2,oldLightmap);}
        return views;
    }

    @Override public void close(){cancel();device.releaseMcStorage(levelsBuffer,null);}

    private static final String COMPUTE="""
        #version 430 core
        layout(local_size_x=8,local_size_y=8,local_size_z=1) in;
        layout(std430,binding=0) readonly buffer WorldLight { uint levels[]; };
        layout(binding=0) uniform sampler2D McLightmap;
        layout(binding=1) uniform sampler3D OwnedRed;
        layout(binding=2) uniform sampler3D OwnedGreen;
        layout(binding=3) uniform sampler3D OwnedBlue;
        layout(rgba16f,binding=0) writeonly uniform image3D SceneRed;
        layout(rgba16f,binding=1) writeonly uniform image3D SceneGreen;
        layout(rgba16f,binding=2) writeonly uniform image3D SceneBlue;
        void main(){
            ivec3 p=ivec3(gl_GlobalInvocationID);ivec3 size=imageSize(SceneRed);
            int cell=(p.z*size.y+p.y)*size.x+p.x;
            uint light=(levels[cell>>2]>>uint((cell&3)*8))&255u;
            vec3 irradiance=texelFetch(McLightmap,ivec2(int(light&15u),int((light>>4u)&15u)),0).rgb;
            // MC's lightmap is the same nondirectional multiplier used by its
            // particle/entity shaders. No colour remap or minimum is inserted.
            imageStore(SceneRed,p,texelFetch(OwnedRed,p,0)+vec4(0,0,0,irradiance.r));
            imageStore(SceneGreen,p,texelFetch(OwnedGreen,p,0)+vec4(0,0,0,irradiance.g));
            imageStore(SceneBlue,p,texelFetch(OwnedBlue,p,0)+vec4(0,0,0,irradiance.b));
        }
        """;
}
