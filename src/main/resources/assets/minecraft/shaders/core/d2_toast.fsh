#version 150
uniform sampler2D Sampler0;
uniform int PropKind;
uniform float EffectTime;
in vec2 uv;
in vec4 tint;
in vec3 viewPosition;
in vec3 viewNormal;
out vec4 fragColor;
// Source 80C605A3 chalice Fresnel and linear colors; 80C60589 chair noise.
// D2 exposure/scene-depth are adapted to MC's resolved scene with depth testing.
void main(){
 float facing=clamp(abs(dot(normalize(viewPosition),normalize(viewNormal))),0.,1.);
 float rim=pow(1.-facing,1.7);
 float edge=clamp((1.3*rim-.3)*4.99875021,0.,1.);
 vec3 cup=vec3(.01210388,.003531999,.0012359592)+edge*vec3(.987896025,.299908996,.0287640002);
 float noise=texture(Sampler0,fract(uv+vec2(EffectTime*.025,0))).r;
 float chairMask=clamp((noise*.23-.2)+pow(1.-facing,3.),0.,1.);
 vec3 chairColor=vec3(.020901991,.0014010201,.12179816)+clamp(chairMask*5.,0.,1.)*vec3(.979098022,.251715004,-.113302998);
 vec3 rgb=PropKind==1?cup*12.:chairColor*chairMask*3.;
 // Handheld holograms use the MC presentation pass and the source mesh normals.
 if(PropKind==2)rgb=vec3(1.,.52,.15)*(.13+1.2*rim);
 fragColor=vec4(rgb*tint.a,0.);
}
