package com.atlanticpho.destiny2mod.client.render;

/** Original1646680; unnormalized quaternion and rotate-before-scale position. */
final class NativeSolarSocketMath {
    private NativeSolarSocketMath() {}

    static NativeSolarWork33.Pose compose(NativeSolarWork33.Pose parent,NativeSolarWork33.Pose local) {
        float dot=((parent.qy*local.y)+(parent.qx*local.x))+(parent.qz*local.z); //1646710.x
        float weight=(parent.qw*parent.qw)-0.5f; //164671A.x
        float hx=((dot*parent.qx)+(weight*local.x))+(((local.z*parent.qy)-(local.y*parent.qz))*parent.qw); //164674B.x
        float hy=((dot*parent.qy)+(weight*local.y))+(((local.x*parent.qz)-(local.z*parent.qx))*parent.qw); //164674B.y
        float hz=((dot*parent.qz)+(weight*local.z))+(((local.y*parent.qx)-(local.x*parent.qy))*parent.qw); //164674B.z
        return new NativeSolarWork33.Pose(
                ((((local.qw*parent.qx)+(local.qx*parent.qw))+(local.qz*parent.qy))-(local.qy*parent.qz)),
                ((((local.qw*parent.qy)+(local.qy*parent.qw))+(local.qx*parent.qz))-(local.qz*parent.qx)),
                ((((local.qw*parent.qz)+(local.qz*parent.qw))+(local.qy*parent.qx))-(local.qx*parent.qy)),
                ((((-(local.qx*parent.qx))+(local.qw*parent.qw))+(-(local.qy*parent.qy)))-(local.qz*parent.qz)),
                (((hx+hx)*parent.scale)+parent.x),
                (((hy+hy)*parent.scale)+parent.y),
                (((hz+hz)*parent.scale)+parent.z),
                ((local.scale*parent.scale)+0f));
    }

    static NativeSolarWork33.Pose correctedSelected(NativeSolarWork33.Pose base,NativeSolarWork33.Pose external,NativeSolarWork33.Pose selected) {
        float inverseW=0f-base.qw; //88270.w
        float baseDot=((base.y*base.qy)+(base.x*base.qx))+(base.z*base.qz); //882C2.x
        float baseWeight=(inverseW*inverseW)-0.5f; //882CE.x
        float inverseScale=1f/base.scale; //88306.x
        float negativeScale=0f-inverseScale; //8830C.x
        float baseX=((baseDot*base.qx)+(baseWeight*base.x))+(((base.qy*base.z)-(base.qz*base.y))*inverseW); //88316.x
        float baseY=((baseDot*base.qy)+(baseWeight*base.y))+(((base.qz*base.x)-(base.qx*base.z))*inverseW); //88316.y
        float baseZ=((baseDot*base.qz)+(baseWeight*base.z))+(((base.qx*base.y)-(base.qy*base.x))*inverseW); //88316.z
        float ix=(baseX+baseX)*negativeScale; //88320.x
        float iy=(baseY+baseY)*negativeScale; //88320.y
        float iz=(baseZ+baseZ)*negativeScale; //88320.z
        float externalDot=((iy*external.qy)+(ix*external.qx))+(iz*external.qz); //8836E.x
        float externalWeight=(external.qw*external.qw)-0.5f; //88378.x
        float tx=((externalDot*external.qx)+(externalWeight*ix))+(((external.qy*iz)-(external.qz*iy))*external.qw); //883BD.x
        float ty=((externalDot*external.qy)+(externalWeight*iy))+(((external.qz*ix)-(external.qx*iz))*external.qw); //883BD.y
        float tz=((externalDot*external.qz)+(externalWeight*iz))+(((external.qx*iy)-(external.qy*ix))*external.qw); //883BD.z
        float scale=(inverseScale*external.scale)+0f; //883E6.w
        float qx=(((external.qx*inverseW)+(external.qw*base.qx))+(external.qy*base.qz))-(external.qz*base.qy); //8841E.x
        float qy=(((external.qy*inverseW)+(external.qw*base.qy))+(external.qz*base.qx))-(external.qx*base.qz); //8841E.y
        float qz=(((external.qz*inverseW)+(external.qw*base.qz))+(external.qx*base.qy))-(external.qy*base.qx); //8841E.z
        float qw=(((-(external.qx*base.qx))+(external.qw*inverseW))+(-(external.qy*base.qy)))-(external.qz*base.qz); //8841E.w
        float selectedDot=((selected.y*qy)+(selected.x*qx))+(selected.z*qz); //88453.x
        float selectedWeight=(qw*qw)-0.5f; //88456.x
        float hx=((selectedDot*qx)+(selectedWeight*selected.x))+(((qy*selected.z)-(qz*selected.y))*qw); //884C3.x
        float hy=((selectedDot*qy)+(selectedWeight*selected.y))+(((qz*selected.x)-(qx*selected.z))*qw); //884C3.y
        float hz=((selectedDot*qz)+(selectedWeight*selected.z))+(((qx*selected.y)-(qy*selected.x))*qw); //884C3.z
        return new NativeSolarWork33.Pose(
                ((((selected.qw*qx)+(qw*selected.qx))+(selected.qz*qy))-(selected.qy*qz)),
                ((((selected.qw*qy)+(qw*selected.qy))+(selected.qx*qz))-(selected.qz*qx)),
                ((((selected.qw*qz)+(qw*selected.qz))+(selected.qy*qx))-(selected.qx*qy)),
                ((((-(selected.qx*qx))+(qw*selected.qw))+(-(selected.qy*qy)))-(selected.qz*qz)),
                (((hx+hx)*scale)+(((tx+tx)*external.scale)+external.x)),
                (((hy+hy)*scale)+(((ty+ty)*external.scale)+external.y)),
                (((hz+hz)*scale)+(((tz+tz)*external.scale)+external.z)),
                ((selected.scale*scale)+0f));
    }
}
