#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 OutSize;
uniform float Time;

in vec2 texCoord;
out vec4 fragColor;

// jpeg dct math thing

const float BLOCK_PIXELS = 20.0;  // effective jpeg block size on screen (real jpeg: 8)
const float QUANT_SCALE = 5.0;    // quant multiplier
const float CHROMA_LEVELS = 20.0;  // color quant

// standard JPEG luminance quant table
const float QTABLE[64] = float[64](
    16.0, 11.0, 10.0, 16.0, 24.0, 40.0, 51.0, 61.0,
    12.0, 12.0, 14.0, 19.0, 26.0, 58.0, 60.0, 55.0,
    14.0, 13.0, 16.0, 24.0, 40.0, 57.0, 69.0, 56.0,
    14.0, 17.0, 22.0, 29.0, 51.0, 87.0, 80.0, 62.0,
    18.0, 22.0, 37.0, 56.0, 68.0, 109.0, 103.0, 77.0,
    24.0, 35.0, 55.0, 64.0, 81.0, 104.0, 113.0, 92.0,
    49.0, 64.0, 78.0, 87.0, 103.0, 121.0, 120.0, 101.0,
    72.0, 92.0, 95.0, 98.0, 112.0, 100.0, 103.0, 99.0
);

const float PI = 3.14159265359;

float dctBasis(int i, int u) {
    return cos((2.0 * float(i) + 1.0) * float(u) * PI / 16.0);
}

float alpha(int u) {
    return u == 0 ? 0.70710678 : 1.0;
}

vec3 rgb2ycbcr(vec3 c) {
    return vec3(
        dot(c, vec3(0.299, 0.587, 0.114)),
        dot(c, vec3(-0.168736, -0.331264, 0.5)) + 0.5,
        dot(c, vec3(0.5, -0.418688, -0.081312)) + 0.5
    );
}

vec3 ycbcr2rgb(vec3 c) {
    float cb = c.y - 0.5;
    float cr = c.z - 0.5;
    return vec3(
        c.x + 1.402 * cr,
        c.x - 0.344136 * cb - 0.714136 * cr,
        c.x + 1.772 * cb
    );
}

void main() {
    vec2 pixel = texCoord * OutSize;
    float step = BLOCK_PIXELS / 8.0;
    vec2 blockOrigin = floor(pixel / BLOCK_PIXELS) * BLOCK_PIXELS;
    ivec2 local = ivec2(floor((pixel - blockOrigin) / step));
    local = clamp(local, ivec2(0), ivec2(7));

    float samples[64];
    for (int y = 0; y < 8; y++) {
        for (int x = 0; x < 8; x++) {
            vec2 samplePos = blockOrigin + (vec2(float(x), float(y)) + 0.5) * step;
            vec3 c = texture(DiffuseSampler, samplePos / OutSize).rgb;
            samples[y * 8 + x] = dot(c, vec3(0.299, 0.587, 0.114)) * 255.0 - 128.0;
        }
    }

    float luma = 0.0;
    for (int v = 0; v < 8; v++) {
        for (int u = 0; u < 8; u++) {
            float coeff = 0.0;
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 8; x++) {
                    coeff += samples[y * 8 + x] * dctBasis(x, u) * dctBasis(y, v);
                }
            }
            coeff *= alpha(u) * alpha(v) * 0.25;

            float q = QTABLE[v * 8 + u] * QUANT_SCALE;
            coeff = floor(coeff / q + 0.5) * q;

            luma += alpha(u) * alpha(v) * 0.25 * coeff * dctBasis(local.x, u) * dctBasis(local.y, v);
        }
    }
    luma = (luma + 128.0) / 255.0;

    vec2 blockCenter = (blockOrigin + BLOCK_PIXELS * 0.5) / OutSize;
    vec3 chroma = rgb2ycbcr(texture(DiffuseSampler, blockCenter).rgb);
    chroma.y = floor((chroma.y - 0.5) * CHROMA_LEVELS + 0.5) / CHROMA_LEVELS + 0.5;
    chroma.z = floor((chroma.z - 0.5) * CHROMA_LEVELS + 0.5) / CHROMA_LEVELS + 0.5;

    vec3 color = ycbcr2rgb(vec3(luma, chroma.yz));
    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
