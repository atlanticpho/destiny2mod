#version 430
uniform vec4 C_cb0[111];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s2;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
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
vec4 r0,r1,r2;
vec4 nativeValue0=((v4).wwww)*(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)));r0.x=nativeValue0.x;
vec4 nativeAngle1=(r0).xxxx;
vec4 nativeValue1=sin(nativeAngle1);r1.x=nativeValue1.x;
vec4 nativeValue2=cos(nativeAngle1);r2.x=nativeValue2.x;
vec4 nativeAngle3=-((r0).xxxx);
vec4 nativeValue3=sin(nativeAngle3);r0.x=nativeValue3.x;

vec4 nativeValue5=(r1).xxxx;r0.z=nativeValue5.z;
vec4 nativeValue6=(r2).xxxx;r0.y=nativeValue6.y;
vec4 nativeValue7=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(dot(((r0).yzyy).xy,((r1).xyxx).xy));r0.z=nativeValue8.z;
vec4 nativeValue9=vec4(dot(((r0).xyxx).xy,((r1).xyxx).xy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=texture(C_t4_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue13.xy;
vec4 nativeValue14=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue15.xy;
vec4 nativeValue16=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue16.x;
vec4 nativeValue17=((v5).xxxy)*((C_cb12[12]).zzzw);r0.zw=nativeValue17.zw;
vec4 nativeValue18=((r0).zzzw)*((C_cb12[12]).xxxy);r0.zw=nativeValue18.zw;
vec4 nativeValue19=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue20.zw;
vec4 nativeValue21=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue21.z;
vec4 nativeValue22=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue22.z;
vec4 nativeValue23=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u))));r0.z=nativeValue25.z;
vec4 nativeValue26=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue26.y;
vec4 nativeValue27=texture(C_t1_s2,((r0).xyxx).xy).xwyz;r0.xzw=nativeValue27.xzw;
vec4 nativeValue28=((r0).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue28.xzw;
vec4 nativeValue29=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue29.xzw;
vec4 nativeValue30=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue30.xzw;
vec4 nativeValue31=texture(C_t2_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue31.x;
vec4 nativeValue32=log2((r1).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue33.x;
vec4 nativeValue34=exp2((r1).xxxx);r1.x=nativeValue34.x;
vec4 nativeValue35=texture(C_t3_s1,((v0).xyxx).xy).yxzw;r1.y=nativeValue35.y;
vec4 nativeValue36=log2((r1).yyyy);r1.y=nativeValue36.y;
vec4 nativeValue37=((r1).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.y=nativeValue37.y;
vec4 nativeValue38=exp2((r1).yyyy);r1.y=nativeValue38.y;
vec4 nativeValue39=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(((r1).xxxx)*((v1).wwww));r1.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxzw)*((r1).xxxx);r1.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r0).xzwx)*(uintBitsToFloat(uvec4(0x42480000u,0x4166f41fu,0x406ab0f2u,0x00000000u)));r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=sourceSat(((r1).xxxx)*((v0).zzzz));r2.w=nativeValue43.w;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan((r1).yyzw,uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.xzw=nativeValue44.xzw;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue45.x;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue46.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue47=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue47.x;
vec4 nativeValue48=inversesqrt((r0).xxxx);r0.x=nativeValue48.x;
vec4 nativeValue49=((r0).xxxx)*((v1).xxyz);r0.xzw=nativeValue49.xzw;
vec4 nativeValue50=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue50.x;
vec4 nativeValue51=inversesqrt((r1).xxxx);r1.x=nativeValue51.x;
vec4 nativeValue52=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot(((r1).xyzx).xyz,((r0).xzwx).xyz));r0.x=nativeValue53.x;
vec4 nativeValue54=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue54.x;
vec4 nativeValue55=(-((r0).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue55.xy;
vec4 nativeValue56=log2((r0).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).xxxx)*((C_cb0[109]).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=exp2((r0).xxxx);r0.x=nativeValue58.x;
vec4 nativeValue59=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue59.z;
vec4 nativeValue60=fma((C_cb0[110]).xxxx,(r0).zzzz,(r0).xxxx);r0.x=nativeValue60.x;
vec4 nativeValue61=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue61.x;
vec4 nativeValue62=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc04b668cu,0xc04b668cu,0xc04b668cu,0xc04b668cu)),uintBitsToFloat(uvec4(0x3fc46751u,0x3fc46751u,0x3fc46751u,0x3fc46751u))));r0.x=nativeValue62.x;
vec4 nativeValue63=(-((r0).xxxx))+((C_cb0[106]).xyzw);r1.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r0).yyyy)*((r1).wwww);r0.x=nativeValue65.x;
vec4 nativeValue66=((r1).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
