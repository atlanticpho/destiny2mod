#version 430
uniform vec4 C_cb0[121];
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
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40800000u,0x3f800000u,0x40400000u,0x00000000u)));r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzx));r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue13.w;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r0.w=nativeValue14.w;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue18.y;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue20.y;
vec4 nativeValue21=((r3).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb1[0]).xyzx,(r3).xxxx,(r4).xyzx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb1[2]).xyzx,(r3).zzzz,(r4).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[117]).xxxx))*0xffffffffu);r1.w=nativeValue25.w;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r1.w=nativeValue26.w;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue27=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r1.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(sourceFtou((r1).wwww));r1.w=nativeValue28.w;
vec4 nativeValue29=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r5.xyz=nativeValue29.xyz;
}else{
vec4 nativeValue30=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[117]).xxxx);r1.w=nativeValue30.w;
vec4 nativeValue31=((r0).xxxx)+(-((r1).wwww));r0.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue32.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue33.x;
vec4 nativeValue34=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue34.x;
vec4 nativeValue35=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue37.x;
vec4 nativeValue38=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue39.xyz;
}else{
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue40.x;
vec4 nativeValue41=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue44.x;
vec4 nativeValue45=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue45.xyz;
}
}
}else{
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue46.xyz;
}
vec4 nativeValue47=((r5).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((C_cb1[0]).xyzx,(r5).xxxx,(r3).xyzx);r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((C_cb1[2]).xyzx,(r5).zzzz,(r3).xyzx);r3.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue50.xyz;
vec4 nativeValue51=(-((r4).xyzx))+((r3).xyzx);r3.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue52.x;
vec4 nativeValue53=sqrt((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue54.x;
vec4 nativeValue55=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue56.x;
vec4 nativeValue57=inversesqrt((r0).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=((r0).xxxx)*((r3).xyzx);r3.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r4).xyzx))+((C_cb12[7]).xyzx);r5.xyz=nativeValue59.xyz;
vec4 nativeAngle60=(r2).xyxx;

vec4 nativeValue61=cos(nativeAngle60);r0.xy=nativeValue61.xy;
vec4 nativeValue62=((r0).yyyy)*((r0).xxxx);r6.x=nativeValue62.x;
vec4 nativeAngle63=(r2).xxxx;
vec4 nativeValue63=sin(nativeAngle63);r0.x=nativeValue63.x;

vec4 nativeValue65=((r0).yyyy)*((r0).xxxx);r6.y=nativeValue65.y;
vec4 nativeAngle66=-((r2).yyyy);
vec4 nativeValue66=sin(nativeAngle66);r6.z=nativeValue66.z;

vec4 nativeValue68=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3ee66666u,0x3ee66666u,0x3ee66666u,0x00000000u)));r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue69.x;
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue70.x;
vec4 nativeValue71=((r6).xyzx)*(uintBitsToFloat(uvec4(0xbee66666u,0xbee66666u,0xbee66666u,0x00000000u)));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=mix((r7).xyzx,(r6).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r4).xyzx)+((r6).xyzx);r4.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r3).xyzx).xyz,((r5).xyzx).xyz));r0.x=nativeValue74.x;
vec4 nativeValue75=fma(-((r0).xxxx),(r3).xyzx,(r5).xyzx);r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.x=nativeValue76.x;
vec4 nativeValue77=inversesqrt((r0).xxxx);r0.x=nativeValue77.x;
vec4 nativeValue78=((r0).xxxx)*((r6).xyzx);o1.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.x=nativeValue79.x;
vec4 nativeValue80=inversesqrt((r0).xxxx);r0.y=nativeValue80.y;
vec4 nativeValue81=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue82.y;
vec4 nativeValue83=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[110]).xxxx);r1.w=nativeValue83.w;
vec4 nativeAngle84=(r1).wwww;

vec4 nativeValue85=cos(nativeAngle84);r1.w=nativeValue85.w;
vec4 nativeValue86=((C_cb0[110]).xxxx)+((C_cb0[111]).xxxx);r2.x=nativeValue86.x;
vec4 nativeValue87=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r2.x=nativeValue87.x;
vec4 nativeAngle88=(r2).xxxx;

vec4 nativeValue89=cos(nativeAngle88);r2.x=nativeValue89.x;
vec4 nativeValue90=(abs((r0).yyyy))+(-((r1).wwww));r0.y=nativeValue90.y;
vec4 nativeValue91=(-((r1).wwww))+((r2).xxxx);r1.w=nativeValue91.w;
vec4 nativeValue92=sourceSat(((r0).yyyy)/((r1).wwww));r0.y=nativeValue92.y;
vec4 nativeValue93=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue93.y;
vec4 nativeValue94=((r4).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma((C_cb12[0]).xyzw,(r4).xxxx,(r5).xyzw);r5.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((C_cb12[2]).xyzw,(r4).zzzz,(r5).xyzw);r5.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=sqrt((r0).xxxx);r0.x=nativeValue98.x;
vec4 nativeValue99=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u)),uintBitsToFloat(uvec4(0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u)));r0.z=nativeValue99.z;
vec4 nativeValue100=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue100.x;
vec4 nativeValue101=sourceSat(sourceMin((r0).xxxx,(r0).zzzz));r0.x=nativeValue101.x;
vec4 nativeValue102=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue102.x;
vec4 nativeValue103=((r0).xxxx)*((C_cb0[120]).xxxx);r0.x=nativeValue103.x;
vec4 nativeValue104=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r0.y=nativeValue104.y;
vec4 nativeValue105=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue105.z;
vec4 nativeValue106=(-((r4).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue106.xyz;
vec4 nativeValue107=(r5).wwww;o0.w=nativeValue107.w;
vec4 nativeValue108=(r0).wwww;o0.x=nativeValue108.x;
vec4 nativeValue109=(r2).wwww;o1.w=nativeValue109.w;
vec4 nativeValue110=(r1).xyzx;o3.xyz=nativeValue110.xyz;
vec4 nativeValue111=(r0).wwww;o3.w=nativeValue111.w;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.xyz=nativeValue112.xyz;
vec4 nativeValue113=(r2).zzzz;o4.w=nativeValue113.w;
vec4 nativeValue114=(r5).xyzw;o5.xyzw=nativeValue114.xyzw;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v5.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD5.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
