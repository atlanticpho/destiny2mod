#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[30];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[5];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t4_s1;
uniform sampler2D C_t5_s2;
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}
uniform sampler2D C_t6_load;uniform int C_t6_mipCount;uniform vec4 C_t6_outOfBounds;
vec4 sourceLoad_t6(uvec4 address){if(address.w>=uint(C_t6_mipCount))return C_t6_outOfBounds;ivec2 extent=textureSize(C_t6_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t6_outOfBounds;return texelFetch(C_t6_load,ivec2(address.xy),int(address.w));}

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
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=((v7).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xyxx)*((C_cb12[12]).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=intBitsToFloat(sourceFtoi((r0).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue3.zw;
vec4 nativeValue4=sourceLoad_t0(floatBitsToUint((r0).xyww)).xyzw;r1.x=nativeValue4.x;
vec4 nativeValue5=fma((r1).xxxx,(C_cb9[4]).yyyy,(C_cb9[4]).xxxx);r1.x=nativeValue5.x;
vec4 nativeValue6=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue6.x;
vec4 nativeValue7=((r1).xxxx)/((v6).wwww);r1.x=nativeValue7.x;
vec4 nativeValue8=(-((v1).xxyz))+((v6).xxyz);r1.yzw=nativeValue8.yzw;
vec4 nativeValue9=fma((r1).xxxx,(r1).yzwy,(v1).xyzx);r1.xyz=nativeValue9.xyz;
vec4 nativeValue10=(-(abs((r1).xyzx)))+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue10.xyz;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r2).yyyy))|(floatBitsToUint((r2).xxxx)));r1.w=nativeValue12.w;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r2).zzzz))|(floatBitsToUint((r1).wwww)));r1.w=nativeValue13.w;
if(floatBitsToUint((r1).wwww).x!=0u)discard;
vec4 nativeValue14=((r1).xyxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue14.xy;
vec4 nativeValue15=sourceLoad_t6(floatBitsToUint((r0).xyzw)).xyzw;r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((r0).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r0.xyz=nativeValue16.xyz;
vec4 nativeValue17=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue17.w;
vec4 nativeValue18=sqrt((r0).wwww);r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue19.xyz;
vec4 nativeValue20=dFdxCoarse((r2).xyxx);r3.xy=nativeValue20.xy;
vec4 nativeValue21=dFdyCoarse((r2).xxxy);r3.zw=nativeValue21.zw;
vec4 nativeValue22=vec4(dot(((r3).xzxx).xy,((r3).xzxx).xy));r0.w=nativeValue22.w;
vec4 nativeValue23=sqrt((r0).wwww);r4.x=nativeValue23.x;
vec4 nativeValue24=vec4(dot(((r3).ywyy).xy,((r3).ywyy).xy));r0.w=nativeValue24.w;
vec4 nativeValue25=sqrt((r0).wwww);r4.y=nativeValue25.y;
vec4 nativeValue26=((r2).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41200000u,0x41200000u)));r2.zw=nativeValue26.zw;
vec4 nativeValue27=fract((r2).zzzw);r2.zw=nativeValue27.zw;
vec4 nativeValue28=((r2).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r2.zw=nativeValue28.zw;
vec4 nativeValue29=fma(abs((r2).zzzw),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r2.zw=nativeValue29.zw;
vec4 nativeValue30=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41200000u,0x41200000u)));r2.zw=nativeValue30.zw;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x00000000u,0x00000000u)))/((r4).xyxx);r3.xy=nativeValue31.xy;
vec4 nativeValue32=sourceSat(fma((r2).zzzw,(r3).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u))));r2.zw=nativeValue32.zw;
vec4 nativeValue33=(-((r2).wwww))+((r2).zzzz);r0.w=nativeValue33.w;
vec4 nativeValue34=(-((C_cb0[0]).wwww))+((C_cb0[1]).wwww);r1.w=nativeValue34.w;
vec4 nativeValue35=fma(abs((r0).wwww),(r1).wwww,(C_cb0[0]).wwww);r0.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.w=nativeValue36.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue37=(v2).wwww;r3.x=nativeValue37.x;
vec4 nativeValue38=(v3).wwww;r3.y=nativeValue38.y;
vec4 nativeValue39=(v4).wwww;r3.z=nativeValue39.z;
vec4 nativeValue40=((r1).xyxz)*((r3).xyxz);r1.xyw=nativeValue40.xyw;
vec4 nativeValue41=((r1).yyyy)*((v3).xyzx);r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r1).xxxx,(v2).xyzx,(r3).xyzx);r3.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r1).wwww,(v4).xyxz,(r3).xyxz);r1.xyw=nativeValue43.xyw;
vec4 nativeValue44=((r1).xyxw)+((v0).xyxz);r1.xyw=nativeValue44.xyw;
vec4 nativeValue45=(-((r1).xyxw))+((C_cb12[7]).xyxz);r1.xyw=nativeValue45.xyw;
vec4 nativeValue46=vec4(dot(((r1).xywx).xyz,((r1).xywx).xyz));r0.w=nativeValue46.w;
vec4 nativeValue47=inversesqrt((r0).wwww);r0.w=nativeValue47.w;
vec4 nativeValue48=((r0).wwww)*((r1).xyxw);r1.xyw=nativeValue48.xyw;
vec4 nativeValue49=vec4(dot(((r1).xywx).xyz,((v2).xyzx).xyz));r3.x=nativeValue49.x;
vec4 nativeValue50=vec4(dot(((r1).xywx).xyz,((v3).xyzx).xyz));r3.y=nativeValue50.y;
vec4 nativeValue51=vec4(dot(((r1).xywx).xyz,(-((v4).xyzx)).xyz));r3.z=nativeValue51.z;
vec4 nativeValue52=fma((r2).xyxx,(C_cb0[2]).xyxx,(C_cb0[2]).zwzz);r1.xy=nativeValue52.xy;
vec4 nativeValue53=fma((r2).xyxx,(C_cb0[3]).xyxx,(C_cb0[3]).zwzz);r2.xy=nativeValue53.xy;
vec4 nativeValue54=(-((r1).xyxx))+((r2).xyxx);r2.xy=nativeValue54.xy;
vec4 nativeValue55=fma((v5).yyyy,(r2).xyxx,(r1).xyxx);r1.xy=nativeValue55.xy;
vec4 nativeValue56=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.w=nativeValue56.w;
vec4 nativeValue57=inversesqrt((r0).wwww);r0.w=nativeValue57.w;
vec4 nativeValue58=((r0).wwww)*((r3).xyzx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=texture(C_t2_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue59.w;
vec4 nativeValue60=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue60.w;
vec4 nativeValue61=log2((r0).wwww);r0.w=nativeValue61.w;
vec4 nativeValue62=((r0).wwww)*((C_cb0[4]).xxxx);r0.w=nativeValue62.w;
vec4 nativeValue63=exp2((r0).wwww);r0.w=nativeValue63.w;
vec4 nativeValue64=((r0).wwww)+(-((C_cb0[6]).xxxx));r0.w=nativeValue64.w;
vec4 nativeValue65=((C_cb0[5]).xxxx)*((C_cb0[7]).xxxx);r1.w=nativeValue65.w;
vec4 nativeValue66=((r0).wwww)*((r1).wwww);r2.w=nativeValue66.w;
vec4 nativeValue67=((r2).xyzx)*((r2).wwww);r3.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r2).wwww,(r2).xyxx,(r1).xyxx);r4.xy=nativeValue68.xy;
vec4 nativeValue69=texture(C_t2_s1,((r4).xyxx).xy).yzwx;r3.w=nativeValue69.w;
vec4 nativeValue70=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.w=nativeValue70.w;
vec4 nativeValue71=log2((r3).wwww);r3.w=nativeValue71.w;
vec4 nativeValue72=((r3).wwww)*((C_cb0[4]).xxxx);r3.w=nativeValue72.w;
vec4 nativeValue73=exp2((r3).wwww);r3.w=nativeValue73.w;
vec4 nativeValue74=((r3).wwww)+(-((C_cb0[6]).xxxx));r3.w=nativeValue74.w;
vec4 nativeValue75=((r1).wwww)*((r3).wwww);r4.z=nativeValue75.z;
vec4 nativeValue76=fma((r3).wwww,(r1).wwww,-((r3).zzzz));r3.w=nativeValue76.w;
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r3).wwww))*0xffffffffu);r4.w=nativeValue77.w;
vec4 nativeValue78=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.x=nativeValue78.x;
vec4 nativeValue79=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r4).wwww)))+(floatBitsToUint((r5).xxxx)));r4.w=nativeValue79.w;
vec4 nativeValue80=fma((r0).wwww,(r1).wwww,-((r3).zzzz));r3.z=nativeValue80.z;
vec4 nativeValue81=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r3).zzzz))*0xffffffffu);r5.x=nativeValue81.x;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.z=nativeValue82.z;
vec4 nativeValue83=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r5).xxxx)))+(floatBitsToUint((r3).zzzz)));r3.z=nativeValue83.z;
vec4 nativeValue84=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r3).zzzz),floatBitsToUint((r4).wwww)))*0xffffffffu);r3.z=nativeValue84.z;
vec4 nativeValue85=fma((r2).wwww,(r2).zzzz,-((r4).zzzz));r2.z=nativeValue85.z;
vec4 nativeValue86=fma((r0).wwww,(r1).wwww,(r2).zzzz);r0.w=nativeValue86.w;
vec4 nativeValue87=((r2).wwww)/((r0).wwww);r0.w=nativeValue87.w;
vec4 nativeValue88=fma((r0).wwww,(r3).xyxx,(r1).xyxx);r1.xy=nativeValue88.xy;
vec4 nativeValue89=fma((r3).wwww,(r2).xyxx,(r4).xyxx);r2.xy=nativeValue89.xy;
vec4 nativeValue90=mix((r2).xyxx,(r1).xyxx,notEqual(floatBitsToUint((r3).zzzz),uvec4(0u)));r1.xy=nativeValue90.xy;
vec4 nativeValue91=texture(C_t2_s2,((r1).xyxx).xy).yzwx;r0.w=nativeValue91.w;
vec4 nativeValue92=fma((r0).wwww,(C_cb0[8]).xxxx,(C_cb0[8]).yyyy);r1.w=nativeValue92.w;
vec4 nativeValue93=texture(C_t3_s1,((r1).xyxx).xy).xyzw;r2.xy=nativeValue93.xy;
vec4 nativeValue94=fma((r2).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r2.zw=nativeValue94.zw;
vec4 nativeValue95=texture(C_t4_s1,((r2).zwzz).xy).yzxw;r2.z=nativeValue95.z;
vec4 nativeValue96=((r1).wwww)*((r2).zzzz);r1.w=nativeValue96.w;
vec4 nativeValue97=((r1).wwww)*((C_cb0[10]).xxxx);r1.w=nativeValue97.w;
vec4 nativeValue98=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)),(C_cb0[10]).yyyy));r1.w=nativeValue98.w;
vec4 nativeValue99=fma((C_cb0[12]).xyzx,(r1).wwww,(C_cb0[11]).xyzx);r3.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r2).xxxy,(C_cb0[13]).xxxy,(C_cb0[13]).zzzw);r2.zw=nativeValue100.zw;
vec4 nativeValue101=texture(C_t4_s1,((r2).zwzz).xy).yzwx;r1.w=nativeValue101.w;
vec4 nativeValue102=fma((r2).xxyx,(C_cb0[14]).xxyx,(C_cb0[14]).zzwz);r2.yz=nativeValue102.yz;
vec4 nativeValue103=texture(C_t4_s1,((r2).yzyy).xy).yxzw;r2.y=nativeValue103.y;
vec4 nativeValue104=((r1).wwww)*((r2).yyyy);r1.w=nativeValue104.w;
vec4 nativeValue105=((r1).wwww)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r1.w=nativeValue105.w;
vec4 nativeValue106=((r2).xxxx)+((C_cb0[15]).zzzz);r2.x=nativeValue106.x;
vec4 nativeValue107=sourceSat(fma((C_cb0[15]).yyyy,abs((r2).xxxx),(C_cb0[15]).xxxx));r2.x=nativeValue107.x;
vec4 nativeValue108=((r1).wwww)*((r2).xxxx);r1.w=nativeValue108.w;
vec4 nativeValue109=fma((C_cb0[16]).yyyy,(r1).wwww,(C_cb0[16]).xxxx);r1.w=nativeValue109.w;
vec4 nativeValue110=((r1).wwww)+((r3).xyzx);r2.xyz=nativeValue110.xyz;
vec4 nativeValue111=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue111.w;
vec4 nativeValue112=log2((r0).wwww);r0.w=nativeValue112.w;
vec4 nativeValue113=((r0).wwww)*((C_cb0[17]).xxxx);r0.w=nativeValue113.w;
vec4 nativeValue114=exp2((r0).wwww);r0.w=nativeValue114.w;
vec4 nativeValue115=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue115.w;
vec4 nativeValue116=fma((C_cb0[19]).xyzx,(r0).wwww,(C_cb0[18]).xyzx);r3.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((C_cb0[20]).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue117.w;
vec4 nativeValue118=((r0).wwww)+((C_cb0[20]).zzzz);r4.x=nativeValue118.x;
vec4 nativeValue119=vec4(dot(((C_cb0[21]).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue119.w;
vec4 nativeValue120=((r0).wwww)+((C_cb0[21]).zzzz);r4.y=nativeValue120.y;
vec4 nativeValue121=texture(C_t5_s2,((r4).xyxx).xy).yzwx;r0.w=nativeValue121.w;
vec4 nativeValue122=sourceSat((r0).wwww);r0.w=nativeValue122.w;
vec4 nativeValue123=fma((C_cb0[23]).xyxz,(r0).wwww,(C_cb0[22]).xyxz);r1.xyw=nativeValue123.xyw;
vec4 nativeValue124=fma((r2).xyxz,(r3).xyxz,(r1).xyxw);r1.xyw=nativeValue124.xyw;
vec4 nativeValue125=((C_cb0[24]).xyzx)*((C_cb0[25]).xyzx);r2.xyz=nativeValue125.xyz;
vec4 nativeValue126=((r1).xyxw)*((r2).xyxz);r1.xyw=nativeValue126.xyw;
}else{
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyw=nativeValue127.xyw;
}
vec4 nativeValue128=((r1).zzzz)*((r1).zzzz);r0.w=nativeValue128.w;
vec4 nativeValue129=sourceSat(fma((C_cb0[27]).xxxx,(r0).wwww,(C_cb0[27]).yyyy));r0.w=nativeValue129.w;
vec4 nativeValue130=vec4(dot(((r0).xyzx).xyz,(-((v4).xyzx)).xyz));r0.x=nativeValue130.x;
vec4 nativeValue131=sourceSat(fma((r0).xxxx,(C_cb0[26]).xxxx,(C_cb0[26]).yyyy));r0.x=nativeValue131.x;
vec4 nativeValue132=((r0).xxxx)*((r0).wwww);r0.x=nativeValue132.x;
vec4 nativeValue133=((r0).xxxx)*((C_cb0[29]).xxxx);r0.x=nativeValue133.x;
vec4 nativeValue134=((r0).xxxx)*((v5).xxxx);r0.x=nativeValue134.x;
vec4 nativeValue135=((r1).xxyw)*((C_cb13[1]).wwww);r0.yzw=nativeValue135.yzw;
vec4 nativeValue136=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue136.yzw;
vec4 nativeValue137=((r0).yzwy)*((r0).xxxx);o0.xyz=nativeValue137.xyz;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue138.w;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyz=(Native_TEXCOORD0).xyz;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyzw=(Native_TEXCOORD2).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
