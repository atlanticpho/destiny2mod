#version 430
uniform vec4 C_cb0[24];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t1_s3;
uniform sampler2D C_t2_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(-((C_cb0[15]).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=(-((v4).xyzx))+((C_cb12[14]).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue4.z;
vec4 nativeValue5=inversesqrt((r0).zzzz);r0.z=nativeValue5.z;
vec4 nativeValue6=((r0).zzzz)*((r1).xyzx);r1.xyz=nativeValue6.xyz;
vec4 nativeValue7=mix(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),notEqual(floatBitsToUint((v6).xxxx),uvec4(0u)));r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).zzzz)*((v0).xyzx);r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=sourceSat(fma((r0).zzzz,(C_cb0[13]).xxxx,(C_cb0[13]).yyyy));r0.w=nativeValue11.w;
vec4 nativeValue12=fma((C_cb0[14]).yyyy,(r0).wwww,(C_cb0[14]).xxxx);r0.w=nativeValue12.w;
vec4 nativeValue13=fma((r0).xyxx,(r0).wwww,(v3).xyxx);r0.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t2_s3,((r0).xyxx).xy).wxyz;r0.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(fma((r0).xxxx,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r0.x=nativeValue15.x;
vec4 nativeValue16=fma((C_cb0[18]).xyzw,(r0).xxxx,(C_cb0[17]).xyzw);r1.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceSat(fma((r0).zzzz,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(fma((r0).zzzz,(C_cb0[8]).xxxx,(C_cb0[8]).yyyy));r0.y=nativeValue18.y;
vec4 nativeValue19=fma((C_cb0[10]).xyzw,(r0).yyyy,(C_cb0[9]).xyzw);r2.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=fma((C_cb0[21]).xyzw,(r0).xxxx,(C_cb0[20]).xyzw);r0.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=texture(C_t0_s3,((v3).xyxx).xy).zxyw;r1.x=nativeValue23.x;
vec4 nativeValue24=fma((C_cb0[11]).xyzw,(r1).xxxx,(r0).xyzw);r0.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=((r0).xyzw)+((r2).xyzw);r0.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r0).xyzx)*((C_cb0[22]).xxxx);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r0).wwww)*((C_cb0[23]).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue32.x;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue33.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[7]).xxxx);r1.x=nativeValue34.x;
vec4 nativeValue35=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue35.x;
vec4 nativeValue36=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue36.yzw;
vec4 nativeValue37=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue37.y;
vec4 nativeValue38=sqrt((r1).yyyy);r1.y=nativeValue38.y;
vec4 nativeValue39=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue40.x;
vec4 nativeValue41=sqrt((r1).xxxx);r2.x=nativeValue41.x;
vec4 nativeValue42=((r1).wwww)/((r1).yyyy);r1.x=nativeValue42.x;
vec4 nativeValue43=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue43.y;
vec4 nativeValue44=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue44.y;
vec4 nativeValue45=sqrt((r1).yyyy);r3.z=nativeValue45.z;
vec4 nativeValue46=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue46.y;
vec4 nativeValue47=textureLod(C_t15_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue48.xyz;
vec4 nativeValue49=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue49.xy;
vec4 nativeValue50=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue50.x;
vec4 nativeValue51=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue51.y;
vec4 nativeValue52=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue52.y;
vec4 nativeValue53=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue53.x;
vec4 nativeValue54=((r0).wwww)*((r1).xxxx);r0.w=nativeValue54.w;
vec4 nativeValue55=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue56.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;v6.x=(uintBitsToFloat(uvec4(gl_FrontFacing?0xffffffffu:0u))).x;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
