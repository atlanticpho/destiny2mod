package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/** Owned 245048 Solar Grenade geometry conversion, pending whole-skill closure.
 * This class has no renderer, registration, event selection or GL dependency.
 * Its inputs are complete original buffers/banks and source producer flags;
 * none is supplied from a Minecraft phase, default transform or zero stream. */
final class NativeSolarGrenadeSourceGeometry {
    /** Each layout is asserted against the original 80806927 descriptor table.
     * Scalar addresses refer to complete bank1 records, before any GPU upload. */
    interface SegmentFields {
        int geometryMode(); int rows(); int center(); int next(); int distance(); int angles();
        default int scalarStride(){return rows()*4;}
        default int byteStride(){return rows()*16;}
    }
    record DescriptorSegment(int geometryMode,int rows,int center,int next,int distance,int angles) implements SegmentFields {
        DescriptorSegment {
            if((geometryMode!=2&&geometryMode!=3&&geometryMode!=4)||rows<=0||rows>255
                    ||center<0||center+2>=rows*4||next<0||next+2>=rows*4
                    ||distance<0||distance>=rows*4||angles<-1||angles>=0&&angles+2>=rows*4)
                throw new IllegalArgumentException("Original segment descriptor exceeds its bank1 record");
        }
    }
    /** Read the fields used by76F220 directly from the actual6910 source.
     * Particle identity never selects a different adjacency representation. */
    static DescriptorSegment segmentDescriptor(byte[] source){
        if(source==null||source.length<0x156)throw new IllegalArgumentException("Complete original segment source required");
        int mode=Byte.toUnsignedInt(source[0x154]);
        return new DescriptorSegment(mode,Byte.toUnsignedInt(source[0x14C]),segmentScalar(source,6),
            segmentScalar(source,28),segmentScalar(source,29),mode==2?-1:segmentScalar(source,37));
    }
    private static int segmentScalar(byte[] source,int descriptor){
        int offset=0x88+descriptor*2;
        if(Byte.toUnsignedInt(source[offset])!=1)throw new IllegalArgumentException("Original segment descriptor must address its actual bank1 record: "+descriptor);
        return Byte.toUnsignedInt(source[offset+1]);
    }
    /** A backend must preserve original 22EFF0/76F220 native math semantics.
     * Deliberately has no Java sqrt/atan2 or normalized-vector fallback. */
    interface OriginalMath {
        float atan2f(float y, float x);
        float lengthXYZ(float x, float y, float z);
    }

    /** Values must come from the native flag producers. Source 76F220 reads
     * owner+2A4 bit18 for adjacency; distance additionally depends on owner+2A8,
     * geometry category 1912760, and inverse program+44 bit11. */
    record SourceHistoryFlags(boolean joinFromOwnerBit18, boolean originalDistanceBranch) {}
    record OriginalEntityVertex(float[] position, float[] normal, float[] tangent,
                                float[] uv, short originalPositionW) {}
    record OriginalRasterT2(float particle74, float particle75, float particle76) {}
    /** Null angular fields mean the original mode2 does not write them. */
    record OriginalStripDraw(int nativePrimitiveMode, int primitiveCount, int vertexCount,
                             int firstVertex, Float particle69, Float particle70) {}

    private NativeSolarGrenadeSourceGeometry() {}

    /** Exact owned A77F/372C1 source layouts: VB0 POSITION/NORMAL/TANGENT each
     * R16G16B16A16_SNORM, 24-byte record; VB1 UV R16G16_SNORM, 4-byte record.
     * Preserve POSITION.w separately for the original skinning address branch. */
    static OriginalEntityVertex entityVertex(String sourceModel, byte[] originalVertex0,
                                             byte[] originalVertex1, int originalVertexIndex) {
        if (!"80C308CB".equals(sourceModel) && !"80C3339B".equals(sourceModel))
            throw new IllegalArgumentException("Unowned Solar entity model");
        if (originalVertex0==null || originalVertex1==null || originalVertex0.length%24!=0
            || originalVertex1.length%4!=0 || originalVertexIndex<0
            || originalVertexIndex>=originalVertex0.length/24 || originalVertexIndex>=originalVertex1.length/4)
            throw new IllegalArgumentException("Incomplete source entity vertex streams");
        var vb0=ByteBuffer.wrap(originalVertex0).order(ByteOrder.LITTLE_ENDIAN);
        var vb1=ByteBuffer.wrap(originalVertex1).order(ByteOrder.LITTLE_ENDIAN);
        int offset=originalVertexIndex*24;
        return new OriginalEntityVertex(snorm(vb0,offset,4),snorm(vb0,offset+8,4),snorm(vb0,offset+16,4),
            snorm(vb1,originalVertexIndex*4,2),vb0.getShort(offset+6));
    }

    /** Original 778720 descriptor37 producer and 22EFF0 encoder. Native global
     * 302F9C0 is initialized from immutable 21D61F0 to four lanes of .5 by39820.
     * The supplied quaternion is the actual source birth transform. */
    static float[] birthAngles(float[] originalQuaternion, OriginalMath originalMath) {
        if (originalQuaternion==null || originalQuaternion.length!=4 || originalMath==null)
            throw new IllegalArgumentException("Missing original birth quaternion or native math backend");
        for (float value:originalQuaternion) finite(value);
        float x=originalQuaternion[0],y=originalQuaternion[1],z=originalQuaternion[2],w=originalQuaternion[3];
        float directionX=(x*z+y*w)*2.0f;
        float directionY=(y*z-x*w)*2.0f;
        float directionZ=((w*w-0.5f)+z*z)*2.0f;
        return new float[]{originalMath.atan2f(directionY,directionX),
            originalMath.atan2f(-directionZ,originalMath.lengthXYZ(directionX,directionY,0.0f))};
    }

    /** Original 76F220 adjacency postpass. It retains the native 16KiB chunk
     * overlap and terminal current+(current-previous) operation order. Source
     * VM/host stages must supply all other bank1 scalars before this conversion. */
    static float[] joinHistory(SegmentFields layout, float[] completeOriginalBank1,
                               int originalRecordCount, SourceHistoryFlags sourceFlags,
                               OriginalMath originalMath) {
        if (layout==null || completeOriginalBank1==null || originalRecordCount<0
            || completeOriginalBank1.length!=(long)originalRecordCount*layout.scalarStride() || sourceFlags==null)
            throw new IllegalArgumentException("Incomplete original segment history");
        if (!sourceFlags.joinFromOwnerBit18() || originalRecordCount<=1) return completeOriginalBank1;
        float[] result=completeOriginalBank1.clone();
        if (sourceFlags.originalDistanceBranch() && originalMath==null)
            throw new IllegalArgumentException("Missing original native segment distance backend");
        int maximumRecords=0x4000/layout.byteStride(), first=0, remaining=originalRecordCount;
        while (remaining>0) {
            int chunk=Math.min(remaining,maximumRecords);
            for (int i=0; i<chunk-1; i++) {
                int destination=(first+i)*layout.scalarStride()+layout.next();
                int source=(first+i+1)*layout.scalarStride()+layout.center();
                System.arraycopy(result,source,result,destination,3);
            }
            if (remaining<=maximumRecords) {
                int current=(first+chunk-1)*layout.scalarStride();
                int previous=current-layout.scalarStride();
                float dx=result[current+layout.center()]-result[previous+layout.center()];
                float dy=result[current+layout.center()+1]-result[previous+layout.center()+1];
                float dz=result[current+layout.center()+2]-result[previous+layout.center()+2];
                result[current+layout.next()]=dx+result[current+layout.center()];
                result[current+layout.next()+1]=dy+result[current+layout.center()+1];
                result[current+layout.next()+2]=dz+result[current+layout.center()+2];
                if (sourceFlags.originalDistanceBranch())
                    result[current+layout.distance()]=originalMath.lengthXYZ(dx,dy,dz)+result[previous+layout.distance()];
                break;
            }
            first+=chunk-1;
            remaining-=chunk-1;
        }
        return result;
    }

    /** Current38E8C0 writes source count, uint8 stride and signed offset/16 to
     * Particle74/75/76. Caller supplies the selected original source descriptor;
     * this method chooses no buffer or draw phase. Original0x57/66 binds its
     * original SRV at VS t2; runtime admission still requires the whole skill. */
    static OriginalRasterT2 rasterT2(SegmentFields layout,int originalRecordCount,
                                     int originalStrideVec4,int originalByteOffset) {
        if (layout==null || originalRecordCount<0 || originalStrideVec4!=layout.rows()
            || originalStrideVec4>255)
            throw new IllegalArgumentException("Original t2 source count or stride differs");
        return new OriginalRasterT2((float)originalRecordCount,(float)originalStrideVec4,
            (float)(originalByteOffset/16));
    }

    /** Current1912470: mode2 emits one strip; mode4 reads real program+150 and
     * sets source Particle69/70 for each angular slice.493240 converts strip
     * primitiveCount=2*N-2 to the actual Draw vertexCount=2*N. No slice count
     * is invented, and mode2 leaves angular input writes absent. */
    static List<OriginalStripDraw> sourceStripDraws(SegmentFields layout,byte[] originalProgram,
                                                   int originalRecordCount) {
        return sourceStripDraws(layout,originalProgram==null?null:ByteBuffer.wrap(originalProgram),originalRecordCount);
    }
    static List<OriginalStripDraw> sourceStripDraws(SegmentFields layout,ByteBuffer originalProgram,
                                                   int originalRecordCount) {
        if (layout==null || originalProgram==null || originalProgram.limit()<0x158
            || Byte.toUnsignedInt(originalProgram.get(0x154))!=layout.geometryMode()
            || Byte.toUnsignedInt(originalProgram.get(0x14c))!=layout.rows() || originalRecordCount<0)
            throw new IllegalArgumentException("Missing matching original geometry program");
        if (originalRecordCount<=1) return List.of();
        return stripDraws(layout.geometryMode()-2,Byte.toUnsignedInt(originalProgram.get(0x150)),
                originalRecordCount,originalRecordCount);
    }

    /** 1912470 dispatches mode 6 to 1912D00. The source keeps group count
     * and arena offset fixed, and advances the first vertex by two per row. */
    static List<OriginalStripDraw> endpointStripDraws(ByteBuffer program,int recordCount,int span) {
        int style=program.get(0x155);
        if(span<2||recordCount<0||recordCount%span!=0)
            throw new IllegalArgumentException("Incomplete original endpoint strip");
        return stripDraws(style,Byte.toUnsignedInt(program.get(0x150)),recordCount,span);
    }

    private static List<OriginalStripDraw> stripDraws(int style,int slices,int count,int span){
        if(style<0||style>2||count==0)return List.of();
        int slicesPerStrip=style==0?1:slices;
        if(slicesPerStrip==0)return List.of();
        int vertices=Math.multiplyExact(span,2);
        var draws=new ArrayList<OriginalStripDraw>(Math.multiplyExact(count/span,slicesPerStrip));
        float step=1f/slicesPerStrip;
        for(int first=0;first<count;first+=span){
            for(int slice=0;slice<slicesPerStrip;slice++){
                Float start=style==0?null:slice*step;
                Float end=style==2?(slice+1)*step:null;
                draws.add(new OriginalStripDraw(5,vertices-2,vertices,Math.multiplyExact(first,2),start,end));
            }
        }
        return List.copyOf(draws);
    }

    private static float[] snorm(ByteBuffer source,int offset,int count) {
        float[] values=new float[count];
        for (int i=0;i<count;i++) values[i]=Math.max(-1.0f,source.getShort(offset+i*2)/32767.0f);
        return values;
    }
    private static void finite(float value) {
        if (!Float.isFinite(value)) throw new IllegalArgumentException("Nonfinite original geometry component");
    }
}
