#version 430
uniform vec4 C_cb0[126];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler3D C_t0_s2;
uniform sampler2D C_t10_s1;
uniform sampler3D C_t21_s5;
uniform sampler2D C_t20_s5;
uniform sampler2D C_t11_s4;
uniform sampler2D C_t13_s4;
uniform sampler2D C_t10_s3;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=(v0).xyxx;r0.xy=nativeValue0.xy;
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.z=nativeValue1.z;
vec4 nativeValue2=fma((r0).xyzx,uintBitsToFloat(uvec4(0x40accccdu,0x3f666666u,0x3f666666u,0x00000000u)),(C_cb0[15]).xyzx);r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=fma((r0).xyzx,uintBitsToFloat(uvec4(0x3f900000u,0x3f900000u,0x3f580000u,0x00000000u)),(C_cb0[13]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=texture(C_t0_s2,((r0).xyzx).xyz).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=texture(C_t0_s2,((r1).xyzx).xyz).yxzw;r0.y=nativeValue5.y;
vec4 nativeValue6=(-((r0).xxxx))+((r0).yyyy);r0.x=nativeValue6.x;
vec4 nativeValue7=(-(abs((r0).xxxx)))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue7.x;
vec4 nativeValue8=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbfc00000u,0xbfc00000u,0xbfc00000u,0xbfc00000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r0.y=nativeValue9.y;
vec4 nativeValue10=fma(abs((r0).yyyy),uintBitsToFloat(uvec4(0xc1055556u,0xc1055556u,0xc1055556u,0xc1055556u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).yyyy)*((C_cb0[101]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue14.x;
vec4 nativeValue15=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue15.xy;
vec4 nativeValue16=texture(C_t10_s1,((r1).xyxx).xy).yxzw;r0.y=nativeValue16.y;
vec4 nativeValue17=sourceSat(((r0).yyyy)+(-((v0).wwww)));r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat(((r0).yyyy)*((r0).xxxx));r0.x=nativeValue18.x;
vec4 nativeValue19=log2((r0).xxxx);r0.x=nativeValue19.x;
vec4 nativeValue20=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[125]).xxxx);r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue21.x;
vec4 nativeValue22=exp2((r0).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue23.x;
vec4 nativeValue24=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue24.y;
vec4 nativeValue25=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue26.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue27=(-((C_cb0[97]).xxyz))+((C_cb0[98]).xxyz);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=fma((C_cb0[18]).zzzz,(r0).yyzw,(C_cb0[97]).xxyz);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3d420300u,0x3d420300u,0x3d420300u)));r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue35.w;
vec4 nativeValue36=sqrt((r1).wwww);r1.w=nativeValue36.w;
vec4 nativeValue37=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue37.x;
vec4 nativeValue38=sourceSat(fma((r1).wwww,(C_cb0[123]).xxxx,(C_cb0[123]).yyyy));r1.w=nativeValue38.w;
vec4 nativeValue39=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue39.x;
vec4 nativeValue40=sqrt((r2).xxxx);r1.z=nativeValue40.z;
vec4 nativeValue41=textureLod(C_t21_s5,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue41.z;
vec4 nativeValue42=textureLod(C_t20_s5,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r1).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r0).yyzw)*((r2).wwww);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x41880000u,0x41880000u,0x41880000u)),(r2).xxyz);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=texture(C_t11_s4,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=texture(C_t13_s4,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=texture(C_t10_s3,((r1).xyxx).xy).xywz;r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma((r1).wwww,(r2).xyzw,(r3).xyzw);r2.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r2).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue55.z;
vec4 nativeValue56=((r1).xyxx)+(-((v0).wwww));r1.xy=nativeValue56.xy;
vec4 nativeValue57=sourceSat(((r1).xyxx)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x00000000u,0x00000000u))));r1.xy=nativeValue57.xy;
vec4 nativeValue58=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue58.xy;
vec4 nativeValue59=fma((C_cb2[5]).xxxx,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue59.z;
vec4 nativeValue60=(-((r1).yyyy))+((r1).xxxx);r1.x=nativeValue60.x;
vec4 nativeValue61=fma((r1).zzzz,(r1).xxxx,(r1).yyyy);r1.x=nativeValue61.x;
vec4 nativeValue62=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue62.xy;
vec4 nativeValue63=((r0).xxxx)*((r1).yyyy);r2.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r0).xxxx)*((r1).xxxx);r1.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r0).yzwy)*((r1).wwww);o0.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r0).yzwy)*((r2).xyzx);o1.xyz=nativeValue66.xyz;
vec4 nativeValue67=(r1).wwww;o0.w=nativeValue67.w;
vec4 nativeValue68=(r1).xyzw;o2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=(r2).wwww;o1.w=nativeValue69.w;
vec4 nativeValue70=(r2).xyzw;o3.xyzw=nativeValue70.xyzw;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
