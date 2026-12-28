#version 430
uniform vec4 C_cb0[23];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t4_s3;
uniform sampler2D C_t3_s4;
uniform sampler2D C_t2_s3;
uniform sampler2D C_t1_s4;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[16]).xyxx,(C_cb0[16]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(-((C_cb0[18]).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[17]).xxxx,(v3).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t4_s3,((r0).xyxx).xy).yxzw;r0.y=nativeValue4.y;
vec4 nativeValue5=(-((v4).xyzx))+((C_cb12[14]).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue6.z;
vec4 nativeValue7=inversesqrt((r0).zzzz);r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).zzzz)*((r1).xyzx);r1.xyz=nativeValue8.xyz;
vec4 nativeValue9=vec4(dot(((r1).xyzx).xyz,((v0).xyzx).xyz));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=sourceSat(fma((r0).zzzz,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r0.x=nativeValue11.x;
vec4 nativeValue12=texture(C_t3_s4,((r0).xyxx).xy).xywz;r0.xyw=nativeValue12.xyw;
vec4 nativeValue13=((v3).yyyy)+((C_cb0[15]).zzzz);r1.x=nativeValue13.x;
vec4 nativeValue14=sourceSat(fma((C_cb0[15]).yyyy,abs((r1).xxxx),(C_cb0[15]).xxxx));r1.x=nativeValue14.x;
vec4 nativeValue15=((r0).xyxw)*((r1).xxxx);r0.xyw=nativeValue15.xyw;
vec4 nativeValue16=sourceSat(fma((r0).zzzz,(C_cb0[12]).xxxx,(C_cb0[12]).yyyy));r1.x=nativeValue16.x;
vec4 nativeValue17=sourceSat(fma((r0).zzzz,(C_cb0[20]).xxxx,(C_cb0[20]).yyyy));r0.z=nativeValue17.z;
vec4 nativeValue18=fma((v3).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r1.zw=nativeValue18.zw;
vec4 nativeValue19=texture(C_t0_s3,((r1).zwzz).xy).zwxy;r1.zw=nativeValue19.zw;
vec4 nativeValue20=((r1).zzzw)+(-((C_cb0[11]).xxxy));r1.zw=nativeValue20.zw;
vec4 nativeValue21=fma((r1).zzzw,(C_cb0[10]).xxxx,(v3).xxxy);r1.zw=nativeValue21.zw;
vec4 nativeValue22=fma((r1).zzzw,(C_cb0[13]).xxxy,(C_cb0[13]).zzzw);r1.zw=nativeValue22.zw;
vec4 nativeValue23=texture(C_t2_s3,((r1).zwzz).xy).yxzw;r1.y=nativeValue23.y;
vec4 nativeValue24=texture(C_t1_s4,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r1).xyxz,(C_cb0[14]).xyxz,(r0).xyxw);r0.xyw=nativeValue25.xyw;
vec4 nativeValue26=((r0).xyxw)*((C_cb0[8]).xyxz);r0.xyw=nativeValue26.xyw;
vec4 nativeValue27=((r0).xyxw)*((C_cb0[21]).xxxx);r0.xyw=nativeValue27.xyw;
vec4 nativeValue28=((r0).zzzz)*((r0).xywx);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r0).xyxw)*((C_cb13[1]).wwww);r0.xyw=nativeValue29.xyw;
vec4 nativeValue30=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue30.xyw;
vec4 nativeValue31=((r0).zzzz)*((C_cb0[22]).xxxx);r0.z=nativeValue31.z;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue34.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[7]).xxxx);r1.x=nativeValue35.x;
vec4 nativeValue36=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue36.x;
vec4 nativeValue37=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue37.yzw;
vec4 nativeValue38=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue38.y;
vec4 nativeValue39=sqrt((r1).yyyy);r1.y=nativeValue39.y;
vec4 nativeValue40=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue40.x;
vec4 nativeValue41=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue41.x;
vec4 nativeValue42=sqrt((r1).xxxx);r2.x=nativeValue42.x;
vec4 nativeValue43=((r1).wwww)/((r1).yyyy);r1.x=nativeValue43.x;
vec4 nativeValue44=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue44.y;
vec4 nativeValue45=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue45.y;
vec4 nativeValue46=sqrt((r1).yyyy);r3.z=nativeValue46.z;
vec4 nativeValue47=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue47.y;
vec4 nativeValue48=textureLod(C_t15_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r0).xyxw)*((r1).xyxz);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue50.xy;
vec4 nativeValue51=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue51.x;
vec4 nativeValue52=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue52.y;
vec4 nativeValue53=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue53.y;
vec4 nativeValue54=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue54.x;
vec4 nativeValue55=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue55.z;
vec4 nativeValue56=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue57.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
