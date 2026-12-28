#version 430
uniform vec4 C_cb0[23];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t2_s4;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t0_s3;
uniform sampler2D C_t15_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[14]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=mix(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),notEqual(floatBitsToUint((v7).xxxx),uvec4(0u)));r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v0).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r0).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(fma((r0).xxxx,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r0.x=nativeValue8.x;
vec4 nativeValue9=fma((C_cb0[18]).xyzw,(r0).xxxx,(C_cb0[17]).xyzw);r0.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=fma((v3).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r1.xy=nativeValue10.xy;
vec4 nativeValue11=texture(C_t2_s4,((r1).xyxx).xy).xyzw;r1.x=nativeValue11.x;
vec4 nativeValue12=sourceSat(((r1).xxxx)+(-((C_cb0[13]).xxxx)));r1.x=nativeValue12.x;
vec4 nativeValue13=fma((v3).xxyx,(C_cb0[11]).xxyx,(C_cb0[11]).zzwz);r1.yz=nativeValue13.yz;
vec4 nativeValue14=texture(C_t1_s3,((r1).yzyy).xy).wxyz;r1.yzw=nativeValue14.yzw;
vec4 nativeValue15=((r1).xxxx)*((r1).yzwy);r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r1).xyzx)*((C_cb0[10]).xyzx);r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r1).xyzx)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x00000000u)));r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=texture(C_t0_s3,((v3).xyxx).xy).yzwx;r1.w=nativeValue18.w;
vec4 nativeValue19=((r1).wwww)*((C_cb0[9]).xyzx);r2.xyz=nativeValue19.xyz;
vec4 nativeValue20=sourceSat(((r1).wwww)*((C_cb0[15]).xxxx));r3.w=nativeValue20.w;
vec4 nativeValue21=fma((r2).xyzx,(C_cb0[14]).xxxx,(r1).xyzx);r3.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r0).xyzw)*((r3).xyzw);r1.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=fma(-((r3).xyzw),(r0).xyzw,(C_cb0[19]).xyzw);r0.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=sourceSat(fma((C_cb0[20]).yyyy,(v5).xxxx,(C_cb0[20]).xxxx));r2.x=nativeValue24.x;
vec4 nativeValue25=fma((r2).xxxx,(r0).xyzw,(r1).xyzw);r0.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r0).wwww)*((C_cb0[22]).xxxx);r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).xyzx)*((C_cb0[21]).xxxx);r0.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue29.xyz;
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[8]).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue31.x;
vec4 nativeValue32=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue32.yzw;
vec4 nativeValue33=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue33.y;
vec4 nativeValue34=sqrt((r1).yyyy);r1.y=nativeValue34.y;
vec4 nativeValue35=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue35.x;
vec4 nativeValue36=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue36.x;
vec4 nativeValue37=sqrt((r1).xxxx);r2.x=nativeValue37.x;
vec4 nativeValue38=((r1).wwww)/((r1).yyyy);r1.x=nativeValue38.x;
vec4 nativeValue39=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue39.y;
vec4 nativeValue40=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue40.y;
vec4 nativeValue41=sqrt((r1).yyyy);r3.z=nativeValue41.z;
vec4 nativeValue42=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue42.y;
vec4 nativeValue43=textureLod(C_t15_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot(((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue44.x;
vec4 nativeValue45=((r0).wwww)*((r1).xxxx);r0.w=nativeValue45.w;
vec4 nativeValue46=((v6).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue46.xy;
vec4 nativeValue47=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue47.x;
vec4 nativeValue48=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue48.y;
vec4 nativeValue49=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue49.y;
vec4 nativeValue50=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue50.x;
vec4 nativeValue51=((r0).wwww)*((r1).xxxx);r0.w=nativeValue51.w;
vec4 nativeValue52=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue52.xyz;
vec4 nativeValue53=sourceSat((C_cb0[3]).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)*((r0).wwww);o0.w=nativeValue54.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD8;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(Native_TEXCOORD8).xyzw;v6.xyzw=(gl_FragCoord).xyzw;v7.x=(uintBitsToFloat(uvec4(gl_FrontFacing?0xffffffffu:0u))).x;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
