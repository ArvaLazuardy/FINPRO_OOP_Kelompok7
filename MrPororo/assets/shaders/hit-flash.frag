#ifdef GL_ES
precision mediump float;
#endif
varying vec4 v_color;
varying vec2 v_uv;
uniform sampler2D u_texture;
uniform float u_flash;

void main() {
    vec4 pixel = texture2D(u_texture, v_uv) * v_color;
    gl_FragColor = vec4(mix(pixel.rgb, vec3(0.95, 0.98, 1.0), u_flash), pixel.a);
}
