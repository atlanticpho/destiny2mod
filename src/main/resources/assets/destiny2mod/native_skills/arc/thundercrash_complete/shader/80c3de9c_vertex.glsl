#version 430
uniform vec4 C_cb0[148];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[4];
uniform samplerBuffer C_t2_load;uniform vec4 C_t2_outOfBounds;
vec4 sourceLoad_t2(uvec4 address){if(address.x>=uint(textureSize(C_t2_load)))return C_t2_outOfBounds;return texelFetch(C_t2_load,int(address.x));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v5).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v5).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40400000u,0x3f800000u,0x40800000u,0x00000000u)));r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzx));r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue13.w;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r0.w=nativeValue14.w;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue18.y;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue20.y;
vec4 nativeValue21=((r3).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb1[0]).xyzx,(r3).xxxx,(r4).xyzx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb1[2]).xyzx,(r3).zzzz,(r4).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[120]).xxxx))*0xffffffffu);r1.w=nativeValue25.w;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r1.w=nativeValue26.w;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue27=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r1.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(sourceFtou((r1).wwww));r1.w=nativeValue28.w;
vec4 nativeValue29=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r5.xyz=nativeValue29.xyz;
}else{
vec4 nativeValue30=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[120]).xxxx);r1.w=nativeValue30.w;
vec4 nativeValue31=((r0).xxxx)+(-((r1).wwww));r0.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue32.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue33.x;
vec4 nativeValue34=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue34.x;
vec4 nativeValue35=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue37.x;
vec4 nativeValue38=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue39.xyz;
}else{
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue40.x;
vec4 nativeValue41=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue44.x;
vec4 nativeValue45=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue45.xyz;
}
}
}else{
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue46.xyz;
}
vec4 nativeValue47=((r5).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((C_cb1[0]).xyzx,(r5).xxxx,(r3).xyzx);r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((C_cb1[2]).xyzx,(r5).zzzz,(r3).xyzx);r3.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue50.xyz;
vec4 nativeValue51=(-((r4).xyzx))+((r3).xyzx);r3.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue52.x;
vec4 nativeValue53=sqrt((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue54.x;
vec4 nativeValue55=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=(-((r4).xyzx))+((C_cb12[7]).xyzx);r5.xyz=nativeValue56.xyz;
vec4 nativeAngle57=(r2).xyxx;

vec4 nativeValue58=cos(nativeAngle57);r0.xy=nativeValue58.xy;
vec4 nativeValue59=((r0).yyyy)*((r0).xxxx);r6.x=nativeValue59.x;
vec4 nativeAngle60=(r2).xxxx;
vec4 nativeValue60=sin(nativeAngle60);r0.x=nativeValue60.x;

vec4 nativeValue62=((r0).yyyy)*((r0).xxxx);r6.y=nativeValue62.y;
vec4 nativeAngle63=-((r2).yyyy);
vec4 nativeValue63=sin(nativeAngle63);r6.z=nativeValue63.z;

vec4 nativeValue65=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[122]).xxxx);r0.x=nativeValue65.x;
vec4 nativeAngle66=(r0).xxxx;
vec4 nativeValue66=sin(nativeAngle66);r0.x=nativeValue66.x;
vec4 nativeValue67=cos(nativeAngle66);r2.x=nativeValue67.x;
vec4 nativeValue68=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue68.y;
vec4 nativeValue69=inversesqrt((r0).yyyy);r0.y=nativeValue69.y;
vec4 nativeValue70=((r0).yyyy)*((r3).xyzx);r3.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r0).xxxx)*((r3).xyzx);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r6).zxyz)*(-((r7).yzxy));r8.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r6).yzxy,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r6).xyzx).xyz,(-((r7).xyzx)).xyz));r0.x=nativeValue74.x;
vec4 nativeValue75=-((r0).xxxx);r8.w=nativeValue75.w;
vec4 nativeValue76=((r6).xyzx)*((r2).xxxx);r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue77.w;
vec4 nativeValue78=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r6).yzxy)*((r7).zxyz);r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r7).yzxy,(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r2).xxxx,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r6).wwww,(r7).xyzx,(r6).xyzx);r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r1).xxxx)*((r6).xyzx);r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue84.x;
vec4 nativeValue85=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue85.x;
vec4 nativeValue86=mix((r6).xyzx,-((r6).xyzx),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r4).xyzx)+((r6).xyzx);r4.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.x=nativeValue88.x;
vec4 nativeValue89=inversesqrt((r0).xxxx);r0.y=nativeValue89.y;
vec4 nativeValue90=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue91.y;
vec4 nativeValue92=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[113]).xxxx);r1.w=nativeValue92.w;
vec4 nativeAngle93=(r1).wwww;

vec4 nativeValue94=cos(nativeAngle93);r1.w=nativeValue94.w;
vec4 nativeValue95=((C_cb0[113]).xxxx)+((C_cb0[114]).xxxx);r2.x=nativeValue95.x;
vec4 nativeValue96=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r2.x=nativeValue96.x;
vec4 nativeAngle97=(r2).xxxx;

vec4 nativeValue98=cos(nativeAngle97);r2.x=nativeValue98.x;
vec4 nativeValue99=(abs((r0).yyyy))+(-((r1).wwww));r0.y=nativeValue99.y;
vec4 nativeValue100=(-((r1).wwww))+((r2).xxxx);r1.w=nativeValue100.w;
vec4 nativeValue101=sourceSat(((r0).yyyy)/((r1).wwww));r0.y=nativeValue101.y;
vec4 nativeValue102=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue102.y;
vec4 nativeValue103=((r4).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=fma((C_cb12[0]).xyzw,(r4).xxxx,(r5).xyzw);r5.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((C_cb12[2]).xyzw,(r4).zzzz,(r5).xyzw);r5.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=sqrt((r0).xxxx);r0.x=nativeValue107.x;
vec4 nativeValue108=((r2).zzzz)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.z=nativeValue108.z;
vec4 nativeValue109=fract((r0).zzzz);r0.z=nativeValue109.z;
vec4 nativeValue110=fma(-((r0).zzzz),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.w=nativeValue110.w;
vec4 nativeValue111=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r1).wwww);r1.w=nativeValue111.w;
vec4 nativeValue112=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue112.x;
vec4 nativeValue113=(-((r0).zzzz))+((C_cb0[104]).xxxx);r0.z=nativeValue113.z;
vec4 nativeValue114=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue114.z;
vec4 nativeValue115=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.z=nativeValue115.z;
vec4 nativeValue116=sourceSat(sourceMin((r0).xxxx,(r1).wwww));r0.x=nativeValue116.x;
vec4 nativeValue117=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue117.x;
vec4 nativeValue118=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue118.x;
vec4 nativeValue119=((r0).xxxx)*((C_cb0[13]).yyyy);r0.x=nativeValue119.x;
vec4 nativeValue120=((r0).xxxx)*((C_cb0[147]).xxxx);r0.x=nativeValue120.x;
vec4 nativeValue121=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r0.y=nativeValue121.y;
vec4 nativeValue122=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue122.z;
vec4 nativeValue123=(-((r4).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue123.xyz;
vec4 nativeValue124=(r5).wwww;o0.w=nativeValue124.w;
vec4 nativeValue125=(r0).wwww;o0.x=nativeValue125.x;
vec4 nativeValue126=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xy=nativeValue126.xy;
vec4 nativeValue127=(r0).wwww;o3.z=nativeValue127.z;
vec4 nativeValue128=(r2).wwww;o3.w=nativeValue128.w;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.x=nativeValue129.x;
vec4 nativeValue130=(r1).xxyz;o4.yzw=nativeValue130.yzw;
vec4 nativeValue131=(r5).xyzw;o5.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyz=nativeValue132.xyz;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v5.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
