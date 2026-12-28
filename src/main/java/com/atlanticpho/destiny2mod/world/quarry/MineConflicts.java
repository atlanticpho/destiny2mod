package com.atlanticpho.destiny2mod.world.quarry;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;

/** Candidate-local, seed-only checks. Do not ask a neighbouring chunk to generate. */
final class MineConflicts {
    private final Structure.GenerationContext c;
    private final List<BoundingBox> pieces=new ArrayList<>();
    private int lastX=Integer.MIN_VALUE,lastZ;
    MineConflicts(Structure.GenerationContext context){c=context;}
    private void collect(int x,int z){
        pieces.clear();lastX=x;lastZ=z;
        for(var entry:c.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).entrySet()){
            if(!entry.getKey().location().getNamespace().equals("minecraft")
                    ||!(entry.getValue().placement() instanceof RandomSpreadStructurePlacement grid))continue;
            int step=grid.spacing();
            for(var member:entry.getValue().structures()){
                var holder=member.structure();var structure=holder.value();
                if(holder.unwrapKey().filter(k->k.location().getNamespace().equals("minecraft")).isEmpty()
                        ||structure.step()!=GenerationStep.Decoration.SURFACE_STRUCTURES)continue;
                int d=(structure instanceof JigsawStructure?8:4)+11;
                for(int i=Math.floorDiv((x>>4)-d,step);i<=Math.floorDiv((x>>4)+d,step);i++)
                    for(int j=Math.floorDiv((z>>4)-d,step);j<=Math.floorDiv((z>>4)+d,step);j++){
                        var cp=grid.getPotentialStructureChunk(c.seed(),i*step,j*step);
                        if(Math.abs(cp.x-(x>>4))>d||Math.abs(cp.z-(z>>4))>d)continue;
                        var start=structure.generate(c.registryAccess(),c.chunkGenerator(),c.biomeSource(),c.randomState(),
                                c.structureTemplateManager(),c.seed(),cp,0,c.heightAccessor(),structure.biomes()::contains);
                        if(start.isValid())for(var piece:start.getPieces())pieces.add(piece.getBoundingBox());
                    }
            }
        }
    }
    boolean intersects(MinePlan p){
        if(lastX!=p.x()||lastZ!=p.z())collect(p.x(),p.z());
        for(var box:pieces){
            if(!box.intersects(p.x()-168,p.z()-168,p.x()+168,p.z()+168))continue;
            for(int x=Math.max(box.minX(),p.x()-MinePlan.LIMIT);x<=Math.min(box.maxX(),p.x()+MinePlan.LIMIT);x++)
            for(int z=Math.max(box.minZ(),p.z()-MinePlan.LIMIT);z<=Math.min(box.maxZ(),p.z()+MinePlan.LIMIT);z++){
                int u=p.u(x,z),v=p.v(x,z),floor=p.floor(u,v);
                if(floor==MinePlan.NONE||box.maxY()<floor-3)continue;
                double s=MineData.along(u,v);
                if(s>=120&&s<p.portal()&&MineData.width(u,v)<5&&box.minY()>floor+13)continue;
                return true;
            }
        }
        return false;
    }
}
