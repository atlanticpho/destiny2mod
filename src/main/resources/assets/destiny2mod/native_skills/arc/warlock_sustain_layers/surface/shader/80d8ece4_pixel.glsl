#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s5;
uniform sampler3D C_t16_s2;
uniform sampler3D C_t17_s2;
uniform sampler3D C_t18_s2;
uniform sampler3D C_t19_s1;
uniform sampler3D C_t21_s4;
uniform sampler2D C_t20_s4;
uniform sampler2D C_t11_s3;
uniform sampler2D C_t13_s3;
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v5).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=texture(C_t0_s5,((v0).xyxx).xy).yzwx;r2.w=nativeValue6.w;
vec4 nativeValue7=log2((r2).wwww);r2.w=nativeValue7.w;
vec4 nativeValue8=((r2).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.w=nativeValue8.w;
vec4 nativeValue9=exp2((r2).wwww);r2.w=nativeValue9.w;
vec4 nativeValue10=sourceSat(fma((r2).wwww,(v4).yyyy,(v4).xxxx));r2.w=nativeValue10.w;
vec4 nativeValue11=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.x=nativeValue12.x;
if(floatBitsToUint((r3).xxxx).x!=0u)discard;
vec4 nativeValue13=((r0).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue13.xy;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r3).xyxx));r3.xy=nativeValue14.xy;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue15.zw;
vec4 nativeValue16=sourceLoad_t10(floatBitsToUint((r3).xyzw)).xyzw;r3.x=nativeValue16.x;
vec4 nativeValue17=fma((r3).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.x=nativeValue17.x;
vec4 nativeValue18=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).xxxx);r3.x=nativeValue18.x;
vec4 nativeValue19=((r3).xxxx)+(-((v0).wwww));r3.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(((r3).xxxx)*(uintBitsToFloat(uvec4(0x4036db6eu,0x4036db6eu,0x4036db6eu,0x4036db6eu))));r3.x=nativeValue20.x;
vec4 nativeValue21=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue21.x;
vec4 nativeValue22=((r2).xxyz)+(-((C_cb3[0]).xxyz));r3.yzw=nativeValue22.yzw;
vec4 nativeValue23=(abs((r3).yyzw))/((C_cb3[6]).xxyz);r3.yzw=nativeValue23.yzw;
vec4 nativeValue24=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r3).yyzw)/((r4).xxyz);r3.yzw=nativeValue25.yzw;
vec4 nativeValue26=sourceMax((r3).zzzz,(r3).yyyy);r3.y=nativeValue26.y;
vec4 nativeValue27=sourceMax((r3).wwww,(r3).yyyy);r3.y=nativeValue27.y;
vec4 nativeValue28=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.y=nativeValue28.y;
vec4 nativeValue29=log2((r3).yyyy);r3.y=nativeValue29.y;
vec4 nativeValue30=floor((r3).yyyy);r3.y=nativeValue30.y;
vec4 nativeValue31=((r3).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue31.z;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.y=nativeValue32.y;
vec4 nativeValue33=exp2((r4).zzzz);r3.z=nativeValue33.z;
vec4 nativeValue34=((r3).zzzz)*((C_cb3[6]).xyzx);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=((C_cb3[0]).xyzx)/((r5).xyzx);r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=floor((r6).xyzx);r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma(-((r6).xyzx),(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r2).xyzx)/((r3).zzzz);r2.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue41.xy;
vec4 nativeValue42=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue43.z;
vec4 nativeValue44=((r2).xyxx)*((C_cb3[2]).xyxx);r4.xy=nativeValue44.xy;
vec4 nativeValue45=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r4.w=nativeValue45.w;
vec4 nativeValue46=((r4).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=(C_cb8[4]).zwzz;r4.xy=nativeValue48.xy;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue49.z;
vec4 nativeValue50=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).yyyy),uvec4(0u)));r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=textureLod(C_t16_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=textureLod(C_t17_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=textureLod(C_t18_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue54.w;
vec4 nativeValue55=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue55.w;
vec4 nativeValue56=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.y=nativeValue56.y;
if(floatBitsToUint((r3).yyyy).x!=0u){
vec4 nativeValue57=textureLod(C_t16_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=textureLod(C_t17_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=textureLod(C_t18_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue65.xyzw;
}
vec4 nativeValue66=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue66.w;
vec4 nativeValue67=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue67.x;
vec4 nativeValue68=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue68.y;
vec4 nativeValue69=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue69.z;
vec4 nativeValue70=sourceMax((r4).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.yzw=nativeValue70.yzw;
vec4 nativeValue71=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue71.w;
vec4 nativeValue72=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue72.w;
vec4 nativeValue73=log2((r1).wwww);r1.w=nativeValue73.w;
vec4 nativeValue74=((r1).wwww)*((C_cb0[114]).xxxx);r1.w=nativeValue74.w;
vec4 nativeValue75=exp2((r1).wwww);r1.w=nativeValue75.w;
vec4 nativeValue76=textureLod(C_t19_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue76.x;
vec4 nativeValue77=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue77.x;
vec4 nativeValue78=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue78.w;
vec4 nativeValue79=sourceSat(vec4(dot(((C_cb0[112]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue79.x;
vec4 nativeValue80=((r1).wwww)*((C_cb0[111]).xxyz);r1.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue81.yzw;
vec4 nativeValue82=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r3).yzwy);r1.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r1).xyzx)*((v3).xyzx);r1.xyz=nativeValue84.xyz;
vec4 nativeValue85=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue85.w;
vec4 nativeValue86=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue87.w;
vec4 nativeValue88=sqrt((r1).wwww);r1.w=nativeValue88.w;
vec4 nativeValue89=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue89.x;
vec4 nativeValue90=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue90.x;
vec4 nativeValue91=sqrt((r2).xxxx);r0.z=nativeValue91.z;
vec4 nativeValue92=textureLod(C_t21_s4,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue92.z;
vec4 nativeValue93=textureLod(C_t20_s4,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=sourceSat(fma((r1).wwww,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r0.z=nativeValue96.z;
vec4 nativeValue97=texture(C_t11_s3,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=texture(C_t13_s3,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=fma((r0).zzzz,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r4).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r4).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue105.xyz;
vec4 nativeValue106=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue106.x;
vec4 nativeValue107=((r0).wwww)*((r1).xxxx);r0.w=nativeValue107.w;
vec4 nativeValue108=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue108.xyz;
vec4 nativeValue109=(r0).wwww;o0.w=nativeValue109.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xy=(Native_TEXCOORD4).xy;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
