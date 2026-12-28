#version 150
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat,ProjMat,SourceFrame;
uniform float SourceUnitsPerBlock;
uniform vec4 P0,P1,P2,P3,P4,P5,P6,P7;
// Plain source scratch arrays, not GPU uniform arrays. Only source-read rows
// below are initialized; no unbound source host banks are presented as native.
vec4 SourceVsCb0[133];
mat4 SourceProjectionView;
vec3 SourceEye;
mat4 SourceFrameWithPosition;
// Java supplies source basis in SourceFrame and camera-relative origin in
// Position. This lexical alias changes no operation in the source function.
#define SourceFrame SourceFrameWithPosition
#moj_import <d2_skill_solar_hammer_geometry.glsl>
#undef SourceFrame
out vec4 sourceUvAlphaClip,sourceWarpTransform,sourceColorTransform,sourceV5;
out float sourceOpacity;
void main(){
    SourceFrameWithPosition=SourceFrame;
    SourceFrameWithPosition[3]=vec4(Position*SourceUnitsPerBlock,1.0);
    // Keep the original function in one source-distance space. Scaling only
    // projection's translation column preserves MC NDC/depth and makes clip.w
    // a source distance; camera/view axes remain unit directions.
    mat4 sourceView=ModelViewMat;sourceView[3].xyz*=SourceUnitsPerBlock;
    mat4 sourceProjection=ProjMat;sourceProjection[3]*=SourceUnitsPerBlock;
    SourceProjectionView=sourceProjection*sourceView;
    SourceEye=vec3(0.0);
    SourceVsCb0[2]=vec4(1.0); // Explicit MC Generic visibility adapter.
    SourceVsCb0[117]=vec4(1.0,0.0,0.0,0.0); // MC Particle77=1.
    SourceVsCb0[103]=vec4(0.3,0.0,0.0,0.0); // .3-1.301*MC Particle71(0).
    SourceVsCb0[97]=vec4(0.25,0.0,0.0,0.0); // Pinned original static constant.
    SourceVsCb0[132]=vec4(1.0,0.0,0.0,0.0); // Pinned original static constant.
    vec4 p[8]=vec4[8](P0,P1,P2,P3,P4,P5,P6,P7);
    // MC QUADS UVs(00,01,11,10) select native vertex IDs(0,1,3,2).
    int corner=(UV0.x>0.5?2:0)+(UV0.y>0.5?1:0);
    D2SolarHammerVertex source=d2SolarHammerVertex(corner,p);
    gl_Position=source.clip;
    sourceUvAlphaClip=source.v0;
    sourceWarpTransform=source.v3;
    sourceColorTransform=source.v4;
    sourceV5=source.v5;
    sourceOpacity=source.w1;
}
