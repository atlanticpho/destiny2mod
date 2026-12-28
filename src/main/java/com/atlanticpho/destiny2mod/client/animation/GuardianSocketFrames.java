package com.atlanticpho.destiny2mod.client.animation;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

/** Render-independent freshness/continuity rules. All distances are Minecraft blocks. */
public final class GuardianSocketFrames<A, L, V, K> {
    public record Point(double x, double y, double z) {
        public boolean finite() { return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z); }
        public Point add(Point other) { return new Point(x + other.x, y + other.y, z + other.z); }
        public double distanceSquared(Point other) {
            double dx=x-other.x,dy=y-other.y,dz=z-other.z;
            return dx*dx+dy*dy+dz*dz;
        }
    }
    public record Sample<A,L,V,K>(A actor,L level,V view,K socket,Point worldPosition,
                                   Point cameraPosition,Point actorPosition,long frame,
                                   double gameTime,long continuity) {}
    private record Key<V,K>(V view,K socket) {}
    private final Map<A,Map<Key<V,K>,Sample<A,L,V,K>>> actors=new IdentityHashMap<>();
    private long nextContinuity;

    /** Uses the renderer's complete matrices, including any camera inverse in FP poses. */
    public static Point transform(Matrix4fc matrix,Point point) {
        var transformed=new Vector3f((float)point.x,(float)point.y,(float)point.z).mulPosition(matrix);
        return new Point(transformed.x,transformed.y,transformed.z);
    }
    public static Point worldPosition(Matrix4fc cameraToWorld,Point cameraPosition,Point cameraOrigin) {
        return transform(cameraToWorld,cameraPosition).add(cameraOrigin);
    }

    public Optional<Sample<A,L,V,K>> capture(A actor,L level,V view,K socket,Point world,
                                            Point camera,Point actorPosition,long frame,double time) {
        if(actor==null||level==null||view==null||socket==null||!world.finite()||!camera.finite()
            ||!actorPosition.finite()||!Double.isFinite(time)){
            if(actor!=null)clear(actor);
            return Optional.empty();
        }
        var entries=actors.computeIfAbsent(actor,key->new HashMap<>());
        var key=new Key<>(view,socket);var previous=entries.get(key);
        // A missing render frame, teleport, time rewind, or a very large endpoint step breaks trails.
        boolean continuous=previous!=null&&previous.level==level&&frame>=previous.frame
            &&frame-previous.frame<=1&&time>=previous.gameTime&&time-previous.gameTime<=2
            &&actorPosition.distanceSquared(previous.actorPosition)<=4
            &&world.distanceSquared(previous.worldPosition)<=16;
        var sample=new Sample<>(actor,level,view,socket,world,camera,actorPosition,frame,time,
            continuous?previous.continuity:++nextContinuity);
        entries.put(key,sample);return Optional.of(sample);
    }
    public Optional<Sample<A,L,V,K>> current(A actor,L level,V view,K socket,long frame,double time,
                                            Point actorPosition,boolean visible) {
        var entries=actors.get(actor);if(entries==null)return Optional.empty();
        var key=new Key<>(view,socket);var sample=entries.get(key);
        boolean fresh=visible&&sample!=null&&sample.actor==actor&&sample.level==level
            &&sample.frame==frame&&Double.isFinite(time)&&time>=sample.gameTime&&time-sample.gameTime<=2
            &&actorPosition.finite()&&actorPosition.distanceSquared(sample.actorPosition)<=4;
        if(!fresh){entries.remove(key);if(entries.isEmpty())actors.remove(actor);return Optional.empty();}
        return Optional.of(sample);
    }
    public void prune(long frame) {
        actors.values().forEach(entries->entries.values().removeIf(sample->frame<sample.frame||frame-sample.frame>2));
        actors.values().removeIf(Map::isEmpty);
    }
    public void clear(A actor) { actors.remove(actor); }
    /** Do not reset the serial: consumers retaining an old trail must observe a new continuity ID. */
    public void clear() { actors.clear(); }
}
