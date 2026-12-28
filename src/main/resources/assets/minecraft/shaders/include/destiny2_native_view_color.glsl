uniform sampler2D Sampler1;
uniform int ViewColorCount;
uniform vec4 ViewColor[48];

// The first source o0 has already been normalised. The independent second
// producer uses the actual shaded normal and view vector, not a frozen tint.
vec3 nativeGearViewColor(vec3 base,vec3 N,vec3 V,vec2 texcoord){
    if(ViewColorCount==0)return base;
    vec4 coverage=texture(Sampler1,texcoord);
    int slot=int(floor(coverage.r*255.0+.5))-1;
    if(coverage.a<.5||slot<0||slot>=ViewColorCount)return base;
    int k=slot*6;
    float facing=dot(N,V);facing*=facing;
    float a=min(1.0,pow(clamp(facing*ViewColor[k].x+ViewColor[k].y,0.0,1.0),ViewColor[k].z));
    float b=min(1.0,pow(clamp(facing*ViewColor[k+1].x+ViewColor[k+1].y,0.0,1.0),ViewColor[k+1].z));
    vec3 effect=ViewColor[k+5].rgb*(ViewColor[k+2].rgb+ViewColor[k+3].rgb*a+ViewColor[k+4].rgb*b);
    vec3 sum=base+effect;
    vec3 value=base*(1.0-clamp(max(sum.r,max(sum.g,sum.b))-1.0,0.0,1.0))+effect;
    return value/max(1.0,max(value.r,max(value.g,value.b)));
}
