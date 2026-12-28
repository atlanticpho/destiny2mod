#version 150
#moj_import <d2_skill_silence_radial_geometry.glsl>
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat,ProjMat;
uniform vec3 CameraRight,CameraUp;
uniform float SourceAge,SourceOpacity;
uniform float SourceUnitsPerBlock;
out vec2 sourceUv;
out float sourceVisibility,sourceOpacity,sourceClipW;
void main(){
    int corner=(UV0.x>0.5?2:0)+(UV0.y>0.5?1:0);
    mat4 frame=mat4(1.0);frame[3]=vec4(Position*SourceUnitsPerBlock,1.0);
    mat4 sourceView=ModelViewMat;sourceView[3].xyz*=SourceUnitsPerBlock;
    mat4 sourceProjection=ProjMat;sourceProjection[3]*=SourceUnitsPerBlock;
    // Only source shader-read lanes are supplied. Center/roll are explicit MC
    // actual projectile position/zero-radian adapters, not recovered host data.
    D2SilenceRadialVertex source=d2SilenceRadialVertex(corner,
        vec4(0.0,0.0,0.0,SourceAge),vec4(0.0),vec4(0.0,SourceOpacity,0.0,0.0),
        frame,CameraRight,CameraUp,vec3(0.0),1.0,1.0);
    gl_Position=sourceProjection*sourceView*vec4(source.world,1.0);
    sourceUv=source.uv;sourceVisibility=source.visibility;
    sourceOpacity=source.opacity;sourceClipW=gl_Position.w;
    if(source.visibility<9.99999997e-7||source.opacity<9.99999997e-7)
        gl_Position=vec4(10000.0,10000.0,-10000.0,1.0);
}
