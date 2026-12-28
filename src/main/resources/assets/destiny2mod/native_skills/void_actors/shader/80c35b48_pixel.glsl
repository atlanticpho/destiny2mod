#version 430
uniform vec4 C_cb0[107];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue9.xy;
vec4 nativeValue10=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=fract((r0).zzzz);r0.x=nativeValue13.x;
vec4 nativeValue14=((r0).xxxy)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue14.zw;
vec4 nativeValue15=((v5).zzzz)*(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)));r1.x=nativeValue15.x;
vec4 nativeAngle16=(r1).xxxx;
vec4 nativeValue16=sin(nativeAngle16);r2.x=nativeValue16.x;
vec4 nativeValue17=cos(nativeAngle16);r3.x=nativeValue17.x;
vec4 nativeAngle18=-((r1).xxxx);
vec4 nativeValue18=sin(nativeAngle18);r1.x=nativeValue18.x;

vec4 nativeValue20=(r2).xxxx;r1.z=nativeValue20.z;
vec4 nativeValue21=(r3).xxxx;r1.y=nativeValue21.y;
vec4 nativeValue22=vec4(dot(((r1).yzyy).xy,((r0).zwzz).xy));r1.z=nativeValue22.z;
vec4 nativeValue23=vec4(dot(((r1).xyxx).xy,((r0).zwzz).xy));r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.y=nativeValue24.y;
vec4 nativeValue25=((r1).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.x=nativeValue25.x;
vec4 nativeValue26=texture(C_t2_s2,((r1).xyxx).xy).zwxy;r0.zw=nativeValue26.zw;
vec4 nativeValue27=fma((r0).zwzz,(v5).wwww,(r0).xyxx);r0.xy=nativeValue27.xy;
vec4 nativeValue28=fma((v5).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue28.xy;
vec4 nativeValue29=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue29.xy;
vec4 nativeValue30=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue30.xyz;
vec4 nativeValue31=sourceMax((v6).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue31.w;
vec4 nativeValue32=log2((r0).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue33.w;
vec4 nativeValue34=exp2((r0).wwww);r0.w=nativeValue34.w;
vec4 nativeValue35=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue35.xyz;
vec4 nativeValue36=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue36.w;
vec4 nativeValue37=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue38.xyz;
vec4 nativeValue39=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=texture(C_t1_s2,((v0).xyxx).xy).yzwx;r0.w=nativeValue40.w;
vec4 nativeValue41=log2((r0).wwww);r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue42.w;
vec4 nativeValue43=exp2((r0).wwww);r0.w=nativeValue43.w;
vec4 nativeValue44=sourceSat(((r0).wwww)*((v6).zzzz));r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r0).xyzx)*((v4).xyzx);r0.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).xyzx)+((r0).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceSat(((r0).wwww)*((v0).zzzz));r2.w=nativeValue48.w;
vec4 nativeValue49=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue51.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue52=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue52.x;
vec4 nativeValue53=inversesqrt((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue55.w;
vec4 nativeValue56=inversesqrt((r0).wwww);r0.w=nativeValue56.w;
vec4 nativeValue57=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue57.xyz;
vec4 nativeValue58=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue58.x;
vec4 nativeValue59=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue59.x;
vec4 nativeValue60=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue60.x;
vec4 nativeValue61=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue61.x;
vec4 nativeValue62=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf9c0cc8u,0xbf9c0cc8u,0xbf9c0cc8u,0xbf9c0cc8u)),uintBitsToFloat(uvec4(0x3f9c0cc8u,0x3f9c0cc8u,0x3f9c0cc8u,0x3f9c0cc8u)));r0.x=nativeValue62.x;
vec4 nativeValue63=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue63.x;
vec4 nativeValue64=(-((r0).xxxx))+((C_cb0[106]).xyzw);r0.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r0).xyzw)*((r2).xyzw);r0.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue69.x;
vec4 nativeValue70=sqrt((r1).xxxx);r1.x=nativeValue70.x;
vec4 nativeValue71=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue71.x;
vec4 nativeValue72=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue72.x;
vec4 nativeValue73=sqrt((r1).xxxx);r1.z=nativeValue73.z;
vec4 nativeValue74=((v7).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue74.xy;
vec4 nativeValue75=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue75.z;
vec4 nativeValue76=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue76.w;
vec4 nativeValue77=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue77.xy;
vec4 nativeValue78=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue78.xy;
vec4 nativeValue79=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue79.x;
vec4 nativeValue80=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue80.x;
vec4 nativeValue81=((r0).wwww)*((r1).xxxx);r0.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue82.zw;
vec4 nativeValue83=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue83.x;
vec4 nativeValue84=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue84.x;
vec4 nativeValue85=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue85.x;
vec4 nativeValue86=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue86.x;
vec4 nativeValue87=((v6).yyyy)+((v6).yyyy);r1.y=nativeValue87.y;
vec4 nativeValue88=sourceSat(((r1).xxxx)/((r1).yyyy));r1.x=nativeValue88.x;
vec4 nativeValue89=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue89.x;
vec4 nativeValue90=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue90.x;
vec4 nativeValue91=((r0).wwww)*((r1).xxxx);r0.w=nativeValue91.w;
vec4 nativeValue92=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue93.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyz=(Native_TEXCOORD6).xyz;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
