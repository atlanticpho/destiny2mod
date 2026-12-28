package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

/** All eleven selected current Work34 declarations and six original volume
 * projections. MC owns storage/receiver transport; original material programs,
 * transform branches, durations and null declarations remain source data.
 */
final class NativeFistsSurfaceProjection {
    private static final HexFormat HEX=HexFormat.of().withUpperCase();
    private record Key(int sequence,int work) {}
    private record Work(int resource,int selector,Projection projection) {}
    private static final class Projection {
        final int type,flags;
        final String material;
        final float duration;
        final float[] offset,extent;
        Projection(ByteBuffer source) {
            type=source.getInt(0);material=HEX.toHexDigits(source.getInt(4));
            duration=source.getFloat(0x50);flags=Byte.toUnsignedInt(source.get(0x5e));
            offset=new float[]{source.getFloat(0x40),source.getFloat(0x44),source.getFloat(0x48),0};
            float base=source.getFloat(0x28);
            extent=new float[]{base*source.getFloat(0x30),base*source.getFloat(0x34),base*source.getFloat(0x38)};
        }
    }
    record Sources(Map<Key,Work> works,Set<String> materials) {
        Sources {works=Map.copyOf(works);materials=Set.copyOf(materials);}
    }
    private static final Sources EMPTY=new Sources(Map.of(),Set.of());
    private static volatile Sources installed=EMPTY;
    static void install(NativeSolarSourceAssets assets)throws IOException {
        install(assets.parameter("arc_fists_surface_work34"));
    }
    static void install(JsonObject source)throws IOException {
        installed=prepare(source);
    }
    static Sources prepare(JsonObject source)throws IOException {
        var works=new LinkedHashMap<Key,Work>();
        var resources=new LinkedHashMap<Integer,Projection>();
        var supplied=source.getAsJsonObject("resources");
        var materials=new LinkedHashSet<String>();
        for(var v:source.getAsJsonArray("works")) {
            var row=v.getAsJsonObject();var key=new Key(hex(row.get("sequence").getAsString()),row.get("work").getAsInt());
            var runtime=bytes(row.get("original_runtime40").getAsString());
            if(runtime.capacity()!=40||runtime.getLong(0x18)!=-1L)throw new IOException("Original6949 invalid weak handle initialization required");
            var original=bytes(row.get("raw256").getAsString());
            if(original.capacity()!=256||original.get(0x1c)!=34||original.getInt(0x24)!=0||original.get(0xf8)!=0)
                throw new IOException("Unsupported source Work34 branch: "+key);
            int resource=original.getInt(0x20),selector=original.getInt(0x24);
            var projection=resource==-1?null:resources.get(resource);
            if(resource!=-1&&projection==null) {
                String tag=HEX.toHexDigits(resource);
                var definition=supplied.getAsJsonObject(tag);
                if(definition==null)throw new IOException("Missing projection resource for "+key);
                var bytes=bytes(definition.get("original112").getAsString());
                if(bytes.capacity()!=112)throw new IOException("Complete original projection resource required: "+tag);
                boolean attached=bytes.get(0x5e)==0x34&&bytes.getInt(0)==6&&bytes.getInt(8)==0x80C2F3D5;
                boolean crystal=bytes.get(0x5e)==0x18&&bytes.get(0x5f)==0&&bytes.getInt(0)==1
                        &&bytes.getInt(4)==0x80C3BC2E&&bytes.getInt(8)==0x80C3A5BC;
                if(!crystal&&((bytes.get(0x5e)!=4&&bytes.get(0x5e)!=20&&!attached)||bytes.get(0x5f)!=1)||bytes.getFloat(0x54)!=0)
                    throw new IOException("Unsupported source projection transform: "+tag);
                projection=new Projection(bytes);resources.put(resource,projection);
            }
            if(projection!=null)materials.add(projection.material);
            if(works.putIfAbsent(key,new Work(resource,selector,projection))!=null)throw new IOException("Duplicate original surface Work34");
        }
        return new Sources(works,materials);
    }
    static Set<String> requiredMaterials(){return installed.materials();}
    static void clearSources(){installed=EMPTY;}
    private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
    private static ByteBuffer bytes(String s){return ByteBuffer.wrap(HexFormat.of().parseHex(s)).order(ByteOrder.LITTLE_ENDIAN);}
    interface ActualHost {
        Object actualAllocation();
        default boolean receiverPlaneAnchor(){return false;}
        Object actualPaidOwner();
        int sequence();
        NativeSolarMcSpace space();
        NativeSolarFloatMath math();
        /** A real selector0 publication of this exact surface child allocation. */
        NativeSolarWork33.Pose originalPose(int selector);
        /** Real MC source-owner state. Never inferred from player visibility. */
        boolean sourceSequence380EqualsOne();
        /** The actual child context, queried only for material-consumed keys. */
        float[] actualMaterialChannel(int key);
    }
    static final class Stamp {
        final long id;final ActualHost host;final int sequence,work,resource,type;
        final String material;final float[] quaternion,position,extent;
        final double birth;final float duration,radius;final int sourceFlags;
        boolean rendererPublished;long drawReturns;
        Stamp(long id,ActualHost host,int work,int resource,Projection source,float[] q,float[] p,float[] e,double birth,float radius) {
            this.id=id;this.host=host;this.sequence=host.sequence();this.work=work;this.resource=resource;
            type=source.type;material=source.material;quaternion=q.clone();position=p.clone();extent=e.clone();
            this.birth=birth;duration=source.duration;this.radius=radius;sourceFlags=source.flags;
        }
        float age(double actualWorldSeconds){return(float)(actualWorldSeconds-birth);}
        Map<String,Object> snapshot(double now){var x=new LinkedHashMap<String,Object>();x.put("stamp",id);x.put("actual_allocation",String.valueOf(host.actualAllocation()));x.put("actual_paid_owner",String.valueOf(host.actualPaidOwner()));x.put("sequence",HEX.toHexDigits(sequence));x.put("work",work);x.put("source_resource",HEX.toHexDigits(resource));x.put("material",material);x.put("source_flags5e",sourceFlags);x.put("source_type",type);x.put("pose_selector",0);x.put("birth_world_seconds",birth);x.put("source_duration",duration);x.put("source_age",age(now));x.put("quaternion",quaternion.clone());x.put("position",position.clone());x.put("extent",extent.clone());x.put("source_radius",radius);x.put("renderer_published",rendererPublished);x.put("actual_GL_returns",drawReturns);return x;}
    }
    /** One real MC world owns this pool and RNG. Do not recreate it per cast.
     * Original pool coalescing/eviction is represented by independent MC stamp
     * storage; it is not claimed to be a captured D2 global allocation domain.
     */
    static final class Pool {
        private final Object actualWorld;
        private final Map<Long,Stamp> stamps=new LinkedHashMap<>();
        private int random=0xDEADBEEF,frameRequests;private long serial,frame=-1;private double now=Double.NaN;
        Pool(Object actualWorld){this.actualWorld=Objects.requireNonNull(actualWorld);}
        void beginFrame(Object world,long actualFrame,double actualWorldSeconds) {
            if(world!=actualWorld||!Double.isFinite(actualWorldSeconds)||(!Double.isNaN(now)&&actualWorldSeconds<now))throw new IllegalStateException("Actual monotonic same-world source clock required");
            if(actualFrame!=frame){frameRequests=0;frame=actualFrame;}now=actualWorldSeconds;
            stamps.values().removeIf(stamp -> stamp.age(now) > stamp.duration);
        }
        private float originalRandomHalfAngle() {
            random=random*0x19660D+0x3C6EF35F;
            float angle=(float)(random>>>16)*Float.intBitsToFloat(0x37800080);
            angle*=Float.intBitsToFloat(0x40C90FDB);return angle*Float.intBitsToFloat(0x3F000000);
        }
        private Stamp start(ActualHost host,int work,int resource,Projection source,int selector) {
            if(Double.isNaN(now)||frame<0)throw new IllegalStateException("Real frame clock must precede source Work34 start");
            // FD9B10 executes before FD9200's actual per-frame request cap.
            var pose=Objects.requireNonNull(host.originalPose(selector),"Actual source projection pose absent");
            float[] q=NativeSolarSpawnTransform.fromOriginalForwardUp(new float[]{0,-1,0,0},new float[]{1,0,0,0},host.math());
            float half=originalRandomHalfAngle();
            // FDA000..FDA04B normalizes even the original literal +X axis.
            float estimate=host.math().reciprocalSqrtEstimate(1.0f),product=estimate*estimate;
            product*=.5f;float axis=(.5f-product)*estimate+estimate;
            if(Float.isNaN(axis))axis=estimate;
            var randomQ=new float[]{axis*host.math().sine(half),0,0,host.math().cosine(half)};
            q=NativeSolarSpawnTransform.composeUnnormalized(randomQ,q);
            q=NativeSolarSpawnTransform.composeUnnormalized(pose.rotation(),q);
            var p=pose.positionScale();
            var local=source.offset;
            if(host.receiverPlaneAnchor()){
                // MC clips exactly at the visible face. On a planar receiver
                // z = half depth gives zero coverage (1 - 4*z*z). Locate the
                // authored box by its mid-plane instead of its outer face.
                local=local.clone();
                local[2]+=source.extent[2]*.5f;
            }
            var offset=NativeSolarSpawnTransform.rotate(q,local);
            for(int i=0;i<3;i++)p[i]+=offset[i];
            var e=source.extent;
            float squared=e[0]*e[0]+e[1]*e[1];squared+=e[2]*e[2];
            float radius=host.math().squareRoot(squared)*.5f+Float.intBitsToFloat(0x3C23D70A);
            if(frameRequests==128)return null;frameRequests++;
            var stamp=new Stamp(++serial,host,work,resource,source,q,p,e,now,radius);stamps.put(stamp.id,stamp);return stamp;
        }
        boolean hasStamps(){return !stamps.isEmpty();}
        List<Stamp> stamps(){return List.copyOf(stamps.values());}
        double actualWorldSeconds(){return now;}
        void actualRendererReturn(Stamp stamp){if(stamps.get(stamp.id)!=stamp)throw new IllegalStateException("Projection allocation changed during draw");stamp.rendererPublished=true;stamp.drawReturns++;}
        private void dispose28(Stamp stamp) {
            if(stamp==null||stamps.get(stamp.id)!=stamp)return;
            // Current18FEEE0 flags04/14 keeps already-consumed independent decals.
            // The MC field owns its 0x34 projector and the two local curve values.
            if(!stamp.rendererPublished||stamp.sourceFlags==0x34||stamp.sourceFlags==0x18)stamps.remove(stamp.id);
        }
        void clearActualWorld(Object world,String reason) {
            if(world!=actualWorld)throw new IllegalArgumentException("Different projection world");
            stamps.clear();
        }
        boolean released(){return stamps.isEmpty();}
        Map<String,Object> snapshot(){return Map.of("source_global_random_bits",HEX.toHexDigits(random),"actual_frame",frame,"actual_world_seconds",now,"stamps",stamps.values().stream().map(s->s.snapshot(now)).toList(),"native_global_pool_identity_captured",false,"native_global_coalescing_recreated",false,"MC_receiver_adapter",true);}
    }
    static final class Unit {
        private final ActualHost host;private final Pool pool;private final int work,resource,selector;private final Projection source;
        private Stamp stamp;private boolean started,disposed;private String reason="not_started";
        Unit(ActualHost host,Pool pool,int work) {
            this(host,pool,work,installed);
        }
        Unit(ActualHost host,Pool pool,int work,Sources prepared) {
            this.host=Objects.requireNonNull(host);this.pool=Objects.requireNonNull(pool);this.work=work;
            var definition=Objects.requireNonNull(prepared.works().get(new Key(host.sequence(),work)),"Undeclared source Work34");
            resource=definition.resource();selector=definition.selector();source=definition.projection();
        }
        NativeSolarSequenceOwner.Callbacks callbacks(){return new NativeSolarSequenceOwner.Callbacks(null,(i,state,elapsed)->start08(),null,null,null,null);}
        private void start08() {
            if(started)throw new IllegalStateException("Same source Work34 unit started twice");started=true;
            if(resource==-1){reason="original_null_resource_return_18FF154";return;}
            if(host.sourceSequence380EqualsOne()){reason="original_sequence_380_suppression";return;}
            stamp=pool.start(host,work,resource,source,selector);reason=stamp==null?"original_frame_request_capacity_128":"actual_source_stamp_created";
        }
        // A zero-duration child can finish during catch-up before the first
        // world draw. Keep the request owner until submission or source expiry.
        boolean pendingRenderer(){return stamp!=null&&!stamp.rendererPublished&&pool.stamps.get(stamp.id)==stamp;}
        /** Called on actual sequence teardown, never on each Work END. */
        void disposeOriginal28(){if(disposed)return;disposed=true;pool.dispose28(stamp);}
        Map<String,Object> snapshot(){return Map.of("sequence",HEX.toHexDigits(host.sequence()),"work",work,"source_resource",HEX.toHexDigits(resource),"started",started,"slot28_disposed",disposed,"reason",reason,"stamp",stamp==null?-1:stamp.id);}
    }
}
