#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler3D C_t16_s3;
uniform sampler3D C_t17_s3;
uniform sampler3D C_t18_s3;
uniform sampler3D C_t19_s2;
uniform sampler3D C_t21_s5;
uniform sampler2D C_t20_s5;
uniform sampler2D C_t11_s4;
uniform sampler2D C_t13_s4;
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=((v4).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=inversesqrt((r0).wwww);r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).wwww)*((v2).xyzx);r3.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).xyxx)*((C_cb12[12]).xyxx);r4.xy=nativeValue9.xy;
vec4 nativeValue10=intBitsToFloat(sourceFtoi((r4).xyxx));r4.xy=nativeValue10.xy;
vec4 nativeValue11=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue11.zw;
vec4 nativeValue12=sourceLoad_t10(floatBitsToUint((r4).xyzw)).yzwx;r2.w=nativeValue12.w;
vec4 nativeValue13=fma((r2).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r2.w=nativeValue13.w;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r2).wwww);r2.w=nativeValue14.w;
vec4 nativeValue15=((r2).wwww)+(-((v0).wwww));r2.w=nativeValue15.w;
vec4 nativeValue16=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r3.w=nativeValue16.w;
vec4 nativeValue17=texture(C_t0_s1,((v0).xyxx).xy).xyzw;r4.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(fma((r4).xxxx,uintBitsToFloat(uvec4(0x3d9ba5e3u,0x3d9ba5e3u,0x3d9ba5e3u,0x3d9ba5e3u)),uintBitsToFloat(uvec4(0x3f6c8b44u,0x3f6c8b44u,0x3f6c8b44u,0x3f6c8b44u))));r4.x=nativeValue18.x;
vec4 nativeValue19=((r3).wwww)*((r3).wwww);r3.w=nativeValue19.w;
vec4 nativeValue20=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4006742au,0x402b1f7du,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf8ce853u,0xbf111cc1u,0x00000000u))));r4.yz=nativeValue20.yz;
vec4 nativeValue21=(-((r4).xxxx))+((C_cb0[100]).xxyz);r5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=fma((r4).yyyy,(r5).xyzw,(r4).xxxx);r5.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=sourceSat(fma((r5).xxxx,uintBitsToFloat(uvec4(0x3e9eb852u,0x3e9eb852u,0x3e9eb852u,0x3e9eb852u)),uintBitsToFloat(uvec4(0x3f30a3d7u,0x3f30a3d7u,0x3f30a3d7u,0x3f30a3d7u))));r3.w=nativeValue23.w;
vec4 nativeValue24=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x414d20d0u,0x414d20d0u,0x414d20d0u,0x414d20d0u)),uintBitsToFloat(uvec4(0xbf241a48u,0xbf241a48u,0xbf241a48u,0xbf241a48u))));r2.w=nativeValue24.w;
vec4 nativeValue25=((r4).zzzz)*((r2).wwww);r2.w=nativeValue25.w;
vec4 nativeValue26=((r2).wwww)*((r3).wwww);r2.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(((r2).wwww)*((v3).yyyy));r2.w=nativeValue27.w;
vec4 nativeValue28=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue29.w;
if(floatBitsToUint((r3).wwww).x!=0u)discard;
vec4 nativeValue30=((r5).yzwy)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f6c8b44u,0x3f6f0d30u,0x3f800000u,0x00000000u)));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r2).xyzx)+(-((C_cb3[0]).xyzx));r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=(abs((r5).xyzx))/((C_cb3[6]).xyzx);r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).xyzx)/((r6).xyzx);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=sourceMax((r5).yyyy,(r5).xxxx);r3.w=nativeValue38.w;
vec4 nativeValue39=sourceMax((r5).zzzz,(r3).wwww);r3.w=nativeValue39.w;
vec4 nativeValue40=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.w=nativeValue40.w;
vec4 nativeValue41=log2((r3).wwww);r3.w=nativeValue41.w;
vec4 nativeValue42=floor((r3).wwww);r3.w=nativeValue42.w;
vec4 nativeValue43=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue43.z;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.w=nativeValue44.w;
vec4 nativeValue45=exp2((r5).zzzz);r4.w=nativeValue45.w;
vec4 nativeValue46=((r4).wwww)*((C_cb3[6]).xyzx);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=((C_cb3[0]).xyzx)/((r6).xyzx);r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=floor((r7).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma(-((r7).xyzx),(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).xyzx)/((r4).wwww);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue53.xy;
vec4 nativeValue54=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue55.z;
vec4 nativeValue56=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue56.xy;
vec4 nativeValue57=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue57.w;
vec4 nativeValue58=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=(C_cb8[4]).zwzz;r5.xy=nativeValue60.xy;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue61.z;
vec4 nativeValue62=mix((r5).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=textureLod(C_t16_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=textureLod(C_t17_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=textureLod(C_t18_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue66.w;
vec4 nativeValue67=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.w=nativeValue68.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue69=textureLod(C_t16_s3,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=textureLod(C_t17_s3,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=textureLod(C_t18_s3,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r6).xyzw)+(-((r9).xyzw));r11.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((r0).wwww,(r11).xyzw,(r9).xyzw);r6.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r7).xyzw)+(-((r10).xyzw));r9.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((r0).wwww,(r9).xyzw,(r10).xyzw);r7.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=(-((r5).xyzw))+((r8).xyzw);r9.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((r0).wwww,(r9).xyzw,(r5).xyzw);r8.xyzw=nativeValue77.xyzw;
}
vec4 nativeValue78=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue78.w;
vec4 nativeValue79=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue79.x;
vec4 nativeValue80=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue80.y;
vec4 nativeValue81=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue81.z;
vec4 nativeValue82=sourceMax((r5).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue83.w;
vec4 nativeValue84=inversesqrt((r3).wwww);r3.w=nativeValue84.w;
vec4 nativeValue85=((r3).wwww)*((r6).xyzx);r9.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r3.w=nativeValue86.w;
vec4 nativeValue87=inversesqrt((r3).wwww);r3.w=nativeValue87.w;
vec4 nativeValue88=((r3).wwww)*((r7).xyzx);r10.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r3.w=nativeValue89.w;
vec4 nativeValue90=inversesqrt((r3).wwww);r3.w=nativeValue90.w;
vec4 nativeValue91=((r3).wwww)*((r8).xyzx);r11.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f170a3du,0x3f170a3du,0x3f170a3du,0x00000000u)));r10.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x00000000u)),(r10).xyzx);r9.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3de147aeu,0x3de147aeu,0x3de147aeu,0x00000000u)),(r9).xyzx);r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r3.w=nativeValue95.w;
vec4 nativeValue96=inversesqrt((r3).wwww);r3.w=nativeValue96.w;
vec4 nativeValue97=((r3).wwww)*((r9).xyzx);r9.xyz=nativeValue97.xyz;
vec4 nativeValue98=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r9.w=nativeValue98.w;
vec4 nativeValue99=vec4(dot(((r6).xyzw).xyzw,((r9).xyzw).xyzw));r10.x=nativeValue99.x;
vec4 nativeValue100=vec4(dot(((r7).xyzw).xyzw,((r9).xyzw).xyzw));r10.y=nativeValue100.y;
vec4 nativeValue101=vec4(dot(((r8).xyzw).xyzw,((r9).xyzw).xyzw));r10.z=nativeValue101.z;
vec4 nativeValue102=sourceMax((r10).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r10.xyz=nativeValue102.xyz;
vec4 nativeValue103=sourceSat(vec4(dot(((r9).xyzx).xyz,(-((r3).xyzx)).xyz)));r3.w=nativeValue103.w;
vec4 nativeValue104=((r1).xyzw)*(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)));r9.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=vec4(dot(((r6).xyzw).xyzw,((r9).xyzw).xyzw));r6.x=nativeValue105.x;
vec4 nativeValue106=vec4(dot(((r7).xyzw).xyzw,((r9).xyzw).xyzw));r6.y=nativeValue106.y;
vec4 nativeValue107=vec4(dot(((r8).xyzw).xyzw,((r9).xyzw).xyzw));r6.z=nativeValue107.z;
vec4 nativeValue108=sourceMax((r6).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r6).xyzx)*((C_cb13[4]).xxxx);r6.xyz=nativeValue109.xyz;
vec4 nativeValue110=log2((r3).wwww);r1.w=nativeValue110.w;
vec4 nativeValue111=((r1).wwww)*((C_cb13[4]).yyyy);r1.w=nativeValue111.w;
vec4 nativeValue112=exp2((r1).wwww);r1.w=nativeValue112.w;
vec4 nativeValue113=fma((r1).wwww,(r10).xyzx,(r6).xyzx);r6.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r6).xyzx,(C_cb0[97]).xxxx,(r5).xyzx);r5.xyz=nativeValue114.xyz;
vec4 nativeValue115=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue115.w;
vec4 nativeValue116=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue116.w;
vec4 nativeValue117=log2((r1).wwww);r1.w=nativeValue117.w;
vec4 nativeValue118=((r1).wwww)*((C_cb0[119]).xxxx);r1.w=nativeValue118.w;
vec4 nativeValue119=exp2((r1).wwww);r1.w=nativeValue119.w;
vec4 nativeValue120=textureLod(C_t19_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue120.x;
vec4 nativeValue121=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue121.x;
vec4 nativeValue122=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue122.w;
vec4 nativeValue123=sourceSat(vec4(dot(((C_cb0[117]).xyzx).xyz,((r1).xyzx).xyz)));r2.x=nativeValue123.x;
vec4 nativeValue124=sourceMin(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),(C_cb0[97]).xxxx);r2.y=nativeValue124.y;
vec4 nativeValue125=sourceSat(((r2).yyyy)+((r2).xxxx));r2.x=nativeValue125.x;
vec4 nativeValue126=sourceSat(vec4(dot(((C_cb0[117]).xyzx).xyz,(-((r1).xyzx)).xyz)));r1.x=nativeValue126.x;
vec4 nativeValue127=sourceSat(vec4(dot(((C_cb0[117]).xyzx).xyz,(-((r3).xyzx)).xyz)));r1.y=nativeValue127.y;
vec4 nativeValue128=log2((r1).yyyy);r1.y=nativeValue128.y;
vec4 nativeValue129=((r1).yyyy)*((C_cb13[4]).yyyy);r1.y=nativeValue129.y;
vec4 nativeValue130=exp2((r1).yyyy);r1.y=nativeValue130.y;
vec4 nativeValue131=sourceSat(fma((r1).xxxx,(C_cb13[4]).xxxx,(r1).yyyy));r1.x=nativeValue131.x;
vec4 nativeValue132=((r1).xxxx)*((C_cb0[97]).xxxx);r1.x=nativeValue132.x;
vec4 nativeValue133=((r1).wwww)*((C_cb0[116]).xxyz);r1.yzw=nativeValue133.yzw;
vec4 nativeValue134=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue134.yzw;
vec4 nativeValue135=((r1).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.yzw=nativeValue135.yzw;
vec4 nativeValue136=((r2).xxxx)*((r1).yzwy);r2.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r1).yzwy,(r1).xxxx,(r2).xyzx);r1.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r1).xyzx)+((r5).xyzx);r1.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r1).xyzx)*((r4).xyzx);r1.xyz=nativeValue139.xyz;
vec4 nativeValue140=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue140.w;
vec4 nativeValue141=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue141.xyz;
vec4 nativeValue142=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue142.w;
vec4 nativeValue143=sqrt((r1).wwww);r1.w=nativeValue143.w;
vec4 nativeValue144=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue144.x;
vec4 nativeValue145=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue145.x;
vec4 nativeValue146=sqrt((r2).xxxx);r0.z=nativeValue146.z;
vec4 nativeValue147=textureLod(C_t21_s5,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue147.z;
vec4 nativeValue148=textureLod(C_t20_s5,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=sourceSat(fma((r1).wwww,(C_cb0[123]).xxxx,(C_cb0[123]).yyyy));r0.z=nativeValue151.z;
vec4 nativeValue152=texture(C_t11_s4,((r0).xyxx).xy).xyzw;r3.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=texture(C_t13_s4,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue153.xyzw;
vec4 nativeValue154=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue154.xyzw;
vec4 nativeValue155=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=((r3).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r3).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue157.xyz;
vec4 nativeValue158=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue161.xyz;
vec4 nativeValue162=(r0).wwww;o0.w=nativeValue162.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xy=(Native_TEXCOORD3).xy;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
