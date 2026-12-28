#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb1[4];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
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
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[16]).xyxx,(C_cb0[16]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue3.z;
vec4 nativeValue4=fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue5.z;
vec4 nativeValue6=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue7.z;
vec4 nativeValue8=fma(-((r0).wwww),(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.w=nativeValue9.w;
vec4 nativeValue10=fma((r0).xyxx,(r0).wwww,(v0).xyxx);r0.xy=nativeValue10.xy;
vec4 nativeValue11=fma((r0).xyxx,(C_cb0[13]).xyxx,(C_cb0[13]).zwzz);r1.xy=nativeValue11.xy;
vec4 nativeValue12=texture(C_t3_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue12.w;
vec4 nativeValue13=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue13.w;
vec4 nativeValue14=log2((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r0).wwww)*((C_cb0[105]).xxxx);r0.w=nativeValue15.w;
vec4 nativeValue16=exp2((r0).wwww);r0.w=nativeValue16.w;
vec4 nativeValue17=fma((r0).xyxx,(C_cb0[14]).xyxx,(C_cb0[14]).zwzz);r1.xy=nativeValue17.xy;
vec4 nativeValue18=fma((r0).xyxx,(C_cb0[15]).xyxx,(C_cb0[15]).zwzz);r0.xy=nativeValue18.xy;
vec4 nativeValue19=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue19.x;
vec4 nativeValue20=texture(C_t2_s1,((r1).xyxx).xy).yxzw;r0.y=nativeValue20.y;
vec4 nativeValue21=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)),uintBitsToFloat(uvec4(0xbf4ccccdu,0xbf4ccccdu,0xbf4ccccdu,0xbf4ccccdu)));r0.y=nativeValue21.y;
vec4 nativeValue22=(-((r0).xxxx))+((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).wwww,(r0).yyyy,(r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue24.x;
vec4 nativeValue25=log2((r0).xxxx);r0.x=nativeValue25.x;
vec4 nativeValue26=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue27.x;
vec4 nativeValue28=exp2((r0).xxxx);r0.x=nativeValue28.x;
vec4 nativeValue29=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=(-((v2).xxyz))+((C_cb12[14]).xxyz);r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=(-((r0).yzwy))+((C_cb12[7]).xyzx);r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r0).yyzw)+(-((C_cb1[3]).xxyz));r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue33.w;
vec4 nativeValue34=inversesqrt((r1).wwww);r1.w=nativeValue34.w;
vec4 nativeValue35=((r1).wwww)*((r1).xyzx);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.w=nativeValue36.w;
vec4 nativeValue37=inversesqrt((r1).wwww);r1.w=nativeValue37.w;
vec4 nativeValue38=((r0).yyzw)*((r1).wwww);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue39.y;
vec4 nativeValue40=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)));r0.y=nativeValue40.y;
vec4 nativeValue41=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue41.z;
vec4 nativeValue42=sqrt((r0).zzzz);r0.z=nativeValue42.z;
vec4 nativeValue43=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0xbf800000u))));r0.zw=nativeValue43.zw;
vec4 nativeValue44=sourceMax((r0).zzzz,(r0).yyyy);r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).wwww)*((r0).wwww);r0.z=nativeValue45.z;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue46.zw;
vec4 nativeValue47=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue47.xy;
vec4 nativeValue48=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue48.xy;
vec4 nativeValue49=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue49.xy;
vec4 nativeValue50=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue50.w;
vec4 nativeValue51=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue51.w;
vec4 nativeValue52=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue52.w;
vec4 nativeValue53=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue53.w;
vec4 nativeValue54=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x3fd55558u,0x3fd55558u,0x3fd55558u,0x3fd55558u))));r0.w=nativeValue54.w;
vec4 nativeValue55=((r0).wwww)*((r0).wwww);r0.w=nativeValue55.w;
vec4 nativeValue56=((r0).zzzz)*((r0).wwww);r0.z=nativeValue56.z;
vec4 nativeValue57=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue57.y;
vec4 nativeValue58=fma(-((r0).xxxx),(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue58.z;
vec4 nativeValue59=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue59.x;
vec4 nativeValue60=log2((r0).xxxx);r0.x=nativeValue60.x;
vec4 nativeValue61=((r0).xxxx)*((C_cb0[111]).xxxx);r0.x=nativeValue61.x;
vec4 nativeValue62=exp2((r0).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue63.x;
vec4 nativeValue64=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f5ad634u,0x3fc5676fu,0x00000000u,0x40cded4au)),(C_cb0[112]).xyxz);r0.xyw=nativeValue64.xyw;
vec4 nativeValue65=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue65.z;
vec4 nativeValue66=log2((r0).zzzz);r0.z=nativeValue66.z;
vec4 nativeValue67=((r0).zzzz)*((C_cb0[114]).xxxx);r0.z=nativeValue67.z;
vec4 nativeValue68=exp2((r0).zzzz);r0.z=nativeValue68.z;
vec4 nativeValue69=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue69.z;
vec4 nativeValue70=sourceSat(((r0).zzzz)*((v3).yyyy));r0.z=nativeValue70.z;
vec4 nativeValue71=((r0).zzzz)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.x=nativeValue71.x;
vec4 nativeValue72=sourceSat(((r0).zzzz)*((v0).zzzz));r0.z=nativeValue72.z;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue73.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue74=sourceMax((v3).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue74.x;
vec4 nativeValue75=log2((r1).xxxx);r1.x=nativeValue75.x;
vec4 nativeValue76=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue76.x;
vec4 nativeValue77=exp2((r1).xxxx);r1.x=nativeValue77.x;
vec4 nativeValue78=((r0).xyxw)+(-((r1).xxxx));r0.xyw=nativeValue78.xyw;
vec4 nativeValue79=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue79.x;
vec4 nativeValue80=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue80.x;
vec4 nativeValue81=((r0).xyxw)/((r1).xxxx);r0.xyw=nativeValue81.xyw;
vec4 nativeValue82=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue82.xyw;
vec4 nativeValue83=((r0).xyxw)*((C_cb13[1]).wwww);r0.xyw=nativeValue83.xyw;
vec4 nativeValue84=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue84.xyw;
vec4 nativeValue85=((r0).xyxw)*((C_cb8[7]).xyxz);r0.xyw=nativeValue85.xyw;
vec4 nativeValue86=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue86.x;
vec4 nativeValue87=sqrt((r1).xxxx);r1.x=nativeValue87.x;
vec4 nativeValue88=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue88.y;
vec4 nativeValue89=sourceSat(fma((r1).xxxx,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r1.x=nativeValue89.x;
vec4 nativeValue90=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue90.y;
vec4 nativeValue91=sqrt((r1).yyyy);r2.z=nativeValue91.z;
vec4 nativeValue92=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue92.y;
vec4 nativeValue93=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((r0).xyxw,(r3).wwww,(r3).xyxz);r0.xyw=nativeValue96.xyw;
vec4 nativeValue97=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r1).xyxz,(C_cb13[1]).xxxx,(r0).xyxw);r0.xyw=nativeValue103.xyw;
vec4 nativeValue104=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue104.xyz;
vec4 nativeValue105=(r0).zzzz;o0.w=nativeValue105.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xy=(Native_TEXCOORD3).xy;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
