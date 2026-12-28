#version 430
uniform vec4 C_cb0[130];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue16=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r3.x=nativeValue16.x;
vec4 nativeValue17=fma((v0).xxyx,(C_cb0[1]).xxyx,(C_cb0[1]).zzwz);r3.yz=nativeValue17.yz;
vec4 nativeValue18=texture(C_t0_s1,((r3).yzyy).xy).zxyw;r3.yz=nativeValue18.yz;
vec4 nativeValue19=((r3).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r3.yz=nativeValue19.yz;
vec4 nativeValue20=fma((r3).yyzy,(v3).zzzz,(v0).xxyx);r3.yz=nativeValue20.yz;
vec4 nativeValue21=fma((r3).yyzy,(C_cb0[0]).xxyx,(C_cb0[0]).zzwz);r3.yz=nativeValue21.yz;
vec4 nativeValue22=texture(C_t1_s1,((r3).yzyy).xy).yxzw;r3.y=nativeValue22.y;
vec4 nativeValue23=sourceSat(fma((r3).yyyy,(v3).xxxx,(v3).yyyy));r3.y=nativeValue23.y;
vec4 nativeValue24=((r3).xxxx)*((r3).xxxx);r3.x=nativeValue24.x;
vec4 nativeValue25=((r3).xxxx)*(uintBitsToFloat(uvec4(0x404dc9acu,0x404dc9acu,0x404dc9acu,0x404dc9acu)));r3.x=nativeValue25.x;
vec4 nativeValue26=sourceMin((r3).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue26.x;
vec4 nativeValue27=log2((r3).xxxx);r3.x=nativeValue27.x;
vec4 nativeValue28=((r3).xxxx)*((C_cb0[104]).xxxx);r3.x=nativeValue28.x;
vec4 nativeValue29=exp2((r3).xxxx);r3.x=nativeValue29.x;
vec4 nativeValue30=((v0).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf1a9fbeu,0xbf33f7cfu)));r3.zw=nativeValue30.zw;
vec4 nativeValue31=fma(abs((r3).zzzw),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1200000u,0xc0656402u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40b00000u,0x3f800000u)));r3.zw=nativeValue31.zw;
vec4 nativeValue32=sourceSat((r3).zzzz);r3.z=nativeValue32.z;
vec4 nativeValue33=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.w=nativeValue33.w;
vec4 nativeValue34=((r3).wwww)*((r3).zzzz);r3.z=nativeValue34.z;
vec4 nativeValue35=((r3).zzzz)*((r3).xxxx);r3.x=nativeValue35.x;
vec4 nativeValue36=sourceSat(((r2).wwww)*(uintBitsToFloat(uvec4(0x40043b3fu,0x40043b3fu,0x40043b3fu,0x40043b3fu))));r2.w=nativeValue36.w;
vec4 nativeValue37=((r2).wwww)*((r3).xxxx);r2.w=nativeValue37.w;
vec4 nativeValue38=((r2).wwww)*((r3).yyyy);r2.w=nativeValue38.w;
vec4 nativeValue39=sourceSat(((r2).wwww)*((v1).wwww));r2.w=nativeValue39.w;
vec4 nativeValue40=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(uvec4(lessThan((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.x=nativeValue41.x;
if(floatBitsToUint((r3).xxxx).x!=0u)discard;
vec4 nativeValue42=(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)))+((C_cb0[97]).xyzx);r3.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r3.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceMax((r3).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x00000000u)));r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=sourceMax((r4).yyyy,(r4).xxxx);r3.w=nativeValue50.w;
vec4 nativeValue51=sourceMax((r4).zzzz,(r3).wwww);r3.w=nativeValue51.w;
vec4 nativeValue52=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.w=nativeValue52.w;
vec4 nativeValue53=log2((r3).wwww);r3.w=nativeValue53.w;
vec4 nativeValue54=floor((r3).wwww);r3.w=nativeValue54.w;
vec4 nativeValue55=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue55.z;
vec4 nativeValue56=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.w=nativeValue56.w;
vec4 nativeValue57=exp2((r4).zzzz);r4.w=nativeValue57.w;
vec4 nativeValue58=((r4).wwww)*((C_cb3[6]).xyzx);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=((C_cb3[0]).xyzx)/((r5).xyzx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=floor((r6).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma(-((r6).xyzx),(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r2).xyzx)/((r4).wwww);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue65.xy;
vec4 nativeValue66=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue67.z;
vec4 nativeValue68=((r2).xyxx)*((C_cb3[2]).xyxx);r4.xy=nativeValue68.xy;
vec4 nativeValue69=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r4.w=nativeValue69.w;
vec4 nativeValue70=((r4).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=(C_cb8[4]).zwzz;r4.xy=nativeValue72.xy;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue73.z;
vec4 nativeValue74=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=textureLod(C_t16_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=textureLod(C_t17_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=textureLod(C_t18_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue78.w;
vec4 nativeValue79=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue79.w;
vec4 nativeValue80=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.w=nativeValue80.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue81=textureLod(C_t16_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=textureLod(C_t17_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=textureLod(C_t18_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue89.xyzw;
}
vec4 nativeValue90=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue90.w;
vec4 nativeValue91=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue91.x;
vec4 nativeValue92=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue92.y;
vec4 nativeValue93=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue93.z;
vec4 nativeValue94=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue95.w;
vec4 nativeValue96=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue96.w;
vec4 nativeValue97=log2((r1).wwww);r1.w=nativeValue97.w;
vec4 nativeValue98=((r1).wwww)*((C_cb0[125]).xxxx);r1.w=nativeValue98.w;
vec4 nativeValue99=exp2((r1).wwww);r1.w=nativeValue99.w;
vec4 nativeValue100=textureLod(C_t19_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue100.x;
vec4 nativeValue101=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue101.x;
vec4 nativeValue102=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue102.w;
vec4 nativeValue103=sourceSat(vec4(dot(((C_cb0[123]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue103.x;
vec4 nativeValue104=((r1).wwww)*((C_cb0[122]).xxyz);r1.yzw=nativeValue104.yzw;
vec4 nativeValue105=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).xyzx);r1.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r1).xyzx)*((r3).xyzx);r1.xyz=nativeValue108.xyz;
vec4 nativeValue109=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue109.w;
vec4 nativeValue110=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue111.w;
vec4 nativeValue112=sqrt((r1).wwww);r1.w=nativeValue112.w;
vec4 nativeValue113=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue113.x;
vec4 nativeValue114=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue114.x;
vec4 nativeValue115=sqrt((r2).xxxx);r0.z=nativeValue115.z;
vec4 nativeValue116=textureLod(C_t21_s5,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue116.z;
vec4 nativeValue117=textureLod(C_t20_s5,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=sourceSat(fma((r1).wwww,(C_cb0[129]).xxxx,(C_cb0[129]).yyyy));r0.z=nativeValue120.z;
vec4 nativeValue121=texture(C_t11_s4,((r0).xyxx).xy).xyzw;r3.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=texture(C_t13_s4,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r3).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r3).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue130.xyz;
vec4 nativeValue131=(r0).wwww;o0.w=nativeValue131.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD4).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
