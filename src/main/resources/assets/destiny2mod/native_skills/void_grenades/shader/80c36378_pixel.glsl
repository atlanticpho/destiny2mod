#version 430
uniform vec4 C_cb0[113];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
uniform sampler2D C_t3_s3;
uniform sampler2D C_t4_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=texture(C_t2_s3,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=log2((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue2.x;
vec4 nativeValue3=exp2((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=texture(C_t3_s3,((v0).xyxx).xy).yxzw;r0.y=nativeValue4.y;
vec4 nativeValue5=log2((r0).yyyy);r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue6.y;
vec4 nativeValue7=exp2((r0).yyyy);r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(((r0).xxxx)*((v5).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue10.y;
vec4 nativeValue11=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue12.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue13=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue13.x;
vec4 nativeValue14=inversesqrt((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue16.w;
vec4 nativeValue17=inversesqrt((r0).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue19.x;
vec4 nativeValue20=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue20.x;
vec4 nativeValue21=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue21.x;
vec4 nativeValue22=log2((r0).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=((r0).xxxx)*((C_cb0[109]).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=exp2((r0).xxxx);r0.x=nativeValue24.x;
vec4 nativeValue25=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=fma((C_cb0[110]).xxxx,(r0).yyyy,(r0).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue27.x;
vec4 nativeValue28=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc04b668cu,0xc04b668cu,0xc04b668cu,0xc04b668cu)),uintBitsToFloat(uvec4(0x3fc46751u,0x3fc46751u,0x3fc46751u,0x3fc46751u))));r0.x=nativeValue28.x;
vec4 nativeValue29=(-((r0).xxxx))+((C_cb0[106]).xyzw);r0.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((v4).wwww)*(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)));r2.x=nativeValue30.x;
vec4 nativeAngle31=(r2).xxxx;
vec4 nativeValue31=sin(nativeAngle31);r3.x=nativeValue31.x;
vec4 nativeValue32=cos(nativeAngle31);r4.x=nativeValue32.x;
vec4 nativeAngle33=-((r2).xxxx);
vec4 nativeValue33=sin(nativeAngle33);r2.x=nativeValue33.x;

vec4 nativeValue35=(r3).xxxx;r2.z=nativeValue35.z;
vec4 nativeValue36=(r4).xxxx;r2.y=nativeValue36.y;
vec4 nativeValue37=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue37.xy;
vec4 nativeValue38=vec4(dot(((r2).yzyy).xy,((r3).xyxx).xy));r2.z=nativeValue38.z;
vec4 nativeValue39=vec4(dot(((r2).xyxx).xy,((r3).xyxx).xy));r2.x=nativeValue39.x;
vec4 nativeValue40=((r2).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue40.y;
vec4 nativeValue41=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue41.x;
vec4 nativeValue42=texture(C_t4_s3,((r2).xyxx).xy).xyzw;r2.xy=nativeValue42.xy;
vec4 nativeValue43=fma((r2).xyxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r2.xy=nativeValue43.xy;
vec4 nativeValue44=((r2).xyxx)+(uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0x00000000u,0x00000000u)));r2.xy=nativeValue44.xy;
vec4 nativeValue45=fma((r2).xyxx,(v3).xyxx,(v3).zwzz);r2.xy=nativeValue45.xy;
vec4 nativeValue46=texture(C_t0_s3,((r2).xyxx).xy).xyzw;r2.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue47.zw;
vec4 nativeValue48=((v6).xyxx)*((C_cb12[12]).zwzz);r4.xy=nativeValue48.xy;
vec4 nativeValue49=((r4).xxxy)*((C_cb12[12]).xxxy);r2.zw=nativeValue49.zw;
vec4 nativeValue50=intBitsToFloat(sourceFtoi((r2).zwzz));r3.xy=nativeValue50.xy;
vec4 nativeValue51=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzxw;r2.z=nativeValue51.z;
vec4 nativeValue52=fma((r2).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r2.z=nativeValue52.z;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r2).zzzz);r2.z=nativeValue53.z;
vec4 nativeValue54=((r2).zzzz)+(-((v0).wwww));r2.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(((r2).zzzz)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u))));r2.z=nativeValue55.z;
vec4 nativeValue56=(-((r2).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue56.z;
vec4 nativeValue57=((r2).zzzz)+((v5).xxxx);r2.y=nativeValue57.y;
vec4 nativeValue58=(-((r2).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue58.z;
vec4 nativeValue59=texture(C_t1_s4,((r2).xyxx).xy).xywz;r2.xyw=nativeValue59.xyw;
vec4 nativeValue60=((r2).xyxw)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0x00000000u,0xb486db1bu)));r2.xyw=nativeValue60.xyw;
vec4 nativeValue61=((r2).xyxw)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x00000000u,0x3f800002u)));r2.xyw=nativeValue61.xyw;
vec4 nativeValue62=sourceMax((r2).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyw=nativeValue62.xyw;
vec4 nativeValue63=(v5).zzzz;r3.x=nativeValue63.x;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r3.z=nativeValue64.z;
vec4 nativeValue65=((r2).xyxw)*((r3).xxxz);r2.xyw=nativeValue65.xyw;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x3e39f948u,0x3e346c76u,0x00000000u,0x00000000u));r3.xy=nativeValue66.xy;
vec4 nativeValue67=(v5).zzzz;r3.z=nativeValue67.z;
vec4 nativeValue68=((r2).xywx)*((r3).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).zzzz)*((r0).wwww);r0.w=nativeValue71.w;
vec4 nativeValue72=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue74.x;
vec4 nativeValue75=sqrt((r1).xxxx);r1.x=nativeValue75.x;
vec4 nativeValue76=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue76.y;
vec4 nativeValue77=sourceSat(fma((r1).xxxx,(C_cb0[112]).xxxx,(C_cb0[112]).yyyy));r1.x=nativeValue77.x;
vec4 nativeValue78=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue78.y;
vec4 nativeValue79=sqrt((r1).yyyy);r4.z=nativeValue79.z;
vec4 nativeValue80=textureLod(C_t21_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue80.y;
vec4 nativeValue81=textureLod(C_t20_s2,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=fma((r0).xyzx,(r2).wwww,(r2).xyzx);r0.xyz=nativeValue84.xyz;
vec4 nativeValue85=texture(C_t11_s1,((r4).xyxx).xy).xyzw;r2.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=texture(C_t13_s1,((r4).xyxx).xy).xyzw;r3.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r1).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue92.xyz;
vec4 nativeValue93=(r0).wwww;o0.w=nativeValue93.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
