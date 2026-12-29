#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(location = 0) out vec4 fragColor;

// Termal dürbün: sahne soğuk ve soluk, eflatunla işaretlenen canlılar sıcak.
void main() {
    vec3 color = texture(InSampler, texCoord).rgb;
    float light = dot(color, vec3(0.30, 0.59, 0.11));
    vec3 cold = mix(vec3(0.02, 0.03, 0.09), vec3(0.34, 0.42, 0.55), pow(light, 0.8));
    float heat = smoothstep(0.12, 0.55, min(color.r, color.b) - color.g);
    fragColor = vec4(mix(cold, mix(vec3(1.0, 0.45, 0.08), vec3(1.0, 0.95, 0.80), heat), heat), 1.0);
}
