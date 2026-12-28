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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yxzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r1).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f95f15au,0xbf04826bu,0xc01c71c9u,0x40db332fu)),uintBitsToFloat(uvec4(0xbe2f8ad2u,0x3ffb24c8u,0x3f800000u,0xc0bb332fu)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*((r5).xxxw);r5.xw=nativeValue15.xw;
vec4 nativeValue16=sourceMax((r5).xxxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.xw=nativeValue16.xw;
vec4 nativeValue17=sourceSat(fma((r5).yyyy,(r0).zzzz,(r5).zzzz));r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue18.z;
vec4 nativeValue19=sourceSat((r3).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ea4a4b1u,0x409b05b2u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0760b63u,0x00000000u)));r5.yz=nativeValue20.yz;
vec4 nativeValue21=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f59999au,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue21.xyz;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue22.xyw;
vec4 nativeValue23=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=fract((r7).xyzx);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r5).yyzy)*((r7).xxyx);r5.yz=nativeValue27.yz;
vec4 nativeValue28=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue28.yz;
vec4 nativeValue29=((r5).zzzz)+((r5).yyyy);r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue31.w;
vec4 nativeValue32=fma((r0).wwww,uintBitsToFloat(uvec4(0x443b8000u,0x443b8000u,0x443b8000u,0x443b8000u)),uintBitsToFloat(uvec4(0x437a0000u,0x437a0000u,0x437a0000u,0x437a0000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc093baaau,0x4454e358u,0x00000000u,0x450d6c70u)),uintBitsToFloat(uvec4(0x40a7ac2eu,0xc516a593u,0x00000000u,0xc42ffec8u)));r7.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=fma((r7).xxyx,(r0).zzzz,(r7).zzwz);r5.yz=nativeValue34.yz;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f41b4eeu,0x3f606d40u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=fract((r7).xyzx);r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r5).yyzy)*((r7).xxzx);r7.xz=nativeValue41.xz;
vec4 nativeValue42=((r7).xxyx)+((r7).xxyx);r0.yz=nativeValue42.yz;
vec4 nativeValue43=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue43.y;
vec4 nativeValue44=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*((r0).wwww);r7.x=nativeValue45.x;
vec4 nativeValue46=sourceSat((r4).yyyy);r0.y=nativeValue46.y;
vec4 nativeValue47=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbea5db55u,0x3d16c508u,0x3f32655au,0x00000000u)),uintBitsToFloat(uvec4(0x3ef59c6bu,0x3da2962du,0x3e9b354cu,0x00000000u)));r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue48.x;
uint nativeUavAddress49=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress49<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress49]=(r1).xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue50.xyzw;
uint nativeUavAddress51=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress51<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress51]=(r2).xyzw;
vec4 nativeValue52=(r3).xxxx;r8.w=nativeValue52.w;
uint nativeUavAddress53=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress53<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress53]=(r8).xyzw;
vec4 nativeValue54=(r3).yyyy;r6.x=nativeValue54.x;
vec4 nativeValue55=fma((r5).xxxw,uintBitsToFloat(uvec4(0x00000000u,0xbf333333u,0x00000000u,0xbe4ccccdu)),uintBitsToFloat(uvec4(0x00000000u,0x3f4ccccdu,0x00000000u,0x00000000u)));r6.yw=nativeValue55.yw;
uint nativeUavAddress56=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress56<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress56]=(r6).xyzw;
vec4 nativeValue57=(r3).zzwz;r7.yz=nativeValue57.yz;
vec4 nativeValue58=(r4).yyyy;r7.w=nativeValue58.w;
uint nativeUavAddress59=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress59<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress59]=(r7).xyzw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue60.y;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue61.yzw;
uint nativeUavAddress62=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress62<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress62]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
