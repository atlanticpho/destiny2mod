#version 430
uniform vec4 C_cb0[118];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=((v5).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.x=nativeValue6.x;
vec4 nativeValue7=roundEven((v3).wwww);r3.y=nativeValue7.y;
vec4 nativeValue8=fma((v0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r3.zw=nativeValue8.zw;
vec4 nativeValue9=fma((r3).xyxx,(r3).zwzz,(v0).xyxx);r3.xy=nativeValue9.xy;
vec4 nativeValue10=texture(C_t0_s5,((r3).xyxx).xy).yzwx;r2.w=nativeValue10.w;
vec4 nativeValue11=log2((r2).wwww);r2.w=nativeValue11.w;
vec4 nativeValue12=((r2).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.w=nativeValue12.w;
vec4 nativeValue13=exp2((r2).wwww);r2.w=nativeValue13.w;
vec4 nativeValue14=texture(C_t0_s5,((v0).xyxx).xy).xyzw;r3.x=nativeValue14.x;
vec4 nativeValue15=log2((r3).xxxx);r3.x=nativeValue15.x;
vec4 nativeValue16=((r3).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r3.x=nativeValue16.x;
vec4 nativeValue17=exp2((r3).xxxx);r3.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(fma((r3).xxxx,(v4).zzzz,(v4).yyyy));r3.x=nativeValue18.x;
vec4 nativeValue19=((r3).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(lessThan((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.y=nativeValue20.y;
if(floatBitsToUint((r3).yyyy).x!=0u)discard;
vec4 nativeValue21=((r0).xxyx)*((C_cb12[12]).xxyx);r3.yz=nativeValue21.yz;
vec4 nativeValue22=intBitsToFloat(sourceFtoi((r3).yzyy));r4.xy=nativeValue22.xy;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue23.zw;
vec4 nativeValue24=sourceLoad_t10(floatBitsToUint((r4).xyzw)).yxzw;r3.y=nativeValue24.y;
vec4 nativeValue25=fma((r3).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.y=nativeValue25.y;
vec4 nativeValue26=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).yyyy);r3.y=nativeValue26.y;
vec4 nativeValue27=((r3).yyyy)+(-((v0).wwww));r3.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(((r3).yyyy)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u))));r3.y=nativeValue28.y;
vec4 nativeValue29=(-((r3).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue29.y;
vec4 nativeValue30=((r2).wwww)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r2.w=nativeValue30.w;
vec4 nativeValue31=((r2).wwww)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r2.w=nativeValue31.w;
vec4 nativeValue32=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.w=nativeValue32.w;
vec4 nativeValue33=((r2).wwww)*((v3).xyzx);r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x00000000u)));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r2).xyzx)+(-((C_cb3[0]).xyzx));r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=(abs((r5).xyzx))/((C_cb3[6]).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).xyzx)/((r6).xyzx);r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=sourceMax((r5).yyyy,(r5).xxxx);r2.w=nativeValue39.w;
vec4 nativeValue40=sourceMax((r5).zzzz,(r2).wwww);r2.w=nativeValue40.w;
vec4 nativeValue41=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r2.w=nativeValue41.w;
vec4 nativeValue42=log2((r2).wwww);r2.w=nativeValue42.w;
vec4 nativeValue43=floor((r2).wwww);r2.w=nativeValue43.w;
vec4 nativeValue44=((r2).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue44.z;
vec4 nativeValue45=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r2.w=nativeValue45.w;
vec4 nativeValue46=exp2((r5).zzzz);r3.z=nativeValue46.z;
vec4 nativeValue47=((r3).zzzz)*((C_cb3[6]).xyzx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=((C_cb3[0]).xyzx)/((r6).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=floor((r7).xyzx);r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma(-((r7).xyzx),(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r2).xyzx)/((r3).zzzz);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue54.xy;
vec4 nativeValue55=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue56.z;
vec4 nativeValue57=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue57.xy;
vec4 nativeValue58=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue58.w;
vec4 nativeValue59=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=(C_cb8[4]).zwzz;r5.xy=nativeValue61.xy;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue62.z;
vec4 nativeValue63=mix((r5).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=textureLod(C_t16_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=textureLod(C_t17_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=textureLod(C_t18_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue67.w;
vec4 nativeValue68=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue68.w;
vec4 nativeValue69=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r2.w=nativeValue69.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue70=textureLod(C_t16_s2,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=textureLod(C_t17_s2,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=textureLod(C_t18_s2,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r6).xyzw)+(-((r9).xyzw));r11.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r0).wwww,(r11).xyzw,(r9).xyzw);r6.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r7).xyzw)+(-((r10).xyzw));r9.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=fma((r0).wwww,(r9).xyzw,(r10).xyzw);r7.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=(-((r5).xyzw))+((r8).xyzw);r9.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((r0).wwww,(r9).xyzw,(r5).xyzw);r8.xyzw=nativeValue78.xyzw;
}
vec4 nativeValue79=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue79.w;
vec4 nativeValue80=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue80.x;
vec4 nativeValue81=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue81.y;
vec4 nativeValue82=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue82.z;
vec4 nativeValue83=sourceMax((r5).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue84.w;
vec4 nativeValue85=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue85.w;
vec4 nativeValue86=log2((r1).wwww);r1.w=nativeValue86.w;
vec4 nativeValue87=((r1).wwww)*((C_cb0[113]).xxxx);r1.w=nativeValue87.w;
vec4 nativeValue88=exp2((r1).wwww);r1.w=nativeValue88.w;
vec4 nativeValue89=textureLod(C_t19_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue89.x;
vec4 nativeValue90=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue90.x;
vec4 nativeValue91=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue91.w;
vec4 nativeValue92=sourceSat(vec4(dot(((C_cb0[111]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue92.x;
vec4 nativeValue93=((r1).wwww)*((C_cb0[110]).xxyz);r1.yzw=nativeValue93.yzw;
vec4 nativeValue94=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue94.yzw;
vec4 nativeValue95=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r5).xyzx);r1.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r1).xyzx)*((r4).xyzx);r1.xyz=nativeValue97.xyz;
vec4 nativeValue98=sourceSat(((r3).xxxx)*((v0).zzzz));r0.w=nativeValue98.w;
vec4 nativeValue99=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue100.w;
vec4 nativeValue101=sqrt((r1).wwww);r1.w=nativeValue101.w;
vec4 nativeValue102=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue102.x;
vec4 nativeValue103=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue103.x;
vec4 nativeValue104=sqrt((r2).xxxx);r0.z=nativeValue104.z;
vec4 nativeValue105=textureLod(C_t21_s4,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue105.z;
vec4 nativeValue106=textureLod(C_t20_s4,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=sourceSat(fma((r1).wwww,(C_cb0[117]).xxxx,(C_cb0[117]).yyyy));r0.z=nativeValue109.z;
vec4 nativeValue110=texture(C_t11_s3,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=texture(C_t13_s3,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=fma((r0).zzzz,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r4).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r4).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue118.xyz;
vec4 nativeValue119=(-((r3).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue119.x;
vec4 nativeValue120=((r0).wwww)*((r1).xxxx);r0.w=nativeValue120.w;
vec4 nativeValue121=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue121.xyz;
vec4 nativeValue122=(r0).wwww;o0.w=nativeValue122.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
