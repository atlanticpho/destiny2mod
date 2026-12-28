#version 430
uniform vec4 C_cb0[2];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14;
vec4 nativeValue0=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=((r0).xyzx)+(-((C_cb0[1]).xyzx));r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb0[0]).xyzx,(r0).xyzx,(C_cb0[1]).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=sourceMax(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x00000000u)),(C_cb0[0]).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xyzx);r1.xyz=nativeValue4.xyz;
vec4 nativeValue5=((r1).xyzx)*((v1).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=((v2).xyzx)*((C_cb0[0]).xyzx);r2.xyz=nativeValue6.xyz;
vec4 nativeValue7=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r1.w=nativeValue7.w;
vec4 nativeValue8=intBitsToFloat(sourceFtoi((r1).wwww));r1.w=nativeValue8.w;
vec4 nativeValue9=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r1).wwww)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww)))));r2.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r3.x=nativeValue10.x;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r3.y=nativeValue11.y;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r3.z=nativeValue12.z;
vec4 nativeValue13=mix((v4).xxxx,(r3).zzzz,notEqual(floatBitsToUint((r3).yyyy),uvec4(0u)));r3.z=nativeValue13.z;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r2).wwww))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r2.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r2).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r2.w=nativeValue15.w;
vec4 nativeValue16=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r3).zzzz),floatBitsToUint((r2).wwww)));r2.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r2).wwww)).xyzw);r4.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=mix((r1).wwww,(r4).xxxx,notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r1.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat(floatBitsToUint((r1).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r3.z=nativeValue19.z;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r1).wwww)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r5.xy=nativeValue20.xy;
if(floatBitsToUint((r3).xxxx).x!=0u){
vec4 nativeValue21=vec4(floatBitsToUint((r4).zzzw));r3.xw=nativeValue21.xw;
vec4 nativeValue22=((r3).xxxw)*(uintBitsToFloat(uvec4(0x3b808081u,0x00000000u,0x00000000u,0x3b808081u)));r3.xw=nativeValue22.xw;
vec4 nativeValue23=(C_cb1[int(floatBitsToInt(r3).z)+8]).wwww;r6.x=nativeValue23.x;
vec4 nativeValue24=(C_cb1[int(floatBitsToInt(r5).x)+8]).wwww;r6.y=nativeValue24.y;
vec4 nativeValue25=(C_cb1[int(floatBitsToInt(r5).y)+8]).wwww;r6.z=nativeValue25.z;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r4).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r1.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r4).yyyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r4.xy=nativeValue27.xy;
vec4 nativeValue28=((r3).wwww)*((C_cb1[int(floatBitsToInt(r1).w)+8]).xyzx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r3).wwww)*((C_cb1[int(floatBitsToInt(r1).w)+8]).wwww);r8.x=nativeValue29.x;
vec4 nativeValue30=((r3).wwww)*((C_cb1[int(floatBitsToInt(r4).x)+8]).wwww);r8.y=nativeValue30.y;
vec4 nativeValue31=((r3).wwww)*((C_cb1[int(floatBitsToInt(r4).y)+8]).wwww);r8.z=nativeValue31.z;
vec4 nativeValue32=((r3).wwww)*((C_cb1[int(floatBitsToInt(r4).x)+8]).xxyz);r4.xzw=nativeValue32.xzw;
vec4 nativeValue33=((r3).wwww)*((C_cb1[int(floatBitsToInt(r4).y)+8]).xyzx);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((C_cb1[int(floatBitsToInt(r3).z)+8]).xyzx,(r3).xxxx,(r7).xyzx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r6).xyzx,(r3).xxxx,(r8).xyzx);r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((C_cb1[int(floatBitsToInt(r5).x)+8]).xyzx,(r3).xxxx,(r4).xzwx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((C_cb1[int(floatBitsToInt(r5).y)+8]).xyzx,(r3).xxxx,(r9).xyzx);r8.xyz=nativeValue37.xyz;
if(floatBitsToUint((r3).yyyy).x!=0u){
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r2).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.w=nativeValue38.w;
vec4 nativeValue39=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).wwww)).xyzw);r9.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=vec4(floatBitsToUint((r9).zwzz));r3.xy=nativeValue40.xy;
vec4 nativeValue41=((r3).xyxx)*(uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x00000000u,0x00000000u)));r3.xy=nativeValue41.xy;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r9).xxxy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000003u,0x00000003u))));r5.zw=nativeValue42.zw;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((r9).xxyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u))));r9.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r3).xxxx)*((C_cb1[int(floatBitsToInt(r5).z)+8]).wwww);r10.x=nativeValue44.x;
vec4 nativeValue45=((r3).xxxx)*((C_cb1[int(floatBitsToInt(r9).x)+8]).wwww);r10.y=nativeValue45.y;
vec4 nativeValue46=((r3).xxxx)*((C_cb1[int(floatBitsToInt(r9).y)+8]).wwww);r10.z=nativeValue46.z;
vec4 nativeValue47=fma((r3).xxxx,(C_cb1[int(floatBitsToInt(r5).z)+8]).xyzx,(r7).xyzx);r11.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r6).xyzx)+((r10).xyzx);r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r3).xxxx,(C_cb1[int(floatBitsToInt(r9).x)+8]).xyzx,(r4).xyzx);r12.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r3).xxxx,(C_cb1[int(floatBitsToInt(r9).y)+8]).xyzx,(r8).xyzx);r13.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r5).w)+8]).wwww);r14.x=nativeValue51.x;
vec4 nativeValue52=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r9).z)+8]).wwww);r14.y=nativeValue52.y;
vec4 nativeValue53=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r9).w)+8]).wwww);r14.z=nativeValue53.z;
vec4 nativeValue54=fma((r3).yyyy,(C_cb1[int(floatBitsToInt(r5).w)+8]).xyzx,(r11).xyzx);r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r10).xyzx)+((r14).xyzx);r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r3).yyyy,(C_cb1[int(floatBitsToInt(r9).z)+8]).xyzx,(r12).xyzx);r4.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r3).yyyy,(C_cb1[int(floatBitsToInt(r9).w)+8]).xyzx,(r13).xyzx);r8.xyz=nativeValue57.xyz;
}
}else{
vec4 nativeValue58=(C_cb1[int(floatBitsToInt(r3).z)+8]).xyzx;r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=(C_cb1[int(floatBitsToInt(r3).z)+8]).wwww;r6.x=nativeValue59.x;
vec4 nativeValue60=(C_cb1[int(floatBitsToInt(r5).x)+8]).wwww;r6.y=nativeValue60.y;
vec4 nativeValue61=(C_cb1[int(floatBitsToInt(r5).y)+8]).wwww;r6.z=nativeValue61.z;
vec4 nativeValue62=(C_cb1[int(floatBitsToInt(r5).x)+8]).xyzx;r4.xyz=nativeValue62.xyz;
vec4 nativeValue63=(C_cb1[int(floatBitsToInt(r5).y)+8]).xyzx;r8.xyz=nativeValue63.xyz;
}
vec4 nativeValue64=((r6).xyzx)+((C_cb12[15]).xyzx);r3.xyz=nativeValue64.xyz;
vec4 nativeValue65=(r3).xxxx;r7.w=nativeValue65.w;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r0.w=nativeValue66.w;
vec4 nativeValue67=vec4(dot(((r7).xyzw).xyzw,((r0).xyzw).xyzw));r5.x=nativeValue67.x;
vec4 nativeValue68=(r3).yyyy;r4.w=nativeValue68.w;
vec4 nativeValue69=vec4(dot(((r4).xyzw).xyzw,((r0).xyzw).xyzw));r5.y=nativeValue69.y;
vec4 nativeValue70=(r3).zzzz;r8.w=nativeValue70.w;
vec4 nativeValue71=vec4(dot(((r8).xyzw).xyzw,((r0).xyzw).xyzw));r5.z=nativeValue71.z;
vec4 nativeValue72=((r5).yyyy)*((C_cb12[1]).xyzw);r0.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((C_cb12[0]).xyzw,(r5).xxxx,(r0).xyzw);r0.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((C_cb12[2]).xyzw,(r5).zzzz,(r0).xyzw);r0.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r0).xyzw)+((C_cb12[14]).xyzw);o5.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue76.x;
vec4 nativeValue77=inversesqrt((r0).xxxx);r0.x=nativeValue77.x;
vec4 nativeValue78=((r0).xxxx)*((r1).xyzx);r0.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r7).xyzx).xyz,((r0).xyzx).xyz));r1.x=nativeValue79.x;
vec4 nativeValue80=vec4(dot(((r4).xyzx).xyz,((r0).xyzx).xyz));r1.y=nativeValue80.y;
vec4 nativeValue81=vec4(dot(((r8).xyzx).xyz,((r0).xyzx).xyz));r1.z=nativeValue81.z;
vec4 nativeValue82=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue82.x;
vec4 nativeValue83=inversesqrt((r0).xxxx);r0.x=nativeValue83.x;
vec4 nativeValue84=((r0).xxxx)*((r2).xyzx);r0.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r7).xyzx).xyz,((r0).xyzx).xyz));r2.z=nativeValue85.z;
vec4 nativeValue86=vec4(dot(((r4).xyzx).xyz,((r0).xyzx).xyz));r2.x=nativeValue86.x;
vec4 nativeValue87=vec4(dot(((r8).xyzx).xyz,((r0).xyzx).xyz));r2.y=nativeValue87.y;
vec4 nativeValue88=((r1).zxyz)*((r2).xyzx);r0.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r1).yzxy,(r2).yzxy,-((r0).xyzx));r0.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r0).xyzx)*((v2).wwww);o2.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);o3.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=sourceSat(((r1).zzzz)*((C_cb1[7]).zzzz));r0.x=nativeValue92.x;
vec4 nativeValue93=sourceSat(((r0).xxxx)+((C_cb1[7]).wwww));o0.w=nativeValue93.w;
vec4 nativeValue94=((r5).xyzx)+((C_cb12[7]).xyzx);o4.xyz=nativeValue94.xyz;
vec4 nativeValue95=(r1).xyzx;o0.xyz=nativeValue95.xyz;
vec4 nativeValue96=(r2).zxyy;o1.xyzw=nativeValue96.xyzw;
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
