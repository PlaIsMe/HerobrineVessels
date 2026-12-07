#version 150
uniform sampler2D Sampler0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat4 ViewRotation;
uniform vec3 FireOrigin;
uniform float SceneTime;
uniform float FirePhase;
uniform float Mirror;
uniform float FireHeight;
uniform float Glow;
uniform float ViewFade;
in vec3 localPosition;
in vec2 texCoord;
out vec4 fragColor;

vec4 frame(vec2 uv,float index) {
    vec2 tile=vec2(mod(index,8.0),floor(index/8.0));
    vec2 inset=vec2(.5/128.0,.5/256.0);
    return texture(Sampler0,(tile+clamp(uv,inset,vec2(1.0)-inset))/vec2(8.0,4.0));
}
void main() {
    float sheet=floor(texCoord.x/2.0);
    vec2 uv=vec2(texCoord.x-sheet*2.0,texCoord.y);
    float animation=(SceneTime+FirePhase)*16.0+sheet*5.0;
    float index=floor(animation), blend=fract(animation);
    vec4 a=frame(uv,mod(index,32.0)), b=frame(uv,mod(index+1.0,32.0));
    // Interpolate premultiplied samples, preserving dark gaps between reference tongues.
    float alpha=mix(a.a,b.a,blend);
    vec3 color=mix(a.rgb*a.a,b.rgb*b.a,blend)/max(alpha,.0001);
    if(alpha<.004) discard;
    if(Mirror>.5) {
        vec3 world=FireOrigin+localPosition*vec3(1.0,-FireHeight,1.0);
        world*=((FireOrigin.y+.008)/min(-.0001,world.y));
        vec4 clip=ProjMat*ModelViewMat*ViewRotation*vec4(world,1.0);
        gl_FragDepth=clip.z/clip.w*.5+.5;
    } else gl_FragDepth=gl_FragCoord.z;
    float fade=ViewFade*(Mirror>.5?.56*(1.0-localPosition.y*.45):1.0);
    // Keep the brightest reference emission at overlaps, without opaque triangle cuts
    // or additive accumulation washing every tongue to white. MAX blending ignores factors.
    if(Glow>.5) fragColor=vec4(mix(color,vec3(1.0,.30,.025),.3),alpha*fade*.035);
    else fragColor=vec4(color*alpha*fade,alpha*fade);
}
