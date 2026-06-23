package com.harshith.encoding.encoding;

import com.harshith.encoding.core.MediaAsset;
import com.harshith.encoding.core.Rendition;
import com.harshith.encoding.storage.AssetStore;

import java.nio.file.Files;
import java.nio.file.Path;

/** Deterministic transcoder for unit tests / environments without ffmpeg. */
public final class NoOpTranscoder implements Transcoder {
    @Override
    public MediaAsset transcode(MediaAsset source, Rendition r, AssetStore store) throws Exception {
        Path stub = Files.createTempFile("noop-" + r.name() + "-", "." + r.container());
        Files.writeString(stub, "rendition:" + r.name());
        String key = "renditions/" + source.assetId() + "/" + r.name() + "." + r.container();
        String uri = store.put(key, stub);
        long size = Files.size(stub);
        Files.deleteIfExists(stub);
        return new MediaAsset(source.assetId() + "-" + r.name(), MediaAsset.Kind.RENDITION, uri, r).sizeBytes(size);
    }
}
