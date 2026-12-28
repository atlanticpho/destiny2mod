#version 330 core
uniform sampler2D Sampler0,Sampler1,Sampler2,Sampler3,Sampler4,Sampler5,Sampler6,Sampler7,Sampler8,Sampler9,Sampler10;
uniform int NativeDye;
uniform int ShellEmissionCount,ShellEmissionDyeRawMask;
uniform vec4 ShellEmission[8];
in vec2 atlasUv;
layout(location=0) out vec4 DyeColor;
layout(location=1) out vec4 DyeNormal;
layout(location=2) out vec4 DyeSpecular;
vec3 linearColor(vec3 c){return mix(c/12.92,pow((c+.055)/1.055,vec3(2.4)),step(vec3(.04045),c));}
vec3 displayColor(vec3 c){c=max(c,vec3(0));return mix(12.92*c,1.055*pow(c,vec3(1.0/2.4))-.055,step(vec3(.0031308),c));}
#moj_import <destiny2_native_gbuffer.glsl>
#moj_import <destiny2_native_dye.glsl>
void main(){
    vec4 original=texture(Sampler0,atlasUv);
    vec4 correspondence=texture(Sampler8,atlasUv);
    bool mapped=correspondence.a!=0.0;
    vec3 base,n;float rough,metal,ao,code,emissionCode;
    float opacity;
    nativeDynamicDye(atlasUv,correspondence,original,base,n,rough,metal,ao,code,emissionCode,opacity);
    vec4 coverage=texelFetch(Sampler1,ivec2(atlasUv*vec2(textureSize(Sampler1,0))),0);
    int slot=int(floor(coverage.g*255.0+.5))-1;
    bool shell=ShellEmissionCount>0&&coverage.a>=.5&&slot>=0&&slot<ShellEmissionCount;
    bool dyed=shell&&(ShellEmissionDyeRawMask&(1<<slot))!=0;
    // An unmapped dyed texel has no current producer RGB. Retain its authored
    // fallback instead of substituting a normalised colour or another owner.
    shell=shell&&(!dyed||mapped);
    if(shell){
        vec4 raw=texelFetch(Sampler2,ivec2(atlasUv*vec2(textureSize(Sampler2,0))),0);
        float weight=(floor(coverage.b*255.0+.5)*256.0+floor(raw.a*255.0+.5))/65535.0;
        nativeDyeGbuffer(dyed?nativeDyeRawColor:linearColor(raw.rgb)*ShellEmission[slot].a,
            ShellEmission[slot].rgb*weight,ao,base,emissionCode);
    }
    if(!mapped&&!shell){
        DyeColor=original;DyeNormal=texture(Sampler14,atlasUv);DyeSpecular=texture(Sampler7,atlasUv);return;
    }
    float emission=exp2(clamp(emissionCode*2.0-1.00784314,0.0,1.0)*13.0-7.0)-.0078125;
    float radiance=max(base.r,max(base.g,base.b))*emission;
    // LabPBR alpha 255 is the no-emission sentinel. Match NativeDyeSynth's
    // 1..254 emissive encoding, and leave all lighting to the shader pack.
    float glow=radiance>0.0?max(1.0,floor(clamp(radiance,0.0,1.0)*254.0+.5))/255.0:1.0;
    DyeColor=vec4(displayColor(base),opacity);
    DyeNormal=mapped?vec4(n.xy*.5+.5,ao,1):texture(Sampler14,atlasUv);
    DyeSpecular=mapped?vec4(1.0-rough,metal>=.5?1.0:10.0/255.0,0,glow):vec4(texture(Sampler7,atlasUv).rgb,glow);
}
