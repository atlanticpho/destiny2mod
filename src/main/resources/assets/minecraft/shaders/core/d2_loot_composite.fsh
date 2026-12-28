#version 150
uniform sampler2D Sampler0,Sampler1;
uniform float Exposure,BloomStrength;
in vec2 uv;
out vec4 fragColor;
void main(){
    vec4 body=texture(Sampler0,uv);
    vec3 light=(body.rgb+texture(Sampler1,uv).rgb*BloomStrength)*Exposure;
    float peak=max(light.r,max(light.g,light.b));
    // One hue-preserving display mapping after all native layers have blended.
    vec3 colour=light/(1.0+peak);
    fragColor=vec4(pow(max(colour,vec3(0)),vec3(1.0/2.2)),clamp(body.a,0.0,1.0));
}
