#version 430
uniform vec4 C_cb0[100];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[13]).xyxx,(C_cb0[13]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).yxyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=fma((r0).xyzx,(C_cb0[99]).xxxx,(v0).yxyy);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=fma((r0).xxxx,(C_cb0[9]).yyyy,(C_cb0[9]).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=fract((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=((r0).xxxw)+(uintBitsToFloat(uvec4(0xbf000000u,0x00000000u,0x00000000u,0xbf000000u)));r0.xw=nativeValue6.xw;
vec4 nativeValue7=(-(abs((r0).wwww)))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue7.w;
vec4 nativeValue8=log2((r0).wwww);r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)*((v3).zzzz);r0.w=nativeValue9.w;
vec4 nativeValue10=exp2((r0).wwww);r0.w=nativeValue10.w;
vec4 nativeValue11=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue11.w;
vec4 nativeValue12=fma((r0).yyzy,(C_cb0[11]).xxyx,(C_cb0[11]).zzwz);r0.yz=nativeValue12.yz;
vec4 nativeValue13=fma(abs((r0).xxxx),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue13.x;
vec4 nativeValue14=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue14.x;
vec4 nativeValue15=texture(C_t1_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r0).yyyy,(v3).xxxx,(v3).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).wwww)*((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat(((r0).yyyy)*((r0).xxxx));r0.x=nativeValue18.x;
vec4 nativeValue19=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue19.y;
vec4 nativeValue20=inversesqrt((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue22.x;
vec4 nativeValue23=inversesqrt((r1).xxxx);r1.x=nativeValue23.x;
vec4 nativeValue24=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue25.y;
vec4 nativeValue26=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue26.y;
vec4 nativeValue27=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x40320004u,0xbfcf2096u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbea00000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue27.yz;
vec4 nativeValue28=sourceSat((r0).yyyy);r0.y=nativeValue28.y;
vec4 nativeValue29=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue29.z;
vec4 nativeValue30=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=sourceSat(((r0).xxxx)*((v4).zzzz));r0.y=nativeValue32.y;
vec4 nativeValue33=(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)))+((C_cb0[97]).xyzx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r0).yyyy)*((r1).xyzx);r2.xyz=nativeValue36.xyz;
vec4 nativeValue37=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue37.y;
vec4 nativeValue38=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r1).xyzx)*(uintBitsToFloat(uvec4(0x40e00000u,0x40e00000u,0x40e00000u,0x00000000u)));r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r0.z=nativeValue43.z;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue44.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue45=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue45.z;
vec4 nativeValue46=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),(v0).wwww);r0.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue47.zw;
vec4 nativeValue48=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue48.xy;
vec4 nativeValue49=((r3).xyxx)*((C_cb12[12]).xyxx);r4.xy=nativeValue49.xy;
vec4 nativeValue50=intBitsToFloat(sourceFtoi((r4).xyxx));r2.xy=nativeValue50.xy;
vec4 nativeValue51=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzwx;r0.w=nativeValue51.w;
vec4 nativeValue52=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue52.w;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue53.w;
vec4 nativeValue54=(-((r0).xxxx))+((r0).wwww);r0.x=nativeValue54.x;
vec4 nativeValue55=sourceSat(((r0).xxxx)/((r0).zzzz));r0.x=nativeValue55.x;
vec4 nativeValue56=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue56.x;
vec4 nativeValue57=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue57.x;
vec4 nativeValue58=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue58.z;
vec4 nativeValue59=sqrt((r0).zzzz);r0.z=nativeValue59.z;
vec4 nativeValue60=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue60.z;
vec4 nativeValue61=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue61.z;
vec4 nativeValue62=sqrt((r0).zzzz);r3.z=nativeValue62.z;
vec4 nativeValue63=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue63.z;
vec4 nativeValue64=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue64.w;
vec4 nativeValue65=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue65.w;
vec4 nativeValue66=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue66.z;
vec4 nativeValue67=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue67.y;
vec4 nativeValue68=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue68.x;
vec4 nativeValue69=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
