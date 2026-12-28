#version 430
uniform vec4 C_cb0[120];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v10).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v10).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40400000u,0x40800000u,0x40e00000u,0x3f800000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue12.x;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r2.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=uintBitsToFloat(sourceFtou((r0).wwww));r1.y=nativeValue14.y;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;o3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;o7.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;o4.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x41000000u,0x40000000u,0x41100000u,0x40c00000u)));r3.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r3).xyzw));r3.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r3).xxxx)).xyzw;r4.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r3).yyyy)).xyzw;o5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=sourceLoad_t2(floatBitsToUint((r3).zzzz)).yzwx;r0.w=nativeValue22.w;
vec4 nativeValue23=sourceLoad_t2(floatBitsToUint((r3).wwww)).wxyz;r1.yzw=nativeValue23.yzw;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue25.y;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue26.y;
vec4 nativeValue27=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue27.y;
vec4 nativeValue28=((r2).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((C_cb1[0]).xyzx,(r2).xxxx,(r3).xyzx);r3.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((C_cb1[2]).xyzx,(r2).zzzz,(r3).xyzx);r3.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[115]).xxxx))*0xffffffffu);r3.w=nativeValue32.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r3.w=nativeValue33.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)))+((C_cb0[37]).xxxx);r3.w=nativeValue34.w;
vec4 nativeValue35=uintBitsToFloat(sourceFtou((r3).wwww));r3.w=nativeValue35.w;
vec4 nativeValue36=sourceLoad_t2(floatBitsToUint((r3).wwww)).xyzw;r5.xyz=nativeValue36.xyz;
}else{
vec4 nativeValue37=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[115]).xxxx);r3.w=nativeValue37.w;
vec4 nativeValue38=((r0).xxxx)+(-((r3).wwww));r0.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue39.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue40.x;
vec4 nativeValue41=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue44.x;
vec4 nativeValue45=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue46.xyz;
}else{
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue47.x;
vec4 nativeValue48=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue48.x;
vec4 nativeValue49=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue51.x;
vec4 nativeValue52=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue52.xyz;
}
}
}else{
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue53.xyz;
}
vec4 nativeValue54=((r5).yyyy)*((C_cb1[1]).zxyz);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb1[0]).zxyz,(r5).xxxx,(r2).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((C_cb1[2]).zxyz,(r5).zzzz,(r2).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r2).xyzx)+((C_cb1[3]).zxyz);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=(-((r3).zxyz))+((r2).xyzx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue59.x;
vec4 nativeValue60=sqrt((r0).xxxx);r0.x=nativeValue60.x;
vec4 nativeValue61=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue61.x;
vec4 nativeValue62=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r2).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue63.x;
vec4 nativeValue64=inversesqrt((r0).xxxx);r0.x=nativeValue64.x;
vec4 nativeValue65=((r0).xxxx)*((r2).yzxy);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=(-((r3).xyzx))+((C_cb12[7]).xyzx);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r2).xyzx)*((r6).yzxy);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r2).zxyz,(r6).zxyz,-((r7).xyzx));r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue69.x;
vec4 nativeValue70=inversesqrt((r0).xxxx);r0.x=nativeValue70.x;
vec4 nativeValue71=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r4).yyyy)*((r2).xyzx);r2.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue73.x;
vec4 nativeValue74=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue74.x;
vec4 nativeValue75=mix((r2).xyzx,-((r2).xyzx),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r2).xyzx)+((r3).xyzx);r2.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r5).xyzx).xyz,((r6).xyzx).xyz));r0.x=nativeValue77.x;
vec4 nativeValue78=fma(-((r0).xxxx),(r5).xyzx,(r6).xyzx);r3.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue79.x;
vec4 nativeValue80=inversesqrt((r0).xxxx);r0.x=nativeValue80.x;
vec4 nativeValue81=((r0).xxxx)*((r3).xyzx);o1.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.x=nativeValue82.x;
vec4 nativeValue83=inversesqrt((r0).xxxx);r0.y=nativeValue83.y;
vec4 nativeValue84=((r0).yyyy)*((r6).xyzx);r3.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r3).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue85.y;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[108]).xxxx);r3.x=nativeValue86.x;
vec4 nativeValue87=((C_cb0[108]).xxxx)+((C_cb0[109]).xxxx);r3.y=nativeValue87.y;
vec4 nativeValue88=((r3).yyyy)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r3.y=nativeValue88.y;
vec4 nativeAngle89=(r3).xyxx;

vec4 nativeValue90=cos(nativeAngle89);r3.xy=nativeValue90.xy;
vec4 nativeValue91=(abs((r0).yyyy))+(-((r3).xxxx));r0.y=nativeValue91.y;
vec4 nativeValue92=(-((r3).xxxx))+((r3).yyyy);r3.x=nativeValue92.x;
vec4 nativeValue93=sourceSat(((r0).yyyy)/((r3).xxxx));r0.y=nativeValue93.y;
vec4 nativeValue94=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue94.y;
vec4 nativeValue95=((r2).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((C_cb12[0]).xyzw,(r2).xxxx,(r3).xyzw);r3.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=fma((C_cb12[2]).xyzw,(r2).zzzz,(r3).xyzw);r3.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=((r3).xyzw)+((C_cb12[3]).xyzw);r3.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=sqrt((r0).xxxx);r0.x=nativeValue99.x;
vec4 nativeValue100=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u)),uintBitsToFloat(uvec4(0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u)));r0.z=nativeValue100.z;
vec4 nativeValue101=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue101.x;
vec4 nativeValue102=sourceSat(sourceMin((r0).xxxx,(r0).zzzz));r0.x=nativeValue102.x;
vec4 nativeValue103=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue103.x;
vec4 nativeValue104=((r0).xxxx)*((C_cb0[119]).xxxx);r0.x=nativeValue104.x;
vec4 nativeValue105=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r2).wwww))*0xffffffffu);r0.y=nativeValue105.y;
vec4 nativeValue106=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue106.z;
vec4 nativeValue107=(-((r2).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue107.xyz;
vec4 nativeValue108=(r3).wwww;o0.w=nativeValue108.w;
vec4 nativeValue109=(r1).xxxx;o0.x=nativeValue109.x;
vec4 nativeValue110=(r1).yzwx;o6.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.xzw=nativeValue111.xzw;
vec4 nativeValue112=(r4).xxxx;o8.y=nativeValue112.y;
vec4 nativeValue113=(r4).yzwy;o9.xyz=nativeValue113.xyz;
vec4 nativeValue114=(r0).wwww;o9.w=nativeValue114.w;
vec4 nativeValue115=(r3).xyzw;o10.xyzw=nativeValue115.xyzw;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD8;
out vec4 Native_TEXCOORD9;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;v10.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;gl_Position=vec4(o10.x,-o10.y,2.0*o10.z-o10.w,o10.w);}
