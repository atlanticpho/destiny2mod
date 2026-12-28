#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[19];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[6];
uniform sampler2D C_t3_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s2;
uniform samplerCube C_t2_s3;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=texture(C_t3_s1,((v3).xyxx).xy).xyzw;r1.xyz=nativeValue4.xyz;
vec4 nativeValue5=fma((r1).xyxx,(C_cb0[18]).xxxx,(C_cb0[18]).yyyy);r1.xy=nativeValue5.xy;
vec4 nativeValue6=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue6.w;
vec4 nativeValue7=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue7.w;
vec4 nativeValue8=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue8.w;
vec4 nativeValue9=sqrt((r0).wwww);r0.w=nativeValue9.w;
vec4 nativeValue10=sourceSat(((r1).zzzz)+((C_cb0[18]).zzzz));r1.z=nativeValue10.z;
vec4 nativeValue11=vec4(dot(((r0).xyzx).xyz,((v0).xyzx).xyz));r1.w=nativeValue11.w;
vec4 nativeValue12=((r1).wwww)+((r1).wwww);r1.w=nativeValue12.w;
vec4 nativeValue13=fma((v0).xyzx,(r1).wwww,-((r0).xyzx));r0.xyz=nativeValue13.xyz;
vec4 nativeValue14=texture(C_t0_s1,((v3).xyxx).xy).xyzw;r2.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r1).yyyy)*((v2).xyzx);r3.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((v1).xyxz,(r1).xxxx,(r3).xyxz);r1.xyw=nativeValue16.xyw;
vec4 nativeValue17=fma((v0).xyxz,(r0).wwww,(r1).xyxw);r1.xyw=nativeValue17.xyw;
vec4 nativeValue18=vec4(dot(((r1).xywx).xyz,((r1).xywx).xyz));r0.w=nativeValue18.w;
vec4 nativeValue19=inversesqrt((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)*((r1).xyxw);r1.xyw=nativeValue20.xyw;
vec4 nativeValue21=texture(C_t1_s2,((v3).xyxx).xy).xyzw;r3.xyz=nativeValue21.xyz;
vec4 nativeValue22=sourceSat((r3).yyyz);r3.yw=nativeValue22.yw;
vec4 nativeValue23=vec4(dot(((C_cb0[0]).xyxx).xy,((v3).xyxx).xy));r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)+((C_cb0[0]).zzzz);r4.x=nativeValue24.x;
vec4 nativeValue25=vec4(dot(((C_cb0[1]).xyxx).xy,((v3).xyxx).xy));r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).wwww)+((C_cb0[1]).zzzz);r4.y=nativeValue26.y;
vec4 nativeValue27=((v5).zzzz)*((C_cb1[5]).wwww);r0.w=nativeValue27.w;
vec4 nativeValue28=fma((r0).wwww,(C_cb0[2]).yyyy,(C_cb0[2]).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=texture(C_t1_s2,((r4).xyxx).xy).xzwy;r2.w=nativeValue29.w;
vec4 nativeValue30=((r2).wwww)+(-((C_cb0[4]).yyyy));r2.w=nativeValue30.w;
vec4 nativeValue31=fma((r2).wwww,(C_cb0[3]).xxxx,(r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)+((C_cb0[5]).zzzz);r0.w=nativeValue32.w;
vec4 nativeValue33=sourceSat(fma((C_cb0[5]).yyyy,abs((r0).wwww),(C_cb0[5]).xxxx));r0.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[7]).xxxx))*0xffffffffu);r2.w=nativeValue34.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue35=dFdxCoarse((v3).xyxx);r4.xy=nativeValue35.xy;
vec4 nativeValue36=vec4(dot(((r4).xyxx).xy,((r4).xyxx).xy));r2.w=nativeValue36.w;
vec4 nativeValue37=sqrt((r2).wwww);r2.w=nativeValue37.w;
vec4 nativeValue38=dFdyCoarse((v3).xyxx);r4.xy=nativeValue38.xy;
vec4 nativeValue39=vec4(dot(((r4).xyxx).xy,((r4).xyxx).xy));r4.x=nativeValue39.x;
vec4 nativeValue40=sqrt((r4).xxxx);r4.x=nativeValue40.x;
vec4 nativeValue41=sourceMax((r2).wwww,(r4).xxxx);r2.w=nativeValue41.w;
vec4 nativeValue42=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r2).wwww);r2.w=nativeValue42.w;
vec4 nativeValue43=log2((r2).wwww);r2.w=nativeValue43.w;
vec4 nativeValue44=floor((r2).wwww);r4.x=nativeValue44.x;
vec4 nativeValue45=exp2((r4).xxxx);r4.x=nativeValue45.x;
vec4 nativeValue46=ceil((r2).wwww);r4.y=nativeValue46.y;
vec4 nativeValue47=exp2((r4).yyyy);r4.y=nativeValue47.y;
vec4 nativeValue48=((r4).xxxx)*((v3).xxyx);r4.xz=nativeValue48.xz;
vec4 nativeValue49=floor((r4).xxzx);r4.xz=nativeValue49.xz;
vec4 nativeValue50=vec4(dot(((r4).xzxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r4.w=nativeValue50.w;
vec4 nativeAngle51=(r4).wwww;
vec4 nativeValue51=sin(nativeAngle51);r4.w=nativeValue51.w;

vec4 nativeValue53=((r4).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r4.w=nativeValue53.w;
vec4 nativeValue54=fma((r4).zzzz,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r4).xxxx);r4.x=nativeValue54.x;
vec4 nativeAngle55=(r4).xxxx;
vec4 nativeValue55=sin(nativeAngle55);r4.x=nativeValue55.x;

vec4 nativeValue57=(abs((r4).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r4.x=nativeValue57.x;
vec4 nativeValue58=((r4).xxxx)*((r4).wwww);r4.x=nativeValue58.x;
vec4 nativeValue59=((r4).yyyy)*((v3).xxyx);r4.yz=nativeValue59.yz;
vec4 nativeValue60=floor((r4).yyzy);r4.yz=nativeValue60.yz;
vec4 nativeValue61=vec4(dot(((r4).yzyy).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r4.w=nativeValue61.w;
vec4 nativeAngle62=(r4).wwww;
vec4 nativeValue62=sin(nativeAngle62);r4.w=nativeValue62.w;

vec4 nativeValue64=((r4).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r4.w=nativeValue64.w;
vec4 nativeValue65=fma((r4).zzzz,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r4).yyyy);r4.y=nativeValue65.y;
vec4 nativeAngle66=(r4).yyyy;
vec4 nativeValue66=sin(nativeAngle66);r4.y=nativeValue66.y;

vec4 nativeValue68=(abs((r4).yyyy))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r4.y=nativeValue68.y;
vec4 nativeValue69=((r4).yyyy)*((r4).wwww);r4.y=nativeValue69.y;
vec4 nativeValue70=fract((r4).xyxx);r4.xy=nativeValue70.xy;
vec4 nativeValue71=fract((r2).wwww);r2.w=nativeValue71.w;
vec4 nativeValue72=(-((r4).xxxx))+((r4).yyyy);r4.y=nativeValue72.y;
vec4 nativeValue73=fma((r2).wwww,(r4).yyyy,(r4).xxxx);r4.x=nativeValue73.x;
vec4 nativeValue74=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.y=nativeValue74.y;
vec4 nativeValue75=sourceMin((r2).wwww,(r4).yyyy);r2.w=nativeValue75.w;
vec4 nativeValue76=((r2).wwww)+((r2).wwww);r4.z=nativeValue76.z;
vec4 nativeValue77=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue77.w;
vec4 nativeValue78=((r4).xxwx)*((r4).xxzx);r4.yz=nativeValue78.yz;
vec4 nativeValue79=((r4).yyyy)/((r4).zzzz);r4.y=nativeValue79.y;
vec4 nativeValue80=fma(-((r2).wwww),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r4).xxxx);r5.x=nativeValue80.x;
vec4 nativeValue81=((r5).xxxx)/((r4).wwww);r5.x=nativeValue81.x;
vec4 nativeValue82=(-((r4).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue82.y;
vec4 nativeValue83=((r5).yyyy)*((r5).yyyy);r5.y=nativeValue83.y;
vec4 nativeValue84=((r5).yyyy)/((r4).zzzz);r4.z=nativeValue84.z;
vec4 nativeValue85=(-((r4).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue85.z;
vec4 nativeValue86=uintBitsToFloat(uvec4(lessThan((r4).xxxx,(r4).wwww))*0xffffffffu);r4.w=nativeValue86.w;
vec4 nativeValue87=uintBitsToFloat(uvec4(lessThan((r4).xxxx,(r2).wwww))*0xffffffffu);r2.w=nativeValue87.w;
vec4 nativeValue88=mix((r5).xxxx,(r4).yyyy,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r2.w=nativeValue88.w;
vec4 nativeValue89=mix((r4).zzzz,(r2).wwww,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r2.w=nativeValue89.w;
vec4 nativeValue90=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[6]).xxxx))*0xffffffffu);r4.x=nativeValue90.x;
vec4 nativeValue91=((C_cb0[6]).xxxx)+((C_cb0[6]).xxxx);r4.y=nativeValue91.y;
vec4 nativeValue92=fma((r2).wwww,-((r4).yyyy),(r4).yyyy);r4.y=nativeValue92.y;
vec4 nativeValue93=fma((C_cb0[6]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r4.z=nativeValue93.z;
vec4 nativeValue94=fma((r2).wwww,(r4).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue94.w;
vec4 nativeValue95=mix((r2).wwww,(r4).yyyy,notEqual(floatBitsToUint((r4).xxxx),uvec4(0u)));r2.w=nativeValue95.w;
}else{
vec4 nativeValue96=(C_cb0[6]).xxxx;r2.w=nativeValue96.w;
}
vec4 nativeValue97=((r0).wwww)+(-((r2).wwww));r0.w=nativeValue97.w;
vec4 nativeValue98=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue98.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue99=((r3).xxxx)*((r3).zzzz);r0.w=nativeValue99.w;
vec4 nativeValue100=vec4(textureQueryLod(C_t2_s3,((r0).xyzx).xyz).x);r2.w=nativeValue100.w;
vec4 nativeValue101=sourceMax((r2).wwww,(C_cb0[14]).xxxx);r2.w=nativeValue101.w;
vec4 nativeValue102=textureLod(C_t2_s3,((r0).xyzx).xyz,((r2).wwww).x).xyzw;r0.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r0).xyzx)*((r0).wwww);r0.xyz=nativeValue103.xyz;
vec4 nativeValue104=((v3).yyyy)+((C_cb0[15]).zzzz);r0.w=nativeValue104.w;
vec4 nativeValue105=sourceSat(fma((C_cb0[15]).yyyy,abs((r0).wwww),(C_cb0[15]).xxxx));r0.w=nativeValue105.w;
vec4 nativeValue106=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r0).xyzx)*((C_cb0[16]).xxxx);r0.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r0).xyzx)*((C_cb0[17]).xyzx);r4.xyz=nativeValue108.xyz;
vec4 nativeValue109=sourceMax((r4).zzzz,(r4).yyyy);r0.w=nativeValue109.w;
vec4 nativeValue110=sourceMax((r0).wwww,(r4).xxxx);r0.w=nativeValue110.w;
vec4 nativeValue111=fma((r0).xyzx,(C_cb0[17]).xyzx,(r2).xyzx);r0.xyz=nativeValue111.xyz;
vec4 nativeValue112=sourceMax((r0).zzzz,(r0).yyyy);r0.y=nativeValue112.y;
vec4 nativeValue113=sourceMax((r0).yyyy,(r0).xxxx);r0.x=nativeValue113.x;
vec4 nativeValue114=sourceSat(((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.x=nativeValue114.x;
vec4 nativeValue115=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue115.x;
vec4 nativeValue116=fma((r2).xyzx,(r0).xxxx,(r4).xyzx);r0.xyz=nativeValue116.xyz;
vec4 nativeValue117=sourceMax((r0).zzzz,(r0).yyyy);r2.x=nativeValue117.x;
vec4 nativeValue118=sourceMax((r0).xxxx,(r2).xxxx);r2.x=nativeValue118.x;
vec4 nativeValue119=sourceMax((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue119.x;
vec4 nativeValue120=((r0).xyzx)/((r2).xxxx);o0.xyz=nativeValue120.xyz;
vec4 nativeValue121=sourceMin((r1).zzzz,(r3).yyyy);r0.x=nativeValue121.x;
vec4 nativeValue122=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.x=nativeValue122.x;
vec4 nativeValue123=sourceSat(fma((r1).xywx,(r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue123.xyz;
vec4 nativeValue124=((r0).wwww)+(uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.x=nativeValue124.x;
vec4 nativeValue125=log2((r0).xxxx);r0.x=nativeValue125.x;
vec4 nativeValue126=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.x=nativeValue126.x;
vec4 nativeValue127=((r3).wwww)+((r0).xxxx);r0.x=nativeValue127.x;
vec4 nativeValue128=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o2.y=nativeValue128.y;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue129.w;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue130.w;
vec4 nativeValue131=(r3).xxxx;o2.x=nativeValue131.x;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.z=nativeValue132.z;
vec4 nativeValue133=(v0).wwww;o2.w=nativeValue133.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyzw=(Native_TEXCOORD1).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyz=(Native_TEXCOORD5).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
