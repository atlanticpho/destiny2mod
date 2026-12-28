#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[171];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[3];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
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
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyz=nativeValue9.xyz;
vec4 nativeValue10=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue10.y;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue11.y;
vec4 nativeValue12=((r1).wwww)+((C_cb0[22]).xxxx);r4.w=nativeValue12.w;
vec4 nativeValue13=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r5).xyzx);r5.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((C_cb0[27]).yyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r5).xxyz);r0.yzw=nativeValue15.yzw;
vec4 nativeValue16=((r0).yyzw)+((C_cb0[28]).yyzx);r0.yzw=nativeValue16.yzw;
vec4 nativeValue17=(-((r0).yyzw))+((r2).yyzx);r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.w=nativeValue18.w;
vec4 nativeValue19=sqrt((r1).wwww);r1.w=nativeValue19.w;
vec4 nativeValue20=(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[22]).xxxx);r5.x=nativeValue20.x;
vec4 nativeValue21=vec4(dot((-((r0).yzwy)).xyz,(-((r0).yzwy)).xyz));r5.y=nativeValue21.y;
vec4 nativeValue22=inversesqrt((r5).yyyy);r5.y=nativeValue22.y;
vec4 nativeValue23=(-((r0).wwyz))*((r5).yyyy);r5.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r5).xxxx)*((r5).yzwy);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).wwww))*0xffffffffu);r1.w=nativeValue25.w;
vec4 nativeValue26=vec4(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r1).wwww)))));r1.w=nativeValue26.w;
vec4 nativeValue27=((r0).yzwy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((r0).zzwy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)),-((r6).xxyz));r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r5.w=nativeValue29.w;
vec4 nativeValue30=inversesqrt((r5).wwww);r5.w=nativeValue30.w;
vec4 nativeValue31=((r0).yyzw)*((r5).wwww);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r0).yyzw)*((C_cb0[22]).xxxx);r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=fma((r5).xxyz,(r1).wwww,(r0).yyzw);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)+((r1).xxyz);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r2).xyzx)+(-((C_cb0[4]).xyzx));r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=textureLod(C_t1_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r1).xxyz,(C_cb0[22]).xxxx,(r0).yyzw);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=(-((r2).yxyy))+((C_cb0[155]).yxyy);r1.xy=nativeValue40.xy;
vec4 nativeValue41=((r1).xyxx)*((C_cb0[155]).wzww);r1.xy=nativeValue41.xy;
vec4 nativeValue42=textureLod(C_t2_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=textureLod(C_t3_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceMax((r1).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.z=nativeValue44.z;
vec4 nativeValue45=((r5).xyzw)/((r1).zzzz);r5.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r1).yyyy)/((r1).zzzz);r1.y=nativeValue46.y;
vec4 nativeValue47=(-((r2).xyzx))+((r5).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r1.z=nativeValue48.z;
vec4 nativeValue49=sqrt((r1).zzzz);r1.z=nativeValue49.z;
vec4 nativeValue50=sourceMax((r1).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r1.yz=nativeValue50.yz;
vec4 nativeValue51=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue51.w;
vec4 nativeValue52=((r1).zzzz)/((r1).wwww);r1.w=nativeValue52.w;
vec4 nativeValue53=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue53.w;
vec4 nativeValue54=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue54.w;
vec4 nativeValue55=log2((r1).wwww);r1.w=nativeValue55.w;
vec4 nativeValue56=((r1).wwww)*((r1).yyyy);r1.y=nativeValue56.y;
vec4 nativeValue57=exp2((r1).yyyy);r1.y=nativeValue57.y;
vec4 nativeValue58=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue58.x;
vec4 nativeValue59=((r5).xxyz)/((r1).zzzz);r1.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r1).xxxx)*((r1).yzwy);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r1).xxyz,(C_cb0[22]).xxxx,(r0).yyzw);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=sourceSat((uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[170]).xxxx));r1.x=nativeValue62.x;
vec4 nativeValue63=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue63.x;
vec4 nativeValue64=((r0).yzwy)*((r1).xxxx);r4.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r4).xyzx,(C_cb0[149]).xxxx,(r2).xyzx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r2).wwww)*((C_cb0[170]).xxxx);r0.y=nativeValue66.y;
vec4 nativeValue67=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).xxxx);r3.x=nativeValue67.x;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue68.x;
uint nativeUavAddress69=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r4).xyzw;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue70.yz;
uint nativeUavAddress71=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r2).xyzw;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue72.w;
uint nativeUavAddress73=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
