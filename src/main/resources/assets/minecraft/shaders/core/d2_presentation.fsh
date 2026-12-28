#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3;
uniform float EffectTime;
uniform int EffectKind;
uniform float Gain;
in vec2 uv;
in vec4 tint;
out vec4 fragColor;
// Original texture channels and linear mask conversion. Clocks/gain are MC adapters.
void main(){
 vec3 rgb;float a;
 if(EffectKind==4){
   float noise=texture(Sampler0,fract(uv*vec2(1.,2.)+vec2(-EffectTime*.4,0))).r;
   float stripe=texture(Sampler1,uv).r;
   float mask=texture(Sampler2,uv).r*texture(Sampler3,uv).r;
   rgb=vec3(max(0.,(noise*stripe-2.51188652e-7)*1.00000024));
   a=pow(max(0.,mask),2.2);
 }else if(EffectKind==1){
   vec2 p=uv-.5;
   vec2 q=vec2(-.5*p.y,.5*p.x)+.5;
   rgb=max(vec3(0),(texture(Sampler0,fract(q+vec2(EffectTime*.8,0))).rgb-2.51188652e-7)*1.00000024);
   a=pow(texture(Sampler1,uv).r,2.2);
 }else if(EffectKind==3){
   rgb=vec3(1.);a=pow(texture(Sampler0,uv).r,2.2);
 }else{
   rgb=vec3(1.);
   a=pow(texture(Sampler0,uv).r,2.2)*texture(Sampler1,fract(uv+vec2(EffectTime*.25,0))).r;
 }
 a*=tint.a;
 if(a<0.000001)discard;
 fragColor=vec4(rgb*tint.rgb*a*Gain,0.);
}
