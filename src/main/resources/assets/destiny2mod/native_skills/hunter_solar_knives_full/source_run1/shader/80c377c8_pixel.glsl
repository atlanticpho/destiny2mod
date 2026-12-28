#version 430
uniform vec4 C_cb0[23];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[13];
uniform sampler2D C_t2_s0;
uniform sampler2D C_t1_load;uniform int C_t1_mipCount;uniform vec4 C_t1_outOfBounds;
vec4 sourceLoad_t1(uvec4 address){if(address.w>=uint(C_t1_mipCount))return C_t1_outOfBounds;ivec2 extent=textureSize(C_t1_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t1_outOfBounds;return texelFetch(C_t1_load,ivec2(address.xy),int(address.w));}
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r0).wwww))*0xffffffffu);r2.w=nativeValue15.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue16=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue19.x;
vec4 nativeValue20=sqrt((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue21.y;
vec4 nativeValue22=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=sourceSat(((r4).yyyy)+((r4).yyyy));r0.x=nativeValue23.x;
vec4 nativeValue24=((r4).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r1.w=nativeValue24.w;
vec4 nativeValue25=sourceSat((r1).wwww);r1.w=nativeValue25.w;
vec4 nativeValue26=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue27.x;
vec4 nativeValue28=log2((r0).xxxx);r0.x=nativeValue28.x;
vec4 nativeValue29=((r0).xxxx)*((C_cb0[22]).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=exp2((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=sourceSat(fma((C_cb0[8]).yyyy,(r0).wwww,(C_cb0[8]).xxxx));r0.z=nativeValue32.z;
vec4 nativeValue33=fma((C_cb0[9]).xxyz,(C_cb0[10]).xxxx,-((C_cb0[11]).xxyz));r4.yzw=nativeValue33.yzw;
vec4 nativeValue34=fma((r0).zzzz,(r4).yyzw,(C_cb0[11]).xxyz);r4.yzw=nativeValue34.yzw;
vec4 nativeValue35=sourceSat(fma((C_cb0[12]).yyyy,(r0).wwww,(C_cb0[12]).xxxx));r0.z=nativeValue35.z;
vec4 nativeValue36=fma((C_cb0[13]).xyzx,(C_cb0[14]).xxxx,-((C_cb0[15]).xyzx));r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r0).zzzz,(r5).xyzx,(C_cb0[15]).xyzx);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue38.z;
vec4 nativeValue39=inversesqrt((r0).zzzz);r0.z=nativeValue39.z;
vec4 nativeValue40=((r0).zzzz)*((r2).xyzx);r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=sourceSat(vec4(dot(((r1).xyzx).xyz,((r3).xyzx).xyz)));r2.w=nativeValue41.w;
vec4 nativeValue42=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r3.w=nativeValue42.w;
vec4 nativeValue43=((r2).wwww)+((r3).wwww);r3.w=nativeValue43.w;
vec4 nativeValue44=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue44.w;
vec4 nativeValue45=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue46.z;
vec4 nativeValue47=inversesqrt((r0).zzzz);r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue49.z;
vec4 nativeValue50=vec4(dot(((r1).xyzx).xyz,(-((r6).xyzx)).xyz));r5.w=nativeValue50.w;
vec4 nativeValue51=(abs((r5).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.w=nativeValue51.w;
vec4 nativeValue52=sourceSat(vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz)));r2.x=nativeValue52.x;
vec4 nativeValue53=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r7.x=nativeValue53.x;
vec4 nativeValue54=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue54.y;
vec4 nativeValue55=((r0).yyyy)*((r0).yyyy);r2.y=nativeValue55.y;
vec4 nativeValue56=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue56.y;
vec4 nativeValue57=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue57.z;
vec4 nativeValue58=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r4.x=nativeValue58.x;
vec4 nativeValue59=((r2).zzzz)*((r2).zzzz);r6.w=nativeValue59.w;
vec4 nativeValue60=((r6).wwww)*((r6).wwww);r6.w=nativeValue60.w;
vec4 nativeValue61=((r2).zzzz)*((r6).wwww);r7.y=nativeValue61.y;
vec4 nativeValue62=fma(-((r2).zzzz),(r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue62.z;
vec4 nativeValue63=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r4).xxxx);r4.x=nativeValue63.x;
vec4 nativeValue64=fma((r4).xxxx,(r7).yyyy,(r2).zzzz);r2.z=nativeValue64.z;
vec4 nativeValue65=sourceSat((r7).xxxx);r7.x=nativeValue65.x;
vec4 nativeValue66=fma(-((r5).wwww),(r2).yyyy,(r5).wwww);r4.x=nativeValue66.x;
vec4 nativeValue67=fma((r4).xxxx,(r5).wwww,(r2).yyyy);r4.x=nativeValue67.x;
vec4 nativeValue68=sqrt((r4).xxxx);r4.x=nativeValue68.x;
vec4 nativeValue69=((r2).wwww)+((r4).xxxx);r4.x=nativeValue69.x;
vec4 nativeValue70=fma(-((r2).wwww),(r2).yyyy,(r2).wwww);r6.w=nativeValue70.w;
vec4 nativeValue71=fma((r6).wwww,(r2).wwww,(r2).yyyy);r6.w=nativeValue71.w;
vec4 nativeValue72=sqrt((r6).wwww);r6.w=nativeValue72.w;
vec4 nativeValue73=((r5).wwww)+((r6).wwww);r6.w=nativeValue73.w;
vec4 nativeValue74=((r4).xxxx)+((r6).wwww);r4.x=nativeValue74.x;
vec4 nativeValue75=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r4).xxxx);r4.x=nativeValue75.x;
vec4 nativeValue76=((r7).xxxx)+((r4).xxxx);r4.x=nativeValue76.x;
vec4 nativeValue77=sourceMin((r4).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue77.x;
vec4 nativeValue78=fma((r0).zzzz,(r2).yyyy,-((r0).zzzz));r6.w=nativeValue78.w;
vec4 nativeValue79=fma((r6).wwww,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue79.z;
vec4 nativeValue80=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue80.z;
vec4 nativeValue81=((r2).yyyy)/((r0).zzzz);r0.z=nativeValue81.z;
vec4 nativeValue82=((r0).zzzz)*((r2).zzzz);r0.z=nativeValue82.z;
vec4 nativeValue83=((r4).xxxx)*((r0).zzzz);r0.z=nativeValue83.z;
vec4 nativeValue84=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue84.x;
vec4 nativeValue85=vec4(dot(((r2).xxxx).xy,((r0).yyyy).xy));r0.y=nativeValue85.y;
vec4 nativeValue86=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue86.x;
vec4 nativeValue87=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue87.y;
vec4 nativeValue88=((r2).xxxx)*((r2).xxxx);r2.y=nativeValue88.y;
vec4 nativeValue89=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue89.y;
vec4 nativeValue90=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue90.x;
vec4 nativeValue91=fma((r0).yyyy,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue91.x;
vec4 nativeValue92=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue92.y;
vec4 nativeValue93=((r2).yyyy)*((r2).yyyy);r2.z=nativeValue93.z;
vec4 nativeValue94=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue94.z;
vec4 nativeValue95=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue95.y;
vec4 nativeValue96=fma((r0).yyyy,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue96.y;
vec4 nativeValue97=((r0).yyyy)*((r2).xxxx);r0.y=nativeValue97.y;
vec4 nativeValue98=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r1).wwww))*0xffffffffu);r2.x=nativeValue98.x;
vec4 nativeValue99=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz)));r1.x=nativeValue99.x;
vec4 nativeValue100=vec4(dot((-((r6).xyzx)).xyz,(-((r6).xyzx)).xyz));r1.y=nativeValue100.y;
vec4 nativeValue101=inversesqrt((r1).yyyy);r1.y=nativeValue101.y;
vec4 nativeValue102=((r1).yyyy)*(-((r6).xyzx));r6.xyz=nativeValue102.xyz;
vec4 nativeValue103=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r6).xyzx)).xyz)));r1.y=nativeValue103.y;
vec4 nativeValue104=log2((r1).yyyy);r1.y=nativeValue104.y;
vec4 nativeValue105=((r1).yyyy)*((C_cb13[4]).yyyy);r1.y=nativeValue105.y;
vec4 nativeValue106=exp2((r1).yyyy);r1.y=nativeValue106.y;
vec4 nativeValue107=sourceSat(fma((r1).xxxx,(C_cb13[4]).xxxx,(r1).yyyy));r1.x=nativeValue107.x;
vec4 nativeValue108=((r1).wwww)*((r1).xxxx);r1.x=nativeValue108.x;
vec4 nativeValue109=uintBitsToFloat((floatBitsToUint((r1).xxxx))&(floatBitsToUint((r2).xxxx)));r1.x=nativeValue109.x;
vec4 nativeValue110=((r2).wwww)*((r0).zzzz);r0.z=nativeValue110.z;
vec4 nativeValue111=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.z=nativeValue111.z;
vec4 nativeValue112=((r3).wwww)*((r0).yyyy);r0.y=nativeValue112.y;
vec4 nativeValue113=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.x=nativeValue113.x;
vec4 nativeValue114=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r1).xxxx);r0.y=nativeValue114.y;
vec4 nativeValue115=fma((r0).yyyy,(r5).xyzx,(r4).yzwy);r1.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r0).zzzz,(r5).xyzx,(r4).yzwy);r2.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r0).xxxx)*((r1).xyzx);r1.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r0).xxxx)*((r2).xyzx);r0.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r0).wwww)*((C_cb0[19]).xxxx);r0.w=nativeValue119.w;
vec4 nativeValue120=((r0).wwww)*((r1).xyzx);r1.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r1).xyzx)*((C_cb0[20]).xxxx);r1.xyz=nativeValue122.xyz;
vec4 nativeValue123=((r0).xyzx)*((C_cb0[20]).yyyy);r0.xyz=nativeValue123.xyz;
}else{
vec4 nativeValue124=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue124.xyz;
vec4 nativeValue125=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue125.xyz;
}
vec4 nativeValue126=(r1).xyzx;o0.xyz=nativeValue126.xyz;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue127.w;
vec4 nativeValue128=(r0).xyzx;o1.xyz=nativeValue128.xyz;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue129.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
