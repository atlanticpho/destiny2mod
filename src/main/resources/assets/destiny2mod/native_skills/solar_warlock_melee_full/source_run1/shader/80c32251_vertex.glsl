#version 430
uniform vec4 C_cb0[139];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v9).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v9).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40000000u,0x40400000u,0x40c00000u,0x40e00000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue12.x;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r2.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=uintBitsToFloat(sourceFtou((r0).wwww));r1.y=nativeValue14.y;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;o3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;o6.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r3.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x41000000u,0x40a00000u)));r1.yzw=nativeValue18.yzw;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r1).yyzw));r1.yzw=nativeValue19.yzw;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;o4.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r1).zzzz)).yzwx;r0.w=nativeValue21.w;
vec4 nativeValue22=sourceLoad_t2(floatBitsToUint((r1).wwww)).wxyz;r1.yzw=nativeValue22.yzw;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue25.y;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue26.y;
vec4 nativeValue27=((r2).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb1[0]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((C_cb1[2]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[114]).xxxx))*0xffffffffu);r4.w=nativeValue31.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r4.w=nativeValue32.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue33=(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))+((C_cb0[37]).xxxx);r4.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(sourceFtou((r4).wwww));r4.w=nativeValue34.w;
vec4 nativeValue35=sourceLoad_t2(floatBitsToUint((r4).wwww)).xyzw;r5.xyz=nativeValue35.xyz;
}else{
vec4 nativeValue36=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[114]).xxxx);r4.w=nativeValue36.w;
vec4 nativeValue37=((r0).xxxx)+(-((r4).wwww));r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue38.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue39.x;
vec4 nativeValue40=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue40.x;
vec4 nativeValue41=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue43.x;
vec4 nativeValue44=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue45.xyz;
}else{
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue46.x;
vec4 nativeValue47=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue47.x;
vec4 nativeValue48=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue48.x;
vec4 nativeValue49=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.x=nativeValue49.x;
vec4 nativeValue50=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue50.x;
vec4 nativeValue51=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue51.xyz;
}
}
}else{
vec4 nativeValue52=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue52.xyz;
}
vec4 nativeValue53=((r5).yyyy)*((C_cb1[1]).zxyz);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb1[0]).zxyz,(r5).xxxx,(r2).xyzx);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb1[2]).zxyz,(r5).zzzz,(r2).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).xyzx)+((C_cb1[3]).zxyz);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=(-((r4).zxyz))+((r2).xyzx);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue58.x;
vec4 nativeValue59=sqrt((r0).xxxx);r0.x=nativeValue59.x;
vec4 nativeValue60=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue60.x;
vec4 nativeValue61=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r2).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue62.x;
vec4 nativeValue63=inversesqrt((r0).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=((r0).xxxx)*((r2).yzxy);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=(-((r4).xyzx))+((C_cb12[7]).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r2).xyzx)*((r6).yzxy);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r2).zxyz,(r6).zxyz,-((r7).xyzx));r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue68.x;
vec4 nativeValue69=inversesqrt((r0).xxxx);r0.x=nativeValue69.x;
vec4 nativeValue70=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).xyzx)*((C_cb0[12]).xxxx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue72.x;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue73.x;
vec4 nativeValue74=mix((r2).xyzx,-((r2).xyzx),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r2).xyzx)+((r4).xyzx);r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r5).xyzx).xyz,((r6).xyzx).xyz));r0.x=nativeValue76.x;
vec4 nativeValue77=fma(-((r0).xxxx),(r5).xyzx,(r6).xyzx);r4.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.x=nativeValue78.x;
vec4 nativeValue79=inversesqrt((r0).xxxx);r0.x=nativeValue79.x;
vec4 nativeValue80=((r0).xxxx)*((r4).xyzx);o1.xyz=nativeValue80.xyz;
vec4 nativeValue81=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.x=nativeValue81.x;
vec4 nativeValue82=inversesqrt((r0).xxxx);r0.y=nativeValue82.y;
vec4 nativeValue83=((r0).yyyy)*((r6).xyzx);r4.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((r4).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue84.y;
vec4 nativeValue85=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[107]).xxxx);r4.x=nativeValue85.x;
vec4 nativeValue86=((C_cb0[107]).xxxx)+((C_cb0[108]).xxxx);r4.y=nativeValue86.y;
vec4 nativeValue87=((r4).yyyy)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r4.y=nativeValue87.y;
vec4 nativeAngle88=(r4).xyxx;

vec4 nativeValue89=cos(nativeAngle88);r4.xy=nativeValue89.xy;
vec4 nativeValue90=(abs((r0).yyyy))+(-((r4).xxxx));r0.y=nativeValue90.y;
vec4 nativeValue91=(-((r4).xxxx))+((r4).yyyy);r4.x=nativeValue91.x;
vec4 nativeValue92=sourceSat(((r0).yyyy)/((r4).xxxx));r0.y=nativeValue92.y;
vec4 nativeValue93=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue93.y;
vec4 nativeValue94=((r2).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma((C_cb12[0]).xyzw,(r2).xxxx,(r4).xyzw);r4.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((C_cb12[2]).xyzw,(r2).zzzz,(r4).xyzw);r4.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=((r4).xyzw)+((C_cb12[3]).xyzw);r4.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=sqrt((r0).xxxx);r0.x=nativeValue98.x;
vec4 nativeValue99=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u)),uintBitsToFloat(uvec4(0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u)));r0.z=nativeValue99.z;
vec4 nativeValue100=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue100.x;
vec4 nativeValue101=sourceSat(sourceMin((r0).xxxx,(r0).zzzz));r0.x=nativeValue101.x;
vec4 nativeValue102=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue102.x;
vec4 nativeValue103=((r0).xxxx)*((C_cb0[138]).xxxx);r0.x=nativeValue103.x;
vec4 nativeValue104=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r2).wwww))*0xffffffffu);r0.y=nativeValue104.y;
vec4 nativeValue105=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue105.z;
vec4 nativeValue106=(-((r2).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue106.xyz;
vec4 nativeValue107=(r4).wwww;o0.w=nativeValue107.w;
vec4 nativeValue108=(r1).xxxx;o0.x=nativeValue108.x;
vec4 nativeValue109=(r1).yzwx;o5.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=(r3).xyzx;o7.xyz=nativeValue110.xyz;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.w=nativeValue111.w;
vec4 nativeValue112=(r4).xyzw;o9.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=(r3).wwww;o8.x=nativeValue113.x;
vec4 nativeValue114=(r0).wwww;o8.y=nativeValue114.y;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;v9.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xy=o8.xy;gl_Position=vec4(o9.x,-o9.y,2.0*o9.z-o9.w,o9.w);}
