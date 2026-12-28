#version 150
uniform sampler2D Sampler0;
uniform vec4 BaseColour,EmissionColour,NoiseUV,RimParams,RimColour;
uniform vec2 Parallax,LayerWeights;
uniform float RimStrength;
in vec2 uv;
in vec3 eyePosition,N,T,B;
out vec4 fragColor;
void main(){
    // 80A5B6CB: three source noise samples at authored tangent-space depths.
    vec3 view=normalize(-eyePosition);
    float facing=dot(view,normalize(N));
    float denominator=(facing<0.0?-1.0:1.0)*max(abs(facing),.0001);
    vec2 offset=vec2(dot(view,T),dot(view,B))/denominator;
    float mask=texture(Sampler0,uv*NoiseUV.xy+NoiseUV.zw).r;
    mask+=LayerWeights.x*texture(Sampler0,(uv-Parallax.x*offset)*NoiseUV.xy+NoiseUV.zw).r;
    mask+=LayerWeights.y*texture(Sampler0,(uv-Parallax.y*offset)*NoiseUV.xy+NoiseUV.zw).r;
    vec3 emission=EmissionColour.rgb*mask+RimColour.rgb*RimStrength*clamp(facing*facing*RimParams.x+RimParams.y,0.0,1.0);
    // Source GBuffer base/emission compression, retaining hue rather than clipping cyan to white.
    vec3 combined=BaseColour.rgb+emission;
    float peak=max(combined.r,max(combined.g,combined.b));
    combined=BaseColour.rgb*(1.0-clamp(peak-1.0,0.0,1.0))+emission;
    combined/=max(1.0,max(combined.r,max(combined.g,combined.b)));
    fragColor=vec4(pow(max(combined,vec3(0)),vec3(1.0/2.2)),1);
}
