package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
final class NativeBarricadeRouteSources {
static final List<NativeSolarRoutes.Definition> ALL=List.of(new NativeSolarRoutes.Definition(0x80C33171,List.of(new NativeSolarRoutes.Group(23728,0,1,0,1,60),new NativeSolarRoutes.Group(23734,1,1,1,1,95),new NativeSolarRoutes.Group(23740,2,1,2,1,63),new NativeSolarRoutes.Group(23746,3,1,3,1,63),new NativeSolarRoutes.Group(23752,4,1,4,1,63),new NativeSolarRoutes.Group(23758,5,1,5,1,60)),List.of(new NativeSolarRoutes.Route(23792,2,0,1,60,0xD477036D,255),new NativeSolarRoutes.Route(23808,1,1,1,95,0x811C9DC5,255),new NativeSolarRoutes.Route(23824,12,2,1,63,0x811C9DC5,255),new NativeSolarRoutes.Route(23840,0,3,1,63,0x811C9DC5,255),new NativeSolarRoutes.Route(23856,0,4,1,63,0x811C9DC5,255),new NativeSolarRoutes.Route(23872,2,5,1,60,0x56688A66,255)),List.of(NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY),List.of(60,95,63,63,63,60),List.of(NativeSolarWork33.Pose.IDENTITY)),
new NativeSolarRoutes.Definition(0x80C32FAF,List.of(new NativeSolarRoutes.Group(23728,0,1,0,1,60),new NativeSolarRoutes.Group(23734,1,1,1,1,95),new NativeSolarRoutes.Group(23740,2,1,2,1,63),new NativeSolarRoutes.Group(23746,3,1,3,1,63),new NativeSolarRoutes.Group(23752,4,1,4,1,60),new NativeSolarRoutes.Group(23758,5,1,5,1,63)),List.of(new NativeSolarRoutes.Route(23792,2,0,1,60,0xD477036D,255),new NativeSolarRoutes.Route(23808,1,1,1,95,0x811C9DC5,255),new NativeSolarRoutes.Route(23824,0,2,1,63,0x811C9DC5,255),new NativeSolarRoutes.Route(23840,12,3,1,63,0x811C9DC5,255),new NativeSolarRoutes.Route(23856,2,4,1,60,0x56688A66,255),new NativeSolarRoutes.Route(23872,0,5,1,63,0x811C9DC5,255)),List.of(NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY),List.of(60,95,63,63,60,63),List.of(NativeSolarWork33.Pose.IDENTITY)));
static NativeSolarRoutes.Definition require(int s){
        for(int i=0;i<ALL.size();i++){
            var row=ALL.get(i);
            if(row.sequence()==s)return row;
        }
        throw new java.util.NoSuchElementException();
    }
}
