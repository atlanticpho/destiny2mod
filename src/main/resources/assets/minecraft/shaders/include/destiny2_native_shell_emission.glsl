uniform int ShellEmissionCount;
uniform int ShellEmissionDyeRawMask;
uniform vec4 ShellEmission[8];

// Rebuild the original first MRT producer from unnormalised source colour.
// Sampler10 changes from legacy E to original raw colour only for this binding.
void nativeGearShellEmission(inout vec3 base,inout float emissionCode,float sourceAo,vec2 texcoord){
    if(ShellEmissionCount==0)return;
    vec4 coverage=texture(Sampler1,texcoord);
    int slot=int(floor(coverage.g*255.0+.5))-1;
    if(coverage.a<.5||slot<0||slot>=ShellEmissionCount)return;
    vec4 raw=texture(Sampler10,texcoord);
    float weight=(floor(coverage.b*255.0+.5)*256.0+floor(raw.a*255.0+.5))/65535.0;
    // The original raw alpha encodes weight, while a selected skin's raw alpha
    // is source AO. Keep these independent even when their RGB source changes.
    vec3 sourceColor=(ShellEmissionDyeRawMask&(1<<slot))!=0
        ?linearColor(texture(Sampler11,texcoord).rgb):linearColor(raw.rgb)*ShellEmission[slot].a;
    nativeDyeGbuffer(sourceColor,ShellEmission[slot].rgb*weight,sourceAo,base,emissionCode);
}
