#version 430
uniform vec4 C_cb0[4];
uniform vec4 C_cb12[16];
uniform vec4 C_cb1[24];
uniform usamplerBuffer C_t1_load;uniform uvec4 C_t1_outOfBounds;
uvec4 sourceLoad_t1(uvec4 address){if(address.x>=uint(textureSize(C_t1_load)))return C_t1_outOfBounds;return texelFetch(C_t1_load,int(address.x));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=uintBitsToFloat(uvec4(lessThan((C_cb0[3]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue0.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyz=nativeValue5.xyz;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x00000000u));o4.xyz=nativeValue6.xyz;
}else{
vec4 nativeValue7=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r0.x=nativeValue7.x;
vec4 nativeValue8=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue8.x;
vec4 nativeValue9=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r0).xxxx)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx)))));r0.y=nativeValue9.y;
vec4 nativeValue10=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r0.z=nativeValue10.z;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r1.x=nativeValue12.x;
vec4 nativeValue13=mix((v4).xxxx,(r1).xxxx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r1.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.y=nativeValue14.y;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r0.y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r1).xxxx),floatBitsToUint((r0).yyyy)));r0.y=nativeValue16.y;
vec4 nativeValue17=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).yyyy)).xyzw);r1.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=mix((r0).xxxx,(r1).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat(floatBitsToUint((r0).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r1.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r0).xxxx)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r2.xy=nativeValue20.xy;
if(floatBitsToUint((r0).zzzz).x!=0u){
vec4 nativeValue21=vec4(floatBitsToUint((r1).zzwz));r0.xz=nativeValue21.xz;
vec4 nativeValue22=((r0).xxzx)*(uintBitsToFloat(uvec4(0x3b808081u,0x00000000u,0x3b808081u,0x00000000u)));r0.xz=nativeValue22.xz;
vec4 nativeValue23=(C_cb1[int(floatBitsToInt(r1).x)+8]).wwww;r3.x=nativeValue23.x;
vec4 nativeValue24=(C_cb1[int(floatBitsToInt(r2).x)+8]).wwww;r3.y=nativeValue24.y;
vec4 nativeValue25=(C_cb1[int(floatBitsToInt(r2).y)+8]).wwww;r3.z=nativeValue25.z;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r1).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r1.z=nativeValue26.z;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000003u,0x00000000u,0x00000003u)))*floatBitsToUint((r1).yyyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000000u,0x00000002u))));r1.yw=nativeValue27.yw;
vec4 nativeValue28=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).z)+8]).xyzx);r4.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).z)+8]).wwww);r5.x=nativeValue29.x;
vec4 nativeValue30=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).y)+8]).wwww);r5.y=nativeValue30.y;
vec4 nativeValue31=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).w)+8]).wwww);r5.z=nativeValue31.z;
vec4 nativeValue32=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).y)+8]).xyzx);r6.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).w)+8]).xxyz);r1.yzw=nativeValue33.yzw;
vec4 nativeValue34=fma((C_cb1[int(floatBitsToInt(r1).x)+8]).xyzx,(r0).xxxx,(r4).xyzx);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r3).xyzx,(r0).xxxx,(r5).xyzx);r3.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((C_cb1[int(floatBitsToInt(r2).x)+8]).xyzx,(r0).xxxx,(r6).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx,(r0).xxxx,(r1).yzwy);r6.xyz=nativeValue37.xyz;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).xxxx)).xyzw);r0.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=vec4(floatBitsToUint((r0).zzzw));r0.zw=nativeValue40.zw;
vec4 nativeValue41=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3b808081u,0x3b808081u)));r0.zw=nativeValue41.zw;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).xxyx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000003u,0x00000003u,0x00000000u))));r1.yz=nativeValue42.yz;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((r0).xxyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u))));r7.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r1).y)+8]).wwww);r8.x=nativeValue44.x;
vec4 nativeValue45=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r7).x)+8]).wwww);r8.y=nativeValue45.y;
vec4 nativeValue46=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r7).y)+8]).wwww);r8.z=nativeValue46.z;
vec4 nativeValue47=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r1).y)+8]).xyzx,(r4).xyzx);r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r3).xyzx)+((r8).xyzx);r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r7).x)+8]).xyzx,(r5).xyzx);r10.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r7).y)+8]).xyzx,(r6).xyzx);r0.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r0).wwww)*((C_cb1[int(floatBitsToInt(r1).z)+8]).wwww);r11.x=nativeValue51.x;
vec4 nativeValue52=((r0).wwww)*((C_cb1[int(floatBitsToInt(r7).z)+8]).wwww);r11.y=nativeValue52.y;
vec4 nativeValue53=((r0).wwww)*((C_cb1[int(floatBitsToInt(r7).w)+8]).wwww);r11.z=nativeValue53.z;
vec4 nativeValue54=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r1).z)+8]).xyzx,(r9).xyzx);r4.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r8).xyzx)+((r11).xyzx);r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r7).z)+8]).xyzx,(r10).xyzx);r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r7).w)+8]).xyzx,(r0).xyzx);r6.xyz=nativeValue57.xyz;
}
}else{
vec4 nativeValue58=(C_cb1[int(floatBitsToInt(r1).x)+8]).xyzx;r4.xyz=nativeValue58.xyz;
vec4 nativeValue59=(C_cb1[int(floatBitsToInt(r1).x)+8]).wwww;r3.x=nativeValue59.x;
vec4 nativeValue60=(C_cb1[int(floatBitsToInt(r2).x)+8]).wwww;r3.y=nativeValue60.y;
vec4 nativeValue61=(C_cb1[int(floatBitsToInt(r2).y)+8]).wwww;r3.z=nativeValue61.z;
vec4 nativeValue62=(C_cb1[int(floatBitsToInt(r2).x)+8]).xyzx;r5.xyz=nativeValue62.xyz;
vec4 nativeValue63=(C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx;r6.xyz=nativeValue63.xyz;
}
vec4 nativeValue64=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r0.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r3).xyzx)+((C_cb12[15]).xyzx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=(r1).xxxx;r4.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r0.w=nativeValue67.w;
vec4 nativeValue68=vec4(dot(((r4).xyzw).xyzw,((r0).xyzw).xyzw));r2.x=nativeValue68.x;
vec4 nativeValue69=(r1).yyyy;r5.w=nativeValue69.w;
vec4 nativeValue70=vec4(dot(((r5).xyzw).xyzw,((r0).xyzw).xyzw));r2.y=nativeValue70.y;
vec4 nativeValue71=(r1).zzzz;r6.w=nativeValue71.w;
vec4 nativeValue72=vec4(dot(((r6).xyzw).xyzw,((r0).xyzw).xyzw));r2.z=nativeValue72.z;
vec4 nativeValue73=((r2).yyyy)*((C_cb12[1]).xyzw);r0.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((C_cb12[0]).xyzw,(r2).xxxx,(r0).xyzw);r0.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((C_cb12[2]).xyzw,(r2).zzzz,(r0).xyzw);r0.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r0).xyzw)+((C_cb12[14]).xyzw);o5.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue77.x;
vec4 nativeValue78=inversesqrt((r0).xxxx);r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r4).xyzx).xyz,((r0).xyzx).xyz));r1.x=nativeValue80.x;
vec4 nativeValue81=vec4(dot(((r5).xyzx).xyz,((r0).xyzx).xyz));r1.y=nativeValue81.y;
vec4 nativeValue82=vec4(dot(((r6).xyzx).xyz,((r0).xyzx).xyz));r1.z=nativeValue82.z;
vec4 nativeValue83=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.x=nativeValue83.x;
vec4 nativeValue84=inversesqrt((r0).xxxx);r0.x=nativeValue84.x;
vec4 nativeValue85=((r0).xxxx)*((v2).xyzx);r0.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((r4).xyzx).xyz,((r0).xyzx).xyz));r3.z=nativeValue86.z;
vec4 nativeValue87=vec4(dot(((r5).xyzx).xyz,((r0).xyzx).xyz));r3.x=nativeValue87.x;
vec4 nativeValue88=vec4(dot(((r6).xyzx).xyz,((r0).xyzx).xyz));r3.y=nativeValue88.y;
vec4 nativeValue89=((r1).zxyz)*((r3).xyzx);r0.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r1).yzxy,(r3).yzxy,-((r0).xyzx));r0.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r0).xyzx)*((v2).wwww);o2.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);o3.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=sourceSat(((r1).zzzz)*((C_cb1[7]).zzzz));r0.x=nativeValue93.x;
vec4 nativeValue94=sourceSat(((r0).xxxx)+((C_cb1[7]).wwww));o0.w=nativeValue94.w;
vec4 nativeValue95=((r2).xyzx)+((C_cb12[7]).xyzx);r0.xyz=nativeValue95.xyz;
vec4 nativeValue96=(-((C_cb12[7]).xyzx))+((C_cb12[10]).xyzx);r2.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r0).xyzx)+((r2).xyzx);o4.xyz=nativeValue97.xyz;
vec4 nativeValue98=(r1).xyzx;o0.xyz=nativeValue98.xyz;
vec4 nativeValue99=(r3).zxyy;o1.xyzw=nativeValue99.xyzw;
}
return;
}

in vec4 Attribute_POSITION0;
in vec4 Attribute_NORMAL0;
in vec4 Attribute_TANGENT0;
in vec4 Attribute_TEXCOORD0;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v0.xyzw=(Attribute_POSITION0).xyzw;v1.xyzw=(Attribute_NORMAL0).xyzw;v2.xyzw=(Attribute_TANGENT0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyzw=o1.xyzw;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyz=o4.xyz;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
