package com.harshith.encoding.core;

/** A stored media file: either the original source or a generated rendition. */
public final class MediaAsset {
    public enum Kind { SOURCE, RENDITION }

    private final String assetId;
    private final Kind kind;
    private final String location;     // storage URI/key
    private final Rendition rendition; // null for SOURCE
    private long sizeBytes;

    public MediaAsset(String assetId, Kind kind, String location, Rendition rendition) {
        this.assetId = assetId;
        this.kind = kind;
        this.location = location;
        this.rendition = rendition;
    }

    public String assetId() { return assetId; }
    public Kind kind() { return kind; }
    public String location() { return location; }
    public Rendition rendition() { return rendition; }
    public long sizeBytes() { return sizeBytes; }
    public MediaAsset sizeBytes(long v) { this.sizeBytes = v; return this; }

    @Override public String toString() {
        return assetId + " [" + kind + (rendition != null ? "/" + rendition.name() : "") + "] -> " + location;
    }
}
