package com.harshith.encoding.catalog;

import com.harshith.encoding.core.MediaMetadata;
import com.harshith.encoding.core.Rendition;

import java.time.Instant;
import java.util.List;

/** A published catalog entry describing a source asset and its renditions. */
public final class CatalogRecord {
    private final String assetId;
    private final String sourceUri;
    private final MediaMetadata metadata;
    private final List<Rendition> renditions;
    private final Instant publishedAt;

    public CatalogRecord(String assetId, String sourceUri, MediaMetadata metadata, List<Rendition> renditions) {
        this.assetId = assetId;
        this.sourceUri = sourceUri;
        this.metadata = metadata;
        this.renditions = List.copyOf(renditions);
        this.publishedAt = Instant.now();
    }

    public String assetId() { return assetId; }
    public String sourceUri() { return sourceUri; }
    public MediaMetadata metadata() { return metadata; }
    public List<Rendition> renditions() { return renditions; }
    public Instant publishedAt() { return publishedAt; }
}
