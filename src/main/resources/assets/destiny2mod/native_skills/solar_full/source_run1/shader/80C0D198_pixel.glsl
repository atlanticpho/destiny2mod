#version 430
uniform vec4 C_cb0[10];
uniform sampler2D C_t2_s3;
uniform sampler2D C_t5_s6;
uniform sampler2D C_t4_s5;
uniform sampler2D C_t1_s2;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t3_s4;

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

void d2SourcePixel(vec4 v0,out vec4 o0,out vec4 o1){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).yyyy)*((C_cb0[6]).xxyw);r0.yzw=nativeValue1.yzw;
vec4 nativeValue2=fma((C_cb0[5]).xywx,(r0).xxxx,(r0).yzwy);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[0]).yyyy);r0.w=nativeValue3.w;
vec4 nativeValue4=((v0).xyxx)*((C_cb0[1]).zwzz);r1.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t2_s3,((r1).xyxx).xy).zwxy;r1.zw=nativeValue5.zw;
vec4 nativeValue6=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).zwzz);r2.xy=nativeValue6.xy;
vec4 nativeValue7=((r2).xyxx)+(-((C_cb0[0]).xxxx));r2.xy=nativeValue7.xy;
vec4 nativeValue8=((r0).wwww)*((r2).xyxx);r2.xy=nativeValue8.xy;
vec4 nativeValue9=fma((C_cb0[7]).xxyw,(r2).xxxx,(r0).xxyz);r2.xzw=nativeValue9.xzw;
vec4 nativeValue10=fma((C_cb0[7]).xywx,(r2).yyyy,(r0).xyzx);r0.xyz=nativeValue10.xyz;
vec4 nativeValue11=((r0).xyzx)+((C_cb0[8]).xywx);r0.xyz=nativeValue11.xyz;
vec4 nativeValue12=((r0).xyxx)/((r0).zzzz);r0.xy=nativeValue12.xy;
vec4 nativeValue13=((r0).xyxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue13.xy;
vec4 nativeValue14=((r2).xzwx)+((C_cb0[8]).xywx);r2.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r2).xxxy)/((r2).zzzz);r0.zw=nativeValue15.zw;
vec4 nativeValue16=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue16.zw;
vec4 nativeValue17=((r0).xyzw)*((C_cb0[1]).zwzw);r0.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=texture(C_t5_s6,((r0).zwzz).xy).xyzw;r2.x=nativeValue18.x;
vec4 nativeValue19=texture(C_t4_s5,((r0).zwzz).xy).xyzw;r3.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r2).xxxx)/((r1).zzzz);r0.z=nativeValue20.z;
vec4 nativeValue21=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue21.z;
vec4 nativeValue22=sourceSat(fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.z=nativeValue22.z;
vec4 nativeValue23=vec4(dot(((r3).xyzw).xyzw,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x3f800000u))).xyzw));r0.w=nativeValue23.w;
vec4 nativeValue24=texture(C_t1_s2,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r4.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=vec4(dot(((r2).xyzw).xyzw,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x3f800000u))).xyzw));r1.x=nativeValue26.x;
vec4 nativeValue27=(-((r0).wwww))+((r1).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(fma(abs((r0).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.w=nativeValue28.w;
vec4 nativeValue29=(-((r0).zzzw))+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r0.zw=nativeValue29.zw;
vec4 nativeValue30=((r0).zzzz)*((r0).wwww);r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue31.z;
vec4 nativeValue32=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma((r0).zzzz,(r3).xyzw,(r2).xyzw);r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[9]).xxxx))*0xffffffffu);r0.z=nativeValue34.z;
vec4 nativeValue35=mix((r2).xyzw,(r3).xyzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));o0.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=texture(C_t5_s6,((r0).xyxx).xy).xzwy;r0.w=nativeValue36.w;
vec4 nativeValue37=texture(C_t3_s4,((r0).xyxx).xy).xyzw;r2.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r0).wwww)/((r1).wwww);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(fma(abs((r0).xxxx),uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.x=nativeValue40.x;
vec4 nativeValue41=vec4(dot(((r2).xyzw).xyzw,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x3f800000u))).xyzw));r0.y=nativeValue41.y;
vec4 nativeValue42=(-((r4).xyzw))+((r2).xyzw);r1.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=vec4(dot(((r4).xyzw).xyzw,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x3f800000u))).xyzw));r0.w=nativeValue43.w;
vec4 nativeValue44=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue44.y;
vec4 nativeValue45=sourceSat(fma(abs((r0).yyyy),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.y=nativeValue45.y;
vec4 nativeValue46=(-((r0).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue46.xy;
vec4 nativeValue47=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue47.x;
vec4 nativeValue48=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue48.x;
vec4 nativeValue49=fma((r0).xxxx,(r1).xyzw,(r4).xyzw);r1.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=mix((r4).xyzw,(r1).xyzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));o1.xyzw=nativeValue50.xyzw;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
