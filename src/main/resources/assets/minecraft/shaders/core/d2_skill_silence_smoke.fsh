#version 150
#moj_import <d2_skill_silence_material.glsl>
uniform sampler2D SceneDepth,SceneLightmap;
uniform mat4 InverseSceneProjection;
uniform float SourceUnitsPerBlock;
uniform vec2 ScreenSize,SceneLightUv;
in vec4 sourceUvAlphaClip,sourceWarpTransform,sourceColorTransform;
in vec3 sourceNormal;
in float sourceWarpStrength,sourceAtlasPhase,sourceOpacity,sourceTint;
out vec4 fragColor;
void main(){
    vec2 uv=gl_FragCoord.xy/ScreenSize;
    float depth=texelFetch(SceneDepth,ivec2(gl_FragCoord.xy),0).r;
    vec4 scenePosition=InverseSceneProjection*vec4(uv*2.0-1.0,depth*2.0-1.0,1.0);
    float sceneLinearDepth=abs(scenePosition.z/scenePosition.w)*SourceUnitsPerBlock;
    D2SilenceInput source;
    source.uvAlphaClip=sourceUvAlphaClip;source.warpTransform=sourceWarpTransform;
    source.colorTransform=sourceColorTransform;source.warpStrength=sourceWarpStrength;
    source.atlasPhase=sourceAtlasPhase;source.opacity=sourceOpacity;source.tint=sourceTint;
    source.normal=normalize(sourceNormal);
    D2SilenceScene scene;
    scene.irradiance=texture(SceneLightmap,SceneLightUv).rgb;
    scene.directColor=vec3(0.0);scene.directDirection=vec3(0.0);scene.directPower=0.0;
    scene.occlusion=1.0;scene.colorScale=vec3(1.0);scene.exposure=1.0;
    scene.depthLayers=vec3(sceneLinearDepth,sceneLinearDepth,1.0);scene.depthCoverageScale=1.0;
    scene.fogAdd=vec3(0.0);scene.fogTransmittance=1.0;
    fragColor=d2SilenceMaterial(source,scene).target0;
}
