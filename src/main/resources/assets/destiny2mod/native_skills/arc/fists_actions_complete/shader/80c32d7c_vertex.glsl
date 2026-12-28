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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40800000u,0x3f800000u,0x40000000u,0x40a00000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xywz;r2.xyz=nativeValue12.xyz;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r0).wwww));r1.x=nativeValue13.x;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r3.x=nativeValue14.x;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r4.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).wxyz;r1.x=nativeValue16.x;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r5.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x40c00000u,0x40400000u,0x00000000u)));r1.yz=nativeValue18.yz;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r1).yyzy));r1.yz=nativeValue19.yz;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r1).yyyy)).yzwx;r0.w=nativeValue20.w;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r1).zzzz)).wxyz;r1.yzw=nativeValue21.yzw;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue25.y;
vec4 nativeValue26=((r4).yyyy)*((C_cb1[1]).xyzx);r6.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[0]).xyzx,(r4).xxxx,(r6).xyzx);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb1[2]).xyzx,(r4).zzzz,(r6).xyzx);r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r6).xyzx)+((C_cb1[3]).xyzx);r6.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[116]).xxxx))*0xffffffffu);r2.w=nativeValue30.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r2.w=nativeValue31.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r2.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(sourceFtou((r2).wwww));r2.w=nativeValue33.w;
vec4 nativeValue34=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r7.xyz=nativeValue34.xyz;
}else{
vec4 nativeValue35=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[116]).xxxx);r2.w=nativeValue35.w;
vec4 nativeValue36=((r0).xxxx)+(-((r2).wwww));r0.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue37.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue38.x;
vec4 nativeValue39=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue39.x;
vec4 nativeValue40=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue41.x;
vec4 nativeValue42=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue42.x;
vec4 nativeValue43=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r4).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue44.xyz;
}else{
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue45.x;
vec4 nativeValue46=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue46.x;
vec4 nativeValue47=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue48.x;
vec4 nativeValue49=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue49.x;
vec4 nativeValue50=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue50.xyz;
}
}
}else{
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyz=nativeValue51.xyz;
}
vec4 nativeValue52=((r7).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((C_cb1[0]).xyzx,(r7).xxxx,(r4).xyzx);r4.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb1[2]).xyzx,(r7).zzzz,(r4).xyzx);r4.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue55.xyz;
vec4 nativeValue56=(-((r6).xyzx))+((r4).xyzx);r4.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.x=nativeValue57.x;
vec4 nativeValue58=sqrt((r0).xxxx);r0.x=nativeValue58.x;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue59.x;
vec4 nativeValue60=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r4).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.x=nativeValue61.x;
vec4 nativeValue62=inversesqrt((r0).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=((r0).xxxx)*((r4).xyzx);r4.xyz=nativeValue63.xyz;
vec4 nativeValue64=(-((r6).xyzx))+((C_cb12[7]).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeAngle65=(r2).xyxx;

vec4 nativeValue66=cos(nativeAngle65);r0.xy=nativeValue66.xy;
vec4 nativeValue67=((r0).yyyy)*((r0).xxxx);r8.x=nativeValue67.x;
vec4 nativeAngle68=(r2).xxxx;
vec4 nativeValue68=sin(nativeAngle68);r0.x=nativeValue68.x;

vec4 nativeValue70=((r0).yyyy)*((r0).xxxx);r8.y=nativeValue70.y;
vec4 nativeAngle71=-((r2).yyyy);
vec4 nativeValue71=sin(nativeAngle71);r8.z=nativeValue71.z;

vec4 nativeValue73=((r5).yyyy)*((r8).xyxz);r2.xyw=nativeValue73.xyw;
vec4 nativeValue74=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue74.x;
vec4 nativeValue75=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue75.x;
vec4 nativeValue76=mix((r2).xyxw,-((r2).xyxw),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyw=nativeValue76.xyw;
vec4 nativeValue77=((r2).xyxw)+((r6).xyxz);r2.xyw=nativeValue77.xyw;
vec4 nativeValue78=vec4(dot(((r4).xyzx).xyz,((r7).xyzx).xyz));r0.x=nativeValue78.x;
vec4 nativeValue79=fma(-((r0).xxxx),(r4).xyzx,(r7).xyzx);r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.x=nativeValue80.x;
vec4 nativeValue81=inversesqrt((r0).xxxx);r0.x=nativeValue81.x;
vec4 nativeValue82=((r0).xxxx)*((r6).xyzx);o1.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.x=nativeValue83.x;
vec4 nativeValue84=inversesqrt((r0).xxxx);r0.y=nativeValue84.y;
vec4 nativeValue85=((r0).yyyy)*((r7).xyzx);r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((r6).xyzx).xyz,((r4).xyzx).xyz));r0.y=nativeValue86.y;
vec4 nativeValue87=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[109]).xxxx);r3.z=nativeValue87.z;
vec4 nativeValue88=((C_cb0[109]).xxxx)+((C_cb0[110]).xxxx);r3.w=nativeValue88.w;
vec4 nativeValue89=((r3).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r3.w=nativeValue89.w;
vec4 nativeAngle90=(r3).zzzw;

vec4 nativeValue91=cos(nativeAngle90);r3.zw=nativeValue91.zw;
vec4 nativeValue92=(abs((r0).yyyy))+(-((r3).zzzz));r0.y=nativeValue92.y;
vec4 nativeValue93=(-((r3).zzzz))+((r3).wwww);r3.z=nativeValue93.z;
vec4 nativeValue94=sourceSat(((r0).yyyy)/((r3).zzzz));r0.y=nativeValue94.y;
vec4 nativeValue95=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r3.y=nativeValue95.y;
vec4 nativeValue96=((r3).xyxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue96.xy;
vec4 nativeValue97=((r2).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma((C_cb12[0]).xyzw,(r2).xxxx,(r6).xyzw);r6.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=fma((C_cb12[2]).xyzw,(r2).wwww,(r6).xyzw);r6.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=((r6).xyzw)+((C_cb12[3]).xyzw);r6.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=sqrt((r0).xxxx);r0.x=nativeValue101.x;
vec4 nativeValue102=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue102.z;
vec4 nativeValue103=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue103.x;
vec4 nativeValue104=sourceSat(sourceMin((r0).xxxx,(r0).zzzz));r0.x=nativeValue104.x;
vec4 nativeValue105=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue105.x;
vec4 nativeValue106=((r0).xxxx)*((C_cb0[128]).xxxx);r0.x=nativeValue106.x;
vec4 nativeValue107=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r1).xxxx))*0xffffffffu);r0.y=nativeValue107.y;
vec4 nativeValue108=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue108.z;
vec4 nativeValue109=(-((r2).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue109.xyz;
vec4 nativeValue110=(r6).wwww;o0.w=nativeValue110.w;
vec4 nativeValue111=(r1).yzwy;o3.xyz=nativeValue111.xyz;
vec4 nativeValue112=(r3).xxxx;o3.w=nativeValue112.w;
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.xy=nativeValue113.xy;
vec4 nativeValue114=(r4).wwww;o4.z=nativeValue114.z;
vec4 nativeValue115=(r2).zzzz;o4.w=nativeValue115.w;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.x=nativeValue116.x;
vec4 nativeValue117=(r5).xxyz;o5.yzw=nativeValue117.yzw;
vec4 nativeValue118=(r6).xyzw;o7.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=(r5).wwww;o6.x=nativeValue119.x;
vec4 nativeValue120=(r0).wwww;o6.y=nativeValue120.y;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v7.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xy=o6.xy;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
