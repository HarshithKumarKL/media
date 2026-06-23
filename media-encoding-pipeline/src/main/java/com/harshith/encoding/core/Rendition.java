package com.harshith.encoding.core;

/**
 * One output quality level in an adaptive-bitrate ladder
 * (e.g. 360p @ 800 kbps, H.264, MP4). Immutable value object.
 */
public final class Rendition {
    private final String name;          // e.g. "360p"
    private final int height;           // scaled output height in pixels
    private final int videoBitrateKbps; // target video bitrate
    private final String videoCodec;    // e.g. "libx264"
    private final String container;     // e.g. "mp4"

    public Rendition(String name, int height, int videoBitrateKbps, String videoCodec, String container) {
        this.name = name;
        this.height = height;
        this.videoBitrateKbps = videoBitrateKbps;
        this.videoCodec = videoCodec;
        this.container = container;
    }

    public String name() { return name; }
    public int height() { return height; }
    public int videoBitrateKbps() { return videoBitrateKbps; }
    public String videoCodec() { return videoCodec; }
    public String container() { return container; }

    @Override public String toString() {
        return name + " (" + height + "p/" + videoBitrateKbps + "kbps/" + videoCodec + ")";
    }
}
