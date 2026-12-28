#version 430
uniform vec4 C_cb0[35];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t6_s1;
uniform sampler2D C_t4_s1;
uniform sampler2D C_t5_s1;
uniform sampler2D C_t7_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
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
vec4 nativeValue0=fma((v5).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue0.x;
vec4 nativeValue1=fma((v1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue1.y;
vec4 nativeValue2=fma((r0).xxxy,(C_cb0[0]).xxxy,(C_cb0[0]).zzzw);r0.zw=nativeValue2.zw;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[8]).xyxx,(C_cb0[8]).zwzz);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t6_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=fma((r0).xxxx,(C_cb0[9]).xxxx,(C_cb0[9]).yyyy);r0.x=nativeValue5.x;
vec4 nativeValue6=fma((C_cb0[10]).yyyy,(r0).xxxx,(C_cb0[10]).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=texture(C_t4_s1,((r0).zwzz).xy).zxyw;r0.yz=nativeValue7.yz;
vec4 nativeValue8=((r0).yyzy)+(-((C_cb0[2]).xxyx));r0.yz=nativeValue8.yz;
vec4 nativeValue9=fma((r0).yyzy,(C_cb0[1]).xxxx,(v3).xxyx);r0.yz=nativeValue9.yz;
vec4 nativeValue10=fma((r0).yzyy,(C_cb0[3]).xyxx,(C_cb0[3]).zwzz);r1.xy=nativeValue10.xy;
vec4 nativeValue11=texture(C_t5_s1,((r1).xyxx).xy).xzwy;r0.w=nativeValue11.w;
vec4 nativeValue12=fma((r0).yzyy,(C_cb0[4]).xyxx,(C_cb0[4]).zwzz);r1.xy=nativeValue12.xy;
vec4 nativeValue13=texture(C_t5_s1,((r1).xyxx).xy).yxzw;r1.x=nativeValue13.x;
vec4 nativeValue14=sourceSat(((r0).wwww)*((r1).xxxx));r0.w=nativeValue14.w;
vec4 nativeValue15=fma((C_cb0[6]).xxxx,(r0).wwww,(C_cb0[5]).xxxx);r0.w=nativeValue15.w;
vec4 nativeValue16=sourceSat(fma((r0).wwww,(C_cb0[7]).xxxx,(C_cb0[7]).yyyy));r0.w=nativeValue16.w;
vec4 nativeValue17=(-((v4).xyzx))+((C_cb12[7]).xyzx);r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue18.w;
vec4 nativeValue19=inversesqrt((r1).wwww);r1.w=nativeValue19.w;
vec4 nativeValue20=((r1).wwww)*((r1).xyzx);r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=vec4(dot(((r1).xyzx).xyz,((v0).xyzx).xyz));r1.x=nativeValue21.x;
vec4 nativeValue22=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue22.x;
vec4 nativeValue23=sourceSat(fma((r1).xxxx,(C_cb0[11]).xxxx,(C_cb0[11]).yyyy));r1.y=nativeValue23.y;
vec4 nativeValue24=fma((r0).xxxx,(r1).yyyy,(r0).wwww);r0.x=nativeValue24.x;
vec4 nativeValue25=sourceSat(fma((r0).xxxx,(C_cb0[20]).xxxx,(C_cb0[20]).yyyy));r0.w=nativeValue25.w;
vec4 nativeValue26=fma((C_cb0[22]).xxyz,(r0).wwww,(C_cb0[21]).xxyz);r1.yzw=nativeValue26.yzw;
vec4 nativeValue27=sourceSat(fma((r1).xxxx,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r0.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(fma((r1).xxxx,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy));r2.x=nativeValue28.x;
vec4 nativeValue29=((r0).wwww)*((r2).xxxx);r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=fma((C_cb0[19]).xyzx,(r0).wwww,(C_cb0[18]).xyzx);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r1).yyzw)+((r2).xxyz);r1.yzw=nativeValue32.yzw;
vec4 nativeValue33=fma((r0).yzyy,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r2.xy=nativeValue33.xy;
vec4 nativeValue34=fma((r0).yyzy,(C_cb0[13]).xxyx,(C_cb0[13]).zzwz);r0.yz=nativeValue34.yz;
vec4 nativeValue35=texture(C_t7_s1,((r0).yzyy).xy).xyzw;r3.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=texture(C_t7_s1,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r3).xyzw)*((r2).xyzw);r2.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r2).xyzw)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r2.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=sourceSat(fma((r1).xxxx,(C_cb0[14]).xxxx,(C_cb0[14]).yyyy));r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)*((r2).xyzw);r2.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=sourceSat(fma((r2).xyzw,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r2.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=sourceSat(vec4(dot(((r2).xyzw).xyzw,((C_cb0[23]).xyzw).xyzw)));r0.y=nativeValue42.y;
vec4 nativeValue43=fma((C_cb0[25]).xxyz,(r0).yyyy,(C_cb0[24]).xxyz);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzw)+((r1).yyzw);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).yyzw)*((C_cb0[31]).xxxx);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=((v4).xxyz)+(-((C_cb12[7]).xxyz));r1.yzw=nativeValue49.yzw;
vec4 nativeValue50=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue50.y;
vec4 nativeValue51=sqrt((r1).yyyy);r1.y=nativeValue51.y;
vec4 nativeValue52=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.z=nativeValue52.z;
vec4 nativeValue53=sourceSat(fma((r1).yyyy,(C_cb0[32]).xxxx,(C_cb0[32]).yyyy));r1.y=nativeValue53.y;
vec4 nativeValue54=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue54.z;
vec4 nativeValue55=sqrt((r1).zzzz);r3.z=nativeValue55.z;
vec4 nativeValue56=((v6).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue56.xy;
vec4 nativeValue57=textureLod(C_t21_s3,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue57.z;
vec4 nativeValue58=textureLod(C_t20_s3,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r1).zzzz,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r0).yyzw,(r4).wwww,(r4).xxyz);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=texture(C_t11_s2,((r3).xyxx).xy).xyzw;r4.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=texture(C_t13_s2,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=(-((r3).xyzw))+((r4).xyzw);r4.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((r1).yyyy,(r4).xyzw,(r3).xyzw);r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r3).xxyz)*((C_cb8[5]).xxyz);r1.yzw=nativeValue66.yzw;
vec4 nativeValue67=fma((r3).wwww,(C_cb8[6]).xxyz,(r1).yyzw);r1.yzw=nativeValue67.yzw;
vec4 nativeValue68=fma((r1).yyzw,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=sourceSat(fma((r1).xxxx,(C_cb0[27]).xxxx,(C_cb0[27]).yyyy));r1.y=nativeValue69.y;
vec4 nativeValue70=sourceSat(fma((r1).xxxx,(C_cb0[26]).xxxx,(C_cb0[26]).yyyy));r1.x=nativeValue70.x;
vec4 nativeValue71=((r1).yyyy)*((r1).yyyy);r1.y=nativeValue71.y;
vec4 nativeValue72=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue72.x;
vec4 nativeValue73=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue73.x;
vec4 nativeValue74=sourceSat(fma((r0).xxxx,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r0.x=nativeValue74.x;
vec4 nativeValue75=fma((C_cb0[29]).yyyy,(r0).xxxx,(C_cb0[29]).xxxx);r0.x=nativeValue75.x;
vec4 nativeValue76=((r2).xxxx)+((r0).xxxx);r0.x=nativeValue76.x;
vec4 nativeValue77=((r0).xxxx)*((C_cb0[30]).xxxx);r0.x=nativeValue77.x;
vec4 nativeValue78=sourceSat(((r0).xxxx)*((C_cb0[34]).xxxx));r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue79.xyz;
vec4 nativeValue80=(r0).xxxx;o0.w=nativeValue80.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyzw=(Native_TEXCOORD1).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
