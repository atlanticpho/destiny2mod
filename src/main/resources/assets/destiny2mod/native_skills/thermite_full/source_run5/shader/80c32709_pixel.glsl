#version 430
uniform vec4 C_cb0[150];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v14).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r3.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t0_s1,((r3).xyxx).xy).xyzw;r3.xy=nativeValue7.xy;
vec4 nativeValue8=fma((r3).xyxx,(v11).xxxx,(v0).xyxx);r3.xy=nativeValue8.xy;
vec4 nativeValue9=fma((v11).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r3).xyxx);r3.xy=nativeValue9.xy;
vec4 nativeValue10=((v11).zzzz)*((C_cb0[136]).xxxx);r2.w=nativeValue10.w;
vec4 nativeValue11=floor((r2).wwww);r2.w=nativeValue11.w;
vec4 nativeValue12=((r2).wwww)*((C_cb0[133]).xxxy);r3.zw=nativeValue12.zw;
vec4 nativeValue13=fma((r3).xyxx,(C_cb0[132]).xyxx,(r3).zwzz);r3.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t2_s1,((r3).xyxx).xy).yzwx;r2.w=nativeValue14.w;
vec4 nativeValue15=log2((r2).wwww);r2.w=nativeValue15.w;
vec4 nativeValue16=((r2).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.w=nativeValue16.w;
vec4 nativeValue17=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[149]).xxxx);r3.x=nativeValue17.x;
vec4 nativeValue18=((r2).wwww)*((r3).xxxx);r2.w=nativeValue18.w;
vec4 nativeValue19=exp2((r2).wwww);r2.w=nativeValue19.w;
vec4 nativeValue20=sourceSat(fma((r2).wwww,(v13).wwww,(v13).zzzz));r2.w=nativeValue20.w;
vec4 nativeValue21=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.x=nativeValue22.x;
if(floatBitsToUint((r3).xxxx).x!=0u)discard;
vec4 nativeValue23=((v13).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.x=nativeValue23.x;
vec4 nativeValue24=((r0).xxyx)*((C_cb12[12]).xxyx);r3.yz=nativeValue24.yz;
vec4 nativeValue25=intBitsToFloat(sourceFtoi((r3).yzyy));r4.xy=nativeValue25.xy;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue26.zw;
vec4 nativeValue27=sourceLoad_t10(floatBitsToUint((r4).xyzw)).yxzw;r3.y=nativeValue27.y;
vec4 nativeValue28=fma((r3).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.y=nativeValue28.y;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).yyyy);r3.y=nativeValue29.y;
vec4 nativeValue30=((r3).yyyy)+(-((v0).wwww));r3.y=nativeValue30.y;
vec4 nativeValue31=sourceSat(((r3).yyyy)/((r3).xxxx));r3.x=nativeValue31.x;
vec4 nativeValue32=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue32.x;
vec4 nativeValue33=fma((v0).xxyx,(v6).xxyx,(v6).zzwz);r3.yz=nativeValue33.yz;
vec4 nativeValue34=texture(C_t0_s1,((r3).yzyy).xy).zxyw;r3.yz=nativeValue34.yz;
vec4 nativeValue35=((r3).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r3.yz=nativeValue35.yz;
vec4 nativeValue36=fma((r3).yyzy,(v12).yyyy,(v0).xxyx);r3.yz=nativeValue36.yz;
vec4 nativeValue37=fma((r3).yyzy,(v5).xxyx,(v5).zzwz);r3.yz=nativeValue37.yz;
vec4 nativeValue38=texture(C_t1_s1,((r3).yzyy).xy).wxyz;r3.yzw=nativeValue38.yzw;
vec4 nativeValue39=sourceSat(fma((r3).yyzw,(v9).zzzz,(v9).wwww));r3.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r3).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r3.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r3.yzw=nativeValue41.yzw;
vec4 nativeValue42=sourceMax((r3).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r3).yyzw)*((v7).xxyz);r3.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r3).yyzw)*((v1).wwww);r3.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=sourceMax((r4).yyyy,(r4).xxxx);r4.x=nativeValue49.x;
vec4 nativeValue50=sourceMax((r4).zzzz,(r4).xxxx);r4.x=nativeValue50.x;
vec4 nativeValue51=sourceMax((r4).xxxx,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r4.x=nativeValue51.x;
vec4 nativeValue52=log2((r4).xxxx);r4.x=nativeValue52.x;
vec4 nativeValue53=floor((r4).xxxx);r4.x=nativeValue53.x;
vec4 nativeValue54=((r4).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue54.z;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r4.w=nativeValue55.w;
vec4 nativeValue56=exp2((r4).zzzz);r5.x=nativeValue56.x;
vec4 nativeValue57=((r5).xxxx)*((C_cb3[6]).xxyz);r5.yzw=nativeValue57.yzw;
vec4 nativeValue58=((C_cb3[0]).xyzx)/((r5).yzwy);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=floor((r6).xyzx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma(-((r6).xyzx),(r5).yzwy,(r2).xyzx);r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r2).xyzx)/((r5).xxxx);r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue64.xy;
vec4 nativeValue65=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue66.z;
vec4 nativeValue67=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue67.xy;
vec4 nativeValue68=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue68.w;
vec4 nativeValue69=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue70.xyz;
vec4 nativeValue71=(C_cb8[4]).zwzz;r4.xy=nativeValue71.xy;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue72.z;
vec4 nativeValue73=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=textureLod(C_t16_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=textureLod(C_t17_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=textureLod(C_t18_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue77.w;
vec4 nativeValue78=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue78.w;
vec4 nativeValue79=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r4.w=nativeValue79.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue80=textureLod(C_t16_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=textureLod(C_t17_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=textureLod(C_t18_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue88.xyzw;
}
vec4 nativeValue89=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue89.w;
vec4 nativeValue90=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue90.x;
vec4 nativeValue91=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue91.y;
vec4 nativeValue92=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue92.z;
vec4 nativeValue93=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue93.xyz;
vec4 nativeValue94=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue94.w;
vec4 nativeValue95=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue95.w;
vec4 nativeValue96=log2((r1).wwww);r1.w=nativeValue96.w;
vec4 nativeValue97=((r1).wwww)*((C_cb0[126]).xxxx);r1.w=nativeValue97.w;
vec4 nativeValue98=exp2((r1).wwww);r1.w=nativeValue98.w;
vec4 nativeValue99=textureLod(C_t19_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue99.x;
vec4 nativeValue100=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue100.x;
vec4 nativeValue101=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue101.w;
vec4 nativeValue102=sourceSat(vec4(dot(((C_cb0[124]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue102.x;
vec4 nativeValue103=((r1).wwww)*((C_cb0[123]).xxyz);r1.yzw=nativeValue103.yzw;
vec4 nativeValue104=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue104.yzw;
vec4 nativeValue105=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).xyzx);r1.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r1).xyzx)*((r3).yzwy);r1.xyz=nativeValue107.xyz;
vec4 nativeValue108=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue108.w;
vec4 nativeValue109=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue110.w;
vec4 nativeValue111=sqrt((r1).wwww);r1.w=nativeValue111.w;
vec4 nativeValue112=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue112.x;
vec4 nativeValue113=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue113.x;
vec4 nativeValue114=sqrt((r2).xxxx);r0.z=nativeValue114.z;
vec4 nativeValue115=textureLod(C_t21_s5,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue115.z;
vec4 nativeValue116=textureLod(C_t20_s5,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=sourceSat(fma((r1).wwww,(C_cb0[130]).xxxx,(C_cb0[130]).yyyy));r0.z=nativeValue119.z;
vec4 nativeValue120=texture(C_t11_s4,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=texture(C_t13_s4,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=fma((r0).zzzz,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r4).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r4).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue125.xyz;
vec4 nativeValue126=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue128.xyz;
vec4 nativeValue129=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue129.x;
vec4 nativeValue130=((r0).wwww)*((r1).xxxx);r0.w=nativeValue130.w;
vec4 nativeValue131=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue131.xyz;
vec4 nativeValue132=(r0).wwww;o0.w=nativeValue132.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD14;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD11;
in vec4 Native_TEXCOORD12;
in vec4 Native_TEXCOORD13;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD14).w;v2.xyz=(Native_TEXCOORD2).xyz;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v11.xyzw=(Native_TEXCOORD11).xyzw;v12.xyzw=(Native_TEXCOORD12).xyzw;v13.xyzw=(Native_TEXCOORD13).xyzw;v14.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
