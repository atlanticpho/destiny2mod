#version 430
uniform vec4 C_cb0[141];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v7).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=inversesqrt((r0).wwww);r2.w=nativeValue6.w;
vec4 nativeValue7=((r2).wwww)*((v2).xyzx);r3.xyz=nativeValue7.xyz;
vec4 nativeValue8=sqrt((r0).wwww);r0.w=nativeValue8.w;
vec4 nativeValue9=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r2.w=nativeValue9.w;
vec4 nativeValue10=((r0).xyxx)*((C_cb12[12]).xyxx);r4.xy=nativeValue10.xy;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r4).xyxx));r4.xy=nativeValue11.xy;
vec4 nativeValue12=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue12.zw;
vec4 nativeValue13=sourceLoad_t10(floatBitsToUint((r4).xyzw)).yzwx;r3.w=nativeValue13.w;
vec4 nativeValue14=fma((r3).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.w=nativeValue14.w;
vec4 nativeValue15=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue15.w;
vec4 nativeValue16=((r3).wwww)+(-((v0).wwww));r3.w=nativeValue16.w;
vec4 nativeValue17=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r4.xy=nativeValue17.xy;
vec4 nativeValue18=texture(C_t1_s1,((r4).xyxx).xy).xyzw;r4.xy=nativeValue18.xy;
vec4 nativeValue19=((r4).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue19.xy;
vec4 nativeValue20=fma((r4).xyxx,(C_cb0[140]).xxxx,(v0).xyxx);r4.xy=nativeValue20.xy;
vec4 nativeValue21=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r3.x=nativeValue21.x;
vec4 nativeValue22=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r3.y=nativeValue22.y;
vec4 nativeValue23=fma(abs((r3).yyyy),uintBitsToFloat(uvec4(0xc022d990u,0xc022d990u,0xc022d990u,0xc022d990u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue23.y;
vec4 nativeValue24=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.y=nativeValue24.y;
vec4 nativeValue25=((r3).xxxx)*((r3).xxxx);r3.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(fma((r3).xxxx,uintBitsToFloat(uvec4(0x401f3437u,0x401f3437u,0x401f3437u,0x401f3437u)),uintBitsToFloat(uvec4(0xbf05183bu,0xbf05183bu,0xbf05183bu,0xbf05183bu))));r3.x=nativeValue26.x;
vec4 nativeValue27=fma((v0).xxxy,(v4).xxxy,(v4).zzzw);r4.zw=nativeValue27.zw;
vec4 nativeValue28=texture(C_t2_s1,((r4).zwzz).xy).zwxy;r4.zw=nativeValue28.zw;
vec4 nativeValue29=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r4.zw=nativeValue29.zw;
vec4 nativeValue30=fma((r4).zzzw,(C_cb0[104]).xxxx,(v0).xxxy);r4.zw=nativeValue30.zw;
vec4 nativeValue31=fma((r4).zzzw,(v3).xxxy,(v3).zzzw);r4.zw=nativeValue31.zw;
vec4 nativeValue32=texture(C_t3_s1,((r4).zwzz).xy).yzxw;r3.z=nativeValue32.z;
vec4 nativeValue33=((r3).zzzz)*((r3).xxxx);r3.x=nativeValue33.x;
vec4 nativeValue34=fma((r3).xxxx,(v5).xxxx,(v5).yyyy);r3.x=nativeValue34.x;
vec4 nativeValue35=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)*((r3).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x3f237953u,0x3f237953u,0x3f237953u,0x3f237953u)),uintBitsToFloat(uvec4(0xbe92ccb4u,0xbe92ccb4u,0xbe92ccb4u,0xbe92ccb4u))));r3.x=nativeValue37.x;
vec4 nativeValue38=((r0).wwww)*((r3).xxxx);r0.w=nativeValue38.w;
vec4 nativeValue39=sourceSat(((r0).wwww)*((r3).yyyy));r0.w=nativeValue39.w;
vec4 nativeValue40=sourceSat(((r0).wwww)*((v6).yyyy));r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.x=nativeValue41.x;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.x=nativeValue42.x;
if(floatBitsToUint((r3).xxxx).x!=0u)discard;
vec4 nativeValue43=texture(C_t1_s1,((r4).xyxx).xy).xyzw;r3.x=nativeValue43.x;
vec4 nativeValue44=(C_cb0[97]).xxxx;r3.y=nativeValue44.y;
vec4 nativeValue45=texture(C_t0_s1,((r3).xyxx).xy).xyzw;r3.x=nativeValue45.x;
vec4 nativeValue46=sourceSat((r3).xxxx);r3.x=nativeValue46.x;
vec4 nativeValue47=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3e96a52fu,0x3f140581u,0x3f7a9ef5u,0x00000000u)),(C_cb0[98]).xyzx);r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r3).xyzx,(C_cb0[100]).xxxx,uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r3.xyz=nativeValue49.xyz;
vec4 nativeValue50=sourceMax((r3).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue50.xyz;
vec4 nativeValue51=(v6).zzzz;r4.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r4.z=nativeValue52.z;
vec4 nativeValue53=((r3).xyzx)*((r4).xxzx);r3.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x3ec246e1u,0x3eeb393bu,0x00000000u,0x00000000u));r4.xy=nativeValue54.xy;
vec4 nativeValue55=(v6).zzzz;r4.z=nativeValue55.z;
vec4 nativeValue56=((r3).xyzx)*((r4).xyzx);r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue58.xyz;
vec4 nativeValue59=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=sourceMax((r4).yyyy,(r4).xxxx);r3.w=nativeValue61.w;
vec4 nativeValue62=sourceMax((r4).zzzz,(r3).wwww);r3.w=nativeValue62.w;
vec4 nativeValue63=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.w=nativeValue63.w;
vec4 nativeValue64=log2((r3).wwww);r3.w=nativeValue64.w;
vec4 nativeValue65=floor((r3).wwww);r3.w=nativeValue65.w;
vec4 nativeValue66=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue66.z;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.w=nativeValue67.w;
vec4 nativeValue68=exp2((r4).zzzz);r4.w=nativeValue68.w;
vec4 nativeValue69=((r4).wwww)*((C_cb3[6]).xyzx);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=((C_cb3[0]).xyzx)/((r5).xyzx);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=floor((r6).xyzx);r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma(-((r6).xyzx),(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r2).xyzx)/((r4).wwww);r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue76.xy;
vec4 nativeValue77=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue78.z;
vec4 nativeValue79=((r2).xyxx)*((C_cb3[2]).xyxx);r4.xy=nativeValue79.xy;
vec4 nativeValue80=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r4.w=nativeValue80.w;
vec4 nativeValue81=((r4).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue82.xyz;
vec4 nativeValue83=(C_cb8[4]).zwzz;r4.xy=nativeValue83.xy;
vec4 nativeValue84=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue84.z;
vec4 nativeValue85=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r2.xyz=nativeValue85.xyz;
vec4 nativeValue86=textureLod(C_t16_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=textureLod(C_t17_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=textureLod(C_t18_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((r2).wwww)*((C_cb3[15]).xxxx);r2.w=nativeValue89.w;
vec4 nativeValue90=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r2.w=nativeValue90.w;
vec4 nativeValue91=uintBitsToFloat(uvec4(lessThan((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.w=nativeValue91.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue92=textureLod(C_t16_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=textureLod(C_t17_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=textureLod(C_t18_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((r2).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma((r2).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=fma((r2).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue100.xyzw;
}
vec4 nativeValue101=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue101.w;
vec4 nativeValue102=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue102.x;
vec4 nativeValue103=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue103.y;
vec4 nativeValue104=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue104.z;
vec4 nativeValue105=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue105.xyz;
vec4 nativeValue106=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue106.w;
vec4 nativeValue107=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue107.w;
vec4 nativeValue108=log2((r1).wwww);r1.w=nativeValue108.w;
vec4 nativeValue109=((r1).wwww)*((C_cb0[132]).xxxx);r1.w=nativeValue109.w;
vec4 nativeValue110=exp2((r1).wwww);r1.w=nativeValue110.w;
vec4 nativeValue111=textureLod(C_t19_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue111.x;
vec4 nativeValue112=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue112.x;
vec4 nativeValue113=fma((r2).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue113.x;
vec4 nativeValue114=sourceSat(vec4(dot(((C_cb0[130]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue114.x;
vec4 nativeValue115=((r1).wwww)*((C_cb0[129]).xxyz);r1.yzw=nativeValue115.yzw;
vec4 nativeValue116=((r2).xxxx)*((r1).yyzw);r1.yzw=nativeValue116.yzw;
vec4 nativeValue117=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).xyzx);r1.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r1).xyzx)*((r3).xyzx);r1.xyz=nativeValue119.xyz;
vec4 nativeValue120=sourceSat(((r0).wwww)*((v0).zzzz));r0.w=nativeValue120.w;
vec4 nativeValue121=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue121.xyz;
vec4 nativeValue122=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue122.w;
vec4 nativeValue123=sqrt((r1).wwww);r1.w=nativeValue123.w;
vec4 nativeValue124=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue124.x;
vec4 nativeValue125=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue125.x;
vec4 nativeValue126=sqrt((r2).xxxx);r0.z=nativeValue126.z;
vec4 nativeValue127=textureLod(C_t21_s5,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue127.z;
vec4 nativeValue128=textureLod(C_t20_s5,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=sourceSat(fma((r1).wwww,(C_cb0[136]).xxxx,(C_cb0[136]).yyyy));r0.z=nativeValue131.z;
vec4 nativeValue132=texture(C_t11_s4,((r0).xyxx).xy).xyzw;r3.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=texture(C_t13_s4,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=((r3).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r3).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue141.xyz;
vec4 nativeValue142=(r0).wwww;o0.w=nativeValue142.w;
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
