#version 150
// Original 80C3EA3D local GBuffer colour/emission/normal equations.
// Its spawn/despawn dissolve and D2 deferred lighting remain external.
uniform sampler2D Sampler0,Sampler1,Sampler2;
uniform vec4 MaskUV,MaskRemap,NormalUV,NormalRemap,DetailUV,DetailRemap;
uniform vec4 BaseColour,BaseTint,RimParams,EmissionBase,EmissionColour;
uniform float BasePower;
uniform vec3 EmissionMask;
uniform vec2 EmissionLimits;
in vec2 uv;
in vec3 eyePosition,N,T,B;
in float worldLight;
out vec4 fragColor;
void main(){
    float mask=texture(Sampler0,uv*MaskUV.xy+MaskUV.zw).g*MaskRemap.x+MaskRemap.y;
    // Original s3 is point/wrap, whereas the two other channels are linear/wrap.
    ivec2 size=textureSize(Sampler1,0);
    ivec2 point=ivec2(floor(fract(uv*NormalUV.xy+NormalUV.zw)*vec2(size)));
    vec3 n1=texelFetch(Sampler1,point,0).rgb;
    vec3 n2=texture(Sampler2,uv*DetailUV.xy+DetailUV.zw).rgb;
    vec2 xy=n1.xy*NormalRemap.x+NormalRemap.y+n2.xy*DetailRemap.x+DetailRemap.y;
    vec3 normal=normalize(T*xy.x+B*xy.y+N*sqrt(max(0.0,1.0-dot(xy,xy))));
    float facing=dot(normalize(-eyePosition),normal);
    vec3 base=BaseColour.rgb+BaseTint.rgb*min(1.0,pow(max(0.0,mask),BasePower));
    float rim=pow(clamp(facing*facing*RimParams.x+RimParams.y,0.0,1.0),RimParams.z);
    float strength=clamp(rim*pow(max(0.0,EmissionMask.y*mask+EmissionMask.x),EmissionMask.z)*RimParams.w,0.0,1.0);
    vec3 emission=clamp(EmissionBase.rgb+EmissionColour.rgb*strength,vec3(EmissionLimits.x),vec3(EmissionLimits.y));
    // MC display adapter: diffuse albedo is lit, emission remains visible in
    // darkness. A D2 GBuffer's compressed albedo is not a final fullbright pixel.
    vec3 colour=base*worldLight+emission;
    fragColor=vec4(max(colour,vec3(0)),1.0);
}
