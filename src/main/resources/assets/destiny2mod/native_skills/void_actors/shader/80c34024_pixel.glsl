#version 430
uniform vec4 C_cb0[22];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t0_s4;
uniform sampler2D C_t2_s4;
uniform sampler2D C_t3_s5;
uniform sampler2D C_t1_s5;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[14]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=vec4(dot(((r0).xyzx).xyz,((v0).xyzx).xyz));r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=sourceSat(fma((r0).xxxx,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r0.y=nativeValue6.y;
vec4 nativeValue7=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).yyyy)*((C_cb0[21]).xxxx);r0.y=nativeValue8.y;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue9.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue10=sourceSat(fma((r0).xxxx,(C_cb0[18]).xxxx,(C_cb0[18]).yyyy));r1.x=nativeValue10.x;
vec4 nativeValue11=sourceSat(fma((r0).xxxx,(C_cb0[12]).xxxx,(C_cb0[12]).yyyy));r2.x=nativeValue11.x;
vec4 nativeValue12=fma((v3).xxyx,(C_cb0[15]).xxyx,(C_cb0[15]).zzwz);r0.xz=nativeValue12.xz;
vec4 nativeValue13=texture(C_t0_s4,((r0).xzxx).xy).xzyw;r0.xz=nativeValue13.xz;
vec4 nativeValue14=((r0).xxzx)+(-((C_cb0[17]).xxyx));r0.xz=nativeValue14.xz;
vec4 nativeValue15=fma((r0).xxzx,(C_cb0[16]).xxxx,(v3).xxyx);r0.xz=nativeValue15.xz;
vec4 nativeValue16=texture(C_t2_s4,((r0).xzxx).xy).yxzw;r1.y=nativeValue16.y;
vec4 nativeValue17=texture(C_t3_s5,((r1).xyxx).xy).xwyz;r0.xzw=nativeValue17.xzw;
vec4 nativeValue18=((v3).yyyy)+((C_cb0[14]).zzzz);r1.x=nativeValue18.x;
vec4 nativeValue19=sourceSat(fma((C_cb0[14]).yyyy,abs((r1).xxxx),(C_cb0[14]).xxxx));r1.x=nativeValue19.x;
vec4 nativeValue20=((r0).xxzw)*((r1).xxxx);r0.xzw=nativeValue20.xzw;
vec4 nativeValue21=fma((v3).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue21.xy;
vec4 nativeValue22=texture(C_t0_s4,((r1).xyxx).xy).xyzw;r1.xy=nativeValue22.xy;
vec4 nativeValue23=((r1).xyxx)+(-((C_cb0[11]).xyxx));r1.xy=nativeValue23.xy;
vec4 nativeValue24=fma((r1).xyxx,(C_cb0[10]).xxxx,(v3).xyxx);r1.xy=nativeValue24.xy;
vec4 nativeValue25=texture(C_t2_s4,((r1).xyxx).xy).yxzw;r2.y=nativeValue25.y;
vec4 nativeValue26=texture(C_t1_s5,((r2).xyxx).xy).xyzw;r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((r1).xxyz,(C_cb0[13]).xxyz,(r0).xxzw);r0.xzw=nativeValue27.xzw;
vec4 nativeValue28=(-((C_cb0[6]).xyzx))+((C_cb0[7]).xyzx);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((C_cb0[8]).xxxx,(r1).xyzx,(C_cb0[6]).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r0).xxzw)*((r1).xxyz);r0.xzw=nativeValue30.xzw;
vec4 nativeValue31=((r0).xxzw)*((C_cb0[20]).xxxx);r0.xzw=nativeValue31.xzw;
vec4 nativeValue32=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue32.xzw;
vec4 nativeValue33=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue33.xzw;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[5]).xxxx);r1.x=nativeValue34.x;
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
vec4 nativeValue45=((r0).xxzw)*((r2).xxyz);r0.xzw=nativeValue45.xzw;
vec4 nativeValue46=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue46.x;
vec4 nativeValue47=sourceSat(fma((r1).yyyy,(C_cb0[1]).xxxx,(C_cb0[1]).yyyy));r1.y=nativeValue47.y;
vec4 nativeValue48=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue48.x;
vec4 nativeValue49=sqrt((r1).xxxx);r2.z=nativeValue49.z;
vec4 nativeValue50=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue50.xy;
vec4 nativeValue51=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue51.x;
vec4 nativeValue52=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r1).xxxx,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r0).xxzw,(r3).wwww,(r3).xxyz);r0.xzw=nativeValue55.xzw;
vec4 nativeValue56=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r1).yyyy,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r2).wwww,(C_cb0[4]).xxxx,-((r2).wwww));r2.x=nativeValue60.x;
vec4 nativeValue61=fma((r1).wwww,(r2).xxxx,(r1).wwww);r1.w=nativeValue61.w;
vec4 nativeValue62=((C_cb0[3]).xxxx)*((C_cb13[1]).xxxx);r2.x=nativeValue62.x;
vec4 nativeValue63=((r1).wwww)*((r2).xxxx);r1.w=nativeValue63.w;
vec4 nativeValue64=fma(-((r2).xxxx),(r2).wwww,(r2).xxxx);r2.x=nativeValue64.x;
vec4 nativeValue65=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((C_cb0[2]).xyzx,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).xxzw)+((r1).xxyz);r0.xzw=nativeValue67.xzw;
vec4 nativeValue68=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue68.xyz;
vec4 nativeValue69=(r0).yyyy;o0.w=nativeValue69.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
