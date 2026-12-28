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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yxzw;r4.y=nativeValue11.y;
vec4 nativeValue12=sourceSat((r1).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*(uintBitsToFloat(uvec4(0x404415cau,0x404415cau,0x404415cau,0x404415cau)));r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f882b95u,0xbdba2e7fu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc0482b91u,0xbf68ba30u,0x00000000u,0x00000000u)));r5.xy=nativeValue14.xy;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue15.w;
vec4 nativeValue16=sourceSat(fma((r5).xxxx,(r0).wwww,(r0).zzzz));r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf333333u,0x00000000u,0xbf333333u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x3f800000u)));r5.xzw=nativeValue17.xzw;
vec4 nativeValue18=sourceSat((r3).wwww);r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbe4739f3u,0x419b2574u,0x00000000u,0x424f8348u)),uintBitsToFloat(uvec4(0xbf1e5519u,0xc2620b70u,0x3f800000u,0xc16c2a38u)));r6.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r0).zzzz)*((r0).zzzz);r7.x=nativeValue20.x;
vec4 nativeValue21=fma((r6).xyxx,(r7).xxxx,(r6).zwzz);r6.xy=nativeValue21.xy;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f4da73bu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue24.zw;
vec4 nativeValue25=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue25.zw;
vec4 nativeValue26=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue26.zw;
vec4 nativeValue27=fract((r6).zzzw);r6.zw=nativeValue27.zw;
vec4 nativeValue28=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue28.xy;
vec4 nativeValue29=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue29.xy;
vec4 nativeValue30=sourceSat(((r6).yyyy)+((r6).xxxx));r0.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3fc00000u,0xbf400000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3fe00000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r5).xzwx)*((r6).xyzx);r6.xyz=nativeValue32.xyz;
vec4 nativeValue33=sourceSat((r4).yyyy);r0.z=nativeValue33.z;
vec4 nativeValue34=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r0).wwww);r5.x=nativeValue34.x;
vec4 nativeValue35=sourceSat(((r5).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r7.y=nativeValue35.y;
vec4 nativeValue36=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3c4cccccu,0x00000000u,0x41c80000u,0x00000000u)),uintBitsToFloat(uvec4(0x3bf5c28fu,0x00000000u,0x41a00000u,0x00000000u)));r5.xz=nativeValue36.xz;
vec4 nativeValue37=fma((r5).yyyy,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue37.z;
vec4 nativeValue38=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue38.z;
vec4 nativeValue39=((r0).zzzz)*((r5).zzzz);r7.z=nativeValue39.z;
vec4 nativeValue40=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ff97dd0u,0x3ff97dd0u,0x3ff97dd0u,0x3ff97dd0u)));r0.z=nativeValue40.z;
vec4 nativeValue41=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ec30ea2u,0x3ec30ea2u,0x3ec30ea2u,0x3ec30ea2u)),uintBitsToFloat(uvec4(0xbfaa4178u,0xbfaa4178u,0xbfaa4178u,0xbfaa4178u)));r0.y=nativeValue41.y;
vec4 nativeValue42=sourceSat(fma((r0).yyyy,(r0).wwww,(r0).zzzz));r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).yyyy)+(uintBitsToFloat(uvec4(0x80000000u,0xbf000000u,0x80000000u,0xbf000000u)));r8.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=sourceSat(((r8).xyzw)+((r8).xyzw));r8.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r8).xyzw)*(uintBitsToFloat(uvec4(0xbee7bd8cu,0xba59d777u,0xbe3850dfu,0xbdcf8e7eu)));r9.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r8).wwww)*(uintBitsToFloat(uvec4(0xbe05f1bfu,0xbe05f1bfu,0xbe05f1bfu,0xbe05f1bfu)));r8.z=nativeValue46.z;
vec4 nativeValue47=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r9).xyxx).xy));r8.x=nativeValue47.x;
vec4 nativeValue48=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r9).zwzz).xy));r8.y=nativeValue48.y;
vec4 nativeValue49=((r8).xyzx)+(uintBitsToFloat(uvec4(0x3f016712u,0x3eec2b52u,0x3f800000u,0x00000000u)));r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue50.x;
uint nativeUavAddress51=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress51<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress51]=(r1).xyzw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue52.xyzw;
uint nativeUavAddress53=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress53<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress53]=(r2).xyzw;
vec4 nativeValue54=(r3).xxxx;r6.w=nativeValue54.w;
uint nativeUavAddress55=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r6).xyzw;
vec4 nativeValue56=(r3).yyyy;r8.w=nativeValue56.w;
uint nativeUavAddress57=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress57<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress57]=(r8).xyzw;
vec4 nativeValue58=(r5).xxxx;r7.x=nativeValue58.x;
vec4 nativeValue59=(r3).zzzz;r7.w=nativeValue59.w;
uint nativeUavAddress60=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r7).xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue61.y;
vec4 nativeValue62=(r3).wwww;r4.x=nativeValue62.x;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue63.zw;
uint nativeUavAddress64=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress64<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress64]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
