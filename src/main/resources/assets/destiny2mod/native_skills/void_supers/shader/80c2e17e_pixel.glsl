#version 430
uniform vec4 C_cb0[44];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t6_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((C_cb0[2]).xyzx)*((C_cb0[3]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb0[0]).xyzx,(C_cb0[1]).xyzx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue2.w;
vec4 nativeValue3=inversesqrt((r0).wwww);r0.w=nativeValue3.w;
vec4 nativeValue4=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=((v4).xyzx)+(-((C_cb0[5]).xyzx));r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=((r1).xyzx)*((C_cb0[4]).xyzx);r1.xyz=nativeValue6.xyz;
vec4 nativeValue7=vec4(dot(((r0).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue7.x;
vec4 nativeValue8=abs((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=((v4).zzzz)+(-((C_cb0[6]).zzzz));r0.z=nativeValue9.z;
vec4 nativeValue10=sourceSat(((r0).zzzz)*((C_cb0[7]).xxxx));r0.y=nativeValue10.y;
vec4 nativeValue11=fma((r0).xxxy,(C_cb0[16]).xxxy,(C_cb0[16]).zzzw);r0.zw=nativeValue11.zw;
vec4 nativeValue12=fma((r0).xyxx,(C_cb0[8]).xyxx,(C_cb0[8]).zwzz);r1.xy=nativeValue12.xy;
vec4 nativeValue13=sourceSat(fma((r0).yyyy,(C_cb0[38]).xxxx,(C_cb0[38]).yyyy));r0.x=nativeValue13.x;
vec4 nativeValue14=((r0).xxxx)*((C_cb0[39]).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=texture(C_t4_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue15.xy;
vec4 nativeValue16=((r1).xyxx)+(-((C_cb0[10]).xyxx));r1.xy=nativeValue16.xy;
vec4 nativeValue17=fma((r1).xyxx,(C_cb0[9]).xxxx,(v3).xyxx);r1.xy=nativeValue17.xy;
vec4 nativeValue18=texture(C_t6_s1,((r0).zwzz).xy).yxzw;r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).yyyy,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=fma((C_cb0[18]).yyyy,(r0).yyyy,(C_cb0[18]).xxxx);r0.y=nativeValue20.y;
vec4 nativeValue21=fma((r1).xxxy,(C_cb0[11]).xxxy,(C_cb0[11]).zzzw);r0.zw=nativeValue21.zw;
vec4 nativeValue22=texture(C_t5_s1,((r0).zwzz).xy).xzyw;r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r1).xxxy,(C_cb0[12]).xxxy,(C_cb0[12]).zzzw);r1.zw=nativeValue23.zw;
vec4 nativeValue24=texture(C_t5_s1,((r1).zwzz).xy).xzwy;r0.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(((r0).wwww)*((r0).zzzz));r0.z=nativeValue25.z;
vec4 nativeValue26=fma((C_cb0[14]).xxxx,(r0).zzzz,(C_cb0[13]).xxxx);r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(fma((r0).zzzz,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r0.z=nativeValue27.z;
vec4 nativeValue28=(-((v4).xyzx))+((C_cb12[7]).xyzx);r2.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.w=nativeValue29.w;
vec4 nativeValue30=inversesqrt((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=vec4(dot(((r2).xyzx).xyz,((v0).xyzx).xyz));r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((r0).wwww);r0.w=nativeValue33.w;
vec4 nativeValue34=sourceSat(fma((r0).wwww,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r1.z=nativeValue34.z;
vec4 nativeValue35=fma((r0).yyyy,(r1).zzzz,(r0).zzzz);r0.y=nativeValue35.y;
vec4 nativeValue36=sourceSat(fma((r0).yyyy,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r0.z=nativeValue36.z;
vec4 nativeValue37=fma((C_cb0[30]).xyzx,(r0).zzzz,(C_cb0[29]).xyzx);r2.xyz=nativeValue37.xyz;
vec4 nativeValue38=sourceSat(fma((r0).wwww,(C_cb0[24]).xxxx,(C_cb0[24]).yyyy));r0.z=nativeValue38.z;
vec4 nativeValue39=sourceSat(fma((r0).wwww,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy));r1.z=nativeValue39.z;
vec4 nativeValue40=((r0).zzzz)*((r1).zzzz);r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=fma((C_cb0[27]).xyzx,(r0).zzzz,(C_cb0[26]).xyzx);r3.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r2).xyzx)+((r3).xyzx);r2.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r1).xxxy,(C_cb0[20]).xxxy,(C_cb0[20]).zzzw);r1.zw=nativeValue44.zw;
vec4 nativeValue45=fma((r1).xyxx,(C_cb0[21]).xyxx,(C_cb0[21]).zwzz);r1.xy=nativeValue45.xy;
vec4 nativeValue46=texture(C_t7_s1,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=texture(C_t7_s1,((r1).zwzz).xy).xyzw;r1.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r3).xyzw)*((r1).xyzw);r1.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r1).xyzw)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r1.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=sourceSat(fma((r0).wwww,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy));r0.z=nativeValue50.z;
vec4 nativeValue51=((r0).zzzz)*((r1).xyzw);r1.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=sourceSat(fma((r1).xyzw,(C_cb0[23]).xxxx,(C_cb0[23]).yyyy));r1.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=sourceSat(vec4(dot(((r1).xyzw).xyzw,((C_cb0[31]).xyzw).xyzw)));r0.z=nativeValue53.z;
vec4 nativeValue54=fma((C_cb0[33]).xxyz,(r0).zzzz,(C_cb0[32]).xxyz);r1.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r1).yyzw)+((r2).xxyz);r1.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r1).yyzw)*((C_cb0[40]).xxxx);r1.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r1).yyzw)*((C_cb13[1]).wwww);r1.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r1).yyzw)*((C_cb13[1]).xxxx);r1.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r1).yyzw)*((C_cb8[7]).xxyz);r1.yzw=nativeValue59.yzw;
vec4 nativeValue60=((v4).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue61.z;
vec4 nativeValue62=sqrt((r0).zzzz);r0.z=nativeValue62.z;
vec4 nativeValue63=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue63.x;
vec4 nativeValue64=sourceSat(fma((r0).zzzz,(C_cb0[41]).xxxx,(C_cb0[41]).yyyy));r0.z=nativeValue64.z;
vec4 nativeValue65=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue65.x;
vec4 nativeValue66=sqrt((r2).xxxx);r2.z=nativeValue66.z;
vec4 nativeValue67=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue67.xy;
vec4 nativeValue68=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r2.z=nativeValue68.z;
vec4 nativeValue69=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r2).zzzz,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((r1).yyzw,(r3).wwww,(r3).xxyz);r1.yzw=nativeValue72.yzw;
vec4 nativeValue73=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=fma((r0).zzzz,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r2).xxyz,(C_cb13[1]).xxxx,(r1).yyzw);r1.yzw=nativeValue79.yzw;
vec4 nativeValue80=sourceSat(fma((r0).wwww,(C_cb0[35]).xxxx,(C_cb0[35]).yyyy));r0.z=nativeValue80.z;
vec4 nativeValue81=sourceSat(fma((r0).wwww,(C_cb0[34]).xxxx,(C_cb0[34]).yyyy));r0.w=nativeValue81.w;
vec4 nativeValue82=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue82.z;
vec4 nativeValue83=((r0).zzzz)*((r0).wwww);r0.z=nativeValue83.z;
vec4 nativeValue84=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue84.y;
vec4 nativeValue85=sourceSat(fma((r0).yyyy,(C_cb0[36]).xxxx,(C_cb0[36]).yyyy));r0.y=nativeValue85.y;
vec4 nativeValue86=fma((C_cb0[37]).yyyy,(r0).yyyy,(C_cb0[37]).xxxx);r0.y=nativeValue86.y;
vec4 nativeValue87=((r1).xxxx)+((r0).yyyy);r0.y=nativeValue87.y;
vec4 nativeValue88=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue88.x;
vec4 nativeValue89=sourceSat(((r0).xxxx)*((C_cb0[43]).xxxx));r0.x=nativeValue89.x;
vec4 nativeValue90=((r0).xxxx)*((r1).yzwy);o0.xyz=nativeValue90.xyz;
vec4 nativeValue91=(r0).xxxx;o0.w=nativeValue91.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
