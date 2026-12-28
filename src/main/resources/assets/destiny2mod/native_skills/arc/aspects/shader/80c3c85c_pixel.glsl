#version 430
uniform vec4 C_cb0[112];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler3D C_t1_s2;
uniform sampler2D C_t0_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;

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
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,(r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue9.y;
vec4 nativeValue10=log2((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((C_cb0[108]).xxxx);r0.y=nativeValue11.y;
vec4 nativeValue12=exp2((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfa00000u,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3fa00000u,0x40000000u))));r0.zw=nativeValue13.zw;
vec4 nativeValue14=((r0).xxxx)*(uintBitsToFloat(uvec4(0x40a00000u,0x3f4ccccdu,0x00000000u,0x00000000u)));r1.xy=nativeValue14.xy;
vec4 nativeValue15=sourceMin((r1).xyxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue15.xy;
vec4 nativeValue16=log2((r0).zzwz);r0.xz=nativeValue16.xz;
vec4 nativeValue17=((r0).zzzz)*((C_cb0[110]).xxxx);r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).xxxx)*((C_cb0[104]).xxxx);r0.x=nativeValue18.x;
vec4 nativeValue19=exp2((r0).xxxx);r0.x=nativeValue19.x;
vec4 nativeValue20=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue20.x;
vec4 nativeValue21=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc02ccccdu,0xc097ced9u,0xc1200000u,0x00000000u)),(C_cb0[105]).xyzx);r2.xyz=nativeValue21.xyz;
vec4 nativeValue22=exp2((r0).zzzz);r0.x=nativeValue22.x;
vec4 nativeValue23=((v4).xyzx)+((C_cb0[15]).xyzx);r3.xyz=nativeValue23.xyz;
vec4 nativeValue24=texture(C_t1_s2,((r3).xyzx).xyz).yzxw;r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue25.z;
vec4 nativeValue26=fma((r0).zzzz,(C_cb0[111]).xxxx,(r0).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue27.x;
vec4 nativeValue28=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue28.x;
vec4 nativeValue29=((r0).xxxx)*((r2).xyzx);r0.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((v0).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r1.zw=nativeValue30.zw;
vec4 nativeValue31=texture(C_t0_s1,((r1).zwzz).xy).yzwx;r0.w=nativeValue31.w;
vec4 nativeValue32=fma((v0).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r1.zw=nativeValue32.zw;
vec4 nativeValue33=texture(C_t0_s1,((r1).zwzz).xy).yzxw;r1.z=nativeValue33.z;
vec4 nativeValue34=((r0).wwww)*((r1).zzzz);r0.w=nativeValue34.w;
vec4 nativeValue35=((r1).yyyy)*((r1).yyyy);r1.y=nativeValue35.y;
vec4 nativeValue36=((r0).wwww)*((r1).yyyy);r0.w=nativeValue36.w;
vec4 nativeValue37=((r0).wwww)*((C_cb0[100]).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu))));r0.w=nativeValue38.w;
vec4 nativeValue39=fma((r0).wwww,uintBitsToFloat(uvec4(0x3eec955bu,0x3f3737a8u,0x3f800000u,0x00000000u)),(r0).xyzx);r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=sourceMax((v3).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue40.w;
vec4 nativeValue41=log2((r0).wwww);r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue42.w;
vec4 nativeValue43=exp2((r0).wwww);r0.w=nativeValue43.w;
vec4 nativeValue44=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue44.xyz;
vec4 nativeValue45=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue45.w;
vec4 nativeValue46=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r1).xxxx)*((r0).xxyz);r1.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r0).xyzx)*((v3).wwww);r0.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue53.xyz;
vec4 nativeValue54=sourceSat(((r1).xxxx)*((v0).zzzz));r0.w=nativeValue54.w;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan((r1).yzwy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue56.x;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue57.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue58=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue58.x;
vec4 nativeValue59=sqrt((r1).xxxx);r1.x=nativeValue59.x;
vec4 nativeValue60=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue60.x;
vec4 nativeValue61=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue61.x;
vec4 nativeValue62=sqrt((r1).xxxx);r1.z=nativeValue62.z;
vec4 nativeValue63=((v5).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue63.xy;
vec4 nativeValue64=textureLod(C_t21_s3,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue64.z;
vec4 nativeValue65=textureLod(C_t20_s3,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r1.x=nativeValue65.x;
vec4 nativeValue66=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue66.x;
vec4 nativeValue67=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue67.x;
vec4 nativeValue68=((r0).wwww)*((r1).xxxx);r0.w=nativeValue68.w;
vec4 nativeValue69=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD23;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD23).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
