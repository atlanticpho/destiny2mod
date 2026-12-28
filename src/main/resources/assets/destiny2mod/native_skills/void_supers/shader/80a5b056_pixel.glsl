#version 430
uniform vec4 C_cb0[42];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t4_s1;
uniform sampler2D C_t6_s1;
uniform sampler2D C_t5_s1;
uniform sampler2D C_t7_s1;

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
vec4 nativeValue0=((v4).xyzx)+(-((C_cb12[7]).xyzx));r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue1.x;
vec4 nativeValue2=sqrt((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue3.x;
vec4 nativeValue4=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=sqrt((r0).xxxx);r0.z=nativeValue5.z;
vec4 nativeValue6=((v5).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue6.xy;
vec4 nativeValue7=textureLod(C_t21_s2,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue7.z;
vec4 nativeValue8=textureLod(C_t20_s2,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).zzzz,(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=((C_cb0[2]).xxyz)*((C_cb0[3]).xxyz);r0.yzw=nativeValue11.yzw;
vec4 nativeValue12=fma((C_cb0[0]).xxyz,(C_cb0[1]).xxyz,(r0).yyzw);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue13.x;
vec4 nativeValue14=inversesqrt((r1).xxxx);r1.x=nativeValue14.x;
vec4 nativeValue15=((r0).yyzw)*((r1).xxxx);r0.yzw=nativeValue15.yzw;
vec4 nativeValue16=((v4).xyzx)+(-((C_cb0[5]).xyzx));r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r1).xyzx)*((C_cb0[4]).xyzx);r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=vec4(dot(((r0).yzwy).xyz,((r1).xyzx).xyz));r0.y=nativeValue18.y;
vec4 nativeValue19=abs((r0).yyyy);r1.x=nativeValue19.x;
vec4 nativeValue20=((v4).zzzz)+(-((C_cb0[6]).zzzz));r0.y=nativeValue20.y;
vec4 nativeValue21=sourceSat(((r0).yyyy)*((C_cb0[7]).xxxx));r1.y=nativeValue21.y;
vec4 nativeValue22=fma((r1).xxyx,(C_cb0[16]).xxyx,(C_cb0[16]).zzwz);r0.yz=nativeValue22.yz;
vec4 nativeValue23=fma((r1).xyxx,(C_cb0[8]).xyxx,(C_cb0[8]).zwzz);r1.xy=nativeValue23.xy;
vec4 nativeValue24=texture(C_t4_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue24.xy;
vec4 nativeValue25=((r1).xyxx)+(-((C_cb0[10]).xyxx));r1.xy=nativeValue25.xy;
vec4 nativeValue26=fma((r1).xyxx,(C_cb0[9]).xxxx,(v3).xyxx);r1.xy=nativeValue26.xy;
vec4 nativeValue27=texture(C_t6_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue27.y;
vec4 nativeValue28=fma((r0).yyyy,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy);r0.y=nativeValue28.y;
vec4 nativeValue29=fma((C_cb0[18]).yyyy,(r0).yyyy,(C_cb0[18]).xxxx);r0.y=nativeValue29.y;
vec4 nativeValue30=fma((r1).xxxy,(C_cb0[11]).xxxy,(C_cb0[11]).zzzw);r0.zw=nativeValue30.zw;
vec4 nativeValue31=texture(C_t5_s1,((r0).zwzz).xy).xzyw;r0.z=nativeValue31.z;
vec4 nativeValue32=fma((r1).xxxy,(C_cb0[12]).xxxy,(C_cb0[12]).zzzw);r1.zw=nativeValue32.zw;
vec4 nativeValue33=texture(C_t5_s1,((r1).zwzz).xy).xzwy;r0.w=nativeValue33.w;
vec4 nativeValue34=sourceSat(((r0).wwww)*((r0).zzzz));r0.z=nativeValue34.z;
vec4 nativeValue35=fma((C_cb0[14]).xxxx,(r0).zzzz,(C_cb0[13]).xxxx);r0.z=nativeValue35.z;
vec4 nativeValue36=sourceSat(fma((r0).zzzz,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r0.z=nativeValue36.z;
vec4 nativeValue37=(-((v4).xyzx))+((C_cb12[7]).xyzx);r2.xyz=nativeValue37.xyz;
vec4 nativeValue38=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.w=nativeValue38.w;
vec4 nativeValue39=inversesqrt((r0).wwww);r0.w=nativeValue39.w;
vec4 nativeValue40=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((r2).xyzx).xyz,((v0).xyzx).xyz));r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)*((r0).wwww);r0.w=nativeValue42.w;
vec4 nativeValue43=sourceSat(fma((r0).wwww,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r1.z=nativeValue43.z;
vec4 nativeValue44=fma((r0).yyyy,(r1).zzzz,(r0).zzzz);r0.y=nativeValue44.y;
vec4 nativeValue45=sourceSat(fma((r0).wwww,(C_cb0[35]).xxxx,(C_cb0[35]).yyyy));r0.z=nativeValue45.z;
vec4 nativeValue46=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue46.z;
vec4 nativeValue47=sourceSat(fma((r0).wwww,(C_cb0[34]).xxxx,(C_cb0[34]).yyyy));r1.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*((r1).zzzz);r0.z=nativeValue48.z;
vec4 nativeValue49=((r0).zzzz)*((r0).yyyy);r0.z=nativeValue49.z;
vec4 nativeValue50=sourceSat(fma((r0).yyyy,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r0.y=nativeValue50.y;
vec4 nativeValue51=fma((C_cb0[30]).xyzx,(r0).yyyy,(C_cb0[29]).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=sourceSat(fma((r0).zzzz,(C_cb0[36]).xxxx,(C_cb0[36]).yyyy));r0.y=nativeValue52.y;
vec4 nativeValue53=fma((C_cb0[37]).yyyy,(r0).yyyy,(C_cb0[37]).xxxx);r0.y=nativeValue53.y;
vec4 nativeValue54=fma((r1).xxxy,(C_cb0[20]).xxxy,(C_cb0[20]).zzzw);r1.zw=nativeValue54.zw;
vec4 nativeValue55=fma((r1).xyxx,(C_cb0[21]).xyxx,(C_cb0[21]).zwzz);r1.xy=nativeValue55.xy;
vec4 nativeValue56=texture(C_t7_s1,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=texture(C_t7_s1,((r1).zwzz).xy).xyzw;r1.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r3).xyzw)*((r1).xyzw);r1.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r1).xyzw)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r1.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=sourceSat(fma((r0).wwww,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy));r0.z=nativeValue60.z;
vec4 nativeValue61=((r0).zzzz)*((r1).xyzw);r1.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=sourceSat(fma((r1).xyzw,(C_cb0[23]).xxxx,(C_cb0[23]).yyyy));r1.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r0).yyyy)+((r1).xxxx);r0.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(vec4(dot(((r1).xyzw).xyzw,((C_cb0[31]).xyzw).xyzw)));r0.z=nativeValue64.z;
vec4 nativeValue65=fma((C_cb0[33]).xyzx,(r0).zzzz,(C_cb0[32]).xyzx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=sourceSat(((r0).yyyy)*((C_cb0[41]).xxxx));r0.y=nativeValue66.y;
vec4 nativeValue67=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue67.x;
vec4 nativeValue68=sourceSat(fma((r0).wwww,(C_cb0[24]).xxxx,(C_cb0[24]).yyyy));r0.y=nativeValue68.y;
vec4 nativeValue69=sourceSat(fma((r0).wwww,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy));r0.z=nativeValue69.z;
vec4 nativeValue70=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue70.y;
vec4 nativeValue71=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue71.y;
vec4 nativeValue72=fma((C_cb0[27]).xxyz,(r0).yyyy,(C_cb0[26]).xxyz);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r2).xxyz)+((r0).yyzw);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r1).xxyz)+((r0).yyzw);r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r0).yyzw)*((C_cb0[38]).xxxx);r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue80.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
