// Exact PS80C3C0F8, original material80C3420B.
// Both source sampler0: repeat, MIN_MAG_MIP_LINEAR, LOD bias -0.5.
// Install bias ONCE on texture/sampler state; do not add another shader bias.
float sourceSaturate(float x){return clamp(x,0.0,1.0);}
vec2 sourceSaturate(vec2 x){return clamp(x,0.0,1.0);}
vec3 sourceSaturate(vec3 x){return clamp(x,0.0,1.0);}
vec4 sourceSaturate(vec4 x){return clamp(x,0.0,1.0);}
vec4 d2SolarHammerMaterial(vec4 v0,vec4 v3,vec3 v4,float w1,float fade){
 vec2 flow=texture(NativeSolarWarp1,v0.xy*v3.xy+v3.zw).xy;
 vec2 warped=flow*vec2(0.300000012)+v0.xy-vec2(0.150000006);
 vec2 mask=texture(NativeSolarColor0,warped).xw;
 mask=exp2(vec2(2.20000005)*log2(mask));
 float threshold=exp2(2.20000005*log2(max(0.00100000005,fade)));
 float intensity=max(0.0,(mask.x-threshold)/max(9.99999975e-6,1.0-threshold));
 float opacity=clamp(SourcePsCb0[132].x*mask.y,0.0,1.0);
 if(intensity*opacity<9.99999997e-7)discard;
 vec3 color=v4*intensity;
 color*=w1;
 color*=SourcePsCb13[1].w;
 color*=SourcePsCb13[1].x;
 color*=SourcePsCb8[7].xyz;
 float alpha=clamp(v0.z*opacity,0.0,1.0);
 return vec4(color*alpha,0.0); // Source o0.w=0; ONE/INV_SRC_ALPHA gives additive RGB.
}
