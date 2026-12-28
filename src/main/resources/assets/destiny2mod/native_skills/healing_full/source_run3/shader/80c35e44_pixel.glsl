#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform samplerCube C_t0_s1;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t1_s2;
uniform sampler3D C_t21_s4;
uniform sampler2D C_t20_s4;
uniform sampler2D C_t11_s3;
uniform sampler2D C_t13_s3;
uniform sampler2D C_t10_load;uniform int C_t10_mipCount;uniform vec4 C_t10_outOfBounds;
vec4 sourceLoad_t10(uvec4 address){if(address.w>=uint(C_t10_mipCount))return C_t10_outOfBounds;ivec2 extent=textureSize(C_t10_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t10_outOfBounds;return texelFetch(C_t10_load,ivec2(address.xy),int(address.w));}

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}
uint sourceFtou(float a){if(isnan(a)||a<=0.0)return 0u;if(a>=4294967296.0)return 0xffffffffu;return uint(a);}
uvec4 sourceFtou(vec4 a){return uvec4(sourceFtou(a.x),sourceFtou(a.y),sourceFtou(a.z),sourceFtou(a.w));}
uint sourceUdiv(uint a,uint b){return b==0u?0xffffffffu:a/b;}
uint sourceUrem(uint a,uint b){return b==0u?0xffffffffu:a%b;}
uvec4 sourceUdiv(uvec4 a,uvec4 b){return uvec4(sourceUdiv(a.x,b.x),sourceUdiv(a.y,b.y),sourceUdiv(a.z,b.z),sourceUdiv(a.w,b.w));}
uvec4 sourceUrem(uvec4 a,uvec4 b){return uvec4(sourceUrem(a.x,b.x),sourceUrem(a.y,b.y),sourceUrem(a.z,b.z),sourceUrem(a.w,b.w));}
uint sourceBfi(uint width,uint offset,uint insertValue,uint original){width&=31u;offset&=31u;uint mask=width==0u?0u:((1u<<width)-1u)<<offset;return (original&~mask)|((insertValue<<offset)&mask);}
uvec4 sourceBfi(uvec4 w,uvec4 o,uvec4 i,uvec4 b){return uvec4(sourceBfi(w.x,o.x,i.x,b.x),sourceBfi(w.y,o.y,i.y,b.y),sourceBfi(w.z,o.z,i.z,b.z),sourceBfi(w.w,o.w,i.w,b.w));}

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue6.w;
vec4 nativeValue7=sourceSat((r0).wwww);r1.w=nativeValue7.w;
vec4 nativeValue8=((r1).wwww)*((r1).wwww);r1.w=nativeValue8.w;
vec4 nativeValue9=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x401a3782u,0x401a3782u,0x401a3782u,0x401a3782u)),uintBitsToFloat(uvec4(0xbda2da55u,0xbda2da55u,0xbda2da55u,0xbda2da55u))));r1.w=nativeValue9.w;
vec4 nativeValue10=sourceSat(((r1).wwww)*((v1).wwww));r1.w=nativeValue10.w;
vec4 nativeValue11=((r1).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r2.x=nativeValue11.x;
vec4 nativeValue12=sourceSat(((r1).wwww)*((v0).zzzz));r1.w=nativeValue12.w;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.x=nativeValue13.x;
if(floatBitsToUint((r2).xxxx).x!=0u)discard;
vec4 nativeValue14=((r0).wwww)+((r0).wwww);r2.x=nativeValue14.x;
vec4 nativeValue15=((r0).wwww)*((r0).wwww);r0.w=nativeValue15.w;
vec4 nativeValue16=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e858ab9u,0xbf2b1f79u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbd315832u,0x3ea9c10du,0x00000000u)));r2.yz=nativeValue16.yz;
vec4 nativeValue17=fma((r0).xyzx,(r2).xxxx,-((r1).xyzx));r0.xyz=nativeValue17.xyz;
vec4 nativeValue18=vec4(textureQueryLod(C_t0_s1,((r0).xyzx).xyz).x);r0.w=nativeValue18.w;
vec4 nativeValue19=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue19.w;
vec4 nativeValue20=textureLod(C_t0_s1,((r0).xyzx).xyz,((r0).wwww).x).xyzw;r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=vec4(dot(((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.w=nativeValue21.w;
vec4 nativeValue22=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb0[105]).xxxx,(r0).xyzx,(r0).wwww);r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r0).xyzx)*((C_cb0[106]).xyzx);r0.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue25.xy;
vec4 nativeValue26=texture(C_t2_s2,((r1).xyxx).xy).xyzw;r1.xy=nativeValue26.xy;
vec4 nativeValue27=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue27.xy;
vec4 nativeValue28=fma((r1).xyxx,(C_cb0[118]).xxxx,(v0).xyxx);r1.xy=nativeValue28.xy;
vec4 nativeValue29=fma((r1).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r1.xy=nativeValue29.xy;
vec4 nativeValue30=texture(C_t1_s2,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=sourceSat(fma((r1).xyzx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0x00000000u))));r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=sourceMax((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=sourceSat((r2).yyyy);r2.y=nativeValue33.y;
vec4 nativeValue34=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(C_cb0[98]).xyzx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r0).xyzx,(r0).wwww,(r1).xyzx);r0.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r0).xyzx)+((r2).xyzx);r0.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r0).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r0.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r0).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r0.xyz=nativeValue38.xyz;
vec4 nativeValue39=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).xyzx)*((C_cb0[14]).xyzx);r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).xyzx)*((C_cb0[16]).yyyy);r0.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue45.w;
vec4 nativeValue46=sqrt((r0).wwww);r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(fma((r0).wwww,(C_cb0[114]).xxxx,(C_cb0[114]).yyyy));r0.w=nativeValue48.w;
vec4 nativeValue49=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=sqrt((r1).xxxx);r1.z=nativeValue50.z;
vec4 nativeValue51=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue51.xy;
vec4 nativeValue52=textureLod(C_t21_s4,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue52.z;
vec4 nativeValue53=textureLod(C_t20_s4,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r1).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r0).xyzx,(r2).wwww,(r2).xyzx);r0.xyz=nativeValue56.xyz;
vec4 nativeValue57=texture(C_t11_s3,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=texture(C_t13_s3,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue59.xy;
vec4 nativeValue60=intBitsToFloat(sourceFtoi((r1).xyxx));r4.xy=nativeValue60.xy;
vec4 nativeValue61=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r0).wwww,(r2).xyzw,(r3).xyzw);r2.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r2).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r2).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r1).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue66.zw;
vec4 nativeValue67=sourceLoad_t10(floatBitsToUint((r4).xyzw)).yzwx;r0.w=nativeValue67.w;
vec4 nativeValue68=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue68.w;
vec4 nativeValue69=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue69.w;
vec4 nativeValue70=sourceSat(((r0).wwww)+(-((v0).wwww)));r0.w=nativeValue70.w;
vec4 nativeValue71=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue71.w;
vec4 nativeValue72=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue72.w;
vec4 nativeValue73=((r0).wwww)*((r1).wwww);r0.w=nativeValue73.w;
vec4 nativeValue74=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue74.xyz;
vec4 nativeValue75=(r0).wwww;o0.w=nativeValue75.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
