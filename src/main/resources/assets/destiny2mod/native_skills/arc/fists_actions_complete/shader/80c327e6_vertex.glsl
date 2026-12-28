#version 430
uniform vec4 C_cb0[126];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v7).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v7).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40400000u,0x40000000u,0x40800000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue12.x;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xwyz;r1.y=nativeValue13.y;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r2.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat(sourceFtou((r0).wwww));r1.z=nativeValue15.z;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;o3.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).zwxy;r1.zw=nativeValue17.zw;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x40a00000u,0x40c00000u,0x00000000u,0x00000000u)));r3.xy=nativeValue18.xy;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r3).xyxx));r3.xy=nativeValue19.xy;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r3).xxxx)).xyzw;r4.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r3).yyyy)).yzwx;r0.w=nativeValue21.w;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue25.y;
vec4 nativeValue26=((r2).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[0]).xyzx,(r2).xxxx,(r3).xyzx);r3.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb1[2]).xyzx,(r2).zzzz,(r3).xyzx);r3.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[114]).xxxx))*0xffffffffu);r2.w=nativeValue30.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r2.w=nativeValue31.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)))+((C_cb0[37]).xxxx);r2.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(sourceFtou((r2).wwww));r2.w=nativeValue33.w;
vec4 nativeValue34=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r5.xyz=nativeValue34.xyz;
}else{
vec4 nativeValue35=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[114]).xxxx);r2.w=nativeValue35.w;
vec4 nativeValue36=((r0).xxxx)+(-((r2).wwww));r0.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue37.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue38.x;
vec4 nativeValue39=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue39.x;
vec4 nativeValue40=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue41.x;
vec4 nativeValue42=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue42.x;
vec4 nativeValue43=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue44.xyz;
}else{
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue45.x;
vec4 nativeValue46=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue46.x;
vec4 nativeValue47=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue48.x;
vec4 nativeValue49=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue49.x;
vec4 nativeValue50=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue50.xyz;
}
}
}else{
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue51.xyz;
}
vec4 nativeValue52=((r5).yyyy)*((C_cb1[1]).zxyz);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((C_cb1[0]).zxyz,(r5).xxxx,(r2).xyzx);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb1[2]).zxyz,(r5).zzzz,(r2).xyzx);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r2).xyzx)+((C_cb1[3]).zxyz);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=(-((r3).zxyz))+((r2).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue57.x;
vec4 nativeValue58=sqrt((r0).xxxx);r0.x=nativeValue58.x;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue59.x;
vec4 nativeValue60=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r2).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue61.x;
vec4 nativeValue62=inversesqrt((r0).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=((r0).xxxx)*((r2).yzxy);r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=(-((r3).xyzx))+((C_cb12[7]).xyzx);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r2).xyzx)*((r6).yzxy);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r2).zxyz,(r6).zxyz,-((r7).xyzx));r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue67.x;
vec4 nativeValue68=inversesqrt((r0).xxxx);r0.x=nativeValue68.x;
vec4 nativeValue69=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r4).zzzz)*((r2).xyzx);r2.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue71.x;
vec4 nativeValue72=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue72.x;
vec4 nativeValue73=mix((r2).xyzx,-((r2).xyzx),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r2).xyzx)+((r3).xyzx);r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((r5).xyzx).xyz,((r6).xyzx).xyz));r0.x=nativeValue75.x;
vec4 nativeValue76=fma(-((r0).xxxx),(r5).xyzx,(r6).xyzx);r3.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue77.x;
vec4 nativeValue78=inversesqrt((r0).xxxx);r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).xxxx)*((r3).xyzx);o1.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.x=nativeValue80.x;
vec4 nativeValue81=inversesqrt((r0).xxxx);r0.y=nativeValue81.y;
vec4 nativeValue82=((r0).yyyy)*((r6).xyzx);r3.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r3).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue83.y;
vec4 nativeValue84=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[107]).xxxx);r2.w=nativeValue84.w;
vec4 nativeAngle85=(r2).wwww;

vec4 nativeValue86=cos(nativeAngle85);r2.w=nativeValue86.w;
vec4 nativeValue87=((C_cb0[107]).xxxx)+((C_cb0[108]).xxxx);r3.x=nativeValue87.x;
vec4 nativeValue88=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r3.x=nativeValue88.x;
vec4 nativeAngle89=(r3).xxxx;

vec4 nativeValue90=cos(nativeAngle89);r3.x=nativeValue90.x;
vec4 nativeValue91=(abs((r0).yyyy))+(-((r2).wwww));r0.y=nativeValue91.y;
vec4 nativeValue92=(-((r2).wwww))+((r3).xxxx);r2.w=nativeValue92.w;
vec4 nativeValue93=sourceSat(((r0).yyyy)/((r2).wwww));r0.y=nativeValue93.y;
vec4 nativeValue94=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue94.y;
vec4 nativeValue95=((r2).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((C_cb12[0]).xyzw,(r2).xxxx,(r3).xyzw);r3.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=fma((C_cb12[2]).xyzw,(r2).zzzz,(r3).xyzw);r3.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=((r3).xyzw)+((C_cb12[3]).xyzw);r3.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=sqrt((r0).xxxx);r0.x=nativeValue99.x;
vec4 nativeValue100=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue100.z;
vec4 nativeValue101=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue101.x;
vec4 nativeValue102=sourceSat(sourceMin((r0).xxxx,(r0).zzzz));r0.x=nativeValue102.x;
vec4 nativeValue103=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue103.x;
vec4 nativeValue104=((r0).xxxx)*((C_cb0[10]).wwww);r0.x=nativeValue104.x;
vec4 nativeValue105=((r0).xxxx)*((C_cb0[125]).xxxx);r0.x=nativeValue105.x;
vec4 nativeValue106=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r1).yyyy))*0xffffffffu);r0.y=nativeValue106.y;
vec4 nativeValue107=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue107.z;
vec4 nativeValue108=(-((r2).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue108.xyz;
vec4 nativeValue109=(r3).wwww;o0.w=nativeValue109.w;
vec4 nativeValue110=(r1).xxxx;o0.x=nativeValue110.x;
vec4 nativeValue111=(r0).wwww;o1.w=nativeValue111.w;
vec4 nativeValue112=(r1).zwxz;o4.xyz=nativeValue112.xyz;
vec4 nativeValue113=(r4).xxxx;o4.w=nativeValue113.w;
vec4 nativeValue114=(r4).yyzw;o5.xzw=nativeValue114.xzw;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.y=nativeValue115.y;
vec4 nativeValue116=(r3).xyzw;o6.xyzw=nativeValue116.xyzw;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v7.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD6.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
