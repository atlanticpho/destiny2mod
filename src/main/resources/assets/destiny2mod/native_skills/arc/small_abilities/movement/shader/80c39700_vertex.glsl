#version 430
uniform vec4 C_cb0[127];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v4).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000002u)))&uvec4(31u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v4).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue8.w;
vec4 nativeValue9=uintBitsToFloat(sourceFtou((r0).wwww));r1.x=nativeValue9.x;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue10.x;
vec4 nativeValue11=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x40400000u)));r1.zw=nativeValue11.zw;
vec4 nativeValue12=uintBitsToFloat(sourceFtou((r1).zzzw));r1.zw=nativeValue12.zw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r2.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).wwww)).yzwx;r3.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue16.y;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue18.y;
vec4 nativeValue19=((r2).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((C_cb1[0]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((C_cb1[2]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[114]).xxxx))*0xffffffffu);r0.w=nativeValue23.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue24.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue26.w;
vec4 nativeValue27=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r5.xyz=nativeValue27.xyz;
}else{
vec4 nativeValue28=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[114]).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue30.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue31.x;
vec4 nativeValue32=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue32.x;
vec4 nativeValue33=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue33.x;
vec4 nativeValue34=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue35.x;
vec4 nativeValue36=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue37.xyz;
}else{
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue38.x;
vec4 nativeValue39=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue39.x;
vec4 nativeValue40=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue41.x;
vec4 nativeValue42=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue42.x;
vec4 nativeValue43=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue43.xyz;
}
}
}else{
vec4 nativeValue44=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue44.xyz;
}
vec4 nativeValue45=((r5).yyyy)*((C_cb1[1]).zxzy);r0.xyw=nativeValue45.xyw;
vec4 nativeValue46=fma((C_cb1[0]).zxzy,(r5).xxxx,(r0).xyxw);r0.xyw=nativeValue46.xyw;
vec4 nativeValue47=fma((C_cb1[2]).zxzy,(r5).zzzz,(r0).xyxw);r0.xyw=nativeValue47.xyw;
vec4 nativeValue48=((r0).xyxw)+((C_cb1[3]).zxzy);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=(-((r4).zxzy))+((r0).xyxw);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue50.z;
vec4 nativeValue51=sqrt((r1).zzzz);r1.z=nativeValue51.z;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).zzzz))*0xffffffffu);r1.z=nativeValue52.z;
vec4 nativeValue53=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue54.z;
vec4 nativeValue55=inversesqrt((r1).zzzz);r1.z=nativeValue55.z;
vec4 nativeValue56=((r0).ywxy)*((r1).zzzz);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=(-((r4).xyzx))+((C_cb12[7]).xyzx);r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r0).xywx)*((r5).yzxy);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r0).wxwy,(r5).zxzy,-((r6).xyxz));r0.xyw=nativeValue59.xyw;
vec4 nativeValue60=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue60.z;
vec4 nativeValue61=inversesqrt((r1).zzzz);r1.z=nativeValue61.z;
vec4 nativeValue62=((r0).xyxw)*((r1).zzzz);r0.xyw=nativeValue62.xyw;
vec4 nativeValue63=((r3).xxxx)*((r0).xyxw);r0.xyw=nativeValue63.xyw;
vec4 nativeValue64=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r1.z=nativeValue64.z;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r1.z=nativeValue65.z;
vec4 nativeValue66=mix((r0).xyxw,-((r0).xyxw),notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r0.xyw=nativeValue66.xyw;
vec4 nativeValue67=((r0).xyxw)+((r4).xyxz);r0.xyw=nativeValue67.xyw;
vec4 nativeValue68=vec4(dot(((r2).xyzx).xyz,((r5).xyzx).xyz));r1.z=nativeValue68.z;
vec4 nativeValue69=fma(-((r1).zzzz),(r2).xyzx,(r5).xyzx);r4.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r1.z=nativeValue70.z;
vec4 nativeValue71=inversesqrt((r1).zzzz);r1.z=nativeValue71.z;
vec4 nativeValue72=((r1).zzzz)*((r4).xyzx);o1.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r1.z=nativeValue73.z;
vec4 nativeValue74=inversesqrt((r1).zzzz);r1.w=nativeValue74.w;
vec4 nativeValue75=((r1).wwww)*((r5).xyzx);r4.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r4).xyzx).xyz,((r2).xyzx).xyz));r1.w=nativeValue76.w;
vec4 nativeValue77=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[107]).xxxx);r2.x=nativeValue77.x;
vec4 nativeValue78=((C_cb0[107]).xxxx)+((C_cb0[108]).xxxx);r2.y=nativeValue78.y;
vec4 nativeValue79=((r2).yyyy)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r2.y=nativeValue79.y;
vec4 nativeAngle80=(r2).xyxx;

vec4 nativeValue81=cos(nativeAngle80);r2.xy=nativeValue81.xy;
vec4 nativeValue82=(abs((r1).wwww))+(-((r2).xxxx));r1.w=nativeValue82.w;
vec4 nativeValue83=(-((r2).xxxx))+((r2).yyyy);r2.x=nativeValue83.x;
vec4 nativeValue84=sourceSat(((r1).wwww)/((r2).xxxx));r1.w=nativeValue84.w;
vec4 nativeValue85=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r1.y=nativeValue85.y;
vec4 nativeValue86=((r1).xyxx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue86.xy;
vec4 nativeValue87=((r0).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((C_cb12[0]).xyzw,(r0).xxxx,(r4).xyzw);r4.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((C_cb12[2]).xyzw,(r0).wwww,(r4).xyzw);r4.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r4).xyzw)+((C_cb12[3]).xyzw);r4.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=sqrt((r1).zzzz);r0.z=nativeValue91.z;
vec4 nativeValue92=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.y=nativeValue92.y;
vec4 nativeValue93=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.z=nativeValue93.z;
vec4 nativeValue94=sourceSat(sourceMin((r0).zzzz,(r1).yyyy));r0.z=nativeValue94.z;
vec4 nativeValue95=((r1).wwww)*((r0).zzzz);r0.z=nativeValue95.z;
vec4 nativeValue96=((r0).zzzz)*((C_cb0[10]).wwww);r0.z=nativeValue96.z;
vec4 nativeValue97=((r0).zzzz)*((C_cb0[126]).xxxx);r0.z=nativeValue97.z;
vec4 nativeValue98=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r2).wwww))*0xffffffffu);r1.y=nativeValue98.y;
vec4 nativeValue99=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));o0.z=nativeValue99.z;
vec4 nativeValue100=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue100.xyz;
vec4 nativeValue101=(r4).wwww;o0.w=nativeValue101.w;
vec4 nativeValue102=(r3).zzzz;o1.w=nativeValue102.w;
vec4 nativeValue103=(r1).xxxx;o3.x=nativeValue103.x;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.y=nativeValue104.y;
vec4 nativeValue105=(r3).xxxy;o3.zw=nativeValue105.zw;
vec4 nativeValue106=(r4).xyzw;o4.xyzw=nativeValue106.xyzw;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD4.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
