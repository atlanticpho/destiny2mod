#version 430
uniform vec4 C_cb0[115];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s2;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t0_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t1_s2,((r0).xyxx).xy).yxzw;r0.x=nativeValue1.x;
vec4 nativeValue2=fma((v0).xxyx,(C_cb0[10]).xxyx,(C_cb0[10]).zzwz);r0.yz=nativeValue2.yz;
vec4 nativeValue3=texture(C_t2_s2,((r0).yzyy).xy).xyzw;r0.y=nativeValue3.y;
vec4 nativeValue4=((r0).yyyy)+((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u))));r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*((C_cb0[97]).yyyy);r0.x=nativeValue6.x;
vec4 nativeValue7=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue7.y;
vec4 nativeValue8=inversesqrt((r0).yyyy);r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue10.x;
vec4 nativeValue11=inversesqrt((r1).xxxx);r1.x=nativeValue11.x;
vec4 nativeValue12=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue12.xyz;
vec4 nativeValue13=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue15.y;
vec4 nativeValue16=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue16.y;
vec4 nativeValue17=log2((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*((C_cb0[113]).xxxx);r0.y=nativeValue18.y;
vec4 nativeValue19=exp2((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u)));r0.z=nativeValue20.z;
vec4 nativeValue21=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue22.zw;
vec4 nativeValue23=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue23.xy;
vec4 nativeValue24=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue24.xy;
vec4 nativeValue25=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue25.xy;
vec4 nativeValue26=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue26.w;
vec4 nativeValue27=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue29.w;
vec4 nativeValue30=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x3e2aaac1u,0x3e2aaac1u,0x3e2aaac1u,0x3e2aaac1u))));r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)*((r0).zzzz);r0.z=nativeValue31.z;
vec4 nativeValue32=((r0).zzzz)*((r0).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=(C_cb0[103]).xxxx;r1.y=nativeValue33.y;
vec4 nativeValue34=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r0.x=nativeValue34.x;
vec4 nativeValue35=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu))));r0.x=nativeValue35.x;
vec4 nativeValue36=sourceMax((v3).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue36.z;
vec4 nativeValue37=log2((r0).zzzz);r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue38.z;
vec4 nativeValue39=exp2((r0).zzzz);r0.z=nativeValue39.z;
vec4 nativeValue40=fma((r0).xxxx,(C_cb0[15]).wwww,-((r0).zzzz));r0.x=nativeValue40.x;
vec4 nativeValue41=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue41.z;
vec4 nativeValue42=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue42.z;
vec4 nativeValue43=((r0).xxxx)/((r0).zzzz);r0.x=nativeValue43.x;
vec4 nativeValue44=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue44.x;
vec4 nativeValue45=((v0).xxxy)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue45.zw;
vec4 nativeValue46=vec4(dot((abs((r0).zwzz)).xy,(abs((r0).zwzz)).xy));r0.z=nativeValue46.z;
vec4 nativeValue47=fract((r0).zzzz);r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r0.z=nativeValue48.z;
vec4 nativeValue49=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.z=nativeValue49.z;
vec4 nativeValue50=fract((v0).yyyy);r0.w=nativeValue50.w;
vec4 nativeValue51=((r0).wwww)+(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r0.w=nativeValue51.w;
vec4 nativeValue52=fma((r0).wwww,uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.w=nativeValue52.w;
vec4 nativeValue53=fma((r0).wwww,(C_cb0[109]).xxxx,(C_cb0[108]).xxxx);r0.w=nativeValue53.w;
vec4 nativeValue54=((r0).wwww)*((r0).zzzz);r0.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(fma((r0).zzzz,(v3).yyyy,uintBitsToFloat(uvec4(0xbea4dd2fu,0xbea4dd2fu,0xbea4dd2fu,0xbea4dd2fu))));r0.z=nativeValue55.z;
vec4 nativeValue56=((r0).zzzz)*((r0).xxxx);r0.w=nativeValue56.w;
vec4 nativeValue57=sourceSat(((r0).zzzz)*((v0).zzzz));r1.w=nativeValue57.w;
vec4 nativeValue58=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.z=nativeValue58.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue59=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue59.z;
vec4 nativeValue60=sqrt((r0).zzzz);r0.z=nativeValue60.z;
vec4 nativeValue61=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue61.z;
vec4 nativeValue62=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue62.z;
vec4 nativeValue63=sqrt((r0).zzzz);r2.z=nativeValue63.z;
vec4 nativeValue64=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue64.z;
vec4 nativeValue65=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue65.w;
vec4 nativeValue66=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue66.w;
vec4 nativeValue67=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue67.z;
vec4 nativeValue68=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue68.w;
vec4 nativeValue69=fma((C_cb0[114]).xxxx,(r0).wwww,(r0).yyyy);r0.y=nativeValue69.y;
vec4 nativeValue70=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue70.y;
vec4 nativeValue71=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xbff5a861u,0xbff5a861u,0xbff5a861u,0xbff5a861u)),uintBitsToFloat(uvec4(0x3ff5a861u,0x3ff5a861u,0x3ff5a861u,0x3ff5a861u))));r0.y=nativeValue71.y;
vec4 nativeValue72=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbe2929aau,0xbd8bd76fu,0xbd939eaeu,0x00000000u)),(C_cb0[110]).xyzw);r2.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r0).xxxx)*(uintBitsToFloat(uvec4(0x419ce7d6u,0x417d8588u,0x42c80000u,0x00000000u)));r3.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.y=nativeValue74.y;
vec4 nativeValue75=fma((r0).xxxx,uintBitsToFloat(uvec4(0x419ce7d6u,0x417d8588u,0x42c80000u,0x00000000u)),-((r0).yyyy));r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x00000000u)),(r0).yyyy);r1.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r0).zzzz)*((r1).wwww);r0.x=nativeValue78.x;
vec4 nativeValue79=((r1).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue81.yzw;
vec4 nativeValue82=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue82.xyz;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue83.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xy=(Native_TEXCOORD3).xy;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
