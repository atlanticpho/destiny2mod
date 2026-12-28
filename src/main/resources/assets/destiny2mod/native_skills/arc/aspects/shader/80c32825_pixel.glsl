#version 430
uniform vec4 C_cb0[19];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[13];
uniform sampler2D C_t2_s0;
uniform sampler2D C_t1_load;uniform int C_t1_mipCount;uniform vec4 C_t1_outOfBounds;
vec4 sourceLoad_t1(uvec4 address){if(address.w>=uint(C_t1_mipCount))return C_t1_outOfBounds;ivec2 extent=textureSize(C_t1_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t1_outOfBounds;return texelFetch(C_t1_load,ivec2(address.xy),int(address.w));}
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}
uniform usampler2D C_t3_load;uniform int C_t3_mipCount;uniform uvec4 C_t3_outOfBounds;
uvec4 sourceLoad_t3(uvec4 address){if(address.w>=uint(C_t3_mipCount))return C_t3_outOfBounds;ivec2 extent=textureSize(C_t3_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t3_outOfBounds;return texelFetch(C_t3_load,ivec2(address.xy),int(address.w));}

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

void d2SourcePixel(vec4 v0,out vec4 o0,out vec4 o1){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=((v0).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue1.zw;
vec4 nativeValue2=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue3.zw;
vec4 nativeValue4=sourceLoad_t1(floatBitsToUint((r1).xyww)).yzxw;r0.z=nativeValue4.z;
vec4 nativeValue5=((v0).yyyy)*((C_cb0[4]).xyzw);r2.xyzw=nativeValue5.xyzw;
vec4 nativeValue6=fma((C_cb0[3]).xyzw,(v0).xxxx,(r2).xyzw);r2.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=fma((C_cb0[5]).xyzw,(r0).zzzz,(r2).xyzw);r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=((r2).xyzw)+((C_cb0[6]).xyzw);r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=((r2).xyzx)/((r2).wwww);r2.xyz=nativeValue9.xyz;
vec4 nativeValue10=(-((r2).xyzx))+((C_cb0[7]).xyzx);r3.xyz=nativeValue10.xyz;
vec4 nativeValue11=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue11.z;
vec4 nativeValue12=sqrt((r0).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[12]).xxxx,(C_cb0[12]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r0).wwww))*0xffffffffu);r2.w=nativeValue15.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue16=sourceLoad_t0(floatBitsToUint((r1).xyww)).xyzw;r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((r4).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.x=nativeValue19.x;
vec4 nativeValue20=sqrt((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue21.y;
vec4 nativeValue22=((r4).xyzx)/((r0).xxxx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=sourceSat(((r5).yyyy)+((r5).yyyy));r0.x=nativeValue23.x;
vec4 nativeValue24=((r5).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r2.w=nativeValue24.w;
vec4 nativeValue25=sourceSat((r2).wwww);r2.w=nativeValue25.w;
vec4 nativeValue26=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue27.x;
vec4 nativeValue28=log2((r0).xxxx);r0.x=nativeValue28.x;
vec4 nativeValue29=((r0).xxxx)*((C_cb0[18]).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=exp2((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue32.z;
vec4 nativeValue33=inversesqrt((r0).zzzz);r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).zzzz)*((r2).xxyz);r5.yzw=nativeValue34.yzw;
vec4 nativeValue35=sourceSat(vec4(dot(((r4).xyzx).xyz,((r3).xyzx).xyz)));r3.w=nativeValue35.w;
vec4 nativeValue36=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r4.w=nativeValue36.w;
vec4 nativeValue37=((r3).wwww)+((r4).wwww);r4.w=nativeValue37.w;
vec4 nativeValue38=sourceMin((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue38.w;
vec4 nativeValue39=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r2.xyz=nativeValue39.xyz;
vec4 nativeValue40=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue40.z;
vec4 nativeValue41=inversesqrt((r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=vec4(dot(((r4).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue43.z;
vec4 nativeValue44=vec4(dot(((r4).xyzx).xyz,(-((r5).yzwy)).xyz));r6.x=nativeValue44.x;
vec4 nativeValue45=(abs((r6).xxxx))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz)));r2.x=nativeValue46.x;
vec4 nativeValue47=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r7.x=nativeValue47.x;
vec4 nativeValue48=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue48.y;
vec4 nativeValue49=((r0).yyyy)*((r0).yyyy);r2.y=nativeValue49.y;
vec4 nativeValue50=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue50.y;
vec4 nativeValue51=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue51.z;
vec4 nativeValue52=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r5.x=nativeValue52.x;
vec4 nativeValue53=((r2).zzzz)*((r2).zzzz);r6.y=nativeValue53.y;
vec4 nativeValue54=((r6).yyyy)*((r6).yyyy);r6.y=nativeValue54.y;
vec4 nativeValue55=((r2).zzzz)*((r6).yyyy);r6.z=nativeValue55.z;
vec4 nativeValue56=fma(-((r2).zzzz),(r6).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue56.z;
vec4 nativeValue57=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).xxxx);r5.x=nativeValue57.x;
vec4 nativeValue58=fma((r5).xxxx,(r6).zzzz,(r2).zzzz);r2.z=nativeValue58.z;
vec4 nativeValue59=sourceSat((r7).xxxx);r7.x=nativeValue59.x;
vec4 nativeValue60=fma(-((r6).xxxx),(r2).yyyy,(r6).xxxx);r5.x=nativeValue60.x;
vec4 nativeValue61=fma((r5).xxxx,(r6).xxxx,(r2).yyyy);r5.x=nativeValue61.x;
vec4 nativeValue62=sqrt((r5).xxxx);r5.x=nativeValue62.x;
vec4 nativeValue63=((r3).wwww)+((r5).xxxx);r5.x=nativeValue63.x;
vec4 nativeValue64=fma(-((r3).wwww),(r2).yyyy,(r3).wwww);r6.y=nativeValue64.y;
vec4 nativeValue65=fma((r6).yyyy,(r3).wwww,(r2).yyyy);r6.y=nativeValue65.y;
vec4 nativeValue66=sqrt((r6).yyyy);r6.y=nativeValue66.y;
vec4 nativeValue67=((r6).yyyy)+((r6).xxxx);r6.y=nativeValue67.y;
vec4 nativeValue68=((r5).xxxx)+((r6).yyyy);r5.x=nativeValue68.x;
vec4 nativeValue69=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r5).xxxx);r5.x=nativeValue69.x;
vec4 nativeValue70=((r7).xxxx)+((r5).xxxx);r5.x=nativeValue70.x;
vec4 nativeValue71=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue71.x;
vec4 nativeValue72=fma((r0).zzzz,(r2).yyyy,-((r0).zzzz));r6.y=nativeValue72.y;
vec4 nativeValue73=fma((r6).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue73.z;
vec4 nativeValue74=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue74.z;
vec4 nativeValue75=((r2).yyyy)/((r0).zzzz);r0.z=nativeValue75.z;
vec4 nativeValue76=((r0).zzzz)*((r2).zzzz);r0.z=nativeValue76.z;
vec4 nativeValue77=((r5).xxxx)*((r0).zzzz);r0.z=nativeValue77.z;
vec4 nativeValue78=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue78.x;
vec4 nativeValue79=vec4(dot(((r2).xxxx).xy,((r0).yyyy).xy));r0.y=nativeValue79.y;
vec4 nativeValue80=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue80.x;
vec4 nativeValue81=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue81.y;
vec4 nativeValue82=((r2).xxxx)*((r2).xxxx);r2.y=nativeValue82.y;
vec4 nativeValue83=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue83.y;
vec4 nativeValue84=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue84.x;
vec4 nativeValue85=fma((r0).yyyy,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue85.x;
vec4 nativeValue86=(-((r6).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue86.y;
vec4 nativeValue87=((r2).yyyy)*((r2).yyyy);r2.z=nativeValue87.z;
vec4 nativeValue88=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue88.z;
vec4 nativeValue89=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue89.y;
vec4 nativeValue90=fma((r0).yyyy,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue90.y;
vec4 nativeValue91=((r0).yyyy)*((r2).xxxx);r0.y=nativeValue91.y;
vec4 nativeValue92=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r2).wwww))*0xffffffffu);r2.x=nativeValue92.x;
vec4 nativeValue93=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r4).xyzx)).xyz)));r2.y=nativeValue93.y;
vec4 nativeValue94=vec4(dot((-((r5).yzwy)).xyz,(-((r5).yzwy)).xyz));r2.z=nativeValue94.z;
vec4 nativeValue95=inversesqrt((r2).zzzz);r2.z=nativeValue95.z;
vec4 nativeValue96=((r2).zzzz)*(-((r5).yzwy));r4.xyz=nativeValue96.xyz;
vec4 nativeValue97=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r4).xyzx)).xyz)));r2.z=nativeValue97.z;
vec4 nativeValue98=log2((r2).zzzz);r2.z=nativeValue98.z;
vec4 nativeValue99=((r2).zzzz)*((C_cb13[4]).yyyy);r2.z=nativeValue99.z;
vec4 nativeValue100=exp2((r2).zzzz);r2.z=nativeValue100.z;
vec4 nativeValue101=sourceSat(fma((r2).yyyy,(C_cb13[4]).xxxx,(r2).zzzz));r2.y=nativeValue101.y;
vec4 nativeValue102=((r2).wwww)*((r2).yyyy);r2.y=nativeValue102.y;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r2.x=nativeValue103.x;
vec4 nativeValue104=((r3).wwww)*((r0).zzzz);r0.z=nativeValue104.z;
vec4 nativeValue105=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.z=nativeValue105.z;
vec4 nativeValue106=((r4).wwww)*((r0).yyyy);r0.y=nativeValue106.y;
vec4 nativeValue107=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r2.x=nativeValue107.x;
vec4 nativeValue108=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r2).xxxx);r0.y=nativeValue108.y;
vec4 nativeValue109=fma((r0).yyyy,(C_cb0[11]).xyzx,(C_cb0[9]).xyzx);r2.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r0).zzzz,(C_cb0[11]).xyzx,(C_cb0[9]).xyzx);r3.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue111.xyz;
vec4 nativeValue112=((r0).xxxx)*((r3).xyzx);r0.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r0).wwww)*((C_cb0[15]).xxxx);r0.w=nativeValue113.w;
vec4 nativeValue114=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r2).xyzx)*((C_cb0[16]).xxxx);r2.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r0).xyzx)*((C_cb0[16]).yyyy);r0.xyz=nativeValue117.xyz;
vec4 nativeValue118=uintBitsToFloat(sourceLoad_t3(floatBitsToUint((r1).xyzw)).xzwy);r0.w=nativeValue118.w;
vec4 nativeValue119=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue119.w;
vec4 nativeValue120=((r0).wwww)*(uintBitsToFloat(uvec4(0x3d000000u,0x3d000000u,0x3d000000u,0x3d000000u)));r0.w=nativeValue120.w;
vec4 nativeValue121=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue121.w;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.w=nativeValue122.w;
vec4 nativeValue123=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue123.w;
vec4 nativeValue124=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue124.w;
vec4 nativeValue125=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue125.xyz;
vec4 nativeValue126=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue126.xyz;
}else{
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue128.xyz;
}
vec4 nativeValue129=(r1).xyzx;o0.xyz=nativeValue129.xyz;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue130.w;
vec4 nativeValue131=(r0).xyzx;o1.xyz=nativeValue131.xyz;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue132.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
