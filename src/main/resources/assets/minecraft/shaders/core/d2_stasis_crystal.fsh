#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3;
uniform sampler2D Sampler4;
in vec3 viewPos;
in vec3 n;
in vec2 uv;
in vec4 state;
in vec3 originalPosition;
uniform sampler3D CrystalNoise;
out vec4 fragColor;
float sat(float x){return clamp(x,0.,1.);}
float linearChannel(float v){return v<=.04045?v/12.92:pow((v+.055)/1.055,2.4);}
vec3 displayColor(vec3 v){
    return mix(12.92*v,1.055*pow(max(v,vec3(0)),vec3(1./2.4))-.055,greaterThan(v,vec3(.0031308)));
}
// 80C3BAF6. Derivatives recover the tangent frame in the MC vertex layout.
void main(){
    vec3 N=normalize(n);
    vec3 V=normalize(-viewPos);
    vec3 dx=dFdx(viewPos),dy=dFdy(viewPos);
    vec2 a=dFdx(uv),b=dFdy(uv);
    vec3 T=cross(dy,N)*a.x+cross(N,dx)*b.x;
    vec3 B=cross(dy,N)*a.y+cross(N,dx)*b.y;
    float inv=inversesqrt(max(1e-14,max(dot(T,T),dot(B,B))));
    vec3 tex=texture(Sampler4,uv).rgb;
    vec2 xy=tex.xy*2.988-1.5;
    vec3 mapped=normalize(N*sqrt(max(.0001,1.-dot(xy,xy)))+inv*(T*xy.x+B*xy.y));
    float planar=dot(V,N),detail=dot(V,mapped);
    float coverage=sat(state.b);
    float grain=texture(Sampler0,uv).r;
    float fissures=linearChannel(texture(Sampler1,uv*.5).r);
    float noise=texture(Sampler2,uv*vec2(2.5,1.875)).r;
    float edge=linearChannel(texture(Sampler3,uv*1.1).r);
    float mask=sat(.5*sat(grain+fissures)+.25*coverage)*sat(coverage*1.5-.125);
    float amount=sat(mask*1.5-.4);
    vec3 base=mix(vec3(.035,.046,.12),vec3(.227,.274,.598),amount);
    float facing=sat(planar*planar*(-1.176)+1.471);
    vec3 glint=vec3(.62,.669,1.)-vec3(.585,.623,.88)*facing;
    float crack=sat(-7.*mix(noise,sat(-2.*fissures+1.35),.2)+1.12+state.g);
    float light=sat(detail*detail*.6666667+.3333333);
    // Remaining life, emergence and damage are MC inputs. Source cb[39..45]
    // contributes emission separately from the diffuse pass.
    float field=sat(1.-sqrt(max(0.,(1.-state.r)*(.9+edge*.15))));
    float amplitude=sat((1.3*light*light-.09)*field);
    vec3 emission=(vec3(.016,.029,.12)+vec3(.116,.215,.88)*amplitude)*(1.-.4*sat(2.*mask-.1));
    emission+=glint*vec3(1.25,5.,5.)*crack;
    // 80A5B685 / 80C365C7 uses the same mask and normal maps, with
    // one additional BC4 volume and its own radial attenuation.
    if(state.w<0.){
        float cloud=texture(CrystalNoise,(originalPosition*.5+.5)*.4).r;
        float m=sat(sat(2.*cloud-.5)+sat(-7.*noise+1.28));
        float radial=1.-sqrt(sat(length(originalPosition+vec3(edge*.15))/.35-1.));
        float glow=sat((1.3*light*light-.09)*radial);
        emission=(vec3(.015779,.029151,.119538)+vec3(.116221,.214713,.880462)*glow)
                  *(1.-.4*sat(2.*mask-.1))*(.058382+.941618*m);
    }
    vec3 combined=emission+base*(1.-sat(max(emission.x,max(emission.y,emission.z))-1.));
    combined/=max(1.,max(combined.x,max(combined.y,combined.z)));
    fragColor=vec4(displayColor(combined),1.);
}
