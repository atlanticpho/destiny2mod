#version 430
uniform vec4 C_cb0[116];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=(v4).xxxx;r0.y=nativeValue0.y;
vec4 nativeValue1=(v3).wwww;r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xyxx)+((v0).yxyy);r0.xy=nativeValue2.xy;
vec4 nativeValue3=roundEven((r0).xxxy);r0.zw=nativeValue3.zw;
vec4 nativeValue4=(-((r0).zwzz))+((r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue6.xy;
vec4 nativeValue7=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r0.zw=nativeValue7.zw;
vec4 nativeValue8=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3cf5c28fu,0x3cf5c28fu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue9.xy;
vec4 nativeValue10=((v4).zzzz)*((C_cb0[115]).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=floor((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*((C_cb0[112]).xxxy);r0.zw=nativeValue12.zw;
vec4 nativeValue13=fma((r0).xyxx,(C_cb0[111]).xyxx,(r0).zwzz);r0.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue14.x;
vec4 nativeValue15=log2((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue16.x;
vec4 nativeValue17=exp2((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue18.x;
vec4 nativeValue19=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue19.y;
vec4 nativeValue20=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue20.x;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue21.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue22=((v3).yyyy)*(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)));r0.y=nativeValue22.y;
vec4 nativeAngle23=-((r0).yyyy);
vec4 nativeValue23=sin(nativeAngle23);r1.z=nativeValue23.z;

vec4 nativeAngle25=(r0).yyyy;
vec4 nativeValue25=sin(nativeAngle25);r2.x=nativeValue25.x;
vec4 nativeValue26=cos(nativeAngle25);r1.x=nativeValue26.x;
vec4 nativeValue27=(r2).xxxx;r1.y=nativeValue27.y;
vec4 nativeValue28=((r1).xxyz)*((v3).zzzz);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue29.xy;
vec4 nativeValue30=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r1.z=nativeValue30.z;
vec4 nativeValue31=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue31.z;
vec4 nativeValue32=((r1).zzzz)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r1.z=nativeValue32.z;
vec4 nativeValue33=fma((r1).xyxx,(r1).zzzz,(v0).xyxx);r1.xy=nativeValue33.xy;
vec4 nativeValue34=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue34.xy;
vec4 nativeValue35=vec4(dot(((r0).yzyy).xy,((r1).xyxx).xy));r0.z=nativeValue35.z;
vec4 nativeValue36=vec4(dot(((r0).wyww).xy,((r1).xyxx).xy));r0.y=nativeValue36.y;
vec4 nativeValue37=((r0).zyzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue37.xy;
vec4 nativeValue38=texture(C_t0_s3,((r1).xyxx).xy).yxzw;r0.y=nativeValue38.y;
vec4 nativeValue39=log2((r0).yyyy);r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue40.y;
vec4 nativeValue41=exp2((r0).yyyy);r1.x=nativeValue41.x;
vec4 nativeValue42=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue42.zw;
vec4 nativeValue43=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue43.xy;
vec4 nativeValue44=((r3).xxyx)*((C_cb12[12]).xxyx);r0.yz=nativeValue44.yz;
vec4 nativeValue45=intBitsToFloat(sourceFtoi((r0).yzyy));r2.xy=nativeValue45.xy;
vec4 nativeValue46=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r0.y=nativeValue46.y;
vec4 nativeValue47=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue47.y;
vec4 nativeValue48=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue49.y;
vec4 nativeValue50=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.y=nativeValue50.y;
vec4 nativeValue51=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue51.y;
vec4 nativeValue52=texture(C_t1_s4,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue54.x;
vec4 nativeValue55=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue61.x;
vec4 nativeValue62=sqrt((r1).xxxx);r1.x=nativeValue62.x;
vec4 nativeValue63=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(fma((r1).xxxx,(C_cb0[109]).xxxx,(C_cb0[109]).yyyy));r1.x=nativeValue64.x;
vec4 nativeValue65=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue65.y;
vec4 nativeValue66=sqrt((r1).yyyy);r3.z=nativeValue66.z;
vec4 nativeValue67=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue67.y;
vec4 nativeValue68=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=texture(C_t11_s1,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=texture(C_t13_s1,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue79.xyz;
vec4 nativeValue80=(r0).xxxx;o0.w=nativeValue80.w;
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
