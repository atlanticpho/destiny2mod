#version 150
#moj_import <fog.glsl>
in vec3 surfacePosition;
in vec3 surfaceNormal;
in vec3 localPosition;
in vec3 lighting;
in vec2 uv;
in float distanceToEye;
uniform sampler2D Sampler0;
uniform sampler2D NormalMap;
uniform sampler2D NoiseMap;
uniform sampler2D DetailMap;
uniform vec2 Shell;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
out vec4 fragColor;
float sat(float v){return clamp(v,0.0,1.0);}
float linearRed(float x){return x<=0.04045?x/12.92:pow((x+.055)/1.055,2.4);}
void main(){
    // 621fb29c, cb0[13], [16] differ between the two cast slots.
    vec3 point=localPosition+vec3(Shell.y,0.0,0.5)+0.15*linearRed(texture(NoiseMap,uv).r);
    float radial=1.0-sqrt(sat(length(point/(vec3(.75,.75,1.0)*Shell.x))-1.0));
    vec3 n=normalize(surfaceNormal);
    vec3 dx=dFdx(surfacePosition),dy=dFdy(surfacePosition);
    vec2 du=dFdx(uv),dv=dFdy(uv);
    vec3 t=dx*dv.y-dy*du.y,b=dy*du.x-dx*dv.x;
    vec2 r=texture(NormalMap,uv).rg*2.0-1.0;
    if(min(dot(t,t),dot(b,b))>1e-15){
        float parity=sign(du.x*dv.y-du.y*dv.x);
        n=normalize(n*sqrt(max(0.0,1.0-dot(r,r)))+parity*(r.x*normalize(t)+r.y*normalize(b)));
    }
    float view=dot(n,normalize(-surfacePosition));
    float lobe=sat(view*view*.6666667+.3333333);
    vec3 glow=vec3(.015779076,.029151114,.119538434)+vec3(.11622095,.21471283,.8804616)*sat((lobe*lobe*1.3-.09)*radial);
    float z=localPosition.z*.5+.5;
    float coverage=sat(1.5*z-.125);
    float mask=sat(texture(Sampler0,uv).r+linearRed(texture(DetailMap,uv).r));
    float m=sat(.5*mask+.25*z)*coverage;
    vec3 base=(vec3(.0349,.0458,.1195)+vec3(.1917,.2285,.4775)*sat(m*1.5-.4))*coverage;
    glow*=1.0-.4*sat(m*2.0-.1);
    // MC display transfer. Block light affects the diffuse term only.
    vec3 rgb=base*lighting*lighting+glow;
    rgb=mix(12.92*rgb,1.055*pow(rgb,vec3(1.0/2.4))-.055,greaterThan(rgb,vec3(.0031308)));
    fragColor=linear_fog(vec4(rgb,1.0),distanceToEye,FogStart,FogEnd,FogColor);
}
