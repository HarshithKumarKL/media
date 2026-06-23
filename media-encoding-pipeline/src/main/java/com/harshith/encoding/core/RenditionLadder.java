package com.harshith.encoding.core;

import java.util.List;

/** Standard ABR ladder describing the formats and quality levels we generate. */
public final class RenditionLadder {
    private RenditionLadder() {}

    public static List<Rendition> standard() {
        return List.of(
            new Rendition("240p", 240, 400, "libx264", "mp4"),
            new Rendition("360p", 360, 800, "libx264", "mp4"),
            new Rendition("480p", 480, 1200, "libx264", "mp4"),
            new Rendition("720p", 720, 2500, "libx264", "mp4")
        );
    }
}
