package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Exact default-attack/flight/contact routes. MC contact frame is explicit. */
final class NativeHammerOfSolAttackRouteSources {
 static final List<NativeSolarRoutes.Definition> ALL=List.of(new NativeSolarRoutes.Definition(0x80C3D644,List.of(new NativeSolarRoutes.Group(9936,0,1,0,1,63),new NativeSolarRoutes.Group(9942,1,1,1,1,95)),List.of(new NativeSolarRoutes.Route(9968,0,0,1,63,0x811C9DC5,255),new NativeSolarRoutes.Route(9984,1,1,1,95,0x811C9DC5,255)),List.of(NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY),List.of(63,95),List.of(NativeSolarWork33.Pose.IDENTITY)),
new NativeSolarRoutes.Definition(0x80C3D65A,List.of(new NativeSolarRoutes.Group(9488,0,1,0,1,63),new NativeSolarRoutes.Group(9494,1,1,1,1,60),new NativeSolarRoutes.Group(9500,2,1,2,1,95),new NativeSolarRoutes.Group(9506,3,1,3,1,63)),List.of(new NativeSolarRoutes.Route(9536,0,0,1,63,0x811C9DC5,255),new NativeSolarRoutes.Route(9552,2,1,1,60,0xF15FD254,255),new NativeSolarRoutes.Route(9568,1,2,1,95,0x811C9DC5,255),new NativeSolarRoutes.Route(9584,0,3,1,63,0x811C9DC5,255)),List.of(NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY),List.of(63,60,95,63),List.of(NativeSolarWork33.Pose.IDENTITY)),
new NativeSolarRoutes.Definition(0x80C35DC6,List.of(),List.of(),List.of(),List.of(),List.of()),
new NativeSolarRoutes.Definition(0x80C3D664,List.of(new NativeSolarRoutes.Group(16608,0,1,0,1,63),new NativeSolarRoutes.Group(16614,1,1,1,1,63),new NativeSolarRoutes.Group(16620,2,1,2,1,95),new NativeSolarRoutes.Group(16626,3,1,3,1,63)),List.of(new NativeSolarRoutes.Route(16656,0,0,1,63,0x811C9DC5,255),new NativeSolarRoutes.Route(16672,0,1,1,63,0x811C9DC5,255),new NativeSolarRoutes.Route(16688,1,2,1,95,0x811C9DC5,255),new NativeSolarRoutes.Route(16704,11,3,1,63,0x811C9DC5,255)),List.of(NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY),List.of(63,63,95,63),List.of(NativeSolarWork33.Pose.IDENTITY)),
new NativeSolarRoutes.Definition(0x80C3D666,List.of(new NativeSolarRoutes.Group(7152,0,1,0,1,63),new NativeSolarRoutes.Group(7158,1,1,1,1,95)),List.of(new NativeSolarRoutes.Route(7184,0,0,1,63,0x811C9DC5,255),new NativeSolarRoutes.Route(7200,1,1,1,95,0x811C9DC5,255)),List.of(NativeSolarWork33.Pose.IDENTITY,NativeSolarWork33.Pose.IDENTITY),List.of(63,95),List.of(NativeSolarWork33.Pose.IDENTITY)),
new NativeSolarRoutes.Definition(0x80C3D668,List.of(new NativeSolarRoutes.Group(3456,0,1,0,1,63)),List.of(new NativeSolarRoutes.Route(3488,0,0,1,63,0x811C9DC5,255)),List.of(NativeSolarWork33.Pose.IDENTITY),List.of(63),List.of()));
 static NativeSolarRoutes.Definition require(int sequence){
        for(var route:ALL)if(route.sequence()==sequence)return route;
        throw new java.util.NoSuchElementException();
    }
    private static final NativeSolarSockets.Definition ATTACK_SOCKET=new NativeSolarSockets.Definition(0x80C38BC1,0x808081A9,0x811C9DC5,new NativeSolarSockets.PoseRequirement(1,-1,0),List.of(new NativeSolarSockets.Row(768,0,0,0xF15FD254,NativeSolarWork33.Pose.fromBits(0x00000000,0x00000000,0xBF3504F4,0x3F3504F2,0xB28CCCCD,0x00000000,0xBD6165EA,0x3F7FFFFE))));
    static NativeSolarSockets.Definition socket(int component){return switch(component){
        case 0x80C38BC1->ATTACK_SOCKET;
        case 0x80C38C27->NativeHammerOfSolCastHeldRouteSources.HELD_SOCKET;
        default->throw new IllegalArgumentException("Unknown source socket");};}
 static NativeSolarSockets.Definition socketForSequence(int sequence){return socket(switch(sequence){case 0x80C3D644->0x80C38C27; case 0x80C3D65A->0x80C38BC1; case 0x80C35DC6->0x80C38BC1; default->throw new IllegalArgumentException("No source socket mapping");});}
 private NativeHammerOfSolAttackRouteSources(){}
}
