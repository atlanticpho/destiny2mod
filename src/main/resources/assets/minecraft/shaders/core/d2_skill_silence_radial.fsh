#version 150
#moj_import <d2_skill_silence_radial_material.glsl>
uniform sampler2D SceneDepth;
uniform mat4 InverseSceneProjection;
uniform float SourceUnitsPerBlock;
uniform vec2 ScreenSize;
in vec2 sourceUv;
in float sourceVisibility,sourceOpacity,sourceClipW;
out vec4 fragColor;
void main(){
    vec2 uv=gl_FragCoord.xy/ScreenSize;
    float depth=texelFetch(SceneDepth,ivec2(gl_FragCoord.xy),0).r;
    vec4 scenePosition=InverseSceneProjection*vec4(uv*2.0-1.0,depth*2.0-1.0,1.0);
    float sceneLinearDepth=abs(scenePosition.z/scenePosition.w)*SourceUnitsPerBlock;
    fragColor=d2SilenceRadial(sourceUv,sourceVisibility,sourceOpacity,sourceClipW,
        sceneLinearDepth,vec3(1.0),1.0,1.0);
}
