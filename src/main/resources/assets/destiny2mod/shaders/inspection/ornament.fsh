#version 330 core
uniform sampler2D Sampler0,Sampler1,Sampler2,Sampler3,Sampler4,Sampler5,Sampler6,Sampler7,Sampler8,Sampler9,Sampler10;
uniform vec3 light0,light1;
uniform vec4 decode;
uniform int selection;
const int NativeDye=2;
in vec3 N,T,B,V;
in vec2 uv,detailUv;
flat in int vertexSlot;
out vec4 color;
vec3 linearColor(vec3 c){return mix(c/12.92,pow((c+.055)/1.055,vec3(2.4)),step(vec3(.04045),c));}
vec3 displayColor(vec3 c){c=max(c,vec3(0));return mix(12.92*c,1.055*pow(c,vec3(1.0/2.4))-.055,step(vec3(.0031308),c));}
#moj_import <destiny2_native_lighting.glsl>
#moj_import <destiny2_native_gbuffer.glsl>
#moj_import <destiny2_native_dye.glsl>
void main(){
    int slot=vertexSlot;
    if(selection!=0){
        vec3 m=texture(Sampler8,uv).rgb;
        float b=m.g-m.b<.00470588217?m.g:m.b;
        slot=(b>=.5?4:m.g>=.5?2:0)+(m.r>=.5?1:0);
    }
    int channel=slot/2,part=slot%2;
    vec4 dd=DyeFields[channel*21],dn=DyeFields[channel*21+1];
    vec4 albedo=texture(Sampler0,uv);
    albedo.rgb=linearColor(albedo.rgb);
    vec3 base,n;
    float rough,metal,ao,code,emission;
    nativeDyeProducer(albedo,texture(Sampler2,uv),texture(Sampler1,uv),
        dyeDiffuse(channel,detailUv*dd.xy+dd.zw),dyeNormal(channel,detailUv*dn.xy+dn.zw),
        channel,part,decode,vec4(decode.w>0.0?2.0:0.0,0,0,0),vec4(1,1,1,0),
        base,n,rough,metal,ao,code,emission);
    vec3 surface=normalize(mat3(T,B,N)*n);
    vec3 lit=nativeGearLighting(Sampler7,base,surface,normalize(V),rough,metal,ao,code,vec3(1),light0,light1);
    color=vec4(displayColor(lit+base*nativeGbufferEmission(emission)),1);
}
