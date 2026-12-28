#version 430
uniform vec4 C_cb0[120];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
uniform sampler2D C_t3_s3;
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s4;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;
uniform sampler2D C_t10_load;uniform int C_t10_mipCount;uniform vec4 C_t10_outOfBounds;
vec4 sourceLoad_t10(uvec4 address){if(address.w>=uint(C_t10_mipCount))return C_t10_outOfBounds;ivec2 extent=textureSize(C_t10_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t10_outOfBounds;return texelFetch(C_t10_load,ivec2(address.xy),int(address.w));}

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[119]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=fma((v0).xxyx,(C_cb0[10]).xxyx,(C_cb0[10]).zzwz);r0.yz=nativeValue1.yz;
vec4 nativeValue2=texture(C_t2_s3,((r0).yzyy).xy).yxzw;r0.y=nativeValue2.y;
vec4 nativeValue3=texture(C_t3_s3,((v0).xyxx).xy).yzxw;r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue4.y;
vec4 nativeValue5=log2((r0).yyyy);r0.z=nativeValue5.z;
vec4 nativeValue6=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(((r0).xxxx)*((v3).yyyy));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue9.z;
vec4 nativeValue10=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue10.w;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue11.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue12=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue12.x;
vec4 nativeValue13=inversesqrt((r0).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=((r0).xxxx)*((v1).xxyz);r0.xzw=nativeValue14.xzw;
vec4 nativeValue15=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r2.x=nativeValue15.x;
vec4 nativeValue16=inversesqrt((r2).xxxx);r2.x=nativeValue16.x;
vec4 nativeValue17=((r2).xxxx)*((v2).xyzx);r2.xyz=nativeValue17.xyz;
vec4 nativeValue18=vec4(dot(((r2).xyzx).xyz,((r0).xzwx).xyz));r0.x=nativeValue18.x;
vec4 nativeValue19=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue19.x;
vec4 nativeValue20=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue20.x;
vec4 nativeValue21=log2((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)*((C_cb0[104]).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=exp2((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue24.z;
vec4 nativeValue25=fma((C_cb0[105]).xxxx,(r0).zzzz,(r0).xxxx);r0.x=nativeValue25.x;
vec4 nativeValue26=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue26.x;
vec4 nativeValue27=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xbff24f3cu,0xbff24f3cu,0xbff24f3cu,0xbff24f3cu)),uintBitsToFloat(uvec4(0x3f8ad7e9u,0x3f8ad7e9u,0x3f8ad7e9u,0x3f8ad7e9u))));r0.x=nativeValue27.x;
vec4 nativeValue28=fma((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbf800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbe818937u,0xbe818937u,0xbe818937u,0xbe818937u)),uintBitsToFloat(uvec4(0x3ee147aeu,0x3ee147aeu,0x3ee147aeu,0x3ee147aeu)));r0.x=nativeValue29.x;
vec4 nativeValue30=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbd591688u,0xbd591688u,0xbd591688u,0xbd591688u)),(v0).wwww);r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3ddd2f1bu,0x3ddd2f1bu,0x3ddd2f1bu,0x3ddd2f1bu)));r0.y=nativeValue31.y;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue32.zw;
vec4 nativeValue33=((v4).xyxx)*((C_cb12[12]).zwzz);r4.xy=nativeValue33.xy;
vec4 nativeValue34=((r4).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue34.zw;
vec4 nativeValue35=intBitsToFloat(sourceFtoi((r0).zwzz));r3.xy=nativeValue35.xy;
vec4 nativeValue36=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzxw;r0.z=nativeValue36.z;
vec4 nativeValue37=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue37.z;
vec4 nativeValue38=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue38.z;
vec4 nativeValue39=(-((r0).yyyy))+((r0).zzzz);r0.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(((r0).yyyy)/((r0).xxxx));r0.x=nativeValue40.x;
vec4 nativeValue41=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)+((v3).xxxx);r3.y=nativeValue42.y;
vec4 nativeValue43=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue44.yz;
vec4 nativeValue45=texture(C_t0_s3,((r0).yzyy).xy).xyzw;r3.x=nativeValue45.x;
vec4 nativeValue46=texture(C_t1_s4,((r3).xyxx).xy).wxyz;r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r0).yyzw)*((C_cb0[13]).xxyz);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r0).yzwy)*((v3).zzzz);r1.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r1).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).xxxx)*((r1).wwww);r0.x=nativeValue54.x;
vec4 nativeValue55=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue57.x;
vec4 nativeValue58=sqrt((r1).xxxx);r1.x=nativeValue58.x;
vec4 nativeValue59=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(fma((r1).xxxx,(C_cb0[108]).xxxx,(C_cb0[108]).yyyy));r1.x=nativeValue60.x;
vec4 nativeValue61=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue61.y;
vec4 nativeValue62=sqrt((r1).yyyy);r4.z=nativeValue62.z;
vec4 nativeValue63=textureLod(C_t21_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue63.y;
vec4 nativeValue64=textureLod(C_t20_s2,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=texture(C_t11_s1,((r4).xyxx).xy).xyzw;r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=texture(C_t13_s1,((r4).xyxx).xy).xyzw;r3.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue75.xyz;
vec4 nativeValue76=(r0).xxxx;o0.w=nativeValue76.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
