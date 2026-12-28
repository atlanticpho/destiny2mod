#version 430
uniform vec4 C_cb0[127];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[7];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t10_s2;
uniform sampler2D C_t10_s1;
uniform sampler3D C_t21_s6;
uniform sampler2D C_t11_s5;
uniform sampler2D C_t13_s5;
uniform sampler2D C_t20_s6;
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
vec4 nativeValue0=((v0).yyyy)+((v0).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=(v0).yyyy;r0.y=nativeValue2.y;
vec4 nativeValue3=fma((r0).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r0.zw=nativeValue3.zw;
vec4 nativeValue4=texture(C_t0_s3,((r0).zwzz).xy).zwxy;r0.zw=nativeValue4.zw;
vec4 nativeValue5=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=fma((r0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r1.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue7.x;
vec4 nativeValue8=fma((r0).xxxx,(v3).xxxx,(v3).yyyy);r0.x=nativeValue8.x;
vec4 nativeValue9=fma((r0).zzwz,(C_cb0[107]).xxxx,(r1).xxyx);r0.yz=nativeValue9.yz;
vec4 nativeValue10=texture(C_t0_s3,((r0).yzyy).xy).yxzw;r0.y=nativeValue10.y;
vec4 nativeValue11=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40833333u,0x40833333u,0x40833333u,0x40833333u)),uintBitsToFloat(uvec4(0xbfc66666u,0xbfc66666u,0xbfc66666u,0xbfc66666u)));r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue12.x;
vec4 nativeValue13=sourceSat(((r0).xxxx)*((C_cb0[111]).xxxx));r0.x=nativeValue13.x;
vec4 nativeValue14=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf8ccccdu,0xbf8ccccdu,0xbf8ccccdu,0xbf8ccccdu)),uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)));r0.x=nativeValue14.x;
vec4 nativeValue15=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue15.y;
vec4 nativeValue16=inversesqrt((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue18.x;
vec4 nativeValue19=inversesqrt((r1).xxxx);r1.x=nativeValue19.x;
vec4 nativeValue20=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x3ce63c75u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e000000u,0x3f749ff9u,0x00000000u)));r0.yz=nativeValue23.yz;
vec4 nativeValue24=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).yyzy)*((r0).yyzy);r0.yz=nativeValue25.yz;
vec4 nativeValue26=((v4).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue26.xy;
vec4 nativeValue27=texture(C_t10_s2,((r1).xyxx).xy).yzwx;r0.w=nativeValue27.w;
vec4 nativeValue28=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue28.w;
vec4 nativeValue29=sourceSat(fma((r1).wwww,(C_cb0[102]).xxxx,(C_cb0[101]).xxxx));r1.w=nativeValue29.w;
vec4 nativeValue30=sourceSat(fma((r0).wwww,(C_cb0[103]).xxxx,(r1).wwww));r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r0).zzzz,(r0).zzzz,-((r0).wwww));r0.z=nativeValue31.z;
vec4 nativeValue32=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue32.z;
vec4 nativeValue33=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue33.x;
vec4 nativeValue34=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue34.x;
vec4 nativeValue35=texture(C_t10_s1,((r1).xyxx).xy).yzxw;r0.z=nativeValue35.z;
vec4 nativeValue36=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue36.z;
vec4 nativeValue37=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x3b1fd7a1u,0x3b1fd7a1u,0x3b1fd7a1u,0x3b1fd7a1u)),uintBitsToFloat(uvec4(0x3f79c194u,0x3f79c194u,0x3f79c194u,0x3f79c194u))));r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(((r0).xxxx)*((C_cb0[113]).xxxx));r0.x=nativeValue40.x;
vec4 nativeValue41=log2((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((v3).zzzz);r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue43.x;
vec4 nativeValue44=exp2((r0).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue46.y;
vec4 nativeValue47=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue48.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue49=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue49.y;
vec4 nativeValue50=sqrt((r0).yyyy);r0.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(fma((r0).yyyy,(C_cb0[126]).xxxx,(C_cb0[126]).yyyy));r0.z=nativeValue51.z;
vec4 nativeValue52=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue52.y;
vec4 nativeValue53=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue53.y;
vec4 nativeValue54=sqrt((r0).yyyy);r1.z=nativeValue54.z;
vec4 nativeValue55=textureLod(C_t21_s6,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue55.y;
vec4 nativeValue56=texture(C_t11_s5,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=texture(C_t13_s5,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r0).zzzz,(r2).xyzw,(r3).xyzw);r2.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r2).xyzx)*((C_cb13[1]).xxxx);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=textureLod(C_t20_s6,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyz=nativeValue63.xyz;
vec4 nativeValue64=texture(C_t10_s4,((r1).xyxx).xy).xywz;r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r0).yyyy,(r3).xxyz,(r2).xxyz);r0.yzw=nativeValue65.yzw;
vec4 nativeValue66=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue66.z;
vec4 nativeValue67=sourceSat(((r1).xyxx)+(-((v0).wwww)));r1.xy=nativeValue67.xy;
vec4 nativeValue68=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue68.xy;
vec4 nativeValue69=fma((C_cb2[5]).xxxx,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue69.z;
vec4 nativeValue70=(-((r1).yyyy))+((r1).xxxx);r1.x=nativeValue70.x;
vec4 nativeValue71=fma((r1).zzzz,(r1).xxxx,(r1).yyyy);r1.x=nativeValue71.x;
vec4 nativeValue72=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue72.xy;
vec4 nativeValue73=((r0).xxxx)*((r1).yyyy);r2.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r0).xxxx)*((r1).xxxx);r1.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r0).yzwy)*((r1).wwww);o0.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r0).yzwy)*((r2).xyzx);o1.xyz=nativeValue76.xyz;
vec4 nativeValue77=(r1).wwww;o0.w=nativeValue77.w;
vec4 nativeValue78=(r1).xyzw;o2.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=(r2).wwww;o1.w=nativeValue79.w;
vec4 nativeValue80=(r2).xyzw;o3.xyzw=nativeValue80.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD4).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
