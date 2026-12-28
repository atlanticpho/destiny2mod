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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r4).zzzz);r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat((r1).wwww);r5.x=nativeValue15.x;
vec4 nativeValue16=((r5).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x401c5c92u,0x401bc615u,0x00000000u)));r5.yz=nativeValue16.yz;
vec4 nativeValue17=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3ede30a9u,0x3eeda07bu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbfef1855u,0xbff42142u,0x00000000u,0x00000000u)));r6.xy=nativeValue17.xy;
vec4 nativeValue18=((r5).xxxx)*((r5).xxxx);r5.x=nativeValue18.x;
vec4 nativeValue19=sourceSat(fma((r6).xyxx,(r5).xxxx,(r5).zyzz));r5.xy=nativeValue19.xy;
vec4 nativeValue20=fma((r5).xyxx,uintBitsToFloat(uvec4(0x41e00000u,0x40800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40e00000u,0xc0a00000u,0x00000000u,0x00000000u)));r5.xy=nativeValue20.xy;
vec4 nativeValue21=sourceSat((C_cb0[6]).yyyy);r5.z=nativeValue21.z;
vec4 nativeValue22=((r5).zzzz)*(uintBitsToFloat(uvec4(0x40112795u,0x40112795u,0x40112795u,0x40112795u)));r5.w=nativeValue22.w;
vec4 nativeValue23=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3e893cacu,0x3e893cacu,0x3e893cacu,0x3e893cacu)),uintBitsToFloat(uvec4(0xbfc49e56u,0xbfc49e56u,0xbfc49e56u,0xbfc49e56u)));r6.x=nativeValue23.x;
vec4 nativeValue24=((r5).zzzz)*((r5).zzzz);r5.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(fma((r6).xxxx,(r5).zzzz,(r5).wwww));r5.z=nativeValue25.z;
vec4 nativeValue26=fma((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f2b851eu,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ea8f5c3u,0x3f800000u)));r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).zwzz)*((r5).xyxx);r5.xy=nativeValue27.xy;
vec4 nativeValue28=((r0).wwww)+((r1).wwww);r6.w=nativeValue28.w;
vec4 nativeValue29=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((C_cb0[27]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r7).xyzx);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r7).xyzx)+((C_cb0[28]).yzxy);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r3).yzxy)+(-((r7).xyzx));r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue34.y;
vec4 nativeValue35=sqrt((r0).yyyy);r0.y=nativeValue35.y;
vec4 nativeValue36=((r5).xyxx)*((C_cb0[22]).xxxx);r5.xy=nativeValue36.xy;
vec4 nativeValue37=vec4(dot((-((r7).xyzx)).xyz,(-((r7).xyzx)).xyz));r0.w=nativeValue37.w;
vec4 nativeValue38=inversesqrt((r0).wwww);r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)*(-((r7).zxyz));r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r5).xxxx)*((r8).xxyz);r5.xzw=nativeValue40.xzw;
vec4 nativeValue41=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue41.y;
vec4 nativeValue42=vec4(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r0).yyyy)))));r0.y=nativeValue42.y;
vec4 nativeValue43=((r7).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0xbf3504f3u,0x00000000u)));r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r7).yzxy,uintBitsToFloat(uvec4(0xbf3504f3u,0x00000000u,0x3f3504f3u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue45.w;
vec4 nativeValue46=inversesqrt((r0).wwww);r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)*((r7).xyzx);r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r5).yyyy)*((r7).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r5).xzwx,(r0).yyyy,(r7).xyzx);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r1).xyzx)+((r5).xyzx);r1.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r3).xyzx)+(-((C_cb0[5]).xyzx));r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=textureLod(C_t1_s1,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r5).xyzx)*((C_cb0[22]).xxxx);r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue56.xyz;
vec4 nativeValue57=(-((r3).yyyx))+((C_cb0[155]).yyyx);r0.yw=nativeValue57.yw;
vec4 nativeValue58=((r0).yyyw)*((C_cb0[155]).wwwz);r0.yw=nativeValue58.yw;
vec4 nativeValue59=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=textureLod(C_t3_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=sourceMax((r7).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue61.y;
vec4 nativeValue62=((r5).xyzw)/((r0).yyyy);r5.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r7).yyyy)/((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=(-((r3).xyzx))+((r5).xyzx);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue65.w;
vec4 nativeValue66=sqrt((r0).wwww);r0.w=nativeValue66.w;
vec4 nativeValue67=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue67.yw;
vec4 nativeValue68=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue68.w;
vec4 nativeValue69=((r0).wwww)/((r1).wwww);r1.w=nativeValue69.w;
vec4 nativeValue70=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue70.w;
vec4 nativeValue71=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue71.w;
vec4 nativeValue72=log2((r1).wwww);r1.w=nativeValue72.w;
vec4 nativeValue73=((r0).yyyy)*((r1).wwww);r0.y=nativeValue73.y;
vec4 nativeValue74=exp2((r0).yyyy);r0.y=nativeValue74.y;
vec4 nativeValue75=((r0).yyyy)*((r7).xxxx);r0.y=nativeValue75.y;
vec4 nativeValue76=((r5).xyzx)/((r0).wwww);r5.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue78.xyz;
vec4 nativeValue79=sourceSat((uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[170]).xxxx));r0.y=nativeValue79.y;
vec4 nativeValue80=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue80.y;
vec4 nativeValue81=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r6).xyzx,(C_cb0[149]).xxxx,(r3).xyzx);r3.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r3).wwww)*((C_cb0[170]).xxxx);r0.y=nativeValue83.y;
vec4 nativeValue84=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue84.x;
uint nativeUavAddress85=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r6).xyzw;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue86.yzw;
uint nativeUavAddress87=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r3).xyzw;
uint nativeUavAddress88=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r4).xyzw;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue89.zw;
uint nativeUavAddress90=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
