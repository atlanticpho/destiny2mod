#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform samplerBuffer C_t0_load;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}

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

void d2SourceCompute(){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xwyz;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzxw;r2.z=nativeValue11.z;
vec4 nativeValue12=fma((r5).xxyx,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.yz=nativeValue12.yz;
vec4 nativeValue13=sourceSat((r5).zwzz);r7.xy=nativeValue13.xy;
vec4 nativeValue14=fma((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3fd02d06u,0x3d95daadu,0x3fd4d656u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ef13900u,0xbf29acacu)));r0.yzw=nativeValue14.yzw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e9b4e77u,0x3f369cfeu,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r8).xyzx);r8.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r0).yyzw)*((r8).xxyz);r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue22.yz;
vec4 nativeValue23=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue23.y;
vec4 nativeValue24=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue25.y;
vec4 nativeValue26=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf666666u,0x3f666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3dcccccdu,0x3f800000u,0x00000000u)));r8.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((r7).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e575d57u,0x40a4aaaau,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc084aaaau,0x00000000u)));r0.yz=nativeValue27.yz;
vec4 nativeValue28=uintBitsToFloat(uvec4(greaterThanEqual((r7).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f570a3du,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue29.xyw;
vec4 nativeValue30=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue32.xyz;
vec4 nativeValue33=fract((r9).xyzx);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r0).yyzy)*((r9).xxyx);r0.yz=nativeValue34.yz;
vec4 nativeValue35=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue35.yz;
vec4 nativeValue36=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue36.y;
vec4 nativeValue37=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue37.y;
vec4 nativeValue38=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue38.y;
vec4 nativeValue39=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.y=nativeValue39.y;
vec4 nativeValue40=sourceSat((r1).wwww);r0.z=nativeValue40.z;
vec4 nativeValue41=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e82e9cdu,0x3f7e6938u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc021cb10u,0xc038fa59u,0x00000000u,0x00000000u)));r9.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40455554u,0x402c094eu,0xc970f0f1u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e556b87u,0x4970f0f1u,0x00000000u)));r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue43.w;
vec4 nativeValue44=fma((r9).xyzx,(r0).wwww,(r10).xyzx);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f1ddde3u,0x3f7fffefu,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue49.xyz;
vec4 nativeValue50=fract((r10).xyzx);r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r9).xyxx)+((r9).xyxx);r9.xy=nativeValue52.xy;
vec4 nativeValue53=((r9).yyyy)+((r9).xxxx);r7.y=nativeValue53.y;
vec4 nativeValue54=sourceSat(fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).yyyy));r7.y=nativeValue54.y;
vec4 nativeValue55=fma((r7).yyyy,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r7.y=nativeValue55.y;
vec4 nativeValue56=((r0).yyyy)*((r7).yyyy);r9.x=nativeValue56.x;
vec4 nativeValue57=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3eb0f755u,0x42669b5fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf24fb87u,0xc3105203u,0x00000000u)));r10.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r0).zzzz,uintBitsToFloat(uvec4(0x422b6db7u,0x3e92c42fu,0x42e7a70cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e605fu,0xc1e942d6u,0x00000000u)));r11.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r10).xyzx,(r0).wwww,(r11).xyzx);r10.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3cbf24d9u,0x3f2c5f8du,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue64.xyz;
vec4 nativeValue65=fract((r11).xyzx);r11.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r10).xyzx)*((r11).xyzx);r10.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r10).xyxx)+((r10).xyxx);r10.xy=nativeValue67.xy;
vec4 nativeValue68=((r10).yyyy)+((r10).xxxx);r0.y=nativeValue68.y;
vec4 nativeValue69=sourceSat(fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r9.y=nativeValue69.y;
vec4 nativeValue70=fma((r0).zzzz,uintBitsToFloat(uvec4(0x44777b6cu,0xbe76cacdu,0x3f800000u,0xbf13fa4cu)),uintBitsToFloat(uvec4(0xc33ceda5u,0x3f268933u,0x3f800000u,0x3e2c8f32u)));r10.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r10).xxxy,(r0).wwww,(r10).zzzw);r0.yw=nativeValue71.yw;
vec4 nativeValue72=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3dfc9603u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r10).yzyy)+((r10).xyxx);r10.xy=nativeValue74.xy;
vec4 nativeValue75=((r10).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r10.xy=nativeValue75.xy;
vec4 nativeValue76=((r10).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue76.xy;
vec4 nativeValue77=fract((r10).xyxx);r10.xy=nativeValue77.xy;
vec4 nativeValue78=((r0).yywy)*((r10).xxyx);r0.yz=nativeValue78.yz;
vec4 nativeValue79=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue79.yz;
vec4 nativeValue80=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue80.y;
vec4 nativeValue81=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41980000u,0x41980000u,0x41980000u,0x41980000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.z=nativeValue81.z;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.y=nativeValue82.y;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue83.x;
vec4 nativeValue84=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3dcccccdu,0x00000000u));r7.zw=nativeValue84.zw;
uint nativeUavAddress85=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r7).zzxw;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue86.xyzw;
uint nativeUavAddress87=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r1).xyzw;
uint nativeUavAddress88=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r3).xyzw;
vec4 nativeValue89=fma((r4).yyyx,uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x3f800000u)),uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0x00000000u,0x00000000u)));r6.xw=nativeValue89.xw;
uint nativeUavAddress90=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r6).xyzw;
vec4 nativeValue91=(r4).zzzz;r8.w=nativeValue91.w;
uint nativeUavAddress92=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r8).xyzw;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue93.yzw;
vec4 nativeValue94=(r4).wwww;r9.w=nativeValue94.w;
uint nativeUavAddress95=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r9).xyzw;
vec4 nativeValue96=(r7).xxxx;r4.x=nativeValue96.x;
vec4 nativeValue97=(r5).xxxy;r4.zw=nativeValue97.zw;
uint nativeUavAddress98=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r4).xyzw;
vec4 nativeValue99=(r5).zwzz;r2.xy=nativeValue99.xy;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue100.w;
uint nativeUavAddress101=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
