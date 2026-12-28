#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[181];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r1.x=nativeValue10.x;
vec4 nativeValue11=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue11.y;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue12.y;
vec4 nativeValue13=((C_cb0[22]).xxxx)/((r3).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)+((r2).wwww);r4.w=nativeValue14.w;
vec4 nativeValue15=((r3).wwww)*((r4).wwww);r5.w=nativeValue15.w;
vec4 nativeValue16=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r6).xyzx);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r6).xyzx);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)+((C_cb0[28]).xyzx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=(-((r2).xyzx))+((r6).xyzx);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue21.y;
vec4 nativeValue22=sqrt((r0).yyyy);r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).wwww)+(-((C_cb0[13]).xxxx));r0.w=nativeValue23.w;
vec4 nativeValue24=(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3d00adfdu,0x00000000u,0x00000000u)))*((C_cb0[22]).xxxx);r8.xy=nativeValue24.xy;
vec4 nativeValue25=inversesqrt((r0).yyyy);r0.y=nativeValue25.y;
vec4 nativeValue26=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r0).wwww)));r0.y=nativeValue29.y;
vec4 nativeValue30=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r7).xyzx,(r8).xxxx,(r2).xyzx);r2.xyz=nativeValue32.xyz;
vec4 nativeAngle33=(r8).yyyy;
vec4 nativeValue33=sin(nativeAngle33);r7.x=nativeValue33.x;
vec4 nativeValue34=cos(nativeAngle33);r8.x=nativeValue34.x;
vec4 nativeValue35=((r7).xxxx)*(uintBitsToFloat(uvec4(0xbf13cd3au,0x3f13cd3au,0x3f13cd3au,0x00000000u)));r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=(-((r6).xxyz))+((r2).xxyz);r8.yzw=nativeValue36.yzw;
vec4 nativeValue37=(-((r7).zzxz))*((r8).wyzw);r9.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r8).zwyz,-((r7).zxzz),-((r9).xyzx));r9.xyz=nativeValue38.xyz;
vec4 nativeValue39=vec4(dot(((r8).yzwy).xyz,(-((r7).xzzx)).xyz));r0.y=nativeValue39.y;
vec4 nativeValue40=-((r0).yyyy);r9.w=nativeValue40.w;
vec4 nativeValue41=((r8).yzwy)*((r8).xxxx);r10.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue42.w;
vec4 nativeValue43=((r9).xyzw)+((r10).xyzw);r9.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r7).zzxz)*((r9).yyzx);r8.yzw=nativeValue44.yzw;
vec4 nativeValue45=fma((r7).zzzx,(r9).zzxy,-((r8).yyzw));r8.yzw=nativeValue45.yzw;
vec4 nativeValue46=fma((r8).xxxx,(r9).xyzx,(r8).yzwy);r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r9).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r6).xyzx)+((r7).xyzx);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=(-((r2).xyzx))+((r6).xyzx);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=sourceMax(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)),(C_cb0[22]).xxxx);r0.y=nativeValue50.y;
vec4 nativeValue51=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r6).xyzx,(C_cb0[22]).xxxx,(r2).xyzx);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3d088889u,0x3d088889u,0x3d088889u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x00000000u)),(r7).xyzx);r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r5).xyzx,(C_cb0[161]).xxxx,(r2).xyzx);r4.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r3).xxxx)*((C_cb0[180]).xxxx);r0.y=nativeValue63.y;
vec4 nativeValue64=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue64.y;
uint nativeUavAddress65=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r5).xyzw;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue66.yzw;
uint nativeUavAddress67=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r4).xyzw;
uint nativeUavAddress68=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r3).xyzw;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.yzw=nativeValue69.yzw;
uint nativeUavAddress70=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
