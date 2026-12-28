#version 430
uniform vec4 C_cb0[108];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue11.z;
vec4 nativeValue12=fract((r0).zzzz);r1.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=fma((r1).xxxy,(v4).xxxy,(v4).zzzw);r0.zw=nativeValue14.zw;
vec4 nativeValue15=texture(C_t3_s2,((r0).zwzz).xy).yzxw;r0.z=nativeValue15.z;
vec4 nativeValue16=vec4(dot((uintBitsToFloat(uvec4(0x3e9901adu,0x3f744d33u,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.w=nativeValue16.w;
vec4 nativeValue17=vec4(dot((uintBitsToFloat(uvec4(0xbf744d33u,0x3e9901adu,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue19.x;
vec4 nativeValue20=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue20.x;
vec4 nativeValue21=log2((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue22.x;
vec4 nativeValue23=exp2((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=((r0).zzzz)*((r0).xxxx);r0.y=nativeValue24.y;
vec4 nativeValue25=((v9).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue25.xy;
vec4 nativeValue26=fma((r1).xyxx,uintBitsToFloat(uvec4(0x3faa3d71u,0x3f800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf2a3d71u,0xbf000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue26.xy;
vec4 nativeValue27=vec4(dot(((r2).xyxx).xy,((r2).xyxx).xy));r0.w=nativeValue27.w;
vec4 nativeValue28=sqrt((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).wwww)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.w=nativeValue29.w;
vec4 nativeValue30=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue30.w;
vec4 nativeValue31=log2((r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)*((C_cb0[101]).xxxx);r0.w=nativeValue32.w;
vec4 nativeValue33=exp2((r0).wwww);r0.w=nativeValue33.w;
vec4 nativeValue34=((r0).yyyy)*((r0).wwww);r0.y=nativeValue34.y;
vec4 nativeValue35=fma((r0).xxxx,(r0).zzzz,-((r0).yyyy));r0.x=nativeValue35.x;
vec4 nativeValue36=fma((C_cb0[11]).xxxx,(r0).xxxx,(r0).yyyy);r0.x=nativeValue36.x;
vec4 nativeValue37=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),(v0).wwww);r0.y=nativeValue37.y;
vec4 nativeValue38=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.y=nativeValue38.y;
vec4 nativeValue39=((r1).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue39.zw;
vec4 nativeValue40=intBitsToFloat(sourceFtoi((r0).zwzz));r2.xy=nativeValue40.xy;
vec4 nativeValue41=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue41.zw;
vec4 nativeValue42=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r0.z=nativeValue42.z;
vec4 nativeValue43=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue43.z;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue44.z;
vec4 nativeValue45=(-((r0).yyyy))+((r0).zzzz);r0.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.z=nativeValue46.z;
vec4 nativeValue47=sourceSat(((r0).xxxx)*((v8).xxxx));r0.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(((r0).yyyy)/((r0).zzzz));r0.y=nativeValue48.y;
vec4 nativeValue49=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).yyyy)+((v7).yyyy);r2.y=nativeValue50.y;
vec4 nativeValue51=fma((v0).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue51.zw;
vec4 nativeValue52=texture(C_t0_s2,((r0).zwzz).xy).xyzw;r2.x=nativeValue52.x;
vec4 nativeValue53=texture(C_t1_s3,((r2).xyxx).xy).xyzw;r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=sourceMax((v7).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue54.z;
vec4 nativeValue55=log2((r0).zzzz);r0.z=nativeValue55.z;
vec4 nativeValue56=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue56.z;
vec4 nativeValue57=exp2((r0).zzzz);r0.z=nativeValue57.z;
vec4 nativeValue58=(-((r0).zzzz))+((r2).xyzx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r0).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue59.yz;
vec4 nativeValue60=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue60.z;
vec4 nativeValue61=((r2).xyzx)/((r0).zzzz);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=sourceMax((r2).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r0).xxxx)*((r2).xyzx);r3.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r2).xyzx)*((v5).xyzx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r2).xyzx)*((v8).yyyy);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=sourceSat(((r0).xxxx)*((v0).zzzz));r2.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r3).xxyz,uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.xzw=nativeValue67.xzw;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue68.x;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue69.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue70=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue70.x;
vec4 nativeValue71=sqrt((r0).xxxx);r0.x=nativeValue71.x;
vec4 nativeValue72=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue72.x;
vec4 nativeValue73=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue73.x;
vec4 nativeValue74=sqrt((r0).xxxx);r1.z=nativeValue74.z;
vec4 nativeValue75=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.x=nativeValue75.x;
vec4 nativeValue76=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue76.z;
vec4 nativeValue77=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue77.z;
vec4 nativeValue78=fma((r0).xxxx,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue78.x;
vec4 nativeValue79=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue79.z;
vec4 nativeValue80=inversesqrt((r0).zzzz);r0.z=nativeValue80.z;
vec4 nativeValue81=((r0).zzzz)*((v1).xyzx);r1.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue82.z;
vec4 nativeValue83=inversesqrt((r0).zzzz);r0.z=nativeValue83.z;
vec4 nativeValue84=((r0).zzzz)*((v2).xyzx);r3.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue85.z;
vec4 nativeValue86=sourceMin(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue86.z;
vec4 nativeValue87=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue87.z;
vec4 nativeValue88=fma(-((r0).zzzz),(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue88.z;
vec4 nativeValue89=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf9c0cc8u,0xbf9c0cc8u,0xbf9c0cc8u,0xbf9c0cc8u)),uintBitsToFloat(uvec4(0x3f9c0cc8u,0x3f9c0cc8u,0x3f9c0cc8u,0x3f9c0cc8u)));r0.z=nativeValue89.z;
vec4 nativeValue90=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue90.z;
vec4 nativeValue91=(-((r0).zzzz))+((C_cb0[107]).xyzw);r1.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r0).xxxx)*((r1).wwww);r0.x=nativeValue93.x;
vec4 nativeValue94=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue97.x;
vec4 nativeValue98=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue99.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xy=(Native_TEXCOORD8).xy;v9.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
