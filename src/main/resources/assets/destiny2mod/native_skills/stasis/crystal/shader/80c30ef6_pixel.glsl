#version 430
uniform vec4 C_cb0[125];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t10_s2;
uniform sampler2D C_t10_s1;
uniform sampler3D C_t21_s6;
uniform sampler2D C_t20_s6;
uniform sampler2D C_t11_s5;
uniform sampler2D C_t13_s5;
uniform sampler2D C_t10_s4;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=sourceSat((r0).xxxx);r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3ce63c75u,0x3ce63c75u,0x3ce63c75u,0x3ce63c75u)),uintBitsToFloat(uvec4(0x3f749ff9u,0x3f749ff9u,0x3f749ff9u,0x3f749ff9u)));r0.x=nativeValue9.x;
vec4 nativeValue10=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f0e38ebu,0x3f0e38ebu,0x3f0e38ebu,0x3f0e38ebu)),uintBitsToFloat(uvec4(0x3ee38e2au,0x3ee38e2au,0x3ee38e2au,0x3ee38e2au)));r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).xyxx)*((r0).xyxx);r0.xy=nativeValue13.xy;
vec4 nativeValue14=((v0).yyyy)+((v0).xxxx);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.x=nativeValue15.x;
vec4 nativeValue16=(v0).yyyy;r1.y=nativeValue16.y;
vec4 nativeValue17=fma((r1).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r0.zw=nativeValue17.zw;
vec4 nativeValue18=texture(C_t0_s3,((r0).zwzz).xy).zwxy;r0.zw=nativeValue18.zw;
vec4 nativeValue19=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue19.zw;
vec4 nativeValue20=fma((r1).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r1.zw=nativeValue20.zw;
vec4 nativeValue21=texture(C_t1_s3,((r1).xyxx).xy).xyzw;r1.x=nativeValue21.x;
vec4 nativeValue22=fma((r1).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc03c28f6u,0xc03c28f6u,0xc03c28f6u,0xc03c28f6u)));r1.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).zzzw,(C_cb0[109]).xxxx,(r1).zzzw);r0.zw=nativeValue23.zw;
vec4 nativeValue24=texture(C_t0_s3,((r0).zwzz).xy).yzxw;r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40066666u,0x40066666u,0x40066666u,0x40066666u)),uintBitsToFloat(uvec4(0xbf7d70a4u,0xbf7d70a4u,0xbf7d70a4u,0xbf7d70a4u)));r0.z=nativeValue25.z;
vec4 nativeValue26=((r1).xxxx)*((r0).zzzz);r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(((r0).zzzz)*((C_cb0[113]).xxxx));r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf8ccccdu,0xbf8ccccdu,0xbf8ccccdu,0xbf8ccccdu)),uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)));r0.z=nativeValue28.z;
vec4 nativeValue29=((v4).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue29.xy;
vec4 nativeValue30=texture(C_t10_s2,((r1).xyxx).xy).yzwx;r0.w=nativeValue30.w;
vec4 nativeValue31=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(fma((r1).wwww,(C_cb0[104]).xxxx,(C_cb0[103]).xxxx));r1.w=nativeValue32.w;
vec4 nativeValue33=sourceSat(fma((r0).wwww,(C_cb0[105]).xxxx,(r1).wwww));r0.w=nativeValue33.w;
vec4 nativeValue34=fma((r0).xxxx,(r0).xxxx,-((r0).wwww));r0.x=nativeValue34.x;
vec4 nativeValue35=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=texture(C_t10_s1,((r1).xyxx).xy).yzxw;r0.z=nativeValue38.z;
vec4 nativeValue39=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue39.z;
vec4 nativeValue40=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x3b1fd7a1u,0x3b1fd7a1u,0x3b1fd7a1u,0x3b1fd7a1u)),uintBitsToFloat(uvec4(0x3f79c194u,0x3f79c194u,0x3f79c194u,0x3f79c194u))));r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue42.x;
vec4 nativeValue43=sourceSat(((r0).xxxx)*((C_cb0[115]).xxxx));r0.x=nativeValue43.x;
vec4 nativeValue44=log2((r0).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[124]).xxxx);r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue46.x;
vec4 nativeValue47=exp2((r0).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue48.x;
vec4 nativeValue49=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue49.y;
vec4 nativeValue50=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue51.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue52=(-((C_cb0[15]).xxyz))+((C_cb0[98]).xxyz);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=fma((C_cb0[17]).zzzz,(r0).yyzw,(C_cb0[15]).xxyz);r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzw)*((C_cb0[17]).wwww);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue61.w;
vec4 nativeValue62=sqrt((r1).wwww);r1.w=nativeValue62.w;
vec4 nativeValue63=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue63.x;
vec4 nativeValue64=sourceSat(fma((r1).wwww,(C_cb0[122]).xxxx,(C_cb0[122]).yyyy));r1.w=nativeValue64.w;
vec4 nativeValue65=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue65.x;
vec4 nativeValue66=sqrt((r2).xxxx);r1.z=nativeValue66.z;
vec4 nativeValue67=textureLod(C_t21_s6,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue67.z;
vec4 nativeValue68=textureLod(C_t20_s6,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r1).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=texture(C_t11_s5,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=texture(C_t13_s5,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=texture(C_t10_s4,((r1).xyxx).xy).xywz;r1.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=fma((r1).wwww,(r2).xyzw,(r3).xyzw);r2.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r2).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue80.z;
vec4 nativeValue81=sourceSat(((r1).xyxx)+(-((v0).wwww)));r1.xy=nativeValue81.xy;
vec4 nativeValue82=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue82.xy;
vec4 nativeValue83=fma((C_cb2[5]).xxxx,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue83.z;
vec4 nativeValue84=(-((r1).yyyy))+((r1).xxxx);r1.x=nativeValue84.x;
vec4 nativeValue85=fma((r1).zzzz,(r1).xxxx,(r1).yyyy);r1.x=nativeValue85.x;
vec4 nativeValue86=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue86.xy;
vec4 nativeValue87=((r0).xxxx)*((r1).yyyy);r2.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r0).xxxx)*((r1).xxxx);r1.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((r0).yzwy)*((r1).wwww);o0.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r0).yzwy)*((r2).xyzx);o1.xyz=nativeValue90.xyz;
vec4 nativeValue91=(r1).wwww;o0.w=nativeValue91.w;
vec4 nativeValue92=(r1).xyzw;o2.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=(r2).wwww;o1.w=nativeValue93.w;
vec4 nativeValue94=(r2).xyzw;o3.xyzw=nativeValue94.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
