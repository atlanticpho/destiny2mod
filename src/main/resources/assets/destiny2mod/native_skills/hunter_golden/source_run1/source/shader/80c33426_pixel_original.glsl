#version 430
uniform vec4 C_cb0[34];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v5).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-((r0).xxxy))+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r0.zw=nativeValue1.zw;
vec4 nativeValue2=sourceSat(fma((r0).zzzz,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r0.z=nativeValue2.z;
vec4 nativeValue3=sourceSat(fma((r0).wwww,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy));r0.w=nativeValue3.w;
vec4 nativeValue4=log2((r0).zzzz);r0.z=nativeValue4.z;
vec4 nativeValue5=((r0).zzzz)*((C_cb0[20]).xxxx);r0.z=nativeValue5.z;
vec4 nativeValue6=exp2((r0).zzzz);r0.z=nativeValue6.z;
vec4 nativeValue7=fma((C_cb0[23]).yyyy,(r0).zzzz,(C_cb0[23]).xxxx);r0.z=nativeValue7.z;
vec4 nativeValue8=sourceMax((r0).zzzz,(C_cb0[21]).xxxx);r0.z=nativeValue8.z;
vec4 nativeValue9=sourceMin((r0).zzzz,(C_cb0[22]).xxxx);r0.z=nativeValue9.z;
vec4 nativeValue10=sourceSat(fma((r0).xxxx,(C_cb0[18]).xxxx,(C_cb0[18]).yyyy));r1.x=nativeValue10.x;
vec4 nativeValue11=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=sourceSat(fma((r0).yyyy,(C_cb0[24]).xxxx,(C_cb0[24]).yyyy));r1.x=nativeValue12.x;
vec4 nativeValue13=((r0).wwww)*((r1).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=fma((v1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r1.xz=nativeValue14.xz;
vec4 nativeValue15=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue15.w;
vec4 nativeValue16=sourceSat(fma((r1).wwww,(C_cb0[27]).xxxx,(C_cb0[27]).yyyy));r2.x=nativeValue16.x;
vec4 nativeValue17=fma((r1).wwww,(C_cb0[9]).xxxx,(C_cb0[9]).yyyy);r1.w=nativeValue17.w;
vec4 nativeValue18=sourceSat(fma((r1).xxxx,(C_cb0[26]).xxxx,(C_cb0[26]).yyyy));r1.x=nativeValue18.x;
vec4 nativeValue19=((r2).xxxx)*((r1).xxxx);r1.x=nativeValue19.x;
vec4 nativeValue20=((r1).xxxw)*((r1).xxxw);r1.xw=nativeValue20.xw;
vec4 nativeValue21=((r0).wwww)*((r1).xxxx);r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)*((r0).zzzz);r0.z=nativeValue22.z;
vec4 nativeValue23=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue23.z;
vec4 nativeValue24=log2((r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).zzzz)*((C_cb0[28]).xxxx);r0.z=nativeValue25.z;
vec4 nativeValue26=exp2((r0).zzzz);r0.z=nativeValue26.z;
vec4 nativeValue27=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue27.z;
vec4 nativeValue28=fma((C_cb0[30]).xyzw,(r0).zzzz,(C_cb0[29]).xyzw);r2.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=(-((r0).xxxx))+((r0).yyyy);r0.y=nativeValue29.y;
vec4 nativeValue30=fma((C_cb0[11]).xxxx,(r0).yyyy,(r0).xxxx);r1.y=nativeValue30.y;
vec4 nativeValue31=fma((r1).yzyy,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r0.xy=nativeValue31.xy;
vec4 nativeValue32=fma((r1).yyyz,(C_cb0[13]).xxxy,(C_cb0[13]).zzzw);r0.zw=nativeValue32.zw;
vec4 nativeValue33=texture(C_t0_s3,((r0).zwzz).xy).yzxw;r0.z=nativeValue33.z;
vec4 nativeValue34=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue34.x;
vec4 nativeValue35=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=fma((C_cb0[14]).yyyy,(r0).xxxx,(C_cb0[14]).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=(-((v4).xxyz))+((C_cb12[14]).xxyz);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue38.x;
vec4 nativeValue39=inversesqrt((r1).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=((r0).yyzw)*((r1).xxxx);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=vec4(dot(((r0).yzwy).xyz,((v0).xyzx).xyz));r0.y=nativeValue41.y;
vec4 nativeValue42=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(fma((r0).yyyy,(C_cb0[10]).xxxx,(C_cb0[10]).yyyy));r0.y=nativeValue43.y;
vec4 nativeValue44=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*((r1).wwww);r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue46.x;
vec4 nativeValue47=sourceSat(fma((r0).xxxx,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r0.x=nativeValue47.x;
vec4 nativeValue48=fma((C_cb0[17]).xyzw,(r0).xxxx,(C_cb0[16]).xyzw);r0.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r2).xyzw)+((r0).xyzw);r0.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r0).xyzw)*((C_cb0[31]).xyzw);r0.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r0).xyzx)*((C_cb0[32]).xxxx);r0.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r0).wwww)*((C_cb0[33]).xxxx);r0.w=nativeValue52.w;
vec4 nativeValue53=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue54.xyz;
vec4 nativeValue55=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[8]).xxxx);r1.x=nativeValue55.x;
vec4 nativeValue56=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue56.x;
vec4 nativeValue57=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue57.yzw;
vec4 nativeValue58=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue58.y;
vec4 nativeValue59=sqrt((r1).yyyy);r1.y=nativeValue59.y;
vec4 nativeValue60=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue60.x;
vec4 nativeValue61=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue61.x;
vec4 nativeValue62=sqrt((r1).xxxx);r2.x=nativeValue62.x;
vec4 nativeValue63=((r1).wwww)/((r1).yyyy);r1.x=nativeValue63.x;
vec4 nativeValue64=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue64.y;
vec4 nativeValue65=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue65.y;
vec4 nativeValue66=sqrt((r1).yyyy);r3.z=nativeValue66.z;
vec4 nativeValue67=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue67.y;
vec4 nativeValue68=textureLod(C_t15_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot(((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue69.x;
vec4 nativeValue70=((r0).wwww)*((r1).xxxx);r0.w=nativeValue70.w;
vec4 nativeValue71=((v6).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue71.xy;
vec4 nativeValue72=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue72.x;
vec4 nativeValue73=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue73.y;
vec4 nativeValue74=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue74.y;
vec4 nativeValue75=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue75.x;
vec4 nativeValue76=((r0).wwww)*((r1).xxxx);r0.w=nativeValue76.w;
vec4 nativeValue77=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue77.xyz;
vec4 nativeValue78=sourceSat((C_cb0[3]).xxxx);r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).xxxx)*((r0).wwww);o0.w=nativeValue79.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyzw=(Native_TEXCOORD1).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
