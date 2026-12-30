#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(location = 0) out vec4 fragColor;

// Gece görüş gözlüğü: yumuşak yeşil, ince kum ve iki merceğin karanlık kenarı.
void main() {
    vec3 color = texture(InSampler, texCoord).rgb;
    float light = pow(dot(color, vec3(0.30, 0.59, 0.11)), 0.66) * 1.18 + 0.015;
    vec2 cell = floor(texCoord * InSize / 2.0);
    float grain = 0.96 + 0.08 * fract(sin(dot(cell, vec2(12.9898, 78.233))) * 43758.5453);
    vec2 at = (texCoord - 0.5) * vec2(InSize.x / InSize.y, 1.0);
    float edge = min(length(at - vec2(0.36, 0.0)), length(at + vec2(0.36, 0.0)));
    float lens = 1.0 - 0.86 * smoothstep(0.44, 0.62, edge);
    fragColor = vec4(mix(vec3(0.16, 0.92, 0.42), vec3(0.75, 1.0, 0.82), smoothstep(0.75, 1.2, light)) * min(light, 1.1) * grain * lens, 1.0);
}
