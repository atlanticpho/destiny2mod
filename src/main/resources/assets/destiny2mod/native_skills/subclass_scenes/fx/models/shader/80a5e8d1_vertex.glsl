#version 430
uniform vec4 C_cb0[18];
uniform vec4 C_cb12[16];
uniform vec4 C_cb1[24];
uniform sampler2D C_t2_s1;
uniform sampler3D C_t3_s1;
uniform usamplerBuffer C_t1_load;uniform uvec4 C_t1_outOfBounds;
uvec4 sourceLoad_t1(uvec4 address){if(address.x>=uint(textureSize(C_t1_load)))return C_t1_outOfBounds;return texelFetch(C_t1_load,int(address.x));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=uintBitsToFloat(uvec4(lessThan((C_cb0[17]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue0.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyz=nativeValue5.xyz;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x00000000u));o4.xyz=nativeValue6.xyz;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.xyz=nativeValue7.xyz;
}else{
vec4 nativeValue8=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);r0.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=fma((r0).zwzz,(C_cb0[0]).xyxx,(C_cb0[0]).zwzz);r1.xy=nativeValue9.xy;
vec4 nativeValue10=textureLod(C_t2_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue10.x;
vec4 nativeValue11=vec4(dot(((C_cb0[1]).xyxx).xy,((r0).zwzz).xy));r1.y=nativeValue11.y;
vec4 nativeValue12=((r1).yyyy)+((C_cb0[1]).zzzz);r2.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot(((C_cb0[2]).xyxx).xy,((r0).zwzz).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=((r1).yyyy)+((C_cb0[2]).zzzz);r2.y=nativeValue14.y;
vec4 nativeValue15=textureLod(C_t2_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue15.y;
vec4 nativeValue16=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue16.x;
vec4 nativeValue17=((r1).xxxx)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r1.x=nativeValue17.x;
vec4 nativeValue18=((r0).zwzz)*((C_cb0[4]).xyxx);r2.xy=nativeValue18.xy;
vec4 nativeValue19=((C_cb0[3]).xxxx)*((C_cb0[4]).zzzz);r2.z=nativeValue19.z;
vec4 nativeValue20=((r2).xxyz)+((C_cb0[5]).xxyz);r1.yzw=nativeValue20.yzw;
vec4 nativeValue21=textureLod(C_t3_s1,((r1).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzyw;r1.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma((r1).yyyy,(C_cb0[6]).xxxx,(C_cb0[6]).yyyy));r1.y=nativeValue22.y;
vec4 nativeValue23=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue23.x;
vec4 nativeValue24=fma((r0).wzwz,(C_cb0[7]).yxyx,(C_cb0[7]).wzwz);r2.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=fma((r2).wzwz,(C_cb0[8]).xyzw,(r2).xyzw);r2.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=fract((r2).xyzw);r2.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r2).xyzw)*((r2).xyzw);r2.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=vec4(dot(((r2).xyzw).xyzw,(uintBitsToFloat(uvec4(0x437b0000u,0x437b0000u,0x437b0000u,0x437b0000u))).xyzw));r1.y=nativeValue28.y;
vec4 nativeValue29=fract((r1).yyyy);r1.y=nativeValue29.y;
vec4 nativeValue30=fma((C_cb0[9]).yyyy,(r1).yyyy,(C_cb0[9]).xxxx);r1.y=nativeValue30.y;
vec4 nativeValue31=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue31.x;
vec4 nativeValue32=fma((C_cb0[10]).yyyy,(r1).xxxx,(C_cb0[10]).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=((r1).xxxx)*((C_cb0[11]).xxxx);r1.z=nativeValue33.z;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue34.xy;
vec4 nativeValue35=fma((C_cb0[13]).xxxx,-((r1).yyzy),(r1).xyzx);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r1.w=nativeValue36.w;
vec4 nativeValue37=((v1).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r2.x=nativeValue37.x;
vec4 nativeValue38=intBitsToFloat(sourceFtoi((r1).wwww));r1.w=nativeValue38.w;
vec4 nativeValue39=intBitsToFloat(sourceFtoi((r2).xxxx));r2.x=nativeValue39.x;
vec4 nativeValue40=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r1).wwww)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww)))));r2.y=nativeValue40.y;
vec4 nativeValue41=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r2.z=nativeValue41.z;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r2.w=nativeValue42.w;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r3.x=nativeValue43.x;
vec4 nativeValue44=mix((v4).xxxx,(r3).xxxx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r3.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r2).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r2.y=nativeValue45.y;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r2).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r2.y=nativeValue46.y;
vec4 nativeValue47=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r3).xxxx),floatBitsToUint((r2).yyyy)));r2.y=nativeValue47.y;
vec4 nativeValue48=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r2).yyyy)).xyzw);r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))));r2.x=nativeValue49.x;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r2).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))&uvec4(31u)));r4.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r4).xxxx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r4.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r3).xxxx))|(floatBitsToUint((r4).xxxx)));r3.x=nativeValue52.x;
vec4 nativeValue53=mix((r1).wwww,(r3).xxxx,notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r1.w=nativeValue53.w;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r1).wwww))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r3.x=nativeValue54.x;
vec4 nativeValue55=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001fu,0x0000001fu,0x0000001fu,0x0000001fu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u))),floatBitsToUint((r1).wwww),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.w=nativeValue55.w;
if(floatBitsToUint((r2).zzzz).x!=0u){
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r2).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r2.z=nativeValue56.z;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r2.z=nativeValue57.z;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r2).zzzz))|(floatBitsToUint((r3).yyyy)));r2.z=nativeValue58.z;
vec4 nativeValue59=vec4(floatBitsToUint((r3).zzwz));r3.yz=nativeValue59.yz;
vec4 nativeValue60=((r3).yyyy)*(uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)));r3.y=nativeValue60.y;
vec4 nativeValue61=(C_cb1[int(floatBitsToInt(r3).x)+8]).wwww;r4.x=nativeValue61.x;
vec4 nativeValue62=(C_cb1[int(floatBitsToInt(r1).w)+8]).wwww;r4.y=nativeValue62.y;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r2).zzzz))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r3.w=nativeValue63.w;
vec4 nativeValue64=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001fu,0x0000001fu,0x0000001fu,0x0000001fu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u))),floatBitsToUint((r2).zzzz),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r2.z=nativeValue64.z;
vec4 nativeValue65=vec4(dot(((C_cb1[int(floatBitsToInt(r3).w)+8]).xyzw).xyzw,((C_cb1[int(floatBitsToInt(r3).x)+8]).xyzw).xyzw));r4.z=nativeValue65.z;
vec4 nativeValue66=uintBitsToFloat(uvec4(greaterThanEqual((r4).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r4.z=nativeValue66.z;
vec4 nativeValue67=mix(uintBitsToFloat(uvec4(0xbb808081u,0xbb808081u,0xbb808081u,0xbb808081u)),uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)),notEqual(floatBitsToUint((r4).zzzz),uvec4(0u)));r4.z=nativeValue67.z;
vec4 nativeValue68=((r3).zzzz)*((r4).zzzz);r3.z=nativeValue68.z;
vec4 nativeValue69=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r3).w)+8]).xyzx);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r3).w)+8]).wwww);r7.x=nativeValue71.x;
vec4 nativeValue72=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r2).z)+8]).wwww);r7.y=nativeValue72.y;
vec4 nativeValue73=fma((r3).yyyy,(C_cb1[int(floatBitsToInt(r3).x)+8]).xyzx,(r5).xyzx);r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r3).yyyy,(C_cb1[int(floatBitsToInt(r1).w)+8]).xyzx,(r6).xyzx);r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r3).yyyy,(r4).yyxy,(r7).yyxy);r3.yz=nativeValue75.yz;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r2).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r2.y=nativeValue76.y;
vec4 nativeValue77=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r2).yyyy)).xyzw);r4.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=intBitsToFloat((floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).xxxx))))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000004u,0x00000000u,0x00000000u)))&uvec4(31u)));r2.xy=nativeValue78.xy;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r2).xyxx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000000u,0x00000000u)))));r2.xy=nativeValue79.xy;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r2).xyxx))|(floatBitsToUint((r4).xyxx)));r2.xy=nativeValue80.xy;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r2).xxxy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000001u)))&uvec4(31u)));r2.zw=nativeValue81.zw;
vec4 nativeValue82=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001fu,0x0000001fu,0x00000000u,0x00000000u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000000u,0x00000000u))),floatBitsToUint((r2).xyxx),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000000u,0x00000000u)))));r2.xy=nativeValue82.xy;
vec4 nativeValue83=vec4(dot(((C_cb1[int(floatBitsToInt(r2).z)+8]).xyzw).xyzw,((C_cb1[int(floatBitsToInt(r3).x)+8]).xyzw).xyzw));r3.w=nativeValue83.w;
vec4 nativeValue84=vec4(floatBitsToUint((r4).zwzz));r4.xy=nativeValue84.xy;
vec4 nativeValue85=uintBitsToFloat(uvec4(greaterThanEqual((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue85.w;
vec4 nativeValue86=mix(uintBitsToFloat(uvec4(0xbb808081u,0xbb808081u,0xbb808081u,0xbb808081u)),uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)),notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r3.w=nativeValue86.w;
vec4 nativeValue87=((r3).wwww)*((r4).xxxx);r3.w=nativeValue87.w;
vec4 nativeValue88=((r3).wwww)*((C_cb1[int(floatBitsToInt(r2).z)+8]).wwww);r7.x=nativeValue88.x;
vec4 nativeValue89=((r3).wwww)*((C_cb1[int(floatBitsToInt(r2).x)+8]).wwww);r7.y=nativeValue89.y;
vec4 nativeValue90=fma((r3).wwww,(C_cb1[int(floatBitsToInt(r2).z)+8]).xxyz,(r5).xxyz);r4.xzw=nativeValue90.xzw;
vec4 nativeValue91=fma((r3).wwww,(C_cb1[int(floatBitsToInt(r2).x)+8]).xyzx,(r6).xyzx);r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r3).zzyz)+((r7).xxyx);r2.xz=nativeValue92.xz;
vec4 nativeValue93=vec4(dot(((C_cb1[int(floatBitsToInt(r2).w)+8]).xyzw).xyzw,((C_cb1[int(floatBitsToInt(r3).x)+8]).xyzw).xyzw));r3.w=nativeValue93.w;
vec4 nativeValue94=uintBitsToFloat(uvec4(greaterThanEqual((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue94.w;
vec4 nativeValue95=mix(uintBitsToFloat(uvec4(0xbb808081u,0xbb808081u,0xbb808081u,0xbb808081u)),uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)),notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r3.w=nativeValue95.w;
vec4 nativeValue96=((r3).wwww)*((r4).yyyy);r3.w=nativeValue96.w;
vec4 nativeValue97=((r3).wwww)*((C_cb1[int(floatBitsToInt(r2).w)+8]).wwww);r7.x=nativeValue97.x;
vec4 nativeValue98=((r3).wwww)*((C_cb1[int(floatBitsToInt(r2).y)+8]).wwww);r7.y=nativeValue98.y;
vec4 nativeValue99=fma((r3).wwww,(C_cb1[int(floatBitsToInt(r2).w)+8]).xyzx,(r4).xzwx);r5.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r3).wwww,(C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx,(r8).xyzx);r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r2).zzxz)+((r7).yyxy);r3.yz=nativeValue101.yz;
vec4 nativeValue102=(r3).zzzz;r5.w=nativeValue102.w;
}else{
vec4 nativeValue103=(r3).zzzz;r5.w=nativeValue103.w;
}
vec4 nativeValue104=vec4(dot(((r5).xyzw).xyzw,((r5).xyzw).xyzw));r2.x=nativeValue104.x;
vec4 nativeValue105=sqrt((r2).xxxx);r2.x=nativeValue105.x;
vec4 nativeValue106=((r5).xyzx)/((r2).xxxx);r4.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r6).xxyz)/((r2).xxxx);r2.yzw=nativeValue107.yzw;
vec4 nativeValue108=(r5).wwww;r3.z=nativeValue108.z;
vec4 nativeValue109=((r3).yyzy)/((r2).xxxx);r3.yz=nativeValue109.yz;
vec4 nativeValue110=(r3).zzzz;r4.w=nativeValue110.w;
}else{
vec4 nativeValue111=(C_cb1[int(floatBitsToInt(r1).w)+8]).xxyz;r2.yzw=nativeValue111.yzw;
vec4 nativeValue112=(C_cb1[int(floatBitsToInt(r3).x)+8]).xyzw;r4.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=(C_cb1[int(floatBitsToInt(r1).w)+8]).wwww;r3.y=nativeValue113.y;
}
vec4 nativeValue114=((r4).xyzw)+((r4).xyzw);r5.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=fma((v0).xxyz,(C_cb1[5]).wwww,(C_cb1[5]).xxyz);r3.xzw=nativeValue115.xzw;
vec4 nativeValue116=((r1).xyzx)+((r3).xzwx);r1.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((C_cb1[0]).xyzx).xyz,((C_cb1[0]).xyzx).xyz));r1.w=nativeValue117.w;
vec4 nativeValue118=sqrt((r1).wwww);r1.w=nativeValue118.w;
vec4 nativeValue119=vec4(dot(((C_cb1[1]).xyzx).xyz,((C_cb1[1]).xyzx).xyz));r2.x=nativeValue119.x;
vec4 nativeValue120=sqrt((r2).xxxx);r2.x=nativeValue120.x;
vec4 nativeValue121=vec4(dot(((C_cb1[2]).xyzx).xyz,((C_cb1[2]).xyzx).xyz));r3.x=nativeValue121.x;
vec4 nativeValue122=sqrt((r3).xxxx);r3.x=nativeValue122.x;
vec4 nativeValue123=((r1).xxxx)*((r1).wwww);r6.x=nativeValue123.x;
vec4 nativeValue124=((r1).yyyy)*((r2).xxxx);r6.y=nativeValue124.y;
vec4 nativeValue125=((r1).zzzz)*((r3).xxxx);r6.z=nativeValue125.z;
vec4 nativeValue126=((r4).yzxy)*((r6).xyzx);r1.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r4).xyzx,(r6).yzxy,-((r1).xyzx));r1.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r4).wwww,(r6).zxyz,(r1).xyzx);r1.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma(-((r5).zxyz),(r1).zxyz,(r6).xyzx);r6.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r5).yzxy,(r1).xyzx,(r6).xyzx);r1.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma(-((r5).zxyz),(r2).zwyz,(r1).xyzx);r1.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r5).yzxy,(r2).wyzw,(r1).xyzx);r1.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r5).wwww,(r2).yzwy,(r1).xyzx);r1.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma(-((r3).yyyy),(r5).xyzx,(r1).xyzx);r1.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r1).xyzx)+((C_cb12[15]).xyzx);r1.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r1).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=fma((C_cb12[0]).xyzw,(r1).xxxx,(r6).xyzw);r6.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=fma((C_cb12[2]).xyzw,(r1).zzzz,(r6).xyzw);r6.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=((r6).xyzw)+((C_cb12[14]).xyzw);r6.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r2.y=nativeValue140.y;
vec4 nativeValue141=inversesqrt((r2).yyyy);r2.y=nativeValue141.y;
vec4 nativeValue142=((r2).yyyy)*((v1).xxyz);r2.yzw=nativeValue142.yzw;
vec4 nativeValue143=((r2).xxxx)*((r3).xxxx);r3.y=nativeValue143.y;
vec4 nativeValue144=((r1).wwww)*((r3).xxxx);r3.x=nativeValue144.x;
vec4 nativeValue145=((r1).wwww)*((r2).xxxx);r1.w=nativeValue145.w;
vec4 nativeValue146=((r2).yzyy)*((r3).yxyy);r7.xy=nativeValue146.xy;
vec4 nativeValue147=((r2).wwww)*((r1).wwww);r7.z=nativeValue147.z;
vec4 nativeValue148=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r1.w=nativeValue148.w;
vec4 nativeValue149=inversesqrt((r1).wwww);r1.w=nativeValue149.w;
vec4 nativeValue150=((r1).wwww)*((r7).xyzx);r2.xyz=nativeValue150.xyz;
vec4 nativeValue151=((r2).xyzx)*((r4).yzxy);r3.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((r4).xyzx,(r2).yzxy,-((r3).xyzx));r3.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r4).wwww,(r2).zxyz,(r3).xyzx);r3.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma(-((r5).zxyz),(r3).zxyz,(r2).xyzx);r2.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r5).yzxy,(r3).xyzx,(r2).xyzx);r2.xyz=nativeValue155.xyz;
vec4 nativeValue156=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.w=nativeValue156.w;
vec4 nativeValue157=inversesqrt((r1).wwww);r1.w=nativeValue157.w;
vec4 nativeValue158=((r1).wwww)*((v2).xyzz);r3.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=((r3).xyww)*((r4).yzxx);r7.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=fma((r4).xyzz,(r3).ywxx,-((r7).xyzw));r7.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=fma((r4).wwww,(r3).wxyy,(r7).xyzw);r4.xyzw=nativeValue161.xyzw;
vec4 nativeValue162=fma(-((r5).zxyy),(r4).wxyy,(r3).xyzw);r3.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=fma((r5).yzxx,(r4).xyzw,(r3).xyzw);r3.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=((r2).zxyz)*((r3).ywxy);r4.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((r2).yzxy,(r3).wxyw,-((r4).xyzx));r4.xyz=nativeValue165.xyz;
vec4 nativeValue166=((r4).xyzx)*((v2).wwww);o2.xyz=nativeValue166.xyz;
vec4 nativeValue167=((r1).xyzx)+((C_cb12[7]).xyzx);r1.xyz=nativeValue167.xyz;
vec4 nativeValue168=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r1.w=nativeValue168.w;
vec4 nativeValue169=inversesqrt((r1).wwww);r1.w=nativeValue169.w;
vec4 nativeValue170=((r1).wwww)*((r2).xyzx);r4.xyz=nativeValue170.xyz;
vec4 nativeValue171=((r4).xyzx)*((C_cb0[15]).xxxx);r5.xyz=nativeValue171.xyz;
vec4 nativeValue172=fma((r4).xyzx,(C_cb0[15]).xxxx,(r1).xyzx);o4.xyz=nativeValue172.xyz;
vec4 nativeValue173=((r5).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue173.xyzw;
vec4 nativeValue174=fma((C_cb12[0]).xyzw,(r5).xxxx,(r1).xyzw);r1.xyzw=nativeValue174.xyzw;
vec4 nativeValue175=fma((C_cb12[2]).xyzw,(r5).zzzz,(r1).xyzw);r1.xyzw=nativeValue175.xyzw;
vec4 nativeValue176=((r1).xyzw)+((r6).xyzw);o6.xyzw=nativeValue176.xyzw;
vec4 nativeValue177=(r2).xyzx;o0.xyz=nativeValue177.xyz;
vec4 nativeValue178=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue178.w;
vec4 nativeValue179=(r3).xyzw;o1.xyzw=nativeValue179.xyzw;
vec4 nativeValue180=(r0).xyzw;o3.xyzw=nativeValue180.xyzw;
vec4 nativeValue181=(v0).xyzx;o5.xyz=nativeValue181.xyz;
}
return;
}

in vec4 Attribute_POSITION0;
in vec4 Attribute_NORMAL0;
in vec4 Attribute_TANGENT0;
in vec4 Attribute_TEXCOORD0;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v0.xyzw=(Attribute_POSITION0).xyzw;v1.xyzw=(Attribute_NORMAL0).xyzw;v2.xyzw=(Attribute_TANGENT0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyzw=o1.xyzw;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyz=o4.xyz;Native_TEXCOORD5.xyz=o5.xyz;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
