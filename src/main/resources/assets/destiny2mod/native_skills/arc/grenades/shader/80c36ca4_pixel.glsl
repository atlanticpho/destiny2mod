#version 430
uniform vec4 C_cb0[12];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s3;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t10_s1;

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
vec4 nativeValue0=texture(C_t0_s3,((v0).xyxx).xy).xwyz;r0.xy=nativeValue0.xy;
vec4 nativeValue1=log2((r0).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=exp2((r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.x=nativeValue4.x;
vec4 nativeValue5=sourceSat(((r0).yyyy)*((v1).wwww));r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.x=nativeValue6.x;
vec4 nativeValue7=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).yyyy)*((r0).xxxx);r0.z=nativeValue8.z;
vec4 nativeValue9=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue9.y;
vec4 nativeValue10=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.z=nativeValue10.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue11=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue11.z;
vec4 nativeValue12=sqrt((r0).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue13.z;
vec4 nativeValue14=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue14.z;
vec4 nativeValue15=sqrt((r0).zzzz);r1.z=nativeValue15.z;
vec4 nativeValue16=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue16.xy;
vec4 nativeValue17=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue17.z;
vec4 nativeValue18=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue18.w;
vec4 nativeValue19=texture(C_t10_s1,((r1).xyxx).xy).ywxz;r1.xy=nativeValue19.xy;
vec4 nativeValue20=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue23.z;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((v0).wwww,(r1).xxxx))*0xffffffffu);r0.w=nativeValue24.w;
vec4 nativeValue25=fma((C_cb2[5]).xxxx,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue25.z;
vec4 nativeValue26=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r1.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r0.w=nativeValue27.w;
vec4 nativeValue28=fma((r0).zzzz,(r1).xxxx,(r0).wwww);r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).wwww)*((r0).yyyy);r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.y=nativeValue31.y;
vec4 nativeValue32=(C_cb0[11]).xxxx;r1.xw=nativeValue32.xw;
vec4 nativeValue33=((r0).xxxx)*((r1).xxyx);r0.xz=nativeValue33.xz;
vec4 nativeValue34=(C_cb13[1]).wwww;r1.z=nativeValue34.z;
vec4 nativeValue35=((r1).zzwz)*((r0).xxzx);r0.xz=nativeValue35.xz;
vec4 nativeValue36=((r0).xxzx)*((C_cb13[1]).xxwx);r0.xz=nativeValue36.xz;
vec4 nativeValue37=((r0).xxxx)*((C_cb8[7]).xyxx);r1.xy=nativeValue37.xy;
vec4 nativeValue38=((r0).zzzz)*((C_cb13[1]).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)*((C_cb8[7]).zzzz);r2.z=nativeValue39.z;
vec4 nativeValue40=((r1).xyxx)*(uintBitsToFloat(uvec4(0x3eec2b52u,0x3f372841u,0x00000000u,0x00000000u)));r2.xy=nativeValue40.xy;
vec4 nativeValue41=((r0).yyyy)*((r2).xyzx);o0.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r0).wwww)*((r2).xyzx);o1.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue43.w;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue44.w;
vec4 nativeValue45=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue46.xyzw;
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
