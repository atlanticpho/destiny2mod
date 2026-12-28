#version 430
uniform vec4 C_cb0[128];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue10=uintBitsToFloat(sourceFtou((r0).wwww));r1.x=nativeValue10.x;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue11.x;
vec4 nativeValue12=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40400000u,0x40800000u,0x00000000u)));r2.xyz=nativeValue12.xyz;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r2).xyzx));r2.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r2.xyw=nativeValue15.xyw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue18.y;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue20.y;
vec4 nativeValue21=((r3).yyyy)*((C_cb1[1]).xyzx);r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb1[0]).xyzx,(r3).xxxx,(r5).xyzx);r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb1[2]).xyzx,(r3).zzzz,(r5).xyzx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r5).xyzx)+((C_cb1[3]).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[124]).xxxx))*0xffffffffu);r0.w=nativeValue25.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue26.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue27=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue28.w;
vec4 nativeValue29=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue29.xyz;
}else{
vec4 nativeValue30=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[124]).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue32.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue33.x;
vec4 nativeValue34=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue34.x;
vec4 nativeValue35=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue37.x;
vec4 nativeValue38=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r7).xyzx));r6.xyz=nativeValue39.xyz;
}else{
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue40.x;
vec4 nativeValue41=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue44.x;
vec4 nativeValue45=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue45.xyz;
}
}
}else{
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyz=nativeValue46.xyz;
}
vec4 nativeValue47=((r6).yyyy)*((C_cb1[1]).zxzy);r0.xyw=nativeValue47.xyw;
vec4 nativeValue48=fma((C_cb1[0]).zxzy,(r6).xxxx,(r0).xyxw);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=fma((C_cb1[2]).zxzy,(r6).zzzz,(r0).xyxw);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=((r0).xyxw)+((C_cb1[3]).zxzy);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=(-((r5).zxzy))+((r0).xyxw);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue52.z;
vec4 nativeValue53=sqrt((r1).zzzz);r1.z=nativeValue53.z;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).zzzz))*0xffffffffu);r1.z=nativeValue54.z;
vec4 nativeValue55=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r0.xyw=nativeValue55.xyw;
vec4 nativeValue56=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue56.z;
vec4 nativeValue57=inversesqrt((r1).zzzz);r1.z=nativeValue57.z;
vec4 nativeValue58=((r0).ywxy)*((r1).zzzz);r3.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r5).xyzx))+((C_cb12[7]).xyzx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r0).xywx)*((r6).yzxy);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r0).wxwy,(r6).zxzy,-((r7).xyxz));r0.xyw=nativeValue61.xyw;
vec4 nativeValue62=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue62.z;
vec4 nativeValue63=inversesqrt((r1).zzzz);r1.z=nativeValue63.z;
vec4 nativeValue64=((r0).xyxw)*((r1).zzzz);r0.xyw=nativeValue64.xyw;
vec4 nativeValue65=((r4).xxxx)*((r0).xyxw);r0.xyw=nativeValue65.xyw;
vec4 nativeValue66=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r1.z=nativeValue66.z;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r1.z=nativeValue67.z;
vec4 nativeValue68=mix((r0).xyxw,-((r0).xyxw),notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r0.xyw=nativeValue68.xyw;
vec4 nativeValue69=((r0).xyxw)+((r5).xyxz);r0.xyw=nativeValue69.xyw;
vec4 nativeValue70=vec4(dot(((r3).xyzx).xyz,((r6).xyzx).xyz));r1.z=nativeValue70.z;
vec4 nativeValue71=fma(-((r1).zzzz),(r3).xyzx,(r6).xyzx);r5.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r1.z=nativeValue72.z;
vec4 nativeValue73=inversesqrt((r1).zzzz);r1.z=nativeValue73.z;
vec4 nativeValue74=((r1).zzzz)*((r5).xyzx);o1.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r1.z=nativeValue75.z;
vec4 nativeValue76=inversesqrt((r1).zzzz);r1.w=nativeValue76.w;
vec4 nativeValue77=((r1).wwww)*((r6).xyzx);r5.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz));r1.w=nativeValue78.w;
vec4 nativeValue79=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[117]).xxxx);r2.z=nativeValue79.z;
vec4 nativeAngle80=(r2).zzzz;

vec4 nativeValue81=cos(nativeAngle80);r2.z=nativeValue81.z;
vec4 nativeValue82=((C_cb0[117]).xxxx)+((C_cb0[118]).xxxx);r3.x=nativeValue82.x;
vec4 nativeValue83=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r3.x=nativeValue83.x;
vec4 nativeAngle84=(r3).xxxx;

vec4 nativeValue85=cos(nativeAngle84);r3.x=nativeValue85.x;
vec4 nativeValue86=(abs((r1).wwww))+(-((r2).zzzz));r1.w=nativeValue86.w;
vec4 nativeValue87=(-((r2).zzzz))+((r3).xxxx);r2.z=nativeValue87.z;
vec4 nativeValue88=sourceSat(((r1).wwww)/((r2).zzzz));r1.w=nativeValue88.w;
vec4 nativeValue89=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r1.y=nativeValue89.y;
vec4 nativeValue90=((r1).xyxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue90.xy;
vec4 nativeValue91=((r0).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((C_cb12[0]).xyzw,(r0).xxxx,(r5).xyzw);r5.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=fma((C_cb12[2]).xyzw,(r0).wwww,(r5).xyzw);r5.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=sqrt((r1).zzzz);r0.z=nativeValue95.z;
vec4 nativeValue96=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.y=nativeValue96.y;
vec4 nativeValue97=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.z=nativeValue97.z;
vec4 nativeValue98=sourceSat(sourceMin((r0).zzzz,(r1).yyyy));r0.z=nativeValue98.z;
vec4 nativeValue99=((r1).wwww)*((r0).zzzz);r0.z=nativeValue99.z;
vec4 nativeValue100=((r0).zzzz)*((C_cb0[127]).xxxx);r0.z=nativeValue100.z;
vec4 nativeValue101=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r1.y=nativeValue101.y;
vec4 nativeValue102=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));o0.z=nativeValue102.z;
vec4 nativeValue103=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue103.xyz;
vec4 nativeValue104=(r5).wwww;o0.w=nativeValue104.w;
vec4 nativeValue105=(r4).zzzz;o1.w=nativeValue105.w;
vec4 nativeValue106=(r2).xyxx;o3.xy=nativeValue106.xy;
vec4 nativeValue107=(r1).xxxx;o3.z=nativeValue107.z;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.w=nativeValue108.w;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.x=nativeValue109.x;
vec4 nativeValue110=(r2).wwww;o4.y=nativeValue110.y;
vec4 nativeValue111=(r4).xxxy;o4.zw=nativeValue111.zw;
vec4 nativeValue112=(r5).xyzw;o5.xyzw=nativeValue112.xyzw;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v5.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD5.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
