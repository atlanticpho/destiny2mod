#version 150
#moj_import <d2_skill_silence_geometry.glsl>
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat, ProjMat, SourceFrame;
uniform float SourceUnitsPerBlock;
uniform vec3 CameraRight, CameraUp, CameraForward;
uniform vec4 P0,P1,P2,P3,P4,P5,P6,P7,P8,P9;
out vec4 sourceUvAlphaClip,sourceWarpTransform,sourceColorTransform;
out vec3 sourceNormal;
out float sourceWarpStrength,sourceAtlasPhase,sourceOpacity,sourceTint;
void main(){
    vec4 p[10]=vec4[10](P0,P1,P2,P3,P4,P5,P6,P7,P8,P9);
    mat4 frame=SourceFrame;frame[3]=vec4(Position*SourceUnitsPerBlock,1.0);
    mat4 sourceView=ModelViewMat;sourceView[3].xyz*=SourceUnitsPerBlock;
    mat4 sourceProjection=ProjMat;sourceProjection[3]*=SourceUnitsPerBlock;
    int corner=(UV0.x>0.5?2:0)+(UV0.y>0.5?1:0);
    // Source106=.3 corresponds to original ParticleExtern71=0. Original
    // v5.z is birth ordinal; it is never replaced with an elapsed clock.
    D2SilenceVertex source=d2SilenceVertex(corner,p,frame,vec3(0.0),
        CameraRight,CameraUp,CameraForward,sourceProjection*sourceView,1.0,1.0,0.3);
    gl_Position=source.clip;
    sourceUvAlphaClip=source.v0;sourceNormal=source.v1.xyz;
    sourceWarpTransform=source.v3;sourceColorTransform=source.v4;
    sourceWarpStrength=source.v6.w;sourceAtlasPhase=source.v7.y;
    sourceOpacity=source.v8.x;sourceTint=source.v8.y;
}
