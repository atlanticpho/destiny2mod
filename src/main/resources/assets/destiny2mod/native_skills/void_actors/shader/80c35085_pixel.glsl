#version 430
uniform vec4 C_cb0[39];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t2_s4;
uniform sampler2D C_t1_s3;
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
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[27]).xyxx,(C_cb0[27]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(C_cb0[28]).xyxx,(v3).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+((C_cb0[28]).zwzz);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((v3).xxxy,(C_cb0[29]).xxxy,(C_cb0[29]).zzzw);r0.zw=nativeValue4.zw;
vec4 nativeValue5=texture(C_t0_s3,((r0).zwzz).xy).zwxy;r0.zw=nativeValue5.zw;
vec4 nativeValue6=fma((r0).zwzz,(C_cb0[30]).xyxx,(r0).xyxx);r0.xy=nativeValue6.xy;
vec4 nativeValue7=((r0).xyxx)+((C_cb0[30]).zwzz);r0.xy=nativeValue7.xy;
vec4 nativeValue8=fma((r0).xyxx,(C_cb0[31]).xyxx,(C_cb0[31]).zwzz);r0.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t2_s4,((r0).xyxx).xy).xyzw;r0.x=nativeValue9.x;
vec4 nativeValue10=sourceSat(fma((r0).xxxx,(C_cb0[32]).xxxx,(C_cb0[32]).yyyy));r0.x=nativeValue10.x;
vec4 nativeValue11=fma((v3).xxyx,(C_cb0[19]).xxyx,(C_cb0[19]).zzwz);r0.yz=nativeValue11.yz;
vec4 nativeValue12=texture(C_t0_s3,((r0).yzyy).xy).zxyw;r0.yz=nativeValue12.yz;
vec4 nativeValue13=fma((r0).yzyy,(C_cb0[22]).xyxx,(v3).xyxx);r1.xy=nativeValue13.xy;
vec4 nativeValue14=((r1).xyxx)+((C_cb0[22]).zwzz);r1.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r1).xyxx,(C_cb0[23]).xyxx,(C_cb0[23]).zwzz);r1.xy=nativeValue15.xy;
vec4 nativeValue16=texture(C_t2_s4,((r1).xyxx).xy).yzwx;r0.w=nativeValue16.w;
vec4 nativeValue17=sourceSat(fma((r0).wwww,(C_cb0[24]).xxxx,(C_cb0[24]).yyyy));r0.w=nativeValue17.w;
vec4 nativeValue18=fma((C_cb0[26]).xyzw,(r0).wwww,(C_cb0[25]).xyzw);r1.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r0).xxxx)+((r1).xyzw);r1.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((v3).xxxx)+((C_cb0[34]).zzzz);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(fma((C_cb0[34]).yyyy,abs((r0).xxxx),(C_cb0[34]).xxxx));r0.x=nativeValue21.x;
vec4 nativeValue22=fma((C_cb0[36]).xyzw,(r0).xxxx,(C_cb0[35]).xyzw);r2.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=((v3).yyyy)+((C_cb0[33]).zzzz);r0.x=nativeValue23.x;
vec4 nativeValue24=sourceSat(fma((C_cb0[33]).yyyy,abs((r0).xxxx),(C_cb0[33]).xxxx));r0.x=nativeValue24.x;
vec4 nativeValue25=((r2).xyzw)*((r0).xxxx);r2.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=fma((v3).xxxy,(C_cb0[18]).xxxy,(C_cb0[18]).zzzw);r0.xw=nativeValue27.xw;
vec4 nativeValue28=fma((r0).yzyy,(C_cb0[20]).xyxx,(r0).xwxx);r0.xy=nativeValue28.xy;
vec4 nativeValue29=((r0).xyxx)+((C_cb0[20]).zwzz);r0.xy=nativeValue29.xy;
vec4 nativeValue30=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue30.x;
vec4 nativeValue31=sourceSat(fma((r0).xxxx,(C_cb0[21]).xxxx,(C_cb0[21]).yyyy));r0.x=nativeValue31.x;
vec4 nativeValue32=((r1).xyzw)*((r0).xxxx);r0.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r0).xyzx)*((C_cb0[37]).xxxx);r0.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r0).wwww)*((C_cb0[38]).xxxx);r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue40.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue41=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[17]).xxxx);r1.x=nativeValue41.x;
vec4 nativeValue42=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue42.x;
vec4 nativeValue43=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue43.yzw;
vec4 nativeValue44=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue44.y;
vec4 nativeValue45=sqrt((r1).yyyy);r1.y=nativeValue45.y;
vec4 nativeValue46=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue46.x;
vec4 nativeValue47=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue47.x;
vec4 nativeValue48=sqrt((r1).xxxx);r2.x=nativeValue48.x;
vec4 nativeValue49=((r1).wwww)/((r1).yyyy);r1.x=nativeValue49.x;
vec4 nativeValue50=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue50.y;
vec4 nativeValue51=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue51.y;
vec4 nativeValue52=sqrt((r1).yyyy);r3.z=nativeValue52.z;
vec4 nativeValue53=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue53.y;
vec4 nativeValue54=textureLod(C_t15_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue55.xyz;
vec4 nativeValue56=((v6).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue56.xy;
vec4 nativeValue57=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue57.x;
vec4 nativeValue58=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue58.y;
vec4 nativeValue59=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue59.y;
vec4 nativeValue60=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue60.x;
vec4 nativeValue61=((r0).wwww)*((r1).xxxx);r0.w=nativeValue61.w;
vec4 nativeValue62=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue63.w;
return;
}

in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
