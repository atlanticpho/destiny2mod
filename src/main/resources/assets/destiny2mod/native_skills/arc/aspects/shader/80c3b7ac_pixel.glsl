#version 430
uniform vec4 C_cb0[112];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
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
vec4 r0,r1,r2;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)))*((C_cb0[12]).yyyy);r0.x=nativeValue0.x;
vec4 nativeAngle1=-((r0).xxxx);
vec4 nativeValue1=sin(nativeAngle1);r1.z=nativeValue1.z;

vec4 nativeAngle3=(r0).xxxx;
vec4 nativeValue3=sin(nativeAngle3);r0.x=nativeValue3.x;
vec4 nativeValue4=cos(nativeAngle3);r1.x=nativeValue4.x;
vec4 nativeValue5=(r0).xxxx;r1.y=nativeValue5.y;
vec4 nativeValue6=((r1).xyzx)+((r1).xyzx);r0.xyz=nativeValue6.xyz;
vec4 nativeValue7=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)*((r0).wwww);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)*(uintBitsToFloat(uvec4(0xc1a00000u,0xc1a00000u,0xc1a00000u,0xc1a00000u)));r0.w=nativeValue10.w;
vec4 nativeValue11=fma((r1).xyxx,(r0).wwww,(v0).xyxx);r1.xy=nativeValue11.xy;
vec4 nativeValue12=(C_cb0[12]).xxxx;r2.x=nativeValue12.x;
vec4 nativeValue13=(C_cb0[11]).wwww;r2.y=nativeValue13.y;
vec4 nativeValue14=((r1).xxxy)+(-((r2).xxxy));r1.zw=nativeValue14.zw;
vec4 nativeValue15=vec4(dot(((r0).xyxx).xy,((r1).zwzz).xy));r0.y=nativeValue15.y;
vec4 nativeValue16=vec4(dot(((r0).zxzz).xy,((r1).zwzz).xy));r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)+((C_cb0[11]).wwww);r2.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)+((C_cb0[12]).xxxx);r2.x=nativeValue18.x;
vec4 nativeValue19=texture(C_t2_s2,((r2).xyxx).xy).xyzw;r0.xy=nativeValue19.xy;
vec4 nativeValue20=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x00000000u,0x00000000u)),(r1).xyxx);r0.xy=nativeValue20.xy;
vec4 nativeValue21=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf200000u,0xbf200000u,0x00000000u,0x00000000u)));r0.xy=nativeValue21.xy;
vec4 nativeValue22=(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)))*((C_cb0[11]).zzzz);r0.z=nativeValue22.z;
vec4 nativeAngle23=-((r0).zzzz);
vec4 nativeValue23=sin(nativeAngle23);r1.z=nativeValue23.z;

vec4 nativeAngle25=(r0).zzzz;
vec4 nativeValue25=sin(nativeAngle25);r2.x=nativeValue25.x;
vec4 nativeValue26=cos(nativeAngle25);r1.x=nativeValue26.x;
vec4 nativeValue27=(r2).xxxx;r1.y=nativeValue27.y;
vec4 nativeValue28=((r1).xyzx)*((v3).xxxx);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((r1).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue29.z;
vec4 nativeValue30=vec4(dot(((r1).zxzz).xy,((r0).xyxx).xy));r0.x=nativeValue30.x;
vec4 nativeValue31=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue31.y;
vec4 nativeValue32=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue32.x;
vec4 nativeValue33=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue33.xyz;
vec4 nativeValue34=sourceMax((v3).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue34.w;
vec4 nativeValue35=log2((r0).wwww);r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue36.w;
vec4 nativeValue37=exp2((r0).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue38.xyz;
vec4 nativeValue39=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue39.w;
vec4 nativeValue40=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue41.xyz;
vec4 nativeValue42=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r0).xyzx)*((C_cb0[10]).xyzx);r0.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r0).xyzx)*((v1).wwww);r0.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r1.x=nativeValue45.x;
vec4 nativeValue46=inversesqrt((r1).xxxx);r1.x=nativeValue46.x;
vec4 nativeValue47=((r1).xxxx)*((v1).xyzx);r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.w=nativeValue48.w;
vec4 nativeValue49=inversesqrt((r1).wwww);r1.w=nativeValue49.w;
vec4 nativeValue50=((r1).wwww)*((v2).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r1.x=nativeValue51.x;
vec4 nativeValue52=sourceMin(abs((r1).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue52.x;
vec4 nativeValue53=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue53.x;
vec4 nativeValue54=log2((r1).xxxx);r1.x=nativeValue54.x;
vec4 nativeValue55=((r1).xxxx)*((C_cb0[110]).xxxx);r1.x=nativeValue55.x;
vec4 nativeValue56=exp2((r1).xxxx);r1.x=nativeValue56.x;
vec4 nativeValue57=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue57.y;
vec4 nativeValue58=fma((C_cb0[111]).xxxx,(r1).yyyy,(r1).xxxx);r1.x=nativeValue58.x;
vec4 nativeValue59=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue59.x;
vec4 nativeValue60=sourceSat(fma((r1).xxxx,uintBitsToFloat(uvec4(0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u)),uintBitsToFloat(uvec4(0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u))));r1.x=nativeValue60.x;
vec4 nativeValue61=(-((r1).xxxx))+((C_cb0[107]).xyzw);r1.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=texture(C_t1_s2,((v0).xyxx).xy).xyzw;r2.x=nativeValue62.x;
vec4 nativeValue63=log2((r2).xxxx);r2.x=nativeValue63.x;
vec4 nativeValue64=((r2).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.x=nativeValue64.x;
vec4 nativeValue65=exp2((r2).xxxx);r2.x=nativeValue65.x;
vec4 nativeValue66=sourceSat(fma((r2).xxxx,(v3).wwww,(v3).zzzz));r2.x=nativeValue66.x;
vec4 nativeValue67=sourceSat(((r2).xxxx)*((v0).zzzz));r0.w=nativeValue67.w;
vec4 nativeValue68=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue71.x;
vec4 nativeValue72=((r0).wwww)*((r1).xxxx);r0.w=nativeValue72.w;
vec4 nativeValue73=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue73.x;
vec4 nativeValue74=sqrt((r1).xxxx);r1.x=nativeValue74.x;
vec4 nativeValue75=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue75.x;
vec4 nativeValue76=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue76.x;
vec4 nativeValue77=sqrt((r1).xxxx);r1.z=nativeValue77.z;
vec4 nativeValue78=((v4).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue78.xy;
vec4 nativeValue79=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue79.z;
vec4 nativeValue80=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue80.w;
vec4 nativeValue81=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue81.xy;
vec4 nativeValue82=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue82.xy;
vec4 nativeValue83=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue83.x;
vec4 nativeValue84=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue84.x;
vec4 nativeValue85=((r0).wwww)*((r1).xxxx);r0.w=nativeValue85.w;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue86.zw;
vec4 nativeValue87=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue87.x;
vec4 nativeValue88=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue88.x;
vec4 nativeValue89=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue89.x;
vec4 nativeValue90=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue90.x;
vec4 nativeValue91=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x40aaaaabu,0x40aaaaabu,0x40aaaaabu,0x40aaaaabu))));r1.x=nativeValue91.x;
vec4 nativeValue92=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue92.x;
vec4 nativeValue93=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue93.x;
vec4 nativeValue94=((r0).wwww)*((r1).xxxx);r0.w=nativeValue94.w;
vec4 nativeValue95=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue95.xyz;
vec4 nativeValue96=sourceSat((C_cb0[97]).xxxx);r0.x=nativeValue96.x;
vec4 nativeValue97=((r0).xxxx)*((r0).wwww);o0.w=nativeValue97.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD4).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
