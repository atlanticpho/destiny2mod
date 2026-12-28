#version 430
uniform vec4 C_cb0[4];
uniform vec4 C_cb12[15];
uniform vec4 C_cb1[7];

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
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=uintBitsToFloat(uvec4(lessThan((C_cb0[3]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue0.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyz=nativeValue5.xyz;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x00000000u));o4.xyz=nativeValue6.xyz;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.xyz=nativeValue7.xyz;
}else{
vec4 nativeValue8=fma((v0).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r0.xyz=nativeValue8.xyz;
vec4 nativeValue9=(-((C_cb12[7]).xyxz))+((C_cb1[3]).xyxz);r1.xyw=nativeValue9.xyw;
vec4 nativeValue10=(C_cb1[0]).xxxx;r2.x=nativeValue10.x;
vec4 nativeValue11=(C_cb1[1]).xxxx;r2.y=nativeValue11.y;
vec4 nativeValue12=(C_cb1[2]).xxxx;r2.z=nativeValue12.z;
vec4 nativeValue13=(r1).xxxx;r2.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r0.w=nativeValue14.w;
vec4 nativeValue15=vec4(dot(((r2).xyzw).xyzw,((r0).xyzw).xyzw));r2.x=nativeValue15.x;
vec4 nativeValue16=(C_cb1[0]).yyyy;r3.x=nativeValue16.x;
vec4 nativeValue17=(C_cb1[1]).yyyy;r3.y=nativeValue17.y;
vec4 nativeValue18=(C_cb1[2]).yyyy;r3.z=nativeValue18.z;
vec4 nativeValue19=(r1).yyyy;r3.w=nativeValue19.w;
vec4 nativeValue20=vec4(dot(((r3).xyzw).xyzw,((r0).xyzw).xyzw));r2.y=nativeValue20.y;
vec4 nativeValue21=(C_cb1[0]).zzzz;r1.x=nativeValue21.x;
vec4 nativeValue22=(C_cb1[1]).zzzz;r1.y=nativeValue22.y;
vec4 nativeValue23=(C_cb1[2]).zzzz;r1.z=nativeValue23.z;
vec4 nativeValue24=vec4(dot(((r1).xyzw).xyzw,((r0).xyzw).xyzw));r2.z=nativeValue24.z;
vec4 nativeValue25=((r2).yyyy)*((C_cb12[1]).xyzw);r0.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=fma((C_cb12[0]).xyzw,(r2).xxxx,(r0).xyzw);r0.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=fma((C_cb12[2]).xyzw,(r2).zzzz,(r0).xyzw);r0.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r0).xyzw)+((C_cb12[14]).xyzw);r0.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r1.x=nativeValue29.x;
vec4 nativeValue30=inversesqrt((r1).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=((r1).xxxx)*((v1).xyzx);r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r1).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((C_cb1[0]).xyxz,(r1).xxxx,(r3).xyxz);r1.xyw=nativeValue33.xyw;
vec4 nativeValue34=fma((C_cb1[2]).xyzx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.w=nativeValue35.w;
vec4 nativeValue36=inversesqrt((r1).wwww);r1.w=nativeValue36.w;
vec4 nativeValue37=((r1).wwww)*((v2).xyzx);r3.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r3).yyyy)*((C_cb1[1]).xyzz);r4.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=fma((C_cb1[0]).xyzz,(r3).xxxx,(r4).xyzw);r4.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((C_cb1[2]).xyzz,(r3).zzzz,(r4).xyzw);r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue41.w;
vec4 nativeValue42=inversesqrt((r1).wwww);r1.w=nativeValue42.w;
vec4 nativeValue43=((r1).wwww)*((r1).xyzx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r1).wwww)*((r3).xyzw);r3.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r1).zxyz)*((r3).ywxy);r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r1).yzxy,(r3).wxyw,-((r4).xyzx));r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r4).xyzx)*((v2).wwww);o2.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);o3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r2).xyzx)+((C_cb12[7]).xyzx);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r1).xyzx)*((C_cb0[1]).xxxx);r4.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r1).xyzx,(C_cb0[1]).xxxx,(r2).xyzx);o4.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r4).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=fma((C_cb12[0]).xyzw,(r4).xxxx,(r2).xyzw);r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((C_cb12[2]).xyzw,(r4).zzzz,(r2).xyzw);r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r0).xyzw)+((r2).xyzw);o6.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=(r1).xyzx;o0.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue57.w;
vec4 nativeValue58=(r3).xyzw;o1.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=(v0).xyzx;o5.xyz=nativeValue59.xyz;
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
