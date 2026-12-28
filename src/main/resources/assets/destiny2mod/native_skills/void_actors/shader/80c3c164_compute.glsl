#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[173];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[4];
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
vec4 r0,r1,r2,r3,r4,r5,r6;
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xywz;r1.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[3]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r0).yyyw));r0.yw=nativeValue14.yw;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r1.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r1.z=nativeValue16.z;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r1).zzzz));r1.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r1).zzzz)));r0.w=nativeValue18.w;
vec4 nativeValue19=((C_cb0[22]).xxxx)/((r3).wwww);r1.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((C_cb0[3]).xxxx);r5.x=nativeValue20.x;
vec4 nativeValue21=fma((r5).xxxx,uintBitsToFloat(uvec4(0x4970f0f1u,0x4970f0f1u,0x4970f0f1u,0x4970f0f1u)),uintBitsToFloat(uvec4(0xc8ea7914u,0xc8ea7914u,0xc8ea7914u,0xc8ea7914u)));r5.y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x3ef9209fu,0x00000000u,0x3ef920c0u,0x3f800000u))))*0xffffffffu);r5.xzw=nativeValue22.xzw;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r5).xzxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue23.xyw;
vec4 nativeValue24=((r6).yywy)+((r6).xxyx);r5.xz=nativeValue24.xz;
vec4 nativeValue25=((r5).xxzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x00000000u)));r5.xz=nativeValue25.xz;
vec4 nativeValue26=((r5).xxzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r5.xz=nativeValue26.xz;
vec4 nativeValue27=fract((r5).xxzx);r6.yz=nativeValue27.yz;
vec4 nativeValue28=((r5).yyyy)*((r6).yyyy);r6.x=nativeValue28.x;
vec4 nativeValue29=((r6).xzxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue29.xy;
vec4 nativeValue30=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue30.x;
vec4 nativeValue31=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).xxxx));r5.x=nativeValue31.x;
vec4 nativeValue32=((r5).xxxx)*(uintBitsToFloat(uvec4(0x428c0000u,0x428c0000u,0x428c0000u,0x428c0000u)));r5.x=nativeValue32.x;
vec4 nativeValue33=sourceSat((r4).xxxx);r5.y=nativeValue33.y;
vec4 nativeValue34=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r5.y=nativeValue34.y;
vec4 nativeValue35=((r5).yyyy)*((r5).xxxx);r5.x=nativeValue35.x;
vec4 nativeValue36=((r1).zzzz)+((r2).wwww);r6.w=nativeValue36.w;
vec4 nativeValue37=((C_cb0[26]).xxyz)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r5.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((C_cb0[25]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r5).yyzw);r5.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((C_cb0[27]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r5).yyzw);r5.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r5).yyzw)+((C_cb0[28]).xxyz);r5.yzw=nativeValue40.yzw;
vec4 nativeValue41=(-((r2).xxyz))+((r5).yyzw);r5.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r5).xxxx)*((C_cb0[22]).xxxx);r0.y=nativeValue42.y;
vec4 nativeValue43=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r1.z=nativeValue43.z;
vec4 nativeValue44=inversesqrt((r1).zzzz);r1.z=nativeValue44.z;
vec4 nativeValue45=((r1).zzzz)*((r5).yzwy);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r5).xyzx,(r0).yyyy,(r1).xywx);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=((C_cb0[170]).xxxx)*((C_cb0[171]).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r5).xyzx,uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=sourceSat(((C_cb0[172]).xxxx)+((C_cb0[172]).xxxx));r0.y=nativeValue49.y;
vec4 nativeValue50=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue50.y;
vec4 nativeValue51=((r0).yyyy)*((r1).xyzx);r1.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r1).xyzx,(C_cb0[160]).xxxx,(r2).xyzx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r3).xxxx)*((C_cb0[172]).xxxx);r0.y=nativeValue53.y;
vec4 nativeValue54=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue54.y;
vec4 nativeValue55=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r2).xyzx));r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz));r0.y=nativeValue57.y;
vec4 nativeValue58=-((r0).yyyy);r2.w=nativeValue58.w;
vec4 nativeValue59=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue60.w;
vec4 nativeValue61=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r2).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r5.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r2).xyzx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r2).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r2).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue68.y;
vec4 nativeValue69=sqrt((r0).yyyy);r1.w=nativeValue69.w;
uint nativeUavAddress70=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r1).xyzw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue71.yzw;
uint nativeUavAddress72=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r6).xyzw;
uint nativeUavAddress73=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r3).xyzw;
uint nativeUavAddress74=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
