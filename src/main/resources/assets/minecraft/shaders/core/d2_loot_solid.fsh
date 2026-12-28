#version 150
uniform vec4 BaseColour;
in vec3 N;
in float worldLight;
out vec4 fragColor;
void main(){
    // Original inward wall / inner core base colour. MC world-light adapter.
    float diffuse=.55+.45*max(dot(normalize(N),normalize(vec3(.2,.8,.5))),0.0);
    fragColor=vec4(max(BaseColour.rgb*diffuse*worldLight,vec3(0)),1);
}
