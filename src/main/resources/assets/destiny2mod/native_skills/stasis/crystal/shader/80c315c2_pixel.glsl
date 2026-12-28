#version 430
uniform vec4 C_cb0[141];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s6;
uniform sampler2D C_t1_s6;
uniform sampler3D C_t0_s1;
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
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r3.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t2_s6,((r3).xyxx).xy).xyzw;r3.xy=nativeValue7.xy;
vec4 nativeValue8=fma((r3).xyxx,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x00000000u,0x00000000u)),(v0).xyxx);r3.xy=nativeValue8.xy;
vec4 nativeValue9=((r3).xyxx)+(uintBitsToFloat(uvec4(0xbe19999au,0xbe19999au,0x00000000u,0x00000000u)));r3.xy=nativeValue9.xy;
vec4 nativeValue10=((v6).xxxx)*((C_cb0[140]).xxxx);r2.w=nativeValue10.w;
vec4 nativeValue11=floor((r2).wwww);r2.w=nativeValue11.w;
vec4 nativeValue12=((r2).wwww)*((C_cb0[137]).xxxy);r3.zw=nativeValue12.zw;
vec4 nativeValue13=fma((r3).xyxx,(C_cb0[136]).xyxx,(r3).zwzz);r3.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t1_s6,((r3).xyxx).xy).yzwx;r2.w=nativeValue14.w;
vec4 nativeValue15=log2((r2).wwww);r2.w=nativeValue15.w;
vec4 nativeValue16=((r2).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.w=nativeValue16.w;
vec4 nativeValue17=exp2((r2).wwww);r2.w=nativeValue17.w;
vec4 nativeValue18=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3d4ccccdu,0x3dcccccdu,0x3d4ccccdu,0x00000000u)),(C_cb0[11]).xyzx);r3.xyz=nativeValue18.xyz;
vec4 nativeValue19=texture(C_t0_s1,((r3).xyzx).xyz).xyzw;r3.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(fma((r3).xxxx,(C_cb0[13]).xxxx,(C_cb0[13]).yyyy));r3.x=nativeValue20.x;
vec4 nativeValue21=fma((r3).xxxx,(C_cb0[15]).xxxx,-((C_cb0[97]).xxxx));r3.x=nativeValue21.x;
vec4 nativeValue22=fma((C_cb0[15]).yyyy,(r3).xxxx,(C_cb0[97]).xxxx);r3.x=nativeValue22.x;
vec4 nativeValue23=((r2).wwww)*((r3).xxxx);r2.w=nativeValue23.w;
vec4 nativeValue24=sourceSat(fma((r2).wwww,(v6).wwww,(v6).zzzz));r3.x=nativeValue24.x;
vec4 nativeValue25=((r3).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.y=nativeValue25.y;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.y=nativeValue26.y;
if(floatBitsToUint((r3).yyyy).x!=0u)discard;
vec4 nativeValue27=fma((r2).wwww,uintBitsToFloat(uvec4(0xbe010625u,0xbe010625u,0xbe010625u,0xbe010625u)),(v0).wwww);r3.y=nativeValue27.y;
vec4 nativeValue28=fma((r2).wwww,uintBitsToFloat(uvec4(0x3d810624u,0x3d810624u,0x3d810624u,0x3d810624u)),uintBitsToFloat(uvec4(0x3ed3f7cfu,0x3ed3f7cfu,0x3ed3f7cfu,0x3ed3f7cfu)));r2.w=nativeValue28.w;
vec4 nativeValue29=((r3).yyyy)+(uintBitsToFloat(uvec4(0x3e010625u,0x3e010625u,0x3e010625u,0x3e010625u)));r3.y=nativeValue29.y;
vec4 nativeValue30=((r0).xxxy)*((C_cb12[12]).xxxy);r3.zw=nativeValue30.zw;
vec4 nativeValue31=intBitsToFloat(sourceFtoi((r3).zwzz));r4.xy=nativeValue31.xy;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue32.zw;
vec4 nativeValue33=sourceLoad_t10(floatBitsToUint((r4).xyzw)).yzxw;r3.z=nativeValue33.z;
vec4 nativeValue34=fma((r3).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.z=nativeValue34.z;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).zzzz);r3.z=nativeValue35.z;
vec4 nativeValue36=(-((r3).yyyy))+((r3).zzzz);r3.y=nativeValue36.y;
vec4 nativeValue37=sourceSat(((r3).yyyy)/((r2).wwww));r2.w=nativeValue37.w;
vec4 nativeValue38=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue38.w;
vec4 nativeValue39=((r2).xxyz)+(-((C_cb3[0]).xxyz));r3.yzw=nativeValue39.yzw;
vec4 nativeValue40=(abs((r3).yyzw))/((C_cb3[6]).xxyz);r3.yzw=nativeValue40.yzw;
vec4 nativeValue41=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r3).yyzw)/((r4).xxyz);r3.yzw=nativeValue42.yzw;
vec4 nativeValue43=sourceMax((r3).zzzz,(r3).yyyy);r3.y=nativeValue43.y;
vec4 nativeValue44=sourceMax((r3).wwww,(r3).yyyy);r3.y=nativeValue44.y;
vec4 nativeValue45=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.y=nativeValue45.y;
vec4 nativeValue46=log2((r3).yyyy);r3.y=nativeValue46.y;
vec4 nativeValue47=floor((r3).yyyy);r3.y=nativeValue47.y;
vec4 nativeValue48=((r3).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue48.z;
vec4 nativeValue49=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.y=nativeValue49.y;
vec4 nativeValue50=exp2((r4).zzzz);r3.z=nativeValue50.z;
vec4 nativeValue51=((r3).zzzz)*((C_cb3[6]).xyzx);r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=((C_cb3[0]).xyzx)/((r5).xyzx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=floor((r6).xyzx);r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma(-((r6).xyzx),(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r2).xyzx)/((r3).zzzz);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue58.xy;
vec4 nativeValue59=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue60.z;
vec4 nativeValue61=((r2).xyxx)*((C_cb3[2]).xyxx);r4.xy=nativeValue61.xy;
vec4 nativeValue62=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r4.w=nativeValue62.w;
vec4 nativeValue63=((r4).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=(C_cb8[4]).zwzz;r4.xy=nativeValue65.xy;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue66.z;
vec4 nativeValue67=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).yyyy),uvec4(0u)));r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=textureLod(C_t16_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=textureLod(C_t17_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=textureLod(C_t18_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue71.w;
vec4 nativeValue72=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue72.w;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.y=nativeValue73.y;
if(floatBitsToUint((r3).yyyy).x!=0u){
vec4 nativeValue74=textureLod(C_t16_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=textureLod(C_t17_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=textureLod(C_t18_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue82.xyzw;
}
vec4 nativeValue83=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue83.w;
vec4 nativeValue84=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue84.x;
vec4 nativeValue85=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue85.y;
vec4 nativeValue86=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue86.z;
vec4 nativeValue87=sourceMax((r4).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.yzw=nativeValue87.yzw;
vec4 nativeValue88=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue88.w;
vec4 nativeValue89=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue89.w;
vec4 nativeValue90=log2((r1).wwww);r1.w=nativeValue90.w;
vec4 nativeValue91=((r1).wwww)*((C_cb0[130]).xxxx);r1.w=nativeValue91.w;
vec4 nativeValue92=exp2((r1).wwww);r1.w=nativeValue92.w;
vec4 nativeValue93=textureLod(C_t19_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue93.x;
vec4 nativeValue94=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue94.x;
vec4 nativeValue95=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue95.w;
vec4 nativeValue96=sourceSat(vec4(dot(((C_cb0[128]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue96.x;
vec4 nativeValue97=((r1).wwww)*((C_cb0[127]).xxyz);r1.yzw=nativeValue97.yzw;
vec4 nativeValue98=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue98.yzw;
vec4 nativeValue99=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r3).yzwy);r1.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue101.xyz;
vec4 nativeValue102=sourceSat(((r3).xxxx)*((v0).zzzz));r0.w=nativeValue102.w;
vec4 nativeValue103=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue104.w;
vec4 nativeValue105=sqrt((r1).wwww);r1.w=nativeValue105.w;
vec4 nativeValue106=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue106.x;
vec4 nativeValue107=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue107.x;
vec4 nativeValue108=sqrt((r2).xxxx);r0.z=nativeValue108.z;
vec4 nativeValue109=textureLod(C_t21_s5,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue109.z;
vec4 nativeValue110=textureLod(C_t20_s5,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=fma((r0).zzzz,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=sourceSat(fma((r1).wwww,(C_cb0[134]).xxxx,(C_cb0[134]).yyyy));r0.z=nativeValue113.z;
vec4 nativeValue114=texture(C_t11_s4,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=texture(C_t13_s4,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=fma((r0).zzzz,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r4).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r4).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue119.xyz;
vec4 nativeValue120=((r1).xyzx)*((r3).wwww);r1.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3d8ef88cu,0x3dbba55du,0x3e74d058u,0x00000000u)),(r3).xyzx);r1.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue122.xyz;
vec4 nativeValue123=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue123.x;
vec4 nativeValue124=((r0).wwww)*((r1).xxxx);r0.w=nativeValue124.w;
vec4 nativeValue125=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue125.xyz;
vec4 nativeValue126=(r0).wwww;o0.w=nativeValue126.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
