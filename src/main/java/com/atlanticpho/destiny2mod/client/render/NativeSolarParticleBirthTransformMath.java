package com.atlanticpho.destiny2mod.client.render;

/** Source776880 SIMD translation, preserving original component stores and rounding order. */
final class NativeSolarParticleBirthTransformMath {
    private NativeSolarParticleBirthTransformMath() {}

    // Both writable vectors are private to the caller. Attachment updates only need position.
    static void transform(NativeSolarWork33.Pose reference, NativeSolarWork33.Pose birth,
            float[] position6, float[] velocity7, float motionX, float motionY, float motionZ,
            float sourceInheritVelocity36) {
        // Reference transform, followed by the birth-space rotation. Keep the original lane reduction order.
        float inverseW=0f-reference.qw; //00776ABF.w
        float referenceWeight=(inverseW*inverseW)-0.5f; //00776B0E.x
        float referenceDot=((reference.y*reference.qy)+(reference.x*reference.qx))+(reference.z*reference.qz); //00776B3B.x
        float inverseScale=1f/reference.scale; //00776B8B.x
        float negativeScale=0f-inverseScale; //00776B95.x
        float tx=((referenceDot*reference.qx)+(referenceWeight*reference.x))+(((reference.z*reference.qy)-(reference.y*reference.qz))*inverseW); //00776B9B.x
        float ty=((referenceDot*reference.qy)+(referenceWeight*reference.y))+(((reference.x*reference.qz)-(reference.z*reference.qx))*inverseW); //00776B9B.y
        float tz=((referenceDot*reference.qz)+(referenceWeight*reference.z))+(((reference.y*reference.qx)-(reference.x*reference.qy))*inverseW); //00776B9B.z
        float birthDot=((reference.qy*birth.y)+(reference.qx*birth.x))+(reference.qz*birth.z); //00776BFB.x
        float bx=((birthDot*reference.qx)+(referenceWeight*birth.x))+(((birth.z*reference.qy)-(birth.y*reference.qz))*inverseW); //00776C2D.x
        float by=((birthDot*reference.qy)+(referenceWeight*birth.y))+(((birth.x*reference.qz)-(birth.z*reference.qx))*inverseW); //00776C2D.y
        float bz=((birthDot*reference.qz)+(referenceWeight*birth.z))+(((birth.y*reference.qx)-(birth.x*reference.qy))*inverseW); //00776C2D.z
        float qx=(((reference.qx*birth.qw)+(inverseW*birth.qx))+(reference.qy*birth.qz))-(reference.qz*birth.qy); //00776CB4.x
        float qy=(((reference.qy*birth.qw)+(inverseW*birth.qy))+(reference.qz*birth.qx))-(reference.qx*birth.qz); //00776CB4.y
        float qz=(((reference.qz*birth.qw)+(inverseW*birth.qz))+(reference.qx*birth.qy))-(reference.qy*birth.qx); //00776CB4.z
        float qw=(((-(reference.qx*birth.qx))+(inverseW*birth.qw))+(-(reference.qy*birth.qy)))-(reference.qz*birth.qz); //00776CB4.w
        float weight=(qw*qw)-0.5f; //00776D0A.x
        float positionDot=((position6[1]*qy)+(position6[0]*qx))+(position6[2]*qz); //00776D34.x
        float px=((positionDot*qx)+(weight*position6[0]))+(((position6[2]*qy)-(position6[1]*qz))*qw); //00776DC2.x
        float py=((positionDot*qy)+(weight*position6[1]))+(((position6[0]*qz)-(position6[2]*qx))*qw); //00776DC2.y
        float pz=((positionDot*qz)+(weight*position6[2]))+(((position6[1]*qx)-(position6[0]*qy))*qw); //00776DC2.z
        position6[0] = ((px+px)+(((bx+bx)*inverseScale)+((tx+tx)*negativeScale)));
        position6[1] = ((py+py)+(((by+by)*inverseScale)+((ty+ty)*negativeScale)));
        position6[2] = ((pz+pz)+(((bz+bz)*inverseScale)+((tz+tz)*negativeScale)));

        if (velocity7 == null) return;
        float velocityDot=((velocity7[1]*qy)+(velocity7[0]*qx))+(velocity7[2]*qz); //00776E0E.x
        float vx=((velocityDot*qx)+(velocity7[0]*weight))+(((velocity7[2]*qy)-(velocity7[1]*qz))*qw); //00776E3D.x
        float vy=((velocityDot*qy)+(velocity7[1]*weight))+(((velocity7[0]*qz)-(velocity7[2]*qx))*qw); //00776E3D.y
        float vz=((velocityDot*qz)+(velocity7[2]*weight))+(((velocity7[1]*qx)-(velocity7[0]*qy))*qw); //00776E3D.z
        float motionDot=((reference.qy*motionY)+(reference.qx*motionX))+(reference.qz*motionZ); //00776E57.x
        float mx=((motionDot*reference.qx)+(referenceWeight*motionX))+(((motionZ*reference.qy)-(motionY*reference.qz))*inverseW); //00776EC1.x
        float my=((motionDot*reference.qy)+(referenceWeight*motionY))+(((motionX*reference.qz)-(motionZ*reference.qx))*inverseW); //00776EC1.y
        float mz=((motionDot*reference.qz)+(referenceWeight*motionZ))+(((motionY*reference.qx)-(motionX*reference.qy))*inverseW); //00776EC1.z
        velocity7[0] = (((mx+mx)*sourceInheritVelocity36)+(vx+vx));
        velocity7[1] = (((my+my)*sourceInheritVelocity36)+(vy+vy));
        velocity7[2] = (((mz+mz)*sourceInheritVelocity36)+(vz+vz));
    }
}
