#version 430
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r0.x=nativeValue0.x;
vec4 nativeValue1=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r0).xxxx)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx)))));r0.y=nativeValue2.y;
vec4 nativeValue3=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r0.z=nativeValue3.z;
vec4 nativeValue4=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue4.w;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r1.x=nativeValue5.x;
vec4 nativeValue6=mix((v4).xxxx,(r1).xxxx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r1.x=nativeValue6.x;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r0.y=nativeValue8.y;
vec4 nativeValue9=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r1).xxxx),floatBitsToUint((r0).yyyy)));r0.y=nativeValue9.y;
vec4 nativeValue10=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).yyyy)).xyzw);r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=mix((r0).xxxx,(r1).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(floatBitsToUint((r0).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r1.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r0).xxxx)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r2.xy=nativeValue13.xy;
if(floatBitsToUint((r0).zzzz).x!=0u){
vec4 nativeValue14=vec4(floatBitsToUint((r1).zzwz));r0.xz=nativeValue14.xz;
vec4 nativeValue15=((r0).xxzx)*(uintBitsToFloat(uvec4(0x3b808081u,0x00000000u,0x3b808081u,0x00000000u)));r0.xz=nativeValue15.xz;
vec4 nativeValue16=(C_cb1[int(floatBitsToInt(r1).x)+8]).wwww;r3.x=nativeValue16.x;
vec4 nativeValue17=(C_cb1[int(floatBitsToInt(r2).x)+8]).wwww;r3.y=nativeValue17.y;
vec4 nativeValue18=(C_cb1[int(floatBitsToInt(r2).y)+8]).wwww;r3.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat(floatBitsToUint((r1).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r1.z=nativeValue19.z;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000003u,0x00000000u,0x00000003u)))*floatBitsToUint((r1).yyyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000000u,0x00000002u))));r1.yw=nativeValue20.yw;
vec4 nativeValue21=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).z)+8]).xyzx);r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).z)+8]).wwww);r5.x=nativeValue22.x;
vec4 nativeValue23=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).y)+8]).wwww);r5.y=nativeValue23.y;
vec4 nativeValue24=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).w)+8]).wwww);r5.z=nativeValue24.z;
vec4 nativeValue25=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).y)+8]).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).w)+8]).xxyz);r1.yzw=nativeValue26.yzw;
vec4 nativeValue27=fma((C_cb1[int(floatBitsToInt(r1).x)+8]).xyzx,(r0).xxxx,(r4).xyzx);r4.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((r3).xyzx,(r0).xxxx,(r5).xyzx);r3.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((C_cb1[int(floatBitsToInt(r2).x)+8]).xyzx,(r0).xxxx,(r6).xyzx);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx,(r0).xxxx,(r1).yzwy);r6.xyz=nativeValue30.xyz;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).xxxx)).xyzw);r0.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzw));r0.zw=nativeValue33.zw;
vec4 nativeValue34=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3b808081u,0x3b808081u)));r0.zw=nativeValue34.zw;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).xxyx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000003u,0x00000003u,0x00000000u))));r1.yz=nativeValue35.yz;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((r0).xxyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u))));r7.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).y)+8]).wwww);r8.x=nativeValue37.x;
vec4 nativeValue38=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r7).x)+8]).wwww);r8.y=nativeValue38.y;
vec4 nativeValue39=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r7).y)+8]).wwww);r8.z=nativeValue39.z;
vec4 nativeValue40=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r1).y)+8]).xyzx,(r4).xyzx);r9.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r3).xyzx)+((r8).xyzx);r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r7).x)+8]).xyzx,(r5).xyzx);r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r7).y)+8]).xyzx,(r6).xyzx);r0.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r0).wwww)*((C_cb1[int(floatBitsToInt(r1).z)+8]).wwww);r11.x=nativeValue44.x;
vec4 nativeValue45=((r0).wwww)*((C_cb1[int(floatBitsToInt(r7).z)+8]).wwww);r11.y=nativeValue45.y;
vec4 nativeValue46=((r0).wwww)*((C_cb1[int(floatBitsToInt(r7).w)+8]).wwww);r11.z=nativeValue46.z;
vec4 nativeValue47=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r1).z)+8]).xyzx,(r9).xyzx);r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r8).xyzx)+((r11).xyzx);r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r7).z)+8]).xyzx,(r10).xyzx);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r7).w)+8]).xyzx,(r0).xyzx);r6.xyz=nativeValue50.xyz;
}
}else{
vec4 nativeValue51=(C_cb1[int(floatBitsToInt(r1).x)+8]).xyzx;r4.xyz=nativeValue51.xyz;
vec4 nativeValue52=(C_cb1[int(floatBitsToInt(r1).x)+8]).wwww;r3.x=nativeValue52.x;
vec4 nativeValue53=(C_cb1[int(floatBitsToInt(r2).x)+8]).wwww;r3.y=nativeValue53.y;
vec4 nativeValue54=(C_cb1[int(floatBitsToInt(r2).y)+8]).wwww;r3.z=nativeValue54.z;
vec4 nativeValue55=(C_cb1[int(floatBitsToInt(r2).x)+8]).xyzx;r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=(C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx;r6.xyz=nativeValue56.xyz;
}
vec4 nativeValue57=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r0.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r3).xyzx)+((C_cb12[15]).xyzx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=(r1).xxxx;r4.w=nativeValue59.w;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r0.w=nativeValue60.w;
vec4 nativeValue61=vec4(dot(((r4).xyzw).xyzw,((r0).xyzw).xyzw));r2.x=nativeValue61.x;
vec4 nativeValue62=(r1).yyyy;r5.w=nativeValue62.w;
vec4 nativeValue63=vec4(dot(((r5).xyzw).xyzw,((r0).xyzw).xyzw));r2.y=nativeValue63.y;
vec4 nativeValue64=(r1).zzzz;r6.w=nativeValue64.w;
vec4 nativeValue65=vec4(dot(((r6).xyzw).xyzw,((r0).xyzw).xyzw));r2.z=nativeValue65.z;
vec4 nativeValue66=((r2).yyyy)*((C_cb12[1]).xyzw);r0.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((C_cb12[0]).xyzw,(r2).xxxx,(r0).xyzw);r0.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((C_cb12[2]).xyzw,(r2).zzzz,(r0).xyzw);r0.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r0).xyzw)+((C_cb12[14]).xyzw);r0.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((v3).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue70.xy;
vec4 nativeValue71=((r2).xyzx)+((C_cb12[7]).xyzx);o1.xyz=nativeValue71.xyz;
vec4 nativeValue72=sourceLoad_t2(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))).xyzw;r1.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r0).xyxx)/((r0).wwww);r0.xy=nativeValue73.xy;
vec4 nativeValue74=fma((r1).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),(r1).zwzz);r1.xy=nativeValue74.xy;
vec4 nativeValue75=fma((r0).xxxx,(r1).zzzz,(r1).xxxx);r0.x=nativeValue75.x;
vec4 nativeValue76=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue76.x;
vec4 nativeValue77=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue77.x;
vec4 nativeValue78=fma((r0).yyyy,(r1).wwww,-((r0).xxxx));r2.y=nativeValue78.y;
vec4 nativeValue79=((r0).wwww)*((r2).xyxx);o2.xy=nativeValue79.xy;
vec4 nativeValue80=(r0).zzzw;o2.zw=nativeValue80.zw;
return;
}

in vec4 Attribute_POSITION0;
in vec4 Attribute_TEXCOORD0;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Attribute_POSITION0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2);Native_TEXCOORD0.xy=o0.xy;Native_TEXCOORD1.xyz=o1.xyz;gl_Position=vec4(o2.x,-o2.y,2.0*o2.z-o2.w,o2.w);}
