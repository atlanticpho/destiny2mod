#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[73];
uniform vec4 C_cb12[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=mix(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),notEqual(floatBitsToUint((v7).xxxx),uvec4(0u)));r0.w=nativeValue4.w;
vec4 nativeValue5=fma((v3).xxxx,(C_cb0[15]).xxxx,(C_cb0[15]).zzzz);r1.x=nativeValue5.x;
vec4 nativeValue6=fma((v3).xxyx,(C_cb0[16]).xxyx,(C_cb0[16]).zzwz);r1.yz=nativeValue6.yz;
vec4 nativeValue7=texture(C_t0_s1,((r1).yzyy).xy).yxzw;r1.y=nativeValue7.y;
vec4 nativeValue8=((r1).yyyy)+(-((C_cb0[18]).xxxx));r1.y=nativeValue8.y;
vec4 nativeValue9=fma((r1).yyyy,(C_cb0[17]).xxxx,(r1).xxxx);r1.x=nativeValue9.x;
vec4 nativeValue10=fract((r1).xxxx);r1.x=nativeValue10.x;
vec4 nativeValue11=((r1).xxxx)+((C_cb0[19]).zzzz);r1.x=nativeValue11.x;
vec4 nativeValue12=sourceSat(fma((C_cb0[19]).yyyy,abs((r1).xxxx),(C_cb0[19]).xxxx));r1.x=nativeValue12.x;
vec4 nativeValue13=fma((v3).xxxx,(C_cb0[20]).xxxx,(C_cb0[20]).zzzz);r1.z=nativeValue13.z;
vec4 nativeValue14=fma((r1).yyyy,(C_cb0[17]).xxxx,(r1).zzzz);r1.y=nativeValue14.y;
vec4 nativeValue15=fract((r1).yyyy);r1.y=nativeValue15.y;
vec4 nativeValue16=((r1).yyyy)+((C_cb0[21]).zzzz);r1.y=nativeValue16.y;
vec4 nativeValue17=sourceSat(fma((C_cb0[21]).yyyy,abs((r1).yyyy),(C_cb0[21]).xxxx));r1.y=nativeValue17.y;
vec4 nativeValue18=((r1).yyyy)+((r1).xxxx);r1.x=nativeValue18.x;
vec4 nativeValue19=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue19.x;
vec4 nativeValue20=fma((v3).xxyx,(C_cb0[22]).xxyx,(C_cb0[22]).zzwz);r1.yz=nativeValue20.yz;
vec4 nativeValue21=texture(C_t0_s1,((v3).xyxx).xy).xyzw;r2.xy=nativeValue21.xy;
vec4 nativeValue22=((r2).xyxx)+(-((C_cb0[24]).xyxx));r2.xy=nativeValue22.xy;
vec4 nativeValue23=fma((r2).xxyx,(C_cb0[23]).xxxx,(r1).yyzy);r1.yz=nativeValue23.yz;
vec4 nativeValue24=texture(C_t1_s1,((r1).yzyy).xy).yxzw;r1.y=nativeValue24.y;
vec4 nativeValue25=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue25.y;
vec4 nativeValue26=sourceMax((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.y=nativeValue26.y;
vec4 nativeValue27=log2((r1).yyyy);r1.y=nativeValue27.y;
vec4 nativeValue28=((r1).yyyy)*((C_cb0[25]).xxxx);r1.y=nativeValue28.y;
vec4 nativeValue29=exp2((r1).yyyy);r1.y=nativeValue29.y;
vec4 nativeValue30=fma((r1).yyyy,(C_cb0[26]).xxxx,(C_cb0[27]).xxxx);r1.y=nativeValue30.y;
vec4 nativeValue31=log2((r1).xxxx);r1.x=nativeValue31.x;
vec4 nativeValue32=((r1).xxxx)*((r1).yyyy);r1.x=nativeValue32.x;
vec4 nativeValue33=exp2((r1).xxxx);r1.x=nativeValue33.x;
vec4 nativeValue34=(C_cb0[39]).xxxx;r2.y=nativeValue34.y;
vec4 nativeValue35=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.x=nativeValue35.x;
vec4 nativeValue36=((r2).yxxy)+((v3).xyxy);r2.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=fma((r2).xxzx,(C_cb0[15]).xxxx,(C_cb0[15]).zzzz);r1.yz=nativeValue37.yz;
vec4 nativeValue38=fma((r2).xyzw,(C_cb0[16]).xyxy,(C_cb0[16]).zwzw);r3.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=texture(C_t0_s1,((r3).xyxx).xy).yzwx;r1.w=nativeValue39.w;
vec4 nativeValue40=((r1).wwww)+(-((C_cb0[18]).xxxx));r1.w=nativeValue40.w;
vec4 nativeValue41=fma((r1).wwww,(C_cb0[17]).xxxx,(r1).yyyy);r1.y=nativeValue41.y;
vec4 nativeValue42=fract((r1).yyyy);r1.y=nativeValue42.y;
vec4 nativeValue43=((r1).yyyy)+((C_cb0[19]).zzzz);r1.y=nativeValue43.y;
vec4 nativeValue44=sourceSat(fma((C_cb0[19]).yyyy,abs((r1).yyyy),(C_cb0[19]).xxxx));r1.y=nativeValue44.y;
vec4 nativeValue45=fma((r2).xzxx,(C_cb0[20]).xxxx,(C_cb0[20]).zzzz);r3.xy=nativeValue45.xy;
vec4 nativeValue46=fma((r1).wwww,(C_cb0[17]).xxxx,(r3).xxxx);r1.w=nativeValue46.w;
vec4 nativeValue47=fract((r1).wwww);r1.w=nativeValue47.w;
vec4 nativeValue48=((r1).wwww)+((C_cb0[21]).zzzz);r1.w=nativeValue48.w;
vec4 nativeValue49=sourceSat(fma((C_cb0[21]).yyyy,abs((r1).wwww),(C_cb0[21]).xxxx));r1.w=nativeValue49.w;
vec4 nativeValue50=((r1).wwww)+((r1).yyyy);r1.y=nativeValue50.y;
vec4 nativeValue51=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue51.y;
vec4 nativeValue52=fma((r2).xyzw,(C_cb0[22]).xyxy,(C_cb0[22]).zwzw);r4.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=texture(C_t0_s1,((r2).xyxx).xy).xyzw;r2.xy=nativeValue53.xy;
vec4 nativeValue54=((r2).xyxx)+(-((C_cb0[24]).xyxx));r2.xy=nativeValue54.xy;
vec4 nativeValue55=fma((r2).xyxx,(C_cb0[23]).xxxx,(r4).xyxx);r2.xy=nativeValue55.xy;
vec4 nativeValue56=texture(C_t1_s1,((r2).xyxx).xy).yzwx;r1.w=nativeValue56.w;
vec4 nativeValue57=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue57.w;
vec4 nativeValue58=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.w=nativeValue58.w;
vec4 nativeValue59=log2((r1).wwww);r1.w=nativeValue59.w;
vec4 nativeValue60=((r1).wwww)*((C_cb0[25]).xxxx);r1.w=nativeValue60.w;
vec4 nativeValue61=exp2((r1).wwww);r1.w=nativeValue61.w;
vec4 nativeValue62=fma((r1).wwww,(C_cb0[26]).xxxx,(C_cb0[27]).xxxx);r1.w=nativeValue62.w;
vec4 nativeValue63=log2((r1).yyyy);r1.y=nativeValue63.y;
vec4 nativeValue64=((r1).yyyy)*((r1).wwww);r1.y=nativeValue64.y;
vec4 nativeValue65=exp2((r1).yyyy);r1.y=nativeValue65.y;
vec4 nativeValue66=(-((r1).yyyy))+((r1).xxxx);r1.y=nativeValue66.y;
vec4 nativeValue67=((r1).yyyy)*((C_cb0[40]).xxxx);r5.x=nativeValue67.x;
vec4 nativeValue68=texture(C_t0_s1,((r3).zwzz).xy).yxzw;r1.y=nativeValue68.y;
vec4 nativeValue69=((r1).yyyy)+(-((C_cb0[18]).xxxx));r1.y=nativeValue69.y;
vec4 nativeValue70=fma((r1).yyyy,(C_cb0[17]).xxxx,(r1).zzzz);r1.z=nativeValue70.z;
vec4 nativeValue71=fract((r1).zzzz);r1.z=nativeValue71.z;
vec4 nativeValue72=((r1).zzzz)+((C_cb0[19]).zzzz);r1.z=nativeValue72.z;
vec4 nativeValue73=sourceSat(fma((C_cb0[19]).yyyy,abs((r1).zzzz),(C_cb0[19]).xxxx));r1.z=nativeValue73.z;
vec4 nativeValue74=fma((r1).yyyy,(C_cb0[17]).xxxx,(r3).yyyy);r1.y=nativeValue74.y;
vec4 nativeValue75=fract((r1).yyyy);r1.y=nativeValue75.y;
vec4 nativeValue76=((r1).yyyy)+((C_cb0[21]).zzzz);r1.y=nativeValue76.y;
vec4 nativeValue77=sourceSat(fma((C_cb0[21]).yyyy,abs((r1).yyyy),(C_cb0[21]).xxxx));r1.y=nativeValue77.y;
vec4 nativeValue78=((r1).yyyy)+((r1).zzzz);r1.y=nativeValue78.y;
vec4 nativeValue79=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue79.y;
vec4 nativeValue80=texture(C_t0_s1,((r2).zwzz).xy).zwxy;r1.zw=nativeValue80.zw;
vec4 nativeValue81=((r1).zzzw)+(-((C_cb0[24]).xxxy));r1.zw=nativeValue81.zw;
vec4 nativeValue82=fma((r1).zzzw,(C_cb0[23]).xxxx,(r4).zzzw);r1.zw=nativeValue82.zw;
vec4 nativeValue83=texture(C_t1_s1,((r1).zwzz).xy).yzxw;r1.z=nativeValue83.z;
vec4 nativeValue84=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue84.z;
vec4 nativeValue85=sourceMax((r1).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.z=nativeValue85.z;
vec4 nativeValue86=log2((r1).zzzz);r1.z=nativeValue86.z;
vec4 nativeValue87=((r1).zzzz)*((C_cb0[25]).xxxx);r1.z=nativeValue87.z;
vec4 nativeValue88=exp2((r1).zzzz);r1.z=nativeValue88.z;
vec4 nativeValue89=fma((r1).zzzz,(C_cb0[26]).xxxx,(C_cb0[27]).xxxx);r1.z=nativeValue89.z;
vec4 nativeValue90=log2((r1).yyyy);r1.y=nativeValue90.y;
vec4 nativeValue91=((r1).yyyy)*((r1).zzzz);r1.y=nativeValue91.y;
vec4 nativeValue92=exp2((r1).yyyy);r1.y=nativeValue92.y;
vec4 nativeValue93=(-((r1).yyyy))+((r1).xxxx);r1.y=nativeValue93.y;
vec4 nativeValue94=((r1).yyyy)*((C_cb0[40]).xxxx);r5.y=nativeValue94.y;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r5.z=nativeValue95.z;
vec4 nativeValue96=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r1.y=nativeValue96.y;
vec4 nativeValue97=inversesqrt((r1).yyyy);r1.y=nativeValue97.y;
vec4 nativeValue98=((r1).yyyy)*((r5).xxyz);r1.yzw=nativeValue98.yzw;
vec4 nativeValue99=sourceMin(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[41]).xxxx);r2.x=nativeValue99.x;
vec4 nativeValue100=((r0).wwww)*((v0).xxyz);r2.yzw=nativeValue100.yzw;
vec4 nativeValue101=vec4(dot(((r0).xyzx).xyz,((r2).yzwy).xyz));r0.x=nativeValue101.x;
vec4 nativeValue102=((r1).zzzz)*((v2).xxyz);r0.yzw=nativeValue102.yzw;
vec4 nativeValue103=fma((v1).xxyz,(r1).yyyy,(r0).yyzw);r0.yzw=nativeValue103.yzw;
vec4 nativeValue104=fma((r2).yyzw,(r1).wwww,(r0).yyzw);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.y=nativeValue105.y;
vec4 nativeValue106=inversesqrt((r1).yyyy);r1.y=nativeValue106.y;
vec4 nativeValue107=((r0).yyzw)*((r1).yyyy);r0.yzw=nativeValue107.yzw;
vec4 nativeValue108=sourceSat((C_cb0[72]).xxxx);r1.y=nativeValue108.y;
vec4 nativeValue109=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue109.x;
vec4 nativeValue110=sourceSat(fma((r0).xxxx,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r1.z=nativeValue110.z;
vec4 nativeValue111=mix(-((r1).zzzz),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((v7).xxxx),uvec4(0u)));r1.w=nativeValue111.w;
vec4 nativeValue112=((r1).wwww)+((r1).zzzz);r1.z=nativeValue112.z;
vec4 nativeValue113=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue113.z;
vec4 nativeValue114=fma((C_cb0[29]).xxxx,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue114.z;
vec4 nativeValue115=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[31]).xxxx))*0xffffffffu);r1.w=nativeValue115.w;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue116=dFdxCoarse((v3).xxyx);r2.yz=nativeValue116.yz;
vec4 nativeValue117=vec4(dot(((r2).yzyy).xy,((r2).yzyy).xy));r1.w=nativeValue117.w;
vec4 nativeValue118=sqrt((r1).wwww);r1.w=nativeValue118.w;
vec4 nativeValue119=dFdyCoarse((v3).xxyx);r2.yz=nativeValue119.yz;
vec4 nativeValue120=vec4(dot(((r2).yzyy).xy,((r2).yzyy).xy));r2.y=nativeValue120.y;
vec4 nativeValue121=sqrt((r2).yyyy);r2.y=nativeValue121.y;
vec4 nativeValue122=sourceMax((r1).wwww,(r2).yyyy);r1.w=nativeValue122.w;
vec4 nativeValue123=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).wwww);r1.w=nativeValue123.w;
vec4 nativeValue124=log2((r1).wwww);r1.w=nativeValue124.w;
vec4 nativeValue125=floor((r1).wwww);r2.y=nativeValue125.y;
vec4 nativeValue126=exp2((r2).yyyy);r2.y=nativeValue126.y;
vec4 nativeValue127=ceil((r1).wwww);r2.z=nativeValue127.z;
vec4 nativeValue128=exp2((r2).zzzz);r2.z=nativeValue128.z;
vec4 nativeValue129=((r2).yyyy)*((v3).xxxy);r2.yw=nativeValue129.yw;
vec4 nativeValue130=floor((r2).yyyw);r2.yw=nativeValue130.yw;
vec4 nativeValue131=vec4(dot(((r2).ywyy).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r3.x=nativeValue131.x;
vec4 nativeAngle132=(r3).xxxx;
vec4 nativeValue132=sin(nativeAngle132);r3.x=nativeValue132.x;

vec4 nativeValue134=((r3).xxxx)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r3.x=nativeValue134.x;
vec4 nativeValue135=fma((r2).wwww,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).yyyy);r2.y=nativeValue135.y;
vec4 nativeAngle136=(r2).yyyy;
vec4 nativeValue136=sin(nativeAngle136);r2.y=nativeValue136.y;

vec4 nativeValue138=(abs((r2).yyyy))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.y=nativeValue138.y;
vec4 nativeValue139=((r2).yyyy)*((r3).xxxx);r2.y=nativeValue139.y;
vec4 nativeValue140=((r2).zzzz)*((v3).xxxy);r2.zw=nativeValue140.zw;
vec4 nativeValue141=floor((r2).zzzw);r2.zw=nativeValue141.zw;
vec4 nativeValue142=vec4(dot(((r2).zwzz).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r3.x=nativeValue142.x;
vec4 nativeAngle143=(r3).xxxx;
vec4 nativeValue143=sin(nativeAngle143);r3.x=nativeValue143.x;

vec4 nativeValue145=((r3).xxxx)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r3.x=nativeValue145.x;
vec4 nativeValue146=fma((r2).wwww,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).zzzz);r2.z=nativeValue146.z;
vec4 nativeAngle147=(r2).zzzz;
vec4 nativeValue147=sin(nativeAngle147);r2.z=nativeValue147.z;

vec4 nativeValue149=(abs((r2).zzzz))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.z=nativeValue149.z;
vec4 nativeValue150=((r2).zzzz)*((r3).xxxx);r2.z=nativeValue150.z;
vec4 nativeValue151=fract((r2).yyzy);r2.yz=nativeValue151.yz;
vec4 nativeValue152=fract((r1).wwww);r1.w=nativeValue152.w;
vec4 nativeValue153=(-((r2).yyyy))+((r2).zzzz);r2.z=nativeValue153.z;
vec4 nativeValue154=fma((r1).wwww,(r2).zzzz,(r2).yyyy);r2.y=nativeValue154.y;
vec4 nativeValue155=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue155.z;
vec4 nativeValue156=sourceMin((r1).wwww,(r2).zzzz);r1.w=nativeValue156.w;
vec4 nativeValue157=((r2).yyyy)*((r2).yyyy);r2.z=nativeValue157.z;
vec4 nativeValue158=((r1).wwww)+((r1).wwww);r2.w=nativeValue158.w;
vec4 nativeValue159=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue159.x;
vec4 nativeValue160=((r2).wwww)*((r3).xxxx);r2.w=nativeValue160.w;
vec4 nativeValue161=((r2).zzzz)/((r2).wwww);r2.z=nativeValue161.z;
vec4 nativeValue162=fma(-((r1).wwww),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r2).yyyy);r3.y=nativeValue162.y;
vec4 nativeValue163=((r3).yyyy)/((r3).xxxx);r3.y=nativeValue163.y;
vec4 nativeValue164=(-((r2).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.z=nativeValue164.z;
vec4 nativeValue165=((r3).zzzz)*((r3).zzzz);r3.z=nativeValue165.z;
vec4 nativeValue166=((r3).zzzz)/((r2).wwww);r2.w=nativeValue166.w;
vec4 nativeValue167=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue167.w;
vec4 nativeValue168=uintBitsToFloat(uvec4(lessThan((r2).yyyy,(r3).xxxx))*0xffffffffu);r3.x=nativeValue168.x;
vec4 nativeValue169=uintBitsToFloat(uvec4(lessThan((r2).yyyy,(r1).wwww))*0xffffffffu);r1.w=nativeValue169.w;
vec4 nativeValue170=mix((r3).yyyy,(r2).zzzz,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.w=nativeValue170.w;
vec4 nativeValue171=mix((r2).wwww,(r1).wwww,notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r1.w=nativeValue171.w;
vec4 nativeValue172=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[30]).xxxx))*0xffffffffu);r2.y=nativeValue172.y;
vec4 nativeValue173=((C_cb0[30]).xxxx)+((C_cb0[30]).xxxx);r2.z=nativeValue173.z;
vec4 nativeValue174=fma((r1).wwww,-((r2).zzzz),(r2).zzzz);r2.z=nativeValue174.z;
vec4 nativeValue175=fma((C_cb0[30]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r2.w=nativeValue175.w;
vec4 nativeValue176=fma((r1).wwww,(r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue176.w;
vec4 nativeValue177=mix((r1).wwww,(r2).zzzz,notEqual(floatBitsToUint((r2).yyyy),uvec4(0u)));r1.w=nativeValue177.w;
}else{
vec4 nativeValue178=(C_cb0[30]).xxxx;r1.w=nativeValue178.w;
}
vec4 nativeValue179=(-((r1).wwww))+((r1).zzzz);r1.z=nativeValue179.z;
vec4 nativeValue180=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.z=nativeValue180.z;
if(floatBitsToUint((r1).zzzz).x!=0u)discard;
vec4 nativeValue181=sourceSat(fma((r0).xxxx,(C_cb0[34]).xxxx,(C_cb0[34]).yyyy));r0.x=nativeValue181.x;
vec4 nativeValue182=log2((r0).xxxx);r0.x=nativeValue182.x;
vec4 nativeValue183=((r0).xxxx)*((C_cb0[35]).xxxx);r0.x=nativeValue183.x;
vec4 nativeValue184=exp2((r0).xxxx);r0.x=nativeValue184.x;
vec4 nativeValue185=sourceSat(fma((r1).xxxx,(C_cb0[36]).xxxx,(C_cb0[36]).yyyy));r1.x=nativeValue185.x;
vec4 nativeValue186=((r1).xxxx)*((C_cb0[37]).xxxx);r1.x=nativeValue186.x;
vec4 nativeValue187=sourceMin((r2).xxxx,(r1).yyyy);r1.y=nativeValue187.y;
vec4 nativeValue188=fma((r1).yyyy,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r1.y=nativeValue188.y;
vec4 nativeValue189=sourceSat(fma((r0).yzwy,(r1).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue189.xyz;
vec4 nativeValue190=fma((r0).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.x=nativeValue190.x;
vec4 nativeValue191=log2((r0).xxxx);r0.x=nativeValue191.x;
vec4 nativeValue192=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.x=nativeValue192.x;
vec4 nativeValue193=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue193.x;
vec4 nativeValue194=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o2.y=nativeValue194.y;
vec4 nativeValue195=(C_cb0[14]).xyzx;o0.xyz=nativeValue195.xyz;
vec4 nativeValue196=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue196.w;
vec4 nativeValue197=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue197.w;
vec4 nativeValue198=(C_cb0[71]).xxxx;o2.x=nativeValue198.x;
vec4 nativeValue199=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.z=nativeValue199.z;
vec4 nativeValue200=(v0).wwww;o2.w=nativeValue200.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyzw=(Native_TEXCOORD1).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v7.x=(uintBitsToFloat(uvec4(gl_FrontFacing?0xffffffffu:0u))).x;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
