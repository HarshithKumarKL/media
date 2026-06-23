package com.harshith.encoding.pipeline;

import com.harshith.encoding.catalog.MetadataPublisher;
import com.harshith.encoding.core.Rendition;
import com.harshith.encoding.encoding.MediaProbe;
import com.harshith.encoding.encoding.Transcoder;
import com.harshith.encoding.storage.AssetStore;

import java.util.List;

/** Shared collaborators injected into each pipeline step (dependency inversion). */
public final class PipelineContext {
    private final AssetStore store;
    private final Transcoder transcoder;
    private final MediaProbe probe;
    private final MetadataPublisher publisher;
    private final List<Rendition> ladder;

    public PipelineContext(AssetStore store, Transcoder transcoder, MediaProbe probe,
                           MetadataPublisher publisher, List<Rendition> ladder) {
        this.store = store;
        this.transcoder = transcoder;
        this.probe = probe;
        this.publisher = publisher;
        this.ladder = ladder;
    }

    public AssetStore store() { return store; }
    public Transcoder transcoder() { return transcoder; }
    public MediaProbe probe() { return probe; }
    public MetadataPublisher publisher() { return publisher; }
    public List<Rendition> ladder() { return ladder; }
}
