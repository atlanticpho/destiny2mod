#version 430
uniform vec4 C_cb0[18];
uniform vec4 C_cb12[15];
uniform vec4 C_cb1[7];
uniform sampler2D C_t2_s1;
uniform sampler3D C_t3_s1;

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=uintBitsToFloat(uvec4(lessThan((C_cb0[17]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue0.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyz=nativeValue5.xyz;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x00000000u));o4.xyz=nativeValue6.xyz;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.xyz=nativeValue7.xyz;
}else{
vec4 nativeValue8=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);r0.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=fma((r0).zwzz,(C_cb0[0]).xyxx,(C_cb0[0]).zwzz);r1.xy=nativeValue9.xy;
vec4 nativeValue10=textureLod(C_t2_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue10.x;
vec4 nativeValue11=vec4(dot(((C_cb0[1]).xyxx).xy,((r0).zwzz).xy));r1.y=nativeValue11.y;
vec4 nativeValue12=((r1).yyyy)+((C_cb0[1]).zzzz);r2.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot(((C_cb0[2]).xyxx).xy,((r0).zwzz).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=((r1).yyyy)+((C_cb0[2]).zzzz);r2.y=nativeValue14.y;
vec4 nativeValue15=textureLod(C_t2_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue15.y;
vec4 nativeValue16=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue16.x;
vec4 nativeValue17=((r1).xxxx)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r1.x=nativeValue17.x;
vec4 nativeValue18=((r0).zwzz)*((C_cb0[4]).xyxx);r2.xy=nativeValue18.xy;
vec4 nativeValue19=((C_cb0[3]).xxxx)*((C_cb0[4]).zzzz);r2.z=nativeValue19.z;
vec4 nativeValue20=((r2).xxyz)+((C_cb0[5]).xxyz);r1.yzw=nativeValue20.yzw;
vec4 nativeValue21=textureLod(C_t3_s1,((r1).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzyw;r1.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma((r1).yyyy,(C_cb0[6]).xxxx,(C_cb0[6]).yyyy));r1.y=nativeValue22.y;
vec4 nativeValue23=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue23.x;
vec4 nativeValue24=fma((r0).wzwz,(C_cb0[7]).yxyx,(C_cb0[7]).wzwz);r2.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=fma((r2).wzwz,(C_cb0[8]).xyzw,(r2).xyzw);r2.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=fract((r2).xyzw);r2.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r2).xyzw)*((r2).xyzw);r2.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=vec4(dot(((r2).xyzw).xyzw,(uintBitsToFloat(uvec4(0x437b0000u,0x437b0000u,0x437b0000u,0x437b0000u))).xyzw));r1.y=nativeValue28.y;
vec4 nativeValue29=fract((r1).yyyy);r1.y=nativeValue29.y;
vec4 nativeValue30=fma((C_cb0[9]).yyyy,(r1).yyyy,(C_cb0[9]).xxxx);r1.y=nativeValue30.y;
vec4 nativeValue31=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue31.x;
vec4 nativeValue32=fma((C_cb0[10]).yyyy,(r1).xxxx,(C_cb0[10]).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=((r1).xxxx)*((C_cb0[11]).xxxx);r1.z=nativeValue33.z;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u));r1.xyw=nativeValue34.xyw;
vec4 nativeValue35=fma((C_cb0[13]).xxxx,-((r1).yyzy),(r1).xyzx);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((v0).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r2.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r1).xyzx)+((r2).xyzx);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=(-((C_cb12[7]).xyxz))+((C_cb1[3]).xyxz);r2.xyw=nativeValue38.xyw;
vec4 nativeValue39=(C_cb1[0]).xxxx;r3.x=nativeValue39.x;
vec4 nativeValue40=(C_cb1[1]).xxxx;r3.y=nativeValue40.y;
vec4 nativeValue41=(C_cb1[2]).xxxx;r3.z=nativeValue41.z;
vec4 nativeValue42=(r2).xxxx;r3.w=nativeValue42.w;
vec4 nativeValue43=vec4(dot(((r3).xyzw).xyzw,((r1).xyzw).xyzw));r3.x=nativeValue43.x;
vec4 nativeValue44=(C_cb1[0]).yyyy;r4.x=nativeValue44.x;
vec4 nativeValue45=(C_cb1[1]).yyyy;r4.y=nativeValue45.y;
vec4 nativeValue46=(C_cb1[2]).yyyy;r4.z=nativeValue46.z;
vec4 nativeValue47=(r2).yyyy;r4.w=nativeValue47.w;
vec4 nativeValue48=vec4(dot(((r4).xyzw).xyzw,((r1).xyzw).xyzw));r3.y=nativeValue48.y;
vec4 nativeValue49=(C_cb1[0]).zzzz;r2.x=nativeValue49.x;
vec4 nativeValue50=(C_cb1[1]).zzzz;r2.y=nativeValue50.y;
vec4 nativeValue51=(C_cb1[2]).zzzz;r2.z=nativeValue51.z;
vec4 nativeValue52=vec4(dot(((r2).xyzw).xyzw,((r1).xyzw).xyzw));r3.z=nativeValue52.z;
vec4 nativeValue53=((r3).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((C_cb12[0]).xyzw,(r3).xxxx,(r1).xyzw);r1.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((C_cb12[2]).xyzw,(r3).zzzz,(r1).xyzw);r1.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r1).xyzw)+((C_cb12[14]).xyzw);r1.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r2.x=nativeValue57.x;
vec4 nativeValue58=inversesqrt((r2).xxxx);r2.x=nativeValue58.x;
vec4 nativeValue59=((r2).xxxx)*((v1).xyzx);r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r2).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((C_cb1[0]).xyxz,(r2).xxxx,(r4).xyxz);r2.xyw=nativeValue61.xyw;
vec4 nativeValue62=fma((C_cb1[2]).xyzx,(r2).zzzz,(r2).xywx);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r2.w=nativeValue63.w;
vec4 nativeValue64=inversesqrt((r2).wwww);r2.w=nativeValue64.w;
vec4 nativeValue65=((r2).wwww)*((v2).xyzx);r4.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r4).yyyy)*((C_cb1[1]).xyzz);r5.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((C_cb1[0]).xyzz,(r4).xxxx,(r5).xyzw);r5.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((C_cb1[2]).xyzz,(r4).zzzz,(r5).xyzw);r4.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r2.w=nativeValue69.w;
vec4 nativeValue70=inversesqrt((r2).wwww);r2.w=nativeValue70.w;
vec4 nativeValue71=((r2).wwww)*((r2).xyzx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r2).wwww)*((r4).xyzw);r4.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r2).zxyz)*((r4).ywxy);r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r2).yzxy,(r4).wxyw,-((r5).xyzx));r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r5).xyzx)*((v2).wwww);o2.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r3).xyzx)+((C_cb12[7]).xyzx);r3.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r2).xyzx)*((C_cb0[15]).xxxx);r5.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r2).xyzx,(C_cb0[15]).xxxx,(r3).xyzx);o4.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r5).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=fma((C_cb12[0]).xyzw,(r5).xxxx,(r3).xyzw);r3.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma((C_cb12[2]).xyzw,(r5).zzzz,(r3).xyzw);r3.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r1).xyzw)+((r3).xyzw);o6.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=(r2).xyzx;o0.xyz=nativeValue83.xyz;
vec4 nativeValue84=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue84.w;
vec4 nativeValue85=(r4).xyzw;o1.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=(r0).xyzw;o3.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=(v0).xyzx;o5.xyz=nativeValue87.xyz;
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
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v0.xyzw=(Attribute_POSITION0).xyzw;v1.xyz=(Attribute_NORMAL0).xyz;v2.xyzw=(Attribute_TANGENT0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyzw=o1.xyzw;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyz=o4.xyz;Native_TEXCOORD5.xyz=o5.xyz;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
