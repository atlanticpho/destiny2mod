#version 430
uniform vec4 C_cb0[13];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t15_s3;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[14]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue2.zw;
vec4 nativeValue3=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue3.xy;
vec4 nativeValue4=((r2).xxyx)*((C_cb12[12]).xxyx);r0.yz=nativeValue4.yz;
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yzyy));r1.xy=nativeValue5.xy;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue6.y;
vec4 nativeValue7=fma((r0).yyyy,(C_cb0[1]).yyyy,(C_cb0[1]).xxxx);r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue8.y;
vec4 nativeValue9=(-(abs((r0).xxxx)))+((r0).yyyy);r0.x=nativeValue9.x;
vec4 nativeValue10=sourceSat(fma((r0).xxxx,(C_cb0[10]).xxxx,(C_cb0[10]).yyyy));r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).xxxx)*((C_cb0[12]).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue13.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[8]).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue15.y;
vec4 nativeValue16=((v4).xyzx)+(-((C_cb12[14]).xyzx));r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue17.z;
vec4 nativeValue18=sqrt((r0).zzzz);r0.z=nativeValue18.z;
vec4 nativeValue19=(-((r0).yyyy))+((r0).zzzz);r0.y=nativeValue19.y;
vec4 nativeValue20=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r0.y=nativeValue20.y;
vec4 nativeValue21=sqrt((r0).yyyy);r1.x=nativeValue21.x;
vec4 nativeValue22=((r1).zzzz)/((r0).zzzz);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.y=nativeValue23.y;
vec4 nativeValue24=textureLod(C_t15_s3,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=fma((r1).wwww,(C_cb0[7]).xxxx,-((r1).wwww));r0.y=nativeValue25.y;
vec4 nativeValue26=sourceSat(fma((r0).zzzz,(C_cb0[4]).xxxx,(C_cb0[4]).yyyy));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue27.z;
vec4 nativeValue28=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue28.z;
vec4 nativeValue29=sqrt((r0).zzzz);r2.z=nativeValue29.z;
vec4 nativeValue30=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue30.z;
vec4 nativeValue31=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=fma((r0).wwww,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=fma((r3).wwww,(r0).yyyy,(r3).wwww);r0.y=nativeValue38.y;
vec4 nativeValue39=((C_cb0[6]).xxxx)*((C_cb13[1]).xxxx);r0.z=nativeValue39.z;
vec4 nativeValue40=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue40.y;
vec4 nativeValue41=fma(-((r0).zzzz),(r1).wwww,(r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=((r0).zzzz)*((r3).xyzx);r3.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((C_cb0[5]).xxyz,(r0).yyyy,(r3).xxyz);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((C_cb0[9]).xyzx)*((C_cb0[11]).xxxx);r3.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r3).xyzx)*((C_cb13[1]).wwww);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r3).xyzx)*((C_cb13[1]).xxxx);r3.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r1).xyzx)*((r3).xyzx);r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r0).yyzw)+((r1).xxyz);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue50.xyz;
vec4 nativeValue51=(r0).xxxx;o0.w=nativeValue51.w;
return;
}

in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
