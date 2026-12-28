#version 430
uniform vec4 C_cb0[14];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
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
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf800000u,0x3f2aaaabu));r0.zw=nativeValue0.zw;
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbeaaaaabu));r1.zw=nativeValue1.zw;
vec4 nativeValue2=texture(C_t0_s3,((v3).xyxx).xy).xyzw;r2.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=sourceSat((r2).xyzw);r2.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=(r2).zyzz;r0.xy=nativeValue4.xy;
vec4 nativeValue5=(r0).yxyy;r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).yyyy,(r2).zzzz))*0xffffffffu);r3.x=nativeValue6.x;
vec4 nativeValue7=mix((r1).xyzw,(r0).xyzw,notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r0.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan((r2).xxxx,(r0).xxxx))*0xffffffffu);r1.x=nativeValue8.x;
vec4 nativeValue9=(r0).xywx;r3.xyz=nativeValue9.xyz;
vec4 nativeValue10=(r2).xxxx;r3.w=nativeValue10.w;
vec4 nativeValue11=(r3).wywx;r0.xyw=nativeValue11.xyw;
vec4 nativeValue12=mix((r0).xyzw,(r3).xyzw,notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r0.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceMin((r0).yyyy,(r0).wwww);r1.x=nativeValue13.x;
vec4 nativeValue14=((r0).xxxx)+(-((r1).xxxx));r1.x=nativeValue14.x;
vec4 nativeValue15=fma((r1).xxxx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0x33d6bf95u,0x33d6bf95u,0x33d6bf95u,0x33d6bf95u)));r1.y=nativeValue15.y;
vec4 nativeValue16=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)/((r1).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)+((r0).zzzz);r0.y=nativeValue18.y;
vec4 nativeValue19=sourceSat((abs((r0).yyyy))+((C_cb0[8]).xxxx));r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f2aaaabu,0x3eaaaaabu)));r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=fract((r0).yyzw);r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=sourceSat((abs((r0).yyzw))+(uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r0).xxxx)+(uintBitsToFloat(uvec4(0x33d6bf95u,0x33d6bf95u,0x33d6bf95u,0x33d6bf95u)));r1.y=nativeValue25.y;
vec4 nativeValue26=sourceSat(((r0).xxxx)+((C_cb0[10]).xxxx));r0.x=nativeValue26.x;
vec4 nativeValue27=((r1).xxxx)/((r1).yyyy);r1.x=nativeValue27.x;
vec4 nativeValue28=sourceSat(((r1).xxxx)+((C_cb0[9]).xxxx));r1.x=nativeValue28.x;
vec4 nativeValue29=fma((r1).xxxx,(r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r0).yzwy)*((r0).xxxx);r2.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r2).xyzw)*((C_cb0[11]).xyzw);r0.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r0).xyzx)*((C_cb0[12]).xxxx);r0.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r0).wwww)*((C_cb0[13]).xxxx);r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue39.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue40=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[7]).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue41.x;
vec4 nativeValue42=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue42.yzw;
vec4 nativeValue43=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue43.y;
vec4 nativeValue44=sqrt((r1).yyyy);r1.y=nativeValue44.y;
vec4 nativeValue45=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue46.x;
vec4 nativeValue47=sqrt((r1).xxxx);r2.x=nativeValue47.x;
vec4 nativeValue48=((r1).wwww)/((r1).yyyy);r1.x=nativeValue48.x;
vec4 nativeValue49=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue49.y;
vec4 nativeValue50=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue50.y;
vec4 nativeValue51=sqrt((r1).yyyy);r3.z=nativeValue51.z;
vec4 nativeValue52=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue52.y;
vec4 nativeValue53=textureLod(C_t15_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue54.xyz;
vec4 nativeValue55=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue55.xy;
vec4 nativeValue56=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue56.x;
vec4 nativeValue57=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue57.y;
vec4 nativeValue58=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue58.y;
vec4 nativeValue59=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue59.x;
vec4 nativeValue60=((r0).wwww)*((r1).xxxx);r0.w=nativeValue60.w;
vec4 nativeValue61=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue62.w;
return;
}

in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
