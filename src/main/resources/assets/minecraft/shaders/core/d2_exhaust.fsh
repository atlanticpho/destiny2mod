#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3,Sampler4,Sampler5,Sampler6;
uniform mat4 ModelViewMat;
uniform int Mode;
uniform vec4 Polar;
uniform vec4 Falloff;
uniform vec4 Rim;
uniform float Bias;
in vec4 tint;
in vec2 uv;
in vec4 transformUV;
in vec3 param;
in vec3 eye;
out vec4 fragColor;
// MC textures are raw PNG samples. Restore the sRGB reads declared by the materials.
vec3 linearRGB(vec3 c){
 return mix(c/12.92,pow((c+.055)/1.055,vec3(2.4)),step(vec3(.04045),c));
}
void main(){
 vec3 light;
 if(Mode>=4){
   float strength=param.z*64.;
   float a=tint.a;
   vec3 rgb=tint.rgb;
   if(Mode==5){
     a*=texture(Sampler4,vec2(fract(uv.x*.135),uv.y)).r*clamp((uv.x-.5)*.5,0.,1.);
   }else if(Mode==6){
     vec2 st=vec2(fract(uv.x*.2),uv.y);
     a*=pow(texture(Sampler5,st).r,2.2)*clamp((uv.x-.5)*.5,0.,1.);
     rgb*=linearRGB(texture(Sampler6,st).rgb);
   }
   // Untextured native pass 80C313F9 is especially sensitive to Photon
   // bloom. Integrate the transverse footprint instead of painting a solid
   // rectangular bar. Use the same MC exposure as the axial plume.
   if(Mode==4){
     float lateral=uv.y*2.-1.;
     float footprint=texture(Sampler1,fract(vec2(uv.x*.67,uv.y*.55))).r;
     a*=max(0.,1.-lateral*lateral)*footprint;
     strength*=.125;
   }
   fragColor=vec4(rgb*strength*clamp(a,0.,1.),0.);
   return;
 }
 if(Mode==0){
   // Model 80D8DAF0. Polar distortion, view falloff and fresnel from the four PS variants.
   vec2 p=uv-.5;
   float diamond=(abs(p.x)-abs(p.y))/max(abs(p.x)+abs(p.y),.000001);
   float angle=((diamond-1.)*sign(p.y)+2.)*sign(p.x)*.125;
   vec2 polar=vec2(fract(angle),dot(p,p));
   vec2 warp=linearRGB(texture(Sampler2,fract(polar)).rgb).rg*.1-.05;
   float noise=linearRGB(texture(Sampler1,fract((polar+warp)*Polar.xy+Polar.zw)).rgb).r;
   float mask=pow(texture(Sampler0,uv).r,2.2);
   float cosine=min(1.,abs(dot(normalize(mat3(ModelViewMat)*param),normalize(eye))));
   float facing=Rim.w==0.?1.:pow(clamp(cosine*cosine*Falloff.x+Falloff.y,0.,1.),Rim.w);
   float f=1.-cosine;
   vec3 response=Rim.rgb+vec3(0.,.18738,.270581)*(.99995*(.02+.98*f*f*f));
   light=response*tint.rgb*Falloff.w*clamp(mask*noise*facing*Falloff.z,0.,1.);
 }else{
   float mask=texture(Sampler3,uv).r;
   float emission=param.z*64.;
   if(Mode==2){
     // MC adapter. Break up the axial envelope with the same native
     // displacement and smoke maps used by the neighbouring flame.
     float along=transformUV.x;
     float cycle=transformUV.y;
     vec2 st=vec2(1.7*along-cycle*2.,uv.y*.6+cycle);
     vec2 bend=texture(Sampler2,fract(st)).rg-.5;
     float noise=texture(Sampler1,fract(st+bend*.27)).r;
     vec2 local=uv+bend*(.26+.35*along);
     mask=texture(Sampler3,clamp(local,vec2(0.),vec2(1.))).r;
     float coverage=clamp(noise*1.8-.21,0.,1.);
     light=tint.rgb*emission*clamp(pow(mask,1.45)*tint.a*coverage,0.,1.);
   }else{
     vec2 offset=linearRGB(texture(Sampler2,fract(uv+vec2(0.,transformUV.w))).rgb).rg-.5;
     vec3 n=linearRGB(texture(Sampler1,fract((uv+offset*param.x)*transformUV.xy+transformUV.zw)).rgb);
     float cut=pow(max(.001,param.y),2.2);
     if(Mode==3){
       vec3 rgb=max(vec3(0.),(n-cut)/max(.00001,1.-cut));
       light=tint.rgb*rgb*emission*pow(mask,2.2);
     }else{
       float alpha=clamp(pow(n.r,2.2)*mask*tint.a+Bias,0.,1.);
       light=tint.rgb*emission*alpha*max(0.,(1.-cut)/max(.00001,1.-cut));
     }
   }
 }
 if(max(light.r,max(light.g,light.b))<.000001)discard;
 // Additive world pass, scene exposure supplied by MC.
 fragColor=vec4(light*(Mode==0?.25:.125),0.);
}
