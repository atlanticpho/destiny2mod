#version 430
uniform vec4 C_cb0[141];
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
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40800000u,0x3f800000u,0x40a00000u,0x40400000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue13.w;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r0).wwww)).wxyz;r3.x=nativeValue14.x;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r4.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r5.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue18.y;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue21.y;
vec4 nativeValue22=((r4).yyyy)*((C_cb1[1]).xyzx);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb1[0]).xyzx,(r4).xxxx,(r6).xyzx);r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb1[2]).xyzx,(r4).zzzz,(r6).xyzx);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r6).xyzx)+((C_cb1[3]).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[116]).xxxx))*0xffffffffu);r0.w=nativeValue26.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue27.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue29.w;
vec4 nativeValue30=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r7.xyz=nativeValue30.xyz;
}else{
vec4 nativeValue31=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[116]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue33.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue34.x;
vec4 nativeValue35=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue35.x;
vec4 nativeValue36=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue38.x;
vec4 nativeValue39=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r4).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue40.xyz;
}else{
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue41.x;
vec4 nativeValue42=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue42.x;
vec4 nativeValue43=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue45.x;
vec4 nativeValue46=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue46.xyz;
}
}
}else{
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyz=nativeValue47.xyz;
}
vec4 nativeValue48=((r7).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=fma((C_cb1[0]).xyxz,(r7).xxxx,(r0).xyxw);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=fma((C_cb1[2]).xyxz,(r7).zzzz,(r0).xyxw);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=(-((r6).xyxz))+((r0).xyxw);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.w=nativeValue53.w;
vec4 nativeValue54=sqrt((r1).wwww);r1.w=nativeValue54.w;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue55.w;
vec4 nativeValue56=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.xyw=nativeValue56.xyw;
vec4 nativeValue57=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.w=nativeValue57.w;
vec4 nativeValue58=inversesqrt((r1).wwww);r1.w=nativeValue58.w;
vec4 nativeValue59=((r0).xyxw)*((r1).wwww);r0.xyw=nativeValue59.xyw;
vec4 nativeValue60=(-((r6).xyzx))+((C_cb12[7]).xyzx);r4.xyz=nativeValue60.xyz;
vec4 nativeAngle61=(r2).xxxy;

vec4 nativeValue62=cos(nativeAngle61);r3.zw=nativeValue62.zw;
vec4 nativeValue63=((r3).wwww)*((r3).zzzz);r7.x=nativeValue63.x;
vec4 nativeAngle64=(r2).xxxx;
vec4 nativeValue64=sin(nativeAngle64);r1.w=nativeValue64.w;

vec4 nativeValue66=((r3).wwww)*((r1).wwww);r7.y=nativeValue66.y;
vec4 nativeAngle67=-((r2).yyyy);
vec4 nativeValue67=sin(nativeAngle67);r7.z=nativeValue67.z;

vec4 nativeValue69=((r5).xxxx)*((r7).xyzx);r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r1.w=nativeValue70.w;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r1.w=nativeValue71.w;
vec4 nativeValue72=mix((r7).xyzx,-((r7).xyzx),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r6).xyzx)+((r7).xyzx);r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r0).xywx).xyz,((r4).xyzx).xyz));r1.w=nativeValue74.w;
vec4 nativeValue75=fma(-((r1).wwww),(r0).xywx,(r4).xyzx);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r1.w=nativeValue76.w;
vec4 nativeValue77=inversesqrt((r1).wwww);r1.w=nativeValue77.w;
vec4 nativeValue78=((r1).wwww)*((r7).xyzx);o1.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r1.w=nativeValue79.w;
vec4 nativeValue80=inversesqrt((r1).wwww);r2.x=nativeValue80.x;
vec4 nativeValue81=((r2).xxxx)*((r4).xyzx);r4.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((r4).xyzx).xyz,((r0).xywx).xyz));r0.x=nativeValue82.x;
vec4 nativeValue83=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[109]).xxxx);r0.y=nativeValue83.y;
vec4 nativeValue84=((C_cb0[109]).xxxx)+((C_cb0[110]).xxxx);r0.w=nativeValue84.w;
vec4 nativeValue85=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r0.w=nativeValue85.w;
vec4 nativeAngle86=(r0).yyyw;

vec4 nativeValue87=cos(nativeAngle86);r0.yw=nativeValue87.yw;
vec4 nativeValue88=(-((r0).yyyy))+(abs((r0).xxxx));r0.x=nativeValue88.x;
vec4 nativeValue89=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue89.y;
vec4 nativeValue90=sourceSat(((r0).xxxx)/((r0).yyyy));r0.x=nativeValue90.x;
vec4 nativeValue91=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r3.y=nativeValue91.y;
vec4 nativeValue92=((r3).xyxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue92.xy;
vec4 nativeValue93=((r6).yyyy)*((C_cb12[1]).xyzw);r7.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=fma((C_cb12[0]).xyzw,(r6).xxxx,(r7).xyzw);r7.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma((C_cb12[2]).xyzw,(r6).zzzz,(r7).xyzw);r7.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r7).xyzw)+((C_cb12[3]).xyzw);r7.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=sqrt((r1).wwww);r0.y=nativeValue97.y;
vec4 nativeValue98=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue98.z;
vec4 nativeValue99=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue99.y;
vec4 nativeValue100=sourceSat(sourceMin((r0).yyyy,(r0).zzzz));r0.y=nativeValue100.y;
vec4 nativeValue101=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue101.x;
vec4 nativeValue102=((r0).xxxx)*((C_cb0[140]).xxxx);r0.x=nativeValue102.x;
vec4 nativeValue103=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r4).wwww))*0xffffffffu);r0.y=nativeValue103.y;
vec4 nativeValue104=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue104.z;
vec4 nativeValue105=(-((r6).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue105.xyz;
vec4 nativeValue106=(r7).wwww;o0.w=nativeValue106.w;
vec4 nativeValue107=(r5).wwww;o1.w=nativeValue107.w;
vec4 nativeValue108=(r1).xyzx;o3.xyz=nativeValue108.xyz;
vec4 nativeValue109=(r3).xxxx;o3.w=nativeValue109.w;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.xyw=nativeValue110.xyw;
vec4 nativeValue111=(r2).zzzz;o4.z=nativeValue111.z;
vec4 nativeValue112=(r2).wwww;o5.x=nativeValue112.x;
vec4 nativeValue113=(r5).xxyz;o5.yzw=nativeValue113.yzw;
vec4 nativeValue114=(r7).xyzw;o6.xyzw=nativeValue114.xyzw;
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
