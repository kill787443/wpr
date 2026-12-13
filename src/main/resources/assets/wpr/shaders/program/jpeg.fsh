#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 OutSize;
uniform float Time;

in vec2 texCoord;
out vec4 fragColor;

// ---- knobs: lower = more compressed / more cursed ----
const float BLOCK = 16.0;        // luma block size in pixels (jpeg is 8, go bigger for cursed)
const float CHROMA_BLOCK = 32.0; // color resolution is worse than brightness, like real jpeg
const float LUMA_LEVELS = 6.0;   // brightness quantization steps
const float CHROMA_LEVELS = 4.0; // color quantization steps
const float EDGE_DARKEN = 0.12;  // block boundary artifact strength

vec3 rgb2ycbcr(vec3 c) {
    return vec3(
        dot(c, vec3(0.299, 0.587, 0.114)),
        dot(c, vec3(-0.168736, -0.331264, 0.5)) + 0.5,
        dot(c, vec3(0.5, -0.418688, -0.081312)) + 0.5
    );
}

vec3 ycbcr2rgb(vec3 c) {
    float y = c.x;
    float cb = c.y - 0.5;
    float cr = c.z - 0.5;
    return vec3(
        y + 1.402 * cr,
        y - 0.344136 * cb - 0.714136 * cr,
        y + 1.772 * cb
    );
}

float quantize(float v, float levels) {
    return floor(v * levels + 0.5) / levels;
}

void main() {
    vec2 pixel = texCoord * OutSize;

    // snap to block grid, sample block center (cheap block average)
    vec2 blockPos = floor(pixel / BLOCK);
    vec2 blockCenter = (blockPos + 0.5) * BLOCK / OutSize;
    vec3 blockColor = texture(DiffuseSampler, blockCenter).rgb;

    // chroma comes from an even bigger block -> color bleeding
    vec2 chromaCenter = (floor(pixel / CHROMA_BLOCK) + 0.5) * CHROMA_BLOCK / OutSize;
    vec3 chromaColor = texture(DiffuseSampler, chromaCenter).rgb;

    vec3 ycbcr = rgb2ycbcr(blockColor);
    vec3 chroma = rgb2ycbcr(chromaColor);
    ycbcr.yz = chroma.yz;

    // crush it
    ycbcr.x = quantize(ycbcr.x, LUMA_LEVELS);
    ycbcr.y = quantize(ycbcr.y, CHROMA_LEVELS);
    ycbcr.z = quantize(ycbcr.z, CHROMA_LEVELS);

    vec3 color = ycbcr2rgb(ycbcr);

    // darken block borders so the grid shows
    vec2 inBlock = fract(pixel / BLOCK);
    float edge = min(min(inBlock.x, 1.0 - inBlock.x), min(inBlock.y, 1.0 - inBlock.y)) * BLOCK;
    color *= 1.0 - EDGE_DARKEN * (1.0 - smoothstep(0.0, 1.5, edge));

    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
