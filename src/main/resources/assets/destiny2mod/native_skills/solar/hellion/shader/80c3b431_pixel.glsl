#version 430
uniform vec4 C_cb0[127];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(v3).yyyy,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue6.z;
vec4 nativeValue7=inversesqrt((r0).zzzz);r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).zzzz)*((v1).xyzx);r1.xyz=nativeValue8.xyz;
vec4 nativeValue9=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue9.z;
vec4 nativeValue10=inversesqrt((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((v2).xyzx);r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue13.w;
vec4 nativeValue14=sourceMin(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue14.z;
vec4 nativeValue15=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue15.z;
vec4 nativeValue16=log2((r0).zzzz);r0.z=nativeValue16.z;
vec4 nativeValue17=((r0).zzzz)*((C_cb0[125]).xxxx);r0.z=nativeValue17.z;
vec4 nativeValue18=exp2((r0).zzzz);r0.z=nativeValue18.z;
vec4 nativeValue19=((r0).wwww)*(uintBitsToFloat(uvec4(0x40f9fffeu,0x40f9fffeu,0x40f9fffeu,0x40f9fffeu)));r1.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40e63741u,0x40e63741u,0x40e63741u,0x40e63741u)),uintBitsToFloat(uvec4(0xbf170585u,0xbf170585u,0xbf170585u,0xbf170585u))));r0.w=nativeValue20.w;
vec4 nativeValue21=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue22.zw;
vec4 nativeValue23=((v4).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue23.xy;
vec4 nativeValue24=((r3).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue24.yz;
vec4 nativeValue25=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue25.xy;
vec4 nativeValue26=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue26.y;
vec4 nativeValue27=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue27.y;
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue28.y;
vec4 nativeValue29=((r1).yyyy)+(-((v0).wwww));r1.y=nativeValue29.y;
vec4 nativeValue30=sourceSat(((r1).yyyy)*(uintBitsToFloat(uvec4(0x4064924bu,0x4064924bu,0x4064924bu,0x4064924bu))));r1.y=nativeValue30.y;
vec4 nativeValue31=((r1).xxxx)*((r1).yyyy);r1.x=nativeValue31.x;
vec4 nativeValue32=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.y=nativeValue32.y;
vec4 nativeValue33=fma(abs((r1).yyyy),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue33.y;
vec4 nativeValue34=sourceMax((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.y=nativeValue34.y;
vec4 nativeValue35=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue35.x;
vec4 nativeValue36=((r0).wwww)*((r1).yyyy);r0.w=nativeValue36.w;
vec4 nativeValue37=sourceSat(((r0).wwww)*((v3).zzzz));r0.w=nativeValue37.w;
vec4 nativeValue38=((r1).xxxx)*((v3).xxxx);r0.y=nativeValue38.y;
vec4 nativeValue39=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((C_cb0[97]).xyzx,(r1).xyzx,uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r0).wwww)*((r1).xyzx);r2.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r1).xyzx)*((v3).wwww);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=sourceSat(((r0).wwww)*((v0).zzzz));r1.w=nativeValue45.w;
vec4 nativeValue46=uintBitsToFloat(uvec4(lessThan((r2).xyxz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu))))*0xffffffffu);r0.xyw=nativeValue46.xyw;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue48.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue49=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue49.x;
vec4 nativeValue50=sqrt((r0).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue51.x;
vec4 nativeValue52=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue52.x;
vec4 nativeValue53=sqrt((r0).xxxx);r3.z=nativeValue53.z;
vec4 nativeValue54=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.x=nativeValue54.x;
vec4 nativeValue55=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r0.y=nativeValue55.y;
vec4 nativeValue56=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r0).xxxx,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue57.x;
vec4 nativeValue58=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue58.y;
vec4 nativeValue59=fma((C_cb0[126]).xxxx,(r0).yyyy,(r0).zzzz);r0.y=nativeValue59.y;
vec4 nativeValue60=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue60.y;
vec4 nativeValue61=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf9ffd72u,0xbf9ffd72u,0xbf9ffd72u,0xbf9ffd72u)),uintBitsToFloat(uvec4(0x3f9ffd72u,0x3f9ffd72u,0x3f9ffd72u,0x3f9ffd72u))));r0.y=nativeValue61.y;
vec4 nativeValue62=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue62.y;
vec4 nativeValue63=((r0).yyyy)*((r1).xyzw);r1.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r0).xxxx)*((r1).wwww);r0.x=nativeValue64.x;
vec4 nativeValue65=((r1).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue65.yzw;
vec4 nativeValue66=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue69.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
