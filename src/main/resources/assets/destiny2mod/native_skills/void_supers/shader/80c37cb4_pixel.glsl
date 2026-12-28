#version 430
uniform vec4 C_cb0[114];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t10_s1;
uniform sampler2D C_t1_s3;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbe000000u,0xbe000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=texture(C_t2_s2,((v0).xyxx).xy).yzxw;r0.z=nativeValue6.z;
vec4 nativeValue7=log2((r0).zzzz);r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue8.z;
vec4 nativeValue9=exp2((r0).zzzz);r0.z=nativeValue9.z;
vec4 nativeValue10=fma((v0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue10.xy;
vec4 nativeValue11=texture(C_t0_s2,((r1).xyxx).xy).yzwx;r0.w=nativeValue11.w;
vec4 nativeValue12=((r0).wwww)*((r0).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e65aee6u,0x3e65aee6u,0x3e65aee6u,0x3e65aee6u)));r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3d4ea4a9u,0x3d4ea4a9u,0x3d4ea4a9u,0x3d4ea4a9u)),(v0).wwww);r1.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(fma((r0).zzzz,(v3).yyyy,uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu))));r0.z=nativeValue15.z;
vec4 nativeValue16=((v4).xxyx)*((C_cb12[12]).zzwz);r1.yz=nativeValue16.yz;
vec4 nativeValue17=texture(C_t10_s1,((r1).yzyy).xy).zxyw;r1.yzw=nativeValue17.yzw;
vec4 nativeValue18=(-((r1).xxxx))+((r1).yzyy);r1.xy=nativeValue18.xy;
vec4 nativeValue19=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue19.z;
vec4 nativeValue20=fma((C_cb2[5]).xxxx,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue20.z;
vec4 nativeValue21=sourceSat(((r1).xyxx)/((r0).wwww));r1.xy=nativeValue21.xy;
vec4 nativeValue22=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue22.xy;
vec4 nativeValue23=(-((r1).yyyy))+((r1).xxxx);r0.w=nativeValue23.w;
vec4 nativeValue24=fma((r1).zzzz,(r0).wwww,(r1).yyyy);r0.w=nativeValue24.w;
vec4 nativeValue25=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue25.x;
vec4 nativeValue26=((r0).wwww)+((v3).xxxx);r0.y=nativeValue26.y;
vec4 nativeValue27=texture(C_t1_s3,((r0).xyxx).xy).wxyz;r1.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r1).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r1.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r1).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r1.yzw=nativeValue29.yzw;
vec4 nativeValue30=sourceMax((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r0).zzzz)*((r1).yzwy);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r1).yzwy)*(uintBitsToFloat(uvec4(0x40f83b65u,0x4052cd9eu,0x41bfe234u,0x00000000u)));r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=sourceSat(((r0).zzzz)*((v0).zzzz));r3.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue36.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue37=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue37.x;
vec4 nativeValue38=inversesqrt((r0).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.y=nativeValue40.y;
vec4 nativeValue41=inversesqrt((r1).yyyy);r1.y=nativeValue41.y;
vec4 nativeValue42=((r1).yyyy)*((v2).xxyz);r1.yzw=nativeValue42.yzw;
vec4 nativeValue43=vec4(dot(((r1).yzwy).xyz,((r0).xyzx).xyz));r0.x=nativeValue43.x;
vec4 nativeValue44=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue44.x;
vec4 nativeValue45=(-((r0).xxxw))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x3f800000u)));r0.xw=nativeValue45.xw;
vec4 nativeValue46=log2((r0).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)*((C_cb0[112]).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=exp2((r0).xxxx);r0.x=nativeValue48.x;
vec4 nativeValue49=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue49.y;
vec4 nativeValue50=fma((C_cb0[113]).xxxx,(r0).yyyy,(r0).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue51.x;
vec4 nativeValue52=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0225feeu,0xc0225feeu,0xc0225feeu,0xc0225feeu)),uintBitsToFloat(uvec4(0x4015a501u,0x4015a501u,0x4015a501u,0x4015a501u))));r0.x=nativeValue52.x;
vec4 nativeValue53=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf54e5c5u,0xbf800000u,0xbf800000u,0xbf800000u)),(C_cb0[109]).xyzw);r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r2).xyzw)*((r3).xyzw);r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r0).wwww)*((r2).wwww);r0.x=nativeValue55.x;
vec4 nativeValue56=((r2).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r1).xxxx)*((r2).wwww);r1.x=nativeValue57.x;
vec4 nativeValue58=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r1).xxxx)*((r0).yzwy);o1.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue62.w;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue63.w;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue65.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xy=(Native_TEXCOORD3).xy;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
