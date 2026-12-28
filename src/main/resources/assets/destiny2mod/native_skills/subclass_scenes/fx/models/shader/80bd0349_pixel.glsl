#version 430
uniform vec4 C_cb0[25];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t0_s4;
uniform sampler2D C_t1_s4;
uniform sampler2D C_t3_s4;
uniform sampler2D C_t2_s4;
uniform sampler2D C_t15_s3;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;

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
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s4,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(-((C_cb0[11]).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[10]).xxxx,(v3).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xxxy,(C_cb0[18]).xxxy,(C_cb0[18]).zzzw);r0.zw=nativeValue4.zw;
vec4 nativeValue5=fma((r0).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r0.xy=nativeValue5.xy;
vec4 nativeValue6=texture(C_t1_s4,((r0).xyxx).xy).xyzw;r1.xyz=nativeValue6.xyz;
vec4 nativeValue7=sourceSat(fma((r1).xyzx,(C_cb0[13]).xxxx,(C_cb0[13]).yyyy));r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=texture(C_t3_s4,((r0).zwzz).xy).xyzw;r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(fma((r0).xxxx,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=(C_cb0[20]).xxxx;r0.y=nativeValue10.y;
vec4 nativeValue11=texture(C_t2_s4,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r0).xxxx);r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((C_cb0[24]).xxxx);r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue15.w;
if(floatBitsToUint((r1).wwww).x!=0u)discard;
vec4 nativeValue16=(-((v4).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue16.xyz;
vec4 nativeValue17=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r1.w=nativeValue17.w;
vec4 nativeValue18=inversesqrt((r1).wwww);r1.w=nativeValue18.w;
vec4 nativeValue19=((r1).wwww)*((r2).xyzx);r2.xyz=nativeValue19.xyz;
vec4 nativeValue20=vec4(dot(((r2).xyzx).xyz,((v0).xyzx).xyz));r1.w=nativeValue20.w;
vec4 nativeValue21=((r1).wwww)*((r1).wwww);r1.w=nativeValue21.w;
vec4 nativeValue22=sourceSat(fma((r1).wwww,(C_cb0[14]).xxxx,(C_cb0[14]).yyyy));r1.w=nativeValue22.w;
vec4 nativeValue23=log2((r1).wwww);r1.w=nativeValue23.w;
vec4 nativeValue24=((r1).wwww)*((C_cb0[15]).xxxx);r1.w=nativeValue24.w;
vec4 nativeValue25=exp2((r1).wwww);r1.w=nativeValue25.w;
vec4 nativeValue26=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue26.w;
vec4 nativeValue27=fma((C_cb0[17]).xyzx,(r1).wwww,(C_cb0[16]).xyzx);r2.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r1).xyzx)*((r2).xyzx);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r1).xyzx,(C_cb0[21]).xxxx,(r0).xyzx);r0.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r0).xyzx)*((C_cb0[8]).xyzx);r0.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r0).xyzx)*((C_cb0[23]).xxxx);r0.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue33.xyz;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[7]).xxxx);r1.x=nativeValue34.x;
vec4 nativeValue35=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue35.x;
vec4 nativeValue36=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue36.yzw;
vec4 nativeValue37=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue37.y;
vec4 nativeValue38=sqrt((r1).yyyy);r1.y=nativeValue38.y;
vec4 nativeValue39=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue40.x;
vec4 nativeValue41=sqrt((r1).xxxx);r2.x=nativeValue41.x;
vec4 nativeValue42=((r1).wwww)/((r1).yyyy);r1.x=nativeValue42.x;
vec4 nativeValue43=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue43.y;
vec4 nativeValue44=textureLod(C_t15_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r0).xyzx)*((r2).xyzx);r0.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue46.x;
vec4 nativeValue47=sourceSat(fma((r1).yyyy,(C_cb0[3]).xxxx,(C_cb0[3]).yyyy));r1.y=nativeValue47.y;
vec4 nativeValue48=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue48.x;
vec4 nativeValue49=sqrt((r1).xxxx);r2.z=nativeValue49.z;
vec4 nativeValue50=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue50.xy;
vec4 nativeValue51=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue51.x;
vec4 nativeValue52=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r1).xxxx,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r0).xyzx,(r3).wwww,(r3).xyzx);r0.xyz=nativeValue55.xyz;
vec4 nativeValue56=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r1).yyyy,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r2).wwww,(C_cb0[6]).xxxx,-((r2).wwww));r2.x=nativeValue60.x;
vec4 nativeValue61=fma((r1).wwww,(r2).xxxx,(r1).wwww);r1.w=nativeValue61.w;
vec4 nativeValue62=((C_cb0[5]).xxxx)*((C_cb13[1]).xxxx);r2.x=nativeValue62.x;
vec4 nativeValue63=((r1).wwww)*((r2).xxxx);r1.w=nativeValue63.w;
vec4 nativeValue64=fma(-((r2).xxxx),(r2).wwww,(r2).xxxx);r2.x=nativeValue64.x;
vec4 nativeValue65=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((C_cb0[4]).xyzx,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).xyzx)+((r1).xyzx);r0.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue68.xyz;
vec4 nativeValue69=(r0).wwww;o0.w=nativeValue69.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
