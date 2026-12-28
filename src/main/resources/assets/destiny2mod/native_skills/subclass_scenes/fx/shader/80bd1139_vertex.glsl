#version 430
uniform vec4 C_cb0[125];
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
vec4 nativeValue9=((r0).wwww)+(uintBitsToFloat(uvec4(0x40400000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue9.xy;
vec4 nativeValue10=uintBitsToFloat(sourceFtou((r1).xyxx));r1.xy=nativeValue10.xy;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xzyw;r1.xzw=nativeValue11.xzw;
vec4 nativeValue12=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue12.w;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r0).wwww)).xwyz;r2.y=nativeValue13.y;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue16.y;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue18.y;
vec4 nativeValue19=((r3).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((C_cb1[0]).xyzx,(r3).xxxx,(r4).xyzx);r4.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((C_cb1[2]).xyzx,(r3).zzzz,(r4).xyzx);r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[118]).xxxx))*0xffffffffu);r0.w=nativeValue23.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue24.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue26.w;
vec4 nativeValue27=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r5.xyz=nativeValue27.xyz;
}else{
vec4 nativeValue28=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[118]).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue30.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue31.x;
vec4 nativeValue32=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue32.x;
vec4 nativeValue33=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue33.x;
vec4 nativeValue34=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue35.x;
vec4 nativeValue36=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue37.xyz;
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
vec4 nativeValue45=((r5).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue45.xyw;
vec4 nativeValue46=fma((C_cb1[0]).xyxz,(r5).xxxx,(r0).xyxw);r0.xyw=nativeValue46.xyw;
vec4 nativeValue47=fma((C_cb1[2]).xyxz,(r5).zzzz,(r0).xyxw);r0.xyw=nativeValue47.xyw;
vec4 nativeValue48=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=(-((r4).xyxz))+((r0).xyxw);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.y=nativeValue50.y;
vec4 nativeValue51=sqrt((r1).yyyy);r1.y=nativeValue51.y;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).yyyy))*0xffffffffu);r1.y=nativeValue52.y;
vec4 nativeValue53=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r0.xyw=nativeValue53.xyw;
vec4 nativeAngle54=(r1).xzxx;

vec4 nativeValue55=cos(nativeAngle54);r3.xy=nativeValue55.xy;
vec4 nativeValue56=((r3).yyyy)*((r3).xxxx);r5.x=nativeValue56.x;
vec4 nativeAngle57=(r1).xxxx;
vec4 nativeValue57=sin(nativeAngle57);r1.x=nativeValue57.x;

vec4 nativeValue59=((r3).yyyy)*((r1).xxxx);r5.y=nativeValue59.y;
vec4 nativeAngle60=-((r1).zzzz);
vec4 nativeValue60=sin(nativeAngle60);r5.z=nativeValue60.z;

vec4 nativeValue62=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[120]).xxxx);r1.x=nativeValue62.x;
vec4 nativeAngle63=(r1).xxxx;
vec4 nativeValue63=sin(nativeAngle63);r1.x=nativeValue63.x;
vec4 nativeValue64=cos(nativeAngle63);r3.x=nativeValue64.x;
vec4 nativeValue65=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.y=nativeValue65.y;
vec4 nativeValue66=inversesqrt((r1).yyyy);r1.y=nativeValue66.y;
vec4 nativeValue67=((r0).xyxw)*((r1).yyyy);r0.xyw=nativeValue67.xyw;
vec4 nativeValue68=((r0).xyxw)*((r1).xxxx);r0.xyw=nativeValue68.xyw;
vec4 nativeValue69=(-((r0).ywxy))*((r5).zxyz);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r5).yzxy,-((r0).wxyw),-((r1).xyzx));r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot(((r5).xyzx).xyz,(-((r0).xywx)).xyz));r1.x=nativeValue71.x;
vec4 nativeValue72=-((r1).xxxx);r6.w=nativeValue72.w;
vec4 nativeValue73=((r5).xyzx)*((r3).xxxx);r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue74.w;
vec4 nativeValue75=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r0).wxyw)*((r5).yzxy);r1.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r0).ywxy,(r5).zxyz,-((r1).xyzx));r1.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r3).xxxx,(r5).xyzx,(r1).xyzx);r1.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r5).wwww,(r0).xyxw,(r1).xyxz);r0.xyw=nativeValue79.xyw;
vec4 nativeValue80=((r0).xywx)*(uintBitsToFloat(uvec4(0x3db851ecu,0x3db851ecu,0x3db851ecu,0x00000000u)));r1.xyz=nativeValue80.xyz;
vec4 nativeValue81=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r2.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan((r2).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.w=nativeValue82.w;
vec4 nativeValue83=((r0).xyxw)*(uintBitsToFloat(uvec4(0xbdb851ecu,0xbdb851ecu,0x00000000u,0xbdb851ecu)));r0.xyw=nativeValue83.xyw;
vec4 nativeValue84=mix((r1).xyxz,(r0).xyxw,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r0.xyw=nativeValue84.xyw;
vec4 nativeValue85=((r0).xyxw)+((r4).xyxz);r0.xyw=nativeValue85.xyw;
vec4 nativeValue86=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r2.x=nativeValue86.x;
vec4 nativeValue87=((r2).yxyy)*(uintBitsToFloat(uvec4(0x3f400000u,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue87.xy;
vec4 nativeValue88=((r0).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((C_cb12[0]).xyzw,(r0).xxxx,(r4).xyzw);r4.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((C_cb12[2]).xyzw,(r0).wwww,(r4).xyzw);r4.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r4).xyzw)+((C_cb12[3]).xyzw);r4.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=((C_cb0[11]).yyyy)*((C_cb0[124]).xxxx);r0.z=nativeValue92.z;
vec4 nativeValue93=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r1.x=nativeValue93.x;
vec4 nativeValue94=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o0.z=nativeValue94.z;
vec4 nativeValue95=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue95.xyz;
vec4 nativeValue96=(r4).wwww;o0.w=nativeValue96.w;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyz=nativeValue97.xyz;
vec4 nativeValue98=(r1).wwww;o1.w=nativeValue98.w;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.z=nativeValue99.z;
vec4 nativeValue100=(r2).zzyz;o3.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=(r4).xyzw;o4.xyzw=nativeValue101.xyzw;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD4.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
