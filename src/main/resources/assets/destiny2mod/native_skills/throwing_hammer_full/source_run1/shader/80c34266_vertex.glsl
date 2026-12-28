#version 430
uniform vec4 C_cb0[129];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v8).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000003u)))&uvec4(31u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v8).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x40800000u,0x40a00000u)));r1.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue11.x;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r3.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=uintBitsToFloat(sourceFtou((r0).wwww));r1.y=nativeValue14.y;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;o3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;o5.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x40c00000u,0x40e00000u,0x00000000u)));r1.yz=nativeValue17.yz;
vec4 nativeValue18=uintBitsToFloat(sourceFtou((r1).yyzy));r1.yz=nativeValue18.yz;
vec4 nativeValue19=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r4.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r1).zzzz)).yzwx;r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue24.y;
vec4 nativeValue25=((r2).yyyy)*((C_cb1[1]).xxyz);r1.yzw=nativeValue25.yzw;
vec4 nativeValue26=fma((C_cb1[0]).xxyz,(r2).xxxx,(r1).yyzw);r1.yzw=nativeValue26.yzw;
vec4 nativeValue27=fma((C_cb1[2]).xxyz,(r2).zzzz,(r1).yyzw);r1.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r1).yyzw)+((C_cb1[3]).xxyz);r1.yzw=nativeValue28.yzw;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[116]).xxxx))*0xffffffffu);r5.x=nativeValue29.x;
if(floatBitsToUint((r5).xxxx).x!=0u){
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r5.x=nativeValue30.x;
if(floatBitsToUint((r5).xxxx).x!=0u){
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)))+((C_cb0[37]).xxxx);r5.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(sourceFtou((r5).xxxx));r5.x=nativeValue32.x;
vec4 nativeValue33=sourceLoad_t2(floatBitsToUint((r5).xxxx)).xyzw;r5.xyz=nativeValue33.xyz;
}else{
vec4 nativeValue34=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[116]).xxxx);r5.w=nativeValue34.w;
vec4 nativeValue35=((r0).xxxx)+(-((r5).wwww));r0.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue36.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue37.x;
vec4 nativeValue38=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue38.x;
vec4 nativeValue39=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue41.x;
vec4 nativeValue42=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue43.xyz;
}else{
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue44.x;
vec4 nativeValue45=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue45.x;
vec4 nativeValue46=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue48.x;
vec4 nativeValue49=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue49.xyz;
}
}
}else{
vec4 nativeValue50=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue50.xyz;
}
vec4 nativeValue51=((r5).yyyy)*((C_cb1[1]).zxyz);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((C_cb1[0]).zxyz,(r5).xxxx,(r2).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((C_cb1[2]).zxyz,(r5).zzzz,(r2).xyzx);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r2).xyzx)+((C_cb1[3]).zxyz);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=(-((r1).wyzw))+((r2).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue56.x;
vec4 nativeValue57=sqrt((r0).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue58.x;
vec4 nativeValue59=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r2).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue60.x;
vec4 nativeValue61=inversesqrt((r0).xxxx);r0.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)*((r2).yzxy);r5.xyz=nativeValue62.xyz;
vec4 nativeValue63=(-((r1).yzwy))+((C_cb12[7]).xyzx);r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r2).xyzx)*((r6).yzxy);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r2).zxyz,(r6).zxyz,-((r7).xyzx));r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue66.x;
vec4 nativeValue67=inversesqrt((r0).xxxx);r0.x=nativeValue67.x;
vec4 nativeValue68=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r4).yyyy)*((r2).xyzx);r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue70.x;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue71.x;
vec4 nativeValue72=mix((r2).xyzx,-((r2).xyzx),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r1).yyzw)+((r2).xxyz);r1.yzw=nativeValue73.yzw;
vec4 nativeValue74=vec4(dot(((r5).xyzx).xyz,((r6).xyzx).xyz));r0.x=nativeValue74.x;
vec4 nativeValue75=fma(-((r0).xxxx),(r5).xyzx,(r6).xyzx);r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue76.x;
vec4 nativeValue77=inversesqrt((r0).xxxx);r0.x=nativeValue77.x;
vec4 nativeValue78=((r0).xxxx)*((r2).xyzx);o1.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.x=nativeValue79.x;
vec4 nativeValue80=inversesqrt((r0).xxxx);r0.y=nativeValue80.y;
vec4 nativeValue81=((r0).yyyy)*((r6).xyzx);r2.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((r2).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue82.y;
vec4 nativeValue83=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[109]).xxxx);r2.x=nativeValue83.x;
vec4 nativeValue84=((C_cb0[109]).xxxx)+((C_cb0[110]).xxxx);r2.y=nativeValue84.y;
vec4 nativeValue85=((r2).yyyy)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r2.y=nativeValue85.y;
vec4 nativeAngle86=(r2).xyxx;

vec4 nativeValue87=cos(nativeAngle86);r2.xy=nativeValue87.xy;
vec4 nativeValue88=(abs((r0).yyyy))+(-((r2).xxxx));r0.y=nativeValue88.y;
vec4 nativeValue89=(-((r2).xxxx))+((r2).yyyy);r2.x=nativeValue89.x;
vec4 nativeValue90=sourceSat(((r0).yyyy)/((r2).xxxx));r0.y=nativeValue90.y;
vec4 nativeValue91=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue91.y;
vec4 nativeValue92=((r1).zzzz)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=fma((C_cb12[0]).xyzw,(r1).yyyy,(r5).xyzw);r5.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=fma((C_cb12[2]).xyzw,(r1).wwww,(r5).xyzw);r5.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=sqrt((r0).xxxx);r0.x=nativeValue96.x;
vec4 nativeValue97=((r3).wwww)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.z=nativeValue97.z;
vec4 nativeValue98=fract((r0).zzzz);r0.z=nativeValue98.z;
vec4 nativeValue99=((r0).zzzz)*((C_cb0[98]).xxxx);r2.x=nativeValue99.x;
vec4 nativeValue100=fma(-((r2).xxxx),(C_cb0[108]).xxxx,(C_cb0[108]).yyyy);r2.x=nativeValue100.x;
vec4 nativeValue101=sourceSat(fma((r0).xxxx,(C_cb0[108]).xxxx,(r2).xxxx));r0.x=nativeValue101.x;
vec4 nativeValue102=(-((r0).zzzz))+((C_cb0[104]).xxxx);r0.z=nativeValue102.z;
vec4 nativeValue103=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue103.z;
vec4 nativeValue104=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.z=nativeValue104.z;
vec4 nativeValue105=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue105.x;
vec4 nativeValue106=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue106.x;
vec4 nativeValue107=((r0).xxxx)*((C_cb0[9]).yyyy);r0.x=nativeValue107.x;
vec4 nativeValue108=((r0).xxxx)*((C_cb0[128]).xxxx);r0.x=nativeValue108.x;
vec4 nativeValue109=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r2).wwww))*0xffffffffu);r0.y=nativeValue109.y;
vec4 nativeValue110=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue110.z;
vec4 nativeValue111=(-((r1).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue111.xyz;
vec4 nativeValue112=(r5).wwww;o0.w=nativeValue112.w;
vec4 nativeValue113=(r1).xxxx;o0.x=nativeValue113.x;
vec4 nativeValue114=(r3).xyzx;o4.xyz=nativeValue114.xyz;
vec4 nativeValue115=(r1).xxxx;o4.w=nativeValue115.w;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.x=nativeValue116.x;
vec4 nativeValue117=(r4).xxyz;o6.yzw=nativeValue117.yzw;
vec4 nativeValue118=(r5).xyzw;o8.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=(r4).wwww;o7.x=nativeValue119.x;
vec4 nativeValue120=(r0).wwww;o7.y=nativeValue120.y;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;v8.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0,o1,o2,o3,o4,o5,o6,o7,o8);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xy=o7.xy;gl_Position=vec4(o8.x,-o8.y,2.0*o8.z-o8.w,o8.w);}
