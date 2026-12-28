#version 430
uniform vec4 C_cb0[130];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
uniform sampler2D C_t10_s1;
uniform sampler2D C_t10_s3;
uniform sampler2D C_t1_s2;
uniform sampler2D C_t0_s2;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r1.x=nativeValue4.x;
vec4 nativeValue5=sqrt((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r0.w=nativeValue6.w;
vec4 nativeValue7=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue8.x;
vec4 nativeValue9=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40a86bcau,0x00000000u,0x3f638e3bu,0x00000000u)),uintBitsToFloat(uvec4(0xbd5794a7u,0x00000000u,0x3de38e2au,0x00000000u)));r0.xz=nativeValue11.xz;
vec4 nativeValue12=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*((r0).wwww);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat((r0).xxxx);r0.x=nativeValue16.x;
vec4 nativeValue17=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue18.z;
vec4 nativeValue19=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue19.z;
vec4 nativeValue20=((v0).yyyy)+((v0).xxxx);r0.w=nativeValue20.w;
vec4 nativeValue21=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.x=nativeValue21.x;
vec4 nativeValue22=(v0).yyyy;r1.y=nativeValue22.y;
vec4 nativeValue23=fma((r1).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r1.zw=nativeValue23.zw;
vec4 nativeValue24=texture(C_t2_s2,((r1).zwzz).xy).zwxy;r1.zw=nativeValue24.zw;
vec4 nativeValue25=((r1).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r1.zw=nativeValue25.zw;
vec4 nativeValue26=fma((r1).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r2.xy=nativeValue26.xy;
vec4 nativeValue27=texture(C_t3_s2,((r1).xyxx).xy).yzwx;r0.w=nativeValue27.w;
vec4 nativeValue28=fma((r1).zwzz,(C_cb0[105]).xxxx,(r2).xyxx);r1.xy=nativeValue28.xy;
vec4 nativeValue29=texture(C_t2_s2,((r1).xyxx).xy).xyzw;r1.x=nativeValue29.x;
vec4 nativeValue30=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.x=nativeValue31.x;
vec4 nativeValue32=((r0).wwww)*((r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue33.x;
vec4 nativeValue34=((v3).xxxy)*((C_cb12[12]).zzzw);r0.yw=nativeValue34.yw;
vec4 nativeValue35=texture(C_t10_s1,((r0).ywyy).xy).xyzw;r1.x=nativeValue35.x;
vec4 nativeValue36=texture(C_t10_s3,((r0).ywyy).xy).zxyw;r1.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r1).xxxx)+(-((v0).wwww));r0.y=nativeValue37.y;
vec4 nativeValue38=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x3d638eb0u,0x3d638eb0u,0x3d638eb0u,0x3d638eb0u))));r0.y=nativeValue38.y;
vec4 nativeValue39=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue42.x;
vec4 nativeValue43=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue43.yz;
vec4 nativeValue44=texture(C_t1_s2,((r0).yzyy).xy).zxyw;r0.yz=nativeValue44.yz;
vec4 nativeValue45=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue45.yz;
vec4 nativeValue46=fma((r0).yyzy,(C_cb0[129]).xxxx,(v0).xxyx);r0.yz=nativeValue46.yz;
vec4 nativeValue47=texture(C_t1_s2,((r0).yzyy).xy).zxyw;r0.y=nativeValue47.y;
vec4 nativeValue48=(C_cb0[97]).xxxx;r0.z=nativeValue48.z;
vec4 nativeValue49=texture(C_t0_s2,((r0).yzyy).xy).yxzw;r0.y=nativeValue49.y;
vec4 nativeValue50=sourceSat((r0).yyyy);r0.y=nativeValue50.y;
vec4 nativeValue51=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e891a33u,0x3f06b6f2u,0x3f641744u)),(C_cb0[98]).xxyz);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=fma((r0).yyzw,(C_cb0[100]).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r0).xxxx)*((r0).yzwy);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x40b28f5cu,0x40c0aa0bu,0x41100000u)));r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r1.x=nativeValue62.x;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue63.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue64=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue64.x;
vec4 nativeValue65=((r1).yyzy)+(-((v0).wwww));r1.yz=nativeValue65.yz;
vec4 nativeValue66=fma((C_cb2[5]).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue66.x;
vec4 nativeValue67=((C_cb0[15]).yyyy)+((C_cb0[15]).yyyy);r1.w=nativeValue67.w;
vec4 nativeValue68=sourceSat(((r1).yyzy)/((r1).wwww));r1.yz=nativeValue68.yz;
vec4 nativeValue69=(-((r1).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r1.yz=nativeValue69.yz;
vec4 nativeValue70=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue70.y;
vec4 nativeValue71=fma((r1).xxxx,(r1).yyyy,(r1).zzzz);r1.x=nativeValue71.x;
vec4 nativeValue72=(-((r1).xzxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue72.xy;
vec4 nativeValue73=((r0).xxxx)*((r1).yyyy);r1.y=nativeValue73.y;
vec4 nativeValue74=((r0).yzwy)*((r1).yyyy);o1.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue75.x;
vec4 nativeValue76=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue77.w;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue78.w;
vec4 nativeValue79=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue80.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
