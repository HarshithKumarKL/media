package com.harshith.encoding.core;

/** Media metadata extracted from a source asset (via ffprobe). */
public final class MediaMetadata {
    private double durationSeconds;
    private int width;
    private int height;
    private String codecName = "unknown";
    private long bitRate;

    public double durationSeconds() { return durationSeconds; }
    public int width() { return width; }
    public int height() { return height; }
    public String codecName() { return codecName; }
    public long bitRate() { return bitRate; }

    public MediaMetadata durationSeconds(double v) { this.durationSeconds = v; return this; }
    public MediaMetadata width(int v) { this.width = v; return this; }
    public MediaMetadata height(int v) { this.height = v; return this; }
    public MediaMetadata codecName(String v) { this.codecName = v; return this; }
    public MediaMetadata bitRate(long v) { this.bitRate = v; return this; }

    @Override public String toString() {
        return String.format("%dx%d %s %.2fs %dkbps",
            width, height, codecName, durationSeconds, bitRate / 1000);
    }
}
