#version 430
uniform vec4 C_cb0[146];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v11).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v11).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x0000000bu,0x0000000bu,0x0000000bu,0x0000000bu))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40400000u,0x40800000u,0x40e00000u,0x41000000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue12.x;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r2.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=uintBitsToFloat(sourceFtou((r0).wwww));r1.y=nativeValue14.y;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;o3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;o7.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;o8.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x41100000u,0x41200000u)));r3.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r3).xyzw));r3.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r3).xxxx)).xyzw;o4.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r3).yyyy)).xyzw;o5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=sourceLoad_t2(floatBitsToUint((r3).zzzz)).xyzw;r4.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=sourceLoad_t2(floatBitsToUint((r3).wwww)).zxyw;r1.yz=nativeValue23.yz;
vec4 nativeValue24=((r0).wwww)+(uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)));r0.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue25.w;
vec4 nativeValue26=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r3.xyz=nativeValue26.xyz;
vec4 nativeValue27=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue28.y;
vec4 nativeValue29=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue30.y;
vec4 nativeValue31=((r2).yyyy)*((C_cb1[1]).xyzx);r5.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((C_cb1[0]).xyzx,(r2).xxxx,(r5).xyzx);r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((C_cb1[2]).xyzx,(r2).zzzz,(r5).xyzx);r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r5).xyzx)+((C_cb1[3]).xyzx);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[114]).xxxx))*0xffffffffu);r0.w=nativeValue35.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue36.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue38.w;
vec4 nativeValue39=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue39.xyz;
}else{
vec4 nativeValue40=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[114]).xxxx);r0.w=nativeValue40.w;
vec4 nativeValue41=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue42.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue43.x;
vec4 nativeValue44=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue44.x;
vec4 nativeValue45=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue47.x;
vec4 nativeValue48=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r7).xyzx));r6.xyz=nativeValue49.xyz;
}else{
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue50.x;
vec4 nativeValue51=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue51.x;
vec4 nativeValue52=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue52.x;
vec4 nativeValue53=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue54.x;
vec4 nativeValue55=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue55.xyz;
}
}
}else{
vec4 nativeValue56=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyz=nativeValue56.xyz;
}
vec4 nativeValue57=((r6).yyyy)*((C_cb1[1]).zxzy);r0.xyw=nativeValue57.xyw;
vec4 nativeValue58=fma((C_cb1[0]).zxzy,(r6).xxxx,(r0).xyxw);r0.xyw=nativeValue58.xyw;
vec4 nativeValue59=fma((C_cb1[2]).zxzy,(r6).zzzz,(r0).xyxw);r0.xyw=nativeValue59.xyw;
vec4 nativeValue60=((r0).xyxw)+((C_cb1[3]).zxzy);r0.xyw=nativeValue60.xyw;
vec4 nativeValue61=(-((r5).zxzy))+((r0).xyxw);r0.xyw=nativeValue61.xyw;
vec4 nativeValue62=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.w=nativeValue62.w;
vec4 nativeValue63=sqrt((r1).wwww);r1.w=nativeValue63.w;
vec4 nativeValue64=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue64.w;
vec4 nativeValue65=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.xyw=nativeValue65.xyw;
vec4 nativeValue66=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.w=nativeValue66.w;
vec4 nativeValue67=inversesqrt((r1).wwww);r1.w=nativeValue67.w;
vec4 nativeValue68=((r0).ywxy)*((r1).wwww);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=(-((r5).xyzx))+((C_cb12[7]).xyzx);r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r0).xywx)*((r6).yzxy);r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r0).wxwy,(r6).zxzy,-((r7).xyxz));r0.xyw=nativeValue71.xyw;
vec4 nativeValue72=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.w=nativeValue72.w;
vec4 nativeValue73=inversesqrt((r1).wwww);r1.w=nativeValue73.w;
vec4 nativeValue74=((r0).xyxw)*((r1).wwww);r0.xyw=nativeValue74.xyw;
vec4 nativeValue75=((r4).wwww)*((r0).xyxw);r0.xyw=nativeValue75.xyw;
vec4 nativeValue76=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r1.w=nativeValue76.w;
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r1.w=nativeValue77.w;
vec4 nativeValue78=mix((r0).xyxw,-((r0).xyxw),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.xyw=nativeValue78.xyw;
vec4 nativeValue79=((r0).xywx)+((r5).xyzx);r5.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r2).xyzx).xyz,((r6).xyzx).xyz));r1.w=nativeValue80.w;
vec4 nativeValue81=fma(-((r1).wwww),(r2).xyzx,(r6).xyzx);r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r1.w=nativeValue82.w;
vec4 nativeValue83=inversesqrt((r1).wwww);r1.w=nativeValue83.w;
vec4 nativeValue84=((r1).wwww)*((r7).xyzx);r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r1.w=nativeValue85.w;
vec4 nativeValue86=inversesqrt((r1).wwww);r3.w=nativeValue86.w;
vec4 nativeValue87=((r3).wwww)*((r6).xyzx);r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r3.w=nativeValue88.w;
vec4 nativeValue89=inversesqrt((r3).wwww);r3.w=nativeValue89.w;
vec4 nativeValue90=fma((r0).xyxw,(r3).wwww,-((r7).xyxz));r0.xyw=nativeValue90.xyw;
vec4 nativeValue91=fma((r0).xywx,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x00000000u)),(r7).xyzx);o1.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r6).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue92.x;
vec4 nativeValue93=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[106]).xxxx);r0.y=nativeValue93.y;
vec4 nativeValue94=((C_cb0[106]).xxxx)+((C_cb0[107]).xxxx);r0.w=nativeValue94.w;
vec4 nativeValue95=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r0.w=nativeValue95.w;
vec4 nativeAngle96=(r0).yyyw;

vec4 nativeValue97=cos(nativeAngle96);r0.yw=nativeValue97.yw;
vec4 nativeValue98=(-((r0).yyyy))+(abs((r0).xxxx));r0.x=nativeValue98.x;
vec4 nativeValue99=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue99.y;
vec4 nativeValue100=sourceSat(((r0).xxxx)/((r0).yyyy));r0.x=nativeValue100.x;
vec4 nativeValue101=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue101.y;
vec4 nativeValue102=((r5).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=fma((C_cb12[0]).xyzw,(r5).xxxx,(r6).xyzw);r6.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=fma((C_cb12[2]).xyzw,(r5).zzzz,(r6).xyzw);r6.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=((r6).xyzw)+((C_cb12[3]).xyzw);r6.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=sqrt((r1).wwww);r0.y=nativeValue106.y;
vec4 nativeValue107=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue107.z;
vec4 nativeValue108=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue108.y;
vec4 nativeValue109=sourceSat(sourceMin((r0).yyyy,(r0).zzzz));r0.y=nativeValue109.y;
vec4 nativeValue110=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue110.x;
vec4 nativeValue111=((r0).xxxx)*((C_cb0[145]).xxxx);r0.x=nativeValue111.x;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r2).wwww))*0xffffffffu);r0.y=nativeValue112.y;
vec4 nativeValue113=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue113.z;
vec4 nativeValue114=(-((r5).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue114.xyz;
vec4 nativeValue115=(r6).wwww;o0.w=nativeValue115.w;
vec4 nativeValue116=(r1).xxxx;o0.x=nativeValue116.x;
vec4 nativeValue117=(r3).xyzx;o6.xyz=nativeValue117.xyz;
vec4 nativeValue118=(r1).xxxx;o6.w=nativeValue118.w;
vec4 nativeValue119=(r4).xyzx;o9.xyz=nativeValue119.xyz;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.w=nativeValue120.w;
vec4 nativeValue121=(r6).xyzw;o11.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=(r4).wwww;o10.x=nativeValue122.x;
vec4 nativeValue123=(r1).yyzy;o10.yz=nativeValue123.yz;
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
out vec4 Native_TEXCOORD10;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;v11.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyz=o10.xyz;gl_Position=vec4(o11.x,-o11.y,2.0*o11.z-o11.w,o11.w);}
