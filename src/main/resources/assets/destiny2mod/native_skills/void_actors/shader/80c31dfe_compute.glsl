#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[150];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.w=nativeValue14.w;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r0).yyyw));r0.yw=nativeValue15.yw;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue16.y;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r4).zzzz);r0.w=nativeValue17.w;
vec4 nativeValue18=sourceSat((r2).wwww);r5.x=nativeValue18.x;
vec4 nativeValue19=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbe321640u,0xbe321640u,0xbe321640u,0xbe321640u)),uintBitsToFloat(uvec4(0x3f9642c8u,0x3f9642c8u,0x3f9642c8u,0x3f9642c8u)));r5.y=nativeValue19.y;
vec4 nativeValue20=((r5).xxxx)*((r5).xxxx);r5.x=nativeValue20.x;
vec4 nativeValue21=((r5).xxxx)*((r5).yyyy);r5.x=nativeValue21.x;
vec4 nativeValue22=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue22.x;
vec4 nativeValue23=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r5.x=nativeValue23.x;
vec4 nativeValue24=((r0).wwww)+((r1).wwww);r6.w=nativeValue24.w;
vec4 nativeValue25=((C_cb0[26]).xxyz)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r5.yzw=nativeValue25.yzw;
vec4 nativeValue26=fma((C_cb0[25]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r5).yyzw);r5.yzw=nativeValue26.yzw;
vec4 nativeValue27=fma((C_cb0[27]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r5).yyzw);r5.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r5).yyzw)+((C_cb0[28]).xxyz);r5.yzw=nativeValue28.yzw;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).zywz);r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).ywzy);r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r8).xyzx,-((r7).xyzx));r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).wzyw);r8.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r7).xyzx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r7).yyyy)*((C_cb0[26]).xyzx);r8.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((C_cb0[25]).xyxz,(r7).xxxx,(r8).xyxz);r7.xyw=nativeValue37.xyw;
vec4 nativeValue38=fma((C_cb0[27]).xyzx,(r7).zzzz,(r7).xywx);r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r5).xxxx)*((C_cb0[22]).xxxx);r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40490fdbu,0x40490fdbu,0x40490fdbu,0x40490fdbu)));r0.y=nativeValue40.y;
vec4 nativeAngle41=(r0).yyyy;
vec4 nativeValue41=sin(nativeAngle41);r5.x=nativeValue41.x;
vec4 nativeValue42=cos(nativeAngle41);r8.x=nativeValue42.x;
vec4 nativeValue43=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue43.y;
vec4 nativeValue44=inversesqrt((r0).yyyy);r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r5).xxxx)*((r7).xyzx);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r3).xxyz)+(-((r5).yyzw));r8.yzw=nativeValue47.yzw;
vec4 nativeValue48=(-((r7).yzxy))*((r8).wyzw);r9.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r8).zwyz,-((r7).zxyz),-((r9).xyzx));r9.xyz=nativeValue49.xyz;
vec4 nativeValue50=vec4(dot(((r8).yzwy).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue50.y;
vec4 nativeValue51=-((r0).yyyy);r9.w=nativeValue51.w;
vec4 nativeValue52=((r8).yzwy)*((r8).xxxx);r10.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue53.w;
vec4 nativeValue54=((r9).xyzw)+((r10).xyzw);r9.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r7).zzxy)*((r9).yyzx);r8.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r7).yyzx,(r9).zzxy,-((r8).yyzw));r8.yzw=nativeValue56.yzw;
vec4 nativeValue57=fma((r8).xxxx,(r9).xyzx,(r8).yzwy);r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r9).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r5).yzwy)+((r7).xyzx);r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=(-((r3).xyzx))+((r5).xyzx);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=sourceMax(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)),(C_cb0[22]).xxxx);r0.y=nativeValue61.y;
vec4 nativeValue62=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue62.y;
vec4 nativeValue63=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=((C_cb0[5]).yyyy)*((C_cb0[148]).xyzx);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r5).xyzx,(C_cb0[147]).xxxx,(r1).xyzx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=sourceSat((uintBitsToFloat(uvec4(0x40e00000u,0x40e00000u,0x40e00000u,0x40e00000u)))*((C_cb0[149]).xxxx));r0.y=nativeValue67.y;
vec4 nativeValue68=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue68.y;
vec4 nativeValue69=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r6).xyzx,(C_cb0[140]).xxxx,(r3).xyzx);r3.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r3).wwww)*((C_cb0[149]).xxxx);r0.y=nativeValue71.y;
vec4 nativeValue72=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue72.x;
uint nativeUavAddress73=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r6).xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue74.yzw;
uint nativeUavAddress75=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r3).xyzw;
uint nativeUavAddress76=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r4).xyzw;
uint nativeUavAddress77=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
