#version 430
uniform vec4 C_cb0[42];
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
vec4 r0,r1,r2,r3,r4;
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
vec4 nativeValue12=fma((r0).xyxx,(C_cb0[8]).xyxx,(C_cb0[8]).zwzz);r0.xy=nativeValue12.xy;
vec4 nativeValue13=texture(C_t4_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue13.xy;
vec4 nativeValue14=((r0).xyxx)+(-((C_cb0[10]).xyxx));r0.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r0).xyxx,(C_cb0[9]).xxxx,(v3).xyxx);r0.xy=nativeValue15.xy;
vec4 nativeValue16=texture(C_t6_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r0).zzzz,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy);r0.z=nativeValue17.z;
vec4 nativeValue18=fma((C_cb0[18]).yyyy,(r0).zzzz,(C_cb0[18]).xxxx);r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue19.xy;
vec4 nativeValue20=texture(C_t5_s1,((r1).xyxx).xy).xzwy;r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r1.xy=nativeValue21.xy;
vec4 nativeValue22=texture(C_t5_s1,((r1).xyxx).xy).yxzw;r1.x=nativeValue22.x;
vec4 nativeValue23=sourceSat(((r0).wwww)*((r1).xxxx));r0.w=nativeValue23.w;
vec4 nativeValue24=fma((C_cb0[14]).xxxx,(r0).wwww,(C_cb0[13]).xxxx);r0.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(fma((r0).wwww,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r0.w=nativeValue25.w;
vec4 nativeValue26=(-((v4).xyzx))+((C_cb12[7]).xyzx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue27.w;
vec4 nativeValue28=inversesqrt((r1).wwww);r1.w=nativeValue28.w;
vec4 nativeValue29=((r1).wwww)*((r1).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=vec4(dot(((r1).xyzx).xyz,((v0).xyzx).xyz));r1.x=nativeValue30.x;
vec4 nativeValue31=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue31.x;
vec4 nativeValue32=sourceSat(fma((r1).xxxx,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r1.y=nativeValue32.y;
vec4 nativeValue33=fma((r0).zzzz,(r1).yyyy,(r0).wwww);r0.z=nativeValue33.z;
vec4 nativeValue34=sourceSat(fma((r0).zzzz,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r0.w=nativeValue34.w;
vec4 nativeValue35=fma((C_cb0[30]).xxyz,(r0).wwww,(C_cb0[29]).xxyz);r1.yzw=nativeValue35.yzw;
vec4 nativeValue36=sourceSat(fma((r1).xxxx,(C_cb0[24]).xxxx,(C_cb0[24]).yyyy));r0.w=nativeValue36.w;
vec4 nativeValue37=sourceSat(fma((r1).xxxx,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy));r2.x=nativeValue37.x;
vec4 nativeValue38=((r0).wwww)*((r2).xxxx);r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)*((r0).wwww);r0.w=nativeValue39.w;
vec4 nativeValue40=fma((C_cb0[27]).xyzx,(r0).wwww,(C_cb0[26]).xyzx);r2.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r1).yyzw)+((r2).xxyz);r1.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((r0).xyxx,(C_cb0[20]).xyxx,(C_cb0[20]).zwzz);r2.xy=nativeValue42.xy;
vec4 nativeValue43=fma((r0).xyxx,(C_cb0[21]).xyxx,(C_cb0[21]).zwzz);r0.xy=nativeValue43.xy;
vec4 nativeValue44=texture(C_t7_s1,((r0).xyxx).xy).xyzw;r3.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=texture(C_t7_s1,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r3).xyzw)*((r2).xyzw);r2.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r2).xyzw)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r2.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=sourceSat(fma((r1).xxxx,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy));r0.x=nativeValue48.x;
vec4 nativeValue49=((r0).xxxx)*((r2).xyzw);r2.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=sourceSat(fma((r2).xyzw,(C_cb0[23]).xxxx,(C_cb0[23]).yyyy));r2.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=sourceSat(vec4(dot(((r2).xyzw).xyzw,((C_cb0[31]).xyzw).xyzw)));r0.x=nativeValue51.x;
vec4 nativeValue52=fma((C_cb0[33]).xyxz,(r0).xxxx,(C_cb0[32]).xyxz);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r0).xyxw)+((r1).yzyw);r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=((r0).xyxw)*((C_cb0[38]).xxxx);r0.xyw=nativeValue54.xyw;
vec4 nativeValue55=((r0).xyxw)*((C_cb13[1]).wwww);r0.xyw=nativeValue55.xyw;
vec4 nativeValue56=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue56.xyw;
vec4 nativeValue57=((r0).xyxw)*((C_cb8[7]).xyxz);r0.xyw=nativeValue57.xyw;
vec4 nativeValue58=((v4).xxyz)+(-((C_cb12[7]).xxyz));r1.yzw=nativeValue58.yzw;
vec4 nativeValue59=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue59.y;
vec4 nativeValue60=sqrt((r1).yyyy);r1.y=nativeValue60.y;
vec4 nativeValue61=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.z=nativeValue61.z;
vec4 nativeValue62=sourceSat(fma((r1).yyyy,(C_cb0[39]).xxxx,(C_cb0[39]).yyyy));r1.y=nativeValue62.y;
vec4 nativeValue63=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue63.z;
vec4 nativeValue64=sqrt((r1).zzzz);r3.z=nativeValue64.z;
vec4 nativeValue65=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue65.xy;
vec4 nativeValue66=textureLod(C_t21_s3,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue66.z;
vec4 nativeValue67=textureLod(C_t20_s3,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((r1).zzzz,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r0).xyxw,(r4).wwww,(r4).xyxz);r0.xyw=nativeValue70.xyw;
vec4 nativeValue71=texture(C_t11_s2,((r3).xyxx).xy).xyzw;r4.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=texture(C_t13_s2,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=(-((r3).xyzw))+((r4).xyzw);r4.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r1).yyyy,(r4).xyzw,(r3).xyzw);r3.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r3).xxyz)*((C_cb8[5]).xxyz);r1.yzw=nativeValue75.yzw;
vec4 nativeValue76=fma((r3).wwww,(C_cb8[6]).xxyz,(r1).yyzw);r1.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r1).yzyw,(C_cb13[1]).xxxx,(r0).xyxw);r0.xyw=nativeValue77.xyw;
vec4 nativeValue78=sourceSat(fma((r1).xxxx,(C_cb0[35]).xxxx,(C_cb0[35]).yyyy));r1.y=nativeValue78.y;
vec4 nativeValue79=sourceSat(fma((r1).xxxx,(C_cb0[34]).xxxx,(C_cb0[34]).yyyy));r1.x=nativeValue79.x;
vec4 nativeValue80=((r1).yyyy)*((r1).yyyy);r1.y=nativeValue80.y;
vec4 nativeValue81=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue81.x;
vec4 nativeValue82=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue82.z;
vec4 nativeValue83=sourceSat(fma((r0).zzzz,(C_cb0[36]).xxxx,(C_cb0[36]).yyyy));r0.z=nativeValue83.z;
vec4 nativeValue84=fma((C_cb0[37]).yyyy,(r0).zzzz,(C_cb0[37]).xxxx);r0.z=nativeValue84.z;
vec4 nativeValue85=((r2).xxxx)+((r0).zzzz);r0.z=nativeValue85.z;
vec4 nativeValue86=sourceSat(((r0).zzzz)*((C_cb0[41]).xxxx));r0.z=nativeValue86.z;
vec4 nativeValue87=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue87.xyz;
vec4 nativeValue88=(r0).zzzz;o0.w=nativeValue88.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
