#version 430
uniform vec4 C_cb0[149];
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
vec4 nativeValue11=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x40000000u,0x40400000u)));r1.yzw=nativeValue11.yzw;
vec4 nativeValue12=uintBitsToFloat(sourceFtou((r1).yyzw));r1.yzw=nativeValue12.yzw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r2.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r0.w=nativeValue14.w;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).wwww)).xzyw;r1.y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue16.y;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue18.y;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue19.y;
vec4 nativeValue20=((r2).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((C_cb1[0]).xyzx,(r2).xxxx,(r3).xyzx);r3.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb1[2]).xyzx,(r2).zzzz,(r3).xyzx);r3.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue23.xyz;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[120]).xxxx))*0xffffffffu);r1.z=nativeValue24.z;
if(floatBitsToUint((r1).zzzz).x!=0u){
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r1.z=nativeValue25.z;
if(floatBitsToUint((r1).zzzz).x!=0u){
vec4 nativeValue26=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r1.z=nativeValue26.z;
vec4 nativeValue27=uintBitsToFloat(sourceFtou((r1).zzzz));r1.z=nativeValue27.z;
vec4 nativeValue28=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r4.xyz=nativeValue28.xyz;
}else{
vec4 nativeValue29=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[120]).xxxx);r1.z=nativeValue29.z;
vec4 nativeValue30=((r0).xxxx)+(-((r1).zzzz));r0.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue31.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue32.x;
vec4 nativeValue33=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue33.x;
vec4 nativeValue34=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue36.x;
vec4 nativeValue37=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r5).xyzx));r4.xyz=nativeValue38.xyz;
}else{
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue39.x;
vec4 nativeValue40=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue40.x;
vec4 nativeValue41=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue43.x;
vec4 nativeValue44=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r4.xyz=nativeValue44.xyz;
}
}
}else{
vec4 nativeValue45=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xyz=nativeValue45.xyz;
}
vec4 nativeValue46=((r4).yyyy)*((C_cb1[1]).zxyz);r2.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((C_cb1[0]).zxyz,(r4).xxxx,(r2).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((C_cb1[2]).zxyz,(r4).zzzz,(r2).xyzx);r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r2).xyzx)+((C_cb1[3]).zxyz);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=(-((r3).zxyz))+((r2).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue51.x;
vec4 nativeValue52=sqrt((r0).xxxx);r0.x=nativeValue52.x;
vec4 nativeValue53=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue53.x;
vec4 nativeValue54=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r2).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue55.x;
vec4 nativeValue56=inversesqrt((r0).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).xxxx)*((r2).yzxy);r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=(-((r3).xyzx))+((C_cb12[7]).xyzx);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r2).xyzx)*((r5).yzxy);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r2).zxyz,(r5).zxyz,-((r6).xyzx));r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue61.x;
vec4 nativeValue62=inversesqrt((r0).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r2).xyzx)*((C_cb0[19]).zzzz);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue65.x;
vec4 nativeValue66=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue66.x;
vec4 nativeValue67=mix((r2).xyzx,-((r2).xyzx),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r2).xyzx)+((r3).xyzx);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot(((r4).xyzx).xyz,((r5).xyzx).xyz));r0.x=nativeValue69.x;
vec4 nativeValue70=fma(-((r0).xxxx),(r4).xyzx,(r5).xyzx);r3.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue71.x;
vec4 nativeValue72=inversesqrt((r0).xxxx);r0.x=nativeValue72.x;
vec4 nativeValue73=((r0).xxxx)*((r3).xyzx);o1.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.x=nativeValue74.x;
vec4 nativeValue75=inversesqrt((r0).xxxx);r0.y=nativeValue75.y;
vec4 nativeValue76=((r0).yyyy)*((r5).xyzx);r3.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r3).xyzx).xyz,((r4).xyzx).xyz));r0.y=nativeValue77.y;
vec4 nativeValue78=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[113]).xxxx);r1.z=nativeValue78.z;
vec4 nativeValue79=((C_cb0[113]).xxxx)+((C_cb0[114]).xxxx);r1.w=nativeValue79.w;
vec4 nativeValue80=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r1.w=nativeValue80.w;
vec4 nativeAngle81=(r1).zzzw;

vec4 nativeValue82=cos(nativeAngle81);r1.zw=nativeValue82.zw;
vec4 nativeValue83=(abs((r0).yyyy))+(-((r1).zzzz));r0.y=nativeValue83.y;
vec4 nativeValue84=(-((r1).zzzz))+((r1).wwww);r1.z=nativeValue84.z;
vec4 nativeValue85=sourceSat(((r0).yyyy)/((r1).zzzz));r0.y=nativeValue85.y;
vec4 nativeValue86=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue86.y;
vec4 nativeValue87=((r2).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((C_cb12[0]).xyzw,(r2).xxxx,(r3).xyzw);r3.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((C_cb12[2]).xyzw,(r2).zzzz,(r3).xyzw);r3.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r3).xyzw)+((C_cb12[3]).xyzw);r3.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=sqrt((r0).xxxx);r0.x=nativeValue91.x;
vec4 nativeValue92=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue92.z;
vec4 nativeValue93=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue93.x;
vec4 nativeValue94=sourceSat(sourceMin((r0).xxxx,(r0).zzzz));r0.x=nativeValue94.x;
vec4 nativeValue95=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue95.x;
vec4 nativeValue96=((r0).xxxx)*((C_cb0[17]).zzzz);r0.x=nativeValue96.x;
vec4 nativeValue97=((r0).xxxx)*((C_cb0[148]).xxxx);r0.x=nativeValue97.x;
vec4 nativeValue98=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue98.y;
vec4 nativeValue99=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue99.z;
vec4 nativeValue100=(-((r2).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue100.xyz;
vec4 nativeValue101=(r2).wwww;o0.x=nativeValue101.x;
vec4 nativeValue102=(r3).wwww;o0.w=nativeValue102.w;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.yz=nativeValue103.yz;
vec4 nativeValue104=(r1).xxxy;o3.xw=nativeValue104.xw;
vec4 nativeValue105=(r3).xyzw;o4.xyzw=nativeValue105.xyzw;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
