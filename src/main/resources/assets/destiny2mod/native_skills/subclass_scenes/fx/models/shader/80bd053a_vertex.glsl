#version 430
uniform vec4 C_cb0[2];
uniform vec4 C_cb12[16];
uniform vec4 C_cb1[24];
uniform usamplerBuffer C_t1_load;uniform uvec4 C_t1_outOfBounds;
uvec4 sourceLoad_t1(uvec4 address){if(address.x>=uint(textureSize(C_t1_load)))return C_t1_outOfBounds;return texelFetch(C_t1_load,int(address.x));}
uniform sampler2D C_t2_load;uniform int C_t2_mipCount;uniform vec4 C_t2_outOfBounds;
vec4 sourceLoad_t2(uvec4 address){if(address.w>=uint(C_t2_mipCount))return C_t2_outOfBounds;ivec2 extent=textureSize(C_t2_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t2_outOfBounds;return texelFetch(C_t2_load,ivec2(address.xy),int(address.w));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
vec4 nativeValue0=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=((r0).xyzx)+(-((C_cb0[1]).xyzx));r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb0[0]).xyzx,(r0).xyzx,(C_cb0[1]).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r1.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r1).xxxx));r1.x=nativeValue4.x;
vec4 nativeValue5=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r1).xxxx)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xxxx)))));r1.y=nativeValue5.y;
vec4 nativeValue6=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r1.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r1.w=nativeValue7.w;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r2.x=nativeValue8.x;
vec4 nativeValue9=mix((v4).xxxx,(r2).xxxx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r2.x=nativeValue9.x;
vec4 nativeValue10=uintBitsToFloat((floatBitsToUint((r1).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r1.y=nativeValue10.y;
vec4 nativeValue11=uintBitsToFloat((floatBitsToUint((r1).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r1.y=nativeValue11.y;
vec4 nativeValue12=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r2).xxxx),floatBitsToUint((r1).yyyy)));r1.y=nativeValue12.y;
vec4 nativeValue13=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).yyyy)).xyzw);r2.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=mix((r1).xxxx,(r2).xxxx,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat(floatBitsToUint((r1).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r2.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r1).xxxx)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r3.xy=nativeValue16.xy;
if(floatBitsToUint((r1).zzzz).x!=0u){
vec4 nativeValue17=vec4(floatBitsToUint((r2).zzwz));r1.xz=nativeValue17.xz;
vec4 nativeValue18=((r1).xxzx)*(uintBitsToFloat(uvec4(0x3b808081u,0x00000000u,0x3b808081u,0x00000000u)));r1.xz=nativeValue18.xz;
vec4 nativeValue19=(C_cb1[int(floatBitsToInt(r2).x)+8]).wwww;r4.x=nativeValue19.x;
vec4 nativeValue20=(C_cb1[int(floatBitsToInt(r3).x)+8]).wwww;r4.y=nativeValue20.y;
vec4 nativeValue21=(C_cb1[int(floatBitsToInt(r3).y)+8]).wwww;r4.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(floatBitsToUint((r2).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r2.z=nativeValue22.z;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000003u,0x00000000u,0x00000003u)))*floatBitsToUint((r2).yyyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000000u,0x00000002u))));r2.yw=nativeValue23.yw;
vec4 nativeValue24=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r2).z)+8]).wwww);r6.x=nativeValue25.x;
vec4 nativeValue26=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r2).y)+8]).wwww);r6.y=nativeValue26.y;
vec4 nativeValue27=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r2).w)+8]).wwww);r6.z=nativeValue27.z;
vec4 nativeValue28=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r2).w)+8]).xxyz);r2.yzw=nativeValue29.yzw;
vec4 nativeValue30=fma((C_cb1[int(floatBitsToInt(r2).x)+8]).xyzx,(r1).xxxx,(r5).xyzx);r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r4).xyzx,(r1).xxxx,(r6).xyzx);r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((C_cb1[int(floatBitsToInt(r3).x)+8]).xyzx,(r1).xxxx,(r7).xyzx);r6.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((C_cb1[int(floatBitsToInt(r3).y)+8]).xyzx,(r1).xxxx,(r2).yzwy);r7.xyz=nativeValue33.xyz;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r1).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).xxxx)).xyzw);r1.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=vec4(floatBitsToUint((r1).zzzw));r1.zw=nativeValue36.zw;
vec4 nativeValue37=((r1).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3b808081u,0x3b808081u)));r1.zw=nativeValue37.zw;
vec4 nativeValue38=uintBitsToFloat(floatBitsToUint((r1).xxyx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000003u,0x00000003u,0x00000000u))));r2.yz=nativeValue38.yz;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((r1).xxyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u))));r8.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r2).y)+8]).wwww);r9.x=nativeValue40.x;
vec4 nativeValue41=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r8).x)+8]).wwww);r9.y=nativeValue41.y;
vec4 nativeValue42=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r8).y)+8]).wwww);r9.z=nativeValue42.z;
vec4 nativeValue43=fma((r1).zzzz,(C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx,(r5).xyzx);r10.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r4).xyzx)+((r9).xyzx);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r1).zzzz,(C_cb1[int(floatBitsToInt(r8).x)+8]).xyzx,(r6).xyzx);r11.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r1).zzzz,(C_cb1[int(floatBitsToInt(r8).y)+8]).xyzx,(r7).xyzx);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r1).wwww)*((C_cb1[int(floatBitsToInt(r2).z)+8]).wwww);r12.x=nativeValue47.x;
vec4 nativeValue48=((r1).wwww)*((C_cb1[int(floatBitsToInt(r8).z)+8]).wwww);r12.y=nativeValue48.y;
vec4 nativeValue49=((r1).wwww)*((C_cb1[int(floatBitsToInt(r8).w)+8]).wwww);r12.z=nativeValue49.z;
vec4 nativeValue50=fma((r1).wwww,(C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx,(r10).xyzx);r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r9).xyzx)+((r12).xyzx);r4.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r1).wwww,(C_cb1[int(floatBitsToInt(r8).z)+8]).xyzx,(r11).xyzx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r1).wwww,(C_cb1[int(floatBitsToInt(r8).w)+8]).xyzx,(r1).xyzx);r7.xyz=nativeValue53.xyz;
}
}else{
vec4 nativeValue54=(C_cb1[int(floatBitsToInt(r2).x)+8]).xyzx;r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=(C_cb1[int(floatBitsToInt(r2).x)+8]).wwww;r4.x=nativeValue55.x;
vec4 nativeValue56=(C_cb1[int(floatBitsToInt(r3).x)+8]).wwww;r4.y=nativeValue56.y;
vec4 nativeValue57=(C_cb1[int(floatBitsToInt(r3).y)+8]).wwww;r4.z=nativeValue57.z;
vec4 nativeValue58=(C_cb1[int(floatBitsToInt(r3).x)+8]).xyzx;r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=(C_cb1[int(floatBitsToInt(r3).y)+8]).xyzx;r7.xyz=nativeValue59.xyz;
}
vec4 nativeValue60=((r4).xyzx)+((C_cb12[15]).xyzx);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=(r1).xxxx;r5.w=nativeValue61.w;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r0.w=nativeValue62.w;
vec4 nativeValue63=vec4(dot(((r5).xyzw).xyzw,((r0).xyzw).xyzw));r2.x=nativeValue63.x;
vec4 nativeValue64=(r1).yyyy;r6.w=nativeValue64.w;
vec4 nativeValue65=vec4(dot(((r6).xyzw).xyzw,((r0).xyzw).xyzw));r2.y=nativeValue65.y;
vec4 nativeValue66=(r1).zzzz;r7.w=nativeValue66.w;
vec4 nativeValue67=vec4(dot(((r7).xyzw).xyzw,((r0).xyzw).xyzw));r2.z=nativeValue67.z;
vec4 nativeValue68=((r2).yyyy)*((C_cb12[1]).xyzw);r0.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((C_cb12[0]).xyzw,(r2).xxxx,(r0).xyzw);r0.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((C_cb12[2]).xyzw,(r2).zzzz,(r0).xyzw);r0.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r0).xyzw)+((C_cb12[14]).xyzw);r0.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((v3).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue72.xy;
vec4 nativeValue73=((r2).xyzx)+((C_cb12[7]).xyzx);o1.xyz=nativeValue73.xyz;
vec4 nativeValue74=sourceLoad_t2(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))).xyzw;r1.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r0).xyxx)/((r0).wwww);r0.xy=nativeValue75.xy;
vec4 nativeValue76=fma((r1).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),(r1).zwzz);r1.xy=nativeValue76.xy;
vec4 nativeValue77=fma((r0).xxxx,(r1).zzzz,(r1).xxxx);r0.x=nativeValue77.x;
vec4 nativeValue78=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue78.x;
vec4 nativeValue79=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue79.x;
vec4 nativeValue80=fma((r0).yyyy,(r1).wwww,-((r0).xxxx));r2.y=nativeValue80.y;
vec4 nativeValue81=((r0).wwww)*((r2).xyxx);o2.xy=nativeValue81.xy;
vec4 nativeValue82=(r0).zzzw;o2.zw=nativeValue82.zw;
return;
}

in vec4 Attribute_POSITION0;
in vec4 Attribute_TEXCOORD0;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Attribute_POSITION0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2);Native_TEXCOORD0.xy=o0.xy;Native_TEXCOORD1.xyz=o1.xyz;gl_Position=vec4(o2.x,-o2.y,2.0*o2.z-o2.w,o2.w);}
