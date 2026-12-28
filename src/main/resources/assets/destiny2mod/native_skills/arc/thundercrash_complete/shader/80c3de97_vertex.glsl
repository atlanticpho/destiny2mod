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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v6).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v6).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u))));r0.w=nativeValue7.w;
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
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue19.w;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r0).wwww)).wxyz;r1.yzw=nativeValue20.yzw;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue24.y;
vec4 nativeValue25=((r4).yyyy)*((C_cb1[1]).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb1[0]).xyzx,(r4).xxxx,(r6).xyzx);r6.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[2]).xyzx,(r4).zzzz,(r6).xyzx);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r6).xyzx)+((C_cb1[3]).xyzx);r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[116]).xxxx))*0xffffffffu);r0.w=nativeValue29.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue30.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue32.w;
vec4 nativeValue33=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r7.xyz=nativeValue33.xyz;
}else{
vec4 nativeValue34=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[116]).xxxx);r0.w=nativeValue34.w;
vec4 nativeValue35=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue36.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue37.x;
vec4 nativeValue38=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue38.x;
vec4 nativeValue39=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue41.x;
vec4 nativeValue42=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r4).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue43.xyz;
}else{
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue44.x;
vec4 nativeValue45=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue45.x;
vec4 nativeValue46=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue48.x;
vec4 nativeValue49=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue49.xyz;
}
}
}else{
vec4 nativeValue50=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyz=nativeValue50.xyz;
}
vec4 nativeValue51=((r7).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=fma((C_cb1[0]).xyxz,(r7).xxxx,(r0).xyxw);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=fma((C_cb1[2]).xyxz,(r7).zzzz,(r0).xyxw);r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue54.xyw;
vec4 nativeValue55=(-((r6).xyxz))+((r0).xyxw);r0.xyw=nativeValue55.xyw;
vec4 nativeValue56=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.w=nativeValue56.w;
vec4 nativeValue57=sqrt((r2).wwww);r2.w=nativeValue57.w;
vec4 nativeValue58=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r2).wwww))*0xffffffffu);r2.w=nativeValue58.w;
vec4 nativeValue59=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r0.xyw=nativeValue59.xyw;
vec4 nativeValue60=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.w=nativeValue60.w;
vec4 nativeValue61=inversesqrt((r2).wwww);r2.w=nativeValue61.w;
vec4 nativeValue62=((r0).xyxw)*((r2).wwww);r0.xyw=nativeValue62.xyw;
vec4 nativeValue63=(-((r6).xyzx))+((C_cb12[7]).xyzx);r4.xyz=nativeValue63.xyz;
vec4 nativeAngle64=(r2).xxxy;

vec4 nativeValue65=cos(nativeAngle64);r3.zw=nativeValue65.zw;
vec4 nativeValue66=((r3).wwww)*((r3).zzzz);r7.x=nativeValue66.x;
vec4 nativeAngle67=(r2).xxxx;
vec4 nativeValue67=sin(nativeAngle67);r2.x=nativeValue67.x;

vec4 nativeValue69=((r3).wwww)*((r2).xxxx);r7.y=nativeValue69.y;
vec4 nativeAngle70=-((r2).yyyy);
vec4 nativeValue70=sin(nativeAngle70);r7.z=nativeValue70.z;

vec4 nativeValue72=((r5).xxxx)*((r7).xyxz);r2.xyw=nativeValue72.xyw;
vec4 nativeValue73=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r3.z=nativeValue73.z;
vec4 nativeValue74=uintBitsToFloat(uvec4(lessThan((r3).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r3.z=nativeValue74.z;
vec4 nativeValue75=mix((r2).xyxw,-((r2).xyxw),notEqual(floatBitsToUint((r3).zzzz),uvec4(0u)));r2.xyw=nativeValue75.xyw;
vec4 nativeValue76=((r2).xyxw)+((r6).xyxz);r2.xyw=nativeValue76.xyw;
vec4 nativeValue77=vec4(dot(((r0).xywx).xyz,((r4).xyzx).xyz));r3.z=nativeValue77.z;
vec4 nativeValue78=fma(-((r3).zzzz),(r0).xywx,(r4).xyzx);r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.z=nativeValue79.z;
vec4 nativeValue80=inversesqrt((r3).zzzz);r3.z=nativeValue80.z;
vec4 nativeValue81=((r3).zzzz)*((r6).xyzx);o1.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r3.z=nativeValue82.z;
vec4 nativeValue83=inversesqrt((r3).zzzz);r3.w=nativeValue83.w;
vec4 nativeValue84=((r3).wwww)*((r4).xyzx);r4.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r4).xyzx).xyz,((r0).xywx).xyz));r0.x=nativeValue85.x;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[109]).xxxx);r0.y=nativeValue86.y;
vec4 nativeValue87=((C_cb0[109]).xxxx)+((C_cb0[110]).xxxx);r0.w=nativeValue87.w;
vec4 nativeValue88=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r0.w=nativeValue88.w;
vec4 nativeAngle89=(r0).yyyw;

vec4 nativeValue90=cos(nativeAngle89);r0.yw=nativeValue90.yw;
vec4 nativeValue91=(-((r0).yyyy))+(abs((r0).xxxx));r0.x=nativeValue91.x;
vec4 nativeValue92=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue92.y;
vec4 nativeValue93=sourceSat(((r0).xxxx)/((r0).yyyy));r0.x=nativeValue93.x;
vec4 nativeValue94=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r3.y=nativeValue94.y;
vec4 nativeValue95=((r3).xyxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue95.xy;
vec4 nativeValue96=((r2).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=fma((C_cb12[0]).xyzw,(r2).xxxx,(r6).xyzw);r6.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma((C_cb12[2]).xyzw,(r2).wwww,(r6).xyzw);r6.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r6).xyzw)+((C_cb12[3]).xyzw);r6.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=sqrt((r3).zzzz);r0.y=nativeValue100.y;
vec4 nativeValue101=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue101.z;
vec4 nativeValue102=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue102.y;
vec4 nativeValue103=sourceSat(sourceMin((r0).yyyy,(r0).zzzz));r0.y=nativeValue103.y;
vec4 nativeValue104=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue104.x;
vec4 nativeValue105=((r0).xxxx)*((C_cb0[128]).xxxx);r0.x=nativeValue105.x;
vec4 nativeValue106=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r1).xxxx))*0xffffffffu);r0.y=nativeValue106.y;
vec4 nativeValue107=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue107.z;
vec4 nativeValue108=(-((r2).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue108.xyz;
vec4 nativeValue109=(r6).wwww;o0.w=nativeValue109.w;
vec4 nativeValue110=(r5).wwww;o1.w=nativeValue110.w;
vec4 nativeValue111=(r1).yzwy;o3.xyz=nativeValue111.xyz;
vec4 nativeValue112=(r3).xxxx;o3.w=nativeValue112.w;
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.xy=nativeValue113.xy;
vec4 nativeValue114=(r4).wwww;o4.z=nativeValue114.z;
vec4 nativeValue115=(r2).zzzz;o4.w=nativeValue115.w;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.x=nativeValue116.x;
vec4 nativeValue117=(r5).xxyz;o5.yzw=nativeValue117.yzw;
vec4 nativeValue118=(r6).xyzw;o6.xyzw=nativeValue118.xyzw;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v6.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD6.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
